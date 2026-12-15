package ham.citybuildersim;

import ham.citybuildersim.sectors.Agriculture;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.SpreadPlanner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.function.ToDoubleFunction;

/**
 * What a piece of equipment would earn a building and what it would cost, and whether that pays: research-design 2.2's rule, steps 1 to 4, and
 * each piece's verdict, read on demand and never in the month.
 *
 * WHY (R1, 2026-11-05; docs/queue/R1-notes.md calls 10 and 11; Jerus: "equipment requires investment, thus sectors would not, and could not, even
 * invest until it's actually worth it"). Nothing priced a refit before: a building had one way to run, and R0c's 1900 forms were shares nobody
 * set. R1 slice A made the pieces data and counted the buildings still without each; this is the question R1b's order and R5's screen ask of a
 * count, in the planner's own terms, for ONE building of a stack and one piece that fits it:
 *
 *   1. g, what it adds a month: the building's spread with the piece less without it, at the city's prices (gain);
 *   2. C, what it costs: what fitting buys at the city's prices, plus its work (cost);
 *   3. it pays over its life: g x the annuity of its life at the sector's REAL rate is at least C;
 *   4. it passes the money gate as a building does: g is at least the interest hurdle on its WHOLE cost.
 *
 * Both of 3 and 4 must hold, and a gain of nothing never pays. The verdict (Verdict, Kind) is a record the screens print and R1b ranks;
 * the all-fitted alternative calls none of this (since R1b only a city founded the 1900 way reads verdictForNew(), when a building opens:
 * Game.fitWhatFinished()), and it books, buys and fits nothing (call 10). T is the piece's own life, not the lesser of that
 * and the building's remaining life, because a stack keeps no building's age (call 11).
 *
 * Two layers: a pure core (annuityFactor(), steamGain(), cartGain(), driverGain(), operatorGain(), electrolyserGain(), cost(), judge()) that takes its prices as arguments, so a harness can move
 * one across the break-even, and the game layer (verdict(), rank()) that reads the city's.
 */
public final class EquipmentFit {

    private EquipmentFit() { }

    /** Where a piece stands for a stack: the screens' four verdicts (research-design 2.2). */
    public enum Kind {
        /** No building of the stack lacks the piece. */
        FITTED,
        /** Its "since" is not known at the city's month: a year not yet come, or a catalogue code not yet discovered (the tractor's PE14 is June 1917, research.json). */
        NOT_KNOWN,
        /** Steps 3 and 4 both hold: over its life it earns back its cost, and a month's gain carries the interest hurdle on its whole cost. */
        PAYS,
        /** Either step fails (or its gain or cost cannot be had): earnsBack, over the cost, says how far short. */
        NOT_YET
    }

    /**
     * One piece on one building of a stack, judged. Money is the city's, a month's gain and a piece's whole cost per building. A FITTED or
     * NOT_KNOWN verdict prices nothing: its gain, cost, factor, earnsBack, hurdle and earningsOnCost are NaN and its real rate 0.
     *
     * @param kind           where it stands
     * @param templateId     the building template's id (BuildingsTemplate.getId())
     * @param pieceId        the piece's id (Equipment.getId())
     * @param gain           g, a month's saving with the piece over without it; NaN when it cannot be had honestly (then NOT_YET)
     * @param cost           C, what fitting buys at the city's prices plus its work
     * @param lifeMonths     T, the piece's life
     * @param realRate       the sector's real rate a year the annuity is struck at (BusinessInvestment.realTestRate() of the rate a loan of C is written at)
     * @param factor         the annuity of lifeMonths at realRate: months of a month's gain a life is worth today
     * @param earnsBack      what the piece earns back over its life, in today's money: gain x factor, to set against the cost
     * @param hurdle         what a month's gain must reach to pass the money gate on the whole cost; 0 when the gate tests nothing
     * @param earningsOnCost gain over cost, what R1b ranks by: for a cost of 0 it is +infinity for a gain over 0 and 0 otherwise; NaN when the gain or the cost is
     */
    public record Verdict(Kind kind, int templateId, String pieceId, double gain, double cost, int lifeMonths, double realRate,
                          double factor, double earnsBack, double hurdle, double earningsOnCost) { }

    /* ===== THE PURE CORE: figures in, figures out ===== */

    /**
     * The level annuity's factor: the sum over t = 1..months of 1 / (1 + r / 12)^t, the present value of a unit a month for `months`. The
     * convention BuildAdvice.lifeFactor() reads: a monthly rate of the annual rate over twelve. `months` itself when the rate is 0 or less or
     * not finite (no interest, no discounting); 0 for no months.
     */
    public static double annuityFactor(int months, double annualRate) {
        if (months <= 0) return 0;
        double i = annualRate / 12;
        return i > 0 && Double.isFinite(i) ? (1 - Math.pow(1 + i, -months)) / i : months;
    }

    /** The tonnes of steam coal a building's engine would burn a month at nameplate: its grid draw (the units Sector bills, kW) in kWh at the engine's kilogrammes a kWh, in tonnes. What Sector.getSteamCoalAtCapacity() adds up at a share of 1; 0 for a building no utility bills. */
    public static double steamCoalTonnes(BuildingsTemplate t) {
        double units = BuildingsTemplate.isBilledForUtilities(t) ? t.powerBought() : 0;
        return units * (HydroSites.KWH_PER_UNIT * Sector.STEAM_COAL_KG_A_KWH / 1000);
    }

    /**
     * The electric drive's gain a month on one building (step 1): the steam coal its engine would burn at nameplate (steamCoalTonnes()) at the price of
     * a tonne, less the grid power it would draw instead (the same units) at a unit's price, as a sector is billed it (Sector.getElectricityCost()) at an
     * energy ratio of 1. The motor drive is a cost to fit and nothing to run, so nothing else is taken off.
     */
    public static double steamGain(BuildingsTemplate t, double coalPrice, double powerPrice) {
        double units = BuildingsTemplate.isBilledForUtilities(t) ? t.powerBought() : 0;
        return steamCoalTonnes(t) * coalPrice - units * powerPrice;
    }

    /**
     * The motor truck's gain a month on one depot (step 1): the tonnes its truck room carries a month at Haulage's own tonnes a truck, at what a
     * tonne's city leg costs to run on teams (Haulage.horseEstimate()) less on trucks (Haulage.truckRunningEstimate(): diesel and drivers), running
     * costs only, because the trucks' capital is C. At nameplate: the room full, as the coal is at nameplate.
     */
    public static double cartGain(double truckRoom, double teamsPerTonne, double trucksPerTonne) {
        return truckRoom * Haulage.TONNES_A_TRUCK_MONTH * (teamsPerTonne - trucksPerTonne);
    }

    /**
     * The driverless kit's gain a month on one depot (step 1, R6b): the same tonnes carried by fewer trucks and fewer posts. At nameplate the
     * room's trucks carry what they carry driven; fitted, one truck carries F = DRIVERLESS_HOURS / SHIFT_HOURS times as much, so the room's tonnes
     * need 1 / F of the trucks. It saves the drivers' wages (DRIVERS_A_TRUCK a truck in the room, driverWage a month each) less the oversight posts
     * of the trucks that are left (OVERSIGHT_A_TRUCK a truck at the same wage), and the capital month (truckCapitalMonth(): wear and the return on
     * the price) of the trucks no longer needed. The diesel a tonne is the same, so it is nowhere in it.
     */
    public static double driverGain(double truckRoom, double driverWage, double truckCapitalMonth) {
        double f = Haulage.DRIVERLESS_HOURS / Haulage.SHIFT_HOURS;
        return truckRoom * Haulage.DRIVERS_A_TRUCK * driverWage - truckRoom / f * Haulage.OVERSIGHT_A_TRUCK * driverWage
                + truckRoom * (1 - 1 / f) * truckCapitalMonth;
    }

    /**
     * The autonomy kit's gain a month on one farm (step 1, R6d, FE8): each of its machines (a tractor or a combine) strikes the operator's post,
     * `wageNoDiploma` a month, and asks for the remote watch, WATCH_A_MACHINE of a DIPLOMA post at `wageDiploma`. The machine is the same machine, so
     * its fuel, its output and its capital are nowhere in it. At nameplate, the posts unrounded (the sector rounds its whole).
     */
    public static double operatorGain(int machines, double wageNoDiploma, double wageDiploma) {
        return machines * (Agriculture.OPERATORS_A_MACHINE * wageNoDiploma - Agriculture.WATCH_A_MACHINE * wageDiploma);
    }

    /**
     * The 46 kWh electrolyser's gain a month on one Hydrogen Steel Works (step 1, R6d, FE10): the grid units it no longer draws at nameplate
     * (HeavyIndustry.unitsSavedAWorks()) at the unit's price, as steamGain() prices the units a motor draws. Nothing else changes: the same steel from
     * the same pellets.
     */
    public static double electrolyserGain(double unitsSaved, double powerPrice) {
        return unitsSaved * powerPrice;
    }

    /** What fitting one building costs (step 2): each good the piece buys at its price, plus the piece's work at the price of a point. NaN if a price is. */
    public static double cost(Equipment piece, ToDoubleFunction<Good> price, double pointPrice) {
        double c = piece.getWork() * pointPrice;
        for (java.util.Map.Entry<Good, Double> e : piece.getBuys().entrySet()) c += e.getValue() * price.applyAsDouble(e.getKey());
        return c;
    }

    /** FITTED when no building of the stack lacks the piece, NOT_KNOWN when it is not known at the game month, else null: the two verdicts that price nothing. */
    private static Kind settled(Equipment piece, int month, long unfitted, Research found) {
        if (unfitted <= 0) return Kind.FITTED;
        return piece.knownAt(month, found) ? null : Kind.NOT_KNOWN;
    }

    /**
     * The verdict from the four steps, given the figures (a harness's, or the game layer's). FITTED for no building unfitted, NOT_KNOWN for a piece not
     * known at the game month (a year from its January, a code from its entry's month in research.json), else PAYS when the gain is more than
     * nothing, earns its cost back over the piece's life at the real rate (gain x annuityFactor() at least the cost: step 3) and is at least the
     * hurdle (step 4), and NOT_YET when either fails or the gain or the cost is not a number.
     *
     * @param annualRealRate the real rate a year the annuity is struck at
     * @param hurdle         what a month's gain must reach to pass the money gate (0 for none)
     */
    public static Verdict judge(Equipment piece, BuildingsTemplate t, int month, long unfitted, double gain, double cost,
                                double annualRealRate, double hurdle) {
        return judge(piece, t, month, unfitted, gain, cost, annualRealRate, hurdle, null);
    }

    /** The same in a city whose research may have found the piece's code before history's month (R3: Equipment.knownAt(int, Research)); no research (null) reads history's. */
    public static Verdict judge(Equipment piece, BuildingsTemplate t, int month, long unfitted, double gain, double cost,
                                double annualRealRate, double hurdle, Research found) {
        Kind early = settled(piece, month, unfitted, found);
        if (early != null) {
            return new Verdict(early, t.getId(), piece.getId(), Double.NaN, Double.NaN, piece.getLifeMonths(), 0, Double.NaN, Double.NaN, Double.NaN, Double.NaN);
        }
        double factor = annuityFactor(piece.getLifeMonths(), annualRealRate);
        double earnsBack = gain * factor;
        boolean pays = gain > 0 && earnsBack >= cost && gain >= hurdle;
        double onCost = Double.isNaN(gain) || Double.isNaN(cost) ? Double.NaN : cost > 0 ? gain / cost : gain > 0 ? Double.POSITIVE_INFINITY : 0;
        return new Verdict(pays ? Kind.PAYS : Kind.NOT_YET, t.getId(), piece.getId(), gain, cost, piece.getLifeMonths(), annualRealRate, factor,
                earnsBack, hurdle, onCost);
    }

    /* ===== THE GAME LAYER: the city's prices, read on demand ===== */

    /** The city's price of a good: what the planners weigh it at (SpreadPlanner.cityValue() of its market); 0 for none. */
    private static double cityPrice(Game game, Good good) {
        Markets markets = game.getMarkets();
        return SpreadPlanner.cityValue(markets == null ? null : markets.get(good));
    }

    /**
     * One building's gain a month from a piece, at the city's prices: the electric drive's from the coal's and the grid's price (the unit price the
     * sectors are billed, EconomyManager.getPowerPriceFor(t)), the motor truck's from Haulage's teams and trucks, the driverless kit's from the drivers and trucks it saves (R6b), the autonomy kit's from the operators it strikes (R6d, FE8) and the 46 kWh electrolyser's from the grid units it saves (R6d, FE10). The tractor's FARM_HORSES comparison values saved feed and hands beside its fuel recipe (R1d); PE14 is known from June 1917 or a local discovery. A piece that ends a form keeps its form's gain whether or not
     * it is also the template's recipe piece. A piece that ends NO form (R1c) is there to enable a recipe: its gain is the value of the best recipe
     * a fitted building of the template could run less that of the best an unfitted one could, at the city's prices (Recipes.gainOf()), and
     * nothing for one that is not the template's recipe piece.
     */
    private record Opening(Set<String> fitted, Set<String> looseFitted, long quantity, long completing, boolean legacy,
                           java.util.function.ToDoubleFunction<Fitout> invoice, FleetPlan.ProjectedCity ahead) {}

    static double gainForRefit(Game game, BuildingsTemplate t, Equipment piece, FleetPlan plan) {
        return gainOf(game, t, piece, null, plan);
    }

    private static double gainOf(Game game, BuildingsTemplate t, Equipment piece, Opening proposed, FleetPlan refit) {
        if (!game.foundedUnfitted()) return grossGainOf(game, t, piece) * (proposed == null ? 1 : proposed.quantity());
        boolean recipePiece = piece.getId().equals(t.recipePieceId());
        // A piece that ends a form keeps its form's gain though a recipe needs it (R1c; RecipeCheck 6), but the horse form's gain is a recipe
        // change, the feed and hands it saves less the tractor's fuel (R1d call 7), so the tractor is judged on that comparison, its rent with it.
        if (t.changeNeeds(piece.getId()) || recipePiece || piece.getEnds() != null) {
            return proposed == null ? RecipeChanges.netGainForRefit(game, t, piece, refit)
                    : RecipeChanges.netGainForSet(game, t, piece, proposed.fitted(), proposed.looseFitted(),
                            proposed.quantity(), proposed.completing(), proposed.legacy(), proposed.ahead());
        }
        return 0;
    }

    /** Gain before patent rent, also used to bill the pieces actually fitted (R2c). */
    static double grossGainOf(Game game, BuildingsTemplate t, Equipment piece) {
        if (game.foundedUnfitted() && t.changeNeeds(piece.getId())) {
            double gain = RecipeChanges.gainOf(game, t, piece);
            return piece.getEnds() == Equipment.Form.STEAM ? gain + steamGainOf(game, t) : gain;
        }
        if (game.foundedUnfitted() && piece.getEnds() == Equipment.Form.FARM_HORSES)
            return RecipeChanges.gainForSet(game, t, piece,
                    t.getEquipment().stream().map(Equipment::getId).collect(java.util.stream.Collectors.toSet()));
        if (piece.getEnds() == null) {
            if (!piece.getId().equals(t.recipePieceId())) return 0;
            Recipes.Prices p = Recipes.pricesOf(game, t);
            Recipe fitted = game.foundedUnfitted() ? Recipes.best(t, true, game.getMonth(), p, game.getResearch())
                    : Recipes.bestGross(t, true, game.getMonth(), p, game.getResearch());
            Recipe without = game.foundedUnfitted() ? Recipes.best(t, false, game.getMonth(), p, game.getResearch())
                    : Recipes.bestGross(t, false, game.getMonth(), p, game.getResearch());
            return Recipes.value(fitted, p) - Recipes.value(without, p);
        }
        switch (piece.getEnds()) {
            case STEAM:
                return steamGainOf(game, t);
            case CART_HORSES: {
                Haulage haulage = game.getSectors().freight().haulage();
                return cartGain(t.getTruckRoom(), haulage.horseEstimate(), haulage.truckRunningEstimate());
            }
            case CAB_DRIVERS: {
                Haulage haulage = game.getSectors().freight().haulage();
                return driverGain(t.getTruckRoom(), haulage.driverWage(), haulage.truckCapitalMonth());
            }
            case FIELD_OPERATORS: {
                double[] wages = Recipes.pricesOf(game).wages();
                return operatorGain(Agriculture.machinesOf(t), wages[JobType.NO_DIPLOMA.ordinal()], wages[JobType.DIPLOMA.ordinal()]);
            }
            case ELECTROLYSERS:
                return electrolyserGain(HeavyIndustry.unitsSavedAWorks(t), game.getEconomyManager().getPowerPriceFor(t));
            default:
                return Double.NaN;
        }
    }

    static double steamGainOf(Game game, BuildingsTemplate template) {
        return steamGain(template, cityPrice(game, Good.THERMAL_COAL), game.getEconomyManager().getPowerPriceFor(template));
    }

    /**
     * The verdict on ONE building of a stack for a piece: FITTED when no building of the stack lacks it, NOT_KNOWN when it is not known in the
     * city's month, else its gain and cost at the city's prices (the cost's work at what the builders are paid a point,
     * BuildingManager.nonMaterialPricePerPoint()) judged at the owning sector's rate: the nominal rate a loan of the whole cost is written at
     * (BusinessDebtManager.projectRate()), its real rate for the annuity, and the interest hurdle on that whole cost as the order gate strikes it
     * (Game.orderGate(): SpreadPlanner's money gate, the whole cost by default). A building with no owning sector, or a city with no lender, is
     * judged at a rate of 0. Reads, prices and books nothing; the month never calls it.
     */
    public static Verdict verdict(Game game, BuildingsStacks stack, Equipment piece) {
        return assess(game, stack.getBuilding(), piece, stack.getUnfitted(piece.getId()), null).verdict();
    }

    /**
     * The verdict on a NEW building for a piece (R1b; research-design 2.2 step 6, "New buildings come with every piece that pays"): the same
     * judgement as verdict() for one building that lacks the piece, pricing scoped changes against its own paying prerequisites. FITTED never comes back,
     * only NOT_KNOWN, PAYS or NOT_YET. Game.fitWhatFinished() reads it when a building opens in a city founded the 1900 way. Reads, prices and
     * books nothing.
     */
    public static Verdict verdictForNew(Game game, BuildingsTemplate t, Equipment piece, long quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("opening quantity must be positive");
        java.util.function.ToDoubleFunction<Fitout> invoice = fit -> game.quoteBuildWithFitout(fit, quantity).total;
        if (!game.foundedUnfitted() || !piece.knownAt(game.getMonth(), game.getResearch()))
            return priced(game, t, piece, quantity, new Opening(Set.of(), Set.of(), quantity, 0, false, invoice, FleetPlan.ProjectedCity.EMPTY));
        Set<String> chosen = fittedForNew(game, t, quantity);
        Set<String> candidate = new java.util.HashSet<>(chosen);
        candidate.add(piece.getId());
        Verdict value = priced(game, t, piece, quantity, new Opening(candidate, chosen, quantity, 0, false, invoice, FleetPlan.ProjectedCity.EMPTY));
        if (chosen.contains(piece.getId()) || value.kind() != Kind.PAYS) return value;
        return new Verdict(Kind.NOT_YET, value.templateId(), value.pieceId(), value.gain(), value.cost(), value.lifeMonths(),
                value.realRate(), value.factor(), value.earnsBack(), value.hurdle(), value.earningsOnCost());
    }

    /** Ephemeral new-building choice: remove one worst failure, in catalogue order on ties, then re-evaluate. */
    public static Set<String> fittedForNew(Game game, BuildingsTemplate t, long quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("opening quantity must be positive");
        return NewUnit.fittedPieces(game, t, quantity,
                () -> fittedForNew(game, t, quantity, fit -> game.quoteBuildWithFitout(fit, quantity).total));
    }

    /** A distinct site, or a later order in a run, prices alternatives in its own quote context. */
    static Set<String> fittedForNew(Game game, BuildingsTemplate t, long quantity,
                                    java.util.function.ToDoubleFunction<Fitout> invoice) {
        return fittedForNew(game, t, quantity, invoice, FleetPlan.ProjectedCity.EMPTY);
    }

    static Set<String> fittedForNew(Game game, BuildingsTemplate t, long quantity,
                                    java.util.function.ToDoubleFunction<Fitout> invoice, FleetPlan.ProjectedCity ahead) {
        return NewUnit.standingWhile(() -> chosenForNew(game, t, quantity, 0, false, invoice, ahead));
    }

    /** Keep the complete invoices for this one order's fit decision and reuse the selected alternative. */
    static Game.BuildQuote openingQuote(Game game, BuildingsTemplate t, long quantity, boolean ordinary,
                                        java.util.function.Function<Fitout, Game.BuildQuote> quote,
                                        FleetPlan.ProjectedCity ahead) {
        java.util.Map<Fitout, Game.BuildQuote> invoices = new java.util.HashMap<>();
        java.util.function.Supplier<Set<String>> choose = () -> NewUnit.standingWhile(() ->
                chooseNew(game, t, quantity, 0, false, fit -> invoices.computeIfAbsent(fit, quote).total, ahead));
        Set<String> pieces = ordinary ? NewUnit.fittedPieces(game, t, quantity, choose) : choose.get();
        // A held fit or an order with no known equipment may have no invoice from this decision.
        Fitout selected = Fitout.fromFitted(t, pieces);
        Game.BuildQuote compared = invoices.get(selected);
        return compared == null ? quote.apply(selected) : compared;
    }

    /** Equipment with no known alternative has the same opening fit at every order size. */
    static boolean choosesForOrder(Game game, BuildingsTemplate t) {
        if (t == null || game == null || !game.foundedUnfitted()) return false;
        for (Equipment piece : t.getEquipment())
            if (piece.knownAt(game.getMonth(), game.getResearch())) return true;
        return false;
    }

    /** Legacy buildings with no saved fitout are already on the stack when their equipment is chosen. */
    static Set<String> fittedAtCompletion(Game game, BuildingsTemplate t, long completed) {
        return NewUnit.standingWhile(() -> chosenForNew(game, t, completed, completed, true,
                fit -> game.quoteBuildWithFitout(fit, completed).total, FleetPlan.ProjectedCity.EMPTY));
    }

    /** A legacy site has no recorded fit. Preview the finish decision at today's prices. */
    static Set<String> fittedOnSite(Game game, BuildingsTemplate t, long loose) {
        return NewUnit.standingWhile(() -> chosenForNew(game, t, loose, 0, true,
                fit -> game.quoteBuildWithFitout(fit, loose).total, FleetPlan.ProjectedCity.EMPTY));
    }

    private static Set<String> chosenForNew(Game game, BuildingsTemplate t, long quantity, long completing,
                                            boolean legacy, java.util.function.ToDoubleFunction<Fitout> invoice,
                                            FleetPlan.ProjectedCity ahead) {
        java.util.Map<Fitout, Double> invoices = new java.util.HashMap<>();
        return chooseNew(game, t, quantity, completing, legacy,
                fit -> invoices.computeIfAbsent(fit, invoice::applyAsDouble), ahead);
    }

    private static Set<String> chooseNew(Game game, BuildingsTemplate t, long quantity, long completing,
                                         boolean legacy, java.util.function.ToDoubleFunction<Fitout> invoice,
                                         FleetPlan.ProjectedCity ahead) {
        Set<String> chosen = new LinkedHashSet<>();
        for (Equipment piece : t.getEquipment())
            if (!game.foundedUnfitted() || piece.knownAt(game.getMonth(), game.getResearch())) chosen.add(piece.getId());
        if (!game.foundedUnfitted()) return Set.copyOf(chosen);
        while (!chosen.isEmpty()) {
            Equipment worst = null;
            double margin = Double.POSITIVE_INFINITY;
            Opening proposed = new Opening(chosen, chosen, quantity, completing, legacy, invoice, ahead);
            for (Equipment piece : t.getEquipment()) {
                if (!chosen.contains(piece.getId())) continue;
                Verdict value = priced(game, t, piece, quantity, proposed);
                if (value.kind() == Kind.PAYS) continue;
                double shortfall = Double.isFinite(value.gain()) ? value.gain() - value.hurdle() : Double.NEGATIVE_INFINITY;
                if (worst == null || shortfall < margin) {
                    worst = piece;
                    margin = shortfall;
                }
            }
            if (worst == null) break;
            chosen.remove(worst.getId());
        }
        return Set.copyOf(chosen);
    }

    /** verdict()'s and verdictForNew()'s one pricing: the template, the piece and how many of the buildings asked about lack it (0 for none: FITTED). */
    private static Verdict priced(Game game, BuildingsTemplate t, Equipment piece, long unfitted, Opening proposed) {
        return assess(game, t, piece, unfitted, proposed).verdict();
    }

    private record Assessment(Verdict verdict, FleetPlan refit) {}

    private static Assessment assess(Game game, BuildingsTemplate t, Equipment piece, long unfitted, Opening proposed) {
        return NewUnit.standingWhile(() -> pricedAsStanding(game, t, piece, unfitted, proposed));
    }

    private static Assessment pricedAsStanding(Game game, BuildingsTemplate t, Equipment piece, long unfitted, Opening proposed) {
        int month = game.getMonth();
        Research found = game.getResearch();
        if (settled(piece, month, unfitted, found) != null)
            return new Assessment(judge(piece, t, month, unfitted, Double.NaN, Double.NaN, 0, 0, found), null);

        FleetPlan refit = proposed == null ? FleetPlan.refit(game, t, piece) : null;
        double gain = gainOf(game, t, piece, proposed, refit);
        double cost = refit != null ? refit.equipmentCost() : openingCost(t, piece, proposed);
        Sector sector = game.getSectors().byKey(t.getSector());
        BusinessInvestment plans = game.getBusinessInvestment();
        BusinessDebtManager credit = game.getEconomyManager().getBusinessDebtManager();
        double amount = game.orderGate().testedOn(cost, sector == null ? 0 : sector.getCash());
        double rate = amount > 0 && sector != null && credit != null ? credit.projectRate(sector.key(), amount) : 0;
        double hurdle = amount > 0 ? plans.interestHurdle(amount, rate) : 0;
        return new Assessment(judge(piece, t, month, unfitted, gain, cost, plans.realTestRate(rate), hurdle, found), refit);
    }

    private static double openingCost(BuildingsTemplate t, Equipment piece, Opening opening) {
        Set<String> fitted = new java.util.HashSet<>(opening.fitted());
        fitted.add(piece.getId());
        Set<String> without = new java.util.HashSet<>(fitted);
        without.remove(piece.getId());
        double with = opening.invoice().applyAsDouble(Fitout.fromFitted(t, fitted));
        double bare = opening.invoice().applyAsDouble(Fitout.fromFitted(t, without));
        return Math.max(0, with - bare);
    }

    /** How R1b orders what pays: earnings on cost, the best first; the same earnings by template id and then piece id, so that no list order biases it. */
    static final Comparator<Verdict> BEST_FIRST = Comparator.comparingDouble(Verdict::earningsOnCost).reversed()
            .thenComparingInt(Verdict::templateId).thenComparing(Verdict::pieceId);

    /**
     * Every piece that pays on the sector's stacks, best first: for each stack of the sector with a building unfitted that is not already being fitted
     * (the unfitted count less the fittings on site, R1b), each such piece whose verdict() is PAYS, by earnings on cost. Only the pieces on existing
     * buildings (choose() ranks them beside new buildings in SpreadPlanner.best()); empty for a sector with none to fit. A fresh list.
     */
    public static List<Verdict> rank(Game game, Sector sector) {
        List<Verdict> verdicts = new ArrayList<>();
        for (Assessment fitting : rankRefits(game, sector)) verdicts.add(fitting.verdict());
        return verdicts;
    }

    private static List<Assessment> rankRefits(Game game, Sector sector) {
        List<Assessment> pays = new ArrayList<>();
        Fittings onSite = game.getFittings();
        for (BuildingsStacks stack : game.getBuildingManager().getStacksView()) {
            BuildingsTemplate template = stack.getBuilding();
            if (!stack.hasUnfitted() || !sector.key().equals(template.getSector())) continue;
            for (Equipment piece : template.getEquipment()) {
                long unfitted = stack.getUnfitted(piece.getId()) - onSite.onSite(template.getId(), piece.getId());
                if (unfitted <= 0) continue;
                Assessment fitting = assess(game, template, piece, unfitted, null);
                if (fitting.verdict().kind() == Kind.PAYS) pays.add(fitting);
            }
        }
        pays.sort(Comparator.comparing(Assessment::verdict, BEST_FIRST));
        return pays;
    }

    /**
     * THE ORDER, ONE AT A TIME (R1b; research-design 2.2 step 5: "It competes with new buildings. Its earnings on cost (g / C) are ranked with the
     * sector's other candidates in SpreadPlanner.best(), one order at a time"). Game.runPrivateInvestment() asks each sector once a month for its one
     * Decision; this weighs that Decision against the sector's best fitting and returns the month's: the fitting (Decision.fit()) when it earns more on its
     * cost than the building the plan would put up, or when the plan builds nothing; the plan's own Decision, unchanged, otherwise.
     *
     * Returns the plan at once, reading nothing else, when the sector has a fitting on site already (a sector fits one at a time) or no stack of
     * its own has a building unfitted: every sector of a city founded the default way, so nothing in a played city moves.
     *
     * The two are SpreadPlanner.Candidates built by the record's constructor and not by SpreadPlanner.judge(), because every gate they would be asked is
     * already answered: the plan asked the building its feed, ground, staff and money gates (the Decision builds), and the fitting needs none of the
     * first three and passed the money gate as step 4 of its verdict (it PAYS). The building is listed first, so that a tie keeps the building. The
     * expansion's earnings and cost are those of its full proposed quantity, including the posts it would add and the builders' price for the order.
     * The fitting's are the verdict's gain and cost. A fitting that costs nothing wins outright.
     */
    public static BusinessInvestment.Decision choose(Game game, Sector sector, BusinessInvestment.Decision plan) {
        if (plan == null || game.getFittings().hasOnSite(sector.key())) return plan;
        boolean anyUnfitted = false;
        for (BuildingsStacks stack : game.getBuildingManager().getStacksView()) {
            if (stack.hasUnfitted() && sector.key().equals(stack.getBuilding().getSector())) { anyUnfitted = true; break; }
        }
        if (!anyUnfitted) return plan;
        List<Assessment> ranked = rankRefits(game, sector);
        if (ranked.isEmpty()) return plan;

        Assessment chosen = ranked.get(0);
        Verdict best = chosen.verdict();
        FleetPlan refit = chosen.refit();
        BuildingsTemplate fitted = refit.template();
        Equipment piece = refit.refitPiece();
        BusinessInvestment plans = game.getBusinessInvestment();
        SpreadPlanner.Candidate fitting = new SpreadPlanner.Candidate(fitted, best.gain(), best.cost(), null, null, java.util.Map.of(), List.of());
        List<SpreadPlanner.Candidate> weighed = new ArrayList<>();
        if (plan.build && plan.template != null && plan.piece == null) {
            BusinessInvestment.OpeningOrder opening = plans.order(sector, plan.template, plan.quantity);
            weighed.add(new SpreadPlanner.Candidate(plan.template, opening.profit(), opening.cashCost(), null, null, java.util.Map.of(), List.of()));
        }
        weighed.add(fitting);
        boolean wins = best.cost() > 0 ? SpreadPlanner.best(weighed) == fitting : true;
        if (!wins) return plan;
        String name = fitted.getName(), what = piece.getName();
        return BusinessInvestment.Decision.fit(sector.key(), refit, String.format(
                "the %s on %s %s earns %s a month on %s at the city's prices, %.2f%% a month",
                what.isEmpty() ? what : Character.toLowerCase(what.charAt(0)) + what.substring(1),
                "AEIOUaeiou".indexOf(name.isEmpty() ? 'x' : name.charAt(0)) >= 0 ? "an" : "a", name,
                Currency.writing().write(String.format("%,.1fk", best.gain())), Currency.writing().write(String.format("%,.1fk", best.cost())),
                best.earningsOnCost() * 100));
    }
}
