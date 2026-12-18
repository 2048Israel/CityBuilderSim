package ham.citybuildersim;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * Nine-component CPI coverage, comparable prices, and native saved observations.
 * WHY: closing fleets cannot recover purchases, and a pump/queue unit-value average
 * can move with unchanged prices. Exercise both actual transactions and index math.
 */
public final class CpiCoverageFinding {
    private static final double[] FEES = { 2, 1, .5, .1 }, FEE_SPEND = { 5, 3, 2, 0 };
    private static final Pattern SAVED_AT = Pattern.compile("(\"savedAt\"\\s*:\\s*)[0-9]+");
    private static final Pattern SAVE_PAIR_TOKEN = Pattern.compile("(\"savePairToken\"\\s*:\\s*\")[^\"]+(\")");
    private static int nativeRead;

    private static void check(String label, boolean ok) { CpiReferenceFinding.check(label, ok); }
    private static void close(String label, double actual, double expected) { CpiReferenceFinding.close(label, actual, expected); }
    private static void quietly(Runnable action) { CpiReferenceFinding.quietly(action); }

    private static PriceIndex based(double[] prices, double[] spend) {
        PriceIndex p = new PriceIndex();
        for (int m = 1; m <= PriceIndex.SETTLING_MONTHS; m++) p.takeMonth(prices, spend, FEES, FEE_SPEND, m);
        return p;
    }

    private static void priceMath() {
        CpiReferenceFinding.OUT.println("--- comparable transport prices and fixed reference quantities ---");
        Motoring m = new Motoring();
        close("new cars have no invented price before their first paid sale", m.getNewCarPrice(), 0);
        close("petrol has no invented price before its first paid sale", m.getPetrolPrice(), 0);
        m.notePetrolPrices(10, 2, 2, 4, 28);
        double first = m.getPetrolPrice();
        close("first petrol observation anchors at the actual full bill per litre", first, 28.0 / 12);
        m.notePetrolPrices(2, 10, 2, 4, 44);
        close("different pump/queue mix at unchanged channel prices creates no inflation", m.getPetrolPrice(), first);
        var observed = m.petrolPricesForSave();
        m.notePetrolPrices(0, 0, Double.NaN, Double.NaN, 0);
        check("no petrol trade carries both the comparable price and the last observed quantities", observed.equals(m.petrolPricesForSave()));
        m.notePetrolPrices(2, 10, 4, 4, 48);
        close("a pump-only price shock compares the preceding actual channel quantities", m.getPetrolPrice(), first * 48 / 44);
        Motoring back = new Motoring();
        back.restorePetrolPrices(m.petrolPricesForSave());
        m.notePetrolPrices(5, 5, 8, 8, 80);
        back.notePetrolPrices(5, 5, 8, 8, 80);
        check("petrol observation restore prices the next sale identically", m.petrolPricesForSave().equals(back.petrolPricesForSave()));

        double[] prices = { .30, .12, .9, 2, 0, 12, m.getPetrolPrice(), .003, .2 };
        double[] spend = { 50, 30, 10, 40, 0, 20, 5, 10, 15 };
        PriceIndex index = based(prices, spend);
        double baseline = index.getIndex();
        double[] changedSpending = { 500, 3, 1, 4, 0, 200, 50, 100, 150 };
        index.takeMonth(prices, changedSpending, FEES, FEE_SPEND, PriceIndex.SETTLING_MONTHS + 1);
        close("same prices and changed purchases do not change the fixed basket", index.getIndex(), baseline);
        for (int k : new int[] { PriceIndex.NEW_CARS, PriceIndex.PETROL, PriceIndex.LAMP_OIL, PriceIndex.HOME_COAL }) {
            PriceIndex shock = based(prices, spend);
            double[] dearer = prices.clone();
            dearer[k] *= 1.1;
            shock.takeMonth(dearer, spend, FEES, FEE_SPEND, PriceIndex.SETTLING_MONTHS + 1);
            close("isolated " + PriceIndex.COMPONENT_NAMES[k] + " price shock has its reference basket effect",
                    shock.getIndex() - 1, .1 * spend[k] / 190);
            dearer[k] = 0;
            double before = shock.getIndex();
            double[] noTradeSpend = spend.clone();
            noTradeSpend[k] = 0;
            shock.takeMonth(dearer, noTradeSpend, FEES, FEE_SPEND, PriceIndex.SETTLING_MONTHS + 2);
            close("no-trade " + PriceIndex.COMPONENT_NAMES[k] + " carries its last paid price", shock.getIndex(), before);
        }

        double[] absent = prices.clone(), unspent = spend.clone();
        absent[PriceIndex.NEW_CARS] = absent[PriceIndex.PETROL] = absent[PriceIndex.LAMP_OIL] = absent[PriceIndex.HOME_COAL] = 0;
        unspent[PriceIndex.NEW_CARS] = unspent[PriceIndex.PETROL] = unspent[PriceIndex.LAMP_OIL] = unspent[PriceIndex.HOME_COAL] = 0;
        PriceIndex firstLater = based(absent, unspent);
        firstLater.takeMonth(prices, spend, FEES, FEE_SPEND, PriceIndex.SETTLING_MONTHS + 1);
        check("first transport observation after basing has zero weight until the existing link, without a jump",
                firstLater.getWeight(PriceIndex.NEW_CARS) == 0 && firstLater.getWeight(PriceIndex.PETROL) == 0
                        && firstLater.getWeight(PriceIndex.LAMP_OIL) == 0 && firstLater.getWeight(PriceIndex.HOME_COAL) == 0
                        && firstLater.getIndex() == 1 && Double.isFinite(firstLater.getComponentLevel(PriceIndex.PETROL)));
        int due = PriceIndex.SETTLING_MONTHS + PriceIndex.REBASE_MONTHS;
        for (int month = PriceIndex.SETTLING_MONTHS + 2; month <= due; month++)
            firstLater.takeMonth(prices, spend, FEES, FEE_SPEND, month);
        check("new transport expenditures enter only at the unchanged ten-year link",
                PriceIndex.REBASE_MONTHS == 120 && firstLater.getLinkedMonth() == due
                        && firstLater.getWeight(PriceIndex.NEW_CARS) > 0 && firstLater.getWeight(PriceIndex.PETROL) > 0
                        && firstLater.getWeight(PriceIndex.LAMP_OIL) > 0 && firstLater.getWeight(PriceIndex.HOME_COAL) > 0);
        close("the existing link adds coverage with no level jump", firstLater.getIndex(), 1);

        PriceIndex restored = new PriceIndex();
        restored.restore(index.toSaveArray());
        check("all nine component bases, weights, prices, rings and chained levels cross index save", Arrays.equals(index.toSaveArray(), restored.toSaveArray()));
        double scale = .01;
        double[] scaledPrices = prices.clone(), scaledSpending = spend.clone(), scaledFees = FEES.clone(), scaledFeeSpending = FEE_SPEND.clone();
        for (int k = 0; k < scaledPrices.length; k++) { scaledPrices[k] *= scale; scaledSpending[k] *= scale; }
        for (int j = 0; j < scaledFees.length; j++) { scaledFees[j] *= scale; scaledFeeSpending[j] *= scale; }
        restored.redenominate(scale);
        restored.takeMonth(scaledPrices, scaledSpending, scaledFees, scaledFeeSpending, PriceIndex.SETTLING_MONTHS + 2);
        index.takeMonth(prices, spend, FEES, FEE_SPEND, PriceIndex.SETTLING_MONTHS + 2);
        close("redenomination leaves the complete fixed basket index unchanged", restored.getIndex(), index.getIndex());
        var petrol = m.petrolPricesForSave();
        m.redenominateCpi(scale);
        close("petrol's comparable price has nominal money/litre units", m.getPetrolPrice(), petrol.price() * scale);
        check("redenomination preserves petrol's physical comparison quantities", m.petrolPricesForSave().pumpLitres() == petrol.pumpLitres()
                && m.petrolPricesForSave().queueLitres() == petrol.queueLitres());
        m.restorePetrolPrices(null);
        m.restoreNewTrade(null);
        check("absent fresh observations reset carried prices and flows", m.getPetrolPrice() == 0 && m.getNewCarPrice() == 0 && m.getHouseholdCarsBought() == 0);
    }

    private record Guards(Motoring.NewTrade cars, Motoring.PetrolPrices petrol, double fuel, double litres,
                          double savings, double debt, double fleet, double bank, double cash, double loanFees, List<Double> homeFuel) {}

    private static Guards guards(Game g) {
        Motoring m = g.getMotoring();
        return new Guards(m.newTradeForSave(), m.petrolPricesForSave(), m.getFuelBill(), m.getFuelLitres(),
                g.getHouseholdBalance().totalSavings(), g.getHouseholdBalance().totalDebt(), g.getHouseholdBalance().totalCars(),
                g.getBank().getCash(), g.getCash(), g.getBank().getLoanFeesOwed(), List.of(g.getHomeFuel().getHomes(),
                        g.getHomeFuel().getLitres(), g.getHomeFuel().getTonnes(), g.getHomeFuel().getBill(), g.getHomeFuel().getCost(), g.getHomeFuel().getImported()));
    }

    /** The changed current acquisition inputs, whose existing ledgers/observations must also survive a load. */
    private static List<Double> currentInputs(Game g) {
        double[] p = g.indexPrices(), s = g.indexSpends();
        return List.of(p[PriceIndex.GROCERIES], s[PriceIndex.GROCERIES], p[PriceIndex.RENT], s[PriceIndex.RENT],
                p[PriceIndex.NEW_CARS], s[PriceIndex.NEW_CARS], p[PriceIndex.PETROL], s[PriceIndex.PETROL],
                p[PriceIndex.LAMP_OIL], s[PriceIndex.LAMP_OIL], p[PriceIndex.HOME_COAL], s[PriceIndex.HOME_COAL]);
    }

    private static void readsAndHistory(Game g) {
        Guards before = guards(g);
        double[] savedIndex = g.getPriceIndex().toSaveArray();
        HistorySave recorded = new HistorySave();
        HistorySave first = null;
        boolean refreshed = true;
        for (int i = 0; i < 3; i++) {
            g.indexPrices(); g.indexSpends(); g.indexFees(); g.indexFeeSpends();
            g.getMotoring().newTradeForSave(); g.getMotoring().petrolPricesForSave();
            g.getSectors().realEstate().housingMarket().forecast(g).income(g.getBuildingManager().getTemplateByName("House"), 1);
            // Make the isolated recorded point stale: a same-month no-op must fail this refresh proof.
            if (i > 0) recorded.getCash().set(0, recorded.getCash().get(0) + 1);
            recorded.recordMonth(g);
            if (first == null) first = recorded.snapshot();
            else {
                refreshed &= recorded.getMonth().equals(first.getMonth()) && recorded.seriesByName().equals(first.seriesByName());
                for (String name : first.seriesByName().keySet())
                    refreshed &= Arrays.equals(recorded.aligned(name), first.aligned(name));
            }
        }
        check("same-month records refresh the stale point to every original series value on one unchanged axis",
                refreshed && recorded.getMonth().equals(List.of(g.getMonth())));
        check("getters, housing forecasts and repeated records preserve exact cash, claims, stocks and saved transport observations", before.equals(guards(g)));
        check("getters, forecasts and records never price another month", Arrays.equals(savedIndex, g.getPriceIndex().toSaveArray()));
        HistorySave copied = new HistorySave();
        copied.restoreFrom(recorded);
        for (int k : new int[] { PriceIndex.NEW_CARS, PriceIndex.PETROL, PriceIndex.LAMP_OIL, PriceIndex.HOME_COAL }) {
            double[] levels = recorded.aligned(HistorySave.indexKey(k)), weights = recorded.aligned(HistorySave.weightKey(k));
            check("history records and exports " + PriceIndex.COMPONENT_NAMES[k] + " levels and weights", levels.length == 1 && weights.length == 1
                    && Double.isFinite(levels[0]) && Double.isFinite(weights[0]));
            check("history copies " + PriceIndex.COMPONENT_NAMES[k] + " levels and weights", Arrays.equals(levels, copied.aligned(HistorySave.indexKey(k)))
                    && Arrays.equals(weights, copied.aligned(HistorySave.weightKey(k))));
        }
    }

    /** Two ordinary complete months distinguish the struck and current acquisition books. */
    private static void normalFuelPeriods(Game g) {
        var retail = g.getSectors().retail();
        var rent = g.getSectors().realEstate();
        double previousNet = g.getMotoring().getFuelBill() - retail.getFuelDuty();
        var previousFood = retail.pending().sold.get(Good.GROCERIES);
        var previousRent = rent.pending().sold.get(Good.HOUSING);
        double foodBill = previousFood == null ? 0 : previousFood.atHome;
        double rentBill = previousRent == null ? 0 : previousRent.atHome;
        // The new fixture month has many more actual drivers; no second sale/strike is called.
        for (Household cell : g.getHouseholdBalance().cells()) if (!cell.isEmpty()) cell.cars = 1;
        g.getEconomyManager().getTaxPolicy().setFuelDuty(0);
        quietly(() -> g.simulateMonths(1));
        var struck = retail.statement().sold.get(Good.PETROL);
        var current = retail.pending().sold.get(Good.PETROL);
        double currentNet = g.getMotoring().getFuelBill() - retail.getFuelDuty();
        check("fixture: normal adjacent months have distinct positive actual fuel acquisitions", previousNet > 0 && currentNet > 0
                && Math.abs(currentNet - previousNet) > 1e-8 * Math.max(1, previousNet));
        close("normal struck petrol sales correspond exactly to the preceding full bill minus its duty", struck == null ? 0 : struck.atHome, previousNet);
        close("normal current pending petrol sales correspond exactly to the current full bill minus duty", current == null ? 0 : current.atHome, currentNet);
        var struckFood = retail.statement().sold.get(Good.GROCERIES);
        var struckRent = rent.statement().sold.get(Good.HOUSING);
        close("normal struck food is the preceding acquisition's food bill", struckFood == null ? 0 : struckFood.atHome, foodBill);
        close("normal struck rent is the preceding acquisition's lease bill", struckRent == null ? 0 : struckRent.atHome, rentBill);
        var currentFood = retail.pending().sold.get(Good.GROCERIES);
        var currentRent = rent.pending().sold.get(Good.HOUSING);
        close("normal CPI food covers only the completed current grocery acquisition", g.indexSpends()[PriceIndex.GROCERIES], currentFood == null ? 0 : currentFood.atHome);
        close("normal CPI rent covers the completed current lease acquisition", g.indexSpends()[PriceIndex.RENT], currentRent == null ? 0 : currentRent.atHome);
        close("normal billed rent getter reconciles to the current saved source book", rent.getRentIncomeBilled(), currentRent == null ? 0 : currentRent.atHome);
        check("fixture: the normal varying-fuel month has actual food and lease bills", currentFood != null && currentFood.atHome > 0 && currentRent != null && currentRent.atHome > 0);
        close("normal CPI food price is the completed charged price before the next shelf repricing", g.indexPrices()[PriceIndex.GROCERIES], retail.getChargedPrice());
        double wrongPeriod = retail.statement().salesToHouseholds - currentNet;
        double sameBook = retail.statement().salesToHouseholds - (struck == null ? 0 : struck.atHome);
        check("the normal varying-fuel fixture rejects subtracting current petrol from prior struck retail sales",
                Math.abs(wrongPeriod - sameBook) > 1e-8 * Math.max(1, previousNet));
    }

    /** Preserve every city/history datum except generated write and branch proof; cityId stays exact. */
    private static String nativeText(GameFiles files, boolean history) throws Exception {
        String raw = Files.readString(history ? files.historyFile(10) : files.saveFile(10), StandardCharsets.UTF_8);
        Path snapshots = Path.of("target", "cpi-native-snapshots", Long.toString(ProcessHandle.current().pid()));
        Files.createDirectories(snapshots);
        Path snapshot = snapshots.resolve(String.format("%03d-%s.json", nativeRead++, history ? "history" : "data"));
        Files.writeString(snapshot, raw, StandardCharsets.UTF_8);
        CpiReferenceFinding.OUT.println("native snapshot " + snapshot);
        var pair = SAVE_PAIR_TOKEN.matcher(raw);
        check("native " + (history ? "history" : "save") + " has exactly one pair write metadata field", pair.results().count() == 1);
        JsonObject normalized = JsonParser.parseString(raw).getAsJsonObject();
        normalized.addProperty("savePairToken", "<write>");
        normalized.remove("timelineId");
        normalized.remove("timelineAncestors");
        if (!history) {
            normalized.remove("historyOrigin");
            var matcher = SAVED_AT.matcher(raw);
            check("native save has exactly one wall-clock savedAt metadata field", matcher.results().count() == 1);
            normalized.addProperty("savedAt", 0);
        }
        return normalized.toString();
    }

    /** Raw snapshots above retain the evidence; a failure also names the exact differing root fields. */
    private static boolean sameNative(String label, String expected, String actual) {
        if (expected.equals(actual)) return true;
        JsonObject before = JsonParser.parseString(expected).getAsJsonObject();
        JsonObject after = JsonParser.parseString(actual).getAsJsonObject();
        TreeSet<String> different = new TreeSet<>(before.keySet());
        different.addAll(after.keySet());
        different.removeIf(key -> Objects.equals(before.has(key) ? before.get(key).toString() : null,
                after.has(key) ? after.get(key).toString() : null));
        CpiReferenceFinding.OUT.println(label + " differing native root keys: " + different);
        return false;
    }

    private static void saveNative(Game game, String label) {
        GameFiles.Result[] result = {null};
        quietly(() -> { game.awaitSaves(); result[0] = game.saveGame(10, "CPI coverage"); });
        check(label + " saves a whole native bundle through the game", result[0] != null && result[0].whole());
    }

    /** Bounded read-only evidence for money inputs not represented by the native save's cached totals. */
    private static void cachedInputs(Game g, String label, String role) throws Exception {
        var em = g.getEconomyManager();
        var bm = g.getBuildingManager();
        var pm = g.getPopulationManager();
        var index = g.getPriceIndex();
        Guards beforeObservation = guards(g);
        double[] indexBeforeObservation = index.toSaveArray();
        StringBuilder text = new StringBuilder();
        text.append("month=").append(g.getMonth()).append("\nunit=").append(g.getDenomination().getUnit()).append('\n');
        text.append("em.wages=").append(Arrays.toString(em.getWageRates())).append('\n');
        text.append("em.staffedWages=").append(Arrays.toString(em.getStaffedWagePerType())).append('\n');
        text.append("pm.wages=").append(Arrays.toString(pm.getWagesPerType())).append('\n');
        text.append("pm.totalWages=").append(Arrays.toString(pm.getTotalWagePerType())).append('\n');
        text.append("em.power=").append(em.getPricePerWatt()).append(",").append(em.getIndustryPricePerWatt()).append(",").append(em.getWorksPricePerWatt()).append('\n');
        text.append("em.water=").append(em.getPricePerWaterUnit()).append('\n');
        text.append("bm.material=").append(bm.getConstructionMaterialPrice()).append("\nbm.exchange=").append(bm.getExchangeRate()).append("\nbm.expected=").append(bm.getExpectedLevel()).append('\n');
        text.append("expectations.struck=").append(g.getExpectations().getStruckLevel()).append("\nexpectations.current=").append(g.getExpectations().getExpectedLevel()).append('\n');
        text.append("index.parity=").append(index.getParityLevel()).append('\n');
        for (int k = 0; k < PriceIndex.COMPONENTS; k++)
            text.append("index.relative.").append(k).append('=').append(index.getRelative(k)).append(";level=").append(index.getComponentLevel(k)).append('\n');
        for (String name : new String[] { "House", "Convenience Store", "Coal Power Plant" }) {
            var t = bm.getTemplateByName(name);
            text.append("template.").append(name).append(".cash=").append(t.getCashCost()).append(";upkeep=").append(t.getUpkeep()).append('\n');
            text.append("template.").append(name).append(".power=").append(t.getElectricityConsumption()).append(";water=").append(t.getWaterConsumption()).append(";powerprice=").append(em.getPowerPriceFor(t)).append('\n');
            for (JobType job : JobType.values()) text.append("template.").append(name).append(".jobs.").append(job).append('=').append(t.getJobs(job)).append('\n');
        }
        text.append("guards.before=").append(beforeObservation).append("\nguards.after=").append(guards(g)).append('\n');
        Path folder = Path.of("target", "cpi-native-snapshots", Long.toString(ProcessHandle.current().pid()), "cached-inputs");
        Files.createDirectories(folder);
        Path output = folder.resolve(label.replace(' ', '-') + "-" + role + ".txt");
        Files.writeString(output, text, StandardCharsets.UTF_8);
        CpiReferenceFinding.OUT.println("cached inputs " + output);
        check(label + " " + role + " cached observation preserves exact money/claims/stocks", beforeObservation.equals(guards(g)));
        check(label + " " + role + " cached observation preserves exact saved index state", Arrays.equals(indexBeforeObservation, index.toSaveArray()));
    }

    private static boolean sameTaxPayroll(Game expected, Game actual) {
        var a = expected.getEconomyManager().taxPayrollForSave();
        var b = actual.getEconomyManager().taxPayrollForSave();
        return Double.compare(a.total(), b.total()) == 0 && Arrays.equals(a.staffed(), b.staffed());
    }

    private static void nativeTwins(Game g, GameFiles files, String label) throws Exception {
        saveNative(g, label + " original");
        String data = nativeText(files, false), history = nativeText(files, true);
        cachedInputs(g, label, "original");
        Guards expected = guards(g);
        List<Double> inputs = currentInputs(g);
        Game fresh = new Game(files);
        quietly(() -> fresh.loadGameSave(10));
        cachedInputs(fresh, label, "fresh");
        check(label + " fresh load preserves the exact staffed payroll and total tax bases", sameTaxPayroll(g, fresh));
        check(label + " fresh load preserves exact observed transport flows and money/claim/stock guards", expected.equals(guards(fresh)));
        check(label + " fresh load preserves current food/rent/transport acquisition inputs", inputs.equals(currentInputs(fresh)));
        saveNative(fresh, label + " fresh");
        check(label + " fresh load preserves every native data value", sameNative(label + " fresh data", data, nativeText(files, false)));
        check(label + " fresh load preserves every native history value", sameNative(label + " fresh history", history, nativeText(files, true)));
        Game running = new Game(files);
        quietly(() -> { running.newGame(); running.simulateMonths(2); running.loadGameSave(10); });
        cachedInputs(running, label, "running");
        check(label + " running load preserves the exact staffed payroll and total tax bases", sameTaxPayroll(g, running));
        check(label + " load into a running city replaces its old observations and exact guards", expected.equals(guards(running)));
        check(label + " running load preserves current food/rent/transport acquisition inputs", inputs.equals(currentInputs(running)));
        saveNative(running, label + " running");
        check(label + " running load preserves every native data value", sameNative(label + " running data", data, nativeText(files, false)));
        check(label + " running load preserves every native history value", sameNative(label + " running history", history, nativeText(files, true)));
        cachedInputs(g, label, "original-before-step");
        cachedInputs(fresh, label, "fresh-before-step");
        cachedInputs(running, label, "running-before-step");
        quietly(() -> { g.simulateMonths(1); fresh.simulateMonths(1); running.simulateMonths(1); });
        quietly(() -> { g.awaitSaves(); fresh.awaitSaves(); running.awaitSaves(); });
        check(label + " next-month twins preserve exact transport, cash, claims and stocks", guards(g).equals(guards(fresh)) && guards(g).equals(guards(running)));
        check(label + " next-month twins preserve current food/rent/transport acquisition inputs", currentInputs(g).equals(currentInputs(fresh)) && currentInputs(g).equals(currentInputs(running)));
        saveNative(g, label + " original next month");
        data = nativeText(files, false); history = nativeText(files, true);
        saveNative(fresh, label + " fresh next month");
        String freshNextData = nativeText(files, false), freshNextHistory = nativeText(files, true);
        check(label + " fresh twin next month preserves all native data and history",
                sameNative(label + " fresh next data", data, freshNextData) & sameNative(label + " fresh next history", history, freshNextHistory));
        saveNative(running, label + " running next month");
        String runningNextData = nativeText(files, false), runningNextHistory = nativeText(files, true);
        check(label + " running twin next month preserves all native data and history",
                sameNative(label + " running next data", data, runningNextData) & sameNative(label + " running next history", history, runningNextHistory));
        check(label + " all three actual next-month money audits close", g.getLastMoneyAudit().relative() < 1e-10
                && fresh.getLastMoneyAudit().relative() < 1e-10 && running.getLastMoneyAudit().relative() < 1e-10);
    }

    static int run() throws Exception {
        int before = CpiReferenceFinding.fails;
        CpiReferenceFinding.referenceWeights();
        priceMath();
        var town = CpiReferenceFinding.actualTown();
        Game g = town.game();
        CpiReferenceFinding.actualPurchases(town);
        double carPrice = g.getMotoring().getNewCarPrice();
        for (Household cell : g.getHouseholdBalance().cells()) cell.shutOut = 1;
        quietly(() -> g.getMotoring().month(g));
        check("an actual month with no eligible car buyer carries the last paid price", g.getHouseholdCarsBought() == 0 && g.getMotoring().getNewCarPrice() == carPrice);
        // Resume a normal month after the isolated transaction finding, with buyers caused as in CarCheck.
        for (Household cell : g.getHouseholdBalance().cells()) {
            if (cell.isEmpty()) continue;
            cell.shutOut = 0;
            cell.cars = 0;
            cell.savings = HouseholdBalance.SHARE_CUSHION_MONTHS * Math.max(0, cell.disposable) + 2 * g.getMarkets().get(Good.CARS).importPrice();
        }
        quietly(() -> g.simulateMonths(1));
        check("native fixture saves nonzero actual new-car and petrol observations", g.getHouseholdCarsBought() > 0
                && g.getMotoring().getFuelLitres() > 0 && g.getMotoring().getNewCarPrice() > 0 && g.getMotoring().getPetrolPrice() > 0);
        readsAndHistory(g);
        nativeTwins(g, town.files(), "nominal");
        normalFuelPeriods(g);
        var cars = g.getMotoring().newTradeForSave();
        var petrol = g.getMotoring().petrolPricesForSave();
        double index = g.getPriceIndex().getIndex();
        boolean[] lopped = { false };
        quietly(() -> lopped[0] = g.reformCurrencyForTest(1000));
        check("fixture: native currency reform succeeds", lopped[0]);
        close("actual new-car paid prices scale with the new denomination", g.getMotoring().getNewCarPrice(), cars.price() / 1000);
        close("actual new-car seller expenditure scales with denomination", g.getHouseholdCarSpend(), cars.spend() / 1000);
        close("actual petrol comparable price scales with denomination", g.getMotoring().getPetrolPrice(), petrol.price() / 1000);
        check("actual reform preserves new-car and petrol physical observations", g.getMotoring().newTradeForSave().units() == cars.units()
                && g.getMotoring().petrolPricesForSave().pumpLitres() == petrol.pumpLitres() && g.getMotoring().petrolPricesForSave().queueLitres() == petrol.queueLitres());
        close("actual reform preserves the index level", g.getPriceIndex().getIndex(), index);
        nativeTwins(g, town.files(), "redenominated");
        var homeTown = CpiReferenceFinding.actualTown(Founding.defaults().withUnfitted(true), "cpi-home-native");
        CpiReferenceFinding.actualHomeFuel(homeTown);
        readsAndHistory(homeTown.game());
        nativeTwins(homeTown.game(), homeTown.files(), "historical home fuels");
        double lampLitres = homeTown.game().getHomeFuel().getLitres(), coalTonnes = homeTown.game().getHomeFuel().getTonnes();
        double homeBill = homeTown.game().getHomeFuel().getBill();
        double lampPrice = homeTown.game().getPriceIndex().getComponentPrice(PriceIndex.LAMP_OIL);
        double coalPrice = homeTown.game().getPriceIndex().getComponentPrice(PriceIndex.HOME_COAL);
        boolean[] homeLopped = { false };
        quietly(() -> homeLopped[0] = homeTown.game().reformCurrencyForTest(1000));
        check("historical home-fuel reform succeeds and preserves physical quantities", homeLopped[0]
                && homeTown.game().getHomeFuel().getLitres() == lampLitres && homeTown.game().getHomeFuel().getTonnes() == coalTonnes);
        close("historical home-fuel acquisition money scales with denomination", homeTown.game().getHomeFuel().getBill(), homeBill / 1000);
        close("saved lamp-oil unit prices scale with denomination", homeTown.game().getPriceIndex().getComponentPrice(PriceIndex.LAMP_OIL), lampPrice / 1000);
        close("saved coal unit prices scale with denomination", homeTown.game().getPriceIndex().getComponentPrice(PriceIndex.HOME_COAL), coalPrice / 1000);
        nativeTwins(homeTown.game(), homeTown.files(), "redenominated historical home fuels");
        quietly(g::newGame);
        check("refounding a running city resets its saved transport observations", g.getMotoring().getNewCarPrice() == 0
                && g.getMotoring().getPetrolPrice() == 0 && g.getHouseholdCarSpend() == 0);
        check("a city with no completed food acquisition invents no first paid food price", g.getSectors().retail().getCurrentGrocerySales() == 0
                && g.indexPrices()[PriceIndex.GROCERIES] == 0);
        PriceIndex lastPaidFood = new PriceIndex();
        double paidFood = 1.7 * g.getSectors().retail().getChargedPrice();
        for (int month = 1; month <= PriceIndex.SETTLING_MONTHS; month++) lastPaidFood.takeMonth(paidFood, .12, 60, 40, month);
        g.getPriceIndex().restore(lastPaidFood.toSaveArray());
        close("with no completed food sale the saved last CPI paid price carries", g.indexPrices()[PriceIndex.GROCERIES], paidFood);
        return CpiReferenceFinding.fails - before;
    }

    public static void main(String[] args) throws Exception {
        int failures = run();
        CpiReferenceFinding.OUT.println(failures == 0 ? "All CPI coverage checks passed." : failures + " CPI coverage checks FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}
