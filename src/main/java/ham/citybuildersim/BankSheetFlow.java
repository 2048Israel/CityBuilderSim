package ham.citybuildersim;

import java.util.List;

/**
 * The commercial bank's statement of financial position as a Sankey (UX22, docs/queue/UX22.md 9; mockup 18): where
 * its money comes from, the bank at its TOTAL ASSETS, the loans at their gross, and what it holds - every band a
 * line of SectorStatements.bankSheet(), read by its id, so the drawer (ui.SankeyPane) adds nothing.
 *
 * <p>WHY. Its books' Picture drew the sheet as two bars, assets against claims, and a bar of totals says neither
 * where the money came from nor where it went. A sheet is a flow read across: what funds it (its liabilities and its
 * equity) into the bank, and the bank out into what it holds. The figures are the statement's own rows, so the
 * picture and the Statement view cannot disagree.
 *
 * <p>THE SHAPE. Column 0, where its money comes from: each liability line and TOTAL EQUITY as one band (its lines
 * can be losses), and the allowance for bad loans as a closing band, outlined and hatched - the gap between what it
 * lent and what the loans are counted at, entered on the left so nothing is drawn negative. Column 1, the bank, at
 * TOTAL ASSETS (= TOTAL LIABILITIES AND EQUITY). Column 2, the loans at their gross: the net from the bank and the
 * allowance in. Column 3, what it holds: the reserves, the paper, the bonds, the desk's shares and any residual
 * straight from the bank, and each kind of loan from the loans. A line at nothing is no band. A line on the wrong
 * side of nothing - a liability below nothing, a hole in its equity - is drawn on the other side, so every node foots;
 * with none such the bank's node is TOTAL ASSETS exactly (SankeyCheck). The memorandum (the deposits it holds for
 * others) is off the sheet and no band.
 *
 * <p>Pure: reads the table handed in and changes nothing.
 */
public final class BankSheetFlow {

    private BankSheetFlow() { }

    /** The bank's node. */
    public static final String BANK = "bank";

    /** The loans' node: the gross row's own id, so the node is that row's figure. */
    public static final String LOANS = SectorStatements.BS_GROSS;

    /** Equity's band: TOTAL EQUITY's row id. */
    public static final String EQUITY = SectorStatements.BS_EQUITY;

    /** A hole in its equity (TOTAL EQUITY below nothing), drawn out of the bank as a closing band. */
    public static final String EQUITY_HOLE = "bs.equityHole";

    /** The allowance's row id: a closing band into the loans. */
    public static final String ALLOWANCE = SectorStatements.sheetId(Bank.Sheet.ALLOWANCE);

    /** The door a tap on a kind of loan opens: the bank's Lending page. */
    public static final String LENDING_DOOR = "lending";

    /** The heads over its four columns. */
    public static final List<String> HEADS = List.of("WHERE IT COMES FROM", "THE BANK", "", "WHAT IT HOLDS");

    /** This month's sheet. */
    public static Sankey of(SectorStatements.Table sheet) { return of(sheet, 1); }

    public static Sankey of(SectorStatements.Table sheet, double moneyUnit) {
        return build(sheet, false, moneyUnit);
    }

    /** ...and a year ago's, off the statement's other column (mockup 18's docked card); empty when the year ago is not known. */
    public static Sankey yearAgo(SectorStatements.Table sheet) { return yearAgo(sheet, 1); }

    public static Sankey yearAgo(SectorStatements.Table sheet, double moneyUnit) {
        return build(sheet, true, moneyUnit);
    }

    private enum Side { NONE, ASSETS, LIABILITIES, EQUITY, MEMO }

    private static Sankey build(SectorStatements.Table sheet, boolean then, double moneyUnit) {
        Sankey.Builder b = Sankey.money(moneyUnit).style(Sankey.Style.PANEL.withHeads(HEADS));
        if (sheet == null || (then && !sheet.thenKnown())) return b.build();
        SectorStatements.Row assets = sheet.row(SectorStatements.BS_ASSETS);
        b.node(BANK, "The bank", 1, "TEXT_LABEL", Sankey.Icon.BANK, null, false,
                "its total assets" + (assets == null ? "" : ", " + Formats.INSTANCE.sum(figure(assets, then))));
        b.node(LOANS, "Loans, gross", 2, "BUSINESS", Sankey.Icon.COIN, LENDING_DOOR, false, "what it lent, before the allowance");
        Side side = Side.NONE;
        boolean inLoans = false;
        double allowance = 0;
        for (SectorStatements.Row r : sheet.rows()) {
            String id = r.id();
            switch (id) {
                case SectorStatements.BS_ASSETS_HEAD -> side = Side.ASSETS;
                case SectorStatements.BS_LOANS_HEAD -> inLoans = true;
                case SectorStatements.BS_GROSS -> inLoans = false;
                case SectorStatements.BS_LIABILITIES_HEAD -> side = Side.LIABILITIES;
                case SectorStatements.BS_EQUITY_HEAD -> side = Side.EQUITY;
                case SectorStatements.BS_MEMO_HEAD -> side = Side.MEMO;
                default -> { }
            }
            double v = figure(r, then);
            if (id.equals(EQUITY)) {
                // TOTAL EQUITY, one band: in from the left, or a hole drawn out of the bank.
                if (v > 0) {
                    b.node(EQUITY, "Its equity", 0, "MONEY_LIGHT", Sankey.Icon.COIN, null, false, equityNote(sheet, then));
                    b.flow(EQUITY, BANK, v);
                } else if (v < 0) {
                    b.node(EQUITY_HOLE, "A hole in its equity", 3, "TEXT_SPENT", Sankey.Icon.NONE, null, true, "what it owes past all it holds");
                    b.closing(BANK, EQUITY_HOLE, -v);
                }
                continue;
            }
            if (r.kind() != SectorStatements.Kind.LINE || !(Double.isFinite(v)) || v == 0) continue;
            if (id.equals(ALLOWANCE)) {
                allowance = -v;
                continue;
            }
            switch (side) {
                case ASSETS -> {
                    if (inLoans) {
                        if (v > 0) {
                            b.node(id, r.label(), 3, loanTone(id), loanIcon(id), LENDING_DOOR, false, null);
                            b.flow(LOANS, id, v);
                        } else {
                            b.node(id, r.label(), 0, "BUSINESS_LIGHT", loanIcon(id), LENDING_DOOR, false, "a loan line below nothing");
                            b.flow(id, LOANS, -v);
                        }
                    } else if (v > 0) {
                        b.node(id, r.label(), 3, heldTone(id), heldIcon(id), null, false, null);
                        b.flow(BANK, id, v);
                    } else {
                        b.node(id, r.label(), 0, "TEXT_SPENT", Sankey.Icon.NONE, null, false, "an asset line below nothing");
                        b.flow(id, BANK, -v);
                    }
                }
                case LIABILITIES -> {
                    if (v > 0) {
                        b.node(id, r.label(), 0, fundingTone(id), fundingIcon(id), null, false, null);
                        b.flow(id, BANK, v);
                    } else {
                        b.node(id, r.label(), 3, "TEXT_SPENT", Sankey.Icon.NONE, null, false, "a liability line below nothing");
                        b.flow(BANK, id, -v);
                    }
                }
                default -> { }
            }
        }
        // The allowance: the gap between what it lent and what the loans are counted at, a closing band into the loans.
        if (allowance > 0) {
            b.node(ALLOWANCE, "Allowance for bad loans", 0, "TEXT_SPENT", Sankey.Icon.NONE, LENDING_DOOR, true, "the loans counted at less than they were lent");
            b.closing(ALLOWANCE, LOANS, allowance);
        }
        // ...and the bank's net loans, what the loans' kinds come to less what came in beside the bank.
        double net = b.out(LOANS) - b.in(LOANS);
        if (net > 0) b.flow(BANK, LOANS, net);
        return b.build();
    }

    /** A row's figure this month or a year ago; NaN for a row with none. */
    private static double figure(SectorStatements.Row r, boolean then) {
        return then ? r.then() : r.now();
    }

    /** Equity's note: what it is made of, its paid-in and what it kept or lost. */
    private static String equityNote(SectorStatements.Table sheet, boolean then) {
        SectorStatements.Row paid = sheet.row(SectorStatements.sheetId(Bank.Sheet.PAID_IN));
        SectorStatements.Row kept = sheet.row(SectorStatements.sheetId(Bank.Sheet.RETAINED));
        if (paid == null || kept == null) return null;
        double k = figure(kept, then);
        return "paid in " + Formats.INSTANCE.sum(figure(paid, then)) + (k < 0 ? ", less " + Formats.INSTANCE.sum(-k) + " lost"
                : ", and " + Formats.INSTANCE.sum(k) + " kept");
    }

    private static boolean is(String id, Bank.Sheet line) {
        return id.equals(SectorStatements.sheetId(line));
    }

    private static String loanTone(String id) {
        if (is(id, Bank.Sheet.FAMILIES) || is(id, Bank.Sheet.MORTGAGES)) return "PEOPLE";
        if (is(id, Bank.Sheet.CARRY)) return "MONEY_DARK";
        return "BUSINESS";
    }

    private static Sankey.Icon loanIcon(String id) {
        if (is(id, Bank.Sheet.FAMILIES) || is(id, Bank.Sheet.MORTGAGES)) return Sankey.Icon.HOUSEHOLDS;
        if (is(id, Bank.Sheet.CARRY)) return Sankey.Icon.GLOBE;
        return Sankey.Icon.WORK;
    }

    private static String heldTone(String id) {
        if (is(id, Bank.Sheet.CITY_PAPER)) return "MONEY";
        if (is(id, Bank.Sheet.RESERVES)) return "MONEY_LIGHT";
        return "BUSINESS_DARK";
    }

    private static Sankey.Icon heldIcon(String id) {
        if (is(id, Bank.Sheet.CITY_PAPER)) return Sankey.Icon.GOVERNMENT;
        if (is(id, Bank.Sheet.RESERVES)) return Sankey.Icon.BANK;
        if (is(id, Bank.Sheet.DESK) || is(id, Bank.Sheet.BONDS)) return Sankey.Icon.WORK;
        return Sankey.Icon.NONE;
    }

    private static String fundingTone(String id) {
        if (is(id, Bank.Sheet.FOREIGN_DEPOSITS) || is(id, Bank.Sheet.WHOLESALE_ABROAD)) return "MONEY_DARK";
        return "MONEY";
    }

    private static Sankey.Icon fundingIcon(String id) {
        if (is(id, Bank.Sheet.FOREIGN_DEPOSITS) || is(id, Bank.Sheet.WHOLESALE_ABROAD)) return Sankey.Icon.GLOBE;
        if (is(id, Bank.Sheet.WINDOW) || is(id, Bank.Sheet.WINDOW_INTEREST_DUE)) return Sankey.Icon.BANK;
        return Sankey.Icon.HOUSEHOLDS;
    }
}
