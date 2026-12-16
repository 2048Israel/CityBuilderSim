package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The settled detail of Household money (HHS2). The regular save already keeps the
 * payslip totals, positions, plan and grocery sale. Keep the additional entries together,
 * after trading has ended. A load must never feed these transactions back to settlement.
 */
public record HouseholdJournal(Map<String, Activity> cells, List<HouseholdAccounts.FeeParts> rows, City city, Transfers transfers) {
    public HouseholdJournal {
        // Keep the ledger order on disk. The snapshot walk must see the owned map itself.
        cells = new LinkedHashMap<>(cells);
        rows = List.copyOf(rows);
    }

    /** Restrict the caller's view only. Each snapshot owns its backing map. */
    @Override public Map<String, Activity> cells() { return java.util.Collections.unmodifiableMap(cells); }

    Activity activity(String key) { return cells.get(key); }

    /** Flows on the statement plus the amount the bank would still lend at the close. */
    public record Activity(Household.Allocation allocation, double drawn, double borrowed, double repaid,
                           double banked, double unfunded, double studentBorrowed, double evicted,
                           double dividends, double sold, double sentAbroad, double broughtHome,
                           double foreignInterest, double paperIncome, double paperSold,
                           double bondIncome, double bondsSold, double creditRoom) {
        static Activity of(Household c) {
            return new Activity(c.allocation, c.drawn(), c.borrowed(), c.repaid(), c.banked(), c.unfunded(),
                    c.studentBorrowed(), c.evicted(), c.dividends(), c.sold(), c.sentAbroad(), c.broughtHome(),
                    c.foreignInterest(), c.paperIncome(), c.paperSold(), c.bondIncome(), c.bondsSold(),
                    c.creditRoom(c.disposable()));
        }

        Activity scaled(double f) {
            return new Activity(allocation == null ? null : allocation.scaled(f), drawn * f, borrowed * f,
                    repaid * f, banked * f, unfunded * f, studentBorrowed * f, evicted, dividends * f,
                    sold * f, sentAbroad * f, broughtHome * f, foreignInterest * f, paperIncome * f,
                    paperSold * f, bondIncome * f, bondsSold * f, creditRoom * f);
        }

        public boolean cutOff() { return unfunded > 0; }
        public boolean planCapped(Household c, double moneyUnit) {
            return HouseholdBooks.planBelowWant(c, moneyUnit) && unfunded <= HouseholdBooks.HALF_DOLLAR / moneyUnit;
        }
    }

    /** Effective rates on the wages struck, even if policy changes while the player is paused. */
    public record City(double contributionRate, double eiRate, double healthRate, double pensionPerSenior,
                       double foodHelp, double homeFuel, double power, double saved, double savingRate) {
        static City of(HouseholdAccounts hh) {
            double wages = hh.getWages();
            return new City(wages > 0 ? hh.getContributions() / wages : 0,
                    wages > 0 ? hh.getEiPremiums() / wages : 0, wages > 0 ? hh.getHealthPremiums() / wages : 0,
                    hh.getPensionPerSenior(), hh.getFoodAssistance(), hh.getHomeFuel(), hh.getPower(),
                    hh.getNetSaving(), hh.getSavingRate());
        }

        City scaled(double f) {
            return new City(contributionRate, eiRate, healthRate, pensionPerSenior * f,
                    foodHelp * f, homeFuel * f, power * f, saved * f, savingRate);
        }
    }

    /** The trades and transfers shown alongside the city totals, plus households who had to share. */
    public record Transfers(double dividends, double estatePassed, double estateRepaid, double estateWrittenOff,
                        double pricedOutShares) {
        static Transfers of(HouseholdBalance bal, FamilyModel families) {
            return new Transfers(bal.totalDividends(), bal.getEstatePassed(), bal.getEstateRepaid(),
                    bal.getEstateWrittenOff(), families == null ? 0 : families.getPricedOutShares());
        }

        Transfers scaled(double f) {
            return new Transfers(dividends * f, estatePassed * f, estateRepaid * f, estateWrittenOff * f, pricedOutShares);
        }
    }

    HouseholdJournal scaled(double f) {
        Map<String, Activity> entries = new LinkedHashMap<>();
        cells.forEach((key, value) -> entries.put(key, value.scaled(f)));
        return new HouseholdJournal(entries, rows.stream().map(p -> new HouseholdAccounts.FeeParts(
                p.careAndSchool() * f, p.fares() * f, p.fuel() * f, p.interest() * f, p.bankFees() * f,
                p.homeFuel() * f, p.parking() * f, p.power() * f)).toList(), city.scaled(f), transfers.scaled(f));
    }
}
