package ham.citybuildersim;

import ham.citybuildersim.sectors.CopperMining;
import ham.citybuildersim.sectors.CopperRefining;
import ham.citybuildersim.sectors.Manufacturing;
import ham.citybuildersim.sectors.ProcessingSector;
import ham.citybuildersim.sectors.SpreadPlanner;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Locale;

/**
 * Copper Refining, checked (0.7.133, batch I8; docs/studies/spec-materials.md
 * 2.1, 2.7, 2.9, 2.12, 4 and 5's I8 row; the study's -
 * materials-chains-research.md - 1.2, 4, 7 and 10's Q11 and Q12): copper's
 * processing industry, the twenty-second key, and the Wire & Cable Works it feeds in
 * Manufacturing.
 *
 * WHY A HARNESS OF ITS OWN. A new sector gets one (CLAUDE.md; I7's
 * CementConcreteCheck), and copper's works add three things the other
 * chains do not: a co-product another industry buys (the smelter's acid, the
 * leach plants'), a chain four works long inside one sector with two
 * captive goods, and the city's old copper bought before the market's scrap.
 *
 * WHAT THIS HAS TO PROVE:
 *
 *   1. THE SECTOR ON THE REGISTRY: a ProcessingSector, the twenty-second key,
 *      after Copper Mining (Forestry after it since 0.7.138); making cathode, anode, acid and rod of concentrate,
 *      anode, cathode and scrap, Iron & Steel's group; anode and cathode
 *      captive; cathode its planning good. Manufacturing makes wire and cable
 *      of rod, its planning good still fabricated steel.
 *
 *   2. THE FIVE ROWS ARE THE STUDY'S (ids 124 to 128, at parity): cost,
 *      posts, draw, makes and uses, ground, road load, stock, consumables,
 *      the scrap refinery's old copper; and their four cases, the study's 4.4
 *      table to its rounding, each row's running cost backed out of its own
 *      table (the scrap refinery's from its stated -0.02% in case A); then
 *      what the study says of them - the smelter loses on imported
 *      concentrate, imported scrap just breaks even, the rod mill's 11% a thin
 *      premium on a big tonnage, the wire works built to replace imports and
 *      not to export.
 *
 *   3. THE CHAIN BY ITS RATIOS: concentrate to anode and acid (0.9 t of acid
 *      a tonne of concentrate [K27]), anode to cathode, cathode to rod, rod to
 *      wire and cable; and a played chain - a smelter, a refinery and a rod
 *      mill standing beside a wire works - its anode and cathode captive at
 *      the rate (min of what is made and what is needed), its rod sold at
 *      home to the wire works, the rest of the rod and the wire shipped.
 *
 *   4. THE SMELTER'S ACID SOLD, THE LEACH PLANT'S BOUGHT: a smelter beside a
 *      leach plant makes 29,700 t of acid at the rate, the leach plant buys
 *      its 3,500 t of it at home, and the rest ships.
 *
 *   5. OLD COPPER: a car scrapped leaves COPPER_A_CAR of copper, a demolished
 *      building COPPER_A_MATERIALS_UNIT a unit of its material, each at
 *      RECOVERY, in a pool of its own beside the steel's; a Scrap Copper
 *      Refinery buys it at PAY_SHARE of COPPER_SCRAP's export price, as much as
 *      its intake at the rate and no more than arose, pro rata, the rest to
 *      landfill; its bid for scrap the need past it; the households paid into
 *      their savings and a selling sector by its other revenue, on the
 *      refinery's input line; the audit closes.
 *
 *   6. THE PLANNER WEIGHS THE OLD COPPER: one more scrap refinery's scrap is
 *      the old copper past what those standing take, at what it pays, and the
 *      rest at the market's value; with none arisen, the market's alone, to
 *      the bit.
 *
 *   7. THE WIRE & CABLE WORKS' ESTIMATE (Manufacturing): the maker's less its
 *      insulation at the exchange factor and its freight; the sector's older
 *      rows the maker's less their city legs (since FR2, as every maker's), to
 *      the bit.
 *
 *   8. A WORKS BUYS INPUTS ONLY FOR WHAT IT MAKES (WN3): an Electrolytic
 *      Refinery whose shed stands at the dump line, its cathode under what a
 *      unit costs to make and to ship, orders no anode and makes no cathode,
 *      and every unit of input it did buy is made, held or written off, never
 *      lost; beside a smelter that makes less anode than the refineries want,
 *      the refineries that make nothing do not swallow the smelter's anode as
 *      captive, it is sold or shipped; a works whose month makes its whole
 *      rate orders what it always did; and the month's books lose nothing
 *      (the works' imports are matched by output made), so its GDP is not
 *      below what C + G alone would make it.
 *
 *   9. A WORKS MAKING A FLOW GOOD ORDERS NO INPUT FOR EXPORTS THAT SELL AT A
 *      LOSS (FL1): two Rod Mills on imported cathode, rod's net export price
 *      under what its cathode costs, order no cathode and make no rod past
 *      the home market's demand (none here: nothing made, nothing exported;
 *      the books lose nothing); with a Wire & Cable Works beside them the rod
 *      the home market demanded at the last strike is made, whatever it
 *      fetches, and its cathode ordered; a rod that pays orders and makes
 *      exactly what it did, to the bit; on the world's slope - a band that
 *      falls with the city's exports of the good - the spare rod exported is
 *      the most whose next month's band still nets the cost plus
 *      Sector.FLOW_EXPORT_HEADROOM; a chain whose rod does not pay still has
 *      its smelter make the refinery's anode, the cost of a unit of anode
 *      the smelter's inputs less its acid; a by-product comes out of the run
 *      it is made in (a smelter whose anode sells under its concentrate still
 *      runs for its acid, and makes its anode and acid in the template's
 *      ratios of the concentrate it bought); a works' own input costs it what
 *      the works save by not using it (a rod mill on its own refinery's
 *      cathode is not cut for rod that sells between that cost and imported
 *      cathode's, in the chain's first month as in its third); and in a
 *      Rotterdam city played a thousand months the rule cuts an order, no
 *      month's GDP is negative, and every curve reproduces the band it was
 *      set at.
 *
 *  10. A MINE AND A SMELTER ON THE WORLD MARKET (CU2): the chain the literals
 *      mean to pay pays, and the copper charge's cycle is seen. No seed's
 *      playtest builds a mine (spec-world-prices.md 5), so nothing there tests
 *      the chain a mine feeds: a Large Copper Mine, a smelter and a refinery
 *      in a town that is NOT on the literals, played from its founding through
 *      WORLD_YEARS Januaries (four of the charge's large peaks, Nations.CHARGE_YEARS
 *      apart), each year's mine, smelter and refinery making something and
 *      the January's solve read (the market's solved year the year played).
 *      (a) Copper Refining's own result from its books, on what it sold
 *      (its revenue less the inputs of the months that made what it sold: a
 *      month's cathode sells at the next month's strike, asserted), is above 0
 *      in every year played after the founding year (the works' ramp,
 *      printed), and the smelter's margin a tonne of
 *      anode at the export side - anode's price less concentrate's over the
 *      anode a tonne of it yields - is above 0 every January. (b) The charge's
 *      cycle is seen: that margin over cathode's price follows the year's
 *      treatment part (concentrate's charge less anode's) over cathode's
 *      price, their correlation at least CYCLE_SEEN, and its range keeps
 *      RANGE_KEPT of the treatment part's.
 *
 *  11. SEED 1'S ROD MILLS, PLAYED (CU2; restated SCT1): the playtest's seed 1
 *      played 2,400 months (LongPlaytest in a child JVM) stands no more Rod
 *      Mills than ROD_FEED_SHARE of its own refineries' cathode and its Wire &
 *      Cable Works' rod can feed, at nameplate: a mill on imported cathode
 *      exporting rod loses. Main's 363, on rod priced apart from its cathode
 *      beside two refineries at most, rolled sixteen times that. It takes
 *      minutes: -DcopperRefining.played=false skips it (the suite never sets it).
 */
public class CopperRefiningCheck {

    static int fails = 0;
    /** Where the harness prints: the console, kept while a fixture town's prose is sent to `quiet`. */
    static final PrintStream out = System.out;
    /** A stream that drops what is written to it: the game's prose while a fixture town is founded and played. */
    static final PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-100s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-100s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        sector();
        rows();
        chain();
        acid();
        oldCopper();
        plannerWeighsOldCopper();
        wireWorksEstimate();
        idleWorks();
        flowGoods();
        mineOnTheWorld();
        if (PLAYED) rodMillsPlayed();
        out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============================ 1. the sector ============================ */

    static void sector() {
        out.println("--- 1. the sector on the registry: a works on concentrate, anode, cathode and scrap; the wire works in Manufacturing ---");
        String[] keys = Sectors.KEYS;
        int at = java.util.Arrays.asList(keys).indexOf(Sectors.COPPER_REFINING);
        assertTrue("Sectors.KEYS has Copper Refining after Copper Mining, the twenty-second - wood's Forestry after it since 0.7.138",
                at == 21 && keys[at - 1].equals(Sectors.COPPER_MINING) && keys[at + 1].equals(Sectors.FORESTRY));
        Sectors s = new Sectors(new BuildingManager(), new Markets());
        CopperRefining cr = s.copperRefining();
        assertTrue("...a processing sector found by its saved name, Iron & Steel's group, making cathode, anode, acid and rod of"
                        + " concentrate, anode, cathode and scrap (and its vans, as every sector); cathode its planning good",
                s.byKey(Sectors.COPPER_REFINING) == cr && cr instanceof ProcessingSector && cr.group() == BuildingType.HEAVY_INDUSTRY
                        && java.util.Set.copyOf(cr.goodsMade()).equals(java.util.Set.of(Good.COPPER, Good.ANODE, Good.ACID, Good.COPPER_ROD))
                        && java.util.Set.copyOf(cr.goodsUsed()).equals(java.util.Set.of(Good.VANS, Good.COPPER_CONC, Good.ANODE, Good.COPPER,
                        Good.COPPER_SCRAP))
                        && cr.planningGood() == Good.COPPER);
        assertTrue("...anode and cathode captive - made and used inside it - and nothing else",
                cr.captive(Good.ANODE) && cr.captive(Good.COPPER) && !cr.captive(Good.ACID) && !cr.captive(Good.COPPER_ROD)
                        && !cr.captive(Good.COPPER_CONC) && !cr.captive(Good.COPPER_SCRAP));
        Manufacturing man = s.manufacturing();
        assertTrue("Manufacturing makes wire and cable of rod, appended after its own two goods and two inputs; its planning good still"
                        + " fabricated steel",
                man.isMaker(Good.WIRE_CABLE) && man.isUser(Good.COPPER_ROD)
                        && new java.util.ArrayList<>(man.goodsMade()).equals(java.util.List.of(Good.FABRICATED_STEEL, Good.MACHINERY, Good.WIRE_CABLE))
                        && new java.util.ArrayList<>(man.goodsUsed()).equals(java.util.List.of(Good.VANS, Good.STEEL, Good.LUBRICANTS, Good.COPPER_ROD))
                        && man.planningGood() == Good.FABRICATED_STEEL);
        java.util.Map<Good, java.util.List<String>> users = new java.util.EnumMap<>(Good.class), makers = new java.util.EnumMap<>(Good.class);
        for (Good g : CopperMiningCheck.GOODS) {
            java.util.List<String> u = new java.util.ArrayList<>(), m = new java.util.ArrayList<>();
            for (Sector sec : s.all()) {
                if (sec.isUser(g)) u.add(sec.key());
                if (sec.isMaker(g)) m.add(sec.key());
            }
            users.put(g, u);
            makers.put(g, m);
        }
        report("the buyers (spec 2.12): concentrate the smelters', cathode the mines' leach plants' and the refineries', the rod mills'"
                        + " own; acid the smelters' to the leach plants and gold mill; scrap the scrap refineries'; rod to the wire works; wire and cable to"
                        + " nobody here - it ships until the construction upgrade",
                makers.get(Good.COPPER_CONC).equals(java.util.List.of(Sectors.COPPER_MINING))
                        && users.get(Good.COPPER_CONC).equals(java.util.List.of(Sectors.COPPER_REFINING))
                        && makers.get(Good.COPPER).equals(java.util.List.of(Sectors.COPPER_MINING, Sectors.COPPER_REFINING))
                        && users.get(Good.COPPER).equals(java.util.List.of(Sectors.COPPER_REFINING))
                        && makers.get(Good.ACID).equals(java.util.List.of(Sectors.COPPER_REFINING))
                        && users.get(Good.ACID).equals(java.util.List.of(Sectors.COPPER_MINING, Sectors.GOLD_MINING))
                        && makers.get(Good.COPPER_SCRAP).isEmpty() && users.get(Good.COPPER_SCRAP).equals(java.util.List.of(Sectors.COPPER_REFINING))
                        && users.get(Good.COPPER_ROD).equals(java.util.List.of(Sectors.MANUFACTURING))
                        && makers.get(Good.WIRE_CABLE).equals(java.util.List.of(Sectors.MANUFACTURING)) && users.get(Good.WIRE_CABLE).isEmpty()
                        && Good.WIRE_CABLE.exportable(),
                "users " + users);
    }

    /* ============================ 2. the five rows against the study ============================ */

    /** The rows, by their permanent ids, in the study's 4.3 order: Copper Refining's four and Manufacturing's wire works. */
    static final int[] ROWS = { CopperRefining.SMELTER, CopperRefining.ELECTROLYTIC_REFINERY, CopperRefining.SCRAP_REFINERY,
            CopperRefining.ROD_MILL, Manufacturing.WIRE_CABLE_WORKS };

    /**
     * The Fabrication Shop's all-in cost when the wire works' ground was struck from the shop's ground per D$ of it (0.7.133, I8):
     * D$31,800k at 2025's prices (22,260 cash and 530 of material at 18). MA3 cut the shop's build to its industry's assets a sale
     * (docs/studies/manufacturing-margin.md 7.4, ★3) and left its ground, and the wire works', as they stood.
     */
    static final double SHOP_COST_AT_I8 = PriceLevelCheck.atFounding(31_800)[0];

    /** The study's 4.3: each one's cost, D$ thousands all in. */
    static final double[] STUDY_COSTS = PriceLevelCheck.atFounding(500_000, 180_000, 280_000, 45_000, 110_000); // today's figures, priced at the founding's level (EP1)

    /** ...its posts. */
    static final int[] STUDY_POSTS = { 700, 200, 200, 80, 400 };

    /** ...its draw, kW. */
    static final int[] STUDY_KW = { 13_400, 6_000, 5_500, 1_100, 2_500 };

    /** ...what it makes a month, t. */
    static final Good[][] STUDY_MADE = { { Good.ANODE, Good.ACID }, { Good.COPPER }, { Good.COPPER }, { Good.COPPER_ROD }, { Good.WIRE_CABLE } };
    /** ...and how many tonnes of each, a month. */
    static final double[][] STUDY_MAKES = { { 9_750, 29_700 }, { 9_700 }, { 4_000 }, { 8_000 }, { 2_000 } };

    /** ...and what it takes, t a month. */
    static final Good[] STUDY_FEED = { Good.COPPER_CONC, Good.ANODE, Good.COPPER_SCRAP, Good.COPPER, Good.COPPER_ROD };
    /** ...and how many tonnes of it, a month. */
    static final double[] STUDY_USES = { 33_000, 9_750, 4_400, 8_016, 2_000 };

    /** The study's 4.4 table, % of the cost a month, cases A to D. */
    static final double[][] STUDY_TABLE = { { -0.3, 1.2, 2.7, 1.2 }, { -1.9, 0.8, 3.5, 0.8 }, { 0.0, 2.2, 2.9, 0.7 },
            { -6.7, 2.2, 11.1, 2.2 }, { -0.3, 0.6, 7.9, 7.0 } };

    /** Each row's running cost a month, D$ thousands, backed out of its 4.4 table (its 4.3 gives none): the middle of the range on which all four of its returns round to the table - but the scrap refinery's, from the -0.02% the study states for its case A. */
    static final double[] STUDY_RUNS = PriceLevelCheck.atFounding(5_253, 1_460, 1_776, 846, 4_820); // today's figures, priced at the founding's level (EP1)

    /** The scrap refinery's case A as the study states it (its 4.4: "imported scrap just breaks even (case A, -0.02%)"), and that figure's rounding. */
    static final double STUDY_SCRAP_A = -0.02, STUDY_SCRAP_A_ROUNDING = .005;

    /** The study's rounding: its returns to a tenth of a point. */
    static final double STUDY_ROUNDING = .05;

    static void rows() {
        out.println("\n--- 2. the five rows at parity: the study's 4.3, and its 4.4 table's four cases to its rounding ---");
        BuildingManager b = new BuildingManager();
        b.initializeTemplates();
        UtilitiesHandler founding = new UtilitiesHandler();
        double tariff = founding.getPricerPerWatt(), water = founding.getPricePerWaterUnit();
        java.util.function.ToDoubleFunction<Good> imp = Good::worldImportPrice, exp = Good::worldExportPrice;
        BuildingsTemplate foundry = b.getTemplate(ham.citybuildersim.sectors.HeavyIndustry.ARC_FURNACE),
                shop = b.getTemplateByName("Fabrication Shop");
        double foundryCost = foundry.getCashCost() + BuildingManager.MATERIALS_WORLD_PRICE * foundry.getConstructionMaterials();
        double shopCost = SHOP_COST_AT_I8;
        String[] cases = { "A", "B", "C", "D" };
        double[][] pct = new double[ROWS.length][4];
        for (int r = 0; r < ROWS.length; r++) {
            BuildingsTemplate t = b.getTemplate(ROWS[r]);
            boolean wire = r == 4;
            double cost = t.getCashCost() + BuildingManager.MATERIALS_WORLD_PRICE * t.getConstructionMaterials();
            boolean makes = t.goodsMade().size() == STUDY_MADE[r].length;
            for (int i = 0; i < STUDY_MADE[r].length; i++) makes &= t.makes(STUDY_MADE[r][i]) == STUDY_MAKES[r][i];
            String sector = wire ? Sectors.MANUFACTURING : Sectors.COPPER_REFINING;
            report("the " + t.getName() + " (" + t.getId() + ") is the study's: D$" + String.format("%,.0f", STUDY_COSTS[r] / PriceLevel.FACTOR) + "k all in, "
                            + STUDY_POSTS[r] + " posts, " + String.format("%,d", STUDY_KW[r]) + " kW, its 4.3 makes of "
                            + String.format("%,.0f", STUDY_USES[r]) + " t of " + STUDY_FEED[r].label().toLowerCase() + "; " + sector
                            + "'s, HEAVY_INDUSTRY, dated 1900, on no site",
                    PriceLevelCheck.sameMoney(cost, STUDY_COSTS[r]) && t.getTotalJobs() == STUDY_POSTS[r] && t.getElectricityConsumption() == STUDY_KW[r] && makes
                            && t.uses(STUDY_FEED[r]) == STUDY_USES[r] && t.goodsUsed().size() == 1 && sector.equals(t.getSector())
                            && t.getCategory() == BuildingType.HEAVY_INDUSTRY && t.getSince() == 1900 && t.site() == null && t.getGen() == 0,
                    String.format("cash %,.0f + 18 x %,d material", t.getCashCost(), t.getConstructionMaterials()));
            double tonnes = STUDY_USES[r];
            for (double m : STUDY_MAKES[r]) tonnes += m;
            boolean cathode = t.makes(Good.COPPER) > 0;
            double sqFt = wire ? STUDY_COSTS[r] * shop.getLandSqFt() / shopCost : STUDY_COSTS[r] * foundry.getLandSqFt() / foundryCost;
            report("...its ground " + (wire ? "the Fabrication Shop's" : "the Steel Foundry's") + " per D$ of cost, its road load its tonnes in and"
                            + " out at the Foundry's 110 for 2,520 t, and " + (cathode ? "three months of cathode in its yard" : "no yard"),
                    Math.abs(t.getLandSqFt() - sqFt) <= .5 && t.getRoadLoad() == Math.round(tonnes * foundry.getRoadLoad() / 2_520)
                            && t.getStock() == (cathode ? 3 * t.makes(Good.COPPER) : 0),
                    String.format("%,.0f sq ft, road %,.0f, stock %,.0f", t.getLandSqFt(), t.getRoadLoad(), t.getStock()));
            double wages = 0;
            for (JobType j : JobType.values()) wages += t.getJobs(j) * PayTier.wageOf(j);
            double running = wages + t.getElectricityConsumption() * tariff + t.getWaterConsumption() * water;
            report("its consumables are its running cost less its wages, power and water" + (wire ? " - the cable's insulation" : ""),
                    Math.abs(t.getConsumables() - (STUDY_RUNS[r] - running)) < 1e-9,
                    String.format("%,.2f = %,.0f - %,.2f", t.getConsumables(), STUDY_RUNS[r], running));
            boolean all = true;
            StringBuilder got = new StringBuilder();
            for (SpreadPlanner.Case c : SpreadPlanner.Case.values()) {
                pct[r][c.ordinal()] = 100 * SpreadPlanner.caseEarns(t, c, imp, exp, running, 0, 1, tariff) / cost;
                all &= Math.abs(pct[r][c.ordinal()] - STUDY_TABLE[r][c.ordinal()]) <= STUDY_ROUNDING + 1e-9;
                got.append(String.format("%s %.3f%%  ", cases[c.ordinal()], pct[r][c.ordinal()]));
            }
            report("...its four cases are the study's 4.4 to its rounding: " + java.util.Arrays.toString(STUDY_TABLE[r]) + "%", all,
                    got.toString().trim());
        }
        int a = SpreadPlanner.Case.A.ordinal(), bb = SpreadPlanner.Case.B.ordinal(), cc = SpreadPlanner.Case.C.ordinal();
        report("the study's 4.4: the smelter loses on imported concentrate (case A), so the rule never builds one without a mine - on the"
                        + " city's own concentrate it earns (B)", pct[0][a] < 0 && pct[0][bb] > 0,
                String.format("A %.3f%%, B %.3f%%", pct[0][a], pct[0][bb]));
        report("...imported scrap just breaks even: the scrap refinery's case A the study's -0.02%", Math.abs(pct[2][a] - STUDY_SCRAP_A)
                <= STUDY_SCRAP_A_ROUNDING, String.format("%.4f%%", pct[2][a]));
        report("...the rod mill's 11% in case C, a thin premium on a big tonnage; the wire works built to replace imports (C) far past"
                        + " exporting (B)",
                Math.abs(pct[3][cc] - 11.1) <= STUDY_ROUNDING && pct[4][cc] > 10 * pct[4][bb] && pct[4][bb] > 0,
                String.format("rod C %.3f%%; wire C %.3f%%, B %.3f%%", pct[3][cc], pct[4][cc], pct[4][bb]));
        BuildingsTemplate scrap = b.getTemplate(CopperRefining.SCRAP_REFINERY);
        java.util.Map<Integer, java.util.Map<Good, Double>> takers = new java.util.TreeMap<>();
        for (BuildingsTemplate t : b.getTemplates()) if (!t.oldMetalTaken().isEmpty()) takers.put(t.getId(), t.oldMetalTaken());
        report("the scrap refinery takes the city's old copper, its whole feed - oldMetal COPPER 4,400 t a month, its scrap's tonnes; it and"
                        + " the Scrap Yard the only takers of old metal",
                scrap.oldMetal(Good.COPPER) == scrap.uses(Good.COPPER_SCRAP) && scrap.oldMetal(Good.STEEL) == 0
                        && takers.keySet().equals(java.util.Set.of(ham.citybuildersim.sectors.HeavyIndustry.SCRAP_YARD, CopperRefining.SCRAP_REFINERY)),
                takers.toString());
        BuildingsTemplate smelter = b.getTemplate(CopperRefining.SMELTER);
        assertTrue("the heavy plants' posts 54/35/9/2 by largest remainder: the smelter's 700 are 378/245/63/14",
                smelter.getJobs(JobType.NO_DIPLOMA) == 378 && smelter.getJobs(JobType.DIPLOMA) == 245
                        && smelter.getJobs(JobType.COLLEGE_ENGINEERING) == 63 && smelter.getJobs(JobType.UNIV_SCIENCE) == 14);
    }

    /* ============================ 3. the chain by its ratios ============================ */

    /** The acid a smelter makes a tonne of concentrate: 0.9 t (the study's 4.1, [K27]). */
    static final double ACID_A_TONNE = .9;

    static void chain() {
        out.println("\n--- 3. the chain by its ratios: concentrate to anode to cathode to rod to wire, anode and cathode captive ---");
        BuildingManager tb = new BuildingManager();
        tb.initializeTemplates();
        BuildingsTemplate smelter = tb.getTemplate(CopperRefining.SMELTER), refinery = tb.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY),
                rod = tb.getTemplate(CopperRefining.ROD_MILL), wire = tb.getTemplate(Manufacturing.WIRE_CABLE_WORKS);
        assertTrue("the rows' ratios: 33,000 t of concentrate into 9,750 t of anode and 0.9 t of acid a tonne; the anode into 9,700 t of"
                        + " cathode; 8,016 t of cathode into 8,000 t of rod; 2,000 t of rod into 2,000 t of wire and cable",
                smelter.makes(Good.ACID) == ACID_A_TONNE * smelter.uses(Good.COPPER_CONC) && refinery.uses(Good.ANODE) == smelter.makes(Good.ANODE)
                        && refinery.makes(Good.COPPER) == 9_700 && rod.uses(Good.COPPER) == 8_016 && rod.makes(Good.COPPER_ROD) == 8_000
                        && wire.uses(Good.COPPER_ROD) == wire.makes(Good.WIRE_CABLE));
        Game g = CopperMiningCheck.copperTown("copperrefiningcheck-chain", 0);
        // ...on the goods' literals (the premise is a fixed world price, as in 8 and 9): on the world file's band under Random the rod mill's inputs
        // cost more than its rod nets abroad in the calendar's first months (EP1: 0.0664 against 0.0649 in 1900's draws), and a works orders nothing it
        // loses on (THE ORDER, FL1), so the chain this section stands made nothing; at the literals rod nets 10.25 to the cathode's 10.02 in it.
        g.playOnLiterals();
        BuildingManager b = g.getBuildingManager();
        CopperRefining cr = g.getSectors().copperRefining();
        Manufacturing man = g.getSectors().manufacturing();
        quietly(() -> {
            b.addStack(b.getTemplate(CopperRefining.SMELTER), 1, true);
            b.addStack(b.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY), 1, true);
            b.addStack(b.getTemplate(CopperRefining.ROD_MILL), 1, true);
            b.addStack(b.getTemplate(Manufacturing.WIRE_CABLE_WORKS), 1, true);
        });
        MaterialsCheck.handWorkers(g);
        quietly(() -> g.simulateMonths(2));
        Sector.Output anode = cr.outputRow(Good.ANODE), cathode = cr.outputRow(Good.COPPER), rods = cr.outputRow(Good.COPPER_ROD);
        // The month's rate is the sector's, one for all its works: so the chain is read by its ratios, each made at that one rate.
        double r = anode == null ? 0 : anode.captive / 9_750;
        report("fixture: a smelter, a refinery and a rod mill standing beside a wire works, two months on: the smelter's anode all to the"
                        + " refinery, captive - the smelter's 9,750 t and the refinery's 9,750 at the sector's rate - none to the market",
                r > 0 && anode.produced < 1e-6 && cr.inputRow(Good.ANODE) != null
                        && cr.inputRow(Good.ANODE).bid <= .05 * cr.inputRow(Good.ANODE).needed,
                anode == null ? "none" : String.format("rate %.4f: %,.1f t captive, %,.1f t to market", r, anode.captive, anode.produced));
        // ...cathode is stockable, made into the yard after the clearing (Markets' step 4), at the rate the sector runs at by then.
        double r4 = cathode == null ? 0 : cathode.captive / 8_016;
        report("...the refinery's cathode to the rod mill first, captive: min of its 9,700 t and the mill's 8,016 at the rate; the rest to"
                        + " its yard or abroad",
                cathode != null && r4 > 0 && Math.abs(cathode.planned + cathode.exportBound + cathode.idled - (9_700 - 8_016) * r4) < 1e-6,
                cathode == null ? "none" : String.format("%,.1f t captive, %,.1f made for the market", cathode.captive,
                        cathode.planned + cathode.exportBound + cathode.idled));
        Sector.Input rodIn = man.inputRow(Good.COPPER_ROD);
        report("...the rod mill's 8,000 t of rod at the rate to the market: what the wire works bid sold at home, the rest shipped",
                rods != null && rodIn != null && Math.abs(rods.produced - 8_000 * r) < 1e-6 && rodIn.bid > 0
                        && Math.abs(rods.soldLocal - Math.min(rods.produced, rodIn.bid)) < 1e-6 && Math.abs(rods.exported - (rods.produced - rods.soldLocal)) < 1e-6,
                rods == null ? "none" : String.format("%,.1f t made, %,.1f sold at home, %,.1f shipped", rods.produced, rods.soldLocal, rods.exported));
        Sector.Output wires = man.outputRow(Good.WIRE_CABLE);
        report("...and the wire works' wire and cable, a tonne a tonne of rod, nobody here buying it, all shipped",
                wires != null && wires.produced > 0 && wires.soldLocal == 0 && Math.abs(wires.exported - wires.produced) < 1e-6,
                wires == null ? "none" : String.format("%,.1f t made, %,.1f shipped", wires.produced, wires.exported));
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        report("the month's money audit closes", audit != null && audit.relative() < 1e-4,
                audit == null ? "none" : String.format("residual %.3g of what moved", audit.relative()));
    }

    /* ============================ 4. the smelter's acid sold, the leach plant's bought ============================ */

    static void acid() {
        out.println("\n--- 4. the smelter's acid sold, the leach plant's bought at home, the rest shipped ---");
        Game g = CopperMiningCheck.copperTown("copperrefiningcheck-acid", 0);
        // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, diagnostic - see the batch notes; OP1): the books line below needs the leach plant to buy its
        // acid at home alone, in the third month of a city that taxes and pays its wage floor from its first; until OP1 a 1900 city on history's
        // dates had neither until 1916-1918, and in the suite's first read of it every clause the line prints held (D$0.7k bought at home, D$0.7k
        // sold at home, D$5.0k abroad) and the one it does not print, nothing bought abroad, did not. Since OP1 every lever is open from the
        // founding, and the defaults are put back (reset()) before a month.
        g.getEconomyManager().getTaxPolicy().reset();
        // ...on the goods' literals, as 3: on the world file's band under Random the smelter alone on landed concentrate nets less for its anode than
        // the concentrate costs it less the acid (EP1, the draws of 1900: 0.0610 against 0.0670, the study's case A), and a works orders nothing it
        // loses on (THE ORDER, FL1), so it made no acid for the leach plant to buy.
        g.playOnLiterals();
        BuildingManager b = g.getBuildingManager();
        CopperRefining cr = g.getSectors().copperRefining();
        CopperMining cm = g.getSectors().copperMining();
        quietly(() -> {
            b.addStack(b.getTemplate(CopperRefining.SMELTER), 1, true);
            b.addStack(b.getTemplate(CopperMining.LEACH_PLANT), 1, true);
        });
        MaterialsCheck.handWorkers(g);
        quietly(() -> g.simulateMonths(2));
        Sector.Output acid = cr.outputRow(Good.ACID), anode = cr.outputRow(Good.ANODE);
        Sector.Input wants = cm.inputRow(Good.ACID);
        double rate = anode == null ? 0 : anode.produced / 9_750;
        report("fixture: a smelter beside a leach plant, two months on: the smelter made 29,700 t of acid to its 9,750 of anode, the"
                        + " leach plant's bid sold to it at home, the rest shipped",
                rate > 0 && acid != null && wants != null && wants.bid > 0 && Math.abs(acid.produced - 29_700 * rate) < 1e-6
                        && Math.abs(acid.soldLocal - Math.min(acid.produced, wants.bid)) < 1e-6
                        && Math.abs(acid.exported - (acid.produced - acid.soldLocal)) < 1e-6,
                acid == null ? "none" : String.format("rate %.4f: %,.1f t made, %,.1f sold at home, %,.1f shipped", rate, acid.produced,
                        acid.soldLocal, acid.exported));
        quietly(() -> g.simulateMonths(1));
        Sector.Split bought = cm.statement().bought.get(Good.ACID), sold = cr.statement().sold.get(Good.ACID);
        report("...on the books (struck at the next month's top): Copper Mining bought acid at home, Copper Refining sold it at home and"
                        + " abroad",
                bought != null && bought.atHome > 0 && bought.abroad == 0 && sold != null && sold.atHome > 0 && sold.abroad > 0,
                bought == null || sold == null ? "none" : String.format("bought D$%,.1fk; sold D$%,.1fk at home, D$%,.1fk abroad",
                        bought.atHome, sold.atHome, sold.abroad));
    }

    /* ============================ 5. old copper ============================ */

    static void oldCopper() {
        out.println("\n--- 5. the city's old copper: from cars and demolitions, bought by a scrap refinery at 70% of scrap's export, the rest landfill ---");
        OldMetal pool = new OldMetal();
        BuildingManager tb = new BuildingManager();
        tb.initializeTemplates();
        BuildingsTemplate house = tb.getTemplateByName("House");
        pool.carsScrapped(1_000);
        double cars = pool.copper().available();
        pool.demolished(house, 2, Sectors.REAL_ESTATE);
        double fromHouses = pool.copper().available() - cars;
        report("a thousand cars scrapped leave 23 kg of copper each at 85%, and two Houses pulled down 0.1 t a unit of their material at"
                        + " 85%, the owner's to sell, in the copper's pool",
                Math.abs(cars - 1_000 * OldMetal.COPPER_A_CAR * OldMetal.RECOVERY) < 1e-9
                        && Math.abs(fromHouses - 2 * house.getConstructionMaterials() * OldMetal.COPPER_A_MATERIALS_UNIT * OldMetal.RECOVERY) < 1e-9
                        && pool.copper().availableFrom(Trade.HOUSEHOLDS) == cars
                        && Math.abs(pool.copper().availableFrom(Sectors.REAL_ESTATE) - fromHouses) < 1e-9,
                String.format("%,.2f t from cars, %,.2f t from the houses", cars, fromHouses));
        assertTrue("...beside the steel's pool, which is as it was: 0.9 t a car and 0.3 t a unit, at 85%",
                Math.abs(pool.available() - (1_000 * OldMetal.STEEL_A_CAR + 2 * house.getConstructionMaterials() * OldMetal.STEEL_A_MATERIALS_UNIT)
                        * OldMetal.RECOVERY) < 1e-9 && pool.steel().available() == pool.available());
        OldMetal back = new OldMetal();
        back.restore(pool.state());
        OldMetal.State older = pool.state();
        older.copper = null;
        OldMetal before = new OldMetal();
        before.restore(older);
        assertTrue("its state carries the copper beside the steel, and reads back the same; a state with none (a save from before 0.7.133)"
                        + " reads none",
                back.copper().available() == cars + fromHouses && back.available() == pool.available()
                        && before.copper().available() == 0 && before.available() == pool.available());

        // A town with a Scrap Copper Refinery, handed old copper from the households and a sector.
        Game g = CopperMiningCheck.copperTown("copperrefiningcheck-oldcopper", 0);
        BuildingManager b = g.getBuildingManager();
        CopperRefining cr = g.getSectors().copperRefining();
        quietly(() -> b.addStack(b.getTemplate(CopperRefining.SCRAP_REFINERY), 1, true));
        MaterialsCheck.handWorkers(g);
        quietly(() -> g.simulateMonths(1));
        double handed = 6_000;
        g.getOldMetal().carsScrapped(handed / 2 / OldMetal.COPPER_A_CAR / OldMetal.RECOVERY);
        g.getOldMetal().copper().arise(OldMetal.Source.DEMOLITIONS, Sectors.MANUFACTURING, handed / 2 / OldMetal.RECOVERY);
        quietly(() -> g.simulateMonths(1));
        OldMetal.Pool cu = g.getOldMetal().copper();
        Sector.Input scrap = cr.input(Good.COPPER_SCRAP);
        double price = OldMetal.PAY_SHARE * g.getMarkets().get(Good.COPPER_SCRAP).exportPrice();
        report("fixture: a Scrap Copper Refinery standing, 6,000 t of old copper handed it - half the households' cars', half a sector's:"
                        + " it bought its intake at the rate the month's flow goods were made at, the rest to landfill",
                cu.lastArisen() >= handed - 1e-6 && cu.lastBought() > 0 && cu.lastBought() <= scrap.needed + 1e-6
                        && cu.lastBought() >= .95 * scrap.needed && Math.abs(cu.lastLandfill() - (cu.lastArisen() - cu.lastBought())) < 1e-6,
                String.format("needed %,.1f t: %,.1f t arose, %,.1f bought, %,.1f to landfill", scrap.needed, cu.lastArisen(), cu.lastBought(),
                        cu.lastLandfill()));
        report("...at PAY_SHARE of COPPER_SCRAP's export price, from each seller pro rata",
                Math.abs(cu.lastPrice() - price) < 1e-9 && Math.abs(cu.lastPaidTotal() - cu.lastBought() * price) < 1e-6
                        && cu.lastPaid().containsKey(Trade.HOUSEHOLDS) && cu.lastPaid().containsKey(Sectors.MANUFACTURING),
                String.format("D$%.4fk a tonne, D$%,.1fk paid: %s", cu.lastPrice(), cu.lastPaidTotal(), cu.lastPaid()));
        report("...and its bid for scrap its need at the clearing past the old copper it took - next to none, the old copper covering"
                        + " it all but what its vans' arrival added to its rate since",
                Math.abs(scrap.bid - Math.max(0, scrap.needed - cu.lastBought())) < 1e-6 && scrap.bid < .05 * scrap.needed,
                String.format("bid %,.1f t of %,.1f needed", scrap.bid, scrap.needed));
        quietly(() -> g.simulateMonths(1));
        Sector.Statement st = cr.statement();
        double line = st.otherInputs.getOrDefault(OldMetal.LINE, 0.0), households = st.purchasesBySupplier.getOrDefault(Trade.HOUSEHOLDS, 0.0);
        double sold = g.getSectors().manufacturing().statement().otherParts.getOrDefault(OldMetal.SOLD, 0.0);
        report("...on the books at the next strike: its input line \"Old metal\" what it paid, the households' part billed by them, the"
                        + " sector's sale its other revenue",
                line > 0 && households > 0 && sold > 0 && Math.abs(line - households - sold) < .01,
                String.format("D$%,.1fk: households D$%,.1fk, Manufacturing D$%,.1fk", line, households, sold));
        // ...and less old copper than its intake: retain the no-demand,
        // loss-making imported-scrap premise (CPB1), and use the paid feed.
        g.getOldMetal().carsScrapped(500 / OldMetal.COPPER_A_CAR / OldMetal.RECOVERY);
        quietly(() -> g.simulateMonths(1));
        Sector.Input scrap2 = cr.input(Good.COPPER_SCRAP);
        Sector.Output recycled = cr.outputRow(Good.COPPER);
        BuildingsTemplate scrapWorks = b.getTemplate(CopperRefining.SCRAP_REFINERY);
        double used = (recycled.produced + recycled.exportBound + recycled.captive)
                * scrapWorks.uses(Good.COPPER_SCRAP) / scrapWorks.makes(Good.COPPER);
        report("with less old copper than its intake it buys and makes all of it, nothing to landfill or loss-making imported scrap",
                cu.lastLandfill() == 0 && near(cu.lastBought(), cu.lastArisen()) && cu.lastArisen() < scrap2.needed
                        && cr.flowCostPerUnit(Good.COPPER) > g.getMarkets().get(Good.COPPER).netExportPrice()
                        && g.getMarkets().get(Good.COPPER).getDemand() == 0 && near(scrap2.bid, 0) && near(used, cu.lastBought()),
                String.format("%,.9f t bought of %,.9f arose, %,.9f landfill; %,.9f used; %,.1f bid of %,.1f needed; demand %.9f, cost %.9f, sale %.9f",
                        cu.lastBought(), cu.lastArisen(), cu.lastLandfill(), used, scrap2.bid, scrap2.needed,
                        g.getMarkets().get(Good.COPPER).getDemand(), cr.flowCostPerUnit(Good.COPPER), g.getMarkets().get(Good.COPPER).netExportPrice()));
        MoneyAudit.Result audit = g.getLastMoneyAudit();
        report("the month's money audit closes (MoneyCheck holds its old-metal lines over two years)", audit != null && audit.relative() < 1e-4,
                audit == null ? "none" : String.format("residual %.3g of what moved", audit.relative()));
        // REV-CPB1-1: retain the loss case above, then cause a positive market
        // remainder in the same town. On a fixed profitable band, 500 t of
        // recovered copper covers only part of the run: bid() must buy the rest.
        g.playOnLiterals();
        GoodsMarket cathode = g.getMarkets().get(Good.COPPER);
        double sale = 2 * cr.flowCostPerUnit(Good.COPPER);
        cathode.setWorldPrices(sale * 2, sale);
        g.getOldMetal().carsScrapped(500 / OldMetal.COPPER_A_CAR / OldMetal.RECOVERY);
        quietly(() -> g.simulateMonths(1));
        Sector.Input remainder = cr.inputRow(Good.COPPER_SCRAP);
        Sector.Output paying = cr.outputRow(Good.COPPER);
        double marketNeed = remainder.needed - cu.lastBought();
        report("the same town on profitable cathode has a positive scrap remainder after 500 t of recovered copper",
                near(cu.lastBought(), 500) && marketNeed > 0
                        && cr.flowCostPerUnit(Good.COPPER) < cathode.netExportPrice(),
                String.format("old %.1f t; remainder %.1f t; cost %.6f, sale %.6f", cu.lastBought(), marketNeed,
                        cr.flowCostPerUnit(Good.COPPER), cathode.netExportPrice()));
        report("...it bids and buys its full positive market remainder, not just the recovered copper",
                remainder.bid > 0 && near(remainder.bid, marketNeed)
                        && near(remainder.boughtLocal + remainder.imported, marketNeed),
                String.format("needed %.9f, old %.9f, bid %.9f, bought %.9f", remainder.needed, cu.lastBought(), remainder.bid,
                        remainder.boughtLocal + remainder.imported));
        double payingUsed = (paying.produced + paying.exportBound + paying.captive)
                * scrapWorks.uses(Good.COPPER_SCRAP) / scrapWorks.makes(Good.COPPER);
        report("...the actual cathode uses the recovered copper and the market remainder at the same recipe ratio",
                near(payingUsed, cu.lastBought() + remainder.boughtLocal + remainder.imported)
                        && near(payingUsed, remainder.needed),
                String.format("used %.9f t; needed %.9f t", payingUsed, remainder.needed));
        // With no refinery standing it all goes to landfill.
        Game none = CopperMiningCheck.copperTown("copperrefiningcheck-landfill", 0);
        none.getOldMetal().carsScrapped(1_000 / OldMetal.COPPER_A_CAR / OldMetal.RECOVERY);
        quietly(() -> none.simulateMonths(1));
        OldMetal.Pool nc = none.getOldMetal().copper();
        assertTrue("...and with no scrap refinery standing the month's old copper all goes to landfill, nobody paid",
                nc.lastArisen() >= 1_000 - 1e-6 && nc.lastBought() == 0 && nc.lastLandfill() == nc.lastArisen() && nc.lastPaidTotal() == 0);
    }

    /* ============================ 6. the planner weighs the old copper ============================ */

    static void plannerWeighsOldCopper() {
        out.println("\n--- 6. the planner weighs one more scrap refinery on the old copper past what those standing take ---");
        Game g = CopperMiningCheck.copperTown("copperrefiningcheck-weigh", 0);
        CopperRefining cr = g.getSectors().copperRefining();
        BuildingManager b = g.getBuildingManager();
        MaterialsCheck.handWorkers(g);
        BusinessInvestment plans = g.getBusinessInvestment();
        BuildingsTemplate t = b.getTemplate(CopperRefining.SCRAP_REFINERY);
        quietly(() -> g.simulateMonths(1));
        SpreadPlanner.Values plain = SpreadPlanner.values(g.getMarkets());
        double none = cr.appraise(t, plans).earns();
        report("fixture: a town, its own few cars' old copper: one more refinery weighed on it and the market's scrap",
                cr.spareOldCopper() == g.getOldMetal().copper().lastArisen() && none == weigh(cr, t, oldValues(plain, cr.spareOldCopper(),
                        cr.oldCopperPrice()), plans, g).earns(),
                String.format("%,.2f t arose: D$%,.1fk a month", g.getOldMetal().copper().lastArisen(), none));
        g.getOldMetal().carsScrapped(3_000 / OldMetal.COPPER_A_CAR / OldMetal.RECOVERY);
        quietly(() -> g.simulateMonths(1));
        double spare = cr.spareOldCopper(), price = cr.oldCopperPrice();
        plain = SpreadPlanner.values(g.getMarkets());
        double earns = cr.appraise(t, plans).earns();
        double byHand = weigh(cr, t, oldValues(plain, spare, price), plans, g).earns(), market = weigh(cr, t, plain, plans, g).earns();
        report("3,000 t of old copper arisen, no refinery standing: one more weighs it at PAY_SHARE of scrap's export price and the rest"
                        + " of its scrap at the market's, to the bit - more than on the market's scrap alone",
                spare >= 3_000 - 1e-6 && earns == byHand && earns > market,
                String.format("%,.1f t spare at D$%.4fk: D$%,.1fk a month, D$%,.1fk on the market's", spare, price, earns, market));
        quietly(() -> b.addStack(t, 1, true));
        assertTrue("...with one standing it takes its 4,400 t first: one more is weighed on what is left past them, the last on what"
                        + " the others leave it",
                cr.spareOldCopper() == Math.max(0, g.getOldMetal().copper().lastArisen() - 4_400)
                        && cr.leftForTheLast() == Math.min(4_400, g.getOldMetal().copper().lastArisen()));
    }

    /** The planner's values with `spare` t of old copper at `price` in front of the market's scrap (CopperRefining, THE OLD COPPER), built by hand. */
    static SpreadPlanner.Values oldValues(SpreadPlanner.Values plain, double spare, double price) {
        return new SpreadPlanner.Values() {
            @Override public double out(Good gd, double u) { return plain.out(gd, u); }
            @Override public double in(Good gd, double u) {
                if (gd != Good.COPPER_SCRAP || !(spare > 0) || !(price > 0)) return plain.in(gd, u);
                double old = Math.min(u, spare);
                return old * price + plain.in(gd, u - old);
            }
        };
    }

    /** One works of `cr` weighed at `v`, as ProcessingSector weighs it: its freight in its earnings and its vans in its cost, at the rate the frame weighs one new works at (city.rate(unit), OE1: a first plant's own in a sector with nothing running). */
    static SpreadPlanner.Candidate weigh(CopperRefining cr, BuildingsTemplate t, SpreadPlanner.Values v, BusinessInvestment plans, Game g) {
        SpreadPlanner.City city = cr.planner().city(cr, plans, g);
        return ProcessingSector.estimate(t, v, city, cr.exchangeFactor(), cr.tariff(), null, 1,
                ProcessingSector.freightRunning(t, v, city.rate(city.unit(t)), cr.legPrice()), ProcessingSector.fleetCapital(t, v));
    }

    /* ============================ 7. the wire works' estimate ============================ */

    static void wireWorksEstimate() {
        out.println("\n--- 7. the Wire & Cable Works weighed with its insulation and its freight; Manufacturing's older rows with their legs, as every maker, and their consumables (MA3) ---");
        Game g = CopperMiningCheck.copperTown("copperrefiningcheck-wire", 0);
        Manufacturing man = g.getSectors().manufacturing();
        BuildingManager b = g.getBuildingManager();
        MaterialsCheck.handWorkers(g);
        quietly(() -> g.simulateMonths(1));
        BusinessInvestment plans = g.getBusinessInvestment();
        BuildingsTemplate wire = b.getTemplate(Manufacturing.WIRE_CABLE_WORKS), shop = b.getTemplateByName("Fabrication Shop");
        double rate = BusinessInvestment.operatingRateOf(man.getOperatingRate());
        double factor = g.getMarkets().getExchangeRate(), tariff = g.getEconomyManager().getPricePerWatt();
        double expect = plans.estimatedMakerProfit(man, wire) - SpreadPlanner.ownCosts(wire, rate, factor, tariff)
                - ProcessingSector.freightRunning(wire, SpreadPlanner.values(g.getMarkets()), rate, man.legPrice());
        double got = man.estimatedMonthlyProfit(wire, plans);
        report("the wire works' estimate: the maker's, less its insulation (its consumables) at the exchange factor and its freight, to the"
                        + " bit - what the plan and Game.consider() read",
                got == expect && SpreadPlanner.ownCosts(wire, rate, factor, tariff) > 0,
                String.format("D$%,.1fk a month; the maker's alone D$%,.1fk", got, plans.estimatedMakerProfit(man, wire)));
        // ...weighed with its city legs as every maker is since FR2's gate round (Sector.estimatedMonthlyProfit()), and since MA3 with its
        // other purchases, its industry's less its recipe's goods (docs/studies/manufacturing-margin.md 7.4), as the wire works' insulation.
        double legs = ProcessingSector.cityLegs(shop, rate, man.legPrice());
        double others = SpreadPlanner.ownCosts(shop, rate, factor, tariff);
        report("...and a Fabrication Shop's, which buys its industry's other purchases since MA3, the maker's estimate less its consumables at"
                        + " the exchange factor and its city legs, to the bit",
                shop.getConsumables() > 0 && others > 0 && legs > 0
                        && man.estimatedMonthlyProfit(shop, plans) == plans.estimatedMakerProfit(man, shop) - others - legs,
                String.format("D$%,.1fk a month; its consumables D$%,.1fk, its legs D$%,.1fk", man.estimatedMonthlyProfit(shop, plans), others, legs));
    }

    /* ============================ 8. a works buys inputs only for what it makes ============================ */

    /**
     * A copper town on the goods' literals (Game.playOnLiterals(): the premise is a fixed world price) with the works standing and, where the
     * cathode's export price is given, that price set on its market (nothing resets it on a city that plays on the literals), two months settled.
     */
    static Game copperWorks(String label, int smelters, int refineries, int rodMills, double cathodeExport) {
        Game g = CopperMiningCheck.copperTown(label, 0);
        g.playOnLiterals();
        if (Double.isFinite(cathodeExport)) g.getMarkets().get(Good.COPPER).setWorldPrices(Good.COPPER.worldImportPrice(), cathodeExport);
        BuildingManager b = g.getBuildingManager();
        quietly(() -> {
            if (smelters > 0) b.addStack(b.getTemplate(CopperRefining.SMELTER), smelters, true);
            if (refineries > 0) b.addStack(b.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY), refineries, true);
            if (rodMills > 0) b.addStack(b.getTemplate(CopperRefining.ROD_MILL), rodMills, true);
        });
        MaterialsCheck.handWorkers(g);
        quietly(() -> g.simulateMonths(2));
        return g;
    }

    /** One month with the cathode shed put back at the dump line first: the condition caused again each month, not waited for. */
    static void holdAndRun(Game g, CopperRefining cr) {
        cr.setStock(Good.COPPER, cr.getStockCapacity(Good.COPPER) * Sector.DUMP_THRESHOLD);
        quietly(() -> g.simulateMonths(1));
    }

    /** Whether a number is within a relative hair of another (a month's figures are sums of products). */
    static boolean near(double a, double b) {
        return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.max(Math.abs(a), Math.abs(b)));
    }

    static void idleWorks() {
        out.println("\n--- 8. a works buys inputs only for what it makes: the idle refinery orders no anode, and does not swallow its smelter's ---");
        BuildingManager tb = new BuildingManager();
        tb.initializeTemplates();
        BuildingsTemplate refinery = tb.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY);
        double anodePerCathode = refinery.uses(Good.ANODE) / refinery.makes(Good.COPPER);

        // (a) the found case: a refinery on imported anode, its shed full to the dump line, its cathode under what a unit costs to make and to ship.
        Game g = copperWorks("copperrefiningcheck-idle", 0, 1, 0, Double.NaN);
        CopperRefining cr = g.getSectors().copperRefining();
        double pantryBefore = cr.getPantry(Good.ANODE);
        holdAndRun(g, cr);
        Sector.Output cu = cr.outputRow(Good.COPPER);
        Sector.Input anodeIn = cr.inputRow(Good.ANODE);
        GoodsMarket cathode = g.getMarkets().get(Good.COPPER);
        double marginal = cr.getMarginalCostPerUnit(Good.COPPER);
        double dumpLine = cr.getStockCapacity(Good.COPPER) * Sector.DUMP_THRESHOLD;
        report("fixture (a): an Electrolytic Refinery on imported anode, the shed held at the dump line: the whole shed withheld, none offered,"
                        + " the cathode's price and its net export price both under what a unit costs to make",
                cr.getOperatingRate() > 0 && cu != null && anodeIn != null && near(cu.withheld, dumpLine) && cu.offered == 0
                        && cathode.getLocalPrice() < marginal && cathode.netExportPrice() < marginal,
                cu == null ? "none" : String.format("rate %.4f; withheld %,.0f of %,.0f t; price %.4f, net export %.4f, marginal cost %.4f",
                        cr.getOperatingRate(), cu.withheld, dumpLine, cathode.getLocalPrice(), cathode.netExportPrice(), marginal));
        double received = anodeIn == null ? 0 : anodeIn.boughtLocal + anodeIn.imported;
        double made = cu == null ? 0 : cu.produced + cu.exportBound + cu.captive;
        double used = made * anodePerCathode;
        double pantry = cr.getPantry(Good.ANODE) - pantryBefore;
        report("(a) every unit of anode it bought this month was made into cathode (which the yard then holds or writes off) or went to a pantry,"
                        + " none was lost",
                near(received, used + pantry),
                String.format("bought %,.1f t; made %,.1f t of cathode (%,.1f t of anode); pantry %+,.1f t", received, made, used, pantry));
        report("...and in this case it orders no anode and makes no cathode",
                anodeIn != null && cu != null && anodeIn.bid == 0 && received == 0 && cu.produced == 0 && cu.exportBound == 0,
                anodeIn == null || cu == null ? "none" : String.format("ordered %,.1f t of anode of its %,.1f; made %,.1f t of cathode, idled %,.1f",
                        anodeIn.bid, anodeIn.needed, cu.produced + cu.exportBound, cu.idled));

        // (d) the books, struck a month on (a statement describes the month before): the same shed held once more, then the accounts read.
        double madeThen = made, marginalThen = marginal;
        holdAndRun(g, cr);
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double gdp = g.getEconomyManager().getMonthGdp();
        double consumables = cr.statement().otherInputs.getOrDefault(Sector.CONSUMABLES, 0.0);
        double inputImports = cr.statement().imports - consumables;
        double rest = na.getTotalImports() - inputImports;
        report("(d) the books lose nothing: what the works' input imports came to in the accounts is matched by the cathode it made, at no more"
                        + " than a unit costs to make",
                inputImports <= madeThen * marginalThen + 1e-6,
                String.format("input imports D$%,.1f; made %,.1f t at D$%.4f; consumables D$%,.1f", inputImports, madeThen, marginalThen, consumables));
        report("...so the month's GDP (C + Iconstr + Istock + G + NX) is not below what C + G alone would make it, less the rest of the imports line",
                gdp + rest >= na.getConsumption() + na.getGovernment() - 1e-6,
                String.format("GDP D$%,.1f; C D$%,.1f + G D$%,.1f; Istock D$%,.1f; the rest of the imports D$%,.1f", gdp, na.getConsumption(),
                        na.getGovernment(), na.getInvestmentInventories(), rest));

        // (b) the shared pool: one smelter, two refineries (the smelter's anode covers half their need), the cathode's export price low enough
        // that the refineries' marginal cost, the anode they must buy included, is over it.
        Game pool = copperWorks("copperrefiningcheck-pool", 1, 2, 0, 3.0 * PriceLevel.FACTOR);
        CopperRefining pr = pool.getSectors().copperRefining();
        holdAndRun(pool, pr);
        Sector.Output pcu = pr.outputRow(Good.COPPER), panode = pr.outputRow(Good.ANODE);
        GoodsMarket pcathode = pool.getMarkets().get(Good.COPPER);
        double pmarginal = pr.getMarginalCostPerUnit(Good.COPPER);
        report("fixture (b): a smelter and two refineries, the shed held at the dump line, the cathode's price and net export price under"
                        + " their marginal cost: the refineries make nothing",
                pr.getOperatingRate() > 0 && pcu != null && panode != null && pcu.offered == 0 && pcu.produced == 0 && pcu.exportBound == 0
                        && pcathode.getLocalPrice() < pmarginal && pcathode.netExportPrice() < pmarginal,
                pcu == null ? "none" : String.format("rate %.4f; made %,.1f t; price %.4f, net export %.4f, marginal cost %.4f",
                        pr.getOperatingRate(), pcu.produced + pcu.exportBound, pcathode.getLocalPrice(), pcathode.netExportPrice(), pmarginal));
        double smelted = panode == null ? 0 : panode.captive + panode.produced;
        double pused = pcu == null ? 0 : (pcu.produced + pcu.exportBound + pcu.captive) * anodePerCathode;
        double disposed = panode == null ? 0 : panode.soldLocal + panode.exported;
        report("(b) the smelter's anode is not swallowed as captive by refineries that make nothing: what it smelted was used by the cathode"
                        + " made, sold here or shipped",
                panode != null && near(smelted, pused + disposed) && panode.captive <= pused,
                String.format("smelted %,.1f t (%,.1f kept, %,.1f to market); used %,.1f t; sold %,.1f t, shipped %,.1f t", smelted,
                        panode == null ? 0 : panode.captive, panode == null ? 0 : panode.produced, pused,
                        panode == null ? 0 : panode.soldLocal, panode == null ? 0 : panode.exported));
        Sector.Input pin = pr.inputRow(Good.ANODE);
        double pbought = pin == null ? 0 : pin.boughtLocal + pin.imported;
        report("...and the anode it bought from the world is likewise used, none of it lost",
                pin != null && near(pbought, pused),
                String.format("bought %,.1f t; used %,.1f t", pbought, pused));

        // (c) retain WN3's original empty-yard fixture. It has no local
        // demand and imported anode loses money: CPB1 now idles this buffer.
        // CopperBufferCheck separately causes and checks a profitable full run.
        Game full = copperWorks("copperrefiningcheck-whole", 0, 1, 0, Double.NaN);
        CopperRefining fr = full.getSectors().copperRefining();
        quietly(() -> full.simulateMonths(1));
        Sector.Output fcu = fr.outputRow(Good.COPPER);
        Sector.Input fin = fr.inputRow(Good.ANODE);
        double nameplate = fr.getCapacity(Good.COPPER) * fr.getOperatingRate();
        report("(c) the original empty-yard refinery has no cathode demand and a negative feed spread: no speculative production or anode",
                fcu != null && fin != null && fr.getOperatingRate() > 0 && fcu.produced == 0 && fcu.exportBound == 0 && fin.bid == 0
                        && full.getMarkets().get(Good.COPPER).getDemand() == 0
                        && fr.flowCostPerUnit(Good.COPPER) > full.getMarkets().get(Good.COPPER).netExportPrice(),
                fin == null || fcu == null ? "none" : String.format("made %,.1f of %,.1f t; ordered %,.1f t of anode", fcu.produced, nameplate, fin.bid));
        Game chain = copperWorks("copperrefiningcheck-wholechain", 1, 1, 1, Double.NaN);
        // ...its rod's world prices doubled before its third month: this premise is a chain whose month makes its whole rate, and a Rod Mill's rod on
        // the literals no longer pays for its cathode (FL1, section 9).
        rodPays(chain);
        CopperRefining kr = chain.getSectors().copperRefining();
        quietly(() -> chain.simulateMonths(1));
        boolean same = true;
        StringBuilder seen = new StringBuilder();
        for (Good in : new Good[] { Good.COPPER_CONC, Good.ANODE, Good.COPPER, Good.COPPER_SCRAP }) {
            Sector.Input row = kr.inputRow(in);
            if (row == null) continue;
            double expect = Math.max(0, kr.getInputAtCapacity(in) * kr.getOperatingRate() - (kr.captive(in) ? kr.captiveUnits(in) : 0));
            same &= row.bid == expect;
            seen.append(String.format("%s %,.1f of %,.1f t; ", in, row.bid, expect));
        }
        report("...and so does a chain whose month makes its whole rate (a smelter, a refinery and a rod mill): every order is the need at the"
                        + " rate less what is captive, to the bit",
                same && seen.length() > 0 && kr.getOperatingRate() > 0, seen.toString());
    }

    /* ============================ 9. a works making a flow good orders no input for exports that sell under it ============================ */

    /** A Rod Mill's rod paying for its cathode at any price the cathode is costed at: rod's world prices doubled, import above export as a band must be (FL1). */
    static void rodPays(Game g) {
        g.getMarkets().get(Good.COPPER_ROD).setWorldPrices(Good.COPPER_ROD.worldImportPrice() * 2, Good.COPPER_ROD.worldExportPrice() * 2);
    }

    /** ...and rod's export price at half the literal, the import price as it was: what a unit sells for abroad is under what its cathode costs (FL1). */
    static void rodUnpaid(Game g) {
        g.getMarkets().get(Good.COPPER_ROD).setWorldPrices(Good.COPPER_ROD.worldImportPrice(), Good.COPPER_ROD.worldExportPrice() * .5);
    }

    /**
     * Whether a figure made at one moment of the month is another's, to what the month's vans add to the rate between them: the flow goods are made at
     * the top of the market pass and the inputs ordered as each good clears, and the fleet that arrives in between moves the rate by a third of a
     * per cent in these fixtures.
     */
    static boolean close(double a, double b) {
        return Math.abs(a - b) <= .02 * Math.max(Math.abs(a), Math.abs(b));
    }

    /** The operating rate a month ran at, read off an input's row (needed = the need at the nameplate times the rate the month cleared at): the rate itself moves at the month's end. */
    static double monthRate(Sector s, Good in) {
        Sector.Input row = s.inputRow(in);
        double nameplate = s.getInputAtCapacity(in);
        return row == null || !(nameplate > 0) ? 0 : row.needed / nameplate;
    }

    /** The books of the month before, as section 8 (d) reads them: the month's GDP plus the rest of the imports is not below C + G. */
    static void booksLine(String label, Game g, CopperRefining cr) {
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        double gdp = g.getEconomyManager().getMonthGdp();
        double consumables = cr.statement().otherInputs.getOrDefault(Sector.CONSUMABLES, 0.0);
        double inputImports = cr.statement().imports - consumables;
        double rest = na.getTotalImports() - inputImports;
        report(label, gdp + rest >= na.getConsumption() + na.getGovernment() - 1e-6,
                String.format("GDP D$%,.1f; C D$%,.1f + G D$%,.1f; the rest of the imports D$%,.1f; the works' input imports D$%,.1f", gdp, na.getConsumption(),
                        na.getGovernment(), rest, inputImports));
    }

    static void flowGoods() {
        out.println("\n--- 9. a works making a flow good orders no input for exports that sell under it: the rod mill, the slope, the count ---");
        BuildingManager tb = new BuildingManager();
        tb.initializeTemplates();
        BuildingsTemplate rodMill = tb.getTemplate(CopperRefining.ROD_MILL), smelter = tb.getTemplate(CopperRefining.SMELTER);
        double cathodePerRod = rodMill.uses(Good.COPPER) / rodMill.makes(Good.COPPER_ROD);

        // (a) the found case: two rod mills on imported cathode (no refinery), rod's net export price under what its cathode costs.
        Game g = copperWorks("copperrefiningcheck-flow", 0, 0, 2, Double.NaN);
        CopperRefining cr = g.getSectors().copperRefining();
        GoodsMarket rod = g.getMarkets().get(Good.COPPER_ROD);
        rodUnpaid(g);
        quietly(() -> g.simulateMonths(2));
        Sector.Output ro = cr.outputRow(Good.COPPER_ROD);
        Sector.Input cin = cr.inputRow(Good.COPPER);
        double cost = cr.flowCostPerUnit(Good.COPPER_ROD);
        report("fixture (a): two Rod Mills on imported cathode, no refinery and no wire works, rod's export price half the literal: its net"
                        + " export price is under what a tonne of rod's cathode costs",
                cr.getOperatingRate() > 0 && ro != null && cin != null && cost > 0 && rod.netExportPrice() < cost
                        && near(cost, cathodePerRod * g.getMarkets().get(Good.COPPER).landedPrice()),
                String.format("rate %.4f; net export D$%.4f, cost D$%.4f a tonne", cr.getOperatingRate(), rod.netExportPrice(), cost));
        double nameplate = ro == null ? 0 : ro.capacity * monthRate(cr, Good.COPPER);
        report("(a) the mills order no cathode past the home market's demand (none here: the bid is nothing, nothing is imported), make no rod,"
                        + " export none, and idle the whole nameplate at the rate",
                ro != null && cin != null && cin.bid == 0 && cin.imported == 0 && cin.boughtLocal == 0 && ro.planned == 0 && ro.produced == 0
                        && ro.exported == 0 && ro.exportBound == 0 && nameplate > 0 && close(ro.idled, nameplate),
                ro == null || cin == null ? "none" : String.format("cathode bid %,.1f of %,.1f t needed, %,.1f imported; rod made %,.1f, exported %,.1f,"
                        + " idled %,.1f of %,.1f t", cin.bid, cin.needed, cin.imported, ro.produced, ro.exported, ro.idled, nameplate));
        booksLine("...and the books lose nothing: the month's GDP plus the rest of the imports is not below C + G", g, cr);

        // (b) the home market is made whatever it fetches: a wire works beside the mills asks for rod, so that much is made and its cathode ordered.
        Game w = copperWorks("copperrefiningcheck-flowhome", 0, 0, 2, Double.NaN);
        CopperRefining wr = w.getSectors().copperRefining();
        GoodsMarket wrod = w.getMarkets().get(Good.COPPER_ROD);
        BuildingManager wb = w.getBuildingManager();
        quietly(() -> wb.addStack(wb.getTemplate(Manufacturing.WIRE_CABLE_WORKS), 1, true));
        MaterialsCheck.handWorkers(w);
        rodUnpaid(w);
        quietly(() -> w.simulateMonths(3));
        double home = wrod.getDemand();
        quietly(() -> w.simulateMonths(1));
        Sector.Output wo = wr.outputRow(Good.COPPER_ROD);
        Sector.Input wcin = wr.inputRow(Good.COPPER);
        Sector.Input wire = w.getSectors().manufacturing().inputRow(Good.COPPER_ROD);
        double wcost = wr.flowCostPerUnit(Good.COPPER_ROD);
        double wname = wo == null ? 0 : wo.capacity * monthRate(wr, Good.COPPER);
        report("fixture (b): (a) with a Wire & Cable Works beside the mills: rod is still under its cathode's cost, and the home market asked for"
                        + " some rod at the last strike, less than the mills' nameplate",
                wo != null && wcin != null && wcost > 0 && wrod.netExportPrice() < wcost && home > 0 && home < wname && wire != null && wire.bid > 0,
                String.format("net export D$%.4f, cost D$%.4f; the last strike's demand %,.1f t, nameplate %,.1f t; the wire works bid %,.1f t",
                        wrod.netExportPrice(), wcost, home, wname, wire == null ? 0 : wire.bid));
        report("(b) the rod made is that demand, whatever it fetches, and the cathode bid is that times the Rod Mill's cathode for a tonne of rod",
                wo != null && wcin != null && near(wo.planned, home) && near(wo.produced, home) && close(wcin.bid, home * cathodePerRod),
                wo == null || wcin == null ? "none" : String.format("rod made %,.1f of the %,.1f t demanded; cathode bid %,.1f t (%,.1f expected)",
                        wo.produced, home, wcin.bid, home * cathodePerRod));
        report("...and none of it is exported: it all sold at home, and what the mills could not sell at home they did not make",
                wo != null && wo.exported == 0 && wo.exportBound == 0 && close(wo.idled, wname - home),
                wo == null ? "none" : String.format("sold at home %,.1f t, exported %,.1f t, idled %,.1f t", wo.soldLocal, wo.exported, wo.idled));

        // (c) a month that pays is unchanged: rod's prices doubled, the order is what it always was, to the bit.
        Game c = copperWorks("copperrefiningcheck-flowpays", 0, 0, 2, Double.NaN);
        CopperRefining pr = c.getSectors().copperRefining();
        rodPays(c);
        quietly(() -> c.simulateMonths(1));
        Sector.Output po = pr.outputRow(Good.COPPER_ROD);
        Sector.Input pin = pr.inputRow(Good.COPPER);
        double pcost = pr.flowCostPerUnit(Good.COPPER_ROD);
        double rate = pr.getOperatingRate();
        report("fixture (c): the same mills, rod's export price twice the literal: its net export price is over the cost and its headroom",
                pcost > 0 && c.getMarkets().get(Good.COPPER_ROD).netExportPrice() >= pcost * (1 + Sector.FLOW_EXPORT_HEADROOM),
                String.format("net export D$%.4f, cost D$%.4f a tonne", c.getMarkets().get(Good.COPPER_ROD).netExportPrice(), pcost));
        report("(c) a rod that pays orders exactly the need at the rate - getInputAtCapacity() times the operating rate, less what is captive - and"
                        + " makes its nameplate at the rate, idling none, the order and the idling to the bit",
                po != null && pin != null && rate > 0 && pin.bid == pr.getInputAtCapacity(Good.COPPER) * rate
                        && po.produced == po.planned && close(po.produced, pr.getCapacity(Good.COPPER_ROD) * rate) && po.idled == 0,
                po == null || pin == null ? "none" : String.format("cathode bid %,.1f t of %,.1f; rod made %,.1f t, idled %,.1f t", pin.bid,
                        pr.getInputAtCapacity(Good.COPPER) * rate, po.produced, po.idled));

        // (d) the world's slope: rod's band falls with the city's exports of it, from over the cost at none to far under it at the mills' whole
        // nameplate. What is exported is the most whose next month's band still nets the cost and its headroom.
        Game s = copperWorks("copperrefiningcheck-flowslope", 0, 0, 2, Double.NaN);
        CopperRefining sr = s.getSectors().copperRefining();
        GoodsMarket srod = s.getMarkets().get(Good.COPPER_ROD);
        quietly(() -> s.simulateMonths(4));
        double whole = sr.getCapacity(Good.COPPER_ROD) * sr.getOperatingRate() * 2;
        double ceiling = Good.COPPER_ROD.worldImportPrice() * 3;
        double top = Good.COPPER_ROD.worldExportPrice() * 1.5, bottom = Good.COPPER_ROD.worldExportPrice() * .2;
        srod.setWorldPrices(ceiling, top);
        srod.setWorldBandCurve(units -> new double[] { top - (top - bottom) * Math.min(1, units / whole), ceiling }, 0);
        quietly(() -> s.simulateMonths(1));
        Sector.Output so = sr.outputRow(Good.COPPER_ROD);
        double scost = sr.flowCostPerUnit(Good.COPPER_ROD), target = scost * (1 + Sector.FLOW_EXPORT_HEADROOM);
        double spare = so == null ? 0 : so.capacity * monthRate(sr, Good.COPPER);
        report("fixture (d): the same mills (no wire works), rod's band a straight line in the city's exports: this month's net export price is over"
                        + " the cost and its headroom, the whole spare would sink next month's under it",
                so != null && scost > 0 && srod.netExportPrice() >= target && spare > 0 && srod.netExportPriceAt(spare) < target
                        && srod.netExportPriceAt(0) >= target,
                String.format("net export D$%.4f, D$%.4f at the whole spare of %,.1f t; cost D$%.4f, with headroom D$%.4f", srod.netExportPrice(),
                        srod.netExportPriceAt(spare), spare, scost, target));
        double exported = so == null ? 0 : so.exported;
        // The order is the most whose band nets the target, found by sixty bisections and handed on as a rate (1 - (spare - exported) / n), so what
        // is exported is the boundary to the last bit or two and no nearer: LD1's path read the band one ulp under the target (-1.8e-15, where main's
        // read 0.0 exactly) and "clears" read to the last bit was a coin toss. A hair of a part in a billion; one per cent more still has to fall under.
        final double hair = 1 - 1e-9;
        report("(d) the rod exported is some, and less than the spare, and it is the most the slope allows: at it next month's net export price still"
                        + " clears the cost with its headroom, one per cent more would not",
                so != null && exported > 0 && exported < spare && near(so.produced, exported) && srod.netExportPriceAt(exported) >= target * hair
                        && srod.netExportPriceAt(exported * 1.01) < target,
                String.format("%,.1f of %,.1f t exported; next month's net export price D$%.4f there, D$%.4f at 1%% more, the aim D$%.4f", exported, spare,
                        srod.netExportPriceAt(exported), srod.netExportPriceAt(exported * 1.01), target));
        srod.setWorldPrices(ceiling, top);
        boolean flat = true;
        for (double units : new double[] { 0, 1, exported, spare, 10 * spare }) flat &= srod.netExportPriceAt(units) == srod.netExportPrice();
        report("...and with no curve (prices set by hand again) the net export price at any exports is this month's, to the bit; no curve reads"
                        + " no exports", flat && Double.isNaN(srod.worldBandExports()),
                String.format("D$%.4f", srod.netExportPrice()));

        // (e) the chain: a smelter, a refinery and a rod mill, rod unpaid: the smelter still makes the refinery's anode.
        Game k = copperWorks("copperrefiningcheck-flowchain", 1, 1, 1, Good.COPPER.worldExportPrice() * 2);
        CopperRefining kr = k.getSectors().copperRefining();
        rodUnpaid(k);
        quietly(() -> k.simulateMonths(3));
        Sector.Output ka = kr.outputRow(Good.ANODE), kr0 = kr.outputRow(Good.COPPER_ROD);
        Sector.Input kin = kr.inputRow(Good.ANODE);
        GoodsMarket krod = k.getMarkets().get(Good.COPPER_ROD);
        double kcost = kr.flowCostPerUnit(Good.COPPER_ROD), krate = monthRate(kr, Good.ANODE);
        report("fixture (e): a smelter, a refinery and a rod mill, rod's export price half the literal, cathode's twice it: rod is under its"
                        + " cathode's cost and makes none, the refinery runs",
                kr0 != null && ka != null && kin != null && kcost > 0 && krod.netExportPrice() < kcost && kr0.produced == 0 && kr0.idled > 0 && krate > 0,
                String.format("rod net export D$%.4f, cost D$%.4f; rod made %,.1f, idled %,.1f t; rate %.4f", krod.netExportPrice(), kcost,
                        kr0 == null ? 0 : kr0.produced, kr0 == null ? 0 : kr0.idled, krate));
        double need = kin == null ? 0 : kin.needed;
        report("(e) the smelter still makes the refinery's anode need: it is kept for the refinery, none of it lost to the market, and the refinery"
                        + " orders from the market no more than its need at the rate past that",
                ka != null && kin != null && ka.captive > 0 && close(ka.captive, Math.min(ka.capacity * krate, need)) && ka.idled == 0
                        && kin.bid <= Math.max(0, need - ka.captive) + 1e-6,
                ka == null || kin == null ? "none" : String.format("anode kept %,.1f t of the refinery's %,.1f t, to market %,.1f, idled %,.1f; refinery bid %,.1f t",
                        ka.captive, need, ka.produced, ka.idled, kin.bid));
        BuildingsTemplate sm = smelter;
        GoodsMarket acidMarket = k.getMarkets().get(Good.ACID);
        double inputs = 0;
        for (Good in : sm.goodsUsed().keySet()) if (in.traded()) inputs += sm.uses(in) * k.getMarkets().get(in).landedPrice();
        double acidValue = Good.ACID.exportable() && Double.isFinite(acidMarket.netExportPrice()) ? acidMarket.netExportPrice() : acidMarket.getLocalPrice();
        // ...and the power its run draws past the standing share (PWF1, docs/queue/PWF1.md): a smelter's marginal cost includes the electricity a
        // tonne takes, so the floor counts it, at the struck industry price and the sector's electric share; the smelter makes no power of its own.
        double runPower = (1 - PowerDraw.standing(sm)) * sm.drawAt(1) * kr.getElectricShare() * kr.powerPriceFor(sm);
        double byHand = Math.max(0, inputs + runPower - sm.makes(Good.ACID) * acidValue) / sm.makes(Good.ANODE);
        report("...and a tonne of anode costs the smelter's inputs at what they cost here and the power its run draws past its standing share at the"
                        + " struck price (PWF1), less its acid at what that nets abroad, over its anode, from the template's own figures",
                byHand > 0 && runPower > 0 && sm.genAt(1) == 0 && near(kr.flowCostPerUnit(Good.ANODE), byHand),
                String.format("D$%.4f by hand (the run's power D$%.4f a tonne), D$%.4f by the sector", byHand, runPower / sm.makes(Good.ANODE),
                        kr.flowCostPerUnit(Good.ANODE)));

        // (g) the by-product: a smelter beside a leach plant (section 4's fixture), anode sold under what its concentrate costs less its acid.
        Game bg = CopperMiningCheck.copperTown("copperrefiningcheck-flowbyproduct", 0);
        bg.playOnLiterals();
        CopperRefining br = bg.getSectors().copperRefining();
        CopperMining bm = bg.getSectors().copperMining();
        BuildingManager bgb = bg.getBuildingManager();
        quietly(() -> {
            bgb.addStack(bgb.getTemplate(CopperRefining.SMELTER), 1, true);
            bgb.addStack(bgb.getTemplate(CopperMining.LEACH_PLANT), 1, true);
        });
        MaterialsCheck.handWorkers(bg);
        GoodsMarket banode = bg.getMarkets().get(Good.ANODE);
        // ...anode's export price half the literal, its import price as it was (the way rodUnpaid() sets rod's): a unit nets under its concentrate.
        banode.setWorldPrices(Good.ANODE.worldImportPrice(), Good.ANODE.worldExportPrice() * .5);
        quietly(() -> bg.simulateMonths(3));
        Sector.Output bga = br.outputRow(Good.ANODE), bgacid = br.outputRow(Good.ACID);
        Sector.Input bconc = br.inputRow(Good.COPPER_CONC), bwants = bm.inputRow(Good.ACID);
        double bcost = br.flowCostPerUnit(Good.ANODE), brate = monthRate(br, Good.COPPER_CONC);
        report("fixture (g): a smelter beside a leach plant, anode's export price half the literal: its net export price is under what a tonne of"
                        + " anode's concentrate costs less its acid, and the leach plant bids for acid at home",
                bga != null && bgacid != null && bconc != null && bwants != null && bcost > 0 && banode.netExportPrice() < bcost && bwants.bid > 0
                        && brate > 0,
                String.format("rate %.4f; anode net export D$%.4f, cost D$%.4f a tonne; the leach plant bid %,.1f t of acid", brate, banode.netExportPrice(),
                        bcost, bwants == null ? 0 : bwants.bid));
        double bought = bconc == null ? 0 : bconc.boughtLocal + bconc.imported;
        double anodeMade = bga == null ? 0 : bga.produced + bga.captive;
        double anodeRatio = smelter.makes(Good.ANODE) / smelter.uses(Good.COPPER_CONC), acidRatio = smelter.makes(Good.ACID) / smelter.uses(Good.COPPER_CONC);
        double anodeRun = bga == null ? 0 : anodeMade / (bga.capacity * brate), acidRun = bgacid == null ? 0 : bgacid.produced / (bgacid.capacity * brate);
        report("(g) the smelter still runs for its acid, and every tonne of concentrate it bought was made into anode and acid in the template's"
                        + " ratios: the anode comes out of the run the acid is made in, at the same share of its nameplate, not at a share of its own",
                bga != null && bgacid != null && bought > 0 && anodeMade > 0 && close(anodeMade / bought, anodeRatio)
                        && close(bgacid.produced / bought, acidRatio) && close(anodeRun, acidRun),
                bga == null || bgacid == null ? "none" : String.format("bought %,.1f t of concentrate; anode made %,.1f t (%.4f a tonne, template %.4f),"
                                + " acid %,.1f t (%.4f, template %.4f); the run %.4f of the anode's nameplate, %.4f of the acid's", bought, anodeMade,
                        anodeMade / bought, anodeRatio, bgacid.produced, bgacid.produced / bought, acidRatio, anodeRun, acidRun));

        // (h) the chain's own input: a smelter, a refinery and a rod mill (section 3's chain, no wire works), rod's export price between what a tonne
        // of rod costs on the chain's own cathode and what it would cost on imported cathode: the mill is not cut, in the chain's first month at work
        // (the second: the first has no workers yet, its rate is nothing) and in the third.
        BuildingsTemplate refinery = tb.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY);
        Game hc = CopperMiningCheck.copperTown("copperrefiningcheck-flowown", 0);
        hc.playOnLiterals();
        CopperRefining hr = hc.getSectors().copperRefining();
        BuildingManager hb = hc.getBuildingManager();
        quietly(() -> {
            hb.addStack(hb.getTemplate(CopperRefining.SMELTER), 1, true);
            hb.addStack(hb.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY), 1, true);
            hb.addStack(hb.getTemplate(CopperRefining.ROD_MILL), 1, true);
        });
        MaterialsCheck.handWorkers(hc);
        GoodsMarket hrod = hc.getMarkets().get(Good.COPPER_ROD), hcath = hc.getMarkets().get(Good.COPPER);
        double ownCost = hr.flowCostPerUnit(Good.COPPER_ROD), importedCost = cathodePerRod * hcath.importPrice();
        netExportAt(hrod, Good.COPPER_ROD, (ownCost * (1 + Sector.FLOW_EXPORT_HEADROOM) + importedCost) / 2);
        report("fixture (h): a smelter, a refinery and a rod mill, the refinery's cathode covering the mill's, rod's net export price over what a"
                        + " tonne of rod costs on the chain's own cathode (and its headroom) and under what it would cost on imported cathode",
                refinery.makes(Good.COPPER) >= rodMill.uses(Good.COPPER) && ownCost > 0 && ownCost * (1 + Sector.FLOW_EXPORT_HEADROOM) <= hrod.netExportPrice()
                        && hrod.netExportPrice() < importedCost,
                String.format("rod net export D$%.4f; own cathode D$%.4f a tonne of rod (D$%.4f with headroom), imported cathode D$%.4f; %,.0f t of cathode"
                                + " against the mill's %,.0f", hrod.netExportPrice(), ownCost, ownCost * (1 + Sector.FLOW_EXPORT_HEADROOM), importedCost,
                        refinery.makes(Good.COPPER), rodMill.uses(Good.COPPER)));
        for (int months : new int[] { 2, 1 }) {
            quietly(() -> hc.simulateMonths(months));
            Sector.Output ho = hr.outputRow(Good.COPPER_ROD);
            double hrate = monthRate(hr, Good.ANODE);
            String when = months == 2 ? "first month at work" : "third month";
            report("(h) in the chain's " + when + " the mill is not cut: rod made at its nameplate at the rate, none idled, the spare exported",
                    ho != null && hrate > 0 && close(ho.produced, ho.capacity * hrate) && ho.idled == 0 && ho.exported > 0 && near(ho.exported, ho.produced),
                    ho == null ? "none" : String.format("rate %.4f; rod made %,.1f of %,.1f t, exported %,.1f, idled %,.1f", hrate, ho.produced,
                            ho.capacity * hrate, ho.exported, ho.idled));
            double byRule = cathodePerRod * Math.min(hcath.landedPrice(), Math.max(hcath.netExportPrice(), hr.flowCostPerUnit(Good.COPPER)));
            report("...and a tonne of rod costs the mill's cathode at what the chain saves by not using it: the cathode market's landed price, or"
                            + " less if what an unused unit nets abroad and what its anode costs to make, the more of the two, is under it",
                    byRule > 0 && near(hr.flowCostPerUnit(Good.COPPER_ROD), byRule),
                    String.format("D$%.4f by the rule, D$%.4f by the sector; landed D$%.4f, net export D$%.4f, made at D$%.4f", byRule,
                            hr.flowCostPerUnit(Good.COPPER_ROD), hcath.landedPrice(), hcath.netExportPrice(), hr.flowCostPerUnit(Good.COPPER)));
        }

        rotterdam();
    }

    /** Sets a good's world export price, its import price as the literal, so its net export price is `net` (the net price rises with the export price: bisection) (FL1). */
    static void netExportAt(GoodsMarket m, Good g, double net) {
        double low = 0, high = g.worldImportPrice();
        for (int i = 0; i < 80; i++) {
            m.setWorldPrices(g.worldImportPrice(), (low + high) / 2);
            if (m.netExportPrice() < net) low = (low + high) / 2;
            else high = (low + high) / 2;
        }
        m.setWorldPrices(g.worldImportPrice(), (low + high) / 2);
    }

    /** The Rotterdam run's tally of a flow order's cuts (9 (f)). */
    static final class Cuts {
        int months, cutMonths, firstCut = -1, negativeMonths, firstNegative = -1;
        final java.util.EnumSet<Good> goods = java.util.EnumSet.noneOf(Good.class);
        final java.util.TreeSet<String> sectors = new java.util.TreeSet<>();
        double units;

        /** Counts the month just played: an exportable traded flow good is cut where its row idled units (the order's cut is all it idles), and the month's GDP. */
        void month(Game g) {
            months++;
            boolean cut = false;
            for (Sector sec : g.getSectors().all()) {
                for (Good gd : sec.goodsMade()) {
                    if (gd.stockable() || !gd.traded() || !gd.exportable()) continue;
                    Sector.Output o = sec.outputRow(gd);
                    if (o == null || !(o.idled > 0)) continue;
                    cut = true;
                    goods.add(gd);
                    sectors.add(sec.key());
                    units += o.idled;
                }
            }
            if (cut) {
                cutMonths++;
                if (firstCut < 0) firstCut = g.getMonth();
            }
            if (g.getEconomyManager().getMonthGdp() < 0) {
                negativeMonths++;
                if (firstNegative < 0) firstNegative = g.getMonth();
            }
        }
    }

    /** The months the Rotterdam run plays. */
    static final int RUN_MONTHS = 1000;

    /** Plays months one at a time, each counted (LongPlaytest.run(g, 1) is the same month as a run of many). */
    static void play(Game g, int months, Cuts cuts) {
        for (int i = 0; i < months; i++) {
            LongPlaytest.run(g, 1);
            cuts.month(g);
        }
    }

    /** (f) how often the rule fires in a real run: a Rotterdam city played as LandmassCheck 13 plays it, each month counted. */
    static void rotterdam() {
        if (!EarthSite.gameData().here()) {
            out.println("earth-2.bin not named: the Rotterdam run was not played");
            return;
        }
        long started = System.currentTimeMillis();
        LongPlaytest.findings.clear();
        PrintStream was = LongPlaytest.out;
        LongPlaytest.out = quiet;
        Game g = new Game(GameFiles.scratch("copperrefiningcheck-rotterdam"), LongPlaytest.earthFounding("rotterdam"));
        Cuts cuts = new Cuts();
        try {
            quietly(() -> {
                g.run();
                g.getDebtManager().setAutopilot(LongPlaytest.AUTOPILOT);
                g.setRolloverMode(LongPlaytest.ROLLOVER);
                g.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
                LongPlaytest.villageBuild(g, "House", 40);
                LongPlaytest.villageBuild(g, "Convenience Store", 3);
                LongPlaytest.villageBuild(g, "Mixed Farm", 2);
                play(g, 3, cuts);
                LongPlaytest.villageBuild(g, "House", 20);
                play(g, 4, cuts);
                LongPlaytest.villageBuild(g, "Convenience Store", 2);
                LongPlaytest.villageBuild(g, "Construction Depot", 1);
                play(g, 5, cuts);
                LongPlaytest.advise(g);
                play(g, 6, cuts);
                int stop = 0;
                while (g.getMonth() < RUN_MONTHS) {
                    stop++;
                    int skip = switch (stop % 6) { case 0 -> 100; case 1 -> 12; case 2 -> 24; case 3 -> 60; case 4 -> 6; default -> 120; };
                    play(g, Math.min(skip, RUN_MONTHS - g.getMonth()), cuts);
                    if (g.getMonth() >= RUN_MONTHS) break;
                    for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                        if (LongPlaytest.advise(g) == null) break;
                        play(g, 1, cuts);
                    }
                    play(g, 2, cuts);
                }
            });
        } finally {
            LongPlaytest.out = was;
        }
        out.printf("      %d months in %d s: a flow order was cut in %d months (the first at month %s), %,.0f units cut, of %s in %s; GDP was negative in %d months%n",
                cuts.months, (System.currentTimeMillis() - started) / 1000, cuts.cutMonths, cuts.firstCut < 0 ? "-" : String.valueOf(cuts.firstCut), cuts.units,
                cuts.goods, cuts.sectors, cuts.negativeMonths);
        report("(f) the run played its months with no month's GDP negative",
                g.getMonth() >= RUN_MONTHS && cuts.negativeMonths == 0,
                cuts.negativeMonths == 0 ? cuts.months + " months" : "the first at month " + cuts.firstNegative);
        boolean world = g.getWorldMarket() != null;
        if (world) {
            report("...with the world's file named, the rule cut an order in at least one month of the run (the Rotterdam January where rod's price fell under"
                            + " its cathode's)", cuts.cutMonths > 0,
                    cuts.cutMonths + " months; " + cuts.goods);
        } else {
            out.println("      the world file is not named: no world market, the literals have no slope; the rule's cut was not asserted");
        }
        boolean curves = true;
        int traded = 0;
        StringBuilder bad = new StringBuilder();
        for (GoodsMarket m : g.getMarkets().all()) {
            if (!m.good().traded() || Double.isNaN(m.worldBandExports())) continue;
            traded++;
            if (m.netExportPriceAt(m.worldBandExports()) != m.netExportPrice() && !(Double.isNaN(m.netExportPrice()) && Double.isNaN(m.netExportPriceAt(m.worldBandExports())))) {
                curves = false;
                bad.append(m.good()).append(' ');
            }
        }
        report("...and every curve the world gave a market reproduces the band it was set at: the net export price at the exports it was struck at is"
                        + " the month's, to the bit", curves && (!world || traded > 0), traded + " goods" + (bad.length() > 0 ? "; not " + bad : ""));
    }

    /* ============================ 10. a mine and a smelter on the world market (CU2) ============================ */

    /** The years section 10 plays: four of the charge's large peaks (Nations.CHARGE_YEARS apart) and a year over, about what a minute of the section holds. */
    static final int WORLD_YEARS = 40;

    /** The large peaks of the charge the years played must hold: three, so the cycle is seen more than once. */
    static final int PEAKS_HELD = 3;

    /** How far a month's cathode sold may part from the month before's made, a share of it, for section 10 (a) to read a year's sales against the inputs of the months before them. */
    static final double LAG_SLACK = .01;

    /** The least correlation of the smelter's margin over cathode with the treatment part over cathode, over the solves played: .98 measured (.9818 over the 41 solves of 1900-1940, 2026-11-16), this a little below it. */
    static final double CYCLE_SEEN = .95;

    /** The share of the treatment part's range the margin's range must keep: half, so the market does not damp the swing away (1.28 of it measured, over the same 41 solves). */
    static final double RANGE_KEPT = .5;

    /** Pearson's correlation of two series; NaN where either does not vary. */
    static double correlation(double[] a, double[] b) {
        int n = a.length;
        double ma = 0, mb = 0;
        for (int i = 0; i < n; i++) {
            ma += a[i];
            mb += b[i];
        }
        ma /= n;
        mb /= n;
        double cov = 0, va = 0, vb = 0;
        for (int i = 0; i < n; i++) {
            cov += (a[i] - ma) * (b[i] - mb);
            va += (a[i] - ma) * (a[i] - ma);
            vb += (b[i] - mb) * (b[i] - mb);
        }
        return va > 0 && vb > 0 ? cov / Math.sqrt(va * vb) : Double.NaN;
    }

    /** The largest less the smallest of a series. */
    static double range(double[] a) {
        double lo = Double.POSITIVE_INFINITY, hi = Double.NEGATIVE_INFINITY;
        for (double v : a) {
            lo = Math.min(lo, v);
            hi = Math.max(hi, v);
        }
        return hi - lo;
    }

    /**
     * 10. A Large Copper Mine, a smelter and a refinery in a town that plays on the world market, from its founding through WORLD_YEARS Januaries: the chain pays
     * (Copper Refining's revenue over its inputs in every year, the smelter's margin above 0 every January) and the charge's cycle is seen in that margin.
     */
    static void mineOnTheWorld() {
        out.println("\n--- 10. a mine and a smelter on the world market: the chain the literals mean to pay pays, and the copper charge's cycle is seen ---");
        if (WorldData.locate() == null) {
            out.println("the world file is not named: no world market and no charge; section 10 was not played");
            return;
        }
        long started = System.currentTimeMillis();
        BuildingManager tb = new BuildingManager();
        tb.initializeTemplates();
        BuildingsTemplate large = tb.getTemplate(CopperMining.LARGE_MINE), smelter = tb.getTemplate(CopperRefining.SMELTER),
                refinery = tb.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY);
        // ...the anode a tonne of concentrate yields: the smelter's recipe (concentrate is 30% copper, anode nearly all of it), so the two prices compare on a tonne of anode.
        double yield = smelter.makes(Good.ANODE) / smelter.uses(Good.COPPER_CONC);
        int months = WORLD_YEARS * 12;
        // ...ground for the mine at its whole rate through every month played, and a site over.
        int sites = (int) Math.ceil(months * large.makes(Good.COPPER_CONC) * CopperMining.CONC_DIG / Resource.COPPER.amountPerSite()) + 1;
        Game g = CopperMiningCheck.copperTown("copperrefiningcheck-world", sites);
        BuildingManager b = g.getBuildingManager();
        quietly(() -> {
            b.addStack(b.getTemplate(CopperMining.LARGE_MINE), 1, true);
            b.addStack(b.getTemplate(CopperRefining.SMELTER), 1, true);
            b.addStack(b.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY), 1, true);
        });
        SubstationCheck.generationWires(g); // PW5: this forty-year price-chain fixture needs wires for its standing generation.
        MaterialsCheck.handWorkers(g);
        // ...the two sectors out of the planner's hands: the works ramp up for most of a year on a town of a few hundred workers, losing, and the planner sells spare capacity
        // after BusinessInvestment.RETIREMENT_LOSS_MONTHS months of loss (it did, in the ninth month); the subject here is the chain's prices, not the planner's retiring.
        g.getBusinessInvestment().holdSector(Sectors.COPPER_MINING);
        g.getBusinessInvestment().holdSector(Sectors.COPPER_REFINING);
        CopperMining cm = g.getSectors().copperMining();
        CopperRefining cr = g.getSectors().copperRefining();
        LandManager land = g.getLandManager();
        int sulphide = land.getSites(Resource.COPPER, Deposit.FieldType.SULPHIDE);
        report("fixture: a town not on the literals with a Large Copper Mine, a smelter and a refinery standing, and sulphide ground for the mine's whole run",
                !g.isOnLiterals() && cm.getCapacity(Good.COPPER_CONC) == large.makes(Good.COPPER_CONC)
                        && cr.getCapacity(Good.ANODE) == smelter.makes(Good.ANODE) && cr.getCapacity(Good.COPPER) == refinery.makes(Good.COPPER)
                        && sulphide == sites,
                String.format("%,.0f t of concentrate a month, %,.0f of anode, %,.0f of cathode; %d sulphide sites (%s)", cm.getCapacity(Good.COPPER_CONC),
                        cr.getCapacity(Good.ANODE), cr.getCapacity(Good.COPPER), sulphide, CopperMiningCheck.lastSearch));
        double[] conc = new double[WORLD_YEARS + 2], anode = new double[WORLD_YEARS + 2], cathode = new double[WORLD_YEARS + 2];
        double[] revenue = new double[WORLD_YEARS + 2], inputs = new double[WORLD_YEARS + 2];
        // ...and the inputs of what each year sold: a month's cathode sells at the next month's strike, so a month's revenue is paid for by the month
        // before's inputs (the months from the first full year whose cathode sold is the month before's made are counted, for (a)'s premise).
        double[] soldInputs = new double[WORLD_YEARS + 2];
        double lastInputs = 0, lastMade = 0;
        int shipped = 0, lagged = 0;
        // ...each solve of the market, read at the month it struck: the first is the founding's (the first month played strikes at the second game month), the rest the Januaries (the twelfth month played strikes January 1901): year,
        // the concentrate's and the anode's charge, the export and import prices of concentrate, anode and cathode, the city's exchange rate. A year's flows are those of the months its solve struck; the last solve strikes one month.
        java.util.List<double[]> januaries = new java.util.ArrayList<>();
        int first = -1, last = -1, gaps = 0;
        boolean market = true;
        for (int i = 0; i < months; i++) {
            quietly(() -> g.simulateMonths(1));
            WorldMarket wm = g.getWorldMarket();
            if (wm == null) {
                market = false;
                break;
            }
            int solved = wm.solvedYear();
            if (first < 0) first = solved;
            int y = solved - first;
            if (y < 0 || y >= conc.length) break;
            Sector.Output mined = cm.outputRow(Good.COPPER_CONC), smelted = cr.outputRow(Good.ANODE), refined = cr.outputRow(Good.COPPER);
            conc[y] += mined == null ? 0 : mined.produced;
            anode[y] += smelted == null ? 0 : smelted.produced + smelted.captive;
            cathode[y] += refined == null ? 0 : refined.produced;
            revenue[y] += cr.statement().revenue;
            inputs[y] += cr.statement().inputs;
            soldInputs[y] += lastInputs;
            lastInputs = cr.statement().inputs;
            double made = refined == null ? 0 : refined.produced, sold = refined == null ? 0 : refined.soldLocal + refined.exported;
            if (lastMade > 0 && y >= 1) {
                shipped++;
                if (Math.abs(sold - lastMade) <= LAG_SLACK * lastMade) lagged++;
            }
            lastMade = made;
            if (solved != last) {
                if (last >= 0 && solved != last + 1) gaps++;
                last = solved;
                GoodsMarket mc = g.getMarkets().get(Good.COPPER_CONC), ma = g.getMarkets().get(Good.ANODE), mk = g.getMarkets().get(Good.COPPER);
                januaries.add(new double[] { solved, wm.charge(Good.COPPER_CONC), wm.charge(Good.ANODE), mc.exportPrice(), mc.importPrice(), ma.exportPrice(),
                        ma.importPrice(), mk.exportPrice(), mk.importPrice(), mk.getExchangeRate() });
            }
        }
        int n = januaries.size();
        double[] margin = new double[n], treatment = new double[n];
        out.printf("      year  charge conc/anode   conc export/import   anode export/import   cathode export/import   margin  treatment  made: conc, anode, cathode;  result: the year's inputs, on what it sold%n");
        for (int k = 0; k < n; k++) {
            double[] j = januaries.get(k);
            // The smelter's margin a tonne of anode at the export side, over cathode's: anode's price less its concentrate's (a tonne of anode takes 1 / yield of it).
            margin[k] = (j[5] - j[3] / yield) / j[7];
            // The treatment part (concentrate's charge less anode's: the smelter's fee, in the copper's price at the literals) over cathode's price, in the city's money.
            treatment[k] = (j[1] - j[2]) * Good.COPPER.worldExportPrice() * j[9] / j[7];
            out.printf("      %d  %.4f/%.4f  %.3f/%.3f  %.3f/%.3f  %.3f/%.3f  %.4f  %.4f  %,.0f %,.0f %,.0f  %,.0f, %,.0f%n", (int) j[0], j[1], j[2], j[3], j[4], j[5], j[6],
                    j[7], j[8], margin[k], treatment[k], conc[k], anode[k], cathode[k], revenue[k] - inputs[k], revenue[k] - soldInputs[k]);
        }
        if (!market) {
            report("the city has a world market in every month played", false, "none after " + n + " solves");
            return;
        }
        long seconds = (System.currentTimeMillis() - started) / 1000;
        report("the world market solved the founding year and every January after it, WORLD_YEARS (" + WORLD_YEARS + ") of them, one a year in turn", n == WORLD_YEARS + 1 && gaps == 0 && first >= 0 && last == first + WORLD_YEARS,
                String.format("%d solves, %d to %d, %d s", n, first, last, seconds));
        StringBuilder idle = new StringBuilder();
        for (int y = 0; y < WORLD_YEARS; y++) {
            if (!(conc[y] > 0 && anode[y] > 0 && cathode[y] > 0)) idle.append(first + y).append(' ');
        }
        report("...and in every year played the mine dug concentrate, the smelter made anode and the refinery cathode", idle.length() == 0,
                idle.length() == 0 ? WORLD_YEARS + " years" : "not in " + idle);
        Nations nations = g.getNations();
        int peaks = 0;
        StringBuilder peakYears = new StringBuilder();
        for (int y = first + 1; y < last; y++) {
            double s = nations.copperChargeSwing(y);
            if (s > nations.copperChargeSwing(y - 1) && s > nations.copperChargeSwing(y + 1) && s > Nations.CHARGE_MID) {
                peaks++;
                peakYears.append(y).append(' ');
            }
        }
        report("...the years played hold at least PEAKS_HELD (" + PEAKS_HELD + ") of the charge's large peaks, " + (int) Nations.CHARGE_YEARS + " years apart",
                peaks >= PEAKS_HELD && WORLD_YEARS >= PEAKS_HELD * Nations.CHARGE_YEARS, peaks + " peaks: " + peakYears);

        // (a) the chain pays: from the first full year at rate. The founding year is the works' ramp (most of a year on a town of a few hundred workers,
        // the note at holdSector above), what a works costs while it starts and not what the prices pay; its result is printed, not held.
        // Each year's result is on what it sold, as a works' books count it (IAS 2, Inventories, paragraph 34: the cost of what is sold is an
        // expense in the period its revenue is recognised): its revenue less the inputs of the months that made what it sold. A month's cathode
        // sells at the next month's strike (the premise, asserted from the first full year; in the founding year the shed is withheld while the
        // works start), so on the year's own inputs a works restarting after a slump books a month of inputs ahead of their sales, the founding's
        // ramp again. PW3's dry run (2026-11-25): the works held at about 744 t of cathode a month from mid-1935, power served throughout,
        // restarting at 1,853 in late 1937: D$-152 on the year's inputs, D$337 on what it sold.
        report("(a) a month's cathode sells at the next month's strike: from the first full year, in every month after one that made it, what is sold is the month before's made, "
                        + "to LAG_SLACK (" + LAG_SLACK + ")", shipped > 0 && lagged == shipped, String.format("%d of %d months", lagged, shipped));
        StringBuilder lost = new StringBuilder(), thin = new StringBuilder();
        double worst = Double.POSITIVE_INFINITY, thinnest = Double.POSITIVE_INFINITY;
        out.printf("      the founding year %d, the works ramping: Copper Refining's revenue less the inputs of what it sold D$%,.0f (less the year's inputs, D$%,.0f)%n",
                first, revenue[0] - soldInputs[0], revenue[0] - inputs[0]);
        for (int y = 1; y < WORLD_YEARS; y++) {
            double result = revenue[y] - soldInputs[y];
            worst = Math.min(worst, result);
            if (!(result > 0)) lost.append(first + y).append(String.format(" (D$%,.0f) ", result));
        }
        for (int k = 0; k < n; k++) {
            thinnest = Math.min(thinnest, margin[k]);
            if (!(margin[k] > 0)) thin.append((int) januaries.get(k)[0]).append(String.format(" (%.4f) ", margin[k]));
        }
        report("(a) Copper Refining's own result on what it sold, its revenue less the inputs of the months that made it, is above 0 in every year played "
                        + "after the founding year's ramp", lost.length() == 0,
                lost.length() == 0 ? String.format("%d years, the least D$%,.0f", WORLD_YEARS - 1, worst) : "not in " + lost);
        report("(a) ...and the smelter's margin a tonne of anode, at the export side, is above 0 every January", thin.length() == 0,
                thin.length() == 0 ? String.format("%d solves, the least %.4f of cathode's price", n, thinnest) : "not in " + thin);

        // (b) the cycle is seen.
        double r = correlation(margin, treatment), got = range(margin), charge = range(treatment);
        report("(b) the smelter's margin over cathode follows the year's treatment part over cathode: the correlation is at least CYCLE_SEEN (" + CYCLE_SEEN + ")",
                r >= CYCLE_SEEN, String.format("%.4f over %d solves", r, n));
        report("(b) ...and the margin's range is at least RANGE_KEPT (" + RANGE_KEPT + ") of the treatment part's: the swing is not damped away", got >= RANGE_KEPT * charge,
                String.format("margin's range %.4f, treatment part's %.4f: %.2f of it", got, charge, got / charge));
        out.printf("      section 10: %d months in %d s%n", months, seconds);
    }

    /* ============================ 11. seed 1's Rod Mills, played (CU2) ============================ */

    /** Whether section 11 plays: -DcopperRefining.played=false skips it while section 10 is iterated on; the suite never sets it. */
    static final boolean PLAYED = !"false".equalsIgnoreCase(System.getProperty("copperRefining.played"));

    /** The minutes the child may take before it is ended and the section fails: the 12 to 14 the playtest took under the suite's load, doubled. */
    static final int ROD_CHILD_MINUTES = 28;

    /** The share of the cathode seed 1's refineries make, with the rod its Wire & Cable Works take, that its Rod Mills may roll at month 2400: all of it and no more, since a mill on imported cathode exporting rod pays 1.03 of its sales for its feed and loses ("it wants a refinery beside it or a home market", spec-copper-margin.md 2); main's 363 rolled sixteen times what two refineries and 81 wire works take. */
    static final double ROD_FEED_SHARE = 1.0;

    /** How many of a works the playtest's copper works line stands ("Rod Mill 9"), -1 if the line does not name it. */
    static int standing(String works, BuildingsTemplate t) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(t.getName()) + " (\\d+)").matcher(works);
        return m.find() ? Integer.parseInt(m.group(1)) : -1;
    }

    /** The playtest's own line of the copper works it ended with. */
    static final String WORKS_LINE = "copper works at the end:";

    /**
     * 11. The playtest's seed 1, 2,400 months, in a child JVM started as DeterminismCheck starts its children (a file for its output, a limit on the wait):
     * the Rod Mills it ends with.
     */
    static void rodMillsPlayed() throws Exception {
        out.println("\n--- 11. seed 1's Rod Mills, played: the playtest's seed 1 for 2,400 months stands no Rod Mill beyond its own cathode and wire ---");
        if (WorldData.locate() == null) {
            // ...with no world file the child would play on the literals, where rod is priced apart from its cathode and the mills stand (main's 363): not this check's subject.
            out.println("the world file is not named: the playtest would play on the literals; section 11 was not played");
            return;
        }
        String javaExe = System.getProperty("java.home") + java.io.File.separator + "bin" + java.io.File.separator + "java";
        java.util.List<String> cmd = new java.util.ArrayList<>(java.util.List.of(javaExe, "-Xmx" + AllChecks.HEAP_MB + "m"));
        for (String key : new String[] { "cbs.earth", WorldData.PROPERTY }) {
            String v = System.getProperty(key);
            if (v != null) cmd.add("-D" + key + "=" + v);
        }
        cmd.addAll(java.util.List.of("-Dplaytest.seed=1", "-Dplaytest.months=2400", "-Dstdout.encoding=UTF-8", "-cp", System.getProperty("java.class.path"),
                "ham.citybuildersim.LongPlaytest"));
        java.nio.file.Path dir = TempDirs.create("copperrefiningcheck-rodmills");
        java.nio.file.Path log = dir.resolve("seed1.log");
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        // The child's output goes to a file, not through a pipe read to the end: that read returns only when the child exits, so the wait could never time out.
        pb.redirectOutput(log.toFile());
        long started = System.nanoTime();
        Process p = pb.start();
        boolean done = p.waitFor(ROD_CHILD_MINUTES, java.util.concurrent.TimeUnit.MINUTES);
        double minutes = (System.nanoTime() - started) / 6e10;
        if (!done) {
            p.destroyForcibly();
            p.waitFor(1, java.util.concurrent.TimeUnit.MINUTES);
            report("the playtest's seed 1 finishes in " + ROD_CHILD_MINUTES + " minutes (it was ended; its output so far: " + log + ")", false, String.format("%.1f minutes", minutes));
            return;
        }
        int exit = p.exitValue();
        java.util.List<String> lines = java.nio.file.Files.readAllLines(log, java.nio.charset.StandardCharsets.UTF_8);
        String works = null;
        int findings = -1;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith(WORKS_LINE)) works = line;
            if (line.equals("--- findings ---")) findings = i;
        }
        if (exit != 0 && findings >= 0) {
            int shown = 0;
            for (int i = findings + 1; i < lines.size() && shown < 6; i++) {
                if (lines.get(i).isBlank()) continue;
                // The child's FAIL token (HS1) is its own; echoed here it would be a red line of this harness.
                out.println("      the playtest's finding: " + lines.get(i).trim().replaceFirst("^FAIL ", ""));
                shown++;
            }
        }
        report("the child ran the playtest's seed 1 to its end (exit 0) and printed its copper works line", exit == 0 && works != null,
                String.format("exit %d, %.1f minutes; %s", exit, minutes, works == null ? "no line; its output: " + log : "its output: " + log));
        if (works == null) return;
        BuildingManager tb = new BuildingManager();
        tb.initializeTemplates();
        BuildingsTemplate refinery = tb.getTemplate(CopperRefining.ELECTROLYTIC_REFINERY), scrapWorks = tb.getTemplate(CopperRefining.SCRAP_REFINERY),
                rodMill = tb.getTemplate(CopperRefining.ROD_MILL), wire = tb.getTemplate(Manufacturing.WIRE_CABLE_WORKS);
        int refineries = standing(works, refinery), scrapRefineries = standing(works, scrapWorks), mills = standing(works, rodMill), wireWorks = standing(works, wire);
        // At nameplate: the cathode the mills roll, the cathode the city's own refineries make, and the cathode in the rod its own wire works take.
        double rolled = mills * rodMill.uses(Good.COPPER);
        double own = refineries * refinery.makes(Good.COPPER) + scrapRefineries * scrapWorks.makes(Good.COPPER);
        double home = wireWorks * wire.uses(Good.COPPER_ROD) * rodMill.uses(Good.COPPER) / rodMill.makes(Good.COPPER_ROD);
        out.println("      seed 1 at month 2400: " + works.substring(WORKS_LINE.length()).trim() + " (main's seeds 1-3 stood 363, 397 and 446 Rod Mills, 53-81 Wire & Cable Works; spec-world-prices.md 5)");
        report("seed 1's Rod Mills at month 2400 roll at most ROD_FEED_SHARE (" + ROD_FEED_SHARE + ") of the cathode its refineries make and its Wire & Cable Works take as rod: "
                        + "none stands on imported cathode", mills >= 0 && refineries >= 0 && scrapRefineries >= 0 && wireWorks >= 0 && rolled <= ROD_FEED_SHARE * (own + home),
                String.format("%d Rod Mills roll %,.0f t a month; %d + %d refineries make %,.0f t, %d wire works take %,.0f t: %.2f of it; %.1f minutes",
                        mills, rolled, refineries, scrapRefineries, own, wireWorks, home, (own + home) > 0 ? rolled / (own + home) : Double.POSITIVE_INFINITY, minutes));
    }
}
