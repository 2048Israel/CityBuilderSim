package ham.citybuildersim;

import ham.citybuildersim.sectors.RealEstate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.ToDoubleFunction;

/**
 * The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the
 * month's end strikes a bill on the electrified share of it at the residential tariff (RateCase: the cost of service and the wires, heard
 * once a year on the test year; never a short half-block's VOLL); the next settlement charges it to the households; the
 * utility books it; Real Estate is billed the rest, the lamp-lit homes' draw with it. The model's own constants and getters are what
 * every section reads the figures against; PowerPriceCheck's town (400 homes, the coal plant the margin) and its short twin (VOLL) are
 * the fixtures.
 *
 * THE TIMING, which every section reads by (PowerPriceCheck's, one month on). The bill is struck at the END of month N from the draw
 * measured then and the book Real Estate holds then (the book struck in N's updateEconomy, which is also the one the statements of
 * N+1 are struck at, so the figures read off Real Estate after N are both); it is charged at N+1's settlement and booked in N+1.
 * So a section reads the pending bill after N, runs N+1, and reads the settled one. The month N goes into the rate case's test year
 * before its bill is struck, so the tariff read after N is the one N's bill was struck at.
 *
 * What this has to prove:
 *   0. THE FIXTURES CAUSE THEIR CONDITION: the plain town burned coal and is served whole, the dear town burned coal and has a half-block
 *      short at VOLL, both have households in leased homes, and the lamp share is 0 until a section sets it.
 *   1. THE BILL IS THE HOMES' ELECTRIFIED DRAW AT THE TARIFF, A CHEAP MONTH AND A DEAR ONE: each cell's pending bill is its measured kW x
 *      the electrified share x the ratio x the season x the month's hours x the rate case's tariff; the next month settles exactly it,
 *      and the households' bill is the settled bill over the cell's households, times them. The tariff's rule is the cost of service
 *      (the plants' payroll, the coal plant's running for its kWh, the used and useful share of the plants' capital and repairs, over
 *      the kWh delivered) and the wires, and the dear town's carries no short half-block's VOLL and is under its struck price a kWh.
 *   2. THE MEASURE IS THE HOMES THEY LIVE IN, AND A HOME THAT MOVES: a building's doors' draws add to its draw; a cell's kW is its
 *      leases' and its held homes' (a lost one nobody lives in draws nothing), recomputed here from the leases and the homes held; a
 *      cell that moves from a House to a flat is measured at the flat's draw and billed at it; and over 24 live months the measure
 *      follows every month a cell's leases changed.
 *   3. REAL ESTATE PAYS THE REST, AND THE UTILITY'S INCOME RISES BY EXACTLY THE HOMES' BILLS: Real Estate's kW is its buildings' less the
 *      electrified kW, billed at its rate, the households' at the tariff; the utility's revenue is the sectors' charges and the households'
 *      bill; and two copies of one town, one on the grid and one on the lamp, differ by the grid one's bill less what the lamp one's Real
 *      Estate pays for the lamp-lit homes.
 *   4. A HOME ON THE LAMP PAYS NOTHING, AND NO POWER IS SERVED WITHOUT A PAYER (REV-PW8 P1-1): half the lamp, half the bill; all of it,
 *      none; Real Estate's kW rises by the lamp-lit share, so on every town, a lamp-lit one too, Real Estate's kW and the kW the homes
 *      are billed make the draw served, to the unit.
 *   5. THE HOUSEHOLDS PAY IT AND THE BOOKS CLOSE: every month of every fixture the pools' audit and the households' identity close, the
 *      audit's utilities HomePower credit is the month's bill, the rows' power add to the households', and a row's left over is its
 *      saving less its fuel, fares, home fuel, bays and power (and the tier's flow ends in it).
 *   6. THE CARRY AND THE OWNERS' COSTS CARRY NO POWER: housingCarryParts().total() is the repairs, the tax, the payroll and the water;
 *      a freehold home's cost to its owner and a common home's fee do not move with the power, a freehold home's heat is its share of it.
 *   7. THE RATE CASE: nothing recorded bills nothing; before the first case the tariff is the months kept; the twelfth month hears the
 *      case at the test year's kWh-weighted price and the tariff holds until the next; a year that delivered nothing, or a figure that
 *      is not a number, moves nothing; it crosses a save and a currency reform; a live town's case is the months' rule prices, changed
 *      only when heard, every month read against the dispatch the book struck, a month whose redispatch starts the coal plant too
 *      (REV-PW8's delta, P1-1); a short month's rule is the cost of service, which no short half-block's VOLL enters (the delivered
 *      rule is printed against VOLL). The cost of service (the orchestrator's call, 2026-12-09): (k) a founded city with no plant
 *      past the founding grid, and the rule is the cost of service as kept, the power bought left out; (l) one plant built, and its
 *      capital a month is its replacement cost as a level annuity at the debt market's real rate over the planner's life, its repairs
 *      its template's share; (m) an overbuilt city lets in the plants' capital and repairs at the share its peak and reserve need of
 *      the struck dispatch's firm kW, its stations short of staff each counted at its posts' fill, not its whole output (REV-PW8's
 *      delta at b71efc337, P1), and a city under its need all of it; (n) a plant starts, then stops, running between the strike and
 *      the redispatch, and the rule, its running, the kWh and the wires are the struck dispatch's each time, and cross a save with its
 *      firm kW.
 *   8. THE SAVING TAKES THE MONTH'S OWN BILL (REV-PW8 P1-2): every month of every fixture, the first billed one too, the running saving
 *      moves by the disposable income and the food assistance less the spending, this month's power in it (the save's half is
 *      SaveFileCheck's: the reloaded city's saving is the live one's).
 *   9. THE NATIONAL ACCOUNTS' CONSUMPTION CARRIES THE BILL (REV-PW8 P1-3): every month the accounts' power is the month's settled bill,
 *      C is the goods, the housing and it, and GDP and its history's last month carry it.
 *  10. THE PLAYTEST'S BAND JUDGES THE TYPICAL HOME, AND THE SHORTAGE PRICE IS RED (the orchestrator's call of 17:30): LongPlaytest's
 *      band, the median modern year at 1-4% and no year past the highest national share, passes both paths PW8's playtest has drawn
 *      (the control's, whose years passed 4% on the draw alone, and the mends'), and the same control's years at the shortage price
 *      a bare handler strikes, every half-block short, fail both halves of it.
 *  11. A HOME DRAWS THE YEAR'S POWER (the orchestrator's fold of HDY1's early draw): a village founded the 1900 way, played to January
 *      1930, hears the series' 1930 knot; every home building, each over it, draws the series a door at full, Real Estate's draw of it
 *      scaled alike; each cell is measured at that draw, worked here from the series and the building; a House's carry counts the year's
 *      power at the tariff; at 1960's series the Studio and the Low-Rise, under it, draw their own; the series' ends are the first knot's
 *      figure carried back and no cap from the last knot's January; and a city founded the default way draws every building's own.
 *  12. A REFORM SCALES THE ROWS THE NEXT STRIKE READS (CUR1): struck again after a reform by a hundred, on the same dispatch, the
 *      plants' running cost, the dearest offer and the homes' cost of service a kWh are each a hundredth of the plain strike's.
 *
 * Every expected figure is the model's own constant or getter; the fixtures cause their conditions (the coal row burned, a half-block
 * short, a cell's mix moved, a home held and one lost) and each section asserts its premise before it reads a figure.
 */
public class HomePowerCheck {

    static int fails = 0, checks = 0, sectionStart = 0;

    /** The months the live town is played in section 2, the cell's mix changing as the town fills: long enough for the leases to move. */
    static final int LIVE_MONTHS = 24;

    /** How near two figures that are one must be, of the larger: a bill a part in a billion, far under any real difference. */
    static final double TOL = 1e-9;

    /** The lamp share the grid-and-lamp twin is set to, and the half-way twin's. */
    static final double ON_THE_LAMP = 1, HALF_ON_THE_LAMP = 0.5;

    /** The rate a section strikes a bill at on a fresh HomePower, a kW a month: a fixture's, not the utility's. */
    static final double FIXED_RATE = 7.5;

    static void check(String label, boolean ok, String figures) {
        System.out.println((ok ? "  PASS " : "  FAIL ") + label + (figures == null || figures.isEmpty() ? "" : " - " + figures));
        checks++;
        if (!ok) fails++;
    }

    static void check(String label, boolean ok) { check(label, ok, null); }

    static void section(String title) {
        System.out.println("\n--- " + title + " ---");
        sectionStart = checks;
    }

    static void sectionEnd() {
        System.out.println("  (" + (checks - sectionStart) + " checks)");
    }

    static String f(double v) { return PowerPriceCheck.f(v); }

    /** The disagreement of two figures as a share of the larger: 0 for equal ones. */
    static double rel(double a, double b) {
        double d = Math.abs(a - b);
        return d == 0 ? 0 : d / Math.max(Math.abs(a), Math.abs(b));
    }

    /** The worst disagreement over the cells of both maps (a cell in one only counts against 0): 0 for equal maps. */
    static double worst(Map<String, Double> a, Map<String, Double> b) {
        TreeSet<String> cells = new TreeSet<>(a.keySet());
        cells.addAll(b.keySet());
        double w = 0;
        for (String c : cells) w = Math.max(w, rel(a.getOrDefault(c, 0.0), b.getOrDefault(c, 0.0)));
        return w;
    }

    static double sum(Map<String, Double> m) {
        double t = 0;
        for (double v : m.values()) t += v;
        return t;
    }

    /* =====================================================================
       THE FIXTURES
       ===================================================================== */

    /** One audited month of one town, kept so section 5 reads every month of every fixture after the sections have moved on. */
    static final class Snap {
        String town;
        int month;
        MoneyAudit.Result money;
        MoneyAudit.Households households;
        double billed, paid, creditInAudit, rowsPower, accountsPower, leftOverGap, flowGap, flowGapAllowed, flowRowPower;
        boolean powerOnARow;
        /**
         * The rate case after the month (section 7): its tariff, the rule's price a kWh and the kWh delivered it recorded, its months kept;
         * the coal row and the dearest plant that ran as the dispatch the book struck has them (REV-PW8's delta, P1-1), and whether the
         * month's own redispatch, after the strike, ran the coal plant.
         */
        double tariff, rule, delivered, offer, coalOffer, coalKw, coalKwh, cos, wires, voll, ranOffer, bookDelivered, latestCoalOffer;
        /** ...and the cost of service restated from the struck book (2026-12-09, costOfService()), and what the redispatch's running would make it. */
        Cos cosStruck, cosRedispatch;
        int monthsKept;
        boolean heard, atOffer, ranPastGrid, latestCoalRan, shortMonth;
        /** The households' running saving before and after the month, and the month's figures it moved by (section 8). */
        double savingBefore, savingAfter, disposable, food, spending, power;
        /** The national accounts after the month (section 9). */
        double consumption, goods, housing, consumptionPower, investment, government, netExports, gdp, historyLast;
    }

    static final List<Snap> snaps = new ArrayList<>();

    static final class Town {
        final String label;
        final PowerPriceCheck.City city;
        final Game g;

        /** A town of PowerPriceCheck's: the short one asks SHORT_ASK times the plant. Played WARM months, every one audited. */
        Town(String label, boolean shortOfPower) {
            this.label = label;
            city = PowerPriceCheck.town("homepower-" + label, false, shortOfPower ? PowerPriceCheck.SHORT_ASK : 0);
            g = city.g;
            for (int i = 0; i < PowerPriceCheck.WARM; i++) step(this);
        }

        RealEstate re() { return g.getSectors().realEstate(); }
    }

    /** Runs a month of a town and keeps what section 5 reads of it. */
    static Snap step(Town t) {
        double savingBefore = t.g.getHouseholds().getCumulativeSaving();
        PowerPriceCheck.quietly(() -> t.g.simulateMonths(1));
        Game g = t.g;
        HouseholdAccounts books = g.getHouseholds();
        Snap s = new Snap();
        s.town = t.label;
        s.month = g.getMonth();
        UtilitiesHandler u = t.city.u;
        RateCase rc = g.getHomePower().rateCase();
        s.tariff = rc.tariff();
        s.monthsKept = rc.monthsKept();
        s.heard = rc.heard();
        s.rule = u.getTariffPricePerKwh();
        s.delivered = u.getDeliveredKwh();
        s.offer = u.getDearestOffer();
        s.atOffer = u.isTariffAtOffer();
        UtilitiesHandler.Book book = u.getStruckBook();
        UtilitiesHandler.RowRecord coal = null;
        if (book.dispatch != null) for (UtilitiesHandler.RowRecord r : book.dispatch.rows()) {
            if (r.fuel() == Good.THERMAL_COAL) coal = r;
            if (r.kwh() > 0 && r.id() != UtilitiesHandler.WORKS_ID && r.id() != UtilitiesHandler.GRID_ID && (!s.ranPastGrid || r.marginal() > s.ranOffer)) {
                s.ranPastGrid = true;
                s.ranOffer = r.marginal();
            }
        }
        s.coalOffer = coal == null ? 0 : coal.marginal();
        s.coalKw = coal == null ? 0 : coal.offeredKw();
        s.coalKwh = coal == null ? 0 : coal.kwh();
        PowerDispatch.Row latestCoal = PowerPriceCheck.coalRow(u);
        s.latestCoalRan = latestCoal != null && latestCoal.kwh > 0;
        s.latestCoalOffer = latestCoal == null ? 0 : latestCoal.marginal;
        for (double x : book.unserved) s.shortMonth |= x > 0;
        s.bookDelivered = book.servedKwh * (1 - PowerDispatch.GRID_LOSSES);
        s.cos = u.getCostOfServiceBeforeScarcity();
        s.wires = book.transmissionPrice + book.distributionPrice;
        s.cosStruck = costOfService(u, false);
        s.cosRedispatch = costOfService(u, true);
        s.voll = PowerDispatch.VOLL_A_KWH / PowerPriceCheck.unitOf(g);
        s.savingBefore = savingBefore;
        s.savingAfter = books.getCumulativeSaving();
        s.disposable = books.getDisposableIncome();
        s.food = books.getFoodAssistance();
        s.spending = books.getSpending();
        s.power = books.getPower();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        s.consumption = na.getConsumption();
        s.goods = na.getConsumptionGoods();
        s.housing = na.getConsumptionHousing();
        s.consumptionPower = na.getConsumptionPower();
        s.investment = na.getInvestment();
        s.government = na.getGovernment();
        s.netExports = na.getNetExports();
        s.gdp = na.getGdp();
        s.historyLast = na.getHistory().isEmpty() ? Double.NaN : na.getHistory().get(na.getHistory().size() - 1);
        s.money = g.getLastMoneyAudit();
        s.households = g.getLastHouseholdsAudit();
        s.billed = g.getHouseholdBalance().getLastPowerBilled();
        s.paid = g.getHouseholdBalance().getLastPowerPaid();
        s.creditInAudit = s.money.figures.getOrDefault("+ utilities HomePower", 0.0);
        s.accountsPower = books.getPower();
        double[] aid = g.getHouseholdBalance().foodAssistanceByRow();
        for (int r = 0; r < books.getRowCount(); r++) {
            s.rowsPower += books.getRowPower(r);
            if (books.getRowPower(r) > 0) s.powerOnARow = true;
            // HHS2. Preserve the row identity. The books add the settled ledgers, including each
            // lease, card and loan charge, rather than projecting those bills from the city rows.
            double saving = books.getRowDisposable(r) + books.getRowFoodAssistance(r) - books.getRowSpending(r);
            s.leftOverGap = Math.max(s.leftOverGap, Math.abs(books.getRowSaving(r) - saving) / Math.max(1, Math.abs(saving)));
            double homes = 0, settledLeft = aid[r] - books.getRowShopping(r);
            for (Household c : g.getHouseholdBalance().cells()) if (c.row() == r && c.households() > 0) {
                homes += c.households();
                settledLeft += c.households() * (c.afterFixed() + c.investmentIncome + c.depositIncome);
            }
            double want = homes > 0 ? settledLeft : saving + aid[r] - books.getRowFoodAssistance(r)
                    - books.getRowFuel(r) - books.getRowFares(r) - books.getRowHomeFuel(r) - books.getRowParking(r) - books.getRowPower(r);
            s.leftOverGap = Math.max(s.leftOverGap, Math.abs(books.getRowLeftOver(r) - want) / Math.max(1, Math.abs(want)));
            if (books.getRowHouseholds(r) > 0 && books.getRowPower(r) > 0) {
                double flowLeft;
                try {
                    flowLeft = HouseholdFlow.left(HouseholdFlow.ofTier(books, r));
                } catch (RuntimeException e) {
                    flowLeft = Double.NaN;
                }
                double left = books.getRowLeftOver(r);
                double gap = Double.isNaN(flowLeft) ? Double.POSITIVE_INFINITY : Math.abs(flowLeft - left);
                double allowed = Double.isNaN(flowLeft) ? 0 : TOL * Math.max(Math.abs(left), Math.abs(flowLeft));
                if (gap - allowed > s.flowGap - s.flowGapAllowed) { s.flowGap = gap; s.flowGapAllowed = allowed; s.flowRowPower = books.getRowPower(r); }
            }
        }
        snaps.add(s);
        return s;
    }

    /**
     * What one town struck at the end of a month and what the next month settled of it: the figures Real Estate held when the bill was
     * struck (the book it was struck at), the measure, the pending bills, then the settled ones, the households' billed total and the
     * utility's revenue.
     */
    static final class Struck {
        /** The town: dropped (null) once the sections that read it are done, so the sections after run in the heap's room. */
        Town town;
        UtilitiesHandler.Book book;
        double ratio, season, price, utilityPrice, lamp, lampAfter, measuredKw, electrifiedKw, pendingTotal, reDraw, whole;
        /** The rate case's tariff the bill was struck at, and the rule's price a kWh that month, the dearest offer, the coal row's, the wires a kWh, VOLL a kWh. */
        double tariff, rule, offer, coalOffer, coalKwh, wires, voll;
        boolean atOffer;
        /** ...and the cost of service restated from the struck book (2026-12-09). */
        Cos cos;
        Map<String, Double> measured, pending;
        Map<String, Double> settled;
        double settledTotal, billed, paid, billedWant, reStatement, revenue, charges;
        Struck(Town town) { this.town = town; }
    }

    /** The cells' pending bills, a copy of HomePower.pending() (PW8). */
    static Map<String, Double> pendingOf(HomePower hp) {
        return new TreeMap<>(hp.pending());
    }

    /** Runs the month that strikes the bills and reads what stood at its end. */
    static Struck strike(Town t) {
        Struck s = new Struck(t);
        step(t);
        Game g = t.g;
        RealEstate re = t.re();
        HomePower hp = g.getHomePower();
        s.book = t.city.u.getStruckBook();
        s.ratio = re.getEnergyRatio();
        s.season = re.getPowerSeason();
        s.price = re.pricePerWatt;
        s.utilityPrice = t.city.u.getPricePerWatt();
        s.lamp = g.getHomeFuel().getLampShare();
        s.measured = new TreeMap<>(hp.measured());
        s.measuredKw = hp.measuredKw();
        s.pending = pendingOf(hp);
        s.pendingTotal = hp.pendingTotal();
        s.electrifiedKw = hp.electrifiedKw();
        Snap last = snaps.get(snaps.size() - 1);
        s.tariff = last.tariff;
        s.rule = last.rule;
        s.offer = last.offer;
        s.coalOffer = last.coalOffer;
        s.wires = last.wires;
        s.voll = last.voll;
        s.atOffer = last.atOffer;
        s.coalKwh = last.coalKwh;
        s.cos = last.cosStruck;
        s.reDraw = re.electricity;
        s.whole = g.getBuildingManager().totalBySector(re.key(), x -> BuildingsTemplate.isBilledForUtilities(x) ? re.powerBought(x) : 0);
        return s;
    }

    /** Runs the month that settles them and reads the settled bills, what the households were billed and what the utility booked. */
    static void settle(Struck s) {
        Town t = s.town;
        step(t);
        Game g = t.g;
        HomePower hp = g.getHomePower();
        HouseholdBalance hb = g.getHouseholdBalance();
        TreeSet<String> cells = new TreeSet<>(s.pending.keySet());
        cells.addAll(s.measured.keySet());
        for (Household c : hb.cells()) cells.add(c.key());
        s.settled = new TreeMap<>();
        for (String c : cells) {
            double bill = hp.billFor(c, 1);
            if (bill > 0) s.settled.put(c, bill);
        }
        s.settledTotal = hp.settledTotal();
        s.lampAfter = g.getHomeFuel().getLampShare();
        s.billed = hb.getLastPowerBilled();
        s.paid = hb.getLastPowerPaid();
        for (Household c : hb.cells()) s.billedWant += hp.billFor(c.key(), c.households()) * c.households();
        s.reStatement = t.re().statement().electricity;
        s.revenue = t.city.u.getElectricityRevenue();
        s.charges = g.getEconomyManager().getSectorElectricityCharges();
    }

    /** What a cell's homes draw, recomputed from the recipe as the brief states it: the building's draw by the dwelling's share of the recipe's cost weight. */
    static double drawOf(Game g, HousingInventory.Key key) {
        BuildingsTemplate t = g.getBuildingManager().getTemplate(key.recipe());
        HousingRecipe recipe = t == null ? null : t.getHousingRecipe();
        if (recipe == null) return 0;
        double kw = g.getSectors().realEstate().powerBought(t);
        for (HousingRecipe.Dwelling d : recipe.mix()) if (d.id().equals(key.dwelling())) return kw * d.costWeight() / recipe.costWeight();
        return 0;
    }

    /** The cells' kW as the leases and the homes held say, the way the measure should read them. */
    static Map<String, Double> recompute(Game g) {
        Map<String, Double> out = new TreeMap<>();
        for (HousingChoice.Lease l : g.getSectors().realEstate().housingMarket().leases()) {
            String cell = l.cell();
            int hash = cell.indexOf('#');
            if (hash >= 0) cell = cell.substring(0, hash);
            out.merge(cell, l.count() * drawOf(g, l.home()), Double::sum);
        }
        for (HouseholdBalance.HeldHome h : g.getHouseholdBalance().homesLivedIn()) out.merge(h.cell(), h.homes() * drawOf(g, h.home()), Double::sum);
        out.values().removeIf(v -> !(v > 0));
        return out;
    }

    /** A cell's leases as a figure the mix can be told apart by: each home class and the homes of it, by class. */
    static Map<String, Map<String, Double>> mixOf(Game g) {
        Map<String, Map<String, Double>> out = new TreeMap<>();
        for (HousingChoice.Lease l : g.getSectors().realEstate().housingMarket().leases()) {
            String cell = l.cell();
            int hash = cell.indexOf('#');
            if (hash >= 0) cell = cell.substring(0, hash);
            out.computeIfAbsent(cell, k -> new TreeMap<>()).merge(l.home().recipe() + "/" + l.home().dwelling(), l.count(), Double::sum);
        }
        return out;
    }

    static boolean sameMix(Map<String, Double> a, Map<String, Double> b) {
        if (a == null || b == null) return a == b;
        if (!a.keySet().equals(b.keySet())) return false;
        for (Map.Entry<String, Double> e : a.entrySet()) if (rel(e.getValue(), b.get(e.getKey())) > TOL) return false;
        return true;
    }

    /* =====================================================================
       THE SECTIONS
       ===================================================================== */

    static void fixtures(Town plain, Town dear) {
        section("0. the fixtures: a town served whole, a town short at VOLL, households in leased homes");
        for (Town t : new Town[] { plain, dear }) {
            UtilitiesHandler.Book b = t.city.u.getStruckBook();
            int short_ = 0;
            boolean cap = true;
            double voll = PowerDispatch.VOLL_A_KWH / PowerPriceCheck.unitOf(t.g);
            for (int s = 0; s < PowerDispatch.HALVES; s++) if (b.unserved[s] > 0) { short_++; cap &= b.price[s] == voll; }
            check("the " + t.label + " town burned coal: the struck book's THERMAL_COAL is positive",
                    b.fuel.getOrDefault("THERMAL_COAL", 0.0) > 0, b.fuel + "");
            if (t == plain) {
                check("the plain town is served whole: no half-block short, the ratio 1, a commerce price struck",
                        short_ == 0 && b.ratio == 1 && b.commercePrice > 0, short_ + " short, ratio " + b.ratio + ", price " + f(b.commercePrice));
            } else {
                check("the dear town is short: a half-block is left unserved, the ratio is under 1, and every short half-block carries VOLL",
                        short_ > 0 && b.ratio < 1 && cap, short_ + " short, ratio " + b.ratio + ", VOLL " + f(voll));
            }
            HomePower hp = t.g.getHomePower();
            check("the " + t.label + " town has households in leased homes: leases stand and the measure is above 0",
                    !t.re().housingMarket().leases().isEmpty() && hp.measuredKw() > 0 && !hp.measured().isEmpty(),
                    t.re().housingMarket().leases().size() + " leases, " + hp.measured().size() + " cells, " + f(hp.measuredKw()) + " kW");
            check("the " + t.label + " town's homes are on the grid: the lamp share is 0 (a default-founded town)", t.g.getHomeFuel().getLampShare() == 0);
        }
        sectionEnd();
    }

    static void sec1(Struck cheap, Struck dear) {
        section("1. the bill is the homes' electrified draw at the rate case's tariff, a cheap month and a dear one");
        for (Struck s : new Struck[] { cheap, dear }) {
            String who = "the " + s.town.label + " town";
            check(who + ": premise: bills are struck (cells pending, a tariff and a ratio above 0)",
                    !s.pending.isEmpty() && s.tariff > 0 && s.ratio > 0, s.pending.size() + " cells, tariff " + f(s.tariff) + ", ratio " + f(s.ratio));
            check(who + ": the figures Real Estate holds are the struck book's (ratio, season, commerce price)",
                    s.ratio == s.book.ratio && s.season == s.book.season && s.price == s.book.commercePrice && s.price == s.utilityPrice,
                    "ratio " + f(s.ratio) + "/" + f(s.book.ratio) + " season " + f(s.season) + "/" + f(s.book.season) + " price " + f(s.price) + "/" + f(s.book.commercePrice));
            check(who + ": the electrified kW is the measure x the electrified share (1 less the lamp share)",
                    rel(s.electrifiedKw, s.measuredKw * (1 - s.lamp)) <= TOL, f(s.electrifiedKw) + " against " + f(s.measuredKw * (1 - s.lamp)));
            double perKwWant = s.ratio * s.season * PowerDispatch.MONTH_HOURS * s.tariff;
            Map<String, Double> want = new TreeMap<>();
            for (Map.Entry<String, Double> e : s.measured.entrySet()) want.put(e.getKey(), e.getValue() * (1 - s.lamp) * perKwWant);
            double w = worst(want, s.pending);
            check(who + ": every cell's pending bill is its measured kW x the electrified share x ratio x season x the month's hours x the tariff",
                    w <= TOL && want.size() == s.pending.size(), want.size() + " cells, worst " + w);
            check(who + ": ...and the whole struck is the sum of the cells'", rel(s.pendingTotal, sum(want)) <= TOL, f(s.pendingTotal) + " against " + f(sum(want)));
            double sw = worst(s.pending, s.settled);
            check(who + ": the next month settles exactly the struck bills, cell by cell", sw <= TOL && s.pending.size() == s.settled.size(),
                    s.settled.size() + " cells, worst " + sw);
            check(who + ": ...the settled total is the struck total", rel(s.settledTotal, s.pendingTotal) <= TOL, f(s.settledTotal) + " against " + f(s.pendingTotal));
            check(who + ": the households' bill is the settled bill over each cell's households, times them: getLastPowerBilled() is billFor() x households over the cells",
                    s.billed > 0 && rel(s.billed, s.billedWant) <= TOL, f(s.billed) + " against " + f(s.billedWant) + " (settled " + f(s.settledTotal) + ")");
            double perKw = s.pendingTotal / s.electrifiedKw;
            check(who + ": the bill a kW is ratio x season x the month's hours x the tariff", rel(perKw, perKwWant) <= TOL, f(perKw) + " against " + f(perKwWant));
            // the orchestrator's call of 2026-12-09: the cost of service, the plants' payroll, the coal plant's running for its kWh and the
            // used and useful share of the plants' capital and repairs over the kWh delivered, and the wires
            check(who + ": the tariff's rule that month is the cost of service: the plants' payroll, what the coal plant spent on the kWh it made,"
                            + " and the used and useful share of the plants' capital and repairs, over the kWh delivered, and the wires a kWh",
                    s.coalKwh > 0 && s.cos.running() > 0 && s.cos.capital() > 0 && rel(s.rule, s.cos.want()) <= TOL, f(s.rule) + " against " + s.cos.says());
        }
        check("premise: the dear town is short: a half-block carries VOLL and its struck commerce price is above the plain town's",
                dear.book.ratio < 1 && dear.price > cheap.price, f(dear.price) + " against " + f(cheap.price) + ", ratio " + f(dear.book.ratio));
        double dearKwh = dear.price / PowerDispatch.MONTH_HOURS;
        check("in the dear town's short month the rule is the cost of service, which no short half-block's VOLL enters: the rule and the tariff"
                        + " sit under the struck price a kWh, which carries VOLL's blocks, so the home is not charged the scarcity",
                rel(dear.rule, dear.cos.want()) <= TOL && dear.tariff < dearKwh && dear.rule < dearKwh,
                "rule " + f(dear.rule) + " against " + dear.cos.says() + "; tariff " + f(dear.tariff) + ", struck " + f(dearKwh) + ", VOLL " + f(dear.voll));
        sectionEnd();
    }

    /** The fixture's templates: the House, and a flat of a template with more than one kind of dwelling that draws power. */
    static BuildingsTemplate flatTemplate(Game g, BuildingsTemplate house) {
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            HousingRecipe r = t.getHousingRecipe();
            if (r == null || t == house || r.mix().size() < 2 || !(g.getSectors().realEstate().powerBought(t) > 0)) continue;
            return t;
        }
        return null;
    }

    static void sec2(Town plain) {
        section("2. the measure is the homes they live in, and a home that moves");
        Game g = plain.g;
        RealEstate re = plain.re();
        BuildingManager bm = g.getBuildingManager();
        // (a) the doors' draws add to the building's
        int templates = 0, multi = 0;
        double worstA = 0;
        for (BuildingsTemplate t : bm.getTemplates()) {
            HousingRecipe r = t.getHousingRecipe();
            double kw = re.powerBought(t);
            if (r == null || !(kw > 0)) continue;
            double doors = 0;
            for (HousingRecipe.Dwelling d : r.mix()) doors += d.count() * HomePower.drawPerHome(t, d.id(), kw);
            worstA = Math.max(worstA, rel(doors, kw));
            templates++;
            if (r.mix().size() > 1) multi++;
        }
        check("(a) premise: residential templates draw power, several of them with more than one kind of dwelling", templates >= 2 && multi >= 1, templates + " templates, " + multi + " multi-dwelling");
        check("(a) the doors' drawPerHome add to the building's draw: the sum over each recipe's mix of count x drawPerHome is its kW", worstA <= TOL, "worst " + worstA);
        BuildingsTemplate house = bm.getTemplateByName("House");
        BuildingsTemplate flat = flatTemplate(g, house);
        check("(a) premise: the House draws power and a template with more than one dwelling does too", flat != null && re.powerBought(house) > 0,
                flat == null ? "no flat template" : flat.getName() + " " + f(re.powerBought(flat)) + " kW, House " + f(re.powerBought(house)) + " kW");
        double ratioOk = 0;
        if (flat != null) {
            HousingRecipe r = flat.getHousingRecipe();
            HousingRecipe.Dwelling a = r.mix().get(0), b = r.mix().get(1);
            double kw = re.powerBought(flat);
            double da = HomePower.drawPerHome(flat, a.id(), kw), db = HomePower.drawPerHome(flat, b.id(), kw);
            ratioOk = rel(da / db, a.costWeight() / b.costWeight());
            check("(a) two dwellings of one building draw as their cost weights", da > 0 && db > 0 && ratioOk <= TOL, a.id() + " " + f(da) + ", " + b.id() + " " + f(db));
        }
        check("(a) a dwelling the recipe does not have, a building that draws nothing, and no template draw nothing",
                HomePower.drawPerHome(house, "no such dwelling", 10) == 0 && HomePower.drawPerHome(house, house.getHousingRecipe().mix().get(0).id(), 0) == 0
                        && HomePower.drawPerHome(null, "x", 10) == 0);

        // (b) the live measure is the leases' and the homes held's
        Map<String, Double> want = recompute(g);
        double wb = worst(want, g.getHomePower().measured());
        check("(b) the cells' measured kW are the leases' (a cell up to '#') and the homes held's, recomputed from housingMarket().leases() and homesLivedIn()",
                !want.isEmpty() && wb <= TOL && rel(sum(want), g.getHomePower().measuredKw()) <= TOL,
                want.size() + " cells, worst " + wb + ", " + f(sum(want)) + " against " + f(g.getHomePower().measuredKw()));

        // (c) a home that moves, on a fresh HomePower
        if (flat != null) {
            HousingInventory.Key houseKey = new HousingInventory.Key(house.getId(), house.getHousingRecipe().mix().get(0).id());
            HousingInventory.Key flatKey = new HousingInventory.Key(flat.getId(), flat.getHousingRecipe().mix().get(0).id());
            ToDoubleFunction<HousingInventory.Key> kwPerHome = k -> {
                BuildingsTemplate t = bm.getTemplate(k.recipe());
                return t == null ? 0 : HomePower.drawPerHome(t, k.dwelling(), re.powerBought(t));
            };
            double houseKw = kwPerHome.applyAsDouble(houseKey), flatKw = kwPerHome.applyAsDouble(flatKey);
            check("(c) premise: the House's home and the flat's draw different kW", houseKw > 0 && flatKw > 0 && houseKw != flatKw, "House " + f(houseKw) + ", flat " + f(flatKw));
            HomePower hp = new HomePower();
            String x = "X:cell";
            hp.measure(List.of(new HousingChoice.Lease(x, houseKey, 1, 1)), List.of(), kwPerHome, 1);
            double atHouse = hp.measured().getOrDefault(x, 0.0);
            hp.strike(kw -> kw * FIXED_RATE);
            double billHouse = hp.pendingTotal();
            hp.measure(List.of(new HousingChoice.Lease(x, flatKey, 1, 1)), List.of(), kwPerHome, 1);
            double atFlat = hp.measured().getOrDefault(x, 0.0);
            hp.strike(kw -> kw * FIXED_RATE);
            double billFlat = hp.pendingTotal();
            check("(c) a cell that leases one House is measured at the House's drawPerHome, and at the flat's once it leases one of those",
                    atHouse == houseKw && atFlat == flatKw && hp.measured().size() == 1, "House " + f(atHouse) + ", flat " + f(atFlat));
            check("(c) ...and the bill struck at a fixed rate follows it", rel(billHouse, houseKw * FIXED_RATE) <= TOL && rel(billFlat, flatKw * FIXED_RATE) <= TOL,
                    f(billHouse) + " then " + f(billFlat));
            hp.measure(List.of(new HousingChoice.Lease(x + "#sharing", flatKey, 2, 1), new HousingChoice.Lease(x, houseKey, 1, 1)),
                    List.of(new HouseholdBalance.HeldHome(x, houseKey, 3)), kwPerHome, 1);
            check("(c) a '#sharing' lease belongs to its base cell, and a home held adds to the cell's leases",
                    hp.measured().size() == 1 && rel(hp.measured().get(x), 2 * flatKw + houseKw + 3 * houseKw) <= TOL, f(hp.measured().get(x)) + " against " + f(2 * flatKw + 4 * houseKw));
        }

        // (d) the live town's leases move, and the measure follows
        Map<String, Map<String, Double>> before = mixOf(g);
        Map<String, Double> kwBefore = new TreeMap<>(g.getHomePower().measured());
        int monthsChanged = 0, cellsChanged = 0, cellsMoved = 0, cellsFollowed = 0, classChanges = 0, mismatches = 0;
        double worstD = 0;
        for (int m = 0; m < LIVE_MONTHS; m++) {
            step(plain);
            Map<String, Map<String, Double>> now = mixOf(g);
            Map<String, Double> kwNow = new TreeMap<>(g.getHomePower().measured());
            Map<String, Double> expected = recompute(g);
            double w = worst(expected, kwNow);
            worstD = Math.max(worstD, w);
            if (w > TOL) mismatches++;
            TreeSet<String> cells = new TreeSet<>(now.keySet());
            cells.addAll(before.keySet());
            boolean any = false;
            for (String c : cells) {
                if (sameMix(before.get(c), now.get(c))) continue;
                any = true;
                cellsChanged++;
                if (before.get(c) == null || now.get(c) == null || !before.get(c).keySet().equals(now.get(c).keySet())) classChanges++;
                double was = kwBefore.getOrDefault(c, 0.0), is = kwNow.getOrDefault(c, 0.0), should = expected.getOrDefault(c, 0.0);
                if (rel(was, should) > TOL) {
                    cellsMoved++;
                    if (rel(is, should) <= TOL) cellsFollowed++;
                }
            }
            if (any) monthsChanged++;
            before = now;
            kwBefore = kwNow;
        }
        System.out.println("   over " + LIVE_MONTHS + " months: " + monthsChanged + " months a lease mix changed, " + cellsChanged + " cells changed ("
                + classChanges + " in the kinds of home), " + cellsMoved + " of them moved the cell's kW");
        check("(d) premise: a cell's lease mix changed in at least one month, and moved its kW", monthsChanged >= 1 && cellsMoved >= 1,
                monthsChanged + " months, " + cellsMoved + " cell-moves");
        check("(d) the measured kW follows every cell whose mix changed, every time", cellsFollowed == cellsMoved, cellsFollowed + " of " + cellsMoved);
        check("(d) ...and every cell in every one of the months is the leases' and homes' recomputed kW", mismatches == 0, mismatches + " months off, worst " + worstD);

        // (e) a home a household holds draws; one it lost does not
        int recipe = house.getId();
        String dwelling = house.getHousingRecipe().mix().get(0).id();
        Household.HomeKey livedIn = new Household.HomeKey(recipe, dwelling, false, false), lost = livedIn.destroyed();
        Household held = null;
        for (Household c : g.getHouseholdBalance().cells())
            if (c.households() > HouseholdBalance.EMPTY_CELL && !c.homes.containsKey(livedIn) && !c.homes.containsKey(lost)) { held = c; break; }
        check("(e) premise: a cell with households that holds neither kind of House yet, to hold one and lose one", held != null);
        if (held != null) {
            final Household cell = held;
            double perHouseholdLived = 0.25, perHouseholdLost = 0.5;
            Household.HomePosition a = new Household.HomePosition(), b = new Household.HomePosition();
            a.homes = perHouseholdLived;
            b.homes = perHouseholdLost;
            Map<String, Double> was = new TreeMap<>(g.getHomePower().measured());
            double livedBefore = livedIn(g, cell.key());
            cell.homes.put(livedIn, a);
            cell.homes.put(lost, b);
            try {
                g.getEconomyManager().setElectricityConsumption();
                double extra = perHouseholdLived * cell.households() * drawOf(g, new HousingInventory.Key(recipe, dwelling));
                double grew = g.getHomePower().measured().getOrDefault(cell.key(), 0.0) - was.getOrDefault(cell.key(), 0.0);
                check("(e) a home a household holds and lives in is listed by homesLivedIn() and the one it lost is not",
                        rel(livedIn(g, cell.key()) - livedBefore, perHouseholdLived * cell.households()) <= TOL,
                        f(livedIn(g, cell.key()) - livedBefore) + " homes against " + f(perHouseholdLived * cell.households()));
                check("(e) ...it adds its draw to the cell's measure, and the home lost adds none", extra > 0 && rel(grew, extra) <= 1e-6,
                        cell.key() + ": +" + f(grew) + " kW against +" + f(extra));
                double whole = bm.totalBySector(re.key(), x -> BuildingsTemplate.isBilledForUtilities(x) ? re.powerBought(x) : 0);
                check("(e) ...and it leaves Real Estate's draw by as much: its buildings' whole less the electrified kW", rel(re.electricity, Math.max(0, whole - g.getHomePower().electrifiedKw())) <= TOL,
                        f(re.electricity) + " against " + f(whole - g.getHomePower().electrifiedKw()));
            } finally {
                cell.homes.remove(livedIn);
                cell.homes.remove(lost);
                g.getEconomyManager().setElectricityConsumption();
            }
            check("(e) put back, the measure is what it was", worst(was, g.getHomePower().measured()) <= TOL, "worst " + worst(was, g.getHomePower().measured()));
        }
        sectionEnd();
    }

    /** The homes the households of a cell live in and hold, by homesLivedIn(). */
    static double livedIn(Game g, String cell) {
        double homes = 0;
        for (HouseholdBalance.HeldHome h : g.getHouseholdBalance().homesLivedIn()) if (h.cell().equals(cell)) homes += h.homes();
        return homes;
    }

    static void sec3(Struck plain, Struck a, Struck b) {
        section("3. Real Estate pays the rest, and the utility's income rises by exactly the homes' bills");
        check("premise: the homes' draw is measured and is less than Real Estate's buildings' whole, a lamp share of 0",
                plain.measuredKw > 0 && plain.measuredKw < plain.whole && plain.lamp == 0, f(plain.measuredKw) + " of " + f(plain.whole) + " kW");
        double wantDraw = Math.max(0, plain.whole - plain.electrifiedKw);
        check("Real Estate's held kW is its buildings' summed powerBought() less the electrified kW, floored at 0", rel(plain.reDraw, wantDraw) <= TOL,
                f(plain.reDraw) + " against " + f(wantDraw) + " (whole " + f(plain.whole) + ", electrified " + f(plain.electrifiedKw) + ")");
        double rate = plain.ratio * plain.season * plain.price;
        check("Real Estate's statement electricity is its held kW x the rate Real Estate is billed at (the struck commerce price)",
                rel(plain.reStatement, plain.reDraw * rate) <= TOL, f(plain.reStatement) + " against " + f(plain.reDraw * rate));
        double homes = plain.electrifiedKw * plain.ratio * plain.season * PowerDispatch.MONTH_HOURS * plain.tariff;
        check("its statement and the households' struck bill are the whole draw served: Real Estate's kW at its rate, the homes' at the tariff",
                rel(plain.reDraw + plain.electrifiedKw, plain.whole) <= TOL && rel(plain.reStatement + plain.pendingTotal, plain.reDraw * rate + homes) <= TOL,
                f(plain.reStatement + plain.pendingTotal) + " against " + f(plain.reDraw * rate + homes));
        // HL2 (REV-HL2): the utility books the part of the homes' bill the households paid (getLastPowerPaid()); what no savings funded
        // it never received, as a real utility writes off a bill it was never paid.
        check("the utility's electricity revenue is the sectors' charges and what the households paid of their power bill, in the month booked",
                plain.billed > 0 && rel(plain.revenue, plain.charges + plain.paid) <= TOL,
                f(plain.revenue) + " against " + f(plain.charges) + " + " + f(plain.paid) + " (billed " + f(plain.billed) + ")");

        // the twins: one on the grid (lamp 0), one on the lamp (lamp 1)
        check("premise: the twins stood alike when the lamp was set: the same cells measured, the same kW, the grid twin's homes billed",
                worst(a.measured, b.measured) <= TOL && a.pendingTotal > 0 && rel(a.measuredKw, b.measuredKw) <= TOL,
                a.measured.size() + " cells, " + f(a.measuredKw) + " and " + f(b.measuredKw) + " kW");
        check("premise: a default-founded town leaves a harness's lamp share alone through the months (basketHearsTheYear)",
                a.lampAfter == 0 && b.lampAfter == ON_THE_LAMP, a.lampAfter + " and " + b.lampAfter);
        check("premise: the twins' sectors but Real Estate were billed alike in the month the homes' bill was booked",
                rel(a.charges - a.reStatement, b.charges - b.reStatement) <= TOL, f(a.charges - a.reStatement) + " and " + f(b.charges - b.reStatement));
        check("the grid twin's homes were billed and the lamp twin's were not", a.billed > 0 && b.billed == 0, f(a.billed) + " and " + f(b.billed));
        double reMore = b.reStatement - a.reStatement;
        check("the lamp twin's Real Estate pays for the lamp-lit homes: it holds their kW more than the grid twin's, billed at its rate (REV-PW8 P1-1)",
                reMore > 0 && rel(b.reDraw - a.reDraw, a.electrifiedKw) <= TOL
                        && rel(reMore, b.reDraw * b.ratio * b.season * b.price - a.reDraw * a.ratio * a.season * a.price) <= TOL,
                f(b.reDraw - a.reDraw) + " kW against " + f(a.electrifiedKw) + ", " + f(reMore) + " more");
        double diff = a.revenue - b.revenue;
        check("the utility's revenue on the grid differs from the lamp's by exactly what the grid twin's homes paid of their bill less what the lamp twin's Real Estate pays more",
                Math.abs(diff - (a.paid - reMore)) <= TOL * Math.max(Math.abs(a.revenue), Math.abs(b.revenue)),
                f(diff) + " against " + f(a.paid) + " - " + f(reMore) + " (billed " + f(a.billed) + ")");
        check("...whatever the sectors' charges were (revenue less charges is what each twin's homes paid)",
                rel(a.revenue - a.charges, a.paid) <= TOL && Math.abs(b.revenue - b.charges) <= TOL * b.revenue, f(a.revenue - a.charges) + " and " + f(b.revenue - b.charges));
        sectionEnd();
    }

    static void sec4(Struck a, Struck b, Struck c) {
        section("4. a home on the lamp pays nothing, and no power is served without a payer");
        check("premise: the three towns were struck on the same measure, and their lamp shares stood at 0, " + HALF_ON_THE_LAMP + " and " + ON_THE_LAMP
                        + " when struck and when settled",
                worst(a.measured, c.measured) <= TOL && worst(a.measured, b.measured) <= TOL && a.lamp == 0 && c.lamp == HALF_ON_THE_LAMP && b.lamp == ON_THE_LAMP
                        && a.lampAfter == a.lamp && b.lampAfter == b.lamp && c.lampAfter == c.lamp,
                a.lamp + ", " + c.lamp + ", " + b.lamp);
        check("premise: the three towns' rate cases stood alike: the same tariff", rel(a.tariff, b.tariff) <= TOL && rel(a.tariff, c.tariff) <= TOL,
                f(a.tariff) + ", " + f(c.tariff) + ", " + f(b.tariff));
        Map<String, Double> half = new TreeMap<>();
        for (Map.Entry<String, Double> e : a.pending.entrySet()) half.put(e.getKey(), e.getValue() * (1 - HALF_ON_THE_LAMP));
        check("a half-lamp share halves every cell's struck bill against share 0 on the same measure", worst(half, c.pending) <= TOL && half.size() == c.pending.size(),
                half.size() + " cells, worst " + worst(half, c.pending));
        check("...and what the households were billed at the settlement is half too", c.billed > 0 && rel(c.billed, a.billed * (1 - HALF_ON_THE_LAMP)) <= TOL,
                f(c.billed) + " against " + f(a.billed * (1 - HALF_ON_THE_LAMP)));
        check("at a lamp share of 1 nothing is struck, settled or billed", b.pending.isEmpty() && b.pendingTotal == 0 && b.settled.isEmpty() && b.settledTotal == 0 && b.billed == 0,
                b.pending.size() + " pending, " + f(b.settledTotal) + " settled, " + f(b.billed) + " billed");
        boolean electrifiedOk = true, reOk = true, servedOk = true, statementOk = true;
        StringBuilder served = new StringBuilder();
        for (Struck x : new Struck[] { a, c, b }) {
            electrifiedOk &= rel(x.electrifiedKw, x.measuredKw * (1 - x.lamp)) <= TOL;
            reOk &= rel(x.reDraw, Math.max(0, x.whole - x.electrifiedKw)) <= TOL;
            // the kW the homes' bill was struck on, read back off the bill at the tariff
            double homesKw = x.pendingTotal == 0 ? 0 : x.pendingTotal / (x.ratio * x.season * PowerDispatch.MONTH_HOURS * x.tariff);
            servedOk &= rel(x.reDraw + homesKw, x.whole) <= TOL;
            statementOk &= rel(x.reStatement, x.reDraw * x.ratio * x.season * x.price) <= TOL;
            served.append("lamp ").append(x.lamp).append(": ").append(f(x.reDraw)).append(" + ").append(f(homesKw)).append(" of ").append(f(x.whole)).append(" kW; ");
        }
        check("the measure is the same whatever the lamp share, and the electrified kW is it x (1 - the lamp share)",
                electrifiedOk && rel(a.measuredKw, b.measuredKw) <= TOL && rel(a.measuredKw, c.measuredKw) <= TOL,
                f(a.electrifiedKw) + ", " + f(c.electrifiedKw) + ", " + f(b.electrifiedKw) + " of " + f(a.measuredKw));
        check("Real Estate's kW rises by the lamp-lit share: its buildings' whole less the electrified kW at every lamp share (REV-PW8 P1-1)",
                reOk && a.reDraw < c.reDraw && c.reDraw < b.reDraw, f(a.reDraw) + ", " + f(c.reDraw) + ", " + f(b.reDraw));
        check("the served draw equals the billed draw to the unit, on a town with lamp-lit homes: Real Estate's kW and the kW the homes' bill was struck on"
                + " make its buildings' whole at every lamp share", servedOk, served.toString());
        check("...and Real Estate is billed its kW at its rate in the settled month, at every lamp share", statementOk,
                f(a.reStatement) + ", " + f(c.reStatement) + ", " + f(b.reStatement));
        sectionEnd();
    }

    static void sec5() {
        section("5. the households pay it and the books close");
        int months = snaps.size(), billedMonths = 0, moneyOpen = 0, householdsOpen = 0, creditOff = 0, rowsOff = 0, leftOff = 0, flowOff = 0, flowIsThePower = 0;
        double worstCredit = 0, worstRows = 0, worstLeft = 0, worstFlow = 0;
        String firstMoney = "", firstHouseholds = "", firstFlow = "";
        for (Snap s : snaps) {
            if (s.billed > 0) billedMonths++;
            if (Math.abs(s.money.residual) > MoneyAudit.CENT && s.money.relative() > 1e-7) { if (moneyOpen++ == 0) firstMoney = s.town + " m" + s.month + ": " + s.money; }
            if (Math.abs(s.households.residual) > MoneyAudit.CENT && s.households.relative() > 1e-7) { if (householdsOpen++ == 0) firstHouseholds = s.town + " m" + s.month + ": " + s.households; }
            double credit = rel(s.creditInAudit, s.paid);
            worstCredit = Math.max(worstCredit, credit);
            if (credit > TOL) creditOff++;
            double rows = Math.max(rel(s.rowsPower, s.accountsPower), rel(s.accountsPower, s.billed));
            worstRows = Math.max(worstRows, rows);
            if (rows > TOL) rowsOff++;
            worstLeft = Math.max(worstLeft, s.leftOverGap);
            if (s.leftOverGap > TOL) leftOff++;
            if (s.flowGap > s.flowGapAllowed) {
                if (flowOff++ == 0) firstFlow = s.town + " m" + s.month + ": the flow's left over is off the row's by " + f(s.flowGap) + ", the row pays power " + f(s.flowRowPower);
                if (rel(s.flowGap, s.flowRowPower) <= 1e-6) flowIsThePower++;
            }
            worstFlow = Math.max(worstFlow, s.flowGap);
        }
        System.out.println("   " + months + " audited months of " + snaps.stream().map(s -> s.town).distinct().count() + " towns, " + billedMonths + " with a power bill settled");
        check("premise: homes' power was billed in several of the months audited", billedMonths >= LIVE_MONTHS, billedMonths + " of " + months);
        check("every month of every fixture the pools' money audit closes (a cent, or a part in ten million of what moved: LongPlaytest.audit's)", moneyOpen == 0,
                moneyOpen + " open, first " + firstMoney);
        check("every month of every fixture the households' identity closes", householdsOpen == 0, householdsOpen + " open, first " + firstHouseholds);
        check("the audit's + utilities HomePower credit is what the households paid, getLastPowerPaid(), in every month (HL2: billed less HouseholdBalance.Unpaid.POWER)", creditOff == 0, creditOff + " off, worst " + worstCredit);
        check("the rows' getRowPower() add to getPower(), which is getLastPowerBilled(), in every month", rowsOff == 0, rowsOff + " off, worst " + worstRows);
        check("the saving identity and the row's books after settled bills including power, credits and shopping hold for every row in every month", leftOff == 0,
                leftOff + " off, worst " + worstLeft);
        check("the tier's flow (HouseholdFlow.ofTier) ends in the row's left over in every month a row pays power", flowOff == 0,
                flowOff + " months off (" + flowIsThePower + " of them by exactly the row's power), worst gap " + f(worstFlow) + "; first " + firstFlow);
        sectionEnd();
    }

    static void sec6(Town plain) {
        section("6. the carry and the owners' costs carry no power");
        Game g = plain.g;
        EconomyManager em = g.getEconomyManager();
        // a home's power in its carry is its draw at the homes' tariff a kW-month (the rate case's, PW8), the price its household pays
        double homesKwMonth = g.getHomePower().rateCase().tariff() * PowerDispatch.MONTH_HOURS;
        int checked = 0, withPower = 0;
        double worstTotal = 0, worstPower = 0;
        boolean sumOk = true;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getHousingRecipe() == null) continue;
            EconomyManager.CarryParts p = em.housingCarryParts(t);
            if (!(p.repairs() + p.tax() + p.payroll() + p.water() > 0)) continue;
            checked++;
            double sumNoPower = p.repairs() + p.tax() + p.payroll() + p.water();
            worstTotal = Math.max(worstTotal, rel(p.total(), sumNoPower));
            sumOk &= em.housingCarry(t) == p.total();
            if (t.getElectricityConsumption() > 0 && homesKwMonth > 0) {
                withPower++;
                worstPower = Math.max(worstPower, rel(p.power(), t.getElectricityConsumption() * homesKwMonth));
                sumOk &= p.power() > 0;
            }
        }
        check("(a) premise: the home templates carry costs at a priced month, and draw power at a tariff above nothing", checked >= 2 && withPower >= 2 && homesKwMonth > 0,
                checked + " templates, " + withPower + " with power");
        check("(a) housingCarryParts().total() is the repairs + the tax + the payroll + the water, and housingCarry() is it", worstTotal <= TOL && sumOk, "worst " + worstTotal);
        check("(a) power() is kept as a part, above 0 for a home that draws, and is the draw at the homes' tariff a kW-month, the price its household pays", worstPower <= TOL && sumOk, "worst " + worstPower);

        // (b) the owners' unit charges: the town stands on freehold homes alone, so a building of more than one home stands first, for a common class
        BuildingsTemplate flat = flatTemplate(g, g.getBuildingManager().getTemplateByName("House"));
        boolean stood = false;
        if (flat != null) {
            g.setCashForTest(g.getCash() + g.quoteBuild(flat, 1).total);
            stood = g.buildStack(flat, 1, true) == Game.BuildResult.SUCCESS;
        }
        check("(b) fixture: a building of more than one home stands, so the market holds a common class", stood, flat == null ? "no such template" : flat.getName());
        HomeMarket market = plain.re().homeMarket();
        Map<HousingInventory.Key, HomeMarket.Info> base = market.infos(g), bumped = market.infos(g);
        for (HomeMarket.Info i : bumped.values()) {
            // a power a thousand times what it is, and 1 past it where it is nothing: every cost that carried it would move
            i.p = new EconomyManager.CarryParts(i.p.repairs(), i.p.tax(), i.p.payroll(), i.p.power() * 1000 + 1, i.p.water());
        }
        Map<HousingInventory.Key, HomeMarket.Charge> c0 = market.unitCharges(g, base), c1 = market.unitCharges(g, bumped);
        int freehold = 0, common = 0;
        boolean unmoved = true, heatOk = true, costOk = true, commonOk = true;
        double worstHeat = 0, worstCost = 0;
        for (Map.Entry<HousingInventory.Key, HomeMarket.Info> e : base.entrySet()) {
            HomeMarket.Info i = e.getValue();
            HomeMarket.Charge x = c0.get(e.getKey()), y = c1.get(e.getKey());
            unmoved &= x.tax() == y.tax() && x.fee() == y.fee() && x.ownerCost() == y.ownerCost();
            if (!i.common) {
                freehold++;
                double heat = (1 - i.phi) * i.w * i.p.power();
                double cost = (1 - i.phi) * i.w * (i.p.repairs() + i.service + i.p.water());
                worstHeat = Math.max(worstHeat, rel(x.heat(), heat));
                worstCost = Math.max(worstCost, rel(x.ownerCost(), cost));
                heatOk &= (heat == 0 || x.heat() > 0) && rel(y.heat() - x.heat(), (1 - i.phi) * i.w * (i.p.power() * 999 + 1)) <= 1e-6;
            } else {
                common++;
                // ...its heat its power as a house's: the fee holds none, so the lender counts it beside the fee (CMHC's GDS: heating and half the fee).
                double heat = (1 - i.phi) * i.w * i.p.power();
                commonOk &= rel(x.heat(), heat) <= TOL && (heat == 0 || x.heat() > 0)
                        && rel(y.heat() - x.heat(), (1 - i.phi) * i.w * (i.p.power() * 999 + 1)) <= 1e-6;
            }
        }
        check("(b) premise: the market has freehold homes and common ones, and a power to raise", freehold >= 1 && common >= 1, freehold + " freehold, " + common + " common");
        check("(b) raising every class's power moves no home's tax, a common home's fee or any owner's cost", unmoved, "");
        check("(b) a freehold home's heat is (1 - phi) x w x power, and its cost to the owner is (1 - phi) x w x (repairs + staff + water): none of the power",
                heatOk && worstHeat <= TOL && worstCost <= TOL, "worst heat " + worstHeat + ", worst cost " + worstCost);
        check("(b) a common home's fee and cost carry no power, and its heat is (1 - phi) x w x power as a freehold's: the lender counts it beside the fee", commonOk, "");
        sectionEnd();
    }

    /** The months the bare city (no plant past the founding grid) is played in section 7(k): enough to deliver power, short of a case. */
    static final int BARE_MONTHS = 3;

    static void sec7() {
        section("7. the rate case: heard once a year on the test year, its rule the cost of service and the wires");
        RateCase rc = new RateCase();
        check("(a) a case never heard, with nothing recorded, bills nothing", rc.tariff() == 0 && !rc.heard() && rc.monthsKept() == 0 && rc.bill(1000) == 0);
        int n = 2 * RateCase.TEST_YEAR_MONTHS;
        double[] kwh = new double[n], price = new double[n];
        for (int i = 0; i < n; i++) { kwh[i] = 1000 + 37 * i; price[i] = 0.1 + 0.01 * i; }
        double cost = 0, kept = 0;
        for (int i = 0; i < 3; i++) { rc.record(price[i] * kwh[i], kwh[i]); cost += price[i] * kwh[i]; kept += kwh[i]; }
        check("(b) before the first case the tariff is the months kept so far, kWh-weighted (an interim rate)",
                !rc.heard() && rc.monthsKept() == 3 && rel(rc.tariff(), cost / kept) <= TOL, f(rc.tariff()) + " against " + f(cost / kept));
        for (int i = 3; i < RateCase.TEST_YEAR_MONTHS; i++) { rc.record(price[i] * kwh[i], kwh[i]); cost += price[i] * kwh[i]; kept += kwh[i]; }
        double heard1 = rc.tariff();
        check("(c) the test year's twelfth month hears the case: the tariff is the year's cost over its kWh, and a new test year begins",
                rc.heard() && rc.monthsKept() == 0 && rel(heard1, cost / kept) <= TOL && rel(rc.bill(500), 500 * heard1) <= TOL, f(heard1) + " against " + f(cost / kept));
        boolean held = true;
        cost = 0;
        kept = 0;
        for (int i = RateCase.TEST_YEAR_MONTHS; i < n - 1; i++) {
            rc.record(10 * price[i] * kwh[i], kwh[i]);
            cost += 10 * price[i] * kwh[i];
            kept += kwh[i];
            held &= rc.tariff() == heard1;
        }
        check("(d) the tariff holds through the next eleven months, though they cost ten times as much", held && rc.monthsKept() == RateCase.TEST_YEAR_MONTHS - 1,
                f(rc.tariff()) + ", " + rc.monthsKept() + " months kept");
        rc.record(10 * price[n - 1] * kwh[n - 1], kwh[n - 1]);
        cost += 10 * price[n - 1] * kwh[n - 1];
        kept += kwh[n - 1];
        double heard2 = rc.tariff();
        check("(d) ...and the next twelfth month hears the dearer year", rc.monthsKept() == 0 && heard2 > heard1 && rel(heard2, cost / kept) <= TOL,
                f(heard2) + " against " + f(cost / kept));
        for (int i = 0; i < RateCase.TEST_YEAR_MONTHS; i++) rc.record(0, 0);
        check("(e) a test year that delivered nothing leaves the tariff where it was", rc.tariff() == heard2 && rc.heard() && rc.monthsKept() == 0, f(rc.tariff()));
        RateCase odd = new RateCase();
        odd.record(Double.NaN, 100);
        odd.record(-3, Double.POSITIVE_INFINITY);
        odd.record(50, -7);
        odd.record(25, 100);
        check("(f) a figure that is not a number, infinite or below nothing is recorded as nothing", rel(odd.tariff(), (50.0 + 25) / 200) <= TOL && odd.monthsKept() == 4,
                f(odd.tariff()) + " against " + f(75.0 / 200));

        // (g) a save mid-year: a case heard and five months of the next test year kept
        RateCase live = new RateCase(), back = new RateCase();
        for (int i = 0; i < RateCase.TEST_YEAR_MONTHS + 5; i++) live.record(price[i] * kwh[i], kwh[i]);
        back.restore(live.forSave().copy());
        boolean same = back.tariff() == live.tariff() && back.heard() && back.monthsKept() == live.monthsKept() && live.monthsKept() == 5;
        for (int i = RateCase.TEST_YEAR_MONTHS + 5; i < n; i++) {
            live.record(price[i] * kwh[i], kwh[i]);
            back.record(price[i] * kwh[i], kwh[i]);
            same &= back.tariff() == live.tariff() && back.monthsKept() == live.monthsKept();
        }
        check("(g) a case saved mid-year and restored reads and runs on as the live one: the same tariff every month, the next case heard alike",
                same && live.monthsKept() == 0 && back.tariff() == live.tariff(), f(back.tariff()) + " and " + f(live.tariff()));
        RateCase none = new RateCase(), over = new RateCase();
        none.restore(null);
        RateCase.State far = live.forSave();
        far.months = 40;
        over.restore(far);
        check("(g) a save that carries no case starts an interim year with nothing kept, and a save's months past a year are held under one",
                none.tariff() == 0 && !none.heard() && none.monthsKept() == 0 && over.monthsKept() == RateCase.TEST_YEAR_MONTHS - 1, over.monthsKept() + " months");

        // (h) a currency reform mid-year
        RateCase old = new RateCase(), reformed = new RateCase();
        double scale = 1e-3;
        for (int i = 0; i < RateCase.TEST_YEAR_MONTHS + 6; i++) {
            old.record(price[i] * kwh[i], kwh[i]);
            reformed.record(price[i] * kwh[i], kwh[i]);
        }
        reformed.redenominate(scale);
        boolean scaled = rel(reformed.tariff(), old.tariff() * scale) <= TOL;
        for (int i = RateCase.TEST_YEAR_MONTHS + 6; i < n; i++) {
            old.record(price[i] * kwh[i], kwh[i]);
            reformed.record(price[i] * kwh[i] * scale, kwh[i]);
        }
        check("(h) a currency reform scales the tariff and the test year's cost, not its kWh: the next case is the old money's in the new",
                scaled && reformed.monthsKept() == 0 && rel(reformed.tariff(), old.tariff() * scale) <= TOL, f(reformed.tariff()) + " against " + f(old.tariff() * scale));

        // (i) the live towns' rule, every month, read against the dispatch the book struck, not the month's redispatch after it (REV-PW8's
        // delta, P1-1): the cost of service (2026-12-09), the plants' payroll, what the plants that ran in it spent on their kWh, and the
        // used and useful share of the standing plants' capital and repairs struck with it, over the kWh delivered, and the wires
        int months = 0, ruleOff = 0, ranOne = 0, coalCarried = 0, letInPart = 0, deliveredOverVoll = 0;
        int turned = 0, turnedOff = 0, turnedApart = 0, shortMonths = 0, shortOff = 0;
        String firstRule = "", firstOver = "", firstTurned = "", firstShort = "";
        for (Snap s : snaps) {
            months++;
            if (s.ranPastGrid) ranOne++;
            if (s.coalKwh > 0 && s.cosStruck.capital() > 0) coalCarried++;
            if (s.cosStruck.useful() < 1) letInPart++;
            boolean ok = rel(s.rule, s.cosStruck.want()) <= TOL && s.delivered == s.bookDelivered;
            String want = s.cosStruck.says();
            if (!ok && ruleOff++ == 0) firstRule = s.town + " m" + s.month + ": " + f(s.rule) + " against " + want + ", delivered " + f(s.delivered) + " against the book's " + f(s.bookDelivered);
            // the month's redispatch, after the strike, started or stopped the coal plant: its running would price the month apart
            if ((s.coalKwh > 0) != s.latestCoalRan) {
                turned++;
                if (!ok) turnedOff++;
                if (rel(s.cosRedispatch.want(), s.cosStruck.want()) > TOL) turnedApart++;
                if (turned == 1) firstTurned = s.town + " m" + s.month + ": the struck dispatch's coal plant " + (s.coalKwh > 0 ? "ran" : "did not run") + ", the redispatch's "
                        + (s.latestCoalRan ? "ran" : "did not") + "; the rule " + f(s.rule) + " against the struck dispatch's " + f(s.cosStruck.want()) + ", the redispatch's " + f(s.cosRedispatch.want());
            }
            if (s.shortMonth) {
                shortMonths++;
                if (!ok && shortOff++ == 0) firstShort = s.town + " m" + s.month + ": " + f(s.rule) + " against " + want;
            }
            if (!(s.rule < s.voll && s.tariff < s.voll) && deliveredOverVoll++ == 0)
                firstOver = s.town + " m" + s.month + ": rule " + f(s.rule) + ", tariff " + f(s.tariff) + ", VOLL " + f(s.voll) + "; " + want;
        }
        check("(i) premise: the towns' struck dispatches ran a plant past the founding grid, and months they ran none; the coal plant's capital carried in the months it ran",
                ranOne >= LIVE_MONTHS && ranOne < months && coalCarried >= LIVE_MONTHS, ranOne + " of " + months + " ran one, the coal plant's capital in " + coalCarried);
        check("(i) every month of every town the rule's price is the cost of service of the dispatch the book struck: the plants' payroll, what the plants"
                + " that ran in it spent on their kWh, and the used and useful share of the plants' capital and repairs struck with it, over the kWh delivered,"
                + " and the wires a kWh; the kWh the struck book's served less the losses",
                ruleOff == 0, ruleOff + " of " + months + " off" + (ruleOff > 0 ? "; first " + firstRule : ""));
        check("(i) premise: a month whose own redispatch, after the strike, starts or stops the coal plant, and whose running would price it apart from the struck dispatch",
                turned >= 1 && turnedApart >= 1, turned + " such months, " + turnedApart + " priced apart; first " + firstTurned);
        check("(i) ...and in those months the running, the kWh and the wires are the struck dispatch's, all of one dispatch (REV-PW8's delta, P1-1)",
                turnedOff == 0, turnedOff + " of " + turned + " off");
        check("(i) premise: the dear town's struck dispatches had half-blocks short at VOLL", shortMonths >= 1, shortMonths + " short months");
        check("(i) ...and in every short month the rule is the cost of service, which no short half-block's VOLL enters (REV-PW8's delta, P1-2)",
                shortOff == 0, shortOff + " of " + shortMonths + " off" + (shortOff > 0 ? "; first " + firstShort : ""));
        System.out.println("   (i) the months whose plants' capital was let in at part of it (the town standing more than its peak and reserve need): " + letInPart + " of " + months);
        System.out.println("   (i) the months whose delivered rule or tariff stands at VOLL's energy-only figure or past it: " + deliveredOverVoll + " of " + months
                + (deliveredOverVoll > 0 ? "; first " + firstOver : ""));

        // (j) the live towns' cases: a shadow case begun at a heard case, fed each month's rule price and kWh delivered
        Map<String, List<Snap>> byTown = new java.util.LinkedHashMap<>();
        for (Snap s : snaps) byTown.computeIfAbsent(s.town, k -> new ArrayList<>()).add(s);
        int compared = 0, caseOff = 0, changedUnheard = 0, heldMonths = 0, cases = 0;
        String firstCase = "";
        for (Map.Entry<String, List<Snap>> e : byTown.entrySet()) {
            RateCase shadow = null;
            Snap prev = null;
            for (Snap s : e.getValue()) {
                if (shadow != null) {
                    shadow.record(s.rule * s.delivered, s.delivered);
                    if (shadow.heard()) {
                        compared++;
                        if (rel(shadow.tariff(), s.tariff) > TOL && caseOff++ == 0) firstCase = e.getKey() + " m" + s.month + ": " + f(s.tariff) + " against " + f(shadow.tariff());
                    }
                } else if (s.heard && s.monthsKept == 0) shadow = new RateCase();
                if (s.heard && s.monthsKept == 0) cases++;
                if (prev != null && prev.heard && s.monthsKept != 0) {
                    if (s.tariff != prev.tariff) changedUnheard++;
                    else heldMonths++;
                }
                prev = s;
            }
        }
        check("(j) premise: a live town heard a case, and another a test year on", compared >= 1 && cases >= 2, cases + " cases heard, " + compared + " months compared");
        check("(j) a live town's case is its test year's rule prices weighted by the kWh delivered, every month after it is heard", caseOff == 0,
                caseOff + " of " + compared + " off; first " + firstCase);
        check("(j) ...and its tariff moves only in a month a case is heard: held through the test year whatever the month's rule price", changedUnheard == 0 && heldMonths >= RateCase.TEST_YEAR_MONTHS - 1,
                changedUnheard + " moved unheard, " + heldMonths + " held");

        // (k) no plant: a founded city with no plant past the founding grid, and a Substation, so the wires carry a capital to recover
        Game bare = new Game(GameFiles.scratch("homepower-bare"));
        PowerPriceCheck.quietly(bare::newGame);
        BuildingManager bareBm = bare.getBuildingManager();
        BuildingsTemplate substation = bareBm.getTemplateByName("Substation");
        bare.setCashForTest(bare.getCash() + bare.quoteBuild(substation, 1).total);
        boolean wired = bare.buildStack(substation, 1, true) == Game.BuildResult.SUCCESS;
        UtilitiesHandler u = bare.getServicesManager().getUtilitiesHandler();
        RateCase interim = new RateCase();
        boolean noPlant = true;
        for (int i = 0; i < BARE_MONTHS; i++) {
            PowerPriceCheck.quietly(() -> bare.simulateMonths(1));
            interim.record(u.getTariffPricePerKwh() * u.getDeliveredKwh(), u.getDeliveredKwh());
            UtilitiesHandler.PlantCosts noneStruck = u.getStruckPlantCosts();
            noPlant &= !u.isTariffAtOffer() && u.getPlantsRunning() == 0 && noneStruck != null && noneStruck.capital() == 0 && noneStruck.repairs() == 0;
        }
        double delivered = u.getDeliveredKwh(), cos = u.getCostOfServiceBeforeScarcity();
        Substations.Costs wires = u.getStruckBook().gridCosts;
        double cosWant = u.getElectricityPayroll() + u.getFuelBill() + u.getFuelFreight() + (wires == null ? 0 : wires.capital() + wires.repairs());
        check("(k) premise: a founded city with no plant past the founding grid and a Substation runs none and stands none to carry a capital, in any month;"
                        + " the grid delivered power, and the cost of service as kept is above nothing",
                wired && noPlant && delivered > 0 && cos > 0, f(delivered) + " kWh, cost " + f(cos));
        check("(k) the rule is then the cost of service as kept over the kWh delivered: the payroll and the wires", rel(u.getTariffPricePerKwh(), cos / delivered) <= TOL,
                f(u.getTariffPricePerKwh()) + " against " + f(cos / delivered));
        check("(k) ...the payroll, the plants' fuel and its freight, and the wires' capital and repairs: the power bought of the works left out",
                rel(cos, cosWant) <= TOL, f(cos) + " against " + f(cosWant) + " (bought " + f(u.getPowerBought()) + ")");
        check("(k) the founded city's interim tariff is its months' prices weighted by the kWh delivered", !bare.getHomePower().rateCase().heard()
                && rel(bare.getHomePower().rateCase().tariff(), interim.tariff()) <= TOL, f(bare.getHomePower().rateCase().tariff()) + " against " + f(interim.tariff()));

        // (l) a plant's capital: one Small Steam Station built in the bare city, and the plants' month read on the city standing still
        BuildingsTemplate steam = bareBm.getTemplateByName("Small Steam Station"), coalPlant = bareBm.getTemplateByName("Coal Power Plant");
        bare.setCashForTest(bare.getCash() + bare.quoteBuild(steam, 1).total);
        boolean built = bare.buildStack(steam, 1, true) == Game.BuildResult.SUCCESS;
        PowerPriceCheck.quietly(() -> bare.simulateMonths(1));
        UtilitiesHandler.PlantCosts struckOne = u.getStruckPlantCosts(), one = UtilitiesHandler.plantCosts(bare);
        double value = bare.getEconomyManager().withBuildersTax(bareBm.structureCost(steam));
        double rate = bare.getBusinessInvestment().realTestRate(bare.getDebtManager().quoteRate(0, BuildAdvice.LIFE_MONTHS)), im = rate / 12;
        double annuity = im > 0 ? value * im / (1 - Math.pow(1 + im, -BuildAdvice.LIFE_MONTHS)) : value / BuildAdvice.LIFE_MONTHS;
        check("(l) premise: the bare city stands one Small Steam Station and no other plant, the debt market lends at a real rate above nothing,"
                        + " and the month's strike struck the plant's capital",
                built && plantsStanding(bare) == 1 && bareBm.getQuantity(steam.getId()) == 1 && rate > 0 && struckOne != null && struckOne.capital() > 0,
                plantsStanding(bare) + " plants, rate " + f(rate) + ", struck " + (struckOne == null ? "none" : f(struckOne.capital())));
        check("(l) the plants' capital a month is the plant's structure with the builders' tax, as a level annuity at the debt market's real rate over the"
                        + " planner's life: more than its depreciation alone, less than its depreciation and a month's return on all of it",
                rel(one.capital(), annuity) <= TOL && annuity > value / BuildAdvice.LIFE_MONTHS && annuity < value / BuildAdvice.LIFE_MONTHS + value * im,
                f(one.capital()) + " against " + f(annuity) + " (value " + f(value) + ", depreciation " + f(value / BuildAdvice.LIFE_MONTHS) + ", a month's return " + f(value * im) + ")");
        check("(l) ...its repairs a month of the share a year its template is charged", rel(one.repairs(), value * steam.repairsPerYear() / 12) <= TOL,
                f(one.repairs()) + " against " + f(value * steam.repairsPerYear() / 12));
        Cos oneCos = costOfService(u, false);
        check("(l) the rule carries it: the plants' payroll, their running and the used and useful share of the capital and repairs struck, over the kWh delivered, and the wires",
                rel(u.getTariffPricePerKwh(), oneCos.want()) <= TOL && u.getPlantsCostOfService() > oneCos.payroll() + oneCos.running(), f(u.getTariffPricePerKwh()) + " against " + oneCos.says());

        // (m) used and useful: the bare city overbuilt, twenty more stations than it needs, more posts than its people fill; the month's
        // dispatch at its end is the one the next strike holds, its firm kW the build advice's firm supply then (PowerViewCheck's gauge)
        bare.setCashForTest(bare.getCash() + bare.quoteBuild(steam, OVERBUILT).total);
        boolean overbuilt = bare.buildStack(steam, OVERBUILT, true) == Game.BuildResult.SUCCESS;
        PowerPriceCheck.quietly(() -> bare.simulateMonths(1));
        double staffed = BuildAdvice.firmFill(steam, BuildAdvice.staffing(steam, bare.getPopulationManager().getJobFillRate()));
        double stationKw = (OVERBUILT + 1) * steam.getProduction1() * BuildAdvice.credit(bare, steam, BuildAdvice.variableShare(bare, Map.of()));
        double others = u.getFoundingGridKw() + Math.max(0, u.getWorksPower()), firmWant = others + stationKw * staffed, firmWhole = others + stationKw;
        double planned = BuildAdvice.supplyDemand(bare, BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), Map.of())[0];
        PowerPriceCheck.quietly(() -> bare.simulateMonths(1));
        UtilitiesHandler.PlantCosts many = u.getStruckPlantCosts();
        UtilitiesHandler.Book manyBook = u.getStruckBook();
        double firm = u.getStruckFirmKw();
        double need = manyBook.askedKwh * (1 - PowerDispatch.GRID_LOSSES) / (manyBook.season * PowerDispatch.MONTH_HOURS) * PowerDispatch.PLAN_PEAK_HOUR * (1 + UtilitiesHandler.USEFUL_RESERVE);
        Cos manyCos = costOfService(u, false);
        check("(m) premise: the bare city stands " + (OVERBUILT + 1) + " Small Steam Stations, firm kW past its peak and reserve need",
                overbuilt && bareBm.getQuantity(steam.getId()) == OVERBUILT + 1 && many != null && firm > need && need > 0,
                f(firm) + " firm kW against a need of " + f(need));
        check("(m) premise: its people fill part of the stations' posts, well short of all of them, so their firm kW at their posts' fill is apart from their whole output",
                staffed > 0 && staffed < 1 - 0.05 && rel(firmWant, firmWhole) > 0.05,
                "stations staffed " + f(staffed) + ": " + f(firmWant) + " firm kW at their fill against " + f(firmWhole) + " at full staff");
        check("(m) the firm kW is the struck dispatch's own: the build advice's firm supply at the dispatch, each station at its posts' fill counted at that share of"
                        + " its output, not its whole output",
                rel(firm, planned) <= TOL && rel(firm, firmWant) <= TOL && rel(firm, firmWhole) > 0.05,
                f(firm) + " struck against " + f(planned) + " planned, " + f(firmWant) + " at the stations' fill " + f(staffed) + ", " + f(firmWhole) + " at full staff");
        check("(m) the plants' capital and repairs are let in at the share the need is of that firm kW: the year's peak hour of the struck draw and USEFUL_RESERVE over it",
                rel(u.getUsefulShare(), need / firmWant) <= TOL && rel(u.getUsefulShare(), need / firmWhole) > 0.05,
                f(u.getUsefulShare()) + " against " + f(need / firmWant) + " (at full staff " + f(need / firmWhole) + ")");
        check("(m) ...and the rule bills the homes the share let in alone, the rest left to the plants' owner",
                many != null && rel(u.getTariffPricePerKwh(), manyCos.want()) <= TOL
                        && rel(u.getPlantsCostOfService() - manyCos.payroll() - manyCos.running(), need / firmWant * (many.capital() + many.repairs())) <= TOL,
                f(u.getTariffPricePerKwh()) + " against " + manyCos.says());
        System.out.printf("   (m) the overbuilt city's plants' capital and repairs disallowed: %.1f%% of %s a month (%.1f%% at full staff), its stations at %.3f of their staff%n",
                100 * (1 - u.getUsefulShare()), many == null ? "none" : f(many.capital() + many.repairs()), 100 * (1 - Math.min(1, need / firmWhole)), staffed);
        double vollKwh = PowerDispatch.VOLL_A_KWH;
        double draw = new UtilitiesHandler().getFoundingGridKw() + coalPlant.getProduction1() / 2;
        UtilitiesHandler under = handler(Map.of(coalPlant, 1L), draw, 0.5 * vollKwh / coalPlant.fuelPerKwh());
        UtilitiesHandler.PlantCosts small = new UtilitiesHandler.PlantCosts(1_000, 100);
        under.setPlantCostSource(() -> small);
        under.setPowerObservationSources(() -> 0, () -> 1);
        under.updateEnergyRatio();
        under.strikePower();
        Cos underCos = costOfService(under, false);
        check("(m) a city standing under its peak and reserve need lets all of the plants' capital and repairs in",
                under.getStruckFirmKw() == 1 && under.getUsefulShare() == 1 && rel(under.getTariffPricePerKwh(), underCos.want()) <= TOL
                        && rel(under.getPlantsCostOfService() - underCos.payroll() - underCos.running(), 1_100) <= TOL,
                "share " + f(under.getUsefulShare()) + ", " + f(under.getTariffPricePerKwh()) + " against " + underCos.says());

        // (n) a plant starts, then stops, running between the strike and the month's redispatch (REV-PW8's delta, P1-1): the rule, its
        // running, the kWh and the wires stay the struck dispatch's, the plants' capital struck with it
        UtilitiesHandler turn = handler(Map.of(), draw, 0.5 * vollKwh / coalPlant.fuelPerKwh());
        UtilitiesHandler.PlantCosts heldCosts = new UtilitiesHandler.PlantCosts(1_000, 100);
        turn.setPlantCostSource(() -> heldCosts);
        turn.setPowerObservationSources(() -> 0, () -> coalPlant.getProduction1());
        turn.strikePower();
        turn.setPlants(Map.of(coalPlant, 1L));
        turn.updateEnergyRatio();
        UtilitiesHandler.Book before = turn.getStruckBook();
        PowerDispatch.Row started = null;
        for (PowerDispatch.Row r : turn.getLatestRows()) if (r.fuel == Good.THERMAL_COAL) started = r;
        double struckKwh = before.servedKwh * (1 - PowerDispatch.GRID_LOSSES), redispatchedKwh = turn.getLatestMonth().servedKwh * (1 - PowerDispatch.GRID_LOSSES);
        Cos startStruck = costOfService(turn, false), startRe = costOfService(turn, true);
        check("(n) premise: a plant starts: the struck dispatch ran none past the founding grid and left load short, the redispatch runs the coal plant and serves more,"
                        + " its running pricing the month apart",
                rows(before, coalPlant).othersRan == 0 && started != null && started.kwh > 0 && redispatchedKwh > struckKwh && rel(startRe.want(), startStruck.want()) > TOL,
                f(struckKwh) + " kWh delivered struck, " + f(redispatchedKwh) + " redispatched; " + startRe.says() + " against " + startStruck.says());
        check("(n) ...and the rule is the struck dispatch's: no plant's running, the plants' capital struck with it, over its own kWh: not the redispatch's coal plant",
                turn.getPlantsRunning() == 0 && turn.getStruckPlantCosts() == heldCosts && turn.getDeliveredKwh() == struckKwh && rel(turn.getTariffPricePerKwh(), startStruck.want()) <= TOL,
                f(turn.getTariffPricePerKwh()) + " against " + startStruck.says() + ", " + f(turn.getDeliveredKwh()) + " kWh against " + f(struckKwh));
        turn.strikePower();
        turn.setPlants(Map.of());
        turn.updateEnergyRatio();
        UtilitiesHandler.Book ran = turn.getStruckBook();
        RowRecordPair c = rows(ran, coalPlant);
        double ranKwh = ran.servedKwh * (1 - PowerDispatch.GRID_LOSSES), stoppedKwh = turn.getLatestMonth().servedKwh * (1 - PowerDispatch.GRID_LOSSES);
        boolean stopped = true;
        for (PowerDispatch.Row r : turn.getLatestRows()) stopped &= r.fuel != Good.THERMAL_COAL;
        Cos stopStruck = costOfService(turn, false), stopRe = costOfService(turn, true);
        check("(n) premise: the plant stops: the struck dispatch ran the coal plant, the redispatch has none past the founding grid and serves less, pricing apart",
                c.plant != null && c.plant.kwh() > 0 && stopped && stoppedKwh < ranKwh && rel(stopRe.want(), stopStruck.want()) > TOL,
                f(ranKwh) + " kWh delivered struck, " + f(stoppedKwh) + " redispatched");
        check("(n) ...and the rule is still the struck dispatch's: the coal plant's kWh at its offer in it, at its kWh, not the redispatch's",
                c.plant != null && rel(turn.getPlantsRunning(), c.plant.kwh() * c.plant.marginal()) <= TOL && turn.getDeliveredKwh() == ranKwh
                        && rel(turn.getTariffPricePerKwh(), stopStruck.want()) <= TOL,
                f(turn.getTariffPricePerKwh()) + " against " + stopStruck.says() + ", " + f(turn.getDeliveredKwh()) + " kWh against " + f(ranKwh));
        // ...and the struck month crosses a save: the power state through Gson, as DataSave writes it, restored on a fresh handler
        com.google.gson.Gson gson = new com.google.gson.Gson();
        UtilitiesHandler reloaded = new UtilitiesHandler();
        reloaded.restorePowerState(gson.fromJson(gson.toJson(turn.toPowerState()), UtilitiesHandler.PowerState.class));
        check("(n) the struck month crosses a save: a fresh handler restored from the power state through Gson reads the same rule, running, plants' capital"
                        + " and firm kW",
                reloaded.getPlantsRunning() == turn.getPlantsRunning() && heldCosts.equals(reloaded.getStruckPlantCosts()) && coalPlant.getName().equals(reloaded.getDearestPlant())
                        && reloaded.getTariffPricePerKwh() == turn.getTariffPricePerKwh() && turn.getStruckFirmKw() == coalPlant.getProduction1()
                        && reloaded.getStruckFirmKw() == turn.getStruckFirmKw() && reloaded.getUsefulShare() == turn.getUsefulShare(),
                f(reloaded.getTariffPricePerKwh()) + " against " + f(turn.getTariffPricePerKwh()) + " (" + reloaded.getStruckPlantCosts() + ")");
        sectionEnd();
    }

    /** Small Steam Stations (m) builds past the bare city's one, standing it well past its peak and reserve need. */
    static final long OVERBUILT = 20;

    /** The homes' tariff's rule restated from a struck book (2026-12-09): its plants' payroll, their running, the useful share, their capital and repairs, and the rule. */
    record Cos(double payroll, double running, double useful, double capital, double delivered, double wires, double want) {
        String says() {
            return f(want) + " (payroll " + f(payroll) + ", running " + f(running) + ", capital and repairs " + f(capital) + " at " + f(useful)
                    + ", over " + f(delivered) + " kWh, wires " + f(wires) + ")";
        }
    }

    /**
     * The homes' tariff's rule restated from the book a handler struck (the orchestrator's call, 2026-12-09): the electricity payroll less
     * the wires' posts; what the plants that ran past the founding grid and the works spent on their kWh, each row's kWh at its offer (a
     * station's at its upkeep in city money), read off the struck dispatch's rows, or with `redispatch` off the month's latest rows; the
     * standing plants' capital and repairs struck, at the share the struck draw's peak hour and USEFUL_RESERVE are of the struck
     * dispatch's firm kW (at most all); over the struck kWh delivered; and the struck wires a kWh.
     */
    static Cos costOfService(UtilitiesHandler u, boolean redispatch) {
        UtilitiesHandler.Book book = u.getStruckBook();
        double payroll = Math.max(0, u.getElectricityPayroll() - (book.gridCosts == null ? 0 : book.gridCosts.payroll())), running = 0;
        if (redispatch) {
            for (PowerDispatch.Row r : u.getLatestRows())
                if (r.kwh > 0 && !UtilitiesHandler.WORKS_ROW.equals(r.name) && !UtilitiesHandler.GRID_ROW.equals(r.name))
                    running += r.kwh * (r.kind == PowerDispatch.Kind.HYDRO ? r.upkeepPerKwh * u.exchangeRate() : r.marginal);
        } else if (book.dispatch != null) {
            for (UtilitiesHandler.RowRecord r : book.dispatch.rows())
                if (r.kwh() > 0 && r.id() != UtilitiesHandler.WORKS_ID && r.id() != UtilitiesHandler.GRID_ID)
                    running += r.kwh() * (r.kind() == PowerDispatch.Kind.HYDRO ? r.upkeepPerKwh() * u.exchangeRate() : r.marginal());
        }
        UtilitiesHandler.PlantCosts p = book.plantCosts;
        double draw = book.season > 0 ? book.askedKwh * (1 - PowerDispatch.GRID_LOSSES) / (book.season * PowerDispatch.MONTH_HOURS) : 0;
        double firm = book.dispatch == null ? -1 : book.dispatch.firmKw();
        double useful = p == null || !(firm > 0) ? 1 : Math.min(1, draw * PowerDispatch.PLAN_PEAK_HOUR * (1 + UtilitiesHandler.USEFUL_RESERVE) / firm);
        double capital = p == null ? 0 : p.capital() + p.repairs(), delivered = book.servedKwh * (1 - PowerDispatch.GRID_LOSSES);
        double wires = book.transmissionPrice + book.distributionPrice;
        return new Cos(payroll, running, useful, capital, delivered, wires, delivered > 0 ? (payroll + running + useful * capital) / delivered + wires : 0);
    }

    /** How many plants past the substations a city stands, as the merit order runs them. */
    static long plantsStanding(Game g) {
        long n = 0;
        BuildingManager bm = g.getBuildingManager();
        for (BuildingsTemplate t : bm.getTemplates())
            if (t.getCategory() == BuildingType.ELECTRICITY && !Substations.isSubstation(t)) n += bm.getQuantity(t.getId());
        return n;
    }

    /** The plant's row in a struck book's dispatch, and how many other rows past the founding grid and the works made kWh. */
    record RowRecordPair(UtilitiesHandler.RowRecord plant, int othersRan) {}

    static RowRecordPair rows(UtilitiesHandler.Book b, BuildingsTemplate plant) {
        UtilitiesHandler.RowRecord mine = null;
        int others = 0;
        if (b.dispatch != null) for (UtilitiesHandler.RowRecord r : b.dispatch.rows()) {
            if (r.id() == plant.getId()) mine = r;
            else if (r.kwh() > 0 && r.id() != UtilitiesHandler.WORKS_ID && r.id() != UtilitiesHandler.GRID_ID) others++;
        }
        return new RowRecordPair(mine, others);
    }

    /**
     * A bare handler, PowerDispatchCheck's shape: the founding grid, the plants given, a draw, a fuel at a price a unit (null: the world's),
     * no season, no wires built (the dials' wires); dispatched once.
     */
    static UtilitiesHandler handler(Map<BuildingsTemplate, Long> plants, double draw, Double fuelPrice) {
        UtilitiesHandler h = new UtilitiesHandler();
        h.setWattsConsumption(draw);
        h.setPlants(plants);
        h.setBilledElectricityDraw(draw);
        if (fuelPrice != null) h.setFuelPrice(g -> fuelPrice);
        h.updateEnergyRatio();
        return h;
    }

    static void sec8() {
        section("8. the saving takes the month's own bill (REV-PW8 P1-2)");
        Map<String, Snap> prevByTown = new HashMap<>();
        int months = 0, off = 0, firstBilled = 0, firstOff = 0;
        double worstGap = 0;
        String first = "";
        for (Snap s : snaps) {
            Snap prev = prevByTown.put(s.town, s);
            months++;
            double moved = s.savingAfter - s.savingBefore, want = s.disposable + s.food - s.spending;
            double gap = Math.abs(moved - want) / Math.max(1, Math.max(Math.abs(s.disposable), Math.abs(s.spending)));
            worstGap = Math.max(worstGap, gap);
            if (gap > TOL && off++ == 0) first = s.town + " m" + s.month + ": moved " + f(moved) + " against " + f(want) + " (power " + f(s.power) + ")";
            if (s.power > 0 && (prev == null || !(prev.power > 0))) {
                firstBilled++;
                if (gap > TOL) firstOff++;
            }
        }
        check("premise: the fixtures' first billed months were audited: a month with a power bill after one without", firstBilled >= 1, firstBilled + " towns");
        check("the first billed month's saving moves by the disposable income and the food assistance less the spending, that month's power bill in it",
                firstOff == 0, firstOff + " of " + firstBilled + " off");
        check("every month of every fixture the running saving moves by the disposable income and the food assistance less the spending, the month's power in it",
                off == 0, off + " of " + months + " off, worst " + worstGap + "; first " + first);
        sectionEnd();
    }

    /**
     * The homes' power as a share of the households' spending, %, 1999-2024, LongPlaytest on the laptop: the merge of 0.9.304 before
     * REV-PW8's delta's mends (2840be5a4), whose homes drew 321-365 kWh a month (the control), and at the mends (ca296006e), 212-273.
     */
    static final double[] CONTROL_SHARES = {4.13, 4.51, 5.11, 5.47, 5.06, 5.15, 4.20, 3.49, 3.73, 3.98, 3.56, 3.42, 3.29, 3.21, 3.74, 4.03,
            3.78, 3.37, 3.19, 3.46, 3.27, 3.65, 3.65, 4.24, 3.91, 3.33},
            MENDS_SHARES = {3.15, 3.23, 3.57, 3.73, 3.30, 3.60, 3.10, 2.53, 2.71, 2.81, 2.40, 2.19, 2.11, 2.07, 2.21, 2.20, 1.97, 1.87, 1.83,
            2.04, 2.06, 2.61, 2.62, 3.21, 2.91, 2.53};

    /** A path's modern years' shares, % by year from LongPlaytest.HOMES_POWER_FROM, each times a factor, as fractions by year. */
    static java.util.SortedMap<Integer, Double> years(double[] percents, double factor) {
        TreeMap<Integer, Double> m = new TreeMap<>();
        for (int i = 0; i < percents.length; i++) m.put(LongPlaytest.HOMES_POWER_FROM + i, percents[i] / 100 * factor);
        return m;
    }

    static void sec10() {
        section("10. the playtest's band judges the typical home, and the shortage price is red (the orchestrator's call of 17:30)");
        java.util.SortedMap<Integer, Double> control = years(CONTROL_SHARES, 1), mends = years(MENDS_SHARES, 1);
        int pastHigh = 0;
        for (double s : control.values()) if (s > LongPlaytest.HOMES_POWER_SHARE_HIGH) pastHigh++;
        check("premise: the control's path has whole modern years past the band's 4%, the draw alone (a year-by-year band would be red)",
                control.size() == LongPlaytest.HOMES_POWER_TO - LongPlaytest.HOMES_POWER_FROM + 1 && pastHigh >= 1, pastHigh + " of " + control.size());
        check("the control's path passes the band: its median year inside 1-4%, no year past the highest national share",
                LongPlaytest.homesPowerFindings(control).isEmpty(), "median " + f(LongPlaytest.homesPowerMedian(control.values()))
                        + ", the dearest year " + f(java.util.Collections.max(control.values())) + " against " + f(LongPlaytest.HOMES_POWER_SHARE_CEILING));
        check("the mends' path passes the band", LongPlaytest.homesPowerFindings(mends).isEmpty(),
                "median " + f(LongPlaytest.homesPowerMedian(mends.values())));

        // the shortage price on a bare handler: the coal plant at the world's fuel, the draw past everything the grid can serve, so every
        // half-block is short and clears at VOLL; the shortage price passed through is the struck commerce price a kWh, the tariff the
        // coal plant's offer and the wires
        Game founded = new Game(GameFiles.scratch("homepower-band"));
        PowerPriceCheck.quietly(founded::newGame);
        BuildingsTemplate coalPlant = founded.getBuildingManager().getTemplateByName("Coal Power Plant");
        UtilitiesHandler shortGrid = handler(Map.of(coalPlant, 1L), 2 * (new UtilitiesHandler().getFoundingGridKw() + coalPlant.getProduction1()), null);
        shortGrid.strikePower();
        double shortagePrice = shortGrid.getPricePerWatt() / PowerDispatch.MONTH_HOURS, tariff = shortGrid.getTariffPricePerKwh();
        check("premise: every half-block of the bare handler's struck dispatch is short, and its tariff stands at the coal plant's offer",
                shortGrid.getHalfBlocksShort() == PowerDispatch.HALVES && shortGrid.isTariffAtOffer() && coalPlant.getName().equals(shortGrid.getDearestPlant())
                        && tariff > 0 && shortagePrice > tariff, shortGrid.getHalfBlocksShort() + " short, the shortage price " + f(shortagePrice)
                        + " a kWh against the tariff " + f(tariff));
        java.util.SortedMap<Integer, Double> passedThrough = years(CONTROL_SHARES, shortagePrice / tariff);
        int over = 0;
        boolean medianOut = false;
        for (LongPlaytest.HomesPowerFinding found : LongPlaytest.homesPowerFindings(passedThrough)) {
            if (found.what().equals(LongPlaytest.HOMES_POWER_OVER_CEILING)) over++;
            medianOut |= found.what().equals(LongPlaytest.HOMES_POWER_MEDIAN_OUTSIDE);
        }
        check("the control's years at the shortage price fail the band's median, and some year passes the highest national share",
                medianOut && over >= 1, "median " + f(LongPlaytest.homesPowerMedian(passedThrough.values())) + ", " + over + " of "
                        + passedThrough.size() + " over " + f(LongPlaytest.HOMES_POWER_SHARE_CEILING) + " (the price " + f(shortagePrice / tariff) + " times the tariff)");
        sectionEnd();
    }

    static void sec9() {
        section("9. the national accounts' consumption carries the homes' bill (REV-PW8 P1-3)");
        int months = 0, billedMonths = 0, unbilled = 0, powerOff = 0, cOff = 0, gdpOff = 0, historyOff = 0;
        String first = "";
        for (Snap s : snaps) {
            months++;
            if (s.billed > 0) billedMonths++; else unbilled++;
            boolean bad = false;
            if (rel(s.consumptionPower, s.billed) > TOL) { powerOff++; bad = true; }
            if (rel(s.consumption, s.goods + s.housing + s.billed) > TOL) { cOff++; bad = true; }
            double gdpWant = s.goods + s.housing + s.billed + s.investment + s.government + s.netExports;
            double magnitude = Math.abs(s.consumption) + Math.abs(s.investment) + Math.abs(s.government) + Math.abs(s.netExports);
            if (Math.abs(s.gdp - gdpWant) > TOL * magnitude) { gdpOff++; bad = true; }
            if (!(s.historyLast == s.gdp)) { historyOff++; bad = true; }
            if (bad && first.isEmpty())
                first = s.town + " m" + s.month + ": power " + f(s.consumptionPower) + " billed " + f(s.billed) + ", GDP " + f(s.gdp) + " against " + f(gdpWant) + ", history " + f(s.historyLast);
        }
        check("premise: months that billed the homes' power and months that billed none (a founding month, the lamp twin's)", billedMonths >= LIVE_MONTHS && unbilled >= 1,
                billedMonths + " billed, " + unbilled + " not");
        check("every month the accounts' household power is the month's settled bill (getLastPowerBilled()), nothing in a month that billed none", powerOff == 0,
                powerOff + " of " + months + " off; first " + first);
        check("...and C is the goods, the housing and that bill: GDP's consumption rises by exactly the homes' bill", cOff == 0, cOff + " of " + months + " off");
        check("...and GDP is C + I + G + NX with it, and the history's last month is that GDP", gdpOff == 0 && historyOff == 0,
                gdpOff + " GDP and " + historyOff + " history off of " + months);
        sectionEnd();
    }

    /** Today's customer, kWh a month, the series is set against (RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR over 12). */
    static final double REF_MONTH = RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR / 12;

    /** A home's draw at a year's kWh a month a home, the ratio worked here from the series and today's customer (not RealEstate.drawScale()). */
    static double drawAtYear(Game g, HousingInventory.Key key, double series) {
        BuildingsTemplate t = g.getBuildingManager().getTemplate(key.recipe());
        HousingRecipe recipe = t == null ? null : t.getHousingRecipe();
        if (recipe == null || t.getDwellings() <= 0) return 0;
        RealEstate re = g.getSectors().realEstate();
        double kw = t.powerBought(re.powerActivity(t), re.powerRun(t)) * Math.min(1, series / REF_MONTH);
        for (HousingRecipe.Dwelling d : recipe.mix()) if (d.id().equals(key.dwelling())) return kw * d.costWeight() / recipe.costWeight();
        return 0;
    }

    static void sec11(Town plain) {
        section("11. a home draws the year's power: every home its building's draw times the series over today's customer, nothing stepping at any month,"
                + " a home forecast before it stands at the draw it is billed after (the fold of HDY1's early draw, its law restated on REV-PW8)");
        // The 1930 city: a village founded the 1900 way (BasketYearCheck's), played to January 1930, both harnesses' quiet streams set here.
        java.io.PrintStream nothing = new java.io.PrintStream(java.io.OutputStream.nullOutputStream());
        if (FittingCheck.quiet == null) FittingCheck.quiet = nothing;
        if (BasketYearCheck.quiet == null) BasketYearCheck.quiet = nothing;
        Game v =BasketYearCheck.village("pw8-home-draw-1930", BasketYearCheck.THE_1900_WAY);
        int jan1930 = ArrivalMix.januaryOf(1930);
        long started = System.nanoTime();
        BasketYearCheck.step(v, jan1930 - v.getMonth());
        RealEstate re = v.getSectors().realEstate();
        Consumption c = v.getConsumption();
        Consumption.HomeDrawKnot knot = c.homeDraw().stream().filter(k -> k.year() == 1930).findFirst().orElse(null);
        double series = knot == null ? Double.NaN : knot.kwhYear() / 12;
        double ratio = Math.min(1, series / REF_MONTH);
        double homes = 0;
        Map<String, Double> atYear = new TreeMap<>();
        for (HousingChoice.Lease l : re.housingMarket().leases()) {
            String cell = l.cell();
            int hash = cell.indexOf('#');
            if (hash >= 0) cell = cell.substring(0, hash);
            atYear.merge(cell, l.count() * drawAtYear(v, l.home(), series), Double::sum);
            homes += l.count();
        }
        for (HouseholdBalance.HeldHome h : v.getHouseholdBalance().homesLivedIn()) {
            atYear.merge(h.cell(), h.homes() * drawAtYear(v, h.home(), series), Double::sum);
            homes += h.homes();
        }
        atYear.values().removeIf(x -> !(x > 0));
        check("premise: the city was founded the 1900 way and its month is January 1930, played there", v.foundedUnfitted() && v.getMonth() == jan1930,
                "month " + v.getMonth() + " of " + jan1930 + ", " + (System.nanoTime() - started) / 1_000_000_000 + " s");
        check("premise: households live in homes, and the grid lights some of them", homes > 0 && v.getHomePower().electrifiedShare() > 0,
                f(homes) + " homes, " + f(v.getHomePower().electrifiedShare()) + " lit");
        check("premise: the series has a 1930 knot, read from its source", knot != null && !knot.source().isEmpty(), knot == null ? "none" : knot.toString());
        // (a) the year Real Estate hears is the series'
        check("(a) the year's kWh a month a home is the 1930 knot's kWh a year over 12", rel(re.homeKwhMonth(), series) <= TOL,
                f(re.homeKwhMonth()) + " against " + f(series));
        // (b) every home building draws the one ratio of its own draw, so the homes keep their order: a Large house over a House
        int templates = 0;
        double worstB = 0, worstSeam = 0;
        for (BuildingsTemplate t : v.getBuildingManager().getTemplates()) {
            if (t.getCategory() != BuildingType.RESIDENTIAL || t.getDwellings() <= 0 || t.getElectricityConsumption() <= 0) continue;
            templates++;
            double perDoor = t.getElectricityConsumption() * (double) PowerDispatch.MONTH_HOURS / t.getDwellings();
            double door = t.getElectricityConsumption() * re.drawScale(t) * PowerDispatch.MONTH_HOURS / t.getDwellings();
            worstB = Math.max(worstB, rel(door, perDoor * ratio));
            worstSeam = Math.max(worstSeam, rel(re.powerBought(t), t.powerBought(re.powerActivity(t), re.powerRun(t)) * ratio));
        }
        BuildingsTemplate house = v.getBuildingManager().getTemplateByName("House"), large = v.getBuildingManager().getTemplateByName("Large house");
        BuildingsTemplate tower = v.getBuildingManager().getTemplateByName("Large-home luxury tower");
        check("(b) premise: home buildings, and 1930's series under a tenth of today's customer (" + f(series) + " of " + f(REF_MONTH) + " kWh a month)",
                templates >= 3 && ratio > 0 && ratio < .1 && house != null && large != null && tower != null, templates + " buildings, ratio " + ratio);
        check("(b) a door of each draws its building's kWh a month at full times that one ratio", worstB <= TOL, "worst " + worstB);
        check("(b) ...and Real Estate's draw of each, at its settled activity, is the building's scaled by it", worstSeam <= TOL, "worst " + worstSeam);
        double houseDoor = doorKwh(house) * re.drawScale(house), largeDoor = doorKwh(large) * re.drawScale(large);
        check("(b) ...so a Large house's door draws more than a House's in 1930, as today, by its building's own ratio",
                largeDoor > houseDoor && rel(largeDoor / houseDoor, doorKwh(large) / doorKwh(house)) <= TOL,
                f(largeDoor) + " against " + f(houseDoor) + " kWh a month");
        // (c) the homes the households live in are measured at the year's draw
        double wc = worst(atYear, v.getHomePower().measured());
        double kwhHome = v.getHomePower().measuredKw() * PowerDispatch.MONTH_HOURS / Math.max(1, homes);
        check("(c) each cell's measured kW is its leases' and homes held's at the year's draw, the ratio worked from the series", wc <= TOL && !atYear.isEmpty(),
                "worst " + wc + "; " + f(kwhHome) + " kWh a home a month at full against the series' " + f(series));
        // (d) the carry's power, the bill a new home's tenant pays with it, is the year's
        double tariff = v.getHomePower().rateCase().tariff();
        double carryPower = v.getEconomyManager().housingCarryParts(house).power();
        check("(d) a House's carry counts its power at the year's draw at the homes' tariff", tariff > 0 && rel(carryPower, doorKwh(house) * ratio * house.getDwellings() * tariff) <= TOL,
                f(carryPower) + " a month at " + f(tariff) + " a kWh");
        double power = v.getHouseholds().getPower(), spending = v.getHouseholds().getSpending();
        System.out.println("    the 1930 city's homes' power this month: " + f(power) + ", " + f(spending > 0 ? 100 * power / spending : Double.NaN)
                + "% of the households' spending");
        // (e) the ratio is the year's, the building's own nowhere in it: at 1960's series a Studio, a Low-Rise and a House draw one share
        Consumption.HomeDrawKnot k1960 = c.homeDraw().stream().filter(k -> k.year() == 1960).findFirst().orElse(null);
        RealEstate bare = new RealEstate();
        double s1960 = k1960 == null ? Double.NaN : k1960.kwhYear() / 12;
        bare.setHomeDrawSeries(m -> s1960, () -> 0);
        BuildingsTemplate studio = v.getBuildingManager().getTemplateByName("Studio Apartments"), low = v.getBuildingManager().getTemplateByName("Low-Rise Apartments");
        check("(e) at 1960's series a Studio's, a Low-Rise's and a House's doors draw the one share of their own, the series over today's customer",
                studio != null && low != null && rel(bare.drawScale(studio), s1960 / REF_MONTH) <= TOL && bare.drawScale(low) == bare.drawScale(studio)
                        && bare.drawScale(house) == bare.drawScale(studio),
                "Studio " + (studio == null ? "none" : bare.drawScale(studio)) + ", Low-Rise " + (low == null ? "none" : bare.drawScale(low)) + ", House " + bare.drawScale(house));
        // (f) the series' ends: the first knot's figure before it; the last knot at or over today's customer, a finite figure the month before its January, none from it
        Consumption.HomeDrawKnot first = c.homeDraw().get(0), last = c.homeDraw().get(c.homeDraw().size() - 1);
        int lastJan = ArrivalMix.januaryOf(last.year());
        check("(f) before the first knot (" + first.year() + ") a 1900 home draws its figure, carried back flat", c.homeKwhAt(1) == first.kwhYear() / 12
                && c.homeKwhAt(ArrivalMix.januaryOf(first.year()) - 1) == first.kwhYear() / 12, f(c.homeKwhAt(1)) + " kWh a month in January 1900");
        check("(f) the series runs until it reaches today's customer: its last knot (" + last.year() + ", " + last.source() + ") is at or over "
                        + f(RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR) + " kWh a year, and every knot before it under",
                last.kwhYear() >= RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR
                        && c.homeDraw().stream().limit(c.homeDraw().size() - 1).allMatch(k -> k.kwhYear() < RealEstate.HOME_DRAW_REFERENCE_KWH_YEAR),
                f(last.kwhYear()) + " kWh a year");
        check("(f) the month before " + last.year() + "'s January draws a figure under its knot's, and from that January no year scales a home",
                c.homeKwhAt(lastJan - 1) < last.kwhYear() / 12 && c.homeKwhAt(lastJan - 1) > 0 && c.homeKwhAt(lastJan) == Double.POSITIVE_INFINITY
                        && c.homeKwhAt(lastJan + 600) == Double.POSITIVE_INFINITY, f(c.homeKwhAt(lastJan - 1)) + " then " + c.homeKwhAt(lastJan));
        // (g) a city founded the default way: no year, every home its own draw, to the bit
        RealEstate pre = plain.re();
        boolean whole = pre.homeKwhMonth() == Double.POSITIVE_INFINITY;
        int homesPlain = 0;
        for (BuildingsTemplate t : plain.g.getBuildingManager().getTemplates()) {
            if (t.getCategory() != BuildingType.RESIDENTIAL) continue;
            homesPlain++;
            whole &= pre.drawScale(t) == 1 && pre.powerBought(t) == t.powerBought(pre.powerActivity(t), pre.powerRun(t))
                    && pre.plannedPowerBought(t) == t.powerBought(pre.plannedActivity(t));
        }
        check("(g) a city founded the default way hears no year, and every home draws its building's own, settled and planned", whole && homesPlain >= 3, homesPlain + " home buildings");
        sec11Continuity(v, house, large, tower, lastJan);
        sec11Forecast(v, house);
        sectionEnd();
    }

    /** A building's kWh a door a month at full: its kW at PowerDispatch.MONTH_HOURS over its doors. */
    static double doorKwh(BuildingsTemplate t) {
        return t.getElectricityConsumption() * (double) PowerDispatch.MONTH_HOURS / t.getDwellings();
    }

    /**
     * 11 (h): nothing steps. A House, a Large house and the luxury tower, month by month from January 1900 to two years past the last
     * knot, across 1980 (the cap's old end), the crossing of today's customer and the last knot: a door's draw moves by no more than its
     * building's draw times the series' own step over today's customer, and not at all where the series is past it.
     * WHY (REV-PW8 on 30e2a6531): the cap at the average customer ended at 1980's January, and the Large house stepped from 751 kWh a
     * door a month to 2,160, the tower's average from 751 to 1,578; this section asserted only that the series ended there.
     */
    static void sec11Continuity(Game v, BuildingsTemplate house, BuildingsTemplate large, BuildingsTemplate tower, int lastJan) {
        RealEstate re = v.getSectors().realEstate();
        Consumption c = v.getConsumption();
        int jan1980 = ArrivalMix.januaryOf(1980), crossing = -1;
        for (int m = 1; m <= lastJan && crossing < 0; m++) if (re.homeDrawRatioAt(m) == 1) crossing = m;
        check("(h) premise: the ratio reaches 1 before the last knot's January, the series past today's customer there", crossing > jan1980 && crossing < lastJan,
                "month " + crossing + " (" + CityCalendar.monthName(crossing) + " " + CityCalendar.yearOf(crossing) + ") of the last knot's " + lastJan);
        for (BuildingsTemplate t : new BuildingsTemplate[] {house, large, tower}) {
            if (t == null) { check("(h) premise: the template stands in the file", false, "none"); continue; }
            double door = doorKwh(t), worstOver = 0, biggest = 0;
            int worstAt = -1;
            for (int m = 1; m < lastJan + 24; m++) {
                double a = door * re.drawScaleAt(t, m), b = door * re.drawScaleAt(t, m + 1);
                double sa = c.homeKwhAt(m), sb = c.homeKwhAt(m + 1);
                // the series' own step, over today's customer, times the building's draw: none where either month is past the series
                double allowed = Double.isFinite(sa) && Double.isFinite(sb) ? door * Math.abs(sb - sa) / REF_MONTH : 0;
                double over = Math.abs(b - a) - allowed;
                if (over > worstOver) { worstOver = over; worstAt = m; }
                biggest = Math.max(biggest, Math.abs(b - a));
            }
            check("(h) a " + t.getName() + "'s door moves month to month within the series' own step, across 1980, the crossing and the last knot",
                    worstOver <= TOL * door, String.format("its largest month's change %.3f kWh a door; %s", biggest,
                            worstOver <= TOL * door ? "never past it but by rounding, " + worstOver + " kWh" : "past it by " + worstOver + " kWh at month " + worstAt));
            check("(h) ...and a " + t.getName() + "'s door draws the same the month before 1980 and its January, and the month before the last knot and its January",
                    Math.abs(door * re.drawScaleAt(t, jan1980) - door * re.drawScaleAt(t, jan1980 - 1)) <= door * (Math.abs(c.homeKwhAt(jan1980) - c.homeKwhAt(jan1980 - 1)) / REF_MONTH) + TOL * door
                            && re.drawScaleAt(t, lastJan - 1) == 1 && re.drawScaleAt(t, lastJan) == 1,
                    String.format("%.1f then %.1f kWh in 1980; %.1f then %.1f at %d", door * re.drawScaleAt(t, jan1980 - 1), door * re.drawScaleAt(t, jan1980),
                            door * re.drawScaleAt(t, lastJan - 1), door * re.drawScaleAt(t, lastJan), CityCalendar.yearOf(lastJan)));
        }
    }

    /**
     * 11 (i): a home forecast before it stands is the home billed after. A House ordered in the 1930 village: its draw as the grid's
     * forecast proposes it (BuildAdvice.supplyDemand() with it added), as the works' forecast holds it pending (WorksValue.pendingPowerLoad())
     * and as the card says it (BuildCard.Figures.drawWhenOpen()), each at the month it opens, against Real Estate's draw of a House
     * that month, the kW its tenants are billed (HomePower.drawPerHome()), played there.
     * WHY (REV-PW8 on 30e2a6531): a 1900 House entered every forecast at 1 kW and drew 22/720 of it once it stood.
     */
    static void sec11Forecast(Game v, BuildingsTemplate house) {
        RealEstate re = v.getSectors().realEstate();
        BuildingManager bm = v.getBuildingManager();
        int ordered = v.getMonth();
        double nameplate = house.getElectricityConsumption();
        double pendingBefore[] = new double[48];
        for (int k = 1; k < pendingBefore.length; k++) pendingBefore[k] = WorksValue.pendingPowerLoad(v, k);
        long before = bm.getQuantity(house.getId());
        BuildAdvice.Measure power = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        // the card, read before the order as a player reads it, quotes one House at the month the site would open it
        double card = BuildCard.of(v, house, power).drawWhenOpen();
        double cardOpens = Math.ceil(v.quoteBuild(house, 1).months - 1e-9);
        BasketYearCheck.quietly(() -> v.buildStack(house, 1, false));
        double opens = Math.ceil(bm.siteUnitMonths(house, 1, v.getBuildingOutputAtEveryPost()) - 1e-9);
        int k = (int) opens;
        check("premise (i): a House is ordered in the 1930 village, its site opens it inside four years, the month its card quoted", k >= 1 && k < pendingBefore.length && cardOpens == k,
                k + " months, the card's " + cardOpens);
        if (!(k >= 1 && k < pendingBefore.length)) return;
        double pending = WorksValue.pendingPowerLoad(v, k) - pendingBefore[k];
        double unit = NewUnit.of(v, house, 1).drawIn(v, k);
        BuildAdvice.Ahead at = new BuildAdvice.Ahead(k, 1, 0);
        double peak = PowerDispatch.PLAN_PEAK_HOUR * at.powerFactor();
        double proposed = (BuildAdvice.supplyDemand(v, power, Map.of(house, 1L), at)[1] - BuildAdvice.supplyDemand(v, power, Map.of(), at)[1]) / peak;
        BasketYearCheck.step(v, k);
        String dwelling = house.getHousingRecipe() == null || house.getHousingRecipe().mix().isEmpty() ? null : house.getHousingRecipe().mix().get(0).id();
        double billed = HomePower.drawPerHome(house, dwelling, re.powerBought(house));
        check("premise (i): played to the month it opens, a House more stands, and its tenants are billed under a tenth of its nameplate",
                v.getMonth() == ordered + k && bm.getQuantity(house.getId()) > before && billed > 0 && billed < nameplate / 10,
                "month " + v.getMonth() + " of " + (ordered + k) + ", Houses " + before + " to " + bm.getQuantity(house.getId()) + ", billed "
                        + f(billed) + " of " + f(nameplate) + " kW");
        check("(i) the House forecast pending before it opens, proposed, on its card and as a new unit draws the kW it is billed after: the same kW each time",
                rel(pending, billed) <= TOL && rel(proposed, billed) <= TOL && rel(card, billed) <= TOL && rel(unit, billed) <= TOL,
                String.format("pending %.6f, proposed %.6f, card %.6f, unit %.6f; billed %.6f kW (nameplate %.0f)", pending, proposed, card, unit, billed, nameplate));
    }

    /** The divisor section 12's reform takes the town's money down by: a hundred, the moneys' own reform's step (MoneyReform). */
    static final double REFORM = 100;

    /** True when the last dispatch ran a fuelled plant past the founding grid at a running cost: what the strike carries into the homes' cost of service. */
    static boolean fuelledRan(UtilitiesHandler u) {
        for (PowerDispatch.Row r : u.getLatestRows())
            if (r.kind == PowerDispatch.Kind.FUELLED && !UtilitiesHandler.GRID_ROW.equals(r.name) && r.kwh > 0 && r.marginal > 0) return true;
        return false;
    }

    static void sec12(Town t) {
        section("12. a reform scales the last dispatch's rows, which the next strike reads (CUR1)");
        UtilitiesHandler u = t.g.getServicesManager().getUtilitiesHandler();
        for (int i = 0; i < LIVE_MONTHS && !fuelledRan(u); i++) step(t);
        boolean ran = fuelledRan(u);
        u.strikePower();
        double running = u.getPlantsRunning(), dearest = u.getDearestOffer(), rule = u.getTariffPricePerKwh();
        check("premise: the last dispatch ran a fuelled plant, whose running cost the strike carries", ran && running > 0 && dearest > 0 && rule > 0,
                "running " + f(running) + ", dearest " + f(dearest) + ", rule " + f(rule));
        boolean reformed = t.g.reformCurrencyForTest(REFORM);
        u.strikePower();
        check("the strike after a reform reads the plants' running cost and the dearest offer in the new unit",
                reformed && rel(u.getPlantsRunning(), running / REFORM) <= TOL && rel(u.getDearestOffer(), dearest / REFORM) <= TOL,
                "running " + f(u.getPlantsRunning()) + " against " + f(running / REFORM) + ", dearest " + f(u.getDearestOffer()) + " against " + f(dearest / REFORM));
        check("...and the homes' cost of service a kWh, on which the rate case is heard", rel(u.getTariffPricePerKwh(), rule / REFORM) <= TOL,
                f(u.getTariffPricePerKwh()) + " against " + f(rule / REFORM));
        sectionEnd();
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        System.out.println("=== HomePowerCheck: the homes pay for their power (PW8) ===");
        Town plain = new Town("plain", false);
        Town dear = new Town("dear", true);
        fixtures(plain, dear);

        Struck cheap = strike(plain), dearOne = strike(dear);
        settle(cheap);
        settle(dearOne);
        sec1(cheap, dearOne);
        dear = null;
        dearOne.town = null;

        // the twins are made and warmed alike, and only then is the lamp set, so the bills are the one thing they differ in
        Town twinA = new Town("grid", false), twinB = new Town("lamp", false), twinC = new Town("half", false);
        twinB.g.getHomeFuel().setLampShare(ON_THE_LAMP);
        twinC.g.getHomeFuel().setLampShare(HALF_ON_THE_LAMP);
        Struck a = strike(twinA), b = strike(twinB), c = strike(twinC);
        settle(a);
        settle(b);
        settle(c);
        twinA = null;
        twinB = null;
        twinC = null;
        a.town = null;
        b.town = null;
        c.town = null;

        sec2(plain);
        sec3(cheap, a, b);
        sec4(a, b, c);
        sec5();
        sec6(plain);
        sec7();
        sec8();
        sec9();
        sec10();
        sec11(plain);
        sec12(plain);
        fails += PowerPriceCheck.fails;
        System.out.println(fails == 0 ? "HomePowerCheck: all ok (" + checks + " checks)" : "HomePowerCheck: " + fails + " FAILED of " + checks);
        System.exit(fails);
    }
}
