package ham.citybuildersim;

import java.util.List;

import static ham.citybuildersim.DenominationCheck.assertTrue;
import static ham.citybuildersim.DenominationCheck.force;
import static ham.citybuildersim.DenominationCheck.quietly;
import static ham.citybuildersim.DenominationCheck.relative;

/** The money shown on bank, housing and schooling panels survives a currency reform. */
final class ReformPanelTwin {

    private ReformPanelTwin() { }

    static void check() {
        DenominationCheck.out.println("\n--- bank, housing and schooling panels after currency reform ---");
        Game plain = city("denom-panels-plain"), reformed = city("denom-panels-reformed");
        for (double unit : new double[] { 1e3, 1e9, Denomination.MAX_UNIT }) {
            while (reformed.getDenomination().getUnit() < unit) {
                boolean done = force(reformed, 1_000);
                assertTrue("panel city reforms by 1,000", done);
                if (!done) return;
            }
            String label = "panel unit " + unit + " ";
            assertTrue(label + "reached", reformed.getDenomination().getUnit() == unit);
            commercialBank(label, plain.getBank(), reformed.getBank(), unit);
            centralBank(label, plain.getCentralBank(), reformed.getCentralBank(), unit);
            housing(label, HousingView.of(plain), HousingView.of(reformed), unit);
            schooling(label, plain, reformed, unit);
        }
    }

    private static Game city(String name) {
        Game game = new Game(GameFiles.scratch(name));
        quietly(game::newGame);
        BuildingManager buildings = game.getBuildingManager();
        int recipe = HousingForms.ALL.getFirst().id();
        buildings.addStack(buildings.getTemplate(recipe), 1, true);
        Bank bank = game.getBank();
        bank.refresh(1, 0, 0, 520, 20, 0);
        double[] loans = new double[Sectors.KEYS.length], interim = new double[loans.length];
        loans[0] = 500;
        interim[0] = 20;
        bank.setSectorLoans(loans, interim);
        bank.sellPaperToCentralBank(12, 10, 0);
        bank.setBondBook(10, 10, 10);
        bank.sellBond(3, 4);
        bank.takeAccountFees(6);
        bank.payRunning(2, 1);
        bank.closeMonth();
        bank.payOwners(5);
        bank.payDividend(1);

        CentralBank central = game.getCentralBank();
        central.advanceToTreasury(10);
        central.buyPaper(5, 5);
        central.startMonth();
        central.closeMonth();
        // A gain after the close leaves a difference between reported income and the struck profit.
        central.sellPaper(2.5, 2);
        // Give M0 an opening discrepancy that is large enough to report in founding money.
        setRecordedMoney(central, "m0AtStart", central.getM0AtStart() - 4 * SectorStatements.NOTICE);

        var realEstate = game.getSectors().realEstate();
        realEstate.statement().upkeepAsAgent = 5;
        // The bills panel reads the filed amounts of a partially paid owner bill.
        var households = game.getHouseholdBalance();
        setRecordedMoney(households, "ownerBilled", 7);
        setRecordedMoney(households, "ownerTaxPaid", 4);
        setRecordedMoney(households, "unpaidTax", 3);
        HomeMarket market = realEstate.homeMarket();
        HomeMarket.Snapshot homes = market.snapshot();
        HomeMarket.Account common = new HomeMarket.Account();
        common.recipe = recipe;
        common.share = .5;
        common.callDue = 2;
        homes.accounts.removeIf(a -> a.recipe == recipe);
        homes.accounts.add(common);
        market.restore(homes);
        Parking.State parking = new Parking.State();
        Parking.PoolState pool = new Parking.PoolState();
        pool.recipe = recipe;
        pool.supply = pool.lettable = 8;
        pool.unserved = 2;
        pool.callDue = 1;
        parking.pools.add(pool);
        realEstate.parking().restore(parking);
        return game;
    }

    private static void setRecordedMoney(Object ledger, String name, double amount) {
        try {
            var field = ledger.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.setDouble(ledger, amount);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(name, e);
        }
    }

    private static void commercialBank(String label, Bank before, Bank after, double unit) {
        for (Bank.Line line : List.of(Bank.Line.PAPER_GAINS, Bank.Line.BOND_GAINS)) {
            money(label + line, before.thisMonth(line), after.thisMonth(line), unit);
            assertTrue(label + line + " appears in both income statements",
                    BankView.showsGains(before, line, 1) && BankView.showsGains(after, line, unit));
        }
        assertTrue(label + "the bond gain or loss appears in both holdings cards",
                BankView.showsMoneyDetail(before.getBondGains(), 1) && BankView.showsMoneyDetail(after.getBondGains(), unit));
        for (Bank.Sheet line : List.of(Bank.Sheet.BUSINESS_LOANS, Bank.Sheet.INTERIM)) {
            var a = BankView.sectorDebts(before, line, false, 1);
            var b = BankView.sectorDebts(after, line, false, unit);
            boolean visible = a.size() == 1 && b.size() == 1 && a.getFirst().sector().equals(b.getFirst().sector());
            assertTrue(label + line + " retains the borrowing sector's row", visible);
            if (visible) money(label + line + " balance", a.getFirst().now(), b.getFirst().now(), unit);
        }
        bankBars(label + "branch fees and costs", before.feesPerBranch(), before.laterBranchCost(),
                after.feesPerBranch(), after.laterBranchCost(), unit);
        bankBars(label + "owner payout", before.getPayoutProfit(), before.getDividendsPaid() + before.getSharesBoughtBack(),
                after.getPayoutProfit(), after.getDividendsPaid() + after.getSharesBoughtBack(), unit);
    }

    private static void bankBars(String label, double a, double b, double reformA, double reformB, double unit) {
        money(label + " first amount", a, reformA, unit);
        money(label + " second amount", b, reformB, unit);
        double plainScale = BankView.moneyBarScale(a, b, 1), reformScale = BankView.moneyBarScale(reformA, reformB, unit);
        relative(label + " first bar proportion", reformA / reformScale, a / plainScale, 1e-9);
        relative(label + " second bar proportion", reformB / reformScale, b / plainScale, 1e-9);
    }

    private static void centralBank(String label, CentralBank before, CentralBank after, double unit) {
        var income = CentralBankStatements.income(before, 0, 1);
        var reformedIncome = CentralBankStatements.income(after, 0, unit);
        residual(label + "central bank income", income.row(CentralBankStatements.I_PROFIT_REST),
                reformedIncome.row(CentralBankStatements.I_PROFIT_REST), unit);
        var sheet = CentralBankStatements.sheet(before, 0, 0, 1);
        var reformedSheet = CentralBankStatements.sheet(after, 0, 0, unit);
        money(label + "central bank sheet assets", sheet.now(CentralBankStatements.S_ASSETS),
                reformedSheet.now(CentralBankStatements.S_ASSETS), unit);
        var a = sheet.row(CentralBankStatements.S_ASSETS_REST);
        var b = reformedSheet.row(CentralBankStatements.S_ASSETS_REST);
        assertTrue(label + "the balanced central bank sheet hides its residual", !a.shown() && !b.shown());
        money(label + "central bank sheet residual threshold", a.showFrom(), b.showFrom(), unit);
        var flows = CentralBankStatements.money(before, 1);
        var reformedFlows = CentralBankStatements.money(after, unit);
        residual(label + "central bank M0", flows.row(CentralBankStatements.M_REST), reformedFlows.row(CentralBankStatements.M_REST), unit);
    }

    private static void residual(String label, SectorStatements.Row before, SectorStatements.Row after, double unit) {
        money(label + " residual amount", before.now(), after.now(), unit);
        assertTrue(label + " residual is shown in both units", before.shown() && after.shown());
    }

    private static void housing(String label, HousingView.View before, HousingView.View after, double unit) {
        money(label + "owners' upkeep billed by Real Estate", before.books().upkeepAsAgent(), after.books().upkeepAsAgent(), unit);
        money(label + "owners' unpaid bills", before.bills().unpaid(), after.bills().unpaid(), unit);
        money(label + "owners' common account dues", before.accountCall(), after.accountCall(), unit);
        money(label + "parking facility arrears", before.parking().callDue(), after.parking().callDue(), unit);
        relative(label + "unchanged count of unserved cars", after.parking().unserved(), before.parking().unserved(), 1e-9);
        var a = HousingPicture.strip(before);
        var b = HousingPicture.strip(after);
        assertTrue(label + "owners' upkeep appears under Real Estate's books",
                hasRow(a.get(3), "billed on as the owners' agent") && hasRow(b.get(3), "billed on as the owners' agent"));
        for (var cells : List.of(a, b)) {
            assertTrue(label + "housing strip highlights unpaid bills, common dues and parking arrears",
                    hot(cells.get(4), "unpaid") && hot(cells.get(5), "owed by owners")
                            && hot(cells.get(5), ", owners ") && hot(cells.get(6), "owed on the facilities"));
        }
        var plainBar = a.get(4).bar();
        var reformBar = b.get(4).bar();
        boolean both = plainBar.size() == 2 && reformBar.size() == 2;
        assertTrue(label + "owner bills bar has paid and unpaid portions", both);
        if (both) relative(label + "unpaid share of bills bar", reformBar.get(1).share(), plainBar.get(1).share(), 1e-9);
    }

    private static boolean hasRow(IndustryPicture.Cell cell, String label) {
        return cell.rows().stream().anyMatch(row -> row.label().equals(label));
    }

    private static boolean hot(IndustryPicture.Cell cell, String label) {
        return cell.rows().stream().anyMatch(row -> row.hot() && row.label().contains(label));
    }

    private static void schooling(String label, Game plain, Game reformed, double unit) {
        var a = plain.getEducation().schoolingLadder(plain.getLabourMarket(), AdultStage.YOUNG);
        var b = reformed.getEducation().schoolingLadder(reformed.getLabourMarket(), AdultStage.YOUNG);
        double scale = a.payScale(1), reformScale = b.payScale(unit);
        var before = a.row(EducationType.UNIVERSITY);
        var after = b.row(EducationType.UNIVERSITY);
        money(label + "university pay after course cost", before.payAfterCourseForBar(), after.payAfterCourseForBar(), unit);
        money(label + "university monthly course cost", before.courseCostForBar(), after.courseCostForBar(), unit);
        relative(label + "schooling ladder pay share", after.payAfterCourseForBar() / reformScale, before.payAfterCourseForBar() / scale, 1e-9);
        relative(label + "schooling ladder course cost share", after.courseCostForBar() / reformScale, before.courseCostForBar() / scale, 1e-9);
    }

    private static void money(String label, double before, double after, double unit) {
        assertTrue(label + " is finite and nonzero", Double.isFinite(before) && Double.isFinite(after) && before != 0 && after != 0);
        relative(label + " in founding money", after * unit, before, 1e-9);
    }
}
