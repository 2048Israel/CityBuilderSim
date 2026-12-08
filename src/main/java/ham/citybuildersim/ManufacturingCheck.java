package ham.citybuildersim;

import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Manufacturing;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/**
 * The ninth sector: what the city makes out of its own steel, and ships.
 *
 * WHAT THIS HAS TO PROVE, and why none of it is "the city got bigger". The
 * crime batch established that the long-run population of a city moves ten
 * percent on perturbations of one part in a million, so no ensemble this
 * harness could afford is evidence about a sector. Sixteen seeds of 333 years
 * say the effect is real and enormous - 6/16 cities past forty thousand
 * becoming 16/16, median 16,834 becoming 89,700 - and that measurement lives
 * in claude/manufacturing.md where a number that will drift belongs. What is
 * CHECKABLE is whether the thing works:
 *
 *   1. the two goods are export-only, flow not stock, and clear at the floor
 *   2. STEEL has a ceiling now, and it binds only when somebody here bids
 *   3. the templates are the arithmetic the design claims, at every steel price,
 *      and since MA3 their industry's books: its other purchases (BEA), its
 *      plant at its assets a sale and its margin (the 2022 Economic Census),
 *      the Machine Works at a machine shop's crew
 *   4. the traps: no gated post without a licence, and the staffing floor bites
 *   5. the two brakes are different - fabrication dies on the steel price,
 *      the machine works on the wage bill, and each is CAUSED here
 *   6. it books like everybody else, the audit holds, and it reloads - and
 *      since 0.7.83 (batch O6) it buys the oil on its line, lubricants at
 *      the spec's rate a tonne made
 *   7. after a bleed sale, its own plant must cover running costs for the
 *      recovery dial before a profitable new works is ordered (MR1)
 *
 * Every fixture causes its condition. The steel test moves the steel price
 * rather than waiting for a mill; the wage test moves the floor rather than
 * hoping a run drifts.
 */
public class ManufacturingCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-64s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-64s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    static void check(String label, double actual, double expected, double tol) {
        boolean ok = Math.abs(actual - expected) <= tol;
        if (!ok) {
            fails++;
            out.printf("%-64s FAIL  %.6f != %.6f%n", label, actual, expected);
        } else {
            out.printf("%-64s OK%n", label);
        }
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out;
        System.setOut(quiet);
        try { r.run(); } finally { System.setOut(real); }
    }

    static final String SHOP  = "Fabrication Shop";
    static final String WORKS = "Fabrication Works";
    static final String MACH  = "Machine Works";

    /**
     * The prices the three plants were costed on, written down (2026-09-13 to
     * 0.7.119): steel landed at the US band, and the two goods made of it.
     * Since 0.7.120 (batch I3; Jerus's Q6 and Q6b) steel is at the world's
     * price and each good fell by the steel in it; the sheds did not move, so
     * a shed is a year of what its plant billed at these.
     */
    static final double STEEL_WAS = 1.284 * PriceLevel.FACTOR, FABRICATED_WAS = 2.21 * PriceLevel.FACTOR, MACHINERY_WAS = 9.0 * PriceLevel.FACTOR;   // today's figures, priced at the founding's level (EP1)

    /** Steel's fall a tonne at the import price on 0.7.120, the figure Q6b moved each good by: 1.284 to .650. */
    static final double STEEL_FALL = STEEL_WAS - .650 * PriceLevel.FACTOR;

    /* ----- THE BOOKS IN LINE (MA3, 2026-12-07; docs/studies/manufacturing-margin.md 7.4, its prototype proto.py) -----
       What the three plants are held to since MA3: the real industry's. Source: U.S. Census Bureau, 2022 Economic Census
       (EC2231BASIC; docs/studies/manufacturing-margin/census-2022-basic.csv), and U.S. Bureau of Economic Analysis, input-output
       use tables before redefinitions, summary (bea-use-summary.csv, report.py): both US public domain. */

    /** Fabricated metal's (NAICS 332) gross depreciable assets at the year's end, at what they cost, over a year's shipments (the census's ASTEND over RCPTOT): a shop's or a works' build cost is this many years of its sales at the literals' mid-band (★3). */
    static final double FABRICATED_ASSETS_A_SALE = .4072;

    /** ...machinery's (333): the Machine Works'. */
    static final double MACHINERY_ASSETS_A_SALE = .3278;

    /** Fabricated metal's cash margin, 2022: shipments less materials, payroll, benefits, other operating expenses and rent, over shipments (the study's 5). */
    static final double FABRICATED_CASH_MARGIN = .204;

    /** ...machinery's (333). */
    static final double MACHINERY_CASH_MARGIN = .170;

    /** How far a works' margin may stand from its industry's and still be its industry's: the census's own six-digit industries stand 15.6-22.8% around fabricated metal's 20.4% and 11.9-17.0% around machinery's 17.0% (the study's 5). */
    static final double MARGIN_SPREAD = .05;

    /** What fabricated metal buys outside over its output net of what it buys from itself, the mean of BEA's 2017, 2022 and 2023 use tables (proto.py's BEA). */
    static final double FABRICATED_BOUGHT = .5330;

    /** ...and of that, what the game books on a line of its own (power, water, freight, repairs, rent, finance), which no works' consumables count. */
    static final double FABRICATED_ELSEWHERE = .0727;

    /** Machinery's (333) bought outside, as FABRICATED_BOUGHT. */
    static final double MACHINERY_BOUGHT = .5510;

    /** ...and booked on a line of the game's own, as FABRICATED_ELSEWHERE. */
    static final double MACHINERY_ELSEWHERE = .0497;

    /** A machine shop's shipments a worker a year, thousands of 2025 US$: the census's 332710, the Machine Works' crew since MA3 (★2). */
    static final double MACHINE_SHOP_SALES_A_WORKER = 197.4;

    /** The Machine Works' recipe changes' undone posts on 0.9.298, before its crew was cut (PE2, PE22 and B7: DIPLOMA, DIPLOMA, NO_DIPLOMA). */
    static final double[] MACH_UNDONE_WAS = { 840, 315, 11.623036649214654 };

    /** ...and its 173 posts then, which they were cut with. */
    static final double MACH_POSTS_WAS = 173;

    /** A good's mid-band literal, a unit: its two sides' mean, or its one side (fabricated steel is export-only), as WorldChain reads it. */
    static double midBand(Good g) {
        double in = g.worldImportPrice(), out = g.worldExportPrice();
        return Double.isFinite(in) && Double.isFinite(out) ? (in + out) / 2 : Double.isFinite(in) ? in : out;
    }

    /** What a building's recipe buys a month at the literals' mid-band. */
    static double goodsAtMid(BuildingsTemplate t) {
        double v = 0;
        for (java.util.Map.Entry<Good, Double> e : t.goodsUsed().entrySet()) v += e.getValue() * midBand(e.getKey());
        return v;
    }

    /* =====================================================================
       WHOSE COST IS IT - Sector.costShareOf(), guarded here because this is
       the harness that already knows about lines which buy one thing and sell
       another.

       TWO CLAIMS, AND THE FIRST IS THE ONE THAT MATTERS. A sector making ONE
       good must get a share of exactly 1, because multiplying by exactly 1 is
       the only thing that leaves all ten of today's sectors bit-identical to
       what they were before the split existed. The second is that a line
       making two goods DIVIDES its bill rather than duplicating it - the
       shares sum to one and neither is zero - which is the bug that stopped
       two ovens producing anything at all on 2026-09-15.
       ===================================================================== */
    static void costSharesAddUp(Game g) {
        System.out.println("\n--- a line's costs are split between its outputs, not charged twice ---");
        for (Sector s : g.getSectors().all()) {
            java.util.Set<Good> made = s.goodsMade();
            if (made.size() == 1) {
                Good only = made.iterator().next();
                check("   " + s.key() + " makes one good, so it carries all of its own cost",
                        s.costShareOf(only), 1.0, 0);
            } else if (made.size() > 1) {
                double sum = 0;
                boolean everyShareIsReal = true;
                for (Good o : made) {
                    double share = s.costShareOf(o);
                    sum += share;
                    if (!(share > 0 && share < 1)) everyShareIsReal = false;
                }
                check("   " + s.key() + " makes " + made.size() + " goods and its shares sum to one",
                        sum, 1.0, 1e-9);
                assertTrue("   ...with every one a real share, not nothing and not all of it",
                        everyShareIsReal);
            }
        }
    }

    public static void main(String[] args) throws Exception {

        out = System.out;
        quiet = new PrintStream(new OutputStream() { @Override public void write(int b) { } });

        /* ============ 1. two goods the city makes ============

           ONE OF THEM STOPPED BEING UNBUYABLE ON 2026-09-16, and this section
           is where that decision is recorded rather than where it is resisted.

           Both used to be export-only, and the reason was good: nothing in the
           city bought a beam or a machine, so both cleared at their floor and
           the wage bill and the steel bill were the whole of the question. Good's
           own header said what would end that - "the day something here buys
           one, it gets a ceiling that day" - and the thing that buys one is an
           assembly plant (see sectors.Automotive, the thirteenth sector).

           MACHINERY GOT THE CEILING AND FABRICATED STEEL DELIBERATELY DID NOT,
           which is the interesting half. A car is three and a half tonnes of
           fabricated steel and four hundred kilos of machinery: the bulky input
           is the one a city must be able to make for itself, the specialised
           one is the one every industrialising country has bought off a ship.
           So the chain still cannot be shortcut at the heavy end, and a city
           with its own machine works still wins - it buys at the local floor
           rather than the world's landed price.

           What forced it was a measurement rather than a preference: the
           4,000-month playtest builds 179 Fabrication Works and ZERO Machine
           Works, because this sector's planner scores its two products against
           each other every month and fabrication wins every month. An industry
           gated on a building the model never puts up is a dead branch.
           ==================================================================== */
        out.println("--- two goods that leave ---");

        Good[] kinds = { Good.FABRICATED_STEEL, Good.MACHINERY };
        for (Good g : kinds) {
            assertTrue(g.label() + " is exportable", g.exportable());
            assertTrue(g.label() + " is cut to order, not warehoused", !g.stockable());
            assertTrue(g.label() + " clears on the band", g.traded());
            assertTrue(g.label() + " is not tax exempt - zero-rated, like steel", !g.taxExempt());
            assertTrue(g.label() + " is sold by the tonne", "tonne".equals(g.unit()));
        }
        assertTrue("a beam still cannot be bought from the world, at any price",
                !Good.FABRICATED_STEEL.importable());
        assertTrue("...but a machine can, now that something here buys one",
                Good.MACHINERY.importable());
        assertTrue("...and the world charges a premium for it over what it pays",
                Good.MACHINERY.worldImportPrice() > Good.MACHINERY.worldExportPrice());

        assertTrue("shaped steel is worth more than the steel in it",
                Good.FABRICATED_STEEL.worldExportPrice() > Good.STEEL.worldImportPrice());
        assertTrue("...and a machine is worth more than the beam",
                Good.MACHINERY.worldExportPrice() > Good.FABRICATED_STEEL.worldExportPrice());

        GoodsMarket fab = new GoodsMarket(Good.FABRICATED_STEEL);
        fab.strike(1200, 0, 0);
        check("nobody here bidding - a tonne fetches the export floor",
                fab.getLocalPrice(), fab.floor(), 1e-12);
        check("...which at founding is the world's own price",
                fab.floor(), Good.FABRICATED_STEEL.worldExportPrice(), 1e-12);
        fab.setExchangeRate(2);
        check("a weak currency lifts what the work fetches",
                fab.floor(), Good.FABRICATED_STEEL.worldExportPrice() * 2, 1e-12);

        /* ============ 2. and steel has a ceiling now ============ */
        out.println("\n--- steel finally has somebody to sell to ---");

        assertTrue("steel is importable - something here buys it", Good.STEEL.importable());
        // ...at the world's price landed since 0.7.120 (batch I3, Q6): the US hot-rolled band, STEEL_WAS, until then.
        check("...at the world's hot-rolled price, landed", Good.STEEL.worldImportPrice(), STEEL_WAS - STEEL_FALL, 1e-12);
        assertTrue("...which is above what a mill gets shipping it out",
                Good.STEEL.worldImportPrice() > Good.STEEL.worldExportPrice());

        GoodsMarket st = new GoodsMarket(Good.STEEL);
        st.strike(1200, 0, 0);
        check("a city with mills and no fabricator: steel sits on the floor, as it always did",
                st.getLocalPrice(), st.floor(), 1e-12);
        st.strike(0, 0, 1200);
        check("a city with a fabricator and no mill pays the world's price",
                st.getLocalPrice(), st.ceiling(), 1e-12);
        st.strike(1200, 0, 1200);
        check("...and a city with both splits the difference",
                st.getLocalPrice(), (st.floor() + st.ceiling()) / 2, 1e-9);
        out.printf("   floor $%.0f, ceiling $%.0f, and a matched pair clears at $%.0f%n",
                st.floor() * 1000, st.ceiling() * 1000, st.getLocalPrice() * 1000);

        /* ============ 3. the templates are the design's arithmetic ============ */
        out.println("\n--- the three plants ---");

        Path root = TempDirs.create("mfgcheck");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Game plain = new Game(files);
        quietly(plain::run);
        BuildingManager bm = plain.getBuildingManager();

        costSharesAddUp(plain);

        String[] names = { SHOP, MACH, WORKS };
        Good[] makes = { Good.FABRICATED_STEEL, Good.MACHINERY, Good.FABRICATED_STEEL };
        // output a month, steel in, jobs, all-in build cost in thousands, the ground; MA3: the build at the census's assets a sale (31,800,
        // 19,440 and 79,558 before, a year of what each billed at the prices it was costed on) and the machine shop's crew (173 before)
        double[][] want = {
            { 1200, 1260, 135, 12947,  480000 },
            {  180,  261, 117, 10150,  150000 },
            { 3000, 3150, 276, 32350, 1150000 },
        };
        double[] assetsASale = { FABRICATED_ASSETS_A_SALE, MACHINERY_ASSETS_A_SALE, FABRICATED_ASSETS_A_SALE };
        double[] cashMargin = { FABRICATED_CASH_MARGIN, MACHINERY_CASH_MARGIN, FABRICATED_CASH_MARGIN };
        double[] bought = { FABRICATED_BOUGHT, MACHINERY_BOUGHT, FABRICATED_BOUGHT };
        double[] elsewhere = { FABRICATED_ELSEWHERE, MACHINERY_ELSEWHERE, FABRICATED_ELSEWHERE };

        for (int i = 0; i < names.length; i++) {
            BuildingsTemplate t = bm.getTemplateByName(names[i]);
            assertTrue(names[i] + " exists", t != null);
            if (t == null) continue;
            check(names[i] + ": what it makes a month", t.makes(makes[i]), want[i][0], 0);
            check(names[i] + ": steel it eats a month", t.uses(Good.STEEL), want[i][1], 0);
            check(names[i] + ": posts", jobsOf(t), want[i][2], 0);
            check(names[i] + ": all-in build cost",
                    t.getCashCost() + BuildingManager.MATERIALS_WORLD_PRICE * t.getConstructionMaterials(),
                    want[i][3] * PriceLevel.FACTOR, 12 * PriceLevel.FACTOR);   // the design's figure and its twelve thousand dollars of tolerance, priced at the founding's level
            check(names[i] + ": the ground it stands on", t.getLandSqFt(), want[i][4], 1);
            // The build cost was ONE YEAR of what the plant billed (2026-09-13 to MA3), the strong end of the game's own convention, so
            // that the land and not the shed was the brake. MA3 (★3): a real plant at cost is its industry's depreciable assets a sale,
            // 0.41 of a year's shipments for fabricated metal and 0.33 for machinery, and the plants stood at two to three times it.
            // The cash cost is that, of a year's sales at the literals' mid-band, to its thousand; its points and materials were cut
            // with it, so the all-in above is the old design's times the same. The land is still the brake: its ground did not move.
            double sales = t.makes(makes[i]) * midBand(makes[i]);
            check(names[i] + ": its cash cost is its industry's assets a sale, " + String.format("%.2f", assetsASale[i])
                            + " of a year's sales at the literals' mid-band (the 2022 Economic Census)",
                    t.getCashCost() / (12 * sales), assetsASale[i], .5 * PriceLevel.FACTOR / (12 * sales));
            // ★1: its other purchases are what its industry buys outside, less what the game books on its own lines, less what its
            // recipe buys at the literals' mid-band (proto.py's rule), to the tenth of a thousand the row is written in.
            check(names[i] + ": its consumables are its industry's purchases less its recipe's goods, at the literals' mid-band (BEA)",
                    t.getConsumables(), (bought[i] - elsewhere[i]) * sales - goodsAtMid(t), .05 * PriceLevel.FACTOR + 1e-9);
            // ...so what it keeps at the mid-band, its wages at the ladder paid and its own lines at its industry's share, is its
            // industry's margin: the wage bill a sale of its crew is its industry's.
            double keeps = (sales - goodsAtMid(t) - t.getConsumables() - payrollOf(t)) / sales - elsewhere[i];
            report(names[i] + ": at the literals' mid-band it keeps its industry's cash margin, within the census's own spread",
                    Math.abs(keeps - cashMargin[i]) <= MARGIN_SPREAD,
                    String.format("%.1f%% of its sales, the census's %.1f%%; its consumables %.1f%%, its wages %.1f%%", keeps * 100,
                            cashMargin[i] * 100, t.getConsumables() / sales * 100, payrollOf(t) / sales * 100));
            /*
             * ITS MARGIN OVER ITS STEEL HELD (0.7.120; Jerus's Q6b: "move them
             * with steel", so Manufacturing's returns hold). Steel fell
             * STEEL_FALL a tonne landed and each good by the steel in it - the
             * decided rows, rounded: fabricated steel .665 for 1.05 t (.6657),
             * machinery .9 for 1.45 t (.9193). So what a plant bills less the
             * steel it buys, both at the world's prices, is what it was but for
             * the rows' rounding: D$0.70 a tonne of fabricated steel and D$19.30
             * a tonne of machinery, under a third of a percent of its margin -
             * not the cent, which the rounded rows cannot give (★I3).
             */
            double was = makes[i] == Good.MACHINERY ? MACHINERY_WAS : FABRICATED_WAS;
            double steelIn = t.uses(Good.STEEL) / t.makes(makes[i]);
            double marginNow = makes[i].worldExportPrice() - steelIn * Good.STEEL.worldImportPrice();
            double marginWas = was - steelIn * STEEL_WAS;
            double rounding = steelIn * STEEL_FALL - (was - makes[i].worldExportPrice());
            report(names[i] + ": its margin over its steel a tonne, at the world's prices, is what it was but for the rows' rounding",
                    Math.abs((marginNow - marginWas) - rounding) < 1e-9 && Math.abs(rounding) < .003 * marginWas,
                    String.format("$%,.2f a tonne, was $%,.2f; the rounding $%.2f", marginNow * 1000, marginWas * 1000, rounding * 1000));
            assertTrue(names[i] + " is owned by the sector, not the city",
                    Sectors.MANUFACTURING.equals(t.getSector()));
            assertTrue(names[i] + " pays no upkeep - it pays maintenance like everyone",
                    t.getUpkeep() == 0);
            assertTrue(names[i] + " is filed with the mills it buys from",
                    t.getCategory() == BuildingType.HEAVY_INDUSTRY);
        }

        check("fabrication loses five percent of every tonne it cuts",
                bm.getTemplateByName(SHOP).uses(Good.STEEL)
                        / bm.getTemplateByName(SHOP).makes(Good.FABRICATED_STEEL), 1.05, 1e-9);
        check("...and the works loses the same, being the same trade",
                bm.getTemplateByName(WORKS).uses(Good.STEEL)
                        / bm.getTemplateByName(WORKS).makes(Good.FABRICATED_STEEL), 1.05, 1e-9);
        check("machining takes a tonne and a bit under a half",
                bm.getTemplateByName(MACH).uses(Good.STEEL)
                        / bm.getTemplateByName(MACH).makes(Good.MACHINERY), 1.45, 1e-9);

        /* ---- the table the design note claims, struck from the templates ---- */
        out.println("\n   what a plant clears exporting, per month, as a share of its build cost (MA3: its consumables paid):");
        out.println("                        revenue   steel  others   wages | on imported   mid band   at the floor");
        double[] steelAt = { Good.STEEL.worldImportPrice(),
                (Good.STEEL.worldImportPrice() + Good.STEEL.worldExportPrice()) / 2,
                Good.STEEL.worldExportPrice() };
        for (int i = 0; i < names.length; i++) {
            BuildingsTemplate t = bm.getTemplateByName(names[i]);
            if (t == null) continue;
            double revenue = t.makes(makes[i]) * makes[i].worldExportPrice();
            double payroll = payrollOf(t);
            double utilities = t.getElectricityConsumption() * plain.getEconomyManager().getPricePerWatt()
                    + t.getWaterConsumption() * plain.getEconomyManager().getPricePerWaterUnit();
            double cost = t.getCashCost() + BuildingManager.MATERIALS_WORLD_PRICE * t.getConstructionMaterials();
            double others = t.getConsumables();
            double[] ret = new double[3];
            for (int k = 0; k < 3; k++) {
                ret[k] = (revenue - t.uses(Good.STEEL) * steelAt[k] - others - payroll - utilities) / cost;
            }
            out.printf("   %-20s $%,8.0fk  %5.1f%%  %5.1f%%  %5.1f%% |    %.2f%%/mo   %.2f%%/mo      %.2f%%/mo%n",
                    names[i], revenue,
                    t.uses(Good.STEEL) * steelAt[0] / revenue * 100, others / revenue * 100, payroll / revenue * 100,
                    ret[0] * 100, ret[1] * 100, ret[2] * 100);

            /*
             * A GOOD BUSINESS AT EVERY STEEL PRICE, the fabricators: on the world's steel at the exporter's corner it still pays, and
             * better with a mill in the city. The old third line, "a good business either way" (1-4% of its cost a month, the shed
             * priced where the index read best), was the old shed's: since MA3 the shed is its industry's assets a sale and what it
             * keeps its industry's margin (both above), so it clears its industry's return on its plant at cost.
             *
             * THE MACHINE WORKS DOES NOT PAY AT THE CORNER, and no real machine maker would (MA3; the study's 5): machinery's band
             * runs a quarter either side of its mid-band (8.1 to 13.4), and a maker that keeps 17% of its sales at the going price
             * (the census's 333) loses selling a quarter under it, its purchases and wages fixed by what it makes. It pays at the
             * mid-band and above: it is built for a city that buys machinery, its car plants' (cap: 10-51 standing at m2400, ★2).
             */
            if (makes[i] == Good.MACHINERY) {
                double under = 1 - Good.MACHINERY.worldExportPrice() / midBand(Good.MACHINERY);
                report(names[i] + ": exporting at the floor on the world's steel it does not pay - machinery's band reaches further under its"
                                + " mid-band than its industry's margin - and at the mid-band it does",
                        ret[0] < 0 && under > cashMargin[i]
                                && t.makes(makes[i]) * midBand(makes[i]) - goodsAtMid(t) - others - payroll - utilities > 0,
                        String.format("%.2f%% of its cost a month at the corner; the floor %.0f%% under its mid, its industry keeps %.0f%%",
                                ret[0] * 100, under * 100, cashMargin[i] * 100));
            } else {
                assertTrue(names[i] + ": it pays even when the steel is the world's", ret[0] > 0);
            }
            assertTrue(names[i] + ": ...and pays better with a mill in the city",
                    ret[2] > ret[0]);
        }

        /*
         * THE TWO ARE BOUNDED BY DIFFERENT THINGS, which is the entire design
         * and the one assertion here that would fail if somebody "tidied" the
         * numbers into a single shape. Fabrication is steel and a fifth wages;
         * the machine works is a fifth steel and half wages - and since MA3
         * (★2) a machine shop's crew, 117 posts where it had 173: a third of
         * what it sells at the floor in wages, still past twice its steel.
         */
        BuildingsTemplate shop = bm.getTemplateByName(SHOP), mach = bm.getTemplateByName(MACH);
        double shopRev = shop.makes(Good.FABRICATED_STEEL) * Good.FABRICATED_STEEL.worldExportPrice();
        double machRev = mach.makes(Good.MACHINERY) * Good.MACHINERY.worldExportPrice();
        double shopSteel = shop.uses(Good.STEEL) * Good.STEEL.worldImportPrice() / shopRev;
        double machSteel = mach.uses(Good.STEEL) * Good.STEEL.worldImportPrice() / machRev;
        double shopPay = payrollOf(shop) / shopRev, machPay = payrollOf(mach) / machRev;
        // ...its steel half again its wages at the world's price since 0.7.120 (44% of its sales to 29%), where at the US band it
        // was three times them (61% to 20%): Q6 moved what steel costs it, Q6b what it sells for, and the margin held.
        report("fabrication lives and dies on the steel price: its steel its biggest bill, past its wages",
                shopSteel > shopPay && shopSteel > machSteel * 3,
                String.format("steel %.0f%% of its sales, wages %.0f%%", shopSteel * 100, shopPay * 100));
        report("...and the machine works on the wage bill", machPay > 2 * machSteel,
                String.format("wages %.0f%% of its sales, steel %.0f%%", machPay * 100, machSteel * 100));
        // ★2: the machine shop's crew, what a machine shop's worker sells (the census's 332710) of its sales at the mid-band, each
        // trade rounded; and its recipe changes' undone posts cut with its posts, so a 1900 works is the old one's shape.
        double machSales = mach.makes(Good.MACHINERY) * midBand(Good.MACHINERY);
        double crew = 12 * machSales / PriceLevel.FACTOR / MACHINE_SHOP_SALES_A_WORKER;
        report("the machine works runs a machine shop's crew: a post for each US$197.4 thousand it sells a year at the mid-band",
                Math.abs(jobsOf(mach) - crew) < 1,
                String.format("%.0f posts, %.1f at a machine shop's sales a worker", jobsOf(mach), crew));
        java.util.List<Double> undone = new java.util.ArrayList<>();
        for (RecipeChange c : mach.getRecipeChanges()) undone.addAll(c.jobs().values());
        boolean scaled = undone.size() == MACH_UNDONE_WAS.length;
        double k = crew / MACH_POSTS_WAS;
        double[] wasCut = MACH_UNDONE_WAS.clone();
        for (int i = 0; i < wasCut.length; i++) wasCut[i] *= k;
        java.util.Arrays.sort(wasCut);
        java.util.Collections.sort(undone);
        for (int i = 0; scaled && i < undone.size(); i++) scaled = Math.abs(undone.get(i) - wasCut[i]) < 1e-9 * wasCut[i];
        report("...and its recipe changes' undone posts cut with them", scaled, undone + " at " + String.format("%.5f", k));
        // ...the three together, its steel, its other purchases (★1) and its wages, under one for each at the mid-band, and for
        // fabrication at the floor too: the machine works' corner is above.
        double shopOthers = shop.getConsumables() / shopRev, machMid = mach.uses(Good.STEEL) * midBand(Good.STEEL) / machSales
                + mach.getConsumables() / machSales + payrollOf(mach) / machSales;
        report("neither is a business at all if its bills all bite: its steel, its other purchases and its wages are under one",
                shopSteel + shopOthers + shopPay < 1 && machMid < 1,
                String.format("the shop %.0f%% at the exporter's corner, the machine works %.0f%% at the mid-band",
                        (shopSteel + shopOthers + shopPay) * 100, machMid * 100));

        /* ---- and the ground is the brake, which is the other half of it ---- */
        BuildingsTemplate works = bm.getTemplateByName(WORKS);
        BuildingsTemplate foundry = bm.getTemplate(HeavyIndustry.ARC_FURNACE);
        double perJob = foundry.getLandSqFt() / jobsOf(foundry);
        out.printf("   ground a post: shop %,.0f, works %,.0f, machine works %,.0f, steel foundry %,.0f sq ft%n",
                shop.getLandSqFt() / jobsOf(shop), works.getLandSqFt() / jobsOf(works),
                mach.getLandSqFt() / jobsOf(mach), perJob);
        assertTrue("a fabrication yard takes more ground a post than a steel mill",
                shop.getLandSqFt() / jobsOf(shop) > perJob
                        && works.getLandSqFt() / jobsOf(works) > perJob);
        assertTrue("...and more than anything else an investor builds",
                shop.getLandSqFt() / jobsOf(shop)
                        > bm.getTemplateByName("Contact Centre").getLandSqFt() / 300.0);
        assertTrue("the machine works does not - machining happens indoors",
                mach.getLandSqFt() / jobsOf(mach) < perJob);
        assertTrue("...and pays for its density in power instead",
                mach.getElectricityConsumption() / jobsOf(mach)
                        > 3 * shop.getElectricityConsumption() / jobsOf(shop));

        /* ============ 4. the traps ============ */
        out.println("\n--- the traps the eighth sector paid for ---");

        for (String n : names) {
            BuildingsTemplate t = bm.getTemplateByName(n);
            if (t == null) continue;
            for (JobType job : JobType.values()) {
                if (t.getJobs(job) <= 0) continue;
                if (!PopulationManager.isGated(job)) continue;
                assertTrue(n + " only has gated posts it declares a licence for",
                        job == t.getRequiresLicence());
            }
        }
        assertTrue("no plant here needs a licence at all - none of them practise anything",
                bm.getTemplateByName(SHOP).getRequiresLicence() == null
                        && bm.getTemplateByName(MACH).getRequiresLicence() == null
                        && bm.getTemplateByName(WORKS).getRequiresLicence() == null);
        out.println("   (thirty gated finance posts in an ungated building put the eighth");
        out.println("    sector's payroll at 95% of revenue and sent it bust nineteen times.)");

        check("the staffing floor is eighty percent", Sector.MIN_STAFFABLE_TO_ORDER, .80, 0);

        Game village = new Game(files);
        quietly(() -> {
            village.run();
            village.getLandManager().setOwnedSqFt(village.getLandManager().getOwnedSqFt() + 200_000_000L);
        });
        Manufacturing small = village.getSectors().manufacturing();
        double staffable = small.staffableShare(bm.getTemplateByName(WORKS));
        out.printf("   a village could staff %.0f%% of a two-hundred-and-seventy-six-post works%n",
                staffable * 100);
        assertTrue("a village cannot staff the biggest plant in the game",
                staffable < Sector.MIN_STAFFABLE_TO_ORDER);
        BusinessInvestment.Decision no = small.plan(village.getBusinessInvestment(), village);
        assertTrue("...so the sector does not ask for one", !no.build);
        assertTrue("...and says why, in people rather than money",
                no.reason != null && no.reason.contains("staff"));
        out.println("   \"" + no.reason + "\"");

        /* ============ 5. the two brakes, each caused ============ */
        out.println("\n--- what closes it, and it is not the same thing twice ---");

        Game city = new Game(files);
        // WN3 (the world market): the steel brake's premise is the literals' price chain - steel is 35% of what a shop bills at Good's
        // STEEL .47 and FABRICATED_STEEL 1.545 (Good, 436), so half again on steel takes nine tenths of what a shop clears. On the world's band
        // for 2000 steel lands at .43 of its literal and fabricated steel at 1.94 times its own (3.00 a tonne), steel is 14% of the bill and
        // a shop clears $1,312k against $274k: half again takes 14% of it, not nine tenths. The works trade at the literals.
        city.playOnLiterals();
        quietly(() -> {
            city.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its buildings
            // are placed free, but their running costs - and three years of a
            // quadrupled wage floor below - come out of the treasury month after
            // month, and on the D$100M a city founds with since 0.7.10 it ran dry
            // and simulateMonths() stopped short: 26 of the 36 months never ran.
            // Given the D$2.5B it assumed, the Wealthy preset's, explicitly.
            city.setCashForTest(Founding.WEALTHY_CASH);
            /*
             * FC1: NO SECTOR ASKS TO BUILD IN THIS TOWN. It has the founding's one yard and no depot, so until FC1 what the planners
             * ordered mostly waited (the builders' trap) and the town was the one stood up by hand below: two shops, one machine works.
             * With the foreign crews the orders are built (a Fabrication Works, a Vehicle Works, five depots, a bakery, a contact centre,
             * a boutique, five diners in the 24 months: 5,400 tonnes of fabricating capacity where the two shops are 2,400, and 14.4 of
             * the 197.4 it sold kept at home). The assertions below are about the shops and the machine works, so the planners are held,
             * as section 6 holds the mills (BusinessInvestment.holdSector()).
             */
            for (String sector : Sectors.KEYS) city.getBusinessInvestment().holdSector(sector);
            BuildingManager b = city.getBuildingManager();
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 400_000_000L);
            b.addStack(b.getTemplateByName("House"), 2000, true);
            b.addStack(b.getTemplateByName("Convenience Store"), 40, true);
            b.addStack(b.getTemplateByName("Coal Power Plant"), 2, true);
            b.addStack(b.getTemplateByName("Water Treatment Plant"), 2, true);
            b.addStack(b.getTemplateByName("Paved Road"), 40, true);
            b.addStack(b.getTemplateByName(SHOP), 2, true);
            b.addStack(b.getTemplateByName(MACH), 1, true);
            for (int i = 0; i < 24; i++) city.simulateMonths(1);
        });

        Manufacturing man = city.getSectors().manufacturing();
        check("two shops is 2,400 tonnes of fabricating capacity",
                man.getCapacity(Good.FABRICATED_STEEL), 2400, 0);
        check("...and one machine works is 180 of machinery",
                man.getCapacity(Good.MACHINERY), 180, 0);
        assertTrue("it sold something", man.statement().revenue > 0);
        assertTrue("...and every tonne of it left the city", man.statement().exports > 0);
        check("everything it sold, it exported",
                man.statement().exports, man.statement().revenue, 1e-6);
        assertTrue("it bought steel to do it", man.statement().inputs > 0);
        out.printf("   steel is %.0f%% of what it billed, its other purchases %.0f%% and wages %.0f%%%n",
                man.steelShare() * 100, man.consumablesShare() * 100, man.payrollShare() * 100);
        // MA3 (★1): the consumables its works bought are on its statement's input line apart from its steel, and the screen's cost share
        // is the books' own, its inputs and its wage bill over what it sold.
        Sector.Statement books = man.statement();
        report("its works' other purchases are on its books, apart from its steel",
                man.consumablesShare() > 0 && books.otherInputs.getOrDefault(Sector.CONSUMABLES, 0.0) > 0,
                String.format("D$%,.1fk of consumables", books.otherInputs.getOrDefault(Sector.CONSUMABLES, 0.0)));
        report("the three together are the books' own: its inputs and its wages over what it sold",
                Math.abs(man.costShare() - (books.inputs + books.payroll) / books.revenue) < 1e-12,
                String.format("%.4f against %.4f", man.costShare(), (books.inputs + books.payroll) / books.revenue));
        assertTrue("the three together are under one, or it would be shedding",
                man.costShare() > 0 && man.costShare() < 1);

        BusinessInvestment plans = city.getBusinessInvestment();

        // THE STEEL PRICE. Move the world's steel, not the city: nothing about
        // the plants, the staff or the clients changes.
        double baseShop = man.estimatedMonthlyProfit(shop, plans);
        double baseMach = man.estimatedMonthlyProfit(mach, plans);
        GoodsMarket steel = city.getMarkets().get(Good.STEEL);
        double wasSteel = steel.getLocalPrice();
        // Half again, which is roughly what losing the city's mills does to a
        // fabricator - not a contrived multiple.
        steel.setLocalPrice(wasSteel * 1.5);
        double dearShop = man.estimatedMonthlyProfit(shop, plans);
        double dearMach = man.estimatedMonthlyProfit(mach, plans);
        out.printf("   steel at $%.0f: a shop clears $%,.0fk and a machine works $%,.0fk%n",
                wasSteel * 1000, baseShop, baseMach);
        out.printf("   steel at $%.0f: a shop clears $%,.0fk and a machine works $%,.0fk%n",
                wasSteel * 1500, dearShop, dearMach);
        assertTrue("dear steel makes another shop worth less", dearShop < baseShop);
        // ...nearly all it clears since 0.7.120 - at the world's steel price half again is $331 a tonne, not the $640 it was at
        // the US band, and the shop clears what it did at the landed price (Q6b) - where until then it put the shop under water.
        report("...far less: it is most of what a shop spends, and half again on it takes nine tenths of what a shop clears",
                dearShop < .1 * baseShop,
                String.format("%,.1fk from %,.1fk; the machine works %,.1fk from %,.1fk", dearShop, baseShop, dearMach, baseMach));
        // MA3: "...while the machine works is still worth building" read a works that paid exporting at the floor. With its industry's
        // purchases it does not (the three plants, above: no machine maker would at a quarter under the going price), so here it is
        // its purchases and its wages that hold it, not its steel: half again on steel takes under a tenth of what it sells.
        double machAtFloor = mach.makes(Good.MACHINERY) * Good.MACHINERY.worldExportPrice();
        report("...while half again on steel moves the machine works by under a tenth of what it sells - its steel is not its brake",
                baseMach - dearMach > 0 && baseMach - dearMach < .1 * machAtFloor,
                String.format("%,.1fk of D$%,.1fk a month", baseMach - dearMach, machAtFloor));
        assertTrue("...which is the whole point of having both",
                (baseShop - dearShop) > 3 * (baseMach - dearMach));
        steel.setLocalPrice(wasSteel);

        // THE WAGE BILL, from the other side. Move the floor every wage is
        // built on; the machine works is the one that closes.
        double cheapMach = man.estimatedMonthlyProfit(mach, plans);
        double cheapShop = man.estimatedMonthlyProfit(shop, plans);
        // WG1 (2026-11-10): the floor lifts only the wages under it, and only where it is law. From R0 to OP1 this 1900 town had no minimum wage
        // until 1918, where until WG1 the dial was the ladder's anchor and moved every wage fourfold, law or none; the minimum wage is open from
        // the founding since OP1, so the floor is law when it is raised. Four times the floor in force is 3.4 times the going rate, past the
        // rungs nearly every post is paid (spec-wages 3.8).
        double floor = city.getLabourMarket().getMinimumWage();
        quietly(() -> {
            city.getLabourMarket().setFloorBinding(true);
            city.getLabourMarket().setMinimumWage(floor * 4);
            for (int i = 0; i < 36; i++) city.simulateMonths(1);
        });
        double heldByFloor = 0;
        for (double w : city.getPopulationManager().workersPaidTheFloor(city.getLabourMarket())) heldByFloor += w;
        double employed = city.getPopulationManager().getJobsFilled();
        out.printf("   the floor x4 is law: %,.0f of %,.0f workers paid it%n", heldByFloor, employed);
        assertTrue("fixture: the floor four times over is law, and most of the city's workers are paid it",
                city.getLabourMarket().isFloorBinding() && employed > 0 && heldByFloor > .5 * employed);
        double dearWageMach = man.estimatedMonthlyProfit(mach, plans);
        double dearWageShop = man.estimatedMonthlyProfit(shop, plans);
        out.printf("   wages x4: a machine works goes $%,.0fk -> $%,.0fk, a shop $%,.0fk -> $%,.0fk%n",
                cheapMach, dearWageMach, cheapShop, dearWageShop);
        assertTrue("quadrupling the wage floor makes another machine works worth less",
                dearWageMach < cheapMach);
        assertTrue("...and it is the machine works that gives way first",
                (cheapMach - dearWageMach) / Math.max(1, Math.abs(cheapMach))
                        > (cheapShop - dearWageShop) / Math.max(1, Math.abs(cheapShop)));

        /* ============ 6. the books, the audit, and a reload ============ */
        out.println("\n--- it books like everybody else ---");

        Game booked = new Game(files);
        quietly(() -> {
            booked.run();
            // THE DEFAULTS PUT BACK IN THE FIXTURE (R0, OP1): the capacity read below is what the makers' planner builds in this city, and it
            // builds against the profit a city's taxes and wage floor leave. This section was written for a city that taxes from its first month
            // and pays the floor; until OP1 on history's dates it had neither until 1916-1918. Since OP1 every lever is open from the founding,
            // and the defaults are put back before a month.
            booked.getEconomyManager().getTaxPolicy().reset();
            BuildingManager b = booked.getBuildingManager();
            booked.getLandManager().setOwnedSqFt(booked.getLandManager().getOwnedSqFt() + 400_000_000L);
            b.addStack(b.getTemplateByName("House"), 2000, true);
            b.addStack(b.getTemplateByName("Convenience Store"), 40, true);
            b.addStack(b.getTemplateByName("Coal Power Plant"), 2, true);
            b.addStack(b.getTemplateByName("Water Treatment Plant"), 2, true);
            b.addStack(b.getTemplateByName("Paved Road"), 40, true);
            b.addStack(b.getTemplate(HeavyIndustry.ARC_FURNACE), 2, true);
            b.addStack(b.getTemplateByName(SHOP), 2, true);
            b.addStack(b.getTemplateByName(MACH), 1, true);
            /*
             * ...AND THE MILLS ARE HELD (0.7.120, batch I3): at steel's world
             * price a furnace on imported scrap selling its steel at home barely
             * pays (the study's case D, 0.2% of its cost a month, before its
             * repairs and tax), and Iron &
             * Steel's planner sheds it inside two years - the furnaces stood
             * here for their tonnage would be gone before they are read. An
             * assertion whose subject is decided by a planner is an assertion
             * about the planner. The fabricators are held too since BA1
             * (2026-11-02): with no cap on orders their planner, steel next door,
             * opened more shops inside the two years, and the plants this section
             * reads are the two shops and the machine works it stood here.
             */
            booked.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
            booked.getBusinessInvestment().holdSector(Sectors.MANUFACTURING);
            for (int i = 0; i < 24; i++) booked.simulateMonths(1);
        });

        double worstBooks = 0;
        for (SectorBooks.SectorMonth s : booked.getSectorBooks().thisMonth()) {
            worstBooks = Math.max(worstBooks, Math.abs(s.unexplained()));
        }
        assertTrue("every sector's statement still foots", worstBooks < 1e-6);
        assertTrue("and the money identity holds with a ninth sector in it",
                booked.getLastMoneyAudit().relative() < 1e-9);

        Manufacturing withMill = booked.getSectors().manufacturing();
        Sector mills = booked.getSectors().heavyIndustry();
        double steelPrice = booked.getMarkets().get(Good.STEEL).getLocalPrice();
        out.printf("   with two foundries next door, steel clears at $%.0f - floor $%.0f, ceiling $%.0f%n",
                steelPrice * 1000,
                booked.getMarkets().get(Good.STEEL).floor() * 1000,
                booked.getMarkets().get(Good.STEEL).ceiling() * 1000);
        assertTrue("the mills sold steel at home for the first time in this game's history",
                mills.statement().localSales > 0);
        assertTrue("...and got more than the ship would have paid",
                steelPrice > booked.getMarkets().get(Good.STEEL).floor());
        assertTrue("...and less than the fabricator would have paid the world",
                steelPrice <= booked.getMarkets().get(Good.STEEL).ceiling() + 1e-9);
        assertTrue("the fabricators bought from them", withMill.input(Good.STEEL).boughtLocal > 0);

        /*
         * ...AND THE OIL ON THE LINE (0.7.83, batch O6;
         * docs/studies/spec-oil.md 2.5): LUBRICANTS on each plant's uses, ten
         * litres a tonne of machinery and two a tonne of fabricated steel,
         * bought on the market as the steel is - a maker's input, bought whole
         * at the operating rate - from the world here, the city having no lube
         * plant.
         */
        double oil = 2 * 1200 * Manufacturing.LUBRICANT_LITRES_A_TONNE_FABRICATED
                + 180 * Manufacturing.LUBRICANT_LITRES_A_TONNE_OF_MACHINERY;
        check("the plants take lubricants at the spec's rate a tonne made: two shops' and a machine works' litres a month",
                withMill.getInputAtCapacity(Good.LUBRICANTS), oil, 0);
        Sector.Input lub = withMill.input(Good.LUBRICANTS);
        assertTrue("...a maker's input, bid whole at the operating rate and bought: from the world, with no lube plant here",
                withMill.isUser(Good.LUBRICANTS) && lub.bid > 0 && Math.abs(lub.bid - lub.needed) <= 1e-9 * lub.needed
                        && Math.abs(lub.imported - lub.bid) <= 1e-9 * lub.bid && lub.boughtLocal == 0
                        && booked.getSectors().automotive().isUser(Good.LUBRICANTS));
        assertTrue("...and on the statement as an import of lubricants",
                withMill.statement().bought.getOrDefault(Good.LUBRICANTS, new Sector.Split()).abroad > 0);

        assertTrue("Manufacturing is the ninth sector",
                Sectors.KEYS.length > 8 && Sectors.KEYS[8].equals(Sectors.MANUFACTURING));
        assertTrue("...and the share register is the sectors and the bank",
                Equity.COMPANIES.length == Sectors.KEYS.length + 1);
        // No assertion on GameVersion.SAVE_FORMAT here. There was one, pinned
        // at 23, and it went red the morning the TENTH sector bumped it to 24 -
        // a harness about fabricated steel failing over a number it does not
        // own. What this harness cares about is that a city with plants in it
        // saves and comes back, which is the next four lines.

        quietly(() -> booked.saveGame(10));
        Game back = new Game(files);
        quietly(() -> { back.run(); back.loadGame(10); });
        Manufacturing there = back.getSectors().manufacturing();
        check("a reloaded city has the same fabricating capacity",
                there.getCapacity(Good.FABRICATED_STEEL),
                withMill.getCapacity(Good.FABRICATED_STEEL), 0);
        check("...the same machinery capacity",
                there.getCapacity(Good.MACHINERY), withMill.getCapacity(Good.MACHINERY), 0);
        check("...the same cash",
                back.getEconomyManager().getSectorCash(Sectors.MANUFACTURING),
                booked.getEconomyManager().getSectorCash(Sectors.MANUFACTURING), 1e-9);
        check("...and the same steel price, restored rather than recomputed",
                back.getMarkets().get(Good.STEEL).getLocalPrice(), steelPrice, 1e-9);

        expansionAfterBleed();

        out.println();
        if (fails == 0) {
            out.println("Manufacturing works: the world pays by the tonne, the steel price decides"
                    + " the shops and the wage bill decides the machine works.");
        } else {
            out.println(fails + " check(s) failed.");
        }
        System.exit(fails);
    }

    /** The fixture causes a lent bleed; new works remain profitable and staffable throughout the recovery. */
    static void expansionAfterBleed() throws Exception {
        out.println("\n--- MR1: the market's own recovery after a bleed sale ---");
        GameFiles files = GameFiles.scratch("manufacturing-recovery");
        Game city = new Game(files);
        city.playOnLiterals();
        quietly(() -> {
            city.run();
            city.getLandManager().setOwnedSqFt(city.getLandManager().getOwnedSqFt() + 400_000_000L);
            PopulationManager people = city.getPopulationManager();
            people.setPopulation(40_000);
            people.restoreWorkforce(20_000);
            people.restoreSkilledHeads(new double[] { 0, 5_000, 5_000, 5_000 });
            people.updateJobs(new long[JobType.values().length]);
        });
        Manufacturing maker = city.getSectors().manufacturing();
        BusinessInvestment plans = city.getBusinessInvestment();
        plans.setLandAvailable(400_000_000, 0);
        BuildingManager buildings = city.getBuildingManager();
        String key = maker.key();
        BusinessInvestment.Decision first = maker.plan(plans, city);
        report("a sector without a losing record can open its first works", first.build, first.reason);
        BuildingsTemplate prospect = first.build ? first.template : buildings.getTemplateByName(WORKS);
        assertTrue("the prospective new works has workers, positive earnings and a positive cost",
                maker.staffing(prospect).passes() && maker.estimatedMonthlyProfit(plans.newUnit(prospect), plans) > 0
                        && plans.getCostOf(prospect, 1) > 0);
        BuildingsTemplate shop = buildings.getTemplateByName(SHOP);
        quietly(() -> {
            buildings.addStack(shop, 2, true);
            city.getEconomyManager().setSectorCash(key, 1_000);
        });
        BusinessInvestment.Decision healthy = maker.plan(plans, city);
        assertTrue("the standing shops have a profitable, staffable expansion case", healthy.build);
        boolean shortUnlentUnchanged = true;
        for (int month = 0; month < BusinessInvestment.DISTRESS_LOSS_MONTHS / 2; month++) {
            runningMonth(maker, plans, -1, 0);
            shortUnlentUnchanged &= sameOrder(maker.plan(plans, city), healthy);
        }
        assertTrue("a short unlent loss spell orders exactly as before the losses",
                shortUnlentUnchanged && maker.getCash() > 0
                        && city.getEconomyManager().getBusinessDebtManager().getPrincipal(key) == 0);
        check("an unlent short spell never arms the recovery hold",
                maker.getExpansionRecoveryMonths(), Manufacturing.EXPANSION_RECOVERY_MONTHS, 0);
        runningMonth(maker, plans, 1, 0);
        quietly(() -> city.getEconomyManager().getBusinessDebtManager().issueLoan(key, 1_000, city.getMonth()));
        boolean lentBeforeRunwayUnchanged = true;
        for (int month = 1; month < BusinessInvestment.DISTRESS_LOSS_MONTHS; month++) {
            runningMonth(maker, plans, -1, 0);
            lentBeforeRunwayUnchanged &= sameOrder(maker.plan(plans, city), healthy);
        }
        assertTrue("even lent losses below the distress runway leave ordering unchanged", lentBeforeRunwayUnchanged);
        runningMonth(maker, plans, -1, 0);
        BusinessInvestment.Decision sale = plans.planDistressRetirement(maker, maker.getCash(), 0);
        assertTrue("its lender covered the losses and the bleed sells one of two shops",
                sale.build && sale.template == shop && sale.quantity == 1
                        && sale.reason.contains("lender covered"));
        if (sale.build) buildings.retire(sale.template, sale.quantity);
        check("the remaining plant is one shop", buildings.getQuantity(shop.getId()), 1, 0);
        assertTrue("the loss-making market orders no new works", !maker.plan(plans, city).build);
        quietly(() -> city.saveGame(10));
        Game back = new Game(files);
        quietly(() -> { back.run(); back.loadGameSave(10); });
        back.getBusinessInvestment().setLandAvailable(400_000_000, 0);
        check("a disk save preserves zero recovery after the bleed",
                back.getSectors().manufacturing().getExpansionRecoveryMonths(), 0, 0);
        BusinessInvestment.Decision zeroLoaded = back.getSectors().manufacturing().plan(back.getBusinessInvestment(), back);
        assertTrue("loading the just-bled market names operating recovery, with land available",
                !zeroLoaded.build && zeroLoaded.reason.contains("operating recovery:"));

        runningMonth(maker, plans, 1, 0);
        assertTrue("one paying month after the bleed is not sustained recovery", !maker.plan(plans, city).build);
        plans.noteOpened(key);
        assertTrue("opening a plant does not erase the market's recovery record", !maker.plan(plans, city).build);
        // Liquidation receipts must not masquerade as recovery of the plant's own trade.
        runningMonth(maker, plans, -1, 2);
        assertTrue("a positive statement from scrap sales still holds expansion", !maker.plan(plans, city).build);
        int recovery = Manufacturing.EXPANSION_RECOVERY_MONTHS;
        boolean heldThroughout = true;
        for (int month = 1; month < recovery; month++) {
            runningMonth(maker, plans, 1, 0);
            heldThroughout &= !maker.plan(plans, city).build;
        }
        assertTrue("every paying month below the recovery dial still holds expansion", heldThroughout);
        assertTrue("the held order still has workers and a positive estimated profit",
                maker.staffing(prospect).passes() && maker.estimatedMonthlyProfit(plans.newUnit(prospect), plans) > 0);
        check("scrap receipts reset recovery before the paying months were counted",
                maker.getExpansionRecoveryMonths(), recovery - 1, 0);
        quietly(() -> city.saveGame(10));
        quietly(() -> back.loadGameSave(10));
        back.getBusinessInvestment().setLandAvailable(400_000_000, 0);
        Manufacturing loaded = back.getSectors().manufacturing();
        check("a disk save carries the exact recovery count", loaded.getExpansionRecoveryMonths(), recovery - 1, 0);
        BusinessInvestment.Decision belowLoaded = loaded.plan(back.getBusinessInvestment(), back);
        assertTrue("loading below the dial names operating recovery, with land available",
                !belowLoaded.build && belowLoaded.reason.contains("operating recovery:"));
        runningMonth(maker, plans, 0, 0);
        BusinessInvestment.Decision recovered = maker.plan(plans, city);
        assertTrue("at the dial, covering running costs permits the profitable order again", recovered.build);
        assertTrue("interest-only net losses do not prevent operating recovery", maker.statement().netIncome < 0);
        runningMonth(loaded, back.getBusinessInvestment(), 0, 0);
        check("the loaded plant reaches the same recovery boundary", loaded.getExpansionRecoveryMonths(), recovery, 0);
        assertTrue("the loaded plant with land can order once recovery is complete",
                loaded.plan(back.getBusinessInvestment(), back).build);
        runningMonth(maker, plans, -1, 0);
        assertTrue("an isolated loss after completed recovery orders as before", sameOrder(maker.plan(plans, city), recovered));

        SectorState older = maker.toState();
        older.extras.remove("expansionRecoveryMonths");
        maker.restore(older);
        check("an absent older-save field has no invented operating history", maker.getExpansionRecoveryMonths(), recovery, 0);
        maker.reset();
        check("a new game starts without a losing record", maker.getExpansionRecoveryMonths(), recovery, 0);
    }

    /** Compare the real planner's whole positive order, not a copied profitability formula. */
    static boolean sameOrder(BusinessInvestment.Decision actual, BusinessInvestment.Decision expected) {
        return actual.build == expected.build && actual.template == expected.template
                && actual.quantity == expected.quantity && java.util.Objects.equals(actual.reason, expected.reason);
    }

    /** Close a controlled trading result through the same banking and history doors as the real month. */
    static void runningMonth(Manufacturing maker, BusinessInvestment plans, double running, double scrap) {
        Sector.Statement statement = new Sector.Statement();
        statement.operatingIncome = running + scrap;
        statement.interest = 10;
        if (scrap != 0) statement.otherParts.put(OldMetal.SOLD, scrap);
        maker.restoreStatement(statement);
        maker.bank(0);
        plans.recordSectorResult(maker.key(), maker.statement().netIncome);
        plans.recordOperatingResult(maker);
    }

    static double jobsOf(BuildingsTemplate t) {
        double n = 0;
        for (JobType job : JobType.values()) n += t.getJobs(job);
        return n;
    }

    static double payrollOf(BuildingsTemplate t) {
        double n = 0;
        for (JobType job : JobType.values()) n += t.getJobs(job) * PayTier.of(job).getMonthlyWage();
        return n;
    }
}
