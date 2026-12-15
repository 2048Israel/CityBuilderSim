package ham.citybuildersim;

import static ham.citybuildersim.DenominationCheck.assertTrue;
import static ham.citybuildersim.DenominationCheck.close;
import static ham.citybuildersim.DenominationCheck.force;
import static ham.citybuildersim.DenominationCheck.quietly;

import java.util.List;

/** Payments at currency units that exposed the issue floor and the shortfall tolerances. */
final class ReformPayments {

    private ReformPayments() { }

    static void check() {
        DenominationCheck.out.println("\n--- small payments after a currency reform ---");
        rollover();
        buyback();
        bakery();
    }

    private static Game found(String label) {
        Game city = new Game(GameFiles.scratch(label));
        quietly(city::newGame);
        FittingCheck.holdAll(city);
        return city;
    }

    private static void rollover() {
        Game city = found("denom-rollover-floor");
        quietly(city::toggleNextMonth);   // Capitalises the founding bank so its bid can be limited.
        double face = 20;                 // 20,000 founding units due next month.
        Debt maturing = new ShortTermTBill(face, 1, city.getMonth());
        city.getDebtManager().getDebt().add(maturing);
        city.setCashForTest(2 * face);
        quietly(() -> city.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL));
        assertTrue("low receipts put the founding minimum at the issue floor",
                city.minimumIssueSize() == Game.MINIMUM_ISSUE_FLOOR);

        double unit = 100;
        assertTrue("the low-receipts city reforms 100 to 1", force(city, unit));
        double floor = Game.MINIMUM_ISSUE_FLOOR / unit;
        money("the issue floor divides even with low receipts", city.minimumIssueSize(), floor, unit);
        Rollover.Plan plan = city.rolloverPlan();
        money("the rollover sees the divided maturity", plan.due(), face / unit, unit);
        assertTrue("the divided maturity needs an issue between both floors",
                plan.toRoll() > floor && plan.toRoll() < Game.MINIMUM_ISSUE_FLOOR);
        assertTrue("the small rollover remains in the plan", plan.issues().size() == 1);

        AuctionCheck.roomTo(city, floor / 2);
        DebtQuote belowFloor = city.quoteTBill(plan.toRoll(), Rollover.BILL_MONTHS,
                city.fundingLot("Note"), city.getRolloverCap());
        assertTrue("bids below the divided floor are too small to book",
                belowFloor.isShort() && belowFloor.auction().sold() > 0
                        && belowFloor.auction().sold() < floor && belowFloor.isEmpty());
        AuctionCheck.roomTo(city, face / (2 * unit));
        quietly(city::toggleNextMonth);
        Rollover result = city.getRollover();
        money("the rollover press repays the entire maturity", city.getTreasuryRepaid(), face / unit, unit);
        assertTrue("the maturing bill has left the debt book", !city.getDebtManager().getDebt().contains(maturing));
        List<TimeSkipReport.AutoSale> sales = city.getAutoSalesThisMonth().stream()
                .filter(sale -> sale.by().equals("The rollover")).toList();
        assertTrue("the press books one genuinely short sale above the divided floor", sales.size() == 1
                && sales.get(0).shortSale() && sales.get(0).sold() > floor
                && sales.get(0).sold() < Game.MINIMUM_ISSUE_FLOOR
                && result.getLastIssued() > floor && result.getLastRaised() > 0);
        if (sales.size() != 1) return;
        TimeSkipReport.AutoSale sale = sales.get(0);
        money("the sale's face agrees with the rollover ledger", result.getLastIssued(), sale.sold(), unit);
        money("the sale's cash agrees with the rollover ledger", result.getLastRaised(), sale.raised(), unit);
        money("the rollover's proceeds appear in the treasury bridge", city.getTreasuryRaised(), sale.raised(), unit);
        money("the short sale and cash together fund the divided maturity",
                sale.raised() + sale.fromCash() + result.getLastNetted(), face / unit, unit);
    }

    private static void buyback() {
        Game city = found("denom-buyback-tolerance");
        double face = 1_000;    // 1,000,000 founding units, or 0.000001 at 10^12.
        quietly(() -> city.handleLongBondLogic(face, 5, 1, Auction.Cap.FILL));
        Debt bond = BuybackCheck.unsettledPiece(city.getDebtManager());
        assertTrue("the buyback fixture sells a local five-year bond", bond instanceof LongTermBond);
        if (bond == null) return;
        quietly(city::toggleNextMonth);
        assertTrue("the bond has settled before the buyback", bond.unsettledFace() == 0 && bond.getSettleDue() == 0);
        close("the settled bond still owes its founding face", bond.getOustandingPrincipal(), face, 1e-9);

        double coupon = bond.getMonthlyCoupon();
        double[] foundingSchedule = bond.remainingCashFlows();
        assertTrue("the settled bond has coupon and principal still to pay", coupon > 0 && foundingSchedule.length > 1);
        for (int reform = 0; reform < 4; reform++) {
            assertTrue("the buyback city reforms 1,000 to 1, round " + (reform + 1), force(city, 1_000));
        }
        double unit = 1e12;
        close("the buyback city reaches a 10^12 unit", city.getDenomination().getUnit(), unit, 1e-9);
        double half = face / (2 * unit);
        Buyback.Result quote = city.quoteBuyback(bond, half, Double.NaN);
        assertTrue("buying exactly half the tiny bond has a positive price", quote.paid() > 0);
        city.setCashForTest(2 * quote.paid());
        double before = city.getCash(), bankBefore = city.getBank().getCash();
        Buyback.Result deal = city.buyBack(bond, half, Double.NaN);
        money("the reformed buyback takes precisely half the original face", deal.takenFace(), half, unit);
        money("the buyback pays the quoted price", deal.paid(), quote.paid(), unit);
        money("the treasury cash falls by the buyback price", before - city.getCash(), quote.paid(), unit);
        assertTrue("the bank sold some of the bond and received payment", deal.bankFace() > 0 && deal.bankPaid() > 0);
        money("the bank received its corresponding slice of the price", city.getBank().getCash() - bankBefore, deal.bankPaid(), unit);
        assertTrue("the remaining half stays on the debt book", city.getDebtManager().getDebt().contains(bond));
        money("the remaining principal is precisely half", bond.getOustandingPrincipal(), half, unit);

        double[] remaining = bond.remainingCashFlows();
        assertTrue("the half bought back does not change the payment dates", remaining.length == foundingSchedule.length);
        double worst = 0;
        for (int i = 0; i < Math.min(remaining.length, foundingSchedule.length); i++) {
            worst = Math.max(worst, Math.abs(remaining[i] * unit - foundingSchedule[i] / 2));
        }
        close("every remaining payment is half the founding payment", worst, 0, 1e-9);
        quietly(city::toggleNextMonth);
        money("the following press pays the remaining half coupon", bond.getLastCoupon(), coupon / (2 * unit), unit);
    }

    private static void bakery() {
        Game city = found("denom-bakery-payment");
        BuildingManager buildings = city.getBuildingManager();
        BuildingsTemplate template = buildings.getTemplateByName("Bakery");
        city.setCashForTest(Founding.WEALTHY_CASH);
        quietly(() -> city.buildStack(template, 1, true));
        BuildingsStacks bakery = buildings.getStack(template);
        String driveId = FittingCheck.DRIVE;
        bakery.setUnfitted(driveId, 1);
        Equipment drive = template.getEquipment(driveId);
        double foundingFitting = city.quoteFitting(drive);
        for (int reform = 0; reform < 3; reform++) {
            assertTrue("the Bakery city reforms 1,000 to 1, round " + (reform + 1), force(city, 1_000));
        }
        double unit = 1e9;
        close("the Bakery city reaches a 10^9 unit", city.getDenomination().getUnit(), unit, 1e-9);
        double fitting = city.quoteFitting(drive);
        money("the drive's invoice follows the reform", fitting, foundingFitting / unit, unit);
        assertTrue("the Bakery fitting costs money within the former dust floor", fitting > 0 && fitting < Game.SHORTFALL_DUST);

        var builders = city.getSectors().construction();
        double earned = builders.getFittingThisMonth();
        city.setCashForTest(0);
        MoneyText refused = city.fitForCityWords(template, driveId);
        assertTrue("with zero cash the Fit action reports a priced shortfall", refused != null && refused.hasAmounts());
        assertTrue("the refusal books no fitting or payment", city.getFittings().onSite(template.getId(), driveId) == 0
                && city.getCash() == 0 && builders.getFittingThisMonth() == earned);
        city.setCashForTest(fitting);
        assertTrue("with the full price the Bakery fitting is ordered", city.fitForCityWords(template, driveId) == null
                && city.getFittings().onSite(template.getId(), driveId) == 1);
        money("the fitting pays the builders the full scaled invoice", builders.getFittingThisMonth() - earned, fitting, unit);
        money("the fitting uses the whole cash supplied", city.getCash(), 0, unit);

        double invoice = city.doorPriceOf(template, 1);
        long sites = bakery.getUnderConstruction();
        CashOnlyPayer payer = new CashOnlyPayer(template.getSector());
        assertTrue("with zero cash the construction action refuses a Bakery", invoice > 0 && !city.buildFor(payer, template, 1));
        money("at zero cash the nonzero construction shortfall is the full invoice", payer.shortfall, invoice, unit);
        assertTrue("the zero-cash build leaves the queue and cash intact", bakery.getUnderConstruction() == sites && payer.cash == 0);

        // A Bakery costs more than its fitting. Make the real construction shortfall as small as the fitting's.
        payer.cash = invoice - fitting;
        double cash = payer.cash;
        assertTrue("a construction shortfall within the former dust floor is refused",
                cash > 0 && !city.buildFor(payer, template, 1));
        money("the smaller construction shortfall reaches the lender", payer.shortfall, fitting, unit);
        assertTrue("the smaller shortfall also leaves the queue and cash intact", bakery.getUnderConstruction() == sites && payer.cash == cash);

        payer.cash = invoice;
        assertTrue("paying the full construction invoice books one Bakery", city.buildFor(payer, template, 1)
                && bakery.getUnderConstruction() == sites + 1);
        money("construction takes the full scaled payment", payer.cash, 0, unit);
    }

    /** Compare actual and expected local money at the equivalent precision in founding money. */
    private static void money(String label, double actual, double expected, double unit) {
        close(label, actual * unit, expected * unit, 1e-9);
    }

    /** An investor with no credit line, recording the actual amount the construction action asks to borrow. */
    private static final class CashOnlyPayer implements Investor {
        private final String sector;
        private double cash;
        private double shortfall;

        private CashOnlyPayer(String sector) { this.sector = sector; }

        @Override public String getName() { return sector; }
        @Override public double getCash() { return cash; }
        @Override public void spend(double amount) { cash -= amount; }

        @Override public boolean canBorrow(double amount) {
            shortfall = amount;
            return false;
        }

        @Override public void borrow(double amount, int month) {
            throw new AssertionError("A cash-only investor borrowed " + amount);
        }
    }
}
