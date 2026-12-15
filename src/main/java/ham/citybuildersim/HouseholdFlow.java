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
            PARKING = "parking", POWER = "power", FOOD_AID = "food aid";
    /** The fee parts' keys, in the order the flow stacks them and the statement prints them. */
    public static final List<String> FEE_PARTS = List.of(FUEL, FARES, CARE, BANK, INTEREST, HOME_FUEL, PARKING, POWER);
    /** The doors the flow's nodes carry: the tax to the city's budget, the rent to the homes (the screen says where each goes). */
    public static final String TAX_DOOR = "Taxes", HOMES_DOOR = "Homes";
    /**
     * The short band's words: short enough to stand whole in the first column's label room at the panel's width (PanelPagesCheck 12). What the
     * band is and no more: the month's costs past what came in (REV-HHS1 3). It said "savings or loans", which the statement cannot know: it is
     * derived from the tier's totals, its shopping a head's share of the city's, and what funded a household is its ledger's, not this band's.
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
        if (shape.isRetired()) tier = PayTier.values()[0];
        HouseholdAccounts.FeeParts f = hh.feePartsFor(shape, tier);
        // The income by kind, statementFor()'s own three (HF1): the wages its earners at work bring, the EI of an
        // out-of-work adult at its table, the pensions; never the income less a wage for every grown-up.
        HouseholdAccounts.IncomeParts in = hh.incomePartsFor(families, shape, tier);
        Sankey.Builder b = Sankey.builder(Sankey.Unit.MONEY).style(Sankey.Style.PANEL.withHeads(HEADS));
        b.node(TAKE_HOME, "Take-home", 1, "TEXT_LABEL", Sankey.Icon.HOUSEHOLDS, null, false, "what is left of the pay after the tax");
        b.node(WAGES, shape.earners() == 1 ? "One wage" : shape.earners() + " wages", 0, "MONEY", Sankey.Icon.WORK, null, false, tier.getLabel());
        b.node(PENSION, "Pension", 0, "MONEY_LIGHT", Sankey.Icon.COIN, null, false, null);
        b.node(BENEFITS, "EI", 0, "MONEY_LIGHT", Sankey.Icon.COIN, null, false, "an adult at the table out of work");
        b.node(TAX, "Tax and contributions", 1, "MONEY_DARK", Sankey.Icon.GOVERNMENT, TAX_DOOR, false, "to the city");
        b.flow(WAGES, TAX, s.tax());
        b.flow(WAGES, TAKE_HOME, in.wages() - s.tax());
        b.flow(PENSION, TAKE_HOME, in.pension());
        b.flow(BENEFITS, TAKE_HOME, in.benefit());
        food(b, s.foodHelp());
        spend(b, s.rent(), s.shopping(), s.fees());
        b.close(TAKE_HOME,
                new Sankey.Node(SHORT, SHORT_WORDS, 0, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "the month cost more than came in"),
                new Sankey.Node(LEFT, "Left over", 2, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "what the month leaves to put by"));
        named(b);
        parts(b, f.fuel(), f.fares(), f.careAndSchool(), f.bankFees(), f.interest(), f.homeFuel(), f.parking(), f.power());
        return b.build();
    }

    /**
     * A tier's month, every household of it, from the accounts' rows (getRowWages() and the rest): the wages, the
     * pensions and the benefits in; the tax and the levies on pay; the rent, the basket, the food vouchers' part of
     * it, and the fees by the same eight parts, the row's own; and what is left, the closing band.
     */
    public static Sankey ofTier(HouseholdAccounts hh, int row) {
        Sankey.Builder b = Sankey.builder(Sankey.Unit.MONEY).style(Sankey.Style.PANEL.withHeads(HEADS));
        double wages = hh.getRowWages(row);
        double levies = hh.getRowTax(row) + hh.getRowContributions(row) + hh.getRowEiPremiums(row) + hh.getRowHealthPremiums(row);
        b.node(TAKE_HOME, "Take-home", 1, "TEXT_LABEL", Sankey.Icon.HOUSEHOLDS, null, false, "every household of the tier");
        b.node(WAGES, "Wages", 0, "MONEY", Sankey.Icon.WORK, null, false, hh.getRowLabel(row));
        b.node(PENSION, "Pensions", 0, "MONEY_LIGHT", Sankey.Icon.COIN, null, false, null);
        b.node(BENEFITS, "EI and grants", 0, "MONEY_LIGHT", Sankey.Icon.COIN, null, false, null);
        b.node(TAX, "Tax and levies on pay", 1, "MONEY_DARK", Sankey.Icon.GOVERNMENT, TAX_DOOR, false, "to the city");
        b.flow(WAGES, TAX, levies);
        b.flow(WAGES, TAKE_HOME, wages - levies);
        b.flow(PENSION, TAKE_HOME, hh.getRowPensions(row));
        b.flow(BENEFITS, TAKE_HOME, hh.getRowBenefits(row));
        food(b, hh.rowFoodHelp(row));
        double care = hh.getRowHealthcare(row) + hh.getRowTuition(row);
        double fees = hh.getRowFuel(row) + hh.getRowFares(row) + care + hh.getRowAccountFees(row) + hh.getRowInterest(row)
                + hh.getRowHomeFuel(row) + hh.getRowParking(row) + hh.getRowPower(row);
        spend(b, hh.getRowRent(row), hh.getRowShopping(row), fees);
        b.close(TAKE_HOME,
                new Sankey.Node(SHORT, SHORT_WORDS, 0, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "the month cost more than came in"),
                new Sankey.Node(LEFT, "Left over", 2, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "what the month leaves to put by"));
        named(b);
        parts(b, hh.getRowFuel(row), hh.getRowFares(row), care, hh.getRowAccountFees(row), hh.getRowInterest(row),
                hh.getRowHomeFuel(row), hh.getRowParking(row), hh.getRowPower(row));
        return b.build();
    }

    /**
     * The month (HHS2), from the same bands as the full breakdown. Pass gross pay through the middle and put
     * tax on the uses side. Fees stop there. The closing band uses exactly the same difference, even at a cent.
     */
    public static Sankey month(Sankey detail) {
        Sankey.Builder b = Sankey.builder(Sankey.Unit.MONEY);
        boolean shortMonth = detail.node(SHORT) != null;
        b.node(TAKE_HOME, shortMonth ? COST_WORDS : "Comes in", 1, "TEXT_LABEL", Sankey.Icon.HOUSEHOLDS,
                null, false, shortMonth ? "including the shortfall" : "before tax, including food help");
        for (String key : List.of(WAGES, PENSION, BENEFITS, FOOD_AID)) {
            b.node(detail.node(key));
            b.flow(key, TAKE_HOME, detail.out(key));
        }
        if (shortMonth) {
            b.node(detail.node(SHORT));
            b.closing(SHORT, TAKE_HOME, detail.out(SHORT));
        }
        b.node(TAX, "Tax", 2, "MONEY_DARK", Sankey.Icon.GOVERNMENT, TAX_DOOR, false, detail.node(TAX).label());
        b.flow(TAKE_HOME, TAX, detail.in(TAX));
        spend(b, detail.in(RENT), detail.in(SHOP), detail.in(FEES));
        b.relabel(SHOP, "Shopping", "estimated for a household at the city's spending per head");
        b.relabel(FEES, "Fees and fuel", "See Every number for the breakdown");
        if (detail.node(LEFT) != null) {
            b.node(LEFT, "Left over", 2, "GOOD", Sankey.Icon.NONE, null, false, "after the month's costs");
            b.flow(TAKE_HOME, LEFT, detail.in(LEFT));
        }
        return b.build();
    }

    private static void food(Sankey.Builder b, double amount) {
        b.node(FOOD_AID, "Food help", 0, "PEOPLE", Sankey.Icon.GOVERNMENT, null, false, "paid at the last grocery sale");
        b.flow(FOOD_AID, TAKE_HOME, amount);
        if (amount > 0) b.relabel(TAKE_HOME, "After tax and help", "take-home and the food voucher");
    }

    /** The take-home renamed for what it carries where the closing band came in short (COST_WORDS): its figure is then the month's cost. */
    private static void named(Sankey.Builder b) {
        if (b.out(SHORT) > 0) b.relabel(TAKE_HOME, COST_WORDS, "the take-home and the short band: what the month cost");
    }

    /** The take-home's three uses. */
    private static void spend(Sankey.Builder b, double rent, double shop, double fees) {
        b.node(RENT, "Rent", 2, "BUILDING", Sankey.Icon.HOUSEHOLDS, HOMES_DOOR, false, "a home's rent, whoever lives in it");
        b.node(SHOP, "The shopping basket", 2, "PEOPLE", Sankey.Icon.GOOD, null, false, null);
        b.node(FEES, "Fuel, fares and fees", 2, "BUSINESS", Sankey.Icon.COIN, null, false, "every part named in the last column");
        b.flow(TAKE_HOME, RENT, rent);
        b.flow(TAKE_HOME, SHOP, shop);
        b.flow(TAKE_HOME, FEES, fees);
    }

    /** The fees' eight parts, in FEE_PARTS' order. */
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
