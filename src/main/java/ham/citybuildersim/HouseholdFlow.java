package ham.citybuildersim;

import java.util.List;

/**
 * A household's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 13): the wages, the EI of an adult out
 * of work at its table (HF1) and a pension
 * where the household has one, into the tax and the take-home; the take-home into the rent, the shopping basket,
 * the fuel, fares and fees, and the month's left over, a closing band; the fees into their eight parts
 * (HouseholdAccounts.feePartsFor()), so no band is a remainder. And a tier's month, every household of it, from the
 * accounts' rows.
 *
 * <p>WHY. Household money's opened cell was a statement only, and its printed lines did not foot: statementFor()
 * charged the homes' fuel and the parking bays inside the fees and the page printed neither (UX19A's CHECK, $142.4k
 * against $139k). The flow is the statement's picture: every band a figure of statementFor() or feePartsFor(), the
 * left over worked out by Sankey.Builder.close() and nowhere else, and the fees node foots only when its parts come
 * to the fees (SankeyCheck, HouseholdCheck).
 *
 * <p>Tones by kind, never a verdict (ui.Palette's areas): the pay the money blue, the tax the money blue's dark step,
 * the rent the building pink, the basket the people teal, the fees the business violet.
 *
 * <p>Pure: reads the accounts handed in and changes nothing. All figures in the game's thousands.
 */
public final class HouseholdFlow {
    private HouseholdFlow() { }

    /** The nodes' keys. */
    public static final String WAGES = "wages", PENSION = "pension", BENEFITS = "benefits", TAX = "tax",
            TAKE_HOME = "take-home", RENT = "rent", SHOP = "shop", FEES = "fees", LEFT = "left", SHORT = "short",
            CARE = "care", FARES = "fares", FUEL = "fuel", INTEREST = "interest", BANK = "bank", HOME_FUEL = "home fuel",
            PARKING = "parking", POWER = "power", FOOD_AID = "food aid", BOARD = "board", OTHER = "other income",
            INVESTMENTS = "investment income", DEPOSITS = "deposit interest",
            PAYMENTS = "payments", OWNERSHIP = "ownership";
    /** The fee parts' keys, in the order the flow stacks them and the statement prints them. */
    public static final List<String> FEE_PARTS = List.of(FUEL, FARES, CARE, BANK, INTEREST, HOME_FUEL, PARKING, POWER);
    /** The doors the flow's nodes carry: the tax to the city's budget, the rent to the homes (the screen says where each goes). */
    public static final String TAX_DOOR = "Taxes", HOMES_DOOR = "Homes";
    /**
     * Shopping is an estimate. A shortfall says how far the cost exceeds receipts.
     * The actual draw from savings or credit is a separate entry in Every number (REV-HHS1 3).
     */
    static final String SHORT_WORDS = "Cost more than came in";

    /**
     * The take-home node's words when the month cost more than came in: it then carries the short band as well as the take-home, so its figure
     * is the month's cost, and "Take-home" over it said a take-home the household did not have (REV-HHS1 3: the after pictures' $235 in the flow beside a $173 take-home on the tile).
     */
    static final String COST_WORDS = "What the month cost";
    /** The heads over its four columns. */
    public static final List<String> HEADS = List.of("COMES IN", "", "GOES OUT", "THE FEES");

    /** One household of a shape at a tier (the two stages together). */
    public static Sankey of(HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier) {
        return of(hh, families, shape, tier, null);
    }

    /** The chosen stage's paid voucher is a source of its own. EI remains the benefit at the household's table. */
    public static Sankey of(HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier, AdultStage stage) {
        HouseholdAccounts.Statement s = shape.isRetired() ? hh.cellStatement(families, shape, tier)
                : hh.statementFor(families, shape, tier, stage);
        return of(s, shape, tier);
    }

    /** The whole tier, including its own share of the sale and the board paid between households. */
    public static Sankey ofTier(HouseholdAccounts hh, int row) {
        return ofTier(hh, row, 1);
    }

    public static Sankey ofTier(HouseholdAccounts hh, int row, double moneyUnit) {
        return of(hh.tierStatement(row), null, null, moneyUnit);
    }

    /** The complete flow, including for a ledger that budgets against a full basket. */
    public static Sankey of(HouseholdAccounts.Statement s, FamilyStructure shape, PayTier tier) {
        return of(s, shape, tier, 1);
    }

    public static Sankey of(HouseholdAccounts.Statement s, FamilyStructure shape, PayTier tier, double moneyUnit) {
        boolean basket = s.basis() == HouseholdAccounts.Basis.BASKET;
        boolean fixed = basket || s.basis() == HouseholdAccounts.Basis.UNSPLIT;
        Sankey.Builder b = Sankey.money(moneyUnit).style(Sankey.Style.PANEL.withHeads(HEADS));
        b.node(TAKE_HOME, "Take-home", 1, "TEXT_LABEL", Sankey.Icon.HOUSEHOLDS, null, false, "after tax");
        b.node(TAX, "Pay deductions", 1, "MONEY_DARK",
                Sankey.Icon.GOVERNMENT, TAX_DOOR, false, "to the city");
        for (HouseholdAccounts.Receipt r : s.receipts()) {
            boolean wage = r.key().equals(WAGES), food = r.key().equals(FOOD_AID);
            String label = wage && shape != null ? shape.earners() == 1 ? "One wage" : shape.earners() + " wages" : r.label();
            if (s.basis() == HouseholdAccounts.Basis.UNSPLIT && r.key().equals(OTHER)) label = "Net income";
            String note = food ? "paid at the last grocery sale" : wage && tier != null ? tier.getLabel() : null;
            b.node(r.key(), label, 0, wage ? "MONEY" : food ? "PEOPLE" : "MONEY_LIGHT",
                    wage ? Sankey.Icon.WORK : food ? Sankey.Icon.GOVERNMENT : Sankey.Icon.COIN, null, false, note);
            if (wage) b.flow(WAGES, TAX, s.tax());
            b.flow(r.key(), TAKE_HOME, wage ? r.amount() - s.tax() : r.amount());
            if (r.supplement() && r.amount() > 0) b.relabel(TAKE_HOME, "Available", "take-home plus other receipts");
        }
        String shopping = basket ? "The cost of a full basket for this household."
                : shape == null ? "The tier's total purchases, allocated by its share of planned spending."
                : "Estimated at the city's spending per person at the previous sale.";
        b.node(RENT, fixed ? "Fixed bills" : s.boardPaid() > 0 ? "Rent and board" : "Rent", 2, "BUILDING",
                Sankey.Icon.HOUSEHOLDS, fixed ? null : HOMES_DOOR, false, fixed ? "All fixed charges before shopping" : null);
        b.node(SHOP, basket ? "Full basket" : "Shopping", 2, "PEOPLE", Sankey.Icon.GOOD, null, false, shopping);
        b.node(FEES, s.payments() > 0 || s.ownership() > 0 ? "Fees and payments" : "Fees and fuel", 2, "BUSINESS", Sankey.Icon.COIN, null, false, "See Every number for the breakdown.");
        b.flow(TAKE_HOME, RENT, s.rent());
        b.flow(TAKE_HOME, SHOP, s.shopping());
        b.flow(TAKE_HOME, FEES, s.fees());
        b.close(TAKE_HOME,
                new Sankey.Node(SHORT, SHORT_WORDS, 0, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "the month cost more than came in"),
                new Sankey.Node(LEFT, "Left over", 2, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "what the month leaves to put by"));
        if (b.out(SHORT) > 0) b.relabel(TAKE_HOME, COST_WORDS, "including the shortfall");
        HouseholdAccounts.FeeParts f = s.feeParts();
        parts(b, f.fuel(), f.fares(), f.careAndSchool(), f.bankFees(), f.interest(), f.homeFuel(), f.parking(), f.power());
        b.node(PAYMENTS, "Loan charges", 3, "MONEY", Sankey.Icon.COIN, null, false, "Card minimum principal paid and the student instalment billed");
        b.flow(FEES, PAYMENTS, s.payments());
        b.node(OWNERSHIP, "Home ownership", 3, "BUILDING", Sankey.Icon.HOUSEHOLDS, null, false, "Mortgage and other costs of owning a home");
        b.flow(FEES, OWNERSHIP, s.ownership());
        return b.build();
    }

    /**
     * The month (HHS2), from the same bands as the full breakdown. Pass gross pay through the middle and put
     * tax on the uses side. Fees stop there. The closing band uses exactly the same difference, even at a cent.
     */
    public static Sankey month(Sankey detail) {
        Sankey.Builder b = new Sankey.Builder(Sankey.Unit.MONEY, detail.tolerance());
        boolean shortMonth = detail.node(SHORT) != null;
        // A legacy ledger and an outside household supply net cash. Only a gross wage
        // band puts pay deductions on the uses side of the compact flow.
        String basis = detail.out(WAGES) > 0 ? "Pay before tax and other receipts" : "Net income and other receipts";
        b.node(TAKE_HOME, shortMonth ? COST_WORDS : "Comes in", 1, "TEXT_LABEL", Sankey.Icon.HOUSEHOLDS,
                null, false, shortMonth ? basis + " plus the shortfall" : basis);
        for (Sankey.Node n : detail.nodes()) {
            if (n.column() != 0 || n.closing()) continue;
            b.node(n);
            b.flow(n.key(), TAKE_HOME, detail.out(n.key()));
        }
        if (shortMonth) {
            b.node(detail.node(SHORT));
            b.closing(SHORT, TAKE_HOME, detail.out(SHORT));
        }
        b.node(TAX, "Pay deductions", 2, "MONEY_DARK", Sankey.Icon.GOVERNMENT, TAX_DOOR, false, detail.node(TAX).label());
        b.flow(TAKE_HOME, TAX, detail.in(TAX));
        for (String key : List.of(RENT, SHOP, FEES)) {
            b.node(detail.node(key));
            b.flow(TAKE_HOME, key, detail.in(key));
        }
        if (detail.node(LEFT) != null) {
            b.node(LEFT, "Left over", 2, "GOOD", Sankey.Icon.NONE, null, false, "after the month's costs");
            b.flow(TAKE_HOME, LEFT, detail.in(LEFT));
        }
        return b.build();
    }

    private static void parts(Sankey.Builder b, double fuel, double fares, double care, double bank, double interest,
                              double homeFuel, double parking, double power) {
        String[] labels = {"Fuel to work", "Fares", "Care and school fees", "Bank fees", "Interest", "Home fuel", "Parking", "Power"};
        String[] notes = {"the drivers' petrol", "transit's tickets", "the clinic's and the schools' fees", "the bank's account fee",
                "on what the household owes", "the homes' lamp oil and coal", "the bays the household leases",
                "the homes' electricity, to the utility"};
        double[] amounts = {fuel, fares, care, bank, interest, homeFuel, parking, power};
        String[] tones = {"BUSINESS", "BUSINESS_LIGHT", "BUSINESS_DARK", "MONEY_DARK", "MONEY", "BUSINESS_LIGHT", "BUSINESS_DARK", "MONEY_LIGHT"};
        for (int i = 0; i < amounts.length; i++) {
            b.node(FEE_PARTS.get(i), labels[i], 3, tones[i], Sankey.Icon.COIN, null, false, notes[i]);
            b.flow(FEES, FEE_PARTS.get(i), amounts[i]);
        }
    }

    /** The left over as the flow draws it: the closing band's figure, below nothing where the month was short; statementFor()'s left() within a cent. */
    public static double left(Sankey s) {
        if (s.node(LEFT) != null) return s.value(LEFT);
        if (s.node(SHORT) != null) return -s.value(SHORT);
        return 0;
    }
}
