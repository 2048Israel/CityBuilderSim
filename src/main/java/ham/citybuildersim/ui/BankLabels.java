package ham.citybuildersim.ui;

import ham.citybuildersim.Bank;
import ham.citybuildersim.CentralBank;
import ham.citybuildersim.CentralBankStatements;
import ham.citybuildersim.SectorStatements;
import ham.citybuildersim.SectorStatements.Row;
import ham.citybuildersim.SectorStatements.Table;
import java.util.Map;
import static java.util.Map.entry;

/** Short captions for the two banks' statements. The ledger and its other readers keep the formal account names. */
final class BankLabels {
    private BankLabels() { }

    private static final Map<String, String> NAMES = Map.ofEntries(
            entry(CentralBankStatements.I_INCOME_HEAD, "Interest and gains"),
            entry(CentralBankStatements.I_WINDOW, "Window interest"),
            entry(CentralBankStatements.I_ADVANCES, "Interest on treasury advances"),
            entry(CentralBankStatements.I_COUPONS, "City bond coupons"),
            entry(CentralBankStatements.I_ACCRETED, "Discount accretion less premium amortisation"),
            entry(CentralBankStatements.I_GAINS, "Realised bond gains"),
            entry(CentralBankStatements.I_INCOME, "Total income"),
            entry(CentralBankStatements.I_EXPENSE_HEAD, "Interest expense"),
            entry(CentralBankStatements.I_RESERVES, "Interest on bank reserves"),
            entry(CentralBankStatements.I_EXPENSE, "Total interest expense"),
            entry(CentralBankStatements.I_PROFIT, "NET PROFIT"),
            entry(CentralBankStatements.I_USE_HEAD, "Profit allocation"),
            entry(CentralBankStatements.I_RECOVERED, "Prior losses covered"),
            entry(CentralBankStatements.I_TO_REMIT, "Due to treasury next month"),
            entry(CentralBankStatements.I_CARRIED, "New loss carried forward"),
            entry(CentralBankStatements.I_KEPT, "RETAINED PROFIT"),
            entry(CentralBankStatements.I_MEMO_HEAD, "Outside net profit"),
            entry(CentralBankStatements.I_REMITTED, "Prior profit remitted to treasury"),
            entry(CentralBankStatements.I_LOSS_CARRIED, "Loss carried forward"),
            entry(CentralBankStatements.I_VAULT_INTEREST, "Interest retained in foreign reserves"),
            entry(CentralBankStatements.S_WINDOW, "Bank advances"),
            entry(CentralBankStatements.S_WINDOW_INTEREST_DUE, "Window interest receivable"),
            entry(CentralBankStatements.S_TREASURY, "Treasury advances"),
            entry(CentralBankStatements.S_PAPER, "City bonds at face value"),
            entry(CentralBankStatements.S_PREMIUM, "Unamortised premiums less discounts"),
            entry(CentralBankStatements.S_REDEMPTION, "Bond buybacks receivable"),
            entry(CentralBankStatements.S_VAULT, "Foreign reserves at current rates"),
            entry(CentralBankStatements.S_RESERVES, "Commercial bank reserves"),
            entry(CentralBankStatements.S_EQUITY_LINE, "Net assets"),
            entry(CentralBankStatements.S_MEMO_HEAD, "Additional information"),
            entry(CentralBankStatements.S_DUE, "Due to treasury next month"),
            entry(CentralBankStatements.S_LOSS, "Loss carried forward"),
            entry(CentralBankStatements.S_AT_MARKET, "City bonds at market value"),
            entry(CentralBankStatements.S_MARK, "Unrealised bond gain or loss"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.ADVANCED_TO_BANK), "Bank advances"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.ADVANCED_TO_TREASURY), "Treasury advances"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.RESERVES_INTEREST), "Interest on bank reserves"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.REMITTED), "Prior profit remitted to treasury"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_FROM_BANK), "Bonds bought from commercial bank"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_FROM_HOUSEHOLDS), "Bonds bought from households"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_FROM_WORLD), "Bonds bought abroad"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_AT_ISSUE), "Bond purchases at rollover"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_AT_AUCTION), "Bond purchases at auction"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.DOLLARS_BOUGHT), "Dollar purchases"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.GOLD_MINTED), "Domestic gold purchases"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.REPAID_BY_BANK), "Bank advance repayments"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.WINDOW_INTEREST), "Window interest collected"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.REPAID_BY_TREASURY), "Treasury advance repayments"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.ADVANCES_INTEREST), "Interest on treasury advances"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.SOLD_PAPER), "Bonds sold to commercial bank"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.PAPER_COUPONS), "City bond coupons"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.PAPER_REDEEMED), "Bond principal repaid"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.BOUGHT_BACK), "Treasury bond buybacks"),
            entry(CentralBankStatements.moneyId(CentralBank.Line.GOLD_REDEEMED), "Gold redemptions"),
            entry(CentralBankStatements.M_MADE_HEAD, "MONEY CREATED"),
            entry(CentralBankStatements.M_MADE, "Money created"),
            entry(CentralBankStatements.M_DESTROYED_HEAD, "MONEY RETIRED"),
            entry(CentralBankStatements.M_DESTROYED, "Money retired"),
            entry(CentralBankStatements.M_MOVED, "CHANGE IN M0"),
            entry(CentralBankStatements.M_OPENED, "Opening M0"),
            entry(CentralBankStatements.M_CLOSED, "CLOSING M0"),
            entry(SectorStatements.bankId(Bank.Line.FROM_BUSINESSES), "Business loans"),
            entry(SectorStatements.bankId(Bank.Line.FROM_BONDS), "Corporate bonds"),
            entry(SectorStatements.bankId(Bank.Line.FROM_HOUSEHOLDS), "Household loans"),
            entry(SectorStatements.bankId(Bank.Line.FROM_CITY), "City securities"),
            entry(SectorStatements.bankId(Bank.Line.DISCOUNT), "Earned discount on city securities"),
            entry(SectorStatements.bankId(Bank.Line.FROM_CARRY), "Carry trade"),
            entry(SectorStatements.bankId(Bank.Line.FROM_RESERVES), "Central bank reserves"),
            entry(SectorStatements.bankId(Bank.Line.ACCOUNT_FEES), "Household accounts"),
            entry(SectorStatements.bankId(Bank.Line.LOAN_FEES_PAID), "Business loan fees"),
            entry(SectorStatements.bankId(Bank.Line.LOAN_FEES_OWED), "Household loan fees added to principal"),
            entry(SectorStatements.bankId(Bank.Line.UNDERWRITING), "Corporate bond underwriting"),
            entry(SectorStatements.bankId(Bank.Line.SERVICING), "Loan servicing"),
            entry(SectorStatements.bankId(Bank.Line.WINDOW), "Overnight borrowing"),
            entry(SectorStatements.bankId(Bank.Line.WHOLESALE_ABROAD), "Foreign term borrowing"),
            entry(SectorStatements.bankId(Bank.Line.PASSED_INTEREST), "Interest passed to loan buyers"),
            entry(SectorStatements.bankId(Bank.Line.TRADING), "Trading income"),
            entry(SectorStatements.bankId(Bank.Line.PAPER_GAINS), "City securities gains"),
            entry(SectorStatements.bankId(Bank.Line.BOND_GAINS), "Corporate bond gains"),
            entry(SectorStatements.bankId(Bank.Line.PACKAGE_GAINS), "Gains on loan sales"),
            entry(SectorStatements.B_PROVISIONS, "Loan loss provisions"),
            entry(SectorStatements.B_PAYROLL, "Payroll"),
            entry(SectorStatements.B_UPKEEP, "Branch upkeep"),
            entry(SectorStatements.B_TAX, "Tax on prior month's profit"),
            entry(SectorStatements.B_PROFIT, "NET PROFIT"),
            entry(SectorStatements.B_DIVIDENDS, "Dividends"),
            entry(SectorStatements.B_BUYBACKS, "Buybacks"),
            entry(SectorStatements.B_KEPT, "RETAINED PROFIT"),
            entry(SectorStatements.sheetId(Bank.Sheet.RESERVES), "Central bank reserves"),
            entry(SectorStatements.sheetId(Bank.Sheet.CITY_PAPER), "City securities"),
            entry(SectorStatements.sheetId(Bank.Sheet.BONDS), "Corporate bonds"),
            entry(SectorStatements.sheetId(Bank.Sheet.BUSINESS_LOANS), "Business loans"),
            entry(SectorStatements.sheetId(Bank.Sheet.MORTGAGES), "Insured rental mortgages"),
            entry(SectorStatements.sheetId(Bank.Sheet.FAMILIES), "Household loans"),
            entry(SectorStatements.sheetId(Bank.Sheet.CARRY), "Carry trade loans"),
            entry(SectorStatements.BS_GROSS, "Gross loans and advances"),
            entry(SectorStatements.sheetId(Bank.Sheet.ALLOWANCE), "Less loan loss allowance"),
            entry(SectorStatements.BS_NET, "Net loans and advances"),
            entry(SectorStatements.sheetId(Bank.Sheet.DESK), "Trading shares at carrying value"),
            entry(SectorStatements.sheetId(Bank.Sheet.WINDOW), "Overnight borrowing"),
            entry(SectorStatements.sheetId(Bank.Sheet.WINDOW_INTEREST_DUE), "Window interest payable"),
            entry(SectorStatements.sheetId(Bank.Sheet.WHOLESALE_ABROAD), "Foreign term borrowing"),
            entry(SectorStatements.sheetId(Bank.Sheet.FOREIGN_DEPOSITS), "Foreign deposits"),
            entry(SectorStatements.sheetId(Bank.Sheet.DESK_SHORT), "Shares sold short"),
            entry(SectorStatements.sheetId(Bank.Sheet.UNEARNED_DISCOUNT), "Unearned discount on city securities"),
            entry(SectorStatements.sheetId(Bank.Sheet.PREFERRED), "City preferred shares"),
            entry(SectorStatements.BS_EQUITY_WHOLE, "Equity (older save, no breakdown)"),
            entry(SectorStatements.BS_MEMO_HEAD, "Off-balance-sheet deposits"),
            entry(SectorStatements.sheetId(Bank.Sheet.HOUSEHOLD_DEPOSITS), "Household deposits"),
            entry(SectorStatements.sheetId(Bank.Sheet.SECTOR_DEPOSITS), "Business deposits"));

    static String label(Row row) {
        return NAMES.getOrDefault(row.id(), row.label());
    }

    /** Preserve every column, note, threshold and key, including the rows hidden at zero. */
    static Table display(Table table) {
        return new Table(table.title(), table.rows().stream().map(row -> {
            String name = label(row);
            return name.equals(row.label()) ? row : new Row(row.id(), name, row.kind(), row.now(), row.then(),
                    row.note(), row.showFrom(), row.parts());
        }).toList(), table.thenKnown(), table.notes());
    }
}
