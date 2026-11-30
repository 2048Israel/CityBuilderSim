package ham.citybuildersim.sectors;

import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.Good;
import ham.citybuildersim.HydroSites;

/**
 * The mills - Iron & Steel since 0.7.120, under the key it was saved by,
 * "Heavy Industry": the arc furnaces, which melt scrap into steel, and since
 * 0.7.123 the integrated route from ore and coke to steel and the yards that
 * sort the city's old steel into scrap - steel sold to the city's fabricators
 * or abroad, every works built by what pays.
 *
 * WHY (0.7.120, batch I3; docs/studies/spec-materials.md 2.1 and 2.3, and
 * Jerus's Q2, Q4 and Q6 of 2026-10-08). Until then a mill bought IRON - "iron
 * ore, and the scrap that stands in for it" - local ore first and imported
 * scrap for the rest, sold steel at the US band (1.284 / .847), and was built
 * only into spare local ore: "no spare local ore to smelt" was its plan's gate,
 * and an order the sector could not make a case for was the borrowing
 * spiral the investment engine was written to end. Three of Jerus's answers
 * took that apart. Scrap splits from ore (Q4): the furnaces take SCRAP, and
 * IRON is ore alone, which nothing here uses until the integrated route
 * (batch I4). Steel goes to the world's price (Q6: .650 / .470), at which a
 * mill on imported scrap loses money exporting and earns a little replacing
 * imports. And the sector is renamed Iron & Steel (Q2), its saved key kept.
 *
 * SO IT IS A ProcessingSector (I2's base), and its plan is SpreadPlanner's
 * like every works of the materials chains (the study's 1.2): each furnace a
 * candidate earning its steel at what the city would otherwise pay or get
 * for it (outValue(): the import price for as much as the city imports, the
 * export price past it) less its scrap at what the city would otherwise get
 * or pay for that (inValue()), less its wages, power, water, repairs, tax
 * and consumables, asked the ground, the staff and the money on its whole
 * cost (decision A); the best on its cost ordered, one in flight; a kind
 * whose last furnace earns below nothing six months running the one the
 * spare-capacity rule may sell (idle, then shed). The study's four cases
 * for the two furnaces (its 2.5, at parity): the Electric Arc Furnace -0.5,
 * -0.1, 0.7 and 0.2% of its cost a month, the Steel Mini-Mill -0.5, 0.1, 1.0
 * and 0.4% - thin, and left as they are (its 10.2): built where the city's
 * fabricators import steel and its own scrap is cheap, shed where neither
 * holds. MaterialsCheck 9 holds the rows to the study.
 *
 * THE INTEGRATED ROUTE AND OLD STEEL (0.7.123, batch I4;
 * docs/studies/spec-materials.md 2.2, 2.7, 2.8 and 2.9, the study's 2.4 to 2.7;
 * Jerus's Q4, Q6, Q7, Q8, Q19 and Q20 of 2026-10-08). Seven more rows, each a
 * candidate the same way:
 *   - the SCRAP YARD sorts the city's old steel (OldMetal) into scrap;
 *   - the PELLETISING PLANT fires ore into pellets, which ship (since R6b the
 *     Hydrogen Steel Works, FE4, takes them first: HYDROGEN-REDUCED IRON below);
 *   - the COKE OVENS bake coking coal into coke;
 *   - the MINI BLAST FURNACE and the BLAST FURNACE smelt ore, coke and
 *     limestone into pig iron;
 *   - the OXYGEN STEEL SHOP blows pig iron, scrap and lime into steel;
 *   - the LARGE MINI-MILL melts scrap, the big arc-furnace plant (Q19: two
 *     sizes where real plants are big).
 * Coal, limestone and lime are imported until Coal Mining (batch I6) and
 * Quarrying and Cement & Concrete (I7) make them. The study's four cases for
 * each (its 2.5, at parity) MaterialsCheck 11 holds: what pays on imported
 * feed for export is under every hurdle (case A, at most 0.2%), and the route
 * pays on the city's own feed or replacing imports (cases B to D).
 *
 * CAPTIVE (ProcessingSector, the spec's 2.7): coke, pig iron, scrap and since
 * R6b pellets go to its own works' need first - the ovens' coke to the
 * furnaces, the furnaces' pig iron to the oxygen shop, the yards' scrap to
 * the shop and the arc furnaces, the pelletising plants' pellets to the
 * Hydrogen Steel Works - and only the rest is bought or sold.
 *
 * ITS OWN POWER (the spec's 2.8, Q20): the Coke Ovens make 8,000 kW against a
 * 2,200 kW draw, the Blast Furnace 60,000 against 51,400 and the Oxygen Steel
 * Shop 25,000 against 51,600, from their gas (BuildingsTemplate.getGen()): the
 * sector buys from the grid only its works' draw past what they make and
 * sells the grid what they make past it, at the tariff (I2's machinery).
 *
 * HYDROGEN-REDUCED IRON (R6b, FE4: Boden, Sweden, projected June 2028; a city
 * founded today's way never knows it, one founded the 1900 way from FE4's month
 * or when its research finds it): the HYDROGEN STEEL WORKS takes pellets and
 * power and makes steel, no coke, no limestone, no scrap. The game has no DRI
 * good, so it is one integrated works (the shaft furnace and the arc furnace in
 * it), its figures composed as 0.4 of a Blast Furnace plus 0.8 of a Large
 * Mini-Mill (estimates); where it pays is the grid's power, HYDROGEN_MWH_A_TONNE
 * of it a tonne (HydroSites.KWH_PER_UNIT the unit), and the pellets' price.
 *
 * ELECTROLYSIS AT 46 kWh A KILOGRAM (R6d, FE10: the US energy department's target for a PEM system, 55 today; projected 2034, window 2031-2037; a
 * city founded today's way never knows it): the works' piece "electrolyser" takes HYDROGEN_MWH_SAVED_A_TONNE (54 kg of hydrogen a tonne of iron at 9 kWh
 * less each, 0.486 MWh) off each tonne of steel, and a works that has it draws that much less (setElectrolyserWorks(); EquipmentForms counts them).
 * The piece is fitted works by works, as any other: where power is dear it pays, and where it is not it does not.
 *
 * THE OLD STEEL (OldMetal): a yard takes old steel, which is not a good, so
 * its feed is not on a market. It is bought when the yards make their scrap
 * (produceFlow(SCRAP)), as much as they take at the rate they run and no more
 * than arose, at OldMetal.PAY_SHARE of scrap's export price, from each seller
 * pro rata (Jerus's Q8); scrap past what arose is not made (groundLimit()).
 * A yard is weighed against the pool (feedRefusal(): old steel for
 * FEED_GATE of one past what the yards standing and on site take), on the share of its
 * nameplate the pool would fill (feedShare()) and paying for its old steel
 * (offMarketFeed()).
 */
public final class HeavyIndustry extends ProcessingSector {

    /** The Electric Arc Furnace's permanent id in buildings.json, the Steel Foundry's until 0.7.120 (batch I3; spec-materials 4): what the harnesses and the test player find it by. */
    public static final int ARC_FURNACE = 11;

    /** The Steel Mini-Mill's permanent id in buildings.json (0.7.120). */
    public static final int MINI_MILL = 12;

    /** The Scrap Yard's permanent id in buildings.json (0.7.123, batch I4): the city's old steel into scrap. */
    public static final int SCRAP_YARD = 101;

    /** The Pelletising Plant's permanent id (0.7.123): ore into pellets. */
    public static final int PELLETISING_PLANT = 102;

    /** The Coke Ovens' permanent id (0.7.123): coking coal into coke, and power. */
    public static final int COKE_OVENS = 103;

    /** The Mini Blast Furnace's permanent id (0.7.123): ore, coke and limestone into pig iron. */
    public static final int MINI_BLAST_FURNACE = 104;

    /** The Blast Furnace's permanent id (0.7.123): the big furnace, its sinter plant and its top-gas turbine. */
    public static final int BLAST_FURNACE = 105;

    /** The Oxygen Steel Shop's permanent id (0.7.123): pig iron, scrap and lime into steel. */
    public static final int OXYGEN_STEEL_SHOP = 106;

    /** The Large Mini-Mill's permanent id (0.7.123): the big arc-furnace plant. */
    public static final int LARGE_MINI_MILL = 107;

    /** The Hydrogen Steel Works' permanent id (R6b, FE4): pellets and power into steel by hydrogen reduction, no coke - one integrated works, the game having no DRI good. */
    public static final int HYDROGEN_WORKS = 154;

    /** The grid's megawatt-hours a tonne of liquid steel the Hydrogen Steel Works draws, 3.48: the study's N9 and N10, the electrolysers' hydrogen, the shaft furnace and the arc furnace together (an estimate). */
    public static final double HYDROGEN_MWH_A_TONNE = 3.48;

    /** The kilograms of hydrogen a tonne of iron takes by the chemistry, 54 (FE4's note, research-near-future 3). */
    public static final double HYDROGEN_KG_A_TONNE = 54;

    /** The kilowatt-hours an electrolysis system takes to make a kilogram of hydrogen today, 55 (61% of the fuel's energy): the US energy department's 2022 status for PEM electrolysis, its page of 29 May 2026 (research-speculative X8). HYDROGEN_MWH_A_TONNE holds it. */
    public static final double ELECTROLYSIS_KWH_A_KG = 55;

    /** The figure FE10's electrolysers reach, 46 (72%): the same page's ultimate target for the whole system. The page gives it no year, and the row's date is the study's own (R6d, research-speculative 3.2). */
    public static final double ELECTROLYSIS_KWH_A_KG_FE10 = 46;

    /** The megawatt-hours a tonne of steel FE10's electrolysers save: HYDROGEN_KG_A_TONNE kilograms at ELECTROLYSIS_KWH_A_KG less ELECTROLYSIS_KWH_A_KG_FE10 each, 0.486 (calc). */
    public static final double HYDROGEN_MWH_SAVED_A_TONNE = HYDROGEN_KG_A_TONNE * (ELECTROLYSIS_KWH_A_KG - ELECTROLYSIS_KWH_A_KG_FE10) / 1000;

    /**
     * The Hydrogen Steel Works that carry FE10's electrolysers (R6d): EquipmentForms sets it from the stacks' counts, in a city founded the 1900 way only
     * (a city founded today's way never knows FE10, and it is 0 there). Not saved: the counts are.
     */
    private long electrolyserWorks;

    /** The draw the buildings' templates sum to, before FE10's saving: kept so that a count set after the month's sum can take its saving off the same figure. NaN until EconomyManager has set one. */
    private double drawBeforeSaving = Double.NaN;

    /** ...and the draw its line is costed at, kept the same way (PL1). */
    private double runBeforeSaving = Double.NaN;

    /** The grid units a month's draw one Hydrogen Steel Works saves at nameplate with FE10's electrolysers: its steel a month at HYDROGEN_MWH_SAVED_A_TONNE, in the units the sectors are billed (HydroSites.KWH_PER_UNIT). */
    public static double unitsSavedAWorks(BuildingsTemplate t) {
        return t == null ? 0 : t.makes(Good.STEEL) * HYDROGEN_MWH_SAVED_A_TONNE * 1000 / HydroSites.KWH_PER_UNIT;
    }

    /** Sets how many Hydrogen Steel Works carry FE10's electrolysers (never below 0) and takes their saving off the month's draw. */
    public void setElectrolyserWorks(long n) {
        long was = electrolyserWorks;
        electrolyserWorks = Math.max(0, n);
        if (was == electrolyserWorks || Double.isNaN(drawBeforeSaving)) return;
        double atRun = runBeforeSaving;
        setElectricityConsumption(drawBeforeSaving);
        setElectricityAtRun(atRun);
    }

    public long getElectrolyserWorks() { return electrolyserWorks; }

    /** The grid units the fitted works save at the activity the month settled their draw at (PL1): 0 with none fitted. */
    public double getElectrolyserUnitsSaved() {
        return unitsSaved(false);
    }

    /** ...at the activity a forecast plans for (PL1): what they save of the draw getElectricityCostAtRun() and the planned load are struck on. */
    public double getElectrolyserUnitsPlanned() {
        return unitsSaved(true);
    }

    /** The fitted works' saving at an activity (PL1): so much a kilogram of hydrogen made (the DOE's PEM targets), so in proportion to the run asked, and none of an idle works' standing draw. */
    private double unitsSaved(boolean planned) {
        if (electrolyserWorks <= 0 || buildings == null) return 0;
        BuildingsTemplate works = buildings.getTemplate(HYDROGEN_WORKS);
        double saved = electrolyserWorks * unitsSavedAWorks(works);
        return saved * (planned ? plannedActivity(works) : powerActivity(works));
    }

    /** What the works with FE10's electrolysers save the GRID: getElectrolyserUnitsSaved() less the part of the sector's draw its steam form turns on site (1 - getSteamShare()), the draw the sector is billed on and the city's demand is struck on. */
    public double getGridUnitsSaved() {
        double saved = getElectrolyserUnitsSaved();
        return getSteamShare() > 0 ? saved * (1 - getSteamShare()) : saved;
    }

    /** ...at the activity a forecast plans for (PL1). */
    public double getGridUnitsPlanned() {
        double saved = getElectrolyserUnitsPlanned();
        return getSteamShare() > 0 ? saved * (1 - getSteamShare()) : saved;
    }

    /** The month's activity, and the works' saving that goes with it handed to the utility (PL1): told at the fitting alone, the load would keep the saving of the month before's. */
    @Override
    public void settleActivity() {
        super.settleActivity();
        if (game != null && game.getServicesManager() != null) {
            game.getServicesManager().setElectrolyserSaving(getGridUnitsSaved(), getGridUnitsPlanned());
        }
    }

    /**
     * The sector's draw at nameplate: the buildings' (EconomyManager.setElectricityConsumption()) less what the works with FE10's electrolysers
     * save, kept at 0 or more. With none fitted, every city founded today's way, the buildings' own figure, to the bit.
     */
    @Override
    public void setElectricityConsumption(double kw) {
        drawBeforeSaving = kw;
        super.setElectricityConsumption(electrolyserWorks > 0 ? Math.max(0, kw - getElectrolyserUnitsSaved()) : kw);
        setElectricityAtRun(kw);
    }

    /** The draw its line is costed at (PL1), less the works' saving at the same run. */
    @Override
    public void setElectricityAtRun(double kw) {
        runBeforeSaving = kw;
        super.setElectricityAtRun(electrolyserWorks > 0 ? Math.max(0, kw - getElectrolyserUnitsPlanned()) : kw);
    }

    public HeavyIndustry() {
        super("Heavy Industry", "Iron & Steel", BuildingType.HEAVY_INDUSTRY);
        makes(Good.STEEL);
        uses(Good.SCRAP);
        // ...and the integrated route's (0.7.123, batch I4): what its seven new works make and take.
        makes(Good.SCRAP);
        makes(Good.PELLETS);
        makes(Good.PIG_IRON);
        makes(Good.MET_COKE);
        uses(Good.IRON);
        uses(Good.MET_COKE);
        uses(Good.PIG_IRON);
        uses(Good.COKING_COAL);
        uses(Good.THERMAL_COAL);
        uses(Good.LIMESTONE);
        uses(Good.LIME);
        // ...and R6b's (FE4): the Hydrogen Steel Works takes the pelletising plants' pellets, captive - the plants' to the works first.
        uses(Good.PELLETS);
        blurb("Makes steel: arc furnaces melt scrap, and since the integrated route "
                + "blast furnaces smelt ore with coke into pig iron for an oxygen shop. "
                + "Sorts the city's old steel into scrap at its yards, and sells the grid "
                + "the power its ovens and furnaces make from their gas; where it is known, "
                + "a hydrogen works makes steel from pellets and power alone. Builds whichever "
                + "works pays most on its whole cost: where the city imports steel, and "
                + "where its own ore and scrap are cheap.");
    }

    /* =====================================================================
       THE OLD STEEL (0.7.123, batch I4; OldMetal, the spec's 2.9)
       ===================================================================== */

    /** The city's old steel, or null with no city (a fixture's bare sector). */
    private ham.citybuildersim.OldMetal pool() {
        return game == null ? null : game.getOldMetal();
    }

    /** Tonnes of old steel its standing yards take a month at nameplate. */
    public double oldSteelIntake() {
        return buildings == null ? 0 : buildings.totalBySector(key(), t -> t.oldMetal(Good.STEEL));
    }

    /**
     * ...and what its yards on site will take once they open (BA1, 2026-11-02): the yard
     * feed gate counted the yards standing only while a sector could have one order on
     * site, and with no cap on orders a second yard would be ordered on the old steel the
     * first is already coming to take, month after month; the feed gate now counts both.
     */
    public double oldSteelOnSite() {
        return buildings == null ? 0 : buildings.underConstructionBySector(key(), t -> t.oldMetal(Good.STEEL));
    }

    /** ...and the tonnes of old steel a tonne of their scrap takes: their intake over their scrap at nameplate (10,500 into 10,000), 0 with no yard standing. */
    public double oldSteelPerTonneOfScrap() {
        double scrap = getCapacity(Good.SCRAP);
        return scrap > 0 ? oldSteelIntake() / scrap : 0;
    }

    /** What its yards pay a tonne of old steel today: OldMetal.PAY_SHARE of scrap's export price (Jerus's Q8); 0 with no markets. */
    public double oldSteelPrice() {
        if (markets == null) return 0;
        double export = markets.get(Good.SCRAP).exportPrice();
        return Double.isFinite(export) && export > 0 ? ham.citybuildersim.OldMetal.PAY_SHARE * export : 0;
    }

    /**
     * The page (0.7.142, batch I13): the city's old steel last month - what
     * arose, what its yards bought and what went to landfill (OldMetal), as
     * Copper Refining's page says its old copper - and the price they pay;
     * then its works' own power and who buys what it makes here
     * (BuildCard.chainLines()).
     */
    @Override
    public java.util.List<Line> ownLines(ham.citybuildersim.Game game) {
        java.util.List<Line> lines = new java.util.ArrayList<>();
        ham.citybuildersim.OldMetal pool = pool();
        if (game == null || pool == null) return lines;
        ham.citybuildersim.Formats f = ham.citybuildersim.Formats.INSTANCE;
        lines.add(Line.head("The city's old steel, last month"));
        lines.add(Line.of("Arose, from cars, demolitions, offcuts and wagons", f.count(pool.lastArisen()) + " t"));
        lines.add(Line.of("Bought by the scrap yards", f.count(pool.lastBought()) + " t"));
        lines.add(Line.of("To landfill", f.count(pool.lastLandfill()) + " t", Line.Tone.MUTED));
        if (oldSteelIntake() > 0) {
            lines.add(Line.note(String.format("Its scrap yards take the city's old steel first, at %s a tonne - %.0f%% of"
                    + " scrap's export price - %s of it a month at nameplate.", f.amount(oldSteelPrice()),
                    100 * ham.citybuildersim.OldMetal.PAY_SHARE, f.count(oldSteelIntake()) + " t")));
        }
        lines.addAll(ham.citybuildersim.BuildCard.chainLines(game, this));
        return lines;
    }

    /** Old steel arisen in the pool's last month past what the yards standing and on site take: what one more would run on. */
    private double spareOldSteel(ham.citybuildersim.OldMetal pool) {
        return Math.max(0, pool.lastArisen() - oldSteelIntake() - oldSteelOnSite());
    }

    /** Its scrap is limited by the old steel that arose (the yards make no scrap past it); every other good as Sector's. */
    @Override
    protected double groundLimit(Good g, double asked) {
        if (g != Good.SCRAP) return super.groundLimit(g, asked);
        ham.citybuildersim.OldMetal pool = pool();
        double per = oldSteelPerTonneOfScrap();
        if (pool == null || !(per > 0)) return 0;
        return Math.max(0, Math.min(asked, pool.available() / per));
    }

    /** ...and what would come with the power whole is the same limit, which takes nothing (produceFlow() buys the old steel after it). */
    @Override
    protected double wouldCome(Good g, double asked) {
        return groundLimit(g, asked);
    }

    /**
     * Makes a flow good for the month; its scrap, from the old steel its
     * yards buy now (THE OLD STEEL): what they made at the rate, at
     * oldSteelPerTonneOfScrap() a tonne, bought from the pool pro rata to
     * each seller at oldSteelPrice() - the households paid into their
     * savings as the yards buy (HouseholdBalance.creditScrappedCars()), a
     * sector by its other revenue (Sector.sellOldMetal()), its own old steel
     * for nothing, and each on its input line (OldMetal.LINE, billed by the
     * seller - Trade.HOUSEHOLDS for the households). The pool's month is
     * settled whether or not a yard stands: what no yard takes goes to
     * landfill.
     */
    @Override
    public void produceFlow(Good g) {
        super.produceFlow(g);
        if (g != Good.SCRAP) return;
        ham.citybuildersim.OldMetal pool = pool();
        if (pool == null) return;
        Output o = output(Good.SCRAP);
        double made = o.produced + o.captive;
        double take = made > 0 ? made * oldSteelPerTonneOfScrap() : 0;
        double price = oldSteelPrice();
        for (ham.citybuildersim.OldMetal.Sale sale : pool.settle(take, price)) {
            double paid = sale.paid();
            if (!(paid > 0) || key().equals(sale.seller())) continue;
            if (ham.citybuildersim.Trade.HOUSEHOLDS.equals(sale.seller())) {
                double credited = game.getHouseholdBalance().creditScrappedCars(paid);
                if (credited > 0) billForService(ham.citybuildersim.Trade.HOUSEHOLDS, ham.citybuildersim.OldMetal.LINE, credited);
                continue;
            }
            ham.citybuildersim.Sector seller = game.getSectors().byKey(sale.seller());
            if (seller == null) continue;
            seller.sellOldMetal(paid);
            billForService(seller.key(), ham.citybuildersim.OldMetal.LINE, paid);
        }
    }

    /** A yard is fed only while old steel for FEED_GATE of one arises past what the yards standing and on site take; every other works buys its feed on the market. */
    @Override
    protected String feedRefusal(ham.citybuildersim.BuildingsTemplate t) {
        double intake = t == null ? 0 : t.oldMetal(Good.STEEL);
        if (!(intake > 0)) return null;
        ham.citybuildersim.OldMetal pool = pool();
        double spare = pool == null ? 0 : spareOldSteel(pool);
        if (spare >= SpreadPlanner.FEED_GATE * intake) return null;
        return String.format("too little old steel for one: %,.0f t arose last month, %,.0f t of it the yards standing and on site take, and one takes %,.0f t",
                pool == null ? 0 : pool.lastArisen(), oldSteelIntake() + oldSteelOnSite(), intake);
    }

    /** One more yard runs on the old steel past what the yards standing and on site take, at most its nameplate; every other works on all of it. */
    @Override
    protected double feedShare(ham.citybuildersim.BuildingsTemplate t) {
        double intake = t == null ? 0 : t.oldMetal(Good.STEEL);
        if (!(intake > 0)) return 1;
        ham.citybuildersim.OldMetal pool = pool();
        return pool == null ? 0 : Math.min(1, spareOldSteel(pool) / intake);
    }

    /** The last yard standing runs on what the others leave of the old steel that arose, at most its nameplate. */
    @Override
    protected double feedShareStanding(ham.citybuildersim.BuildingsTemplate t) {
        double intake = t == null ? 0 : t.oldMetal(Good.STEEL);
        if (!(intake > 0)) return 1;
        ham.citybuildersim.OldMetal pool = pool();
        if (pool == null) return 0;
        double others = Math.max(0, oldSteelIntake() - intake);
        return Math.min(1, Math.max(0, pool.lastArisen() - others) / intake);
    }

    /** What a yard pays a month for the old steel it takes at `rate`: its intake at the rate, at oldSteelPrice(). */
    @Override
    protected double offMarketFeed(ham.citybuildersim.BuildingsTemplate t, double rate) {
        double intake = t == null ? 0 : t.oldMetal(Good.STEEL);
        return intake > 0 ? intake * rate * oldSteelPrice() : 0;
    }
}
