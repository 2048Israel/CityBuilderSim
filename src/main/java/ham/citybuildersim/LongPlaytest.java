package ham.citybuildersim;
import java.util.Locale;

import ham.citybuildersim.sectors.HeavyIndustry;
import ham.citybuildersim.sectors.Mining;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A city played for 2,400 months at the gate and 4,000 once a night on main
 * (tools/nightly.sh), the way a person plays.
 *
 * WHY NOT JUST simulateMonths(4000)
 *
 * A single long skip is one input. It exercises the month loop and almost
 * nothing else: the player never intervenes, so the city settles into whatever
 * equilibrium it finds in the first fifty months and then repeats it. Every bug
 * that lives in the interaction between DECIDING and SIMULATING - the ones that
 * need something to be built, taxed, borrowed against, saved or reloaded partway
 * through - is invisible to it.
 *
 * So this alternates. Short hands-on stretches where an advisor looks at the
 * city and does something about it, long skips where it just runs, policy
 * changes, borrowing, land purchases, demolitions, and save/reload round trips
 * partway through. Roughly the shape of a real session, repeated about once
 * every thirty months.
 *
 * WHAT IT IS LOOKING FOR
 *
 * Not "did it finish". A simulation that runs forever while quietly printing
 * nonsense is worse than one that throws. Every month is audited against a list
 * of things that must be true of any city in any state (below), and every
 * reload is checked against the game it came from to the cent. Findings are
 * deduplicated and reported with the month they first appeared, because a
 * problem that starts at month 900 and a problem that starts at month 3 are
 * different problems.
 */
public class LongPlaytest {

    /** Where the report goes. The game's own console output is discarded. */
    static PrintStream out;

    /** The run's length: 2,400 months at the gate, 4,000 nightly (GT1, 2026-11-02: what 2026-11-01 found showed between months 1,100 and 1,800), or -Dplaytest.months=N for a look at one mechanic (a trace of its own, not the baseline). */
    static final int TARGET_MONTHS = Integer.getInteger("playtest.months", 2400);

    /** The month-cost benchmark's first month (SSP1; Jerus 2026-12-09, "a slower game is not allowed"): the model's CPU is timed from here to BENCH_TO, the same months of this city at every gate and every nightly, and printed as MONTH_COST_LINE for the gate's record (docs/contract.md). */
    static final int BENCH_FROM = 2000;

    /** The benchmark's last month: the gate's last (TARGET_MONTHS at the gate), so a gate's 2,400 months and a nightly's 4,000 time the same 400. */
    static final int BENCH_TO = 2400;

    /** The line's opening words, which ship.sh finds in this harness's log: the figure follows them, ms of the model thread's CPU a month. */
    static final String MONTH_COST_LINE = "MONTH COST ";

    /** The benchmark's model CPU and wall, in nanoseconds, and the months they cover (run()). */
    static long benchCpu, benchWall;
    static int benchMonths;

    /** The industrial city's students' grant, a share of the course's tuition: half, under TaxPolicy's TUITION_SHARE ceiling. */
    static final double INDUSTRIAL_TUITION_GRANT = 0.5;

    /* ===================================================================
       FINDINGS

       Deduplicated by message. A broken invariant usually breaks every month
       after it first breaks, and four thousand identical lines hide the second
       problem underneath the first.
       =================================================================== */

    static final Map<String, Finding> findings = new LinkedHashMap<>();

    static final class Finding {
        int count;
        int firstMonth;
        int lastMonth;
        String worst;
        double worstSize = Double.NEGATIVE_INFINITY;
        int worstMonth;
    }

    /* -------------------------------------------------------------------
       `worst` MEANT `first`, AND THE PRINTOUT SAID SO (2026-09-09).

       The field was called worst and only ever assigned once - on the month a
       finding was first seen - so a fault that started as a rounding wobble and
       grew into a catastrophe was reported at its mildest. The summary line
       hedged it as "first seen as", which is honest about the value and hides
       how little it tells you: a finding raised 92 times has 92 magnitudes and
       this kept the least useful one.

       It cost real time the day it was found. A household-with-no-home finding
       reported "1 households nowhere" - the format string rounded to the
       integer as well - and deciding whether that was a housing famine or the
       fractional-people-versus-integer-homes noise the flag's own comment
       allows for needed the actual number and the actual peak. It was 1.236,
       and it never got worse.

       flag() now takes the SIZE of the fault, so the worst month is the one
       reported and the first month is kept separately. The string overload
       stays for the findings that have no natural magnitude.
       ------------------------------------------------------------------- */

    static void flag(int month, String what, String detail) {
        flag(month, what, detail, 0);
    }

    static void flag(int month, String what, String detail, double size) {
        Finding f = findings.get(what);
        if (f == null) {
            f = new Finding();
            f.firstMonth = month;
            findings.put(what, f);
        }
        if (size > f.worstSize) {
            f.worstSize = size;
            f.worst = detail;
            f.worstMonth = month;
        }
        f.count++;
        f.lastMonth = month;
    }

    /* ===================================================================
       THE AUDIT

       Things that have to be true of a city in ANY state. Not balance
       opinions - if one of these is false, something is broken.
       =================================================================== */

    /** How far past the buildings' comfortable capacity the city was pulled. */
    static double worstCrowding = 0;
    static int worstCrowdingMonth = 0;

    /*
     * DOES THE DECLINE GATE EVER ACTUALLY OPEN?
     *
     * Jerus's rule is that people only leave once a pay tier has been shrinking
     * for twelve CONSECUTIVE months or has gone to zero. Twelve consecutive
     * anythings is a strong condition in a noisy series - one good month resets
     * the count - so it is entirely possible the gate never opens in four
     * thousand months, which would make out-migration a mechanic that exists
     * only in the harness. That is worth knowing rather than assuming, in either
     * direction, so it is counted.
     */
    /*
     * Unemployment, watched rather than asserted. It is a balance figure, not an
     * invariant - but it is the figure that silently went from 11% to 23% when
     * the workforce became the actual adults and `residents per job` stayed a
     * constant, and nothing noticed for a batch. Now it is printed.
     */
    static double worstUnemployment = 0;
    static double lastUnemployment = 0;
    // The people outside the families, over the run (2026-09-11).
    static double totalEvicted = 0, totalLeftBroke = 0, worstUnhoused = 0, worstOrphans = 0;
    /**
     * The second-hand car market over the run (2026-09-17). Counted rather than
     * asserted, and counted at all because a mechanic that never fires in four
     * thousand months looks exactly like one that does not exist - which is how
     * out-migration got shipped inert and how the transit fare was collected
     * from nobody for a whole batch.
     */
    static double usedOffered = 0, usedSold = 0, usedCheapest = 1, usedDearest = 0;
    static int worstUnhousedMonth = 0;

    static int monthsAnyTierDeclining = 0;
    static int monthsPeopleLeft = 0;

    /* Sickness. Counted rather than assumed - a mechanic that never fires over
       four thousand months looks exactly like one that does not exist, which is
       how out-migration got shipped inert. */
    static int outbreaks = 0;
    static int monthsInOutbreak = 0;
    static boolean wasInOutbreak = false;
    static double worstSickRate = 0;
    /** The long sick (2026-09-11): who died of staying sick, by band, and the most ever ill past two months. */
    static final double[] illnessDeathsByBand = new double[AgeBand.values().length];
    /** Everyone who died, by band, and the orphans and the unhoused among them (2026-09-11). */
    static final double[] deathsByBandRun = new double[AgeBand.values().length];
    static double orphanDeathsRun = 0, unhousedDeathsRun = 0;
    static double allDeaths = 0, worstLongSick = 0;
    static int worstLongSickMonth = 0;
    /**
     * The price at the clinic door (2026-09-19): person-months lived, so the
     * deaths can be read per thousand a year; the people the fee turned
     * away, summed for the mean; and the fees the households skipped, summed
     * over the run - the summary prints the run's total beside last month's.
     */
    static double personMonths = 0, pricedOutSum = 0, careSkippedSum = 0;
    /** The price of a place (2026-09-21): the interest the graduates paid and the grants paid, summed over the run. */
    static double studentInterestSum = 0, grantsSum = 0;
    /** Crime (2026-09-11): the rate against Canada's summed for the mean, the worst, and what it did over the run. */
    static double crimeVsSum = 0, worstCrimeVs = 0, coverageSum = 0, killedRun = 0, stolenRun = 0;

    /* -----------------------------------------------------------------------
       A mechanic that is not counted over a real run is a mechanic nobody
       knows fires. Business Services is a boom-and-bust by design - viable
       near founding parity, closed once the currency appreciates - so the END
       STATE says "0 seats" and hides eight hundred months of a working
       sector. These are what make it visible.
       ----------------------------------------------------------------------- */
    static double peakSeats = 0;
    static int peakSeatsMonth = 0;
    static int monthsWithSeats = 0;
    static int lastSeatMonth = 0;
    static double serviceExportsRun = 0;
    static double caughtRun = 0, notHeldRun = 0, worstPrisoners = 0, crimeMonths = 0;
    /**
     * The currency over the run (2026-09-21): its dearest dollar and when, and
     * how many months it spent far from parity. The end state says where the
     * rate finished, and a currency that spent forty years at three times its
     * parity and came home reads exactly like one that never left.
     */
    static double peakRate = 0;
    static int peakRateMonth = 0, monthsFarFromParity = 0;

    /**
     * FREIGHT'S TRUCKS OVER THE RUN (FR2): the months Haulage's trucks carried
     * less than the city's legs and how short at worst, the fleet and the
     * depots' room at their most, and what the run billed for how many tonnes.
     * The end state is one month of a mechanic that bites while a city grows.
     *
     * ...AND HOW THE TRUCKS WERE DEALT (FR8): the figures above are the CITY's
     * share, the fleet over the whole need, which is short whenever any works
     * has opened ahead of its trucks. Since FR8 what a sector runs at is its
     * own share, the newest demand last (Haulage.deal()), so the run counts the
     * months a sector other than the newest demand ran short of what it was
     * carried the month before (the standing share below 1), and the worst any
     * one sector's own share was, with its key and month.
     */
    static int haulShortMonths = 0, haulFirstShort = 0, haulWorstMonth = 0, haulUnder90Months = 0, haulStandingShortMonths = 0, haulWorstSectorMonth = 0;
    static double haulWorstShare = 1, haulTrucksPeak = 0, haulRoomPeak = 0, haulBilledRun = 0, haulCarriedRun = 0, haulWorstSectorShare = 1;
    static String haulWorstSector = "none";

    /**
     * THE PORTS DIVISION OVER THE RUN (FR3, docs/queue/FR3.md 6 item 10): by
     * kind of cargo, the months the division billed handling, the tonnes it
     * handled and the last quote it struck; the handling billed and the port
     * dues paid over the run; and for dry bulk the run's best month of
     * uncovered tonnes as a share of a Bulk Berth's month, against
     * Ports.WORTH_A_BERTH, with the month it fell in. The end state alone is
     * one month of a mechanic that bites while a city grows.
     */
    static final int[] portBilledMonths = new int[Ports.Cargo.values().length];
    static final double[] portTonnesRun = new double[Ports.Cargo.values().length];
    static final double[] portLastQuote = new double[Ports.Cargo.values().length];
    static double portHandlingRun = 0, portDuesRun = 0, portBestUncoveredShare = 0;
    static int portBestUncoveredMonth = 0;

    /**
     * THE CITY'S OWN BULK ON THE RAILWAY OVER THE RUN (FR6, docs/queue/FR6.md 5
     * item 3): the months the railway carried a share of what the city's works
     * bought at home (the home share above zero) and the first of them, the
     * months a port yard stood (a station and a sea terminal), the home tonnes
     * and the quay's the railway carried over the run, what it billed on both,
     * and the last home share struck. The end state alone is one month of a
     * mechanic that bites only while a station or a spur stands with room left
     * after the boundary's tonnes.
     */
    static int homeRailMonths = 0, homeRailFirst = 0, portYardMonths = 0;
    static double homeRailedRun = 0, quayRailedRun = 0, homeBilledRun = 0, homeLastShare = 0;

    /**
     * THE ROADS AND THE RAILS BY YEAR (FR7, 2026-10-18; its brief's 5: "count
     * in a real run how many highways, paved and gravel roads a long playtest
     * builds, and in which years; the same for the rail rungs"): for each of
     * these kinds the first month one stood, and how many stood at each
     * thousandth month and at the end.
     */
    static final String[] BY_YEAR = { "Gravel Road", "Paved Road", "Elevated Highway",
            "Rail Depot", "Rail Terminal", "Rail Spur", "Freight Line" };
    /** ...the first month each stood, 0 for never. */
    static final int[] byYearFirst = new int[BY_YEAR.length];
    /** ...and how many stood at months 1,000, 2,000 and 3,000. */
    static final long[][] byYearAt = new long[BY_YEAR.length][3];
    /** ...and NEEDS YOU read once a year: the looks, those listing the streets, the highways, and both (FR7 2.1). */
    static int needsLooks = 0, needsStreets = 0, needsHighways = 0, needsBoth = 0, needsBothFirst = 0;

    /** How far from parity, as a multiple of it, a weak currency has to be to count as far from it. */
    static final double FAR_FROM_PARITY = 2.0;

    /*
     * THE CURRENCY'S GUARD AND THE DIAL'S PATH, over the run (0.7.2). The
     * months the rate sat at its guard (ForeignAccounts.MAX_RATE - a hundred
     * until 0.7.3, a billion since: a numerical guard against a rate run to
     * infinity, which no run is expected to reach - the count is kept as a
     * measurement and should read zero) and every month's policy rate and
     * inflation,
     * for the dial's min / median / max and the months it spent past the old
     * stop - the figures the uncapped dial is measured in. A path, not an
     * endpoint: an autopilot that went to 67% for a decade and came home
     * reads 3% at month 4,002.
     */
    static int monthsAtGuard = 0;
    /** Every month's policy rate, for the dial's min, median and max over the run. */
    static final java.util.List<Double> dialPath = new java.util.ArrayList<>();
    /** Every month's inflation reading, once the index has a year to read, for its median. */
    static final java.util.List<Double> inflationPath = new java.util.ArrayList<>();

    /**
     * Every month's spend factor (0.7.3): the share of their spending above
     * subsistence the households planned at, on the month's real deposit
     * rate - HouseholdBalance.getSpendFactor() after the month. How often the
     * demand channel fires, and how hard: its min, median and max over the
     * run, beside the dial's.
     */
    static final java.util.List<Double> spendPath = new java.util.ArrayList<>();
    /** ...its lowest and highest, and the first month each was struck in. */
    static double spendLow = Double.POSITIVE_INFINITY, spendHigh = Double.NEGATIVE_INFINITY;
    static int spendLowMonth = 0, spendHighMonth = 0;
    /** Months the bank's interest margin could not pay the deposit rate it chose, and paid what the margin had (Bank.isDepositPayoutHeld(), 0.7.7), and the first and last of them. It counted the months the quoted rate was capped at the lending rate until 0.7.7 (isDepositRateCapped(), 0.7.3), which a chosen rate under the window's cannot be. */
    static int depositCappedMonths = 0, depositCappedFirst = 0, depositCappedLast = 0;

    /*
     * THE BANK AS A BUSINESS (0.7.7): a trailing year of its statement, for
     * the checkpoint line that prints its price build-up beside its margin,
     * its cost ratio, its fee share and its return on equity - and the run's
     * deposit share of the policy rate, what the real banks' ~0.4 is read
     * against. The margin is over total assets, reserves and paper included,
     * as the published NIM is: interest earned on reserves is in the income,
     * so over the loan book alone a flush bank read 64%. And what the book
     * actually lost over the year, reported beside the base loss prime is
     * priced on, since the price stopped reading it.
     */
    static final double[] bankNii = new double[12], bankFees = new double[12], bankOther = new double[12],
            bankOpex = new double[12], bankNet = new double[12], bankEquityRing = new double[12],
            bankAssetsRing = new double[12], bankLossRing = new double[12], bankAtRiskRing = new double[12];
    static int bankMonths = 0;
    static double shareSum = 0, sharePolicy = 0, sharePolicySq = 0, shareDeposit = 0, sharePolicyDeposit = 0;
    static int shareMonths = 0;

    /*
     * THE BANK'S CAPITAL, YEAR BY YEAR (0.7.8): its capital ratio and its own
     * target averaged over each year, its return on the equity it opened the
     * year with, its provisions over the loans it made (the businesses' and
     * the families' books, averaged over the year), and whether the city grew.
     * A GROWTH YEAR is one the city ended bigger than it began with a bank
     * standing all year - the years a real bank's ~0.4% of loans in
     * provisions, ~10-16% return and 11-13.5% capital are read against. The
     * summary prints the medians over them and the extremes.
     */
    static final java.util.List<double[]> bankYears = new java.util.ArrayList<>();
    static double yrRatio, yrTarget, yrNet, yrProv, yrBook, yrDiv, yrBuyback, yrIssued, yrOpenEquity, yrOpenPop;
    static int yrMonths, yrFailuresOpen, yrFrozen, yrBranchMonths;
    static int rationedMonths, keepGoingMonths, payingMonths, returningMonths, rebuildingMonths;
    static double runDividends, runBuybacks, runIssued, runProvisions;
    /** Every month's loans (the businesses' and the families') summed, and every write-off: the run's provisions over its average book, through the cycle rather than over the growth years alone. */
    static double runLoanMonths, runWrittenOff;

    /*
     * HOW THE DEFAULTS ARRIVE (0.7.8, a sector defaults a slice at a time):
     * the backstop's whole-sector write-downs; the months any slice was
     * written off, and the months one was news (BusinessDebtManager
     * .defaultsAreNews()); the largest month's write-off against the equity
     * the bank opened it with; the sector-months past the watch line and past
     * the default point, the longest spell one sector spent past the watch
     * line, and what was lent to sectors while they were past it (the loop
     * the ban used to stop); how much of what was written off the allowance
     * already held; and the notices the defaults raised.
     */
    static int backstops, sliceMonths, newsMonths, pastWatchMonths, pastTriggerMonths, longestWatchSpell,
            longestWatchMonth, worstWriteOffMonth, defaultNotices;
    static String longestWatchSector = "-";
    static double sliceWrittenOff, worstWriteOffShare, worstWriteOff, lentPastWatch, runAllowanceUsed;
    static final java.util.Map<String, Integer> watchSpell = new java.util.HashMap<>();
    static Notice lastDefaultNotice;

    /*
     * ROUND 2 (0.7.8): the price off the curve and the plant sold as
     * materials. Loans written past the watch line, past 1.0 and past the
     * default point, their money and their rates; the plans declined on
     * their price, by sector; and the buildings retired, their material, what
     * the builders paid for it and what they could not, by the rule that
     * retired them, and the material the builders built with from it.
     */
    static int loansPastWatch, loansPastOne, loansPastT, projectsPastOne;
    static double lentPastOne, lentPastT, rateSumPastOne, rateMaxPastOne, rateSumPastT, rateMaxPastT;
    static final java.util.Map<String, Integer> refusedOnPrice = new java.util.TreeMap<>();

    /*
     * THE LANDLORDS' MORTGAGES (0.7.11): what they wrote, what the insurance
     * took and paid, and every month's reason the landlords built or did not,
     * counted by its words (houseReason()) - the batch's ensembles were read
     * off these and the house trace.
     */
    static int mortgagesWritten;
    static double mortgagesLent, premiumsRun, claimsRun;
    static final java.util.Map<String, Integer> houseReasons = new java.util.TreeMap<>();

    /** The landlords' month in a word, off the advisor's line: what built it, or what stopped it. */
    static String houseReason(String line) {
        if (line == null || line.isEmpty()) return "not asked";
        // A smaller home than the best, because the best would not fit (0.7.17).
        if (line.startsWith("Built") && line.contains("would not fit in"))
            return line.contains("on an insured mortgage") ? "built a smaller home, on a mortgage" : "built a smaller home, paid for";
        if (line.startsWith("Built") && line.contains("on an insured mortgage")) return "built on a mortgage";
        if (line.startsWith("Built")) return "built, paid for";
        if (line.contains("down payment")) return "held: the down payment";
        if (line.contains("the lender asks")) return "declined: the lender's test";
        if (line.contains("cover its interest")) return "declined: the interest test";
        if (line.contains("rent does not cover")) return "held: rent under the hurdle";
        if (line.contains("housing ahead of jobs")) return "held: housing ahead of jobs";
        if (line.contains("already building")) return "held: already building";
        if (line.contains("months of work on site")) return "held: months of work on site";
        if (line.contains("no land") || line.startsWith("Could not build")) return "held: no land";
        if (line.contains("borrowing ban")) return "held: borrowing ban";
        if (line.contains("short of capital against everything")) return "held: the bank's leverage";
        if (line.contains("bank")) return "held: the bank";
        if (line.startsWith("Declined")) return "declined: other";
        return "held: other";
    }

    static void countMortgages(Game g) {
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        mortgagesWritten += cr.getMortgagesWrittenThisMonth();
        for (Mortgage m : cr.getMortgages()) if (m.getMonthStarted() == g.getMonth()) mortgagesLent += m.getLoan();
        premiumsRun += cr.getPremiumsThisMonth();
        claimsRun += cr.getInsuredWrittenOffThisMonth();
        houseReasons.merge(houseReason(g.getLastInvestment(g.getSectors().realEstate().key())), 1, Integer::sum);
    }
    static long salvageBuildingsDistress, salvageBuildingsSpare;
    /** ...the spare-capacity rule's by the seller (RT1: how often a farm or a food plant retires in a real run, which until RT1 no city at the founding's level did). */
    static final Map<String, Long> salvageSpareBySector = new java.util.TreeMap<>();
    static double salvageUnits, salvageUnitsBought, salvagePaid, salvagePaidDistress, salvageUsed;

    /* ===== RETIREMENT'S POSTS OVER A YEAR (RT3) =====
       Count posts from the buildings actually retired, including distress, against the sector's standing posts
       before the first month of each trailing year. New hiring cannot hide a demolition in this flow. */
    static RetirementWatch retirementWatch;

    static final class RetirementYear {
        final long[] opening = new long[12], retired = new long[12];
        int months;
        long total;
        boolean overFifth;

        double month(long posts, long shed) {
            int slot = months % 12;
            total += shed - retired[slot];
            opening[slot] = posts;
            retired[slot] = shed;
            months++;
            long start = opening[months % 12];
            return months >= 12 && start > 0 ? total / (double) start : 0;
        }
    }

    static final class RetirementWatch {
        final Map<String, RetirementYear> years = new java.util.TreeMap<>();
        final Map<String, Long> opening = new java.util.TreeMap<>();
        final Map<String, Integer> episodes = new java.util.TreeMap<>();
        int windows, overFifth;
        double worst;
        String worstSector = "none";
        int worstMonth;

        void before(Game g) {
            for (Sector sector : g.getSectors().all()) {
                long posts = 0;
                for (long n : sector.postsPerTier()) posts += n;
                opening.put(sector.key(), posts);
            }
        }

        void after(Game g) {
            Map<String, Long> shed = new java.util.HashMap<>();
            for (Game.Salvage sale : g.getSalvageThisMonth()) {
                if (!opening.containsKey(sale.seller())) continue;
                BuildingsTemplate building = g.getBuildingManager().getTemplateByName(sale.building());
                // A closed bank branch is sold by Retail but its posts belong to the bank.
                if (!sale.seller().equals(building.getOperator())) continue;
                shed.merge(sale.seller(), (long) building.getTotalJobs() * sale.buildings(), Long::sum);
            }
            for (Map.Entry<String, Long> entry : opening.entrySet()) {
                String sector = entry.getKey();
                RetirementYear year = years.computeIfAbsent(sector, key -> new RetirementYear());
                double share = year.month(entry.getValue(), shed.getOrDefault(sector, 0L));
                if (year.months >= 12 && year.opening[year.months % 12] > 0) windows++;
                if (share > .2) {
                    overFifth++;
                    if (!year.overFifth) episodes.merge(sector, 1, Integer::sum);
                }
                year.overFifth = share > .2;
                if (share > worst) {
                    worst = share;
                    worstSector = sector;
                    worstMonth = g.getMonth();
                }
            }
        }

        void report(PrintStream out) {
            out.printf("  retirement over a trailing year (RT3): %d of %d trailing sector-year windows lost over a fifth of their opening posts;"
                    + " episodes %s; largest %.2f%% in %s at m%d%n", overFifth, windows, episodes, worst * 100, worstSector, worstMonth);
        }
    }

    /*
     * THE LEVERAGE RATIO AND THE BRANCHES (0.7.11, round 2): how often the
     * leverage requirement was the one that bound, the ratio at its lowest,
     * and the branches opened - by where the bank's capital stood the month
     * each one opened - and closed. Plus a row of <prefix>-bank.csv a month
     * when the trace is on.
     */
    static int leverageMonths, levBankMonths, branchesOpened, lastBranches = -1; static long branchesClosedSeen;
    static final java.util.Map<String, Integer> openedByStance = new java.util.TreeMap<>();
    static double lowestLeverage = Double.MAX_VALUE;
    static int lowestLeverageMonth;
    static int mortgagesRefusedForCapital;

    static void countLeverage(Game g) {
        Bank bk = g.getBank();
        int standing = (int) Math.round(bk.getBranches());
        if (standing > 0) {
            levBankMonths++;
            if (bk.leverageBinds()) leverageMonths++;
            double lev = bk.leverageRatio();
            if (!bk.isInsolvent() && bk.exposure() > 0 && lev < lowestLeverage) {
                lowestLeverage = lev;
                lowestLeverageMonth = g.getMonth();
            }
        }
        if (lastBranches >= 0 && standing > lastBranches) {
            branchesOpened += standing - lastBranches;
            openedByStance.merge(String.valueOf(bk.payoutStance()), standing - lastBranches, Integer::sum);
        }
        lastBranches = standing;
        branchesClosedSeen = g.getBranchesClosed();
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        String why = g.getLastInvestment(g.getSectors().realEstate().key());
        if (why != null && why.contains("short of capital against everything")) mortgagesRefusedForCapital++;
        if (traceBank != null) {
            double pol = g.getDebtManager().getPolicyRate();
            traceBank.printf(java.util.Locale.ROOT,
                    "%d,%.3f,%.3f,%.3f,%.6f,%.6f,%d,%.3f,%.3f,%s,%d,%d,%d,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%d,%.6f,%.6f,%.3f,%.3f,%d,"
                            + "%.1f,%.3f,%.3f,%.3f,%.6f,%.3f,%.3f,%.3f,%.3f,%.3f,%s%n",
                    g.getMonth(), bk.equity(), bk.exposure(), bk.getWeightedBook(),
                    Math.min(99, bk.leverageRatio()), Math.min(99, bk.capitalRatio()), bk.leverageBinds() ? 1 : 0,
                    bk.minimumEquity(), bk.targetEquity(), bk.payoutStance(), standing, bk.getUncoveredMonths(),
                    g.getBranchesClosed(), bk.insuredMortgageRate(pol),
                    bk.fundsTransferPrice(pol, Mortgage.MORTGAGE_TERM_MONTHS), bk.runningCostRate(),
                    bk.capitalCharge(pol, Mortgage.MORTGAGE_TERM_MONTHS, Bank.RISK_INSURED_MORTGAGE),
                    bk.prime(pol), pol, bk.getFailures(), bk.leverageTarget(), bk.capitalTarget(),
                    bk.getMortgageBook(), bk.getNetIncome(), cr.isInsuredRationed() ? 1 : 0,
                    // ...and (0.7.19) the branches by their customers: the fee-paying
                    // households, their fees, what the branches cost to run this month and
                    // the cover; the savings it can lend against, all of them, against the
                    // households' whole savings; its capacity and what it owes the window.
                    bk.getCustomers(), bk.getAccountFees(), bk.getPayroll() + bk.getUpkeep(),
                    bk.getOperatingCost(), Math.min(1e6, bk.feeCover()), bk.getDeposits(),
                    g.getHouseholdBalance().totalSavings(), bk.capacity(),
                    g.getCentralBank().getAdvancesToBank(),
                    // ...and (revised) what a branch past the charter cost last month, which the rule reads.
                    bk.laterBranchCost(),
                    String.valueOf(g.getLastInvestmentForTrace("Bank")).replace(',', ';'));
        }
    }

    /*
     * THE BONDS (0.7.12): what defaulted in each class and what it lost -
     * the recoveries the sources are read against - the months a sector
     * owed bonds, and the peak share of the businesses' debt in bonds. Plus
     * a row of <prefix>-bonds.csv a month when the trace is on.
     */
    static double bondRunLoansDefaulted, bondRunLoansLost, bondRunBondsDefaulted, bondRunBondsLost;
    static double bondPeakShare;
    static int bondPeakShareMonth, bondMonthsWithBonds;

    static void countBonds(Game g) {
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        BondMarket bm = g.getBondMarket();
        double loans = 0, bonds = 0;
        for (String s : Sectors.KEYS) {
            bondRunLoansDefaulted += cr.getLoansDefaultedThisMonth(s);
            bondRunBondsDefaulted += cr.getBondsDefaultedThisMonth(s);
            bondRunLoansLost += cr.getWrittenOffThisMonth(s);
            bondRunBondsLost += cr.getBondWrittenOffThisMonth(s);
            loans += cr.getLoanPrincipal(s);
            bonds += cr.getBondPrincipal(s);
        }
        if (bonds > 0) bondMonthsWithBonds++;
        double share = loans + bonds > 0 ? bonds / (loans + bonds) : 0;
        if (share > bondPeakShare) { bondPeakShare = share; bondPeakShareMonth = g.getMonth(); }
        if (traceBonds == null) return;
        Bank bk = g.getBank();
        StringBuilder row = new StringBuilder();
        row.append(String.format(java.util.Locale.ROOT,
                "%d,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%d,%.3f,%.6f,"
                        + "%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,"
                        + "%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%d,%d,%.3f,%d,"
                        + "%.6f,%.3f,%.3f,%.3f,%.6f,%.6f,%.6f",
                g.getMonth(), bm.getBonds().size(), bm.totalFace(), bm.faceHeldByHouseholds(), bm.faceHeldByBank(),
                bm.faceHeldByCompanies(), bm.faceHeldByWorld(), loans, bm.getIssues(), bm.getIssuedFace(),
                bm.averageCoupon(),
                bm.getCouponsToHouseholds(), bm.getCouponsToBank(), bm.getCouponsToCompanies(), bm.getCouponsAbroad(),
                bm.getPrincipalToHouseholds(), bm.getPrincipalToBank(), bm.getPrincipalToCompanies(), bm.getPrincipalAbroad(),
                bm.getLossHouseholds(), bm.getLossBank(), bm.getLossCompanies(), bm.getWorldWrittenOff(),
                bm.getWorldBought(), bm.getWorldSold(), bm.getHouseholdsBought(), bm.getHouseholdsSold(),
                bm.getHouseholdsBoughtAbroad(), bm.getHouseholdsSoldAbroad(),
                bm.getLastPostedBuy(), bm.getLastPostedSell(), bm.getLastFilled(), bm.getLastSellsPosted(),
                bm.getLastSellsWaited(), bm.getLastSellQuantityWaited(), bm.getLastTrades(),
                bk.getConcentrationHerfindahl(), bk.getConcentrationAddOn(), bk.getConcentrationWeighted(),
                bk.getBondBook(), cr.getPrimeRate(), g.getDebtManager().getPolicyRate(),
                g.getHouseholdBalance().getBondRatio()));
        int month = g.getMonth();
        for (String s : Sectors.KEYS) {
            double yield = Double.NaN;
            double face = 0, wy = 0;
            for (CorporateBond b : bm.getBonds(s)) {
                double y = bm.lastYield(b, month);
                if (Double.isFinite(y)) { face += b.face(); wy += b.face() * y; }
            }
            if (face > 0) yield = wy / face;
            row.append(String.format(java.util.Locale.ROOT, ",%.3f,%.3f,%.6f,%.6f,%.6f,%.6f,%.3f,%.3f,%.3f,%.3f",
                    cr.getLoanPrincipal(s), cr.getBondPrincipal(s), cr.getRate(s), bm.averageCoupon(s),
                    Double.isNaN(yield) ? 0 : yield, cr.getConcentrationCharge(s),
                    cr.getLoansDefaultedThisMonth(s), cr.getBondsDefaultedThisMonth(s),
                    cr.getWrittenOffThisMonth(s), cr.getBondWrittenOffThisMonth(s)));
        }
        traceBonds.println(row);
    }

    static void countPriceAndPlant(Game g) {
        for (BusinessDebtManager.Written w : g.getEconomyManager().getBusinessDebtManager().getWrittenThisMonth()) {
            if (w.leverage() > Bank.SECTOR_WATCH_LEVERAGE) loansPastWatch++;
            if (w.leverage() > 1.0) {
                loansPastOne++;
                if (w.project()) projectsPastOne++;
                lentPastOne += w.amount();
                rateSumPastOne += w.rate();
                rateMaxPastOne = Math.max(rateMaxPastOne, w.rate());
            }
            if (w.leverage() >= BusinessDebtManager.INSOLVENCY_TRIGGER) {
                loansPastT++;
                lentPastT += w.amount();
                rateSumPastT += w.rate();
                rateMaxPastT = Math.max(rateMaxPastT, w.rate());
            }
        }
        for (String s : g.getRefusedOnPrice()) refusedOnPrice.merge(s, 1, Integer::sum);
        for (Game.Salvage s : g.getSalvageThisMonth()) {
            if (s.distress()) { salvageBuildingsDistress += s.buildings(); salvagePaidDistress += s.paid(); }
            else { salvageBuildingsSpare += s.buildings(); salvageSpareBySector.merge(s.seller(), s.buildings(), Long::sum); }
            salvageUnits += s.units();
            salvageUnitsBought += s.unitsBought();
            salvagePaid += s.paid();
        }
        salvageUsed += g.getSalvageUsedThisMonth();
    }

    /*
     * ROUND 4 (0.7.8): the desk's inventory at the close against the bank's
     * equity, month by month while a bank stands out of resolution - one in
     * it holds its old inventory against the few dollars it has earned back,
     * which read as 10^17 per cent on the first run of this. (What the
     * dealer's capital limits turned away went with the dealer, 0.7.12
     * round 2: a desk on the book is not obliged to buy, so it refuses
     * nobody - it bids what its capital carries.)
     */
    static int deskOverEquityMaxMonth;
    static final java.util.List<Double> deskOverEquity = new java.util.ArrayList<>();
    static double deskOverEquityMax;

    /*
     * 0.7.12 ROUND 2: the shares on the book, the dividends, and the default
     * point - month by month, for the report's round-2 lines. The last trade
     * over fair value for every listed company that has traded; the months a
     * company traded at all; the desk's inventory and its trading result; the
     * ordinary dividends (the ring Equity keeps; no special one since round 4); and
     * what the default point refused - the shortfall desk's loans, the
     * mortgages that fell due rather than renew, the projects.
     */
    static final java.util.List<Double> sharePriceOverFair = new java.util.ArrayList<>();
    static int shareListedMonths, shareTradedMonths, deskInventoryMonths, refusedAtLineMonths, projectsRefusedAtLine;
    static double deskPnlRun, deskInventorySum, ordinaryDividendsRun;
    static double refusedAtLineRun, notRenewedAtLineRun;
    static final java.util.Map<String, Double> refusedAtLineBySector = new java.util.LinkedHashMap<>();

    static double pct(double part, double whole) { return whole > 0 ? part / whole * 100 : 0; }

    static void countShares(Game g) {
        Exchange ex = g.getExchange();
        Equity eq = g.getEquity();
        Bank bk = g.getBank();
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            if (eq.getShares(c) <= 0 || !(ex.fair(c) > 0)) continue;
            shareListedMonths++;
            if (ex.getVolume(c) > 0) shareTradedMonths++;
            if (ex.hasTraded(c)) sharePriceOverFair.add(ex.price(c) / ex.fair(c));
        }
        deskPnlRun += bk.getTradingIncome();
        if (bk.getBranches() > 0) { deskInventorySum += bk.getSecurities(); deskInventoryMonths++; }
        // The desk's caps (round 3): its book and its largest holding at fair value over the bank's equity.
        if (bk.getBranches() > 0 && !bk.isInsolvent() && bk.equity() > 0) {
            deskBookAtFair.add(ex.deskBookShare(eq));
            double most = 0;
            for (int c = 0; c < Equity.COMPANIES.length; c++) if (c != Equity.BANK) most = Math.max(most, ex.deskPositionShare(eq, c));
            deskLargestPosition.add(most);
        }
        ordinaryDividendsRun += eq.getOrdinaryDividendsLastClose();
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        double refused = cr.getRefusedAtDefaultPoint();
        if (refused > 0) { refusedAtLineMonths++; refusedAtLineRun += refused; }
        for (String s : Sectors.KEYS) {
            double r = cr.getRefusedAtDefaultPoint(s);
            if (r > 0) refusedAtLineBySector.merge(s, r, Double::sum);
            notRenewedAtLineRun += cr.getNotRenewedAtDefaultPoint(s);
            if (cr.wasRefusedAtDefaultPoint(s)) projectsRefusedAtLine++;
        }
    }

    static final java.util.List<Double> deskBookAtFair = new java.util.ArrayList<>(), deskLargestPosition = new java.util.ArrayList<>();

    static void countCapitalLimits(Game g) {
        Bank bk = g.getBank();
        countShares(g);
        double eq = bk.equity();
        if (bk.getBranches() > 0 && !bk.isInsolvent() && eq > 0) {
            double r = bk.getSecurities() / eq;
            deskOverEquity.add(r);
            if (r > deskOverEquityMax) { deskOverEquityMax = r; deskOverEquityMaxMonth = g.getMonth(); }
        }
    }

    /** The largest of a list, 0 when it is empty. */
    static double maxOf(java.util.List<Double> v) {
        double m = 0;
        for (double x : v) m = Math.max(m, x);
        return m;
    }

    /** The p-th quantile of a list, 0 when it is empty. */
    static double quantile(java.util.List<Double> v, double p) {
        if (v.isEmpty()) return 0;
        java.util.List<Double> s = new java.util.ArrayList<>(v);
        java.util.Collections.sort(s);
        return s.get((int) Math.min(s.size() - 1, Math.floor(p * s.size())));
    }

    static void countDefaults(Game g) {
        Bank bk = g.getBank();
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        boolean sliced = false, news = false;
        for (String s : cr.sectors()) {
            if (cr.wasRestructuredThisMonth(s)) backstops++;
            // Each class at its own loss (0.7.12, round 2); a backstop's month
            // has no slice (it leaves nothing owing), and its classes are its own.
            double slice = cr.wasRestructuredThisMonth(s) ? 0
                    : cr.getLoansDefaultedThisMonth(s) * BusinessDebtManager.LOAN_LOSS_GIVEN_DEFAULT
                    + cr.getBondsDefaultedThisMonth(s) * BusinessDebtManager.BOND_LOSS_GIVEN_DEFAULT;
            if (slice > 0) { sliced = true; sliceWrittenOff += slice; }
            if (cr.defaultsAreNews(s)) news = true;
            double owed = cr.getPrincipal(s), assets = cr.getAssets(s);
            boolean watched = owed > 0 && (assets <= 0 || owed > assets * Bank.SECTOR_WATCH_LEVERAGE);
            if (watched) {
                pastWatchMonths++;
                lentPastWatch += cr.getLentThisMonth(s);
                int spell = watchSpell.merge(s, 1, Integer::sum);
                if (spell > longestWatchSpell) {
                    longestWatchSpell = spell; longestWatchSector = s; longestWatchMonth = g.getMonth();
                }
            } else {
                watchSpell.put(s, 0);
            }
            if (owed > 0 && (assets <= 0 || owed >= assets * BusinessDebtManager.INSOLVENCY_TRIGGER)) pastTriggerMonths++;
        }
        if (sliced) sliceMonths++;
        if (news) newsMonths++;
        double open = bk.getOpeningEquity();
        if (bk.getWriteOffs() > worstWriteOff) worstWriteOff = bk.getWriteOffs();
        if (open > 0 && bk.getWriteOffs() / open > worstWriteOffShare) {
            worstWriteOffShare = bk.getWriteOffs() / open;
            worstWriteOffMonth = g.getMonth();
        }
        runAllowanceUsed += bk.getAllowanceUsed();
        Notice live = g.getInbox().live("defaults");
        if (live != null && live != lastDefaultNotice) defaultNotices++;
        lastDefaultNotice = live;
        // ...and the wait on ground (PT1-M2): the months a sector waited, and
        // each "nowhere to build" notice raised, the yearly retellings among them.
        if (!g.getLandBlockedSectors().isEmpty()) landWaitMonths++;
        Notice wait = g.getInbox().live("landlock");
        if (wait != null && wait != lastLandWaitNotice) landWaitNotices++;
        lastLandWaitNotice = wait;
    }

    /** The months a sector waited on ground, and the "nowhere to build" notices raised (PT1-M2). */
    static int landWaitMonths, landWaitNotices;
    static Notice lastLandWaitNotice;

    /* ---- 0.7.12 round 4: the companies' cash, the desk's excess, and can't pay means default ---- */
    static final java.util.List<Double> companyTillsRun = new java.util.ArrayList<>();
    static double companyDepositInterestRun, companiesSoldShortRun, buybackRestingRun;
    static int overdraftMonths, overdraftNoLenderMonths, overdraftProjectMonths;
    static double overdraftSum, overdraftNoLenderSum, overdraftMax, overdraftProjectSum;
    static int cannotPayMonths, cannotPayBankUnderLine;
    static double cannotPayForgivenRun, cannotPayDebtDefaultedRun, cannotPayForgivenBanned;
    /* ---- round 5: the lines that stay open, the growth doors the capital rule still shuts, and interim financing ---- */
    static int ruleOnMonths, projectRefusedForCapital, mortgageRefusedForCapital, lineRationedMonths;
    static double lineLentRationedRun, lineLentPastOldRuleRun;
    static int interimWritten, interimRepaid, interimDefaultedAgain, interimRefusedPast, interimRefusedShut, backstopForced, backstopInBanMonths;
    static double interimWrittenSum, interimRepaidSum, interimWrittenOffSum, backstopInBanSum;
    static final java.util.Map<InterimLoan, Double> interimSeen = new java.util.IdentityHashMap<>();
    static final java.util.Set<InterimLoan> interimLost = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    static final java.util.Map<String, int[]> cannotPayBySector = new java.util.TreeMap<>();
    static final java.util.Map<String, Double> cannotPayForgivenBySector = new java.util.TreeMap<>();
    static final java.util.Map<BusinessDebtManager.ShortReason, int[]> cannotPayByReason = new java.util.EnumMap<>(BusinessDebtManager.ShortReason.class);
    static final java.util.Map<BusinessDebtManager.ShortReason, Double> cannotPayForgivenByReason = new java.util.EnumMap<>(BusinessDebtManager.ShortReason.class);
    static final java.util.Map<String, Integer> cannotPaySpell = new java.util.HashMap<>();
    static int longestCannotPaySpell, longestCannotPayStart, longestCannotPayBanned;
    static String longestCannotPaySector = "-";
    static final java.util.Map<String, Integer> cannotPaySpellBanned = new java.util.HashMap<>();

    /* ---- round 6: buy only what it can pay for ---- */
    static final java.util.Map<String, int[]> limitedBySector = new java.util.TreeMap<>();
    static final java.util.Map<String, double[]> forgoneBySector = new java.util.TreeMap<>();   // stock, inputs, fleet
    static final java.util.Map<String, double[]> shelfShortBySector = new java.util.TreeMap<>(); // all, after a cut
    static final java.util.Set<String> limitedLastMonth = new java.util.HashSet<>();
    static int defaultsAfterCut, defaultsOnStock, defaultsOnBondCost;
    static double defaultsAfterCutSum, defaultsOnStockSum, defaultsOnBondCostSum;
    static final java.util.Map<String, double[]> defaultsOnStockBySector = new java.util.TreeMap<>();
    static final java.util.Map<String, int[]> defaultsAfterCutBySector = new java.util.TreeMap<>();
    static final java.util.List<Double> luxuryLeverage = new java.util.ArrayList<>();
    static final java.util.Set<String> RETAILERS = java.util.Set.of("Retail", "Restaurants", "Luxury Retail");

    static void countRound6(Game g) {
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        java.util.Set<String> limitedNow = new java.util.HashSet<>();
        for (Sector s : g.getSectors().all()) {
            String k = s.key();
            // The shelf this month's sales met was stocked at last month's clearing.
            if (s.getShelfShortValue() > 0) {
                double[] sh = shelfShortBySector.computeIfAbsent(k, x -> new double[2]);
                sh[0] += s.getShelfShortValue();
                if (limitedLastMonth.contains(k)) sh[1] += s.getShelfShortValue();
            }
            // A cash-flow default, and how much of it the stock the strike
            // just billed could account for: the unpaid up to what the sector
            // paid for stock this month (its shelves, its larder, its fleet).
            double shortNow = cr.getCannotPayShort(k);
            if (shortNow > 0) {
                double stockPaid = 0;
                for (java.util.Map.Entry<Good, Sector.Split> e : s.statement().bought.entrySet()) {
                    if (s.hasPantry(e.getKey())) stockPaid += e.getValue().total();
                }
                double onStock = Math.min(shortNow, stockPaid);
                if (onStock > 0) {
                    defaultsOnStock++;
                    defaultsOnStockSum += onStock;
                    double[] d = defaultsOnStockBySector.computeIfAbsent(k, x -> new double[2]);
                    d[0]++;
                    d[1] += onStock;
                }
                // ...and the ones a shortfall bond's own costs left: the desk
                // raised the hole less what the bond cost to bring.
                BusinessDebtManager.Plan plan = cr.getShortfallPlan(k);
                if (plan != null && plan.hasBond() && shortNow <= plan.costs() * (1 + 1e-9)) {
                    defaultsOnBondCost++;
                    defaultsOnBondCostSum += shortNow;
                }
            }
            // ...and so was the bill the settle at this month's top found.
            if (limitedLastMonth.contains(k) && cr.getCannotPayShort(k) > 0) {
                defaultsAfterCut++;
                defaultsAfterCutSum += cr.getCannotPayShort(k);
                defaultsAfterCutBySector.computeIfAbsent(k, x -> new int[1])[0]++;
            }
            if (s.wasPurchaseLimited()) {
                limitedNow.add(k);
                limitedBySector.computeIfAbsent(k, x -> new int[1])[0]++;
                double[] f = forgoneBySector.computeIfAbsent(k, x -> new double[3]);
                for (Good gd : Good.values()) {
                    double v = s.getPurchasesForgone(gd);
                    if (!(v > 0)) continue;
                    if (gd == Good.VANS || gd == Good.TRUCKS || gd == Good.ROLLING_STOCK) f[2] += v;
                    else if (RETAILERS.contains(k)) f[0] += v;
                    else f[1] += v;
                }
            }
        }
        limitedLastMonth.clear();
        limitedLastMonth.addAll(limitedNow);
        if (cr.getPrincipal("Luxury Retail") > 0) luxuryLeverage.add(cr.defaultPointLeverage("Luxury Retail"));
    }

    /* ---- round 7: a sector paying out more in wages than it takes in, on interim loans; a new sector's first year ---- */
    static final java.util.Map<String, Integer> wageSpell = new java.util.HashMap<>();
    static final java.util.Map<String, int[]> wageSpells = new java.util.TreeMap<>();   // spells of a year or more, longest, its start
    static final java.util.Map<String, Integer> firstPlant = new java.util.TreeMap<>();
    static final java.util.Map<String, Integer> bannedFirstYear = new java.util.TreeMap<>();
    /* ---- round 8: a cash-flow default on a new sector's first bill: {the month, 1 if it was lent in the interim} ---- */
    static final java.util.Map<String, int[]> firstBillDefault = new java.util.TreeMap<>();
    /* ...a ceiling default in the month after the sector bought plant with a loan; and a shell: a sector holding no
       plant, nothing built and nothing on site, that owes something - its defaults, what they left unpaid and what
       the interim lender lent it, its months, and its longest stretch */
    static final java.util.Map<String, Integer> lastProject = new java.util.HashMap<>();
    static int afterProjectCeiling;
    static final java.util.Map<String, Integer> shellDefaults = new java.util.TreeMap<>();
    static final java.util.Map<String, Integer> shellSpell = new java.util.HashMap<>();
    static double shellUnpaid, shellInterim;
    static int shellMonths, shellLongest, shellLongestFrom;
    static String shellLongestWho = "none";

    static void countRound7(Game g) {
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        int month = g.getMonth();
        for (Sector s : g.getSectors().all()) {
            String k = s.key();
            // Payroll over revenue, a month at a time, while it owes interim financing.
            Sector.Statement st = s.statement();
            if (st.payroll > st.revenue && cr.getInterimPrincipal(k) > 0) {
                int spell = wageSpell.merge(k, 1, Integer::sum);
                int[] w = wageSpells.computeIfAbsent(k, x -> new int[3]);
                if (spell == 12) w[0]++;
                if (spell > w[1]) { w[1] = spell; w[2] = month - spell + 1; }
            } else {
                wageSpell.put(k, 0);
            }
            // Its first month-end holding plant, and whether a ban came in the year after it.
            if (!firstPlant.containsKey(k) && cr.getAssets(k) - cr.getCash(k) > 0) firstPlant.put(k, month);
            Integer first = firstPlant.get(k);
            if (first != null && month - first < 12 && cr.isBorrowingBlocked(k)) bannedFirstYear.putIfAbsent(k, month);
            // ...and a default on its first bill (round 8): in its first month-end holding plant or the next.
            if (first != null && month - first <= 1 && cr.getCannotPayShort(k) > 0)
                firstBillDefault.putIfAbsent(k, new int[] { month, cr.getInterimCount(k) > 0 ? 1 : 0 });
            // Round 8: a ceiling default in the settle after a project loan, and a shell.
            double shortNow = cr.getCannotPayShort(k);
            if (shortNow > 0 && cr.getCannotPayReason(k) == BusinessDebtManager.ShortReason.CEILING
                    && lastProject.getOrDefault(k, -9) == month - 1) afterProjectCeiling++;
            boolean noPlant = !(g.getBuildingManager().getBuildingsValueBySector(k) > 0);
            if (noPlant && cr.getPrincipal(k) > 0) {
                int spell = shellSpell.merge(k, 1, Integer::sum);
                shellMonths++;
                if (spell > shellLongest) { shellLongest = spell; shellLongestWho = k; shellLongestFrom = month - spell + 1; }
            } else {
                shellSpell.put(k, 0);
            }
            if (noPlant && shortNow > 0) {
                shellDefaults.merge(k, 1, Integer::sum);
                shellUnpaid += shortNow;
                shellInterim += cr.getInterimLentThisMonth(k);
            }
        }
        for (BusinessDebtManager.Written w : cr.getWrittenThisMonth()) if (w.project()) lastProject.put(w.sector(), month);
    }

    static void countRound4(Game g) {
        EconomyManager em = g.getEconomyManager();
        BusinessDebtManager cr = em.getBusinessDebtManager();
        Exchange ex = g.getExchange();
        double tills = 0;
        for (String s : Sectors.KEYS) {
            double cash = em.getSectorCash(s);
            tills += Math.max(0, cash);
            companyDepositInterestRun += em.getDepositInterestPaid(s);
            // The till at the month's end: short with a lender behind it, or with none.
            // The investment desk stands behind a till its project loan left
            // short by the loan's fee and a bond's costs this month (round 4).
            if (cash < 0) {
                overdraftMonths++;
                overdraftSum += -cash;
                overdraftMax = Math.max(overdraftMax, -cash);
                boolean project = false;
                for (BusinessDebtManager.Written w : cr.getWrittenThisMonth()) if (w.project() && w.sector().equals(s)) project = true;
                if (project) { overdraftProjectMonths++; overdraftProjectSum += -cash; }
                boolean lender = project || (!cr.isBorrowingBlocked(s) && !cr.pastDefaultPoint(s, cash) && cr.borrowingRoom(s) >= -cash);
                if (!lender) { overdraftNoLenderMonths++; overdraftNoLenderSum += -cash; }
            }
            // The month's cash-flow defaults: what they found unpaid, lent as
            // interim financing since round 5 or the backstop's.
            double forgiven = cr.getCannotPayShort(s);
            if (cr.getInterimRefusal(s) != null) {
                if (BusinessDebtManager.INTERIM_BANK_SHUT.equals(cr.getInterimRefusal(s))) interimRefusedShut++;
                else interimRefusedPast++;
                if (cr.wasRestructuredThisMonth(s)) backstopForced++;
            }
            if (cr.getBackstopInBanThisMonth(s) > 0) { backstopInBanMonths++; backstopInBanSum += cr.getBackstopInBanThisMonth(s); }
            interimWrittenOffSum += cr.getInterimWrittenOffThisMonth(s);
            // Round 5: the growth doors the capital rule shut, and the line it no longer does.
            if (cr.wasProjectRefusedForCapital(s)) projectRefusedForCapital++;
            if (cr.wasMortgageRefusedForCapital(s)) mortgageRefusedForCapital++;
            if (cr.getLineLentRationed(s) > 0) {
                lineRationedMonths++;
                lineLentRationedRun += cr.getLineLentRationed(s);
                lineLentPastOldRuleRun += cr.getLineLentPastOldRule(s);
            }
            if (forgiven > 0) {
                cannotPayMonths++;
                cannotPayForgivenRun += forgiven;
                cannotPayBySector.computeIfAbsent(s, k -> new int[1])[0]++;
                cannotPayForgivenBySector.merge(s, forgiven, Double::sum);
                BusinessDebtManager.ShortReason why = cr.getCannotPayReason(s);
                // -Dplaytest.defaults: a line for every one the bank's own state
                // caused (since round 5 only a bank shut), and every one past
                // $5M - the cascade's trace (round 4).
                boolean bankState = why == BusinessDebtManager.ShortReason.BANK_SHUT;
                if (Boolean.getBoolean("playtest.defaults") && (bankState || forgiven > forgivenFloor(g))) {
                    Bank bk = g.getBank();
                    out.printf("CFD m%d %s %s short %,.0f share %.3f of $%,.0f due | interim %,.0f refused %s backstop %b | owes %,.0f quarter %.2f | bank eq %,.0f min %,.0f target %,.0f growth %.4f keepGoing %b failures %d%n",
                            g.getMonth(), s, why, forgiven, cr.getCannotPayShare(s), cr.getMonthObligations(s),
                            cr.getInterimLentThisMonth(s), cr.getInterimRefusal(s), cr.wasRestructuredThisMonth(s),
                            cr.getPrincipal(s), cr.defaultPointLeverage(s), bk.equity(), bk.minimumEquity(), bk.targetEquity(),
                            cr.getCapitalGrowth(), cr.isKeepGoingOnly(), bk.getFailures());
                }
                if (why != null) {
                    cannotPayByReason.computeIfAbsent(why, k -> new int[1])[0]++;
                    cannotPayForgivenByReason.merge(why, forgiven, Double::sum);
                    if (why == BusinessDebtManager.ShortReason.BANK_SHUT) cannotPayBankUnderLine++;
                }
                cannotPayDebtDefaultedRun += cr.getLoansDefaultedThisMonth(s) + cr.getBondsDefaultedThisMonth(s);
                boolean banned = cr.isBorrowingBlocked(s);
                if (banned) cannotPayForgivenBanned += forgiven;
                int spell = cannotPaySpell.merge(s, 1, Integer::sum);
                int bannedSpell = cannotPaySpellBanned.merge(s, banned ? 1 : 0, Integer::sum);
                if (spell > longestCannotPaySpell) {
                    longestCannotPaySpell = spell; longestCannotPaySector = s;
                    longestCannotPayStart = g.getMonth() - spell + 1; longestCannotPayBanned = bannedSpell;
                }
            } else {
                cannotPaySpell.put(s, 0);
                cannotPaySpellBanned.put(s, 0);
            }
        }
        companyTillsRun.add(tills);
        if (cr.capitalRuleOn()) ruleOnMonths++;
        // Every interim loan by itself (round 5): written, repaid at its term,
        // or written down again in a later default.
        java.util.Set<InterimLoan> now = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (BusinessDebt d : cr.getLoans()) {
            if (!(d instanceof InterimLoan il)) continue;
            now.add(il);
            Double last = interimSeen.get(il);
            if (last == null) { interimWritten++; interimWrittenSum += il.getFaceValue(); }
            else if (il.getOutstandingPrincipal() < last - 1e-9 && interimLost.add(il)) interimDefaultedAgain++;
            interimSeen.put(il, il.getOutstandingPrincipal());
        }
        for (java.util.Iterator<java.util.Map.Entry<InterimLoan, Double>> it = interimSeen.entrySet().iterator(); it.hasNext(); ) {
            java.util.Map.Entry<InterimLoan, Double> e = it.next();
            if (now.contains(e.getKey())) continue;
            // Fell due with something left to pay: a loan a backstop wrote
            // to nothing runs out its term at nothing, and is not "repaid".
            if (e.getKey().isMatured() && e.getValue() > 1e-9) { interimRepaid++; interimRepaidSum += e.getValue(); }
            it.remove();
        }
        companiesSoldShortRun += g.getBondMarket().getCompaniesSoldShort();
        for (int c = 0; c < Equity.COMPANIES.length; c++) if (c != Equity.BANK) buybackRestingRun += ex.getBuybackBudget(c);
    }

    /* ---- EM1: the companies' money against GDP, the buybacks, the spread of P/B and P/E, the turnover ---- */
    /** The months the MARKET line prints: EM1's before-and-after (its brief), and the run's last. */
    static final int[] MARKET_MONTHS = {600, 1200, 2400};
    /** Over the run, month by month: the companies' buybacks filled (their statements), the bids left resting at the month's end, the book's turnover. */
    static double buybackFilledRun, buybackLeftRun;
    static final java.util.Map<Integer, double[]> marketCum = new java.util.HashMap<>();

    static void countMarket(Game g) {
        Exchange ex = g.getExchange();
        Equity reg = g.getEquity();
        int month = g.getMonth();
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            if (c == Equity.BANK) continue;
            buybackFilledRun += g.getSectorBooks().get(Equity.COMPANIES[c]).sharesBoughtBack();
            buybackLeftRun += ex.getBuybackBudget(c);
        }
        marketCum.put(month, new double[] {buybackFilledRun, buybackLeftRun, ex.getLifeTurnover()});
        marketCum.remove(month - 13);
        countBubbles(g, month);
        boolean print = month == TARGET_MONTHS;
        for (int m : MARKET_MONTHS) print |= month == m;
        if (!print) return;
        double[] now = marketCum.get(month), before = marketCum.get(month - 12);
        if (before == null) before = new double[3];
        EconomyManager em = g.getEconomyManager();
        double gdp = em.getNationalAccounts().getAnnualGdp();
        double tills = 0;
        for (String s : Sectors.KEYS) tills += Math.max(0, em.getSectorCash(s));
        double abroad = g.getOutwardInvestment().totalLocalValue();
        java.util.List<Double> pb = new java.util.ArrayList<>(), pe = new java.util.ArrayList<>();
        double cap = 0;
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            if (reg.getShares(c) <= 0) continue;
            double mcap = ex.price(c) * reg.getShares(c);
            cap += mcap;
            if (c == Equity.BANK) continue;
            double book = g.getSectorBooks().get(Equity.COMPANIES[c]).equity();
            if (book > 0) pb.add(mcap / book);
            double e = reg.getTrailingIncome(c);
            if (e > 0) pe.add(mcap / e);
        }
        java.util.Collections.sort(pb);
        java.util.Collections.sort(pe);
        out.printf("MARKET m%-4d tills %.2fx GDP abroad %.2fx | buybacks a year filled %,.0f left resting %,.0f | P/B %s | P/E %s | turnover %.1f%% of cap a year%n",
                month, gdp > 0 ? tills / gdp : Double.NaN, gdp > 0 ? abroad / gdp : Double.NaN,
                now[0] - before[0], now[1] - before[1], spread(pb), spread(pe),
                cap > 0 ? (now[2] - before[2]) / cap * 100 : Double.NaN);
    }

    /* ---- EM2: the bubbles, and the world's short (Jerus, 2026-10-29: "last traded is 448k but current bids are 4k") ---- */
    /** A share's last trade this many times its best bid, or its quote this many times its fair value, is a bubble month. */
    static final double BUBBLE_RATIO = 10;
    /** Per company, the company-months a last trade stood over BUBBLE_RATIO times the best bid, and the quote over BUBBLE_RATIO times fair value: the months, the spell running now and the longest. */
    static int[] lastMonths, lastSpell, lastLongest, quoteMonths, quoteSpell, quoteLongest;

    static void countBubbles(Game g, int month) {
        Exchange ex = g.getExchange();
        int n = Equity.COMPANIES.length;
        if (lastMonths == null) {
            lastMonths = new int[n]; lastSpell = new int[n]; lastLongest = new int[n];
            quoteMonths = new int[n]; quoteSpell = new int[n]; quoteLongest = new int[n];
        }
        for (int c = 0; c < n; c++) {
            double last = ex.lastTrade(c), bid = ex.bestBid(c), quote = ex.price(c), fair = ex.fair(c);
            boolean lastBubble = last > 0 && bid > 0 && last > BUBBLE_RATIO * bid;
            boolean quoteBubble = quote > 0 && fair > 0 && quote > BUBBLE_RATIO * fair;
            lastSpell[c] = lastBubble ? lastSpell[c] + 1 : 0;
            quoteSpell[c] = quoteBubble ? quoteSpell[c] + 1 : 0;
            if (lastBubble) lastMonths[c]++;
            if (quoteBubble) quoteMonths[c]++;
            lastLongest[c] = Math.max(lastLongest[c], lastSpell[c]);
            quoteLongest[c] = Math.max(quoteLongest[c], quoteSpell[c]);
        }
        if (month != TARGET_MONTHS) return;
        out.printf("BUBBLES m%d company-months: a last trade over %.0fx the best bid %s | the quote over %.0fx fair value %s | the bank's own shares, apart: last trade %d, quote %d%n",
                month, BUBBLE_RATIO, mostOf(lastMonths, lastLongest), BUBBLE_RATIO, mostOf(quoteMonths, quoteLongest),
                lastMonths[Equity.BANK], quoteMonths[Equity.BANK]);
        out.printf("SHORTS m%d: asks posted %d company-months, %,.0f shares sold short for %,.0f, %,.0f covered for %,.0f, a short open %d company-months, "
                        + "%d margin calls, %d recalls | lending fees paid %,.0f, dividends paid on what was short %,.0f%n",
                month, ex.getLifeShortAsks(), ex.getLifeShortSold(), ex.getLifeShortSoldValue(), ex.getLifeShortCovered(), ex.getLifeShortCoveredValue(),
                ex.getLifeShortMonths(), ex.getLifeMarginCalls(), ex.getLifeRecalls(), ex.getLifeLendingFees(), g.getEquity().getLifetimeShortPays());
    }

    /** The company-months in all (the bank's own apart), and the company with the most of them and its longest spell. */
    static String mostOf(int[] months, int[] longest) {
        int total = 0, top = -1;
        for (int c = 0; c < months.length; c++) {
            if (c == Equity.BANK) continue;
            total += months[c];
            if (months[c] > 0 && (top < 0 || months[c] > months[top])) top = c;
        }
        return top < 0 ? "none" : String.format("%d (most %s %d, its longest spell %d)", total, Equity.COMPANIES[top], months[top], longest[top]);
    }

    /** Lowest, median and highest of a sorted list, or "none". */
    static String spread(java.util.List<Double> v) {
        if (v.isEmpty()) return "none";
        return String.format("%.2f/%.2f/%.2f (%d)", v.get(0), v.get(v.size() / 2), v.get(v.size() - 1), v.size());
    }

    /** Every overdraft forgiven over the run: the backstop's, the one path left that forgives (round 4's cash-flow test forgave too; since round 5 it lends the rest as interim financing). */
    static double forgivenTotal(EconomyManager em) {
        double t = 0;
        for (String s : Sectors.KEYS) t += em.getOverdraftForgivenTotal(s);
        return t;
    }

    /** The share of a list's entries over a line, percent. */
    static double shareOver(java.util.List<Double> v, double line) {
        if (v.isEmpty()) return 0;
        int n = 0;
        for (double x : v) if (x > line) n++;
        return 100.0 * n / v.size();
    }

    static void bankYear(Game g) {
        Bank bk = g.getBank();
        long pop = g.getPopulationManager().getPopulation();
        // -Dplaytest.capital=true (0.7.8): a line for every month the bank
        // provided or wrote anything off, and every five years - the trace the
        // batch's capital target was measured with (Bank.MAX_BUFFER).
        if (Boolean.getBoolean("playtest.capital") && (Math.abs(bk.provisions()) > 1 || bk.getWriteOffs() > 1 || g.getMonth() % 60 == 0)) {
            out.printf("CAP m%d br %.0f eq %,.0f book %,.0f sect %,.0f hh %,.0f rwa %,.0f wo %,.0f prov %,.0f allow %,.0f used %,.0f worst %.4f trail %.4f tgt %.4f ratio %.4f prime %.4f stance %s watched %s%n",
                    g.getMonth(), bk.getBranches(), bk.equity(), bk.getBook(), bk.getSectorBook(), bk.getHouseholdBook(), bk.getWeightedBook(),
                    bk.getWriteOffs(), bk.provisions(), bk.getAllowance(), bk.getAllowanceUsed(), bk.getWorstLossRate(), bk.trailingLossRate(),
                    bk.capitalTarget(), Math.min(99, bk.capitalRatio()), bk.prime(g.getDebtManager().getPolicyRate()), bk.payoutStance(), bk.getSectorsWatched());
        }
        // ...and a line for every month it went under, with the month's flows:
        // what took it there (the held-10 stress runs were read with this).
        // (The hole since 0.7.14 is the bank's own record of it: nothing absorbs it any more.)
        if (Boolean.getBoolean("playtest.capital") && bk.getShortfallThisMonth() > 0) {
            out.printf("FAIL m%d br %.0f open %,.0f hole %,.0f | interest %,.0f trading %,.0f pbt %,.0f net %,.0f | prov %,.0f wo %,.0f used %,.0f allow %,.0f | div %,.0f bought %,.0f issued %,.0f | payroll %,.0f upkeep %,.0f | book %,.0f rwa %,.0f failures %d | securities %,.0f mark %,.0f%n",
                    g.getMonth(), bk.getBranches(), bk.getOpeningEquity(), bk.getShortfallThisMonth(),
                    bk.getInterestEarned(), bk.getTradingIncome(), bk.getProfitLastMonth(), bk.getNetIncome(),
                    bk.provisions(), bk.getWriteOffs(), bk.getAllowanceUsed(), bk.getAllowance(),
                    bk.getDividendsPaid(), bk.getSharesBoughtBack(), bk.getSharesIssued(),
                    bk.getPayroll(), bk.getUpkeep(), bk.getBook(), bk.getWeightedBook(), bk.getFailures(),
                    bk.getSecurities(), bk.getMarkChange());
        }
        countDefaults(g);
        countRound4(g);
        countMarket(g);
        countRound6(g);
        countRound7(g);
        countPriceAndPlant(g);
        countCapitalLimits(g);
        countMortgages(g);
        countLeverage(g);
        countBonds(g);
        countFuel(g);
        // -Dplaytest.defaults=true (0.7.8): every month the bank failed, a
        // sector went under whole, or the provision took a quarter of the
        // equity it opened with - and the sectors behind it: what each owes
        // against what it owns, its default rate, what the month wrote off
        // (the slice and the backstop apart) and what its book holds.
        if (Boolean.getBoolean("playtest.defaults")) {
            BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
            boolean whole = false;
            for (String s : cr.sectors()) whole |= cr.wasRestructuredThisMonth(s);
            double open = bk.getOpeningEquity();
            if (bk.getShortfallThisMonth() > 0 || whole || (open > 0 && bk.provisions() > .25 * open)) {
                StringBuilder sb = new StringBuilder();
                for (String s : cr.sectors()) {
                    double owed = cr.getPrincipal(s), wo = cr.getWrittenOffThisMonth(s);
                    if (owed <= 0 && wo <= 0 && bk.getSectorAllowance(s) <= 0) continue;
                    if (bk.getStage(s) < 2 && wo < .01 * Math.max(1, open) && !cr.wasRestructuredThisMonth(s)) continue;
                    sb.append(String.format(" | %s owes %,.0f qL %.2f assets %,.0f L %.2f pd %.3f %s %,.0f allow %,.0f",
                            cut(s, 6), owed, cr.getQuarterLeverage(s), cr.getAssets(s),
                            cr.getAssets(s) > 0 ? owed / cr.getAssets(s) : Double.POSITIVE_INFINITY,
                            cr.getDefaultRate(s), cr.wasRestructuredThisMonth(s) ? "WHOLE" : "slice", wo,
                            bk.getSectorAllowance(s)));
                }
                out.printf("DEF m%d %s eq open %,.0f -> %,.0f | wo %,.0f prov %,.0f allow %,.0f (open %,.0f) | book %,.0f rwa %,.0f%s%n",
                        g.getMonth(), bk.getShortfallThisMonth() > 0 ? "FAILED" : whole ? "whole" : "provision",
                        open, bk.equity(), bk.getWriteOffs(), bk.provisions(), bk.getAllowance(), bk.getOpeningAllowance(),
                        bk.getBook(), bk.getWeightedBook(), sb);
            }
        }
        if (yrMonths == 0) {
            yrOpenEquity = bk.getOpeningEquity();
            yrOpenPop = pop;
            yrFailuresOpen = bk.getFailures();
        }
        double w = bk.getWeightedBook();
        yrRatio += w > 0 ? Math.min(10, bk.capitalRatio()) : 10;
        yrTarget += bk.capitalTarget();
        yrNet += bk.getNetIncome();
        yrProv += bk.provisions();
        yrBook += bk.getSectorBook() + bk.getHouseholdBook();
        yrDiv += bk.getDividendsPaid();
        yrBuyback += bk.getSharesBoughtBack();
        yrIssued += bk.getSharesIssued();
        if (bk.isInsolvent()) yrFrozen++;
        if (bk.getBranches() > 0) yrBranchMonths++;
        yrMonths++;
        runDividends += bk.getDividendsPaid();
        runBuybacks += bk.getSharesBoughtBack();
        runIssued += bk.getSharesIssued();
        runProvisions += bk.provisions();
        runWrittenOff += bk.getWriteOffs();
        runLoanMonths += bk.getSectorBook() + bk.getHouseholdBook();
        if (bk.getBranches() > 0 && !bk.isInsolvent()) {
            if (bk.lendsOnlyToKeepBorrowersGoing()) keepGoingMonths++;
            else if (!Double.isInfinite(bk.lendingGrowthLimit())) rationedMonths++;
            switch (bk.payoutStance()) {
                case REBUILDING -> rebuildingMonths++;
                case PAYING -> payingMonths++;
                case RETURNING -> returningMonths++;
                default -> { }
            }
        }
        if (yrMonths < 12) return;
        boolean grew = pop > yrOpenPop && bk.getFailures() == yrFailuresOpen && yrFrozen == 0
                && yrBranchMonths == 12;
        double avgBook = yrBook / 12;
        bankYears.add(new double[]{
                g.getMonth(), grew ? 1 : 0,
                yrRatio / 12, yrTarget / 12,
                yrOpenEquity > 0 ? yrNet / yrOpenEquity : Double.NaN,
                avgBook > 0 ? yrProv / avgBook : Double.NaN,
                yrNet > 0 ? yrDiv / yrNet : Double.NaN,
                yrDiv, yrBuyback, yrIssued,
                yrOpenEquity > 0 ? yrBuyback / yrOpenEquity : Double.NaN });
        yrMonths = 0;
        yrRatio = yrTarget = yrNet = yrProv = yrBook = yrDiv = yrBuyback = yrIssued = 0;
        yrFrozen = 0;
        yrBranchMonths = 0;
    }

    /** The median, least and most of one column over the growth years, as "m% (lo-hi%)". */
    static String yearSpread(int col, double scale) {
        java.util.List<Double> v = new java.util.ArrayList<>();
        for (double[] y : bankYears) if (y[1] > 0 && Double.isFinite(y[col])) v.add(y[col]);
        if (v.isEmpty()) return "n/a";
        java.util.Collections.sort(v);
        int n = v.size();
        double med = n % 2 == 1 ? v.get(n / 2) : (v.get(n / 2 - 1) + v.get(n / 2)) / 2;
        return String.format("%.2f%% (%.2f to %.2f%%)", med * scale, v.get(0) * scale, v.get(n - 1) * scale);
    }

    /** The dial's stop before 0.7.2, for counting the months the uncapped dial spends past it. */
    static final double OLD_DIAL_STOP = .25;

    /** The median of a path, or zero for an empty one. */
    static double median(java.util.List<Double> path) {
        if (path.isEmpty()) return 0;
        double[] sorted = path.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        int n = sorted.length;
        return n % 2 == 1 ? sorted[n / 2] : (sorted[n / 2 - 1] + sorted[n / 2]) / 2;
    }
    static int worstCrimeMonth = 0;
    static double lastSickRate = 0;
    /**
     * DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129; BuildingManager): the
     * months a month ended with anybody unburied, and the months the advance
     * served the city's death care first - the first and the last of them.
     */
    static int monthsUnburied = 0, monthsDeathCareFirst = 0, firstDeathCareFirst = 0, lastDeathCareFirst = 0;
    /**
     * THE BUILDERS' OWN DEPOTS FIRST (0.7.130; BuildingManager): the months the
     * advance served a depot on site off the top of the month - the first and
     * the last of them, those with the death care beside it, and the points the
     * depots got over what the crews' rule would have given them.
     */
    static int monthsBuildersFirst = 0, firstBuildersFirst = 0, lastBuildersFirst = 0, monthsBothFirst = 0;
    /**
     * THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2; BuildingManager): the
     * months water was short, those with a works of the city's on site, the
     * months the advance served works first - the first and the last of them -
     * and the points they got over what the crews' rule would have given them.
     */
    static int monthsWaterShort = 0, monthsWaterShortOnSite = 0, monthsWaterFirst = 0, firstWaterFirst = 0, lastWaterFirst = 0;
    static double waterFirstPoints = 0;
    static double buildersFirstPoints = 0;
    static double workLostToIllness = 0;
    static int monthsObserved = 0;
    static double totalDepartures = 0;
    static double totalArrivals = 0;

    /**
     * The city's money's factor if the moneys reformed themselves at the open of `month` (CUR1: Game.reformTheMoneys(), the month's first
     * act), else 1. A redenomination restates the last close in the new unit, as a real ledger does, so a close kept from the month before is
     * divided by it before the open is chained to it.
     */
    static double reformedBy(Game g, int month) {
        MoneyReform.Reform r = g.getMoneyReform().getLast();
        return r != null && r.month() == month && r.cityZeros() > 0 ? Math.pow(10, r.cityZeros()) : 1;
    }

    /** M0 at the last audit, so the next can say what it moved by. NaN until the first. */
    static double lastM0 = Double.NaN;

    /* -------------------------------------------------------------------
       THE CONSERVATION LAWS, ON EVERY MONTH OF THE RUN (GT1, 2026-11-02)

       Three claims that hold of any city in any month - the food law, and
       the electricity and water the utilities book against what the sectors
       were billed - which ConservationCheck used to assert on a 156-month city
       of its own, founded and played only to be read. Jerus (GT1, item 3): a
       claim that must hold in every city every month "is asserted on the
       playtest's months rather than in a city of a harness's own". They are
       reads of a month already played; nothing here changes the game.

       The food law needs the stock at the START of the month, and the player
       acts between months (builds, demolishes, reloads), so run() takes the
       opening stock right before it simulates the month rather than reading
       the month before's close. A month in which the industry sector has no
       bread line is not a case.
       ------------------------------------------------------------------- */

    /** The bread in the industry's shed before the month about to be audited ran; NaN when none is waiting. Set by run(), taken once by conservation(). */
    static double breadOpening = Double.NaN;
    /** Months the food law was checked, the bread made and sold over them, and the range the closing stock covered. */
    static int foodMonths = 0;
    static double breadMadeRun = 0, breadSoldRun = 0;
    static double breadLow = Double.POSITIVE_INFINITY, breadHigh = Double.NEGATIVE_INFINITY;
    /** Months the utility had draw nobody is invoiced for - the premise of the electricity law. */
    static int unbilledMonths = 0;
    /**
     * The floor of the band the median modern year's homes' power must land in, as a share of the households' spending (PW8, the
     * orchestrator's call (C), 2026-12-08, 13:56 and 17:30: the median year, the typical home, is what the band is about). The floor is
     * lowered for the draw alone: 212-365 kWh a home a month in 1999-2024 on the paths measured (PW8 notes, 7 and 8) against a real home's
     * 899 (EIA 2022), a quarter to two fifths of it. When HDY1
     * makes the draw real the band returns to every year at 2-4% (HDY1's row).
     */
    static final double HOMES_POWER_SHARE_LOW = 0.01;
    /**
     * The ceiling of that band, the real one: the CEX puts electricity at 2.3% of a consumer unit's spending (BLS, Consumer
     * Expenditures in 2023: $1,754 of $77,280). Asserted on the median modern year, not on each: one path's homes drew 321-365 kWh a month
     * where another's drew 212-273, and the years parted from 1.83-3.73% to 3.19-5.47% on the draw alone (PW8 notes, 8), a spread the
     * ceiling sat inside. Before 1970 the share may run higher, the homes drawing a modern home's kW from the founding (HDY1, queued:
     * 311-373 kWh a household a month before 1950, 7 to 16 times a US home's).
     */
    static final double HOMES_POWER_SHARE_HIGH = 0.04;
    /**
     * The hard ceiling no single modern year may pass: the highest national average electricity share of households' consumption Eurostat
     * records, Bulgaria's 87.14 per mille in 2004 (HICP item weights, prc_hicp_inw, CP0451 electricity, 37 countries and 7 EU, euro area
     * and EEA aggregates, 1996-2025; the price crisis's highest Sweden's 70.50 in 2023, Norway's 58.25 in 2022; the euro area's 31.36 in
     * 2023). The guard against what PW8 was built to stop: the shortage price passed through to the homes, 25-33% of their spending
     * (HomePowerCheck 10).
     */
    static final double HOMES_POWER_SHARE_CEILING = 0.08714;
    /** The modern years the band is asserted in, the first and the last (the span the orchestrator named, 1999-2024). */
    static final int HOMES_POWER_FROM = 1999, HOMES_POWER_TO = 2024;
    /** A real home's draw, kWh a month: a US residential customer's 10,791 kWh in 2022, 899 a month (EIA). The share at it is printed, not asserted. */
    static final double REAL_HOME_KWH_MONTH = 899;
    /**
     * PW8: by calendar year, the households' homes' power, their spending, the months played of the year, and what the share is made of
     * (homesPowerShare()): the kWh billed, the households (a month's count, summed), the months the tariff's rule stood at a plant's offer,
     * the cost of service as kept and the kWh delivered, the tariff (summed).
     */
    static final java.util.TreeMap<Integer, double[]> homesPowerByYear = new java.util.TreeMap<>();
    /** PW8: by calendar year, the months each plant was the dearest that ran, the plant a home's kWh was priced at (homesPowerShare()). */
    static final java.util.TreeMap<Integer, Map<String, Integer>> homesPricedAt = new java.util.TreeMap<>();
    /** PW1-W (REV-PW1-W 1): months the sea delivered water, the months it delivered under SEA_MARGIN_SHARE of its output (its power spread over
     *  the water served), the months it was under a tenth of the water served, and its smallest share of the water served. */
    static int seaMonths = 0, seaIdleMonths = 0, seaSmallMonths = 0;
    static double seaShareLow = Double.POSITIVE_INFINITY;

    /* ===== THE HOUSEHOLDS' OWN LINES, HELD AT NOUGHT (HL2, 2026-12-10) =====

       HL1 named nine faults of the model's as the households' own lines and bounded them here over the run (a table of the nine and
       a bound on each, OWN_BOUND_*), because two of them cancelled by construction and the residual could not see them grow. HL2
       mended them: what no household paid is a credit note on the sellers, the public wages, the pensions and the wage tax are
       handed on as the strike read them, the census strands and makes nothing, and a bond's record follows its cells. What is left
       of own names a row handed money with nobody in it to settle, which no measured city has had, and audit() holds it at nought
       every month, within the residual's own tolerance. The table and its bounds are deleted.
       ================================================================== */

    /**
     * The households' own lines are nought (HL2), each of them and not only their sum: within a cent, or a part in ten million of what
     * moved, as the residual is. REV-HL2: the signed sum lets an income handed to nobody (- UnsettledIncome) and a rent or a fee
     * charged to nobody (+ UnsettledRent, + UnsettledFees) cancel, which is how HL1's header said two of its nine hid; MoneyFixtures
     * shows the sum blind to them (section 18).
     */
    static boolean ownIsNought(MoneyAudit.Households hh) {
        for (String line : MoneyAudit.OWN_LINES) {
            if (!isNought(Math.abs(hh.figure(line)), hh)) return false;
        }
        return isNought(Math.abs(hh.own), hh);
    }

    /** A figure of the households' identity within its tolerance: a cent, or a part in ten million of what moved. */
    private static boolean isNought(double figure, MoneyAudit.Households hh) {
        return figure <= MoneyAudit.CENT || figure / Math.max(1, hh.moved()) <= 1e-7;
    }

    /** The households' close the last audit() read, for the next month's open to be chained to it (HL2, item 5). */
    static MoneyAudit.Households chainLast = MoneyAudit.Households.NONE;

    /** What the playtest's own acts handed the households since the last close: a demolition's land payment to the owners (HL2, chainOpen()). */
    static double chainActs = 0;

    /**
     * The households' open is their last close (HL2, item 5), within the residual's tolerance: between the strike that closed a
     * month and the next press's open no money of theirs moves but what the player does. The one act of the playtest's that
     * moves it is the demolition every nineteenth stop, whose land payment reaches the owners of the homes lost
     * (HomeMarket.destroyed()); run() counts what it handed them (chainActs) and the gap is read without it. Before HL2 the
     * restrike between the two moved the pensions and the tax bands the open read, so the households were handed money nobody
     * paid, in a gap no window saw. A month audit() reads twice is chained once; a month that does not follow the last read is
     * not chained.
     */
    static void chainOpen(int month, MoneyAudit.Households hh) { chainOpen(month, hh, 1, 1); }

    /** ...with the last close restated in a new unit: `by` is the city's money's factor if it reformed at this month's open (reformedBy()). */
    static void chainOpen(int month, MoneyAudit.Households hh, double by, double unit) {
        if (hh == MoneyAudit.Households.NONE || hh == chainLast) return;
        MoneyAudit.Households last = chainLast;
        chainLast = hh;
        double acts = chainActs;
        chainActs = 0;
        if (last == MoneyAudit.Households.NONE || hh.month != last.month + 1) return;
        double gap = hh.before - (last.after + acts) / by;
        // ...the cent and the floor under the move in founding money (REV-CUR1 11; `unit` the city's, Denomination.getUnit()): the same real size in every unit.
        if (Math.abs(gap) * unit > MoneyAudit.CENT && Math.abs(gap) / Math.max(1 / unit, hh.moved()) > 1e-7) {
            flag(month, "the households' open is not their last close",
                    String.format("month %d closed at %,.2f, month %d opened at %,.2f: %,.2f between", last.month, last.after,
                            hh.month, hh.before, gap) + "\n" + hh.detail, Math.abs(gap));
        }
    }

    /** The finding when the median modern year's homes' power is outside HOMES_POWER_SHARE_LOW to HOMES_POWER_SHARE_HIGH. */
    static final String HOMES_POWER_MEDIAN_OUTSIDE = "the median modern year's homes' power is outside its band of the households' spending (PW8)";
    /** The finding for each modern year whose homes' power is over HOMES_POWER_SHARE_CEILING. */
    static final String HOMES_POWER_OVER_CEILING = "a modern year's homes' power is over the highest national share of the households' spending (PW8)";

    /** The median of the shares given (the mean of the middle two when they are even in number); NaN when none. */
    static double homesPowerMedian(java.util.Collection<Double> shares) {
        if (shares.isEmpty()) return Double.NaN;
        double[] s = shares.stream().mapToDouble(Double::doubleValue).sorted().toArray();
        int n = s.length;
        return n % 2 == 1 ? s[n / 2] : (s[n / 2 - 1] + s[n / 2]) / 2;
    }

    /**
     * What the band finds in the whole modern years' shares, each year's share by its year (PW8, the orchestrator's call of 17:30): the
     * median year outside HOMES_POWER_SHARE_LOW to HOMES_POWER_SHARE_HIGH, one finding, and each year over HOMES_POWER_SHARE_CEILING,
     * one each. None when there are no years. HomePowerCheck 10 judges the paths by it.
     */
    static List<HomesPowerFinding> homesPowerFindings(java.util.SortedMap<Integer, Double> modernShares) {
        List<HomesPowerFinding> found = new ArrayList<>();
        if (modernShares.isEmpty()) return found;
        double median = homesPowerMedian(modernShares.values());
        if (median < HOMES_POWER_SHARE_LOW || median > HOMES_POWER_SHARE_HIGH)
            found.add(new HomesPowerFinding(HOMES_POWER_MEDIAN_OUTSIDE, String.format("the median of %d year(s) %.2f%%, the band %.0f-%.0f%%",
                    modernShares.size(), median * 100, HOMES_POWER_SHARE_LOW * 100, HOMES_POWER_SHARE_HIGH * 100), median));
        for (Map.Entry<Integer, Double> e : modernShares.entrySet())
            if (e.getValue() > HOMES_POWER_SHARE_CEILING)
                found.add(new HomesPowerFinding(HOMES_POWER_OVER_CEILING, String.format("%d: %.2f%%, the ceiling %.2f%%", e.getKey(),
                        e.getValue() * 100, HOMES_POWER_SHARE_CEILING * 100), e.getValue()));
        return found;
    }

    /** One finding of the homes' power band: its label, its detail, and the share it is about (the median's, or the year's). */
    record HomesPowerFinding(String what, String detail, double share) {}

    /**
     * The homes' power as a share of the households' spending, year by year (PW8, the orchestrator's call (C), restated at 17:30): the
     * whole modern years' (HOMES_POWER_FROM to HOMES_POWER_TO) findings by homesPowerFindings(), and the line that prints each decade's
     * year and every modern one. Called once, at the end, before the findings are printed and counted.
     */
    static void homesPowerShare(PrintStream out, int endMonth) {
        StringBuilder years = new StringBuilder();
        java.util.TreeMap<Integer, Double> modernShares = new java.util.TreeMap<>();
        for (Map.Entry<Integer, double[]> e : homesPowerByYear.entrySet()) {
            int year = e.getKey();
            double[] v = e.getValue();
            double share = v[1] > 0 ? v[0] / v[1] : 0;
            boolean inModern = year >= HOMES_POWER_FROM && year <= HOMES_POWER_TO;
            if (year % 10 == 0 || inModern) years.append(String.format(" %d %.2f%%", year, share * 100));
            if (inModern && v[2] >= 12) modernShares.put(year, share);   // a whole calendar year only
        }
        for (HomesPowerFinding f : homesPowerFindings(modernShares)) flag(endMonth, f.what(), f.detail(), f.share());
        int over = 0;
        for (double s : modernShares.values()) if (s > HOMES_POWER_SHARE_CEILING) over++;
        out.printf("  the homes' power as a share of the households' spending (PW8, call (C)): %,d whole modern year(s) %d-%d, the median %.2f%% (its band %.0f-%.0f%%),"
                        + " %,d over the highest national share %.2f%%; by year:%s%n", modernShares.size(), HOMES_POWER_FROM, HOMES_POWER_TO,
                homesPowerMedian(modernShares.values()) * 100, HOMES_POWER_SHARE_LOW * 100, HOMES_POWER_SHARE_HIGH * 100, over,
                HOMES_POWER_SHARE_CEILING * 100, years);
        // what a modern year's share is made of: the kWh a home, the kWh its whole spending buys at the tariff, the share a real home's
        // draw would pay at it (REAL_HOME_KWH_MONTH, printed for HDY1, asserted nowhere), the tariff over the cost of service as kept a
        // kWh, the plants' capital and repairs let in, their share of the plants' cost of service and of what stands, and the dearest
        // plant that ran (an observation since the tariff is the cost of service)
        StringBuilder makeUp = new StringBuilder();
        for (Map.Entry<Integer, double[]> e : homesPowerByYear.entrySet()) {
            int year = e.getKey();
            double[] v = e.getValue();
            if (year < HOMES_POWER_FROM || year > HOMES_POWER_TO || v[2] < 12 || v[4] <= 0) continue;
            double tariff = v[8] / v[2], kept = v[7] > 0 ? v[6] / v[7] : 0;
            Map.Entry<String, Integer> most = null;
            for (Map.Entry<String, Integer> p : homesPricedAt.getOrDefault(year, Map.of()).entrySet())
                if (most == null || p.getValue() > most.getValue()) most = p;
            double spendingAHome = v[1] / v[4];
            makeUp.append(String.format("%n     %d %.2f%%: %,.0f kWh a home a month of the %,.0f its spending buys at the tariff; a real home's draw %.2f%%;"
                    + " the tariff %.2fx the kept cost a kWh; the plants' capital %.0f%% of their cost of service, %.0f%% of it let in;"
                    + " a plant ran %.0f of %.0f months, the dearest most often %s (%d)", year, v[1] > 0 ? v[0] / v[1] * 100 : 0, v[3] / v[4],
                    tariff > 0 ? spendingAHome / tariff : 0, spendingAHome > 0 ? tariff * REAL_HOME_KWH_MONTH / spendingAHome * 100 : 0,
                    kept > 0 ? tariff / kept : 0, v[9] > 0 ? v[10] / v[9] * 100 : 0, v[11] > 0 ? v[10] / v[11] * 100 : 100,
                    v[5], v[2], most == null ? "nothing" : most.getKey(), most == null ? 0 : most.getValue()));
        }
        out.printf("  ...what a modern year's share is made of (a real home draws %,.0f kWh a month, EIA 2022):%s%n", REAL_HOME_KWH_MONTH, makeUp);
    }

    static final String FOOD_BROKEN = "food was not conserved";
    static final String POWER_BROKEN = "the utility's electricity revenue is not what the sectors and the households' homes were charged";
    static final String WATER_BROKEN = "the water utility's revenue is not what the sectors were charged";

    static void conservation(Game g, int month) {

        /*
         * FOOD. Opening stock + what was made - what was written off - what was
         * sold at home = closing stock, to a few ulps. What went INTO the shed,
         * not what the income statement said was made; the export-bound share
         * leaves FROM THE LINE and never passes through the shed (Sector.produceStock),
         * so it is counted by the sector and is not a term in the shed's law.
         * The failure that motivated it was a steady leak - stock pinned at
         * capacity while sales were booked against it - which one month alone
         * reads as a warehouse that happens to be full.
         */
        Sector industry = g.getSectors().industry();
        Sector.Output bread = industry.outputRow(Good.BREAD);
        double opening = breadOpening;
        breadOpening = Double.NaN;
        if (bread != null && !Double.isNaN(opening)) {
            double closing = industry.getStock(Good.BREAD);
            double expected = opening + bread.produced - bread.writtenOff - bread.soldLocal;
            double gap = Math.abs(expected - closing);
            foodMonths++;
            breadMadeRun += bread.produced;
            breadSoldRun += bread.soldLocal;
            breadLow = Math.min(breadLow, Math.round(closing));
            breadHigh = Math.max(breadHigh, Math.round(closing));
            if (gap > 1e-6) {
                flag(month, FOOD_BROKEN, String.format(
                        "opening %,.6f + made %,.6f - written off %,.6f - sold %,.6f = %,.6f, but the shed holds %,.6f",
                        opening, bread.produced, bread.writtenOff, bread.soldLocal, expected, closing), gap);
            }
        }

        /*
         * ELECTRICITY AND WATER. The utility's revenue is exactly what the
         * sectors were charged, to a ten-thousandth. The unbilled draw (houses,
         * roads, the water plant, the city's own yards) is real and deliberate;
         * what must never happen again is the utility BOOKING it as revenue,
         * which made 73% of a city's power bill money from nowhere.
         * ...and since PW8 what the households were billed for their homes'
         * power, which they pay the utility themselves (HomePower).
         */
        UtilitiesHandler uh = g.getServicesManager().getUtilitiesHandler();
        double powerCharged = 0, waterCharged = 0;
        for (Sector s : g.getSectors().all()) {
            Sector.Statement st = s.statement();
            powerCharged += st.electricity;
            waterCharged += st.water;
        }
        // ...and the homes' power the cells paid (HL2, REV-HL2): the share a cell could not fund the utility never booked, its own write-off.
        powerCharged += g.getHouseholdBalance().getLastPowerPaid();
        double powerGap = Math.abs(uh.getElectricityRevenue() - powerCharged);
        if (powerGap > .0001) {
            flag(month, POWER_BROKEN, String.format("revenue %,.6f, charged %,.6f",
                    uh.getElectricityRevenue(), powerCharged), powerGap);
        }
        double waterGap = Math.abs(uh.getWaterRevenue() - waterCharged);
        if (waterGap > .0001) {
            flag(month, WATER_BROKEN, String.format("revenue %,.6f, charged %,.6f",
                    uh.getWaterRevenue(), waterCharged), waterGap);
        }
        if (uh.getUnbilledElectricityDraw() > 0) unbilledMonths++;
        // PW8 (call (C)): the homes' power and the households' spending, by calendar year, for the modern years' band (homesPowerShare()).
        int homesYearNo = CityCalendar.yearOf(g.getMonth());
        double[] homesYear = homesPowerByYear.computeIfAbsent(homesYearNo, k -> new double[12]);
        double homesPower = Math.max(0, g.getHouseholds().getPower()), homesTariff = g.getHomePower().rateCase().tariff();
        homesYear[0] += homesPower;
        homesYear[1] += Math.max(0, g.getHouseholds().getSpending());
        homesYear[2]++;
        if (homesTariff > 0) homesYear[3] += homesPower / homesTariff;
        homesYear[4] += g.getFamilies().totalHouseholds();
        if (uh.isTariffAtOffer()) homesYear[5]++;
        homesYear[6] += uh.getCostOfServiceBeforeScarcity();
        homesYear[7] += uh.getDeliveredKwh();
        homesYear[8] += homesTariff;
        // ...and the cost of service's plants (2026-12-09): their month, their capital and repairs let in, and all of them standing.
        UtilitiesHandler.PlantCosts plantCosts = uh.getStruckPlantCosts();
        double plantCapital = plantCosts == null ? 0 : plantCosts.capital() + plantCosts.repairs();
        homesYear[9] += uh.getPlantsCostOfService();
        homesYear[10] += uh.getUsefulShare() * plantCapital;
        homesYear[11] += plantCapital;
        String pricedAt = uh.getDearestPlant();
        homesPricedAt.computeIfAbsent(homesYearNo, k -> new java.util.TreeMap<>()).merge(pricedAt == null ? "the kept cost" : pricedAt, 1, Integer::sum);
        UtilitiesHandler.WaterDraw sea = uh.getLatestWaterDraw();
        if (sea != null && sea.seaDelivered() > 0) {
            double served = sea.landDelivered() + sea.seaDelivered();
            seaMonths++;
            if (sea.seaDelivered() < UtilitiesHandler.SEA_MARGIN_SHARE * sea.seaOutput()) seaIdleMonths++;
            if (sea.seaDelivered() < .1 * served) seaSmallMonths++;
            seaShareLow = Math.min(seaShareLow, sea.seaDelivered() / served);
        }
    }

    /* ===== THE PARTNERS' MONTH AND THE ACCOUNTS', AND THE INVESTORS' COUNT OF MATERIALS, ON EVERY MONTH OF THE RUN (TPF1 and MTI1, 2026-12-02) =====

       TPF1. The partners' month (PartnerTrade, tallied at the end of the month from the markets' fills) and the balance of payments' (ForeignAccounts, off the
       statements struck at the start of it) are two months and two things: TradeFoot bridges them, each side to the cent, and PartnersCheck.bridgeFails() is the
       law. It is a claim about any city in any month, so it is held on the playtest's months rather than on a fixture's, in two windows kept apart: the young
       town (months up to YOUNG_TOWN_MONTHS) and the big city (the last BIG_CITY_MONTHS months of the run), since what fires in one need not fire in the other.

       MTI1. The investors count a good's demand from the market's take (GoodsMarket.getTakenHistory(), newest last), the larger of the ask and the fills, so every
       unit Construction buys abroad is in it; PartnerTrade's imports are the units the city bought of the world. Over a window the take sums to at least the imports
       less the window's last month's (the take is the month's, closed as the month turns), and BusinessInvestment.forecastTerms().book() says in how many months the
       builders' book, not the take, held the Materials investors' forecast down. Reads of a month already played; nothing here changes the game.
       ===== */

    /** The young town's months (TPF1): months 1 to this one. */
    static final int YOUNG_TOWN_MONTHS = 240;
    /** The big city's months (TPF1): this many, ending at the run's last (TARGET_MONTHS). */
    static final int BIG_CITY_MONTHS = 400;
    /** The units a month's float sums may part by in MTI1's comparison, a month at a time: a whole unit's ten-thousand-millionth. */
    static final double MATERIALS_SLACK = 1e-9;

    /** One window of the run: TradeFoot's bridge kept over it, and the materials' take against what was bought abroad. */
    static final class TradeWindow {
        final PartnersCheck.Bridge bridge = new PartnersCheck.Bridge();
        /** ...and SalesFoot's (CCB1): each sector's goods in the trade record against its books on show, the law across months asked of every sector and side. */
        final SectorStatementCheck.SalesBridge sales = new SectorStatementCheck.SalesBridge();
        /** Months the materials were read in, and of them those the builders' book held the forecast down in. */
        int materialMonths, bookMonths;
        /** Over the months read: the market's newest take, the units bought abroad (PartnerTrade's imports), and the last month's. */
        double take, bought, lastBought;
        private int lastMonth = Integer.MIN_VALUE;

        void see(int month, TradeFoot foot, double unit, double newestTake, double imports, boolean book) {
            if (month == lastMonth) return;
            lastMonth = month;
            bridge.see(foot, unit);
            materialMonths++;
            take += newestTake;
            bought += imports;
            lastBought = imports;
            if (book) bookMonths++;
        }
    }

    static TradeWindow youngTown = new TradeWindow(), bigCity = new TradeWindow();

    /** The month's reads for TPF1 and MTI1, into the window or windows the month is in: see THE PARTNERS' MONTH AND THE ACCOUNTS'. */
    static void partnersMonth(Game g, int month) {
        boolean young = month <= YOUNG_TOWN_MONTHS, big = month > TARGET_MONTHS - BIG_CITY_MONTHS;
        if (!young && !big) return;
        TradeFoot foot = TradeFoot.of(g);
        double unit = g.getDenomination().getUnit();
        GoodsMarket market = g.getMarkets().get(Good.MATERIALS);
        PartnerTrade.Snapshot snap = g.getPartnerTrade();
        BusinessInvestment plans = g.getBusinessInvestment();
        double[] taken = market.getTakenHistory();
        double newest = taken[taken.length - 1];
        double imports = snap == null ? 0 : snap.monthImportUnits(Good.MATERIALS);
        boolean book = plans != null && plans.forecastTerms(g.getSectors().materials(), market).book();
        if (young) youngTown.see(month, foot, unit, newest, imports, book);
        if (big) bigCity.see(month, foot, unit, newest, imports, book);
        // ...and the sectors' goods in the trade record against their books (CCB1): see SalesFoot.
        List<SalesFoot> sales = SalesFoot.of(g);
        if (young) youngTown.sales.see(sales, unit);
        if (big) bigCity.sales.see(sales, unit);
    }

    /** The run's two windows, printed and judged (TPF1, MTI1 and CCB1): called once, at the end, before the findings are printed and counted. */
    static void tradeFootOverTheRun(PrintStream out, int endMonth) {
        out.println("\n--- TPF1, MTI1 and CCB1: the partners' month and the investors' count, and the sectors' goods against the trade record, on the young town and the big city ---\n");
        tradeWindow(out, endMonth, "the young town (months up to " + YOUNG_TOWN_MONTHS + ")", "young town", youngTown, false);
        tradeWindow(out, endMonth, "the big city (the last " + BIG_CITY_MONTHS + " months of the run, after month " + (TARGET_MONTHS - BIG_CITY_MONTHS) + ")", "big city", bigCity, true);
    }

    private static void tradeWindow(PrintStream out, int endMonth, String title, String word, TradeWindow w, boolean servicesExpected) {
        PartnersCheck.Bridge b = w.bridge;
        out.println("  " + title + ": " + b.counts());
        for (String failure : b.failures) out.println("    the law failed: " + failure);
        if (b.acrossFailed > 0) out.println("    the worst miss across months, month " + b.worstAcrossMonth + ": " + b.worstAcrossTerms);
        out.printf("    building materials over %,d month(s): the market's take summed %,.3f; bought abroad %,.3f (PartnerTrade's imports), the last month's %,.3f;"
                + " the builders' book held the investors' forecast in %,d month(s)%n", w.materialMonths, w.take, w.bought, w.lastBought, w.bookMonths);
        if (b.read == 0) {
            flag(endMonth, "TPF1: the bridge was never asked in the " + word, "no month of the window had a partner record and accounts to read: " + b.counts());
        } else if (b.failed > 0) {
            double worst = Math.max(b.worstGap, b.worstAcross);
            flag(b.firstFailure, "TPF1: the partners' month did not bridge to the accounts' in the " + word, b.failed + " of " + b.read + " month(s) failed (the month's own gap in " + b.gapFailed + ", the law across months in " + b.acrossFailed + ": sold "
                    + b.soldAcrossFailed + ", bought " + b.boughtAcrossFailed + "); the worst across months, month " + b.worstAcrossMonth + ": " + b.worstAcrossTerms + "; the first: "
                    + String.join(" | ", b.failures), Double.isNaN(worst) ? 1 : worst);
        }
        if (b.read > 0 && b.timing == 0) {
            flag(endMonth, "TPF1: no month's timing fired in the " + word, "the trade booked after the strike and last month's the accounts took never parted: " + b.counts());
        }
        if (servicesExpected && b.read > 0 && b.services == 0) {
            flag(endMonth, "TPF1: no month's services fired in the " + word, "no month's statements bought or sold abroad without a good behind it: " + b.counts());
        }
        SectorStatementCheck.SalesBridge s = w.sales;
        out.println("    the sectors' goods against the trade record: " + s.counts());
        out.println("      the first first trading month: " + s.example());
        for (String failure : s.failures) out.println("    the sales law failed: " + failure);
        if (s.read == 0 || s.across == 0) {
            flag(endMonth, "CCB1: the bridge was never asked in the " + word, "no two months of the window had the sectors' goods and books to read: " + s.counts());
        } else if (s.failed > 0) {
            flag(s.firstFailure, "CCB1: a sector's goods did not bridge from the trade record to its books in the " + word, s.failed + " of " + s.across + " sector-month(s) asked failed (sold "
                    + s.soldFailed + ", bought " + s.boughtFailed + "); the worst miss, month " + s.worstMonth + ": " + s.worstText + "; the first: " + String.join(" | ", s.failures),
                    Double.isNaN(s.worst) ? 1 : s.worst);
        }
        if (s.across > 0 && s.apart == 0) {
            flag(endMonth, "CCB1: no sector's record and books parted in the " + word, "the sold side's trade record and books never differed by more than a tolerance: " + s.counts());
        }
        double slack = MATERIALS_SLACK * w.materialMonths;
        if (w.take < w.bought - w.lastBought - slack) {
            flag(endMonth, "MTI1: the market's take in the " + word + " was under the building materials bought abroad", String.format(
                    "the take summed %,.6f over %,d month(s), the units bought abroad %,.6f less the last month's %,.6f = %,.6f", w.take, w.materialMonths, w.bought, w.lastBought,
                    w.bought - w.lastBought), w.bought - w.lastBought - w.take);
        }
    }

    /** AW2: actual played months whose land ledger differs from the catalogue footprint, counted without changing play. */
    static int landLedgerMonths, landLedgerDiffMonths, landLedgerWorstMonth;
    static double landLedgerWorstSqFt;

    /** CBK3: count actual posted bids limited by stable cash, once per audited month. */
    static int bankFundingMonths, bankFundingCompletedMonths, deskStableBoundMonths;

    /** WM1: completed months that closed with the window over its collateral as repriced since the settle, and what the settles called, took and left owed. */
    static int windowRepricedMonths, windowCalls, windowCallsOwed;
    static double windowCalled, windowCallsPaid, windowCallsLeft;

    /** The findings the window's settles can raise: the cap's (CBK3's own), and WM1's three on the margin call. */
    static final String WINDOW_LENT_PAST = "the window lent beyond eligible collateral after haircuts",
            WINDOW_CALL_MISSED = "the window's margin call was neither met nor owed",
            WINDOW_CALL_SPARED = "the window's margin call was deferred while reserves could pay it",
            WINDOW_WRITTEN_OFF = "the window's principal moved with no advance and no repayment";

    /* ===== THE WINDOW'S SETTLES, WATCHED (WM1, 2026-11-29)
     *
     * Each settle of the window as it is struck, read beside the central bank and not out of it: what stood before it, the cap on
     * the collateral as it stands that moment (the bank's own books and market, never the lender's capacity, which is what is
     * being audited), and what it left. auditBankFunding() judges them when the month has closed.
     *
     * WHY. The window is held to its collateral when it is struck, and the audit read it at the month's end. What reprices the
     * collateral between the two (a peg's break, the dollar debt's revaluation, a linker's index, the rate's own history) cuts it
     * under a loan already made, and the audit said the window had lent past a cap that nothing had been lent past: ASH4's peg
     * break at m148 ($9,888.30 struck under $19,610.98, $8,974.84 after it), ASH4-A's m2366, BPM1's m286 and m213. A lender marks
     * its collateral to market and calls the margin, and the game's call is the next month's first settle. So the window is
     * judged against the cap of the settle that struck it; what is lent outside a settle, against the cap read as it is lent, so a
     * fall after it is no breach and a fall before it is no cover (REV-WM1); and a margin call at the settle that makes it: what that
     * leaves lent fits the cap it read; what it asked and could not take is owed (windowDeferred), and only with the reserves spent;
     * and the principal comes down by money retired, in the settle and since the one before it, never by a figure written off.
     */
    static class WindowWatch implements CentralBank.WindowProbe {

        /**
         * One settle: the month, what stood as it opened, the cap it was struck under, what it left lent and of that what it left
         * owed past its call, the reserves left; and the principal that moved with no advance and no repayment to show for it, since
         * it was last read (the settle before it, or the audit between) and in it.
         * Each in the city's unit as the settle read it, `unit` (Denomination.getUnit()): its cents are founding money's in that unit, so
         * one write-off flags the same on either side of a reform (REV-CUR1 delta 12).
         */
        record Settle(int month, double opened, double cap, double closed, double deferred, double reservesLeft,
                      double driftSince, double driftIn, double unit) {
            /** The margin call: what stood past the collateral. */
            double shortfall() { return Math.max(0, opened - cap); }
            /** What the settle took back. */
            double paid() { return Math.max(0, opened - closed); }
            /** The funded tranche it left: what is deferred is owed past it. */
            double window() { return Math.max(0, closed - deferred); }
            /** A cent, or the rounding of a window past ten billion of today's units (MoneyAudit.tolerance()), each in founding money, in the unit read. */
            double cent() { return toleranceIn(Math.max(opened, closed), unit); }
            /** A cent of founding money in the unit read. */
            double aCent() { return centIn(unit); }
        }

        /** One advance outside a settle, read as it was posted: the month, what it lent, the principal it left and the cap it was lent under, in the unit it was read in. */
        record Advance(int month, double lent, double held, double cap, double unit) {
            /** A cent of founding money in the unit read. */
            double aCent() { return centIn(unit); }
        }

        final Game city;
        /** The settles since the last audit, in order. */
        final List<Settle> settles = new ArrayList<>();
        /** ...and the advances outside one: the model's own lender makes none. */
        final List<Advance> advances = new ArrayList<>();
        /** The tranche the last settle or advance left, and the cap it was struck under. */
        private double struck, struckCap;
        private boolean settling;
        private double opened, cap, openedFlow, since, lastHeld, lastFlow;
        private int lastMonth;
        /** The city's money unit the watch's figures are in (Denomination.getUnit()). */
        private double unit;

        WindowWatch(Game city) {
            this.city = city;
            this.unit = city.getDenomination().getUnit();
            reread();
        }

        /**
         * The watch's figures restated in the city's unit as it stands. When the money is reformed, the central bank restates the
         * principal and the month's lines in the new unit; a figure the watch kept from before is restated the same way, not read as
         * principal written off (CUR1: the 80's seeds 3, 5, 11 and 13, at the reform's month, m1801).
         */
        private void restate() {
            double now = city.getDenomination().getUnit();
            if (now == unit) return;
            double by = unit / now;
            lastHeld *= by;  lastFlow *= by;  struck *= by;  struckCap *= by;
            opened *= by;  cap *= by;  openedFlow *= by;  since *= by;
            unit = now;
        }

        /** The month's principal lent less repaid, the central bank's own two lines: cleared at the top of a month. */
        private double flow() { return city.getCentralBank().getAdvancedToBank() - city.getCentralBank().getRepaidByBank(); }

        /** What the principal has moved by since it was last read with no line to show for it: the same month's lines have gone on counting, a new month's began at nothing. */
        double drift() {
            restate();
            return city.getCentralBank().getAdvancesToBank() - lastHeld - (flow() - (city.getMonth() == lastMonth ? lastFlow : 0));
        }

        /** Reads the principal and its lines as they stand. */
        void reread() {
            restate();
            lastHeld = city.getCentralBank().getAdvancesToBank();
            lastFlow = flow();
            lastMonth = city.getMonth();
        }

        /** What was read has been judged, or is left unjudged: the next audit's begins here. */
        void forget() {
            settles.clear();
            advances.clear();
            reread();
        }

        // A settle or an advance reads the city in its unit as it stands, so what the watch kept from before is restated first, not
        // after the new figures are read beside it (CUR1: the 80 after 851e119c1, the reform month m1801, five seeds of two scenarios).
        @Override public void settle(boolean closed) {
            restate();
            CentralBank cb = city.getCentralBank();
            settling = !closed;
            if (settling) {
                opened = cb.getAdvancesToBank();
                cap = cap(city.getBank());
                openedFlow = flow();
                since = drift();
                return;
            }
            double held = cb.getAdvancesToBank();
            settles.add(new Settle(city.getMonth(), opened, cap, held, cb.getWindowDeferred(), cb.getReserves(),
                    since, held - opened - (flow() - openedFlow), unit));
            strike(cap);
            reread();
        }

        /** A settle's own advance is judged with its settle, on the cap that read as it opened. */
        @Override public void advanced(double x) {
            restate();
            if (settling) return;
            double under = cap(city.getBank());
            advances.add(new Advance(city.getMonth(), x, city.getCentralBank().getAdvancesToBank(), under, unit));
            strike(under);
        }

        private void strike(double under) {
            struck = city.getCentralBank().getAdvancesToBank() - city.getCentralBank().getWindowDeferred();
            struckCap = under;
        }

        /** Whether the last settle or advance was itself past its cap, which its own judgement has said. */
        boolean struckPast() {
            restate();
            return struck > struckCap + centIn(unit);
        }

        /**
         * The cap the window answers to: the one it was last struck under while it stands as that left it, and the collateral as it
         * stands too once it has grown with no advance to show for it, by a cent whatever its size (REV-WM1).
         */
        double answersTo(double window, double repriced) {
            restate();
            boolean grown = window > struck + centIn(unit), writtenUp = drift() > centIn(unit);
            return grown || writtenUp ? Math.min(struckCap, repriced) : struckCap;
        }

        /** A cent of founding money in a figure read in this unit (Denomination.getUnit()): every cent of the window's audit, the same real size on
         * either side of a reform (REV-CUR1 delta 12: a write-off of ten cents flagged before a reform by a hundred and passed after it). */
        static double centIn(double unit) { return MoneyAudit.CENT / unit; }

        /** ...and MoneyAudit.tolerance() of a figure read in this unit, taken in founding money. */
        static double toleranceIn(double size, double unit) { return MoneyAudit.tolerance(size * unit) / unit; }

        /** The most the window may lend this bank as it stands: its collateral after haircuts, times its own rule. */
        static double cap(Bank bank) { return bank.windowCollateral() * bank.rules().get(BankRules.Dial.WINDOW_LIMIT); }

        /** Watches this city's window from here on. run() attaches it before its first month, so no settle of a run goes unread. */
        static WindowWatch on(Game g) {
            WindowWatch watch = new WindowWatch(g);
            g.getCentralBank().windowProbeForTest = watch;
            return watch;
        }

        /** The last settle read and not yet audited, or null. */
        Settle last() { return settles.isEmpty() ? null : settles.get(settles.size() - 1); }

        /** The watch on this city's window, or null where nobody attached one. */
        static WindowWatch of(Game g) {
            return g.getCentralBank().windowProbeForTest instanceof WindowWatch watch ? watch : null;
        }
    }

    /**
     * One settle of the window as it was struck (WM1): lent inside its own cap, its margin call met or owed to the cent, the principal
     * moved by money made or retired alone.
     */
    static void auditWindowSettle(WindowWatch.Settle s) {
        finite(s.month(), "window collateral at a settle", s.cap());
        boolean over = s.window() > s.cap() + s.aCent();
        // Over on what already stood is a call not made in full; over on anything it lent is lending.
        if (over && s.shortfall() > s.cent() && s.closed() <= s.opened() + s.cent()) {
            flag(s.month(), WINDOW_CALL_MISSED, String.format("opened on $%,.9f, collateral $%,.9f, repaid $%,.9f, owed $%,.9f",
                    s.opened(), s.cap(), s.paid(), s.deferred()));
        } else if (over) {
            flag(s.month(), WINDOW_LENT_PAST, String.format("window $%,.9f, collateral $%,.9f at its settle", s.window(), s.cap()));
        }
        if (s.deferred() > s.cent() && s.reservesLeft() > s.cent()) {
            flag(s.month(), WINDOW_CALL_SPARED, String.format("owed $%,.9f, reserves left $%,.9f", s.deferred(), s.reservesLeft()));
        }
        if (Math.abs(s.driftSince()) > s.cent() || Math.abs(s.driftIn()) > s.cent()) {
            flag(s.month(), WINDOW_WRITTEN_OFF, String.format("$%,.9f since it was last read, $%,.9f in the settle; opened on $%,.9f, closed on $%,.9f",
                    s.driftSince(), s.driftIn(), s.opened(), s.closed()));
        }
        if (s.shortfall() > s.cent()) {
            windowCalls++;
            windowCalled += s.shortfall();
            windowCallsPaid += Math.min(s.shortfall(), s.paid());
            double left = Math.max(0, s.shortfall() - s.paid());
            windowCallsLeft += left;
            if (left > s.cent()) windowCallsOwed++;
        }
    }

    /** One advance outside a settle, judged on the cap it was lent under (REV-WM1): the settle that takes it back is no cover for it. */
    static void auditWindowAdvance(WindowWatch.Advance a) {
        finite(a.month(), "window collateral at an advance", a.cap());
        if (a.held() > a.cap() + a.aCent()) {
            flag(a.month(), WINDOW_LENT_PAST, String.format("lent $%,.9f outside a settle, to $%,.9f, collateral $%,.9f",
                    a.lent(), a.held(), a.cap()));
        }
    }

    /**
     * The completed month's funding, before the player's next actions.
     * A capital receipt or a tighter dial changes the NEXT rollover's need;
     * it does not cancel an actual advance already owed to maturity. Keep
     * the broad money and late-write audit below after those actions.
     *
     * The window is judged against the cap it was last struck under, the month's last settle's or a later advance's own, and each
     * settle's margin call where it was made (WM1, WindowWatch); grown since with no advance to show for it, against its collateral
     * as it stands too. A city whose window nobody watched, or that settled none, is judged against its collateral as it stands.
     */
    static void auditBankFunding(Game g) {
        int month = g.getMonth();
        CentralBank cb = g.getCentralBank();
        Bank bank = g.getBank();
        bankFundingMonths++;
        if (g.getExchange().getLastDeskBound(Exchange.BOUND_STABLE) > 0) deskStableBoundMonths++;
        double held = cb.getAdvancesToBank(), deferred = cb.getWindowDeferred();
        // Every cent of the audit in founding money, in the unit the figures are read in (REV-CUR1 delta 12).
        double unit = g.getDenomination().getUnit(), cent = WindowWatch.centIn(unit);
        // RES3's reserve cap can leave already-issued principal owed after a target falls.
        // That debt is neither forgiven nor a new loan; the current funded tranche must still fit both limits.
        double window = Math.max(0, held - deferred);
        double repriced = WindowWatch.cap(bank), collateral = repriced;
        boolean said = false;
        WindowWatch watch = WindowWatch.of(g);
        if (watch != null) {
            if (Math.abs(watch.drift()) > WindowWatch.toleranceIn(held, unit)) {
                flag(month, WINDOW_WRITTEN_OFF, String.format("$%,.9f since the last settle; held $%,.9f", watch.drift(), held));
            }
            for (WindowWatch.Advance a : watch.advances) auditWindowAdvance(a);
            for (WindowWatch.Settle s : watch.settles) auditWindowSettle(s);
            if (!watch.settles.isEmpty()) {
                said = watch.struckPast();
                collateral = watch.answersTo(window, repriced);
                if (window > repriced + cent) windowRepricedMonths++;
            }
            watch.forget();
        }
        double nonDeskFunding = Math.max(0, bank.wholesaleFunding() - Math.max(0, bank.getSecurities()));
        finite(month, "window collateral", repriced);
        finite(month, "window principal", held);
        finite(month, "deferred window principal", deferred);
        finite(month, "unpaid window interest", cb.getWindowInterestDue());
        if (deferred < -cent || deferred > held + cent) {
            flag(month, "deferred window principal exceeds the debt still owed",
                    String.format("held $%,.9f, deferred $%,.9f", held, deferred));
        }
        // Grown since its last settle, or past one nobody watched: the settle's own breach, or an advance's, is said above, once.
        if (!said && window > collateral + cent) {
            flag(month, WINDOW_LENT_PAST,
                    String.format("window $%,.9f, collateral $%,.9f", window, collateral));
        }
        if (window > nonDeskFunding + cent) {
            flag(month, "the equity desk was funded at the window",
                    String.format("window $%,.9f, non-desk funding need $%,.9f", window, nonDeskFunding));
        }
    }

    static void audit(Game g) {

        int month = g.getMonth();
        noteChildcare(g, month);
        budgetLine(g, month);
        EconomyManager e = g.getEconomyManager();
        PopulationManager p = g.getPopulationManager();
        BuildingManager b = g.getBuildingManager();
        LandManager l = g.getLandManager();
        landLedgerMonths++;
        double landGap = Math.abs(l.getAllocatedSqFt() - b.getTotalLandFootprint());
        if (landGap > 1e-6) landLedgerDiffMonths++;
        if (landGap > landLedgerWorstSqFt) {
            landLedgerWorstSqFt = landGap;
            landLedgerWorstMonth = month;
        }
        InfrastructureManager roads = g.getInfrastructureManager();

        finite(month, "cash", g.getCash());
        finite(month, "next-month income", g.getIncome());
        finite(month, "monthly GDP", e.getMonthGdp());
        finite(month, "annual GDP", e.getNationalAccounts().getAnnualGdp());
        finite(month, "total wage", p.getTotalWage());
        finite(month, "food price", g.getSectors().retail().getFoodPrice());
        finite(month, "materials price", b.getConstructionMaterialPrice());
        finite(month, "land price", l.getPricePerSqFt());

        if (p.getPopulation() < 0) {
            flag(month, "negative population", "" + p.getPopulation());
        }
        // MED2: the base's dead are the named causes' and the rest's, band by band, to the person, in every month played
        String unconserved = CausesOfDeathCheck.unconserved(g);
        if (unconserved != null) flag(month, "the base's dead not all booked to the named causes and the rest (MED2)", unconserved);

        /*
         * MONEY IS CONSERVED. Every dollar that left a pool this month arrived
         * in another, or crossed the city's boundary in a way MoneyAudit can
         * name. A residual is a dollar from nowhere - the profit tax the
         * sectors never paid, the VAT nobody was debited, the utility booking
         * a different bill from the one its customers paid: all found the
         * first time this was struck, 2026-09-06, none of them by any of the
         * twenty-eight harnesses that came before. A cent, on any month, is a
         * finding.
         */
        MoneyAudit.Result money = g.getLastMoneyAudit();
        if (Math.abs(money.residual) > MoneyAudit.CENT && money.relative() > 1e-7) {
            flag(month, "money was not conserved", money.toString());
        }

        /*
         * ...AND SO IS THE HOUSEHOLDS' (HL1, 2026-11-11). The pools' strike above
         * cannot see a household: it holds what the shops, the payrolls and the
         * bank paid it and what it paid back, and the second strike beside it
         * (MoneyAudit.Households) sets the change in what they hold against exactly
         * those DOMESTIC lines, less the households' own named lines. A residual
         * is a household that gained or lost money no line names: a bill paid to
         * nobody, a payment received from nowhere, or a line the pools declare
         * that the households never felt. The same tolerance as the pools': a
         * cent, or a part in ten million of what moved.
         */
        MoneyAudit.Households hh = g.getLastHouseholdsAudit();
        if (Math.abs(hh.residual) > MoneyAudit.CENT && hh.relative() > 1e-7) {
            flag(month, "the households' money was not conserved", hh.toString() + "\n" + hh.detail);
        }
        // ...and the own lines the residual is read after held at nought (HL2, item 8), and the open chained to the last close (item 5).
        if (hh != MoneyAudit.Households.NONE && !ownIsNought(hh)) {
            double worstLine = 0;
            for (String line : MoneyAudit.OWN_LINES) worstLine = Math.max(worstLine, Math.abs(hh.figure(line)));
            flag(month, "the households' own lines were not nought", hh.toString() + "\n" + hh.detail, Math.max(Math.abs(hh.own), worstLine));
        }
        chainOpen(month, hh, reformedBy(g, hh.month), g.getDenomination().getUnit());
        // ...and every bond's households' face is its cells' own (HL2, item 7), as the city's paper is its holders'.
        for (CorporateBond bond : g.getBondMarket().getBonds()) {
            double cells = g.getHouseholdBalance().bondFaceHeld(bond.id), apart = bond.households() - cells;
            if (Math.abs(apart) > Math.max(MoneyAudit.CENT, 1e-9 * Math.abs(bond.households()))) {
                flag(month, "a bond's households' face is not its cells' own", String.format("bond %d (%s): the record %,.4f, the cells %,.4f",
                        bond.id, bond.issuer(), bond.households(), cells), Math.abs(apart));
            }
        }

        /*
         * ...AND THE MONEY THE CENTRAL BANK MADE IS THE MONEY THE AUDIT SAW
         * (0.7.0). Three figures that must be one, every month: the audit's
         * MONEY lines in less out, the central bank's own issued less retired,
         * and what M0 moved by. And a central bank keeps none of its profit:
         * its equity, the vault aside, is what it owes the treasury less the
         * loss it is still carrying. The defence (0.7.2) leaves both alone: it
         * takes the vault and equity down together and M0 not at all
         * (CentralBank, THE DEFENCE). The dollars it buys at a band's or a
         * peg's strong edge in new money (XR2) raise M0 and the vault together,
         * so they are added back (FX8, 2026-10-22; 0 under Lean), and the gold the
         * mint pays out under Gold takes M0 and the vault down together (FB14), so
         * it is taken off: CentralBank.vaultInNewMoney().
         */
        CentralBank cb = g.getCentralBank();
        double made = cb.getIssued() - cb.getRetired();
        if (Math.abs(money.moneyMade() - made) > auditCent(g)) {
            flag(month, "the audit and the central bank disagree about the money made",
                    String.format("audit $%,.2f, central bank $%,.2f", money.moneyMade(), made));
        }
        double m0Was = lastM0 / reformedBy(g, month);   // the last close in this month's unit (CUR1)
        if (!Double.isNaN(lastM0) && Math.abs((cb.m0() - m0Was) - made) > auditCent(g)
                && Math.abs((cb.m0() - m0Was) - made) > 1e-9 * Math.abs(cb.m0())) {
            flag(month, "M0 moved by something other than the money made",
                    String.format("M0 moved $%,.2f, made $%,.2f", cb.m0() - m0Was, made));
        }
        lastM0 = cb.m0();
        double kept = cb.equity() - cb.getVault() + cb.vaultInNewMoney() - (cb.getRemittanceDue() - cb.getLossCarried());
        if (Math.abs(kept) > .01 && Math.abs(kept) > 1e-9 * Math.max(1, cb.m0())) {
            flag(month, "the central bank kept a profit", String.format("$%,.2f", kept));
        }

        /*
         * ...AND EVERY HOLDER'S TWO BOOKS AGREE (0.7.1): what the cells hold of
         * the city's paper is what the paper says the households hold, and
         * what the central bank carries is what the paper says it holds. Two
         * records of one holding that drift apart are a coupon paid to nobody.
         */
        double cellsHold = g.getHouseholdBalance().totalPaper();
        double paperSays = g.getDebtManager().householdPrincipal();
        if (Math.abs(cellsHold - paperSays) > 1e-6 * Math.max(1, paperSays)) {
            flag(month, "the households' paper and the paper disagree",
                    String.format("cells $%,.4f, paper $%,.4f", cellsHold, paperSays));
        }
        double cbSays = g.getDebtManager().centralBankPrincipal();
        if (Math.abs(cb.getPaperHeld() - cbSays) > 1e-6 * Math.max(1, cbSays)) {
            flag(month, "the central bank's paper and the paper disagree",
                    String.format("balance sheet $%,.4f, paper $%,.4f", cb.getPaperHeld(), cbSays));
        }
        // ...and what it carries it at (CBAC1): its book's own discount on its paper against the lines' sum, the held pair.
        double cbOwn = g.getDebtManager().centralBankUnearnedDiscount();
        if (Math.abs(cb.getPaperDiscount() - cbOwn) > 1e-6 * Math.max(1, cbSays + Math.abs(cbOwn))) {
            flag(month, "the central bank's own discount and the paper's disagree",
                    String.format("balance sheet $%,.6f, paper $%,.6f", cb.getPaperDiscount(), cbOwn));
        }
        // ...and the businesses' (CD2, slice 4): the sectors' paper and the paper's firm share.
        double sectorsHold = g.getOutwardInvestment().totalPaper();
        double firmSays = g.getDebtManager().firmPrincipal();
        if (Math.abs(sectorsHold - firmSays) > 1e-6 * Math.max(1, firmSays)) {
            flag(month, "the businesses' paper and the paper disagree",
                    String.format("sectors $%,.4f, paper $%,.4f", sectorsHold, firmSays));
        }
        // ...and the world's (CD2, slice 5): CapitalFlows' paper book and the paper's world share.
        double worldHolds = g.getCapitalFlows().getPaper();
        double worldSays = g.getDebtManager().worldPrincipal();
        if (Math.abs(worldHolds - worldSays) > 1e-6 * Math.max(1, worldSays)) {
            flag(month, "the world's paper and the paper disagree",
                    String.format("capital flows $%,.4f, paper $%,.4f", worldHolds, worldSays));
        }

        /* -------------------------------------------------------------------
           AND NOTHING MOVED AFTER THE AUDIT STRUCK.

           Added 2026-09-12. The residual above reconciles WITHIN a month, so
           money that moves after the strike is invisible to it twice over -
           missing from the flows and already in the pools next month. The two
           errors cancel and the residual stays at $0.00, which is how hot money
           sat outside the balance of payments for the whole life of the
           mechanic without 4,002 audited months noticing.

           Game computes it, because only Game knows where its own month ends.
           The first version of this check compared one month's close with the
           next month's open and flagged the PLAYER - an advisor placing a build
           order between turns moves the treasury's cash into the builders'
           order book, fifty-four times in one run. Between months is where the
           game is played; after the strike is where nothing should happen.
           ------------------------------------------------------------------- */
        double drift = g.getPostAuditDrift();
        if (Math.abs(drift) > MoneyAudit.CENT) {
            flag(month, "money moved after the audit struck", String.format(
                    "$%,.2f moved once the month was already reconciled, most of it in %s ($%,.2f)",
                    drift, g.getPostAuditDriftPool(), g.getPostAuditDriftWorst()));
        }

        // ...and the food, electricity and water laws (GT1, from ConservationCheck): see THE CONSERVATION LAWS.
        conservation(g, month);

        // ...and the partners' month against the accounts', and the investors' count of materials (TPF1, MTI1): see THE PARTNERS' MONTH AND THE ACCOUNTS'.
        partnersMonth(g, month);

        /*
         * Output cannot be negative. Jerus, after a hand-played city reported
         * -$446,424 a month for a century: "negative GDP should just be
         * impossible, some arithmetic is wrong."
         *
         * It was - twice. Imported materials were subtracted as an import and
         * the yard they went into was not counted as inventory, so buying in
         * bulk read as a collapse in output; and inventory was measured by VALUE
         * rather than by volume, so a price move booked as production. Both are
         * fixed in NationalAccounts, and this is the invariant that keeps them
         * fixed across four thousand months of a city doing everything.
         */
        if (e.getMonthGdp() < 0) {
            NationalAccounts na = e.getNationalAccounts();
            flag(month, "negative monthly GDP", String.format(
                    "%.2f  (C %.0f  Iconstr %.0f  Istock %.0f  G %.0f  NX %.0f)"
                    + "  Ifood %.0f  Imatl %.0f  Iheld %.0f  | imports food %.0f matl %.0f raw %.0f exports %.0f",
                    e.getMonthGdp(), na.getConsumption(),
                    na.getInvestmentConstruction(), na.getInvestmentInventories(),
                    na.getGovernment(), na.getNetExports(),
                    na.getInventoryFood(), na.getInventoryMaterials(), na.getInventoryHeld(),
                    na.getImportsFood(), na.getImportsMaterials(), na.getImportsRawMaterial(), na.getExports()));
        }
        if (e.getNationalAccounts().getAnnualGdp() < 0) {
            flag(month, "negative annual GDP",
                    String.format("%.2f", e.getNationalAccounts().getAnnualGdp()));
        }

        /*
         * NOBODY IS HOMELESS. This used to read "more residents than housing",
         * comparing the population against household CAPACITY - correct while
         * updatePop() capped the one at the other, and meaningless the moment
         * migration replaced that cap. A city that is full but hiring is now
         * supposed to keep taking people; they crowd, per Jerus, and capacity is
         * a comfort figure rather than a wall.
         *
         * What is still a wall is FRONT DOORS. FamilyModel crowds households
         * until they fit - flatshares first, then doubling up - and migration is
         * damped to zero at the point those valves run out. If households ever
         * outnumber homes after that squeeze, one of those two mechanisms has
         * failed and somebody in this city is sleeping outside.
         *
         * A whole household of slack is allowed for rounding: the pyramid holds
         * fractions of people and the homes are integers.
         */
        /*
         * ASKED OF THE MODEL, NOT OF THE DOOR COUNT.
         *
         * This compared households against homes, which was the right question
         * while a home was a home. Since 2026-09-07 homes have SIZES: a city
         * can have five hundred spare studios and still not house a family, and
         * it can equally have one household more than it has doors and place
         * every one of them, because five singles went into one flatshare.
         * Counting doors answers neither question. FamilyModel now reports what
         * both valves failed to place, which is the thing this flag is about.
         */
        // The trim to the standing stock (HousingMarket.holdToStock()): past the packing resolution a pass placed doors no
        // house has, held to the stock rather than thrown partway through the month (REV-RES3b P1-3), so read here.
        double pastTheStock = g.getSectors().realEstate().housingMarket().pastTheStock();
        if (pastTheStock > 0) {
            flag(month, "housing placed past the standing stock",
                    String.format("%.3g door-equivalents held to the homes standing", pastTheStock), pastTheStock);
        }
        double homeless = g.getFamilies().getStillUnplaced();
        if (homeless > 1) {
            flag(month, "households with no home",
                    String.format("%.3f households nowhere, %d homes of %d sizes",
                            homeless, b.getTotalHomes(), b.homesBySize().length - 1),
                    homeless);
            if (Boolean.getBoolean("playtest.housingTrace")) {
                var market = g.getSectors().realEstate().housingMarket();
                var room = g.getFamilies().roomLeft(b.homesBySize());
                var match = market.result();
                out.printf("  housing m%d: kept %.3f normal %.3f crowded %.3f poor %.3f supply %.3f; arrivals %.3f / prior room %.3f; remaining room %.3f households, %.3f people%n", month,
                        match.kept(), match.suitable(), match.crowded(), match.unaffordable(), match.noSuitable(),
                        g.getMigration().getLastArrivals(), g.getMigration().getLastRoom(), room == null ? -1 : room.households(), room == null ? -1 : room.people());
                for (var d : market.demands()) {
                    double taken = market.leases().stream().filter(lease -> lease.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
                    if (d.count() - taken > FamilyModel.packingRounding(d.count())) out.printf("    missing %s: %.6f / %.6f, size %d children %d budget %.12f%n", d.key(), d.count() - taken, d.count(), d.size(), d.children(), d.budget());
                }
            }
        }

        /*
         * NO CELL CARRIES A NEGATIVE POSITION (2026-09-16).
         *
         * A household cannot own minus three dollars, owe minus a dollar, or
         * hold minus a share - and for months on end four retired cells owed
         * MINUS 2.7e-29, which is not money and was never meant to be there.
         * It came out of the monthly rebuild, where a cell's share of the pool
         * was `weight * moved / gain` and could land one ulp above `weight`,
         * leaving the remainder a hair negative. Nothing read it as money.
         * Something read its SIGN: investAbroad() asks `debt <= 0` to decide
         * who may keep money abroad, and a currency reform flipped four cells
         * to the other side of zero and took the city's exchange rate with it
         * (see HouseholdBalance.moveStock, and DenominationCheck, which caught
         * it 158 months after a reform).
         *
         * ZERO TOLERANCE, DELIBERATELY. The clamps that fix it are exact, so
         * any negative at all is the arithmetic leaking again - and a band
         * here would be a figure in dollars, which is the other mistake.
         */
        for (Household cell : g.getHouseholdBalance().cells()) {
            double worstShare = 0;
            for (int co = 0; co < Equity.COMPANIES.length; co++) worstShare = Math.min(worstShare, cell.shares(co));
            double worst = Math.min(Math.min(Math.min(cell.savings(), cell.debt()),
                    Math.min(cell.abroad(), cell.studentDebt())), worstShare);
            if (worst < 0) {
                flag(month, "a household cell carries a negative position",
                        String.format("%s: savings %.3g, debt %.3g, abroad %.3g, student %.3g, worst share %.3g",
                                cell.label(), cell.savings(), cell.debt(), cell.abroad(),
                                cell.studentDebt(), worstShare),
                        -worst);
            }
        }

        // Worth watching even though it is no longer a fault: how far past what
        // the buildings comfortably hold the city has been pulled by its jobs.
        if (b.getTotalHouseCapacity() > 0) {
            double over = p.getPopulation() / (double) b.getTotalHouseCapacity();
            if (over > worstCrowding) {
                worstCrowding = over;
                worstCrowdingMonth = month;
            }
        }

        lastUnemployment = p.getUnemploymentRate();
        if (lastUnemployment > worstUnemployment) worstUnemployment = lastUnemployment;
        {
            Unemployment pool = g.getUnemployment();
            totalEvicted += g.getHouseholdBalance().getEvicted();
            if (g.getUsedCarsOffered() > 0) {
                usedOffered += g.getUsedCarsOffered();
                usedSold += g.getUsedCarsTraded();
                if (g.getUsedCarsTraded() > 0) {
                    // The market's own denominator, not today's showroom - see
                    // HouseholdBalance.getUsedCarShare().
                    double share = g.getHouseholdBalance().getUsedCarShare();
                    usedCheapest = Math.min(usedCheapest, share);
                    usedDearest = Math.max(usedDearest, share);
                }
            }
            totalLeftBroke += pool.getLeftWhenBroke();
            double noDoor = pool.getUnhoused();
            for (double v : g.getFamilies().unhousedPeopleByBand()) noDoor += v;
            if (noDoor > worstUnhoused) { worstUnhoused = noDoor; worstUnhousedMonth = g.getMonth(); }
            worstOrphans = Math.max(worstOrphans, g.getFamilies().getOrphansTotal());
        }

        monthsObserved++;
        /*
         * -Dplaytest.fx=true: the currency and what is pushing it, yearly. The
         * instrument that found the surplus with nowhere to go; kept because
         * the next currency question will want it again.
         */
        /*
         * -Dplaytest.bank=true: the bank's month and the seventh sector's,
         * yearly. The instrument that found the materials plant taking the
         * bank down thirteen times a run (2026-09-11).
         */
        int traceFrom = Integer.getInteger("playtest.bankfrom", -1), traceTo = Integer.getInteger("playtest.bankto", -1);
        boolean inTrace = traceFrom >= 0 && g.getMonth() >= traceFrom && g.getMonth() <= traceTo;
        if (inTrace) {
            Sector mat = g.getSectors().byKey(System.getProperty("playtest.sector", Sectors.MATERIALS));
            Sector.Statement st = mat.statement();
            SectorBooks.SectorMonth bm = g.getSectorBooks().get(mat.key());
            BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
            out.printf("MATm%-4d cash %,.0f debt %,.0f assets %,.0f | rev %,.0f inp %,.0f pay %,.0f int %,.0f ptax %,.0f mnt %,.0f vat %,.0f pre %,.0f | flows: open %,.0f net %,.0f borrowed %,.0f repaid %,.0f city %,.0f forgiven %,.0f abroad %,.0f eq %,.0f div %,.0f bb %,.0f spent %,.0f unexpl %,.0f | plants %d/%d stock %,.0f sold %,.0f exp %,.0f | restr %d ban %d insolvent %s | mkt want %,.0f loc %,.0f imp %,.0f trend %,.0f yard %d price %.2f | bank eq %,.0f wo %,.0f resl %,.0f fails %d trading %,.0f securities %,.0f net %,.0f | %s%n",
                g.getMonth(), mat.getCash(), cr.getPrincipal(mat.key()), cr.getAssets(mat.key()), st.revenue, st.inputs, st.payroll, st.interest, st.propertyTax, st.maintenance, st.salesTax, st.preTaxIncome,
                bm.openingCash(), bm.netIncome(), bm.borrowed(), bm.repaid(), bm.fromTheCity(), bm.forgiven(), bm.investedAbroad(), bm.equityRaised(), bm.dividendsPaid(), bm.sharesBoughtBack(), bm.spentOnBuildings(), bm.unexplained(),
                g.getBuildingManager().getQuantity(g.getBuildingManager().getTemplateByName("Construction Materials Plant").getId()), g.getBuildingManager().getUnderConstructionBySector(mat.key()),
                mat.getStock(Good.MATERIALS), mat.output(Good.MATERIALS).soldLocal, mat.output(Good.MATERIALS).exported,
                cr.getRestructureCount(mat.key()), cr.getBlockedMonths(mat.key()), cr.isInsolvent(mat.key()),
                g.getMarkets().get(Good.MATERIALS).getDemand(), g.getMarkets().get(Good.MATERIALS).getLocalFilled(), g.getMarkets().get(Good.MATERIALS).getImported(),
                g.getMarkets().get(Good.MATERIALS).getDemandTrend(), g.getBuildingManager().getConstructionMaterials(), g.getMarkets().get(Good.MATERIALS).getLocalPrice(),
                g.getBank().equity(), g.getBank().getWriteOffs(), g.getBank().getResolutionLossThisMonth(), g.getBank().getFailures(),
                g.getBank().getTradingIncome(), g.getBank().getSecurities(), g.getBank().getNetIncome(),
                g.getLastInvestment(mat.key()));
            StringBuilder sb = new StringBuilder(String.format("   CREDIT m%-4d", g.getMonth()));
            for (Sector s : g.getSectors().all()) {
                sb.append(String.format(" %s cash %,.0f debt %,.0f assets %,.0f wo %,.0f restr %d ban %d |", cut(s.key(), 4), s.getCash(), cr.getPrincipal(s.key()), cr.getAssets(s.key()), cr.getWrittenOffThisMonth(s.key()), cr.getRestructureCount(s.key()), cr.getBlockedMonths(s.key())));
            }
            out.println(sb);
            {
                // The people outside the families, and the shops that feed them (2026-09-11).
                PopulationManager pm = g.getPopulationManager();
                Unemployment u = g.getUnemployment();
                FamilyModel fm = g.getFamilies();
                ham.citybuildersim.sectors.Retail shop = g.getSectors().retail();
                out.printf("   PEOPLE m%-4d pop %,d wf %,d lf %,.0f filled %,d pool %,.0f onEI %,.0f offEI %,.0f unhoused %,.0f orphans %,.0f | hh %,.0f unplaced %,.1f doubled %,.1f seekers %,.0f share %,.0f | shop cov %,d want %,d dem %,d sold %,d pantry %,.0f op %.2f health %.2f supply %.2f cap %,.0f wantSpend %,.0f price %.3f | hunger %.1f%% sick %.1f%% | jobsLost %,.0f open %,.0f hires %,.0f arrUnhired %,.0f entrants %,.0f exits %,.0f EI %,.0f%n",
                        g.getMonth(), pm.getPopulation(), pm.getWorkforce(), pm.getLabourForce(), pm.getJobsFilled(),
                        u.getPool(), u.onEi(), u.getOffEi(), u.getUnhoused(), fm.getOrphansTotal(),
                        fm.totalHouseholds(), fm.getStillUnplaced(), fm.getDoubledUpHouseholds(),
                        fm.getSeekers(FamilyModel.Seeker.UNEMPLOYED), fm.getSeekersSharing(FamilyModel.Seeker.UNEMPLOYED),
                        shop.getStoreCoverage(), shop.getWantedDemand(), shop.getDemand(), shop.getProductsSold(),
                        (double) shop.getStoreInventory(), shop.getOperatingRate(), shop.getHealthRatio(), shop.getSupplyRatio(),
                        shop.getSpendingCapacity(), shop.getWantedSpend(), shop.getStoreSellPrice(),
                        g.getHouseholdBalance().getHungerRate() * 100, g.getHealth().getSickRate() * 100,
                        u.getJobsLost(), u.getOpenings(), u.getLocalHires(), u.getArrivalsUnhired(), u.getEntrants(), u.getOtherExits(),
                        u.getBenefitsPaid());
            }
            StringBuilder bl = new StringBuilder(String.format("   BUILT m%-4d", g.getMonth()));
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                long q = g.getBuildingManager().getQuantity(t.getId());
                if (q > 0) bl.append(' ').append(t.getName()).append('=').append(q);
            }
            out.println(bl);
        }
        if (Boolean.getBoolean("playtest.bank") && g.getMonth() % 12 == 0) {
            Bank bk = g.getBank();
            Sector mat = g.getSectors().materials();
            BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
            out.printf("BANK m%-4d eq %,.0f cash %,.0f dep %,.0f book %,.0f (sect %,.0f city %,.0f hh %,.0f) | earned %,.0f depInt %,.0f funding %,.0f writeoffs %,.0f payroll %,.0f tax %,.0f net %,.0f | depRate %.2f%% strain %.2f fails %d | MAT cash %,.0f debt %,.0f assets %,.0f pre %,.0f plants %d/%d stock %,.0f demand %,.0f trend %,.0f price %.2f restr %d ban %d | %s%n",
                g.getMonth(), bk.equity(), bk.getCash(), bk.getDeposits(), bk.getBook(), bk.getSectorBook(), bk.getCityBook(), bk.getHouseholdBook(),
                bk.getInterestEarned(), bk.depositInterest(), bk.getFundingCost(), bk.getWriteOffs(), bk.getPayroll(), bk.getTaxPaid(), bk.getNetIncome(),
                bk.depositRate() * 100, Math.min(99, bk.strain()), bk.getFailures(),
                mat.getCash(), cr.getPrincipal(mat.key()), cr.getAssets(mat.key()), mat.getNetIncome(),
                g.getBuildingManager().getQuantity(g.getBuildingManager().getTemplateByName("Construction Materials Plant").getId()),
                g.getBuildingManager().getUnderConstructionBySector(mat.key()), mat.getStock(Good.MATERIALS),
                g.getMarkets().get(Good.MATERIALS).getDemand(), g.getMarkets().get(Good.MATERIALS).getDemandTrend(), g.getMarkets().get(Good.MATERIALS).getLocalPrice(),
                cr.getRestructureCount(mat.key()), cr.getBlockedMonths(mat.key()), g.getLastInvestment(mat.key()));
        }
        if (Boolean.getBoolean("playtest.fx") && g.getMonth() % 12 == 0) {
            ForeignAccounts fa = g.getForeignAccounts(); OutwardInvestment oi = g.getOutwardInvestment();
            double tills = 0;
            for (String s : Sectors.KEYS) tills += Math.max(0, g.getEconomyManager().getSectorCash(s));
            // THE FLOAT's pieces (XR1): the levels reached as the rate shows them (gate() of each), the interventions still felt ungated.
            out.printf("FX m%-4d rate %.3f parity %.3f move %+.2f%% fair %.3f trend %.3f gap %+.1f%% bal %+.1f%% cover %+.1f%% mkt %+.1f%% felt %+.1f%% gate %.2f openness %.2f | current %,.0f financial %,.0f | tills %,.0f abroad US$%,.0f ($%,.0f) share %.0f%% | deposit %.2f%% world %.2f%% | pop %d GDP %,.0f%n",
                g.getMonth(), fa.getRate(), fa.getParity(), fa.getLastMove() * 100, fa.getFairLevel(), fa.getParityTrend(),
                fa.gate() * fa.getGapReached() * 100, fa.gate() * fa.getBalanceReached() * 100,
                fa.gate() * fa.getCoverReached() * 100, fa.gate() * fa.getMarket() * 100,
                fa.getInterventionFelt() * 100, fa.gate(), fa.getOpenness(),
                fa.monthlyCurrentAccount(), fa.monthlyFinancialAccount(),
                tills, oi.totalUsd(), oi.totalLocalValue(), oi.getTargetShare() * 100,
                g.getBank().depositRate() * 100, g.getDebtManager().worldRate() * 100,
                g.getPopulationManager().getPopulation(), g.getEconomyManager().getMonthGdp());
            Exchange ex = g.getExchange();
            out.printf("   desk: sold abroad %,.0f bought abroad %,.0f (emigrants %,.0f) | buybacks to hh %,.0f abroad %,.0f | dividends hh %,.0f abroad %,.0f | sent abroad %,.0f home %,.0f | hh saved %,.0f abroad US$%,.0f (sent %,.0f home %,.0f) divs %,.0f sold %,.0f | securities %,.0f%n",
                ex.getSoldAbroad(), ex.getBoughtFromAbroad(), ex.getEmigrantsPaid(), ex.getBuybackToHouseholds(), ex.getBuybackAbroad(),
                g.getEquity().getDividendHomeThisMonth(), g.getEquity().getDividendAbroadThisMonth(),
                oi.getInvestedAbroadThisMonth(), oi.getBroughtHomeThisMonth(),
                g.getHouseholdBalance().totalSavings(), g.getHouseholdBalance().totalAbroadUsd(), g.getHouseholdBalance().getSentAbroad(), g.getHouseholdBalance().getBroughtHome(),
                g.getHouseholdBalance().totalDividends(), g.getHouseholdBalance().totalSold(), g.getBank().getSecurities());
            StringBuilder co = new StringBuilder("   companies:");
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                SectorBooks.SectorMonth sm = c == Equity.BANK ? null : g.getSectorBooks().get(Equity.COMPANIES[c]);
                co.append(String.format(" %s %s sh %,.1f eq/assets %.2f tgt %.2f price %.3f fair %.3f yield %.1f%% abroad %.0f%% bought back %,.0f |",
                    cut(Equity.COMPANIES[c], 3), g.getEquity().getRegime(c), g.getEquity().getShares(c),
                    sm == null ? 0 : (sm.totalAssets() > 0 ? sm.equity() / sm.totalAssets() : 0), g.getEquity().getTargetEquityShare(c),
                    ex.price(c), ex.fair(c), ex.yieldAt(g.getEquity(), c, ex.price(c)) * 100, g.getEquity().foreignShare(c) * 100,
                    g.getEquity().getLifetimeBoughtBack(c)));
            }
            out.println(co);
        }
        /*
         * -Dplaytest.care=true: every month somebody was priced out of care
         * (2026-09-19), cell by cell - which households skipped the clinic's
         * bill to eat, what they skipped, and what the clinics did about it.
         * The instrument that traces a diverging playtest to the households
         * at the eat-less step.
         */
        if (Boolean.getBoolean("playtest.care")) {
            HouseholdBalance hb = g.getHouseholdBalance();
            Healthcare hc = g.getHealthcare();
            if (hc.getPricedOutTotal() > 0 || hb.getCareSkipped() > 0) {
                out.printf("CARE m%-4d priced out %,.1f (childcare %,.1f / general %,.1f / senior %,.1f)"
                        + " skipped $%,.3fk | could pay childcare %.4f general %.4f senior %.4f%n",
                        g.getMonth(), hc.getPricedOutTotal(), hc.getPricedOut(CareType.CHILDCARE),
                        hc.getPricedOut(CareType.GENERAL), hc.getPricedOut(CareType.SENIOR),
                        hb.getCareSkipped(), hc.getAffordability(CareType.CHILDCARE),
                        hc.getAffordability(CareType.GENERAL), hc.getAffordability(CareType.SENIOR));
                for (Household c : hb.cells()) {
                    if (c.households() < .5 || c.carePaid() >= 1) continue;
                    out.printf("     %-38s x%-8.1f paid %.3f of its care bill, skipped $%.4fk each;"
                            + " spendable $%.3fk against a basket of $%.3fk%n",
                            c.label(), c.households(), c.carePaid(), c.careSkipped(),
                            c.spendable(), c.subsistence());
                }
            }
        }
        // -Dplaytest.owners=on|off (BO1-S): OwnerCheck's probe row, the owner line measured on this city.
        if (OWNERS != null) {
            String row = OwnerCheck.probeLine(g, OWNERS);
            if (row != null) out.println("OWNERS " + row.substring(3));
        }
        /*
         * -Dplaytest.cells=true: the households going short, cell by cell,
         * yearly. The instrument that says WHICH families the budget
         * constraint is biting now that every shape at every tier keeps its
         * own books - a row average cannot.
         */
        if (Boolean.getBoolean("playtest.cells") && g.getMonth() % 12 == 0) {
            HouseholdBalance hb = g.getHouseholdBalance();
            out.printf("HH m%-4d households %,.0f saved $%,.0fk owed $%,.0fk | hungry %.1f%% | written off $%,.1fk taken away $%,.1fk leaving %.1f%n",
                g.getMonth(), hb.sum(Household::households), hb.totalSavings(), hb.totalDebt(),
                hb.getHungerRate() * 100, hb.getWrittenOff(), hb.getTakenAway(), hb.getLeavingCity());
            for (Household c : hb.cells()) {
                if (c.households() < .5) continue;
                if (!c.isGoingShort() && !c.isCutOff() && !c.isLockedOut() && c.debt() <= 0) continue;
                out.printf("   %-40s x%,6.0f  take-home %7.3f  after bills %7.3f  basket %6.3f  saved %7.3f  owed %7.3f  rate %4.1f%%%s%s%s%n",
                    c.label(), c.households(), c.disposable(), c.afterFixed(), c.subsistence(),
                    c.savings(), c.debt(), c.rate() * 100,
                    c.isGoingShort() ? "  SHORT" : "", c.isCutOff() ? "  CUT OFF" : "",
                    c.isLockedOut() ? "  LOCKED " + c.lockout() : "");
            }
        }
        Health health = g.getHealth();
        // The months the dead waited, and the months their care went first (0.7.129).
        if (g.getHealthcare().getUnburied() > 0) monthsUnburied++;
        BuildingManager.Plan applied = g.getBuildingManager().getLastPlan();
        if (applied != null && !applied.deathCareFirst.isEmpty()) {
            monthsDeathCareFirst++;
            if (firstDeathCareFirst == 0) firstDeathCareFirst = g.getMonth();
            lastDeathCareFirst = g.getMonth();
        }
        // ...and the months the builders' own depots went first, off the top (0.7.130).
        if (applied != null && !applied.buildersFirst.isEmpty()) {
            monthsBuildersFirst++;
            if (firstBuildersFirst == 0) firstBuildersFirst = g.getMonth();
            lastBuildersFirst = g.getMonth();
            if (!applied.deathCareFirst.isEmpty()) monthsBothFirst++;
            for (String k : applied.buildersFirst) {
                if (applied.shareOf(k) > applied.ruleOf(k)) buildersFirstPoints += applied.shareOf(k) - applied.ruleOf(k);
            }
        }
        // ...and the months water was short, and those its works went first (SW2).
        if (g.getServicesManager().getUtilitiesHandler().getWaterServed() < 1) {
            monthsWaterShort++;
            boolean site = false;
            for (String k : g.getBuildingManager().citySiteKeys()) {
                int id = ConstructionControl.templateIdOf(k);
                site |= id >= 0 && BuildingManager.treatsWater(g.getBuildingManager().getTemplate(id));
            }
            if (site) monthsWaterShortOnSite++;
        }
        if (applied != null && !applied.waterFirst.isEmpty()) {
            monthsWaterFirst++;
            if (firstWaterFirst == 0) firstWaterFirst = g.getMonth();
            lastWaterFirst = g.getMonth();
            for (String k : applied.waterFirst.keySet()) waterFirstPoints += Math.max(0, applied.shareOf(k) - applied.ruleOf(k));
        }
        lastSickRate = health.getSickRate();
        if (lastSickRate > worstSickRate) worstSickRate = lastSickRate;
        workLostToIllness += lastSickRate;
        Sickness sickness = g.getSickness();
        for (AgeBand band : AgeBand.values()) illnessDeathsByBand[band.ordinal()] += sickness.getLastDeaths(band);
        for (AgeBand band : AgeBand.values()) deathsByBandRun[band.ordinal()] += g.getCohorts().getDeaths(band);
        orphanDeathsRun += g.getLastOrphanDeaths();
        unhousedDeathsRun += g.getLastUnhousedDeaths();
        allDeaths += g.getCohorts().getLastDeaths();
        personMonths += g.getPopulationManager().getPopulation();
        pricedOutSum += g.getHealthcare().getPricedOutTotal();
        careSkippedSum += g.getHouseholdBalance().getCareSkipped();
        studentInterestSum += g.getStudentLoanInterest();
        grantsSum += g.getEconomyManager().getStudentGrants();
        double longSick = sickness.peoplePastTwoMonths(g.getCohorts());
        if (longSick > worstLongSick) { worstLongSick = longSick; worstLongSickMonth = g.getMonth(); }
        Crime crime = g.getCrime();
        ham.citybuildersim.sectors.BusinessServices bsm = g.getSectors().businessServices();
        double seatsNow = bsm.getSeats();
        if (seatsNow > peakSeats) { peakSeats = seatsNow; peakSeatsMonth = g.getMonth(); }
        if (seatsNow > 0) { monthsWithSeats++; lastSeatMonth = g.getMonth(); }
        serviceExportsRun += bsm.statement().exports;
        ham.citybuildersim.sectors.Haulage haul = g.getSectors().freight().haulage();
        double haulShare = haul.getShare();
        if (haulShare < 1 && haulShortMonths++ == 0) haulFirstShort = g.getMonth();
        if (haulShare < .9) haulUnder90Months++;
        if (haulShare < haulWorstShare) { haulWorstShare = haulShare; haulWorstMonth = g.getMonth(); }
        // The deal (FR8): a sector short of what it was carried the month before, and the worst any sector's own share.
        if (haul.getStandingShare() < 1) haulStandingShortMonths++;
        for (Map.Entry<String, Double> dealt : haul.sectorShares().entrySet()) {
            if (dealt.getValue() < haulWorstSectorShare) {
                haulWorstSectorShare = dealt.getValue();
                haulWorstSector = dealt.getKey();
                haulWorstSectorMonth = g.getMonth();
            }
        }
        haulTrucksPeak = Math.max(haulTrucksPeak, haul.trucks());
        haulRoomPeak = Math.max(haulRoomPeak, haul.depotRoom());
        haulBilledRun += haul.getBill();
        haulCarriedRun += haul.getCarried();
        // The Ports division's month (FR3): see THE PORTS DIVISION OVER THE RUN.
        ham.citybuildersim.sectors.PortDivision division = g.getSectors().freight().portDivision();
        for (Ports.Cargo k : Ports.Cargo.values()) {
            if (division.getBilled(k) > 0) portBilledMonths[k.ordinal()]++;
            portTonnesRun[k.ordinal()] += division.getTonnes(k);
            if (division.isQuoteKnown(k)) portLastQuote[k.ordinal()] = division.getQuote(k);
        }
        portHandlingRun += division.getHandlingBilled();
        portDuesRun += division.getDuesPaid();
        BuildingsTemplate bulkBerth = g.getBuildingManager().getTemplateByName("Bulk Berth");
        if (bulkBerth != null && Ports.berthMonth(bulkBerth) > 0) {
            double bulkUncovered = g.getPorts().uncovered(Ports.Cargo.DRY_BULK, Ports.berths(g.getBuildingManager()),
                    Ports.berthsOnSite(g.getBuildingManager()));
            double bulkShare = bulkUncovered / Ports.berthMonth(bulkBerth);
            if (bulkShare > portBestUncoveredShare) { portBestUncoveredShare = bulkShare; portBestUncoveredMonth = g.getMonth(); }
        }
        // The city's own bulk on the railway (FR6): see THE CITY'S OWN BULK ON THE RAILWAY OVER THE RUN.
        ham.citybuildersim.sectors.Freight homeRail = g.getSectors().freight();
        if (homeRail.getHomeShare() > 0) {
            homeRailMonths++;
            if (homeRailFirst == 0) homeRailFirst = g.getMonth();
            homeLastShare = homeRail.getHomeShare();
        }
        if (homeRail.hasPortYard()) portYardMonths++;
        homeRailedRun += homeRail.getHomeRailed();
        quayRailedRun += homeRail.getQuayRailed();
        homeBilledRun += homeRail.getHomeBill();
        // The roads and the rails by year (FR7): see THE ROADS AND THE RAILS BY YEAR.
        for (int k = 0; k < BY_YEAR.length; k++) {
            long n = qty(g, BY_YEAR[k]);
            if (n > 0 && byYearFirst[k] == 0) byYearFirst[k] = g.getMonth();
            int at = g.getMonth() / 1000 - 1;
            if (g.getMonth() % 1000 == 0 && at >= 0 && at < 3) byYearAt[k][at] = n;
        }
        if (g.getMonth() % 12 == 0) {
            boolean streets = false, highways = false;
            for (CityNeeds.Need need : CityNeeds.needsYou(g)) {
                streets |= need.kind() == CityNeeds.Kind.ROADS;
                highways |= need.kind() == CityNeeds.Kind.HIGHWAYS;
            }
            needsLooks++;
            if (streets) needsStreets++;
            if (highways) needsHighways++;
            if (streets && highways && needsBoth++ == 0) needsBothFirst = g.getMonth();
        }

        crimeMonths++;
        crimeVsSum += crime.getRateVsCanada();
        coverageSum += crime.getCoverage();
        if (crime.getRateVsCanada() > worstCrimeVs) { worstCrimeVs = crime.getRateVsCanada(); worstCrimeMonth = g.getMonth(); }
        killedRun += g.getCohorts().getKilled(AgeBand.ADULT);
        stolenRun += crime.getStolen();
        caughtRun += crime.getCaught();
        notHeldRun += crime.getNotHeld();
        worstPrisoners = Math.max(worstPrisoners, crime.prisoners());
        ForeignAccounts fxRun = g.getForeignAccounts();
        if (fxRun.getRate() > peakRate) { peakRate = fxRun.getRate(); peakRateMonth = g.getMonth(); }
        if (fxRun.getRate() > FAR_FROM_PARITY * fxRun.getParity()) monthsFarFromParity++;
        if (fxRun.getRate() >= fxRun.getMaxRate() * (1 - 1e-9)) monthsAtGuard++;
        double vaultNow = fxRun.getReservesUsd();
        if (vaultNow < vaultLow) { vaultLow = vaultNow; vaultLowMonth = g.getMonth(); }
        // Against THIS city's founders' dollars (0.7.10), which the preset chose.
        if (halfGoneMonth == 0 && vaultNow < g.getFoundingReserveUsd() / 2) halfGoneMonth = g.getMonth();
        if (emptyMonth == 0 && vaultNow < g.getFoundingReserveUsd() / 100) emptyMonth = g.getMonth();
        // The land office's month, struck with the budget's (0.7.6).
        if (fxRun.getLandUsdThisMonth() > 0) {
            monthsLandBought++;
            landLocalRun += fxRun.getLandLocalThisMonth();
        }
        double soldUsd = fxRun.getDefenceUsd();
        if (soldUsd > 0) {
            monthsDefended++;
            defendedUsdRun += soldUsd;
            if (soldUsd > peakDefenceUsd) { peakDefenceUsd = soldUsd; peakDefenceMonth = g.getMonth(); }
        }
        countTheFloat(g);
        dialPath.add(g.getDebtManager().getPolicyRate());
        double spendNow = g.getHouseholdBalance().getSpendFactor();
        if (spendNow < spendLow) { spendLow = spendNow; spendLowMonth = g.getMonth(); }
        if (spendNow > spendHigh) { spendHigh = spendNow; spendHighMonth = g.getMonth(); }
        spendPath.add(spendNow);
        if (g.getBank().isDepositPayoutHeld()) {
            depositCappedMonths++;
            if (depositCappedFirst == 0) depositCappedFirst = g.getMonth();
            depositCappedLast = g.getMonth();
        }
        {
            Bank bk = g.getBank();
            int k = bankMonths % 12;
            bankNii[k] = bk.netInterestIncome();
            bankFees[k] = bk.feeIncome();
            bankOther[k] = bk.getTradingIncome() + bk.getPaperGains();
            bankOpex[k] = bk.operatingExpenses();
            bankNet[k] = bk.getNetIncome();
            bankEquityRing[k] = bk.equity();
            bankAssetsRing[k] = bk.totalAssets();
            bankLossRing[k] = bk.getWriteOffs();
            bankAtRiskRing[k] = bk.getSectorBook() + bk.getHouseholdBook();
            bankMonths++;
            double pol = g.getDebtManager().getPolicyRate();
            if (pol > .001 && bk.getBranches() > 0) {
                shareSum += bk.depositRate() / pol;
                shareMonths++;
            }
            sharePolicy += pol;
            sharePolicySq += pol * pol;
            shareDeposit += bk.depositRate();
            sharePolicyDeposit += pol * bk.depositRate();
            bankYear(g);
        }
        if (g.getPriceIndex().hasRate()) inflationPath.add(g.getPriceIndex().inflation());
        if (health.isOutbreak()) {
            monthsInOutbreak++;
            if (!wasInOutbreak) outbreaks++;
        }
        wasInOutbreak = health.isOutbreak();

        Migration mig = g.getMigration();
        if (mig.decliningShare() > 0) monthsAnyTierDeclining++;
        if (mig.getLastDepartures() > 0) monthsPeopleLeft++;
        totalDepartures += mig.getLastDepartures();
        totalArrivals += mig.getLastArrivals();

        if (p.getWorkforce() > p.getPopulation()) {
            flag(month, "more workers than residents",
                    p.getWorkforce() + " of " + p.getPopulation());
        }

        // Backlog item 7: getStoreIncome() sells without capping at stock.
        // Every sector's every stock and pantry, since the sector template.
        for (Sector s : g.getSectors().all()) {
            for (Good good : Good.values()) {
                if (s.getStock(good) < -1e-9) {
                    flag(month, "negative stock", s.key() + " " + good + " " + s.getStock(good));
                }
                if (s.getPantry(good) < -1e-9) {
                    flag(month, "negative pantry", s.key() + " " + good + " " + s.getPantry(good));
                }
            }
        }

        // Land committed can never exceed land owned; the difference is what a
        // build order is allowed to draw on.
        if (l.getAllocatedSqFt() > l.getOwnedSqFt() + 1e-6) {
            flag(month, "more land committed than owned",
                    String.format("%.0f of %.0f", l.getAllocatedSqFt(), l.getOwnedSqFt()));
        }

        if (g.getDebtManager().getAllPrincipal() < 0) {
            flag(month, "negative city debt", "" + g.getDebtManager().getAllPrincipal());
        }

        if (roads.getCapacity() < InfrastructureManager.BASE_CAPACITY - 1e-9) {
            flag(month, "road capacity below the base network", "" + roads.getCapacity());
        }
        if (roads.getLoad() < 0) {
            flag(month, "negative road load", "" + roads.getLoad());
        }
        double ratio = roads.getThroughputRatio();
        if (ratio < InfrastructureManager.MIN_THROUGHPUT - 1e-9 || ratio > 1 + 1e-9) {
            flag(month, "road throughput outside its bounds", "" + ratio);
        }

        double energy = g.getEnergyRatio();
        double water = g.getWaterRatio();
        if (energy < 0 || energy > 1 + 1e-9) {
            flag(month, "energy ratio outside 0..1", "" + energy);
        }
        if (water < 0 || water > 1 + 1e-9) {
            flag(month, "water ratio outside 0..1", "" + water);
        }

        for (BuildingsTemplate t : b.getTemplates()) {
            if (b.getQuantity(t.getId()) < 0) {
                flag(month, "negative building count", t.getName());
            }
        }

        for (String sector : Sectors.KEYS) {
            BusinessDebtManager credit = e.getBusinessDebtManager();
            double principal = credit.getPrincipal(sector);
            finite(month, "business debt (" + sector + ")", principal);
            finite(month, "business rate (" + sector + ")", credit.getRate(sector));
            finite(month, "business leverage (" + sector + ")", credit.getLeverage(sector));
            if (principal < -1e-6) {
                flag(month, "negative business debt", sector + " " + principal);
            }
        }

        /*
         * Everything the save actually writes.
         *
         * Gson refuses to serialise NaN or Infinity - it throws
         * IllegalArgumentException rather than writing it - so ONE field going
         * non-finite anywhere in the city means every save from that moment on
         * fails, including the autosave, which fires inside a skip where the
         * player cannot see the error. Finding the first month it happens and
         * the name of the field is the whole job; a save that throws is not a
         * degraded save, it is no save at all.
         */
        finite(month, "SAVE: construction unearned revenue",
                g.getSectors().construction().getUnearnedRevenue());
        finite(month, "SAVE: construction backlog",
                g.getSectors().construction().getBacklogPoints());
        // Every sector, whole, the way the save carries it.
        for (Sector s : g.getSectors().all()) {
            String k = "SAVE: " + s.key() + " ";
            finite(month, k + "cash", s.getCash());
            finite(month, k + "interest", s.getInterestExpense());
            finite(month, k + "property tax", s.getPropertyTaxExpense());
            finite(month, k + "maintenance", s.getMaintenanceExpense());
            for (Good good : Good.values()) {
                finite(month, k + "stock " + good, s.getStock(good));
                finite(month, k + "pantry " + good, s.getPantry(good));
            }
            Sector.Statement st = s.statement();
            finite(month, k + "revenue", st.revenue);
            finite(month, k + "inputs", st.inputs);
            finite(month, k + "payroll", st.payroll);
            finite(month, k + "sales tax", st.salesTax);
            finite(month, k + "net income", st.netIncome);
            finite(month, k + "pending revenue", s.pending().revenue());
            finite(month, k + "pending purchases", s.pending().purchases());
            for (java.util.Map.Entry<String, Double> x : s.toState().extras.entrySet()) {
                finite(month, k + x.getKey(), x.getValue());
            }
        }
        for (GoodsMarket m : g.getMarkets().all()) {
            String k = "SAVE: market " + m.good() + " ";
            finite(month, k + "price", m.getLocalPrice());
            finite(month, k + "demand", m.getDemand());
            finite(month, k + "supply", m.getSupply());
        }
        finite(month, "SAVE: household savings", g.getHouseholds().getCumulativeSaving());
        finite(month, "SAVE: land owned", l.getOwnedSqFt());
        finite(month, "SAVE: land price", l.getPricePerSqFt());
        finite(month, "SAVE: property tax charged", e.getTotalPropertyTax());
        finite(month, "SAVE: accrued city interest", e.getExpenses());

        finiteArray(month, "SAVE: national accounts", e.getNationalAccountsState());
        for (double[] offer : l.getMarket().getOffersState()) finiteArray(month, "SAVE: land offers", offer);

        finite(month, "iron reserves", l.getIronReserveTonnes());

        if (l.getIronReserveTonnes() < 0) {
            flag(month, "negative iron reserves", "" + l.getIronReserveTonnes());
        }
        if (g.minesCommitted() > l.getIronDeposits()) {
            flag(month, "more mines than deposits",
                    g.minesCommitted() + " on " + l.getIronDeposits());
        }
        // ...and the wells on the oil (0.7.62).
        if (l.getOilReserveTonnes() < 0) flag(month, "negative oil reserves", "" + l.getOilReserveTonnes());
        if (g.wellsCommitted() > l.getOilSites()) {
            flag(month, "more wells than oil sites", g.wellsCommitted() + " on " + l.getOilSites());
        }
        // Six places a side (0.7.67): a place may wait empty, but only while its side has no room for it.
        int roomy = l.getMarket().emptyWithRoom();
        if (roomy > 0) {
            flag(month, "the land office leaves a place empty with room for it",
                    roomy + " of " + (LandMarket.OFFERS - l.getListing().size()) + " empty");
        }

        // Every band-priced good stays inside its band.
        for (GoodsMarket m : g.getMarkets().all()) {
            if (m.good().pricing() != Good.Pricing.BAND) continue;
            double price = m.getLocalPrice();
            if (price < m.floor() - 1e-9 || price > m.ceiling() + 1e-9) {
                flag(month, m.good() + " price outside its band", "" + price);
            }
        }
    }

    static void finiteArray(int month, String what, double[] values) {
        if (values == null) return;
        for (int i = 0; i < values.length; i++) {
            finite(month, what + "[" + i + "]", values[i]);
        }
    }

    static void finite(int month, String what, double value) {
        if (Double.isNaN(value)) {
            flag(month, what + " went NaN", "NaN");
        } else if (Double.isInfinite(value)) {
            flag(month, what + " went infinite", "" + value);
        }
    }

    /* ===================================================================
       THE ADVISOR

       What a player would do on looking at the city. One or two moves per
       stop, in priority order, because that is what a person does - they fix
       the thing that is obviously wrong and press on.
       =================================================================== */

    /**
     * ONE THING THE CITY COULD DO, AND WHAT IT IS WORTH.
     *
     * Everything is priced in the same unit - monthly output, gained or
     * restored - so a road and a clinic and a grocery can be compared without
     * anybody deciding in advance which matters more. That comparison is the
     * whole point; see advise().
     */
    record Move(String label, double lost, java.util.function.BooleanSupplier act) { }

    /* =====================================================================
       WHO IS PLAYING (2026-09-17)

       Jerus asked why the shops run at half rate. The answer turned out to be
       nothing to do with the shops: measured over six hundred months of the
       same city, an attentive player takes the operating rate from 0.62 to
       0.89, hunger from 42% to 22% and sickness from 27.6% to 9.5%, purely by
       putting up power, water, streets, clinics and cemeteries as the city
       grows. The model is fine. THE PLAYER WAS THE PROBLEM.

       AND NOT BECAUSE advise() IS BAD - it ranks constraints by the output
       each shortage is costing, which is the right rule and has its own essay
       above. It is the RHYTHM. The loop below skips six to a hundred and
       twenty months at a stretch, averaging fifty-four, and then allows three
       moves. That is deliberate and the comment there says why: it is the
       length a person actually clicks. But a city left alone for a century
       between decisions is permanently behind its own growth, so every number
       this harness has ever reported was measured in a city in crisis from
       neglect - which is a fine robustness test and a poor instrument for
       measuring anything else.

       SO THERE ARE TWO PLAYERS NOW, and the default is unchanged. Without the
       flag this file plays exactly as it always has, so every ensemble in the
       project docs stays comparable to the digit - which is the whole reason
       for a flag rather than a fix. With -Dplaytest.player=attentive it checks
       in yearly and gets eight moves: still no cleverness, still the same
       advise(), just somebody who looks at the city more than twice a century.
       ===================================================================== */

    /** True when this run is played by somebody paying attention. */
    static final boolean ATTENTIVE = "attentive".equalsIgnoreCase(
            System.getProperty("playtest.player", "occasional"));

    /** Months the player will let pass before looking, at most. */
    static int longestSkip() { return ATTENTIVE ? 12 : Integer.MAX_VALUE; }

    /** -Dplaytest.schools=true: the city builds schools, which the advisor never does. See the founding. */
    static final boolean SCHOOLS = Boolean.getBoolean("playtest.schools");

    /** -Dplaytest.childcare=true (0.7.71, batch N2): the city builds childcare by the build advice's own card, which the advisor never does. See childcareWhenNeeded(). */
    static final boolean CHILDCARE = Boolean.getBoolean("playtest.childcare");

    /**
     * -Dplaytest.autobuild=true (0.7.73, batch N4): the player turns automatic
     * building on at the founding (AutoBuilder, at its defaults) and leaves it
     * the city's works - the advisor's power, water, road and transit,
     * healthcare, burial, police and cells moves are not offered, and the
     * schools and childcare flags are its - while it does the rest as it
     * always has: the ground, iron, homes, shops, the builders, food and jobs.
     * AW1 makes this the default for the standalone playtest and ensemble,
     * with cash building beyond the debt limit. An explicit false selects
     * the scored advisor. Borrowing harnesses set this flag for their own
     * fixture, as AutoBuildCheck does, and put it back.
     */
    static boolean AUTOBUILD = Boolean.getBoolean("playtest.autobuild");

    /** The standalone test city's works, selected once at founding by both normal entry points (AW1). */
    static void startAutomaticWorks(Game g) {
        AUTOBUILD = Boolean.parseBoolean(System.getProperty("playtest.autobuild", "true"));
        if (AUTOBUILD) {
            g.getAutoBuilder().setCashAnyway(true, g.getDecisions());
            g.getAutoBuilder().setOn(true, g.getDecisions());
        }
    }

    /* ===================================================================
       THE CITY'S ESSENTIAL WORKS (AW1, 2026-11-12)
       =================================================================== */

    /** A service under a fifth served is counted each month, including the founding. */
    static final double WORKS_LOW = .20;
    static int worksMonths, worksOffMonths, worksDebtIdleMonths, worksLowMonths;
    static final Map<String, Integer> worksLow = new LinkedHashMap<>();
    static final Map<String, Double> worksMin = new LinkedHashMap<>();
    static final Map<String, Integer> worksReasons = new LinkedHashMap<>();
    static final Map<String, Long> worksPowerOrders = new LinkedHashMap<>();
    /** ...and by the decade of the calendar they were ordered in (PW3: spec-electricity 6's third measure, against 2.9's table). */
    static final Map<Integer, Map<String, Long>> worksPowerByDecade = new java.util.TreeMap<>();
    static final Map<String, Integer> worksLowLater = new LinkedHashMap<>();
    /** Jerus's HW1 bar: near full service, with the length and cause of every dip visible. */
    static final double WORKS_NEAR = .90;
    static final Map<String, Integer> worksUnder90 = new LinkedHashMap<>(), worksSpell = new LinkedHashMap<>(),
            worksLongest = new LinkedHashMap<>(), worksLongestEnd = new LinkedHashMap<>(), worksShortReasons = new LinkedHashMap<>();
    static final Map<String, Double> worksSpellLead = new LinkedHashMap<>(), worksLongestLead = new LinkedHashMap<>();
    static final Map<String, Map<String, Integer>> worksSpellReasons = new LinkedHashMap<>(),
            worksLongestReasons = new LinkedHashMap<>();

    /** Staffed supply over today's demand, capped at full service, with no demand fully served. */
    static Map<String, Double> worksShares(Game g) {
        Map<String, Double> shares = new LinkedHashMap<>();
        for (String category : List.of(BuildAdvice.UTILITIES, BuildAdvice.ROADS, BuildAdvice.HEALTHCARE,
                BuildAdvice.EDUCATION, BuildAdvice.SAFETY)) {
            for (BuildAdvice.Measure m : BuildAdvice.measuresOf(category)) {
                switch (m.kind()) {
                    case POWER: case WATER: case ROADS: case HIGHWAYS: case CARE: case DEATH: case PLOTS: case SCHOOL: case POLICE: case CELLS:
                        double[] sd = BuildAdvice.supplyDemand(g, m, Map.of());
                        shares.put(m.label(), !BuildAdvice.warranted(g, m) || !(sd[1] > 0)
                                ? 1 : Math.max(0, Math.min(1, sd[0] / sd[1])));
                        break;
                    default: break;
                }
            }
        }
        return shares;
    }

    /** Counts what the month's pass could do, then reads the service the completed month delivered. */
    static void countWorks(Game g, boolean on, boolean over, int ordersBefore) {
        worksMonths++;
        if (!on) worksOffMonths++;
        if (on && over && g.getAutoBuilder().getOrders() == ordersBefore) worksDebtIdleMonths++;
        for (AutoBuilder.Step s : g.getAutoBuilder().steps()) {
            if (s.measure().kind() == BuildAdvice.Kind.POWER && s.ordered() > 0) {
                worksPowerOrders.merge(s.building(), s.ordered(), Long::sum);
                worksPowerByDecade.computeIfAbsent(CityCalendar.yearOf(g.getMonth()) / 10 * 10, k -> new LinkedHashMap<>())
                        .merge(s.building(), s.ordered(), Long::sum);
            }
            if (s.measure().kind() == BuildAdvice.Kind.HIGHWAYS || s.measure().kind() == BuildAdvice.Kind.ROADS
                    || s.measure().kind() == BuildAdvice.Kind.POLICE) {
                worksReasons.merge(s.measure().label() + " " + s.outcome() + "/" + s.cut(), 1, Integer::sum);
                if (out != null && g.getMonth() % 120 == 0) out.printf("  works decision m%d %s%n", g.getMonth(), s);
            }
        }
        if (out != null) for (String value : g.getAutoBuilder().powerValues())
            out.printf("  power choice m%d %s%n", g.getMonth(), value);
        boolean low = false;
        Map<String, Double> shares = worksShares(g);
        for (Map.Entry<String, Double> e : shares.entrySet()) {
            worksUnder90.putIfAbsent(e.getKey(), 0);
            worksLow.putIfAbsent(e.getKey(), 0);
            int spell = e.getValue() < WORKS_NEAR ? worksSpell.getOrDefault(e.getKey(), 0) + 1 : 0;
            worksSpell.put(e.getKey(), spell);
            if (spell == 0) {
                worksSpellLead.remove(e.getKey());
                worksSpellReasons.remove(e.getKey());
            }
            if (spell > 0) {
                worksUnder90.merge(e.getKey(), 1, Integer::sum);
                AutoBuilder.Step step = g.getAutoBuilder().steps().stream()
                        .filter(s -> s.measure().label().equals(e.getKey())).findFirst().orElse(null);
                String reason = step == null ? "not offered" : step.outcome() + "/" + step.cut();
                worksShortReasons.merge(e.getKey() + " " + reason, 1, Integer::sum);
                worksSpellReasons.computeIfAbsent(e.getKey(), key -> new LinkedHashMap<>())
                        .merge(reason, 1, Integer::sum);
                if (step != null && !worksSpellLead.containsKey(e.getKey())) {
                    double first = BuildAdvice.firstCompletion(g, step.measure(), BuildAdvice.onSite(g, step.measure()));
                    if (Double.isFinite(first)) worksSpellLead.put(e.getKey(), first);
                }
            }
            if (spell > worksLongest.getOrDefault(e.getKey(), 0)) {
                worksLongest.put(e.getKey(), spell);
                worksLongestEnd.put(e.getKey(), g.getMonth());
                worksLongestReasons.put(e.getKey(), new LinkedHashMap<>(worksSpellReasons.get(e.getKey())));
                worksLongestLead.put(e.getKey(), worksSpellLead.getOrDefault(e.getKey(), Double.NaN));
            }
            worksMin.merge(e.getKey(), e.getValue(), Math::min);
            if (e.getValue() < WORKS_LOW) {
                worksLow.merge(e.getKey(), 1, Integer::sum);
                if (g.getMonth() > HELD_AFTER) worksLowLater.merge(e.getKey(), 1, Integer::sum);
                low = true;
            }
        }
        if (low) worksLowMonths++;
        if (out != null && g.getMonth() % 120 == 0) out.printf("  works m%d served %s%n", g.getMonth(), shares);
    }

    /** Whether any education dial or the schools flag was set, so the summary says what they did. */
    static boolean educationSet = false;

    /* =====================================================================
       THE RATE, HELD (2026-09-21) - the measurement 7.0 turns green

       Jerus, on the central bank: "the short term rates, aka the one you
       choose, those should be basically the tbill rate". Before the central
       bank is built there has to be a number that says what the policy rate
       does to inflation TODAY, or 7.0 has nothing to turn from red to green.

       -Dplaytest.policyRate=<annual> holds the dial at that rate from the
       month the currency is allowed to move - the first month past
       HELD_AFTER - to the end of the run, instead of the
       advisor's quarter-steps toward the rule; the summary says it was held.
       The way the education flags hold theirs: set, and left. Unset, the
       advisor sets the dial as it always has and the run is the run it
       always was, to the byte. MonetaryCheck section 6 is the same question
       asked of one founding for five years - and since 0.7.3 it is asserted
       there, the demand channel in: inflation falls with the rate. Here it is
       still a measurement, over a whole run.
       ===================================================================== */

    /**
     * The owner line under -Dplaytest.owners=on|off (BO1-S), or null for the city's own dial (OwnerHousehold.IN_CITIES); set, the
     * report prints OwnerCheck's probe row at its months (OWNERS m...), so the line is measured on the playtest's own city.
     */
    static final Boolean OWNERS = System.getProperty("playtest.owners") == null
            ? null : "on".equals(System.getProperty("playtest.owners").trim());

    /** The rate the dial is held at under -Dplaytest.policyRate, or null when the advisor sets it. */
    static final Double POLICY_RATE = System.getProperty("playtest.policyRate") == null
            ? null : Double.valueOf(System.getProperty("playtest.policyRate"));

    /** The month the held runs start after: the currency's settling months until XR1, kept at 24 so the held runs and the ensemble start where they always did. */
    public static final int HELD_AFTER = 24;

    /** True once the dial is the flag's rather than the advisor's: the flag is set and the held months have begun. */
    static boolean holdsPolicyRate(Game g) {
        return POLICY_RATE != null && g.getMonth() > HELD_AFTER;
    }

    /* =====================================================================
       THE FOUNDING, AS A CHOICE (0.7.10)

       -Dplaytest.founding=lean|standard|wealthy founds the city on one of
       Founding's presets: Lean's D$25M and US$10M, Standard's D$100M and
       US$25M (Game's two constants, the default), or Wealthy's D$2.5B and
       US$1B - the start every city had from 0.6.10 to 0.7.9. The name stays
       Danzik and the world the default, so the only thing the flag moves is
       the money. A run on wealthy is the 0.7.9 run to the byte, which is the
       proof that making the founding a choice changed nothing else.

       ...AND insane (0.7.14): D$0 and US$0, the ground owed abroad on a
       dollar bond. Its player borrows the village's invoice on the build
       screen's bond before placing a house (borrowForTheVillage()), and
       every later stage of the village the treasury is short of on the
       funding page's bond (villageBuild()); every other founding builds its
       village as before, to the byte.
       ===================================================================== */

    /** The founding preset under -Dplaytest.founding, standard when unset. */
    static final Founding.Preset FOUNDING = Founding.Preset.valueOf(
            System.getProperty("playtest.founding", "standard").trim().toUpperCase(java.util.Locale.ROOT));

    /** The city the run founds: Danzik, on the flag's preset, in the default world, on the flag's path (see THE WORLD BEYOND THE CITY). */
    static Founding founding() {
        return Founding.named(Founding.DEFAULT_CITY_NAME, FOUNDING, WorldEconomy.DEFAULT_MEAN_INFLATION)
                .withPath(PATH, PATH_SEED);
    }

    /** Whether the run founds its city the 1900 way (R1d): the default since R1g, today's city under -Dplaytest.founded=today. */
    static final boolean FOUNDED_1900 = "1900".equals(System.getProperty("playtest.founded", "1900").trim());

    /**
     * The city the playtest itself plays - main(), probeCity() and the ensemble: founding(), or earthFounding() round {@code earthSpot} when
     * it is not null, founded the 1900 way under FOUNDED_1900 (research known as of 1900, its equipment unfitted, 1901's wages). WHY A FLAG
     * (R1d call 1): the 1900 city stalls - R1d's run had 472 people at month 60 and 159 at month 900, against today's city's 1,674 and
     * 23,180 - so the gate kept auditing today's grown city until R1g made the 1900 one grow (docs/queue/R1g-notes.md: its home and its
     * apprentices), and it plays the 1900 city since; the harnesses that borrow founding() keep today's city either way, and so
     * do those that ask probeTodayCity().
     */
    static Founding played(String earthSpot) {
        Founding city = earthSpot == null ? founding() : earthFounding(earthSpot);
        return FOUNDED_1900 ? city.withUnfitted(true) : city;
    }

    /* =====================================================================
       THE WORLD BEYOND THE CITY (WN1; spec-nations 7.3)

       -Dplaytest.world=historical|random (any case) founds the city on that
       path of the nations beyond it, and -Dplaytest.pathSeed=<whole number>
       draws it from that seed; unset they are Nations.DEFAULT_PATH and
       Nations.DEFAULT_SEED, the founding exactly as it was. Without the
       world file nothing in the economy reads the path, so the run is the
       same to the byte whichever they say; with it the world market trades
       on it (WN3). The run prints nothing of them.
       ===================================================================== */

    /** The path under -Dplaytest.world, Nations.DEFAULT_PATH when unset. */
    static final Nations.Path PATH = System.getProperty("playtest.world") == null ? Nations.DEFAULT_PATH
            : Nations.Path.valueOf(System.getProperty("playtest.world").trim().toUpperCase(java.util.Locale.ROOT));

    /** The path's seed under -Dplaytest.pathSeed, Nations.DEFAULT_SEED when unset. */
    static final long PATH_SEED = Long.parseLong(
            System.getProperty("playtest.pathSeed", String.valueOf(Nations.DEFAULT_SEED)).trim());

    /* =====================================================================
       ON THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 8)

       --earth <spot> (or -Dplaytest.earth=<spot>) founds the run's city on
       the real Earth: the spot a place's name, found as the founding
       screen's search finds it (EarthSite.search(), its first hit), or
       "lat,lon" in degrees - on the game's data (EarthSite.gameData(), the
       file at EarthData.DATA_FILE or -Dcbs.earth), the default world's seed
       and everything else as the default run. Its trace is its own baseline
       (pte07121, `--earth rotterdam`); unset, nothing here runs and the run
       is the one it always was. Without the data the run stops, saying so.
       ===================================================================== */

    /** The spot under --earth or -Dplaytest.earth: a place's name or "lat,lon"; null for the default world. */
    static String EARTH = System.getProperty("playtest.earth");

    /** The founding on the real Earth round a spot (see the banner); throws, saying why, when the data or the spot is not to be had. */
    static Founding earthFounding(String spot) {
        EarthSite.Data data = EarthSite.gameData();
        if (!data.here()) throw new IllegalStateException(data.words());
        String t = spot.trim();
        double lat, lon;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(-?[0-9.]+)\\s*,\\s*(-?[0-9.]+)").matcher(t);
        if (m.matches()) {
            lat = Double.parseDouble(m.group(1));
            lon = Double.parseDouble(m.group(2));
        } else {
            List<EarthData.Place> hits = EarthSite.search(data.reader(), t, 1);
            if (hits.isEmpty()) throw new IllegalStateException("no place called " + t + " in the Earth's data");
            lat = hits.get(0).lat();
            lon = hits.get(0).lon();
            earthPlace = hits.get(0).name();
        }
        return founding().onEarth(lat, lon);
    }

    /** The place --earth named, for the report; null for a spot given as figures. */
    static String earthPlace;

    /**
     * A city founded on the real Earth round a spot and played `months` months as the playtest plays it (ET2: the
     * run SlopeCheck 9 counts, for tools.SlopeRenders, which draws the map of the city this returns): the village's
     * first orders, then the advice's moves between runs of 6 to 120 months, every line of the game's log sent to
     * `silent`. `files` is a scratch folder's (GameFiles.scratch()), never the real saves'. The run's findings are
     * left in `findings`; a caller that wants them clean clears them first.
     */
    public static Game earthCity(String spot, int months, GameFiles files, PrintStream silent) {
        PrintStream was = out, realOut = System.out;
        out = silent;
        System.setOut(silent);
        try {
            Game g = new Game(files, earthFounding(spot));
            g.run();
            g.getDebtManager().setAutopilot(AUTOPILOT);
            g.setRolloverMode(ROLLOVER);
            g.setRescueMode(TreasuryFund.RescueMode.AUTOMATIC);
            g.getCityMap();
            layoutOn = true;
            villageBuild(g, "House", 40);
            villageBuild(g, "Convenience Store", 3);
            villageBuild(g, "Mixed Farm", 2);
            run(g, 3);
            villageBuild(g, "House", 20);
            run(g, 4);
            villageBuild(g, "Convenience Store", 2);
            villageBuild(g, "Construction Depot", 1);
            run(g, 5);
            advise(g);
            run(g, 6);
            int stop = 0;
            while (g.getMonth() < months) {
                stop++;
                int skip = switch (stop % 6) { case 0 -> 100; case 1 -> 12; case 2 -> 24; case 3 -> 60; case 4 -> 6; default -> 120; };
                // ...its ground watched across the skip, as main()'s (LP-G1).
                skipWatchingGround(g, Math.min(skip, months - g.getMonth()), () -> run(g, 1));
                if (g.getMonth() >= months) break;
                for (int move = 0; move < movesPerLook(); move++) {
                    if (advise(g) == null) break;
                    run(g, 1);
                }
                run(g, 2);
            }
            return g;
        } finally {
            out = was;
            System.setOut(realOut);
        }
    }

    /* =====================================================================
       THE TRACE, BESIDE THE REPORT (0.7.10)

       -Dplaytest.trace=<prefix> writes eight files (two at 0.7.10, the rest
       below) and never a line of the report, so a traced run's report is
       the untraced run's to the byte:
       <prefix>-month.csv, one row a month - the treasury, its debt and what
       servicing it costs against revenue, the four ways a treasury goes short
       (the central bank's advances, arrears, notes and T-bills, the
       overdraft), the vault and the defence, the currency against its guard,
       the price level, the bank's failures, the refused skips and the
       advisor's refusals for money - and <prefix>-borrow.csv, one row for
       every piece of city paper the month it first appears: what it is, its
       face in local money, the yield it was issued at, and what the advisor
       was trying to build when it borrowed, if it was. The founding batch's
       ensembles are read off these (the project's founding-a-city.md).

       ...AND A THIRD, <prefix>-house.csv (0.7.11): the landlords' month -
       the homes, the people, the jobs and the pressure; both rents against
       what a new home requires and the break-even; the landlord's till,
       assets and debt, its mortgages and its bullets apart; the insured
       rate beside prime and its own quote; the insurance's premiums and
       claims; the principal its mortgages paid and the terms renewed or
       fallen due; and the advisor's line, whose words say why it built or
       did not. The mortgage batch's ensembles are read off it.

       ...AND A FOURTH AND A FIFTH (0.7.11, round 2): <prefix>-pop.csv, the
       people's month - who lives here by age, what migration aimed at and
       did and the pulls behind it, the two housing markets, the jobs and
       the households (tracePop()); and <prefix>-bank.csv, the bank's month -
       its equity against the exposure and the weighted book, both ratios
       and both targets and which requirement binds, its stance, its
       branches and the months they have not paid, and the insured rate's
       parts (countLeverage()).

       ...AND A SIXTH, <prefix>-bonds.csv (0.7.12): a row a month of THE
       BONDS (countBonds()).

       ...AND A SEVENTH, <prefix>-build.csv (0.7.17): the builders, the
       doors and the wage bill - the homes against the households who want
       a door, who is doubled up and who has none, the unskilled premium,
       the builders' plant, staffing, output, repairs, what the sites were
       left and how much of it they used, their month's result, the
       landlords' orders on site, output parked on a stack past what it
       owes, every employer's payroll against what the households were
       paid, and the builders' posts offered against their posts and the
       need they were struck on (traceBuild()). Round 1 of 0.7.17 is read
       off it.

       ...AND AN EIGHTH, <prefix>-labour.csv (0.7.18): the labour market by
       band - posts offered, the band's own workers, the supply the wage is
       priced against, posts filled, tightness, multiple and premium - the
       graduates holding unskilled posts, the month's arrivals and the
       unskilled among them, and the city's own hospitals' and schools'
       posts and how many of them are staffed (traceLabour()). Round 2 of
       0.7.18 is read off it.
       ===================================================================== */

    /** The trace's prefix under -Dplaytest.trace, or null. */
    static final String TRACE = System.getProperty("playtest.trace");
    static java.io.PrintWriter traceMonths, traceBorrow, traceHouse, tracePop, traceBank, traceBonds, traceBuild, traceLabour;
    /** The paper already written to the borrow file, by identity. */
    static final java.util.Set<Debt> paperSeen =
            java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    /**
     * Writes every piece of paper not yet written, with what it paid for -
     * called the moment the advisor borrows, so the purpose is its own, and
     * at the end of every month for whatever the game issued by itself.
     */
    static void notePaper(Game g, String purpose) {
        if (traceBorrow == null) return;
        for (Debt d : g.getDebtManager().getDebt()) {
            if (paperSeen.add(d)) {
                // The yield it was issued at; paper issued abroad records none, so its coupon.
                boolean yielded = d.getIssueYield() > 0;
                double rate = yielded ? d.getIssueYield()
                        : d instanceof LongTermBond term ? term.getCouponRate() : 0;
                traceBorrow.printf(java.util.Locale.ROOT, "%d,%s,%s,%b,%.3f,%.6f,%s,%d,%s%n",
                        g.getMonth(), d.getType().replace(',', ';'), d.getClass().getSimpleName(),
                        d.isForeign(), d.getOustandingPrincipal(), rate, yielded ? "yield" : "coupon",
                        d.getDuration(), purpose.replace(',', ';'));
            }
        }
    }

    static void traceOpen() {
        if (TRACE == null) return;
        try {
            traceMonths = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-month.csv")));
            traceBorrow = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-borrow.csv")));
            traceHouse = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-house.csv")));
            tracePop = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-pop.csv")));
            traceBank = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-bank.csv")));
            traceBonds = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-bonds.csv")));
            traceBuild = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-build.csv")));
            traceLabour = new java.io.PrintWriter(Files.newBufferedWriter(Path.of(TRACE + "-labour.csv")));
        } catch (java.io.IOException e) {
            throw new IllegalStateException("cannot write the trace at " + TRACE, e);
        }
        traceMonths.println("month,pop,cash,gdp,taxIncome,interest,cityDebt,foreignDebt,notes,advances,"
                + "arrears,overdraft,rate,parity,atGuard,index,inflation,vaultUsd,defenceUsd,"
                + "bankFails,policy,cityRate,refusedSkips,noMoney,stake,fundValue,fundCash,preferred,"
                + "floor,bankFloor,cbPaperShare,cbHeld,m0,cbBoughtHH,"
                + "cbParAtIssue,cbPaidAtIssue,cbBought,cbSold,bankPaidForPaper,"
                + "grant,revenue,luxNet,luxRevenue,luxMargin,sectorsPreTax,"
                + "bizCash,bizAbroad,bizDebt,bizBonds");
        traceBorrow.println("month,type,kind,foreign,face,rate,rateIs,months,for");
        traceHouse.println("month,pop,homes,households,capacity,jobs,latent,pressure,rentF,rentS,reqF,reqS,"
                + "breakEven,reCash,reAssets,rePrincipal,mortgages,mortgagePrincipal,bulletPrincipal,"
                + "mortgageRate,insuredRate,prime,reQuote,policy,index,inflation,unemployment,"
                + "premiums,claims,mortgageRepaid,renewed,fallenDue,reNet,reRaised,reDividends,why");
        tracePop.println("month,pop,babies,children,teens,adults,seniors,births,deaths,target,arrivals,departures,"
                + "crowding,residentsPerJob,affordPull,crimePull,crimeDepart,seniorPull,decliningShare,"
                + "familyHomes,studioHomes,familyPressure,studioPressure,jobs,unemployment,households");
        traceBank.println("month,equity,exposure,weighted,leverage,capitalRatio,levBinds,minimum,target,stance,"
                + "branches,uncovered,closed,insuredRate,insFtp,insRun,insCap,prime,policy,failures,levTarget,"
                + "capTarget,mortgageBook,netIncome,insuredRationed,"
                + "customers,accountFees,runCost,operating,feeCover,deposits,savings,capacity,window,laterCost,bankWhy");
        StringBuilder bondsHeader = new StringBuilder("month,bonds,face,faceHH,faceBank,faceCo,faceWorld,loans,issues,"
                + "issuedFace,avgCoupon,couponsHH,couponsBank,couponsCo,couponsAbroad,principalHH,principalBank,"
                + "principalCo,principalAbroad,lossHH,lossBank,lossCo,lossWorld,worldBought,worldSold,hhBought,hhSold,"
                + "hhBoughtAbroad,hhSoldAbroad,postedBuy,postedSell,filled,sellsPosted,sellsWaited,sellWaitedQty,trades,"
                + "herfindahl,addOn,addOnWeighted,bankBonds,prime,policy,bondRatio");
        for (int i = 0; i < Sectors.KEYS.length; i++) {
            bondsHeader.append(String.format(",L%d,B%d,rate%d,cpn%d,yld%d,conc%d,dL%d,dB%d,woL%d,woB%d", i, i, i, i, i, i, i, i, i, i));
        }
        traceBonds.println(bondsHeader);
        traceBuild.println("month,homes,households,seeking,doubledUp,stillUnplaced,arrivals,crowding,"
                + "unskFill,uPremium,consCap,consFill,consOut,maint,siteOut,consUtil,remainingPts,"
                + "consNet,consPayroll,depots,reOnSite,reOwed,banked,empPayroll,hhWage,consPostsOffered,consPosts,consNeed,"
                + "consRevenue,consPreTax,consSalesTax,escalation,workPricePerPoint,labourIndex,repairsBill,"
                + "rentalRebate,reInvested,cityOrderTax");
        StringBuilder labourHeader = new StringBuilder("month,labourForce,unemployment,arrivals,arrivalsNone,gradsInNone");
        for (WageBand band : WageBand.values()) {
            int b = band.ordinal();
            labourHeader.append(String.format(",posts%d,own%d,supply%d,filled%d,tight%d,mult%d,prem%d,wage%d", b, b, b, b, b, b, b, b));
        }
        labourHeader.append(",wageDoctor,healthPosts,healthFilled,schoolPosts,schoolFilled");
        traceLabour.println(labourHeader);
        // Closed however the run ends - a finding exits early too.
        Runtime.getRuntime().addShutdownHook(new Thread(LongPlaytest::traceClose));
    }

    static void traceMonth(Game g) {
        if (traceMonths == null) return;
        DebtManager paper = g.getDebtManager();
        notePaper(g, "");
        double notes = 0;
        for (Debt d : paper.getDebt()) {
            if (d instanceof ShortTermTBill) notes += d.getOustandingPrincipal();
        }
        ForeignAccounts fx = g.getForeignAccounts();
        int noMoney = 0;
        for (Map.Entry<String, Integer> r : refusals.entrySet()) {
            if (r.getKey().endsWith(": no money")) noMoney += r.getValue();
        }
        traceMonths.printf(java.util.Locale.ROOT,
                "%d,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.6f,%.6f,%d,%.6f,%.6f,%.3f,%.3f,%d,%.6f,%.6f,%d,%d,%.6f,%.3f,%.3f,%.3f,"
                + "%.6f,%.6f,%.6f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.4f,%.3f,"
                + "%.3f,%.3f,%.3f,%.3f%n",
                g.getMonth(), g.getPopulationManager().getPopulation(), g.getCash(),
                g.getEconomyManager().getMonthGdp(), g.getEconomyManager().getTaxIncome(),
                g.getEconomyManager().getNationalAccounts().getInterestExpense(),
                paper.getAllPrincipal(), paper.getForeignPrincipal(), notes,
                g.getCentralBank().getAdvancesToTreasury(), g.getArrearsTotal(), paper.getOverdraft(),
                fx.getRate(), fx.getParity(), fx.getRate() >= fx.getMaxRate() * (1 - 1e-9) ? 1 : 0,
                g.getPriceIndex().getIndex(), g.getPriceIndex().inflation(),
                fx.getReservesUsd(), fx.getDefenceUsd(), g.getBank().getFailures(),
                paper.getPolicyRate(), paper.getRate(), refusedSkips, noMoney,
                // ...and the city's bank and fund (0.7.14), on the end.
                g.cityStakeInBank(), g.fundValue(), g.getFund().getCash(), g.getBank().preferredOutstanding(),
                // ...and the floor split by who holds the paper (0.7.15): the floor, the
                // bank's unsplit, the central bank's share of all the city's paper, its
                // book at face, M0, and what it paid the households for theirs this month.
                paper.floorRate(), paper.bankFloorRate(), paper.centralBankShareOfPaper(),
                g.getCentralBank().getPaperHeld(), g.getCentralBank().m0(),
                g.getCentralBank().getBoughtFromHouseholds(),
                // ...and (0.7.15, round 2) the par it rolled of its own at issue this
                // month and what it paid for it, all it bought and sold this month,
                // and what the bank paid for the city's paper at this month's settle.
                g.getCentralBank().getParAtIssue(), g.getCentralBank().getBoughtAtIssue(),
                g.getCentralBank().getBoughtPaper(), g.getCentralBank().getSoldPaper(),
                g.getCityPaperSettled(),
                // ...and (0.7.19) the student grant against the city's revenue, Luxury's
                // month and markup, and every sector's month before profit tax.
                g.getEconomyManager().getStudentGrants(),
                g.getEconomyManager().getNationalAccounts().getTotalRevenue(),
                g.getSectors().luxuryRetail().statement().preTaxIncome,
                g.getSectors().luxuryRetail().statement().revenue,
                g.getSectors().luxuryRetail().getMargin(), sectorsPreTax(g),
                // ...and (HD1) the businesses' hoard: their tills, their dollars abroad at the
                // month's rate, and what they owe the bank and their bondholders.
                sectorsCash(g), g.getOutwardInvestment().totalLocalValue(),
                g.getEconomyManager().getBusinessDebtManager().getTotalPrincipal(),
                g.getBondMarket().totalFace());
        traceHouse(g);
        tracePop(g);
        traceBuild(g);
        traceLabour(g);
    }

    /**
     * The labour market's month, one row of <prefix>-labour.csv (0.7.18).
     * Posts are the posts offered, by band; filled is each job type's posts
     * times its fill, summed over the band; a band's wage is its first
     * ungated job type's (LabourMarket.bandPremium() reads the same one).
     * The graduates in unskilled posts are the unskilled posts filled less
     * the unskilled workers in them - an unskilled worker can hold no other
     * post, and the posts take them first.
     */
    static void traceLabour(Game g) {
        if (traceLabour == null) return;
        PopulationManager p = g.getPopulationManager();
        LabourMarket lm = g.getLabourMarket();
        long[] jobs = p.getJobs();
        double[] fill = p.getJobFillRate();
        double[] own = p.workforceByBand();
        double[] supply = p.supplyByBand();
        int nb = WageBand.values().length;
        double[] posts = new double[nb], filled = new double[nb], wage = new double[nb];
        for (JobType j : JobType.values()) {
            int b = WageBand.of(j).ordinal();
            posts[b] += jobs[j.ordinal()];
            filled[b] += jobs[j.ordinal()] * fill[j.ordinal()];
        }
        for (WageBand band : WageBand.values()) {
            for (JobType j : JobType.values()) {
                if (WageBand.of(j) == band && !LabourMarket.isGated(j)) { wage[band.ordinal()] = lm.getWage(j); break; }
            }
        }
        int none = WageBand.NONE.ordinal();
        double grads = Math.max(0, filled[none] - Math.min(own[none], filled[none]));
        double[] mix = g.getMigration().getLastArrivalMix();
        double[] cat = new double[4];
        long[] hp = g.getBuildingManager().getJobArrayPerCategory(BuildingType.HEALTHCARE);
        long[] ep = g.getBuildingManager().getJobArrayPerCategory(BuildingType.EDUCATION);
        for (int i = 0; i < hp.length && i < fill.length; i++) {
            cat[0] += hp[i]; cat[1] += hp[i] * fill[i];
            cat[2] += ep[i]; cat[3] += ep[i] * fill[i];
        }
        StringBuilder row = new StringBuilder();
        row.append(String.format(java.util.Locale.ROOT, "%d,%.1f,%.5f,%.2f,%.2f,%.1f", g.getMonth(), p.getLabourForce(),
                p.getUnemploymentRate(), g.getMigration().getLastArrivals(),
                mix == null || mix.length == 0 ? 0 : mix[none], grads));
        for (WageBand band : WageBand.values()) {
            int b = band.ordinal();
            row.append(String.format(java.util.Locale.ROOT, ",%.1f,%.1f,%.1f,%.1f,%.5f,%.5f,%.5f,%.5f", posts[b], own[b],
                    supply[b], filled[b], lm.getTightness(band), lm.getBandMultiple(band), lm.bandPremium(band), wage[b]));
        }
        row.append(String.format(java.util.Locale.ROOT, ",%.5f,%.1f,%.1f,%.1f,%.1f", lm.getWage(JobType.UNIV_DOCTOR),
                cat[0], cat[1], cat[2], cat[3]));
        traceLabour.println(row);
    }

    /**
     * The builders, the doors and the wage bill, one row of <prefix>-build.csv
     * (0.7.17). The employers' payroll is every payer's own figure as it
     * stands - the sectors, the bank, the utilities and the four services
     * the city staffs - and the households' is the wage bill they are paid
     * off, both read at the same moment so the two are the same month's.
     */
    static void traceBuild(Game g) {
        if (traceBuild == null) return;
        BuildingManager b = g.getBuildingManager();
        FamilyModel fm = g.getFamilies();
        PopulationManager p = g.getPopulationManager();
        ham.citybuildersim.sectors.Construction c = g.getSectors().construction();
        String reKey = g.getSectors().realEstate().key();
        long reOnSite = 0;
        double reOwed = 0, banked = 0;
        for (BuildingsStacks s : b.getStacksUnderConstruction()) {
            if (!reKey.equals(s.getBuilding().getSector())) continue;
            reOnSite += s.getUnderConstruction();
            reOwed += s.getUnderConstruction() * (double) s.getBuilding().getConstructionPoints()
                    - s.getConstructionProgress();
        }
        for (BuildingsTemplate t : b.getTemplates()) {
            BuildingsStacks s = b.getStack(t);
            if (s == null) continue;
            banked += Math.max(0, s.getConstructionProgress()
                    - s.getUnderConstruction() * (double) t.getConstructionPoints());
        }
        double[] wages = p.getWagesPerType();
        double[] fill = p.getJobFillRate();
        double employers = g.getEconomyManager().getBankPayroll()
                + g.getServicesManager().getUtilitiesHandler().getUtilityPayroll();
        for (Sector s : g.getSectors().all()) employers += s.getPayroll();
        for (BuildingType cat : new BuildingType[] { BuildingType.HEALTHCARE, BuildingType.EDUCATION,
                BuildingType.SAFETY, BuildingType.INFRASTRUCTURE }) {
            employers += b.getCategoryPayroll(cat, wages, fill);
        }
        traceBuild.printf(java.util.Locale.ROOT,
                "%d,%d,%.2f,%.2f,%.3f,%.3f,%.2f,%.5f,%.5f,%.5f,%d,%.5f,%d,%.2f,%d,%.5f,%.1f,%.3f,%.3f,%d,%d,%.1f,%.1f,%.3f,%.3f,%d,%d,%.4f,"
                        + "%.3f,%.3f,%.3f,%.3f,%.5f,%.5f,%.3f,%.3f,%.3f,%.3f%n",
                g.getMonth(), b.getTotalHomes(), fm.totalHouseholds(), fm.householdsSeekingDoors(),
                fm.getDoubledUpHouseholds(), fm.getStillUnplaced(), g.getMigration().getLastArrivals(),
                g.getMigration().getLastCrowding(), fill[JobType.NO_DIPLOMA.ordinal()],
                g.getLabourMarket().premium(JobType.NO_DIPLOMA),
                b.getTotalConstructionCapacity(), c.getAverageFill(), g.getConstructionOutput(),
                g.getMaintenancePoints(), g.getBuildingOutput(), c.getUtilisation(),
                b.getRemainingConstructionPoints(), c.statement().netIncome, c.statement().payroll,
                b.countByName("Construction Depot"), reOnSite, reOwed, banked, employers, p.getTotalWage(),
                c.getPostsOffered(), c.getPostsStanding(), c.getCrewsNeeded(),
                // ...and (0.7.19) their month before tax, the tax they remitted, the owners'
                // material escalation, what a point of work is paid beyond material and tax,
                // their wage index and the city's repair bill.
                c.statement().revenue, c.statement().preTaxIncome, c.statement().salesTax,
                c.getEscalationThisMonth(), b.nonMaterialPricePerPoint(), b.buildersWageIndex(),
                g.getEconomyManager().getMaintenanceBillTotal(),
                // ...and (revised) the landlords' rebate on their new homes this month, what
                // they spent on buildings net of it, and the tax in the city's own orders
                // that the builders have not yet billed.
                g.getSectors().realEstate().statement().capitalTaxCredit,
                g.getInvestedThisMonth(g.getSectors().realEstate().key()), cityOrderTax(g));
    }

    /** The builders' tax in the city's orders still on site - paid with the order, not yet billed (revised 0.7.19). */
    static double cityOrderTax(Game g) {
        double value = 0;
        for (BuildingManager.ContractRecord r : g.getBuildingManager().getContractRecords()) {
            if ("City".equals(r.payer)) value += r.value;
        }
        return value * g.getEconomyManager().buildersSalesRate();
    }

    /** Every sector's till, summed (HD1): the cash half of the businesses' hoard. */
    static double sectorsCash(Game g) {
        double t = 0;
        for (Sector s : g.getSectors().all()) t += s.getCash();
        return t;
    }

    /** Every sector's month before profit tax, summed - what Luxury's share of the city's profit is read against (0.7.19). */
    static double sectorsPreTax(Game g) {
        double t = 0;
        for (Sector s : g.getSectors().all()) t += s.statement().preTaxIncome;
        return t;
    }

    /**
     * The people's month, one row of <prefix>-pop.csv (0.7.11, round 2): who
     * lives here by age, what migration aimed at and did and why, and the two
     * housing markets - the trace that asks why a city with the same jobs
     * holds fewer people.
     */
    static void tracePop(Game g) {
        if (tracePop == null) return;
        PopulationCohorts c = g.getCohorts();
        Migration mg = g.getMigration();
        ham.citybuildersim.sectors.RealEstate re = g.getSectors().realEstate();
        tracePop.printf(java.util.Locale.ROOT,
                "%d,%d,%.1f,%.1f,%.1f,%.1f,%.1f,%.3f,%.3f,%.1f,%.3f,%.3f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%d,%.4f,%.4f,%d,%.4f,%.1f%n",
                g.getMonth(), g.getPopulationManager().getPopulation(),
                c.get(AgeBand.BABY), c.get(AgeBand.CHILD), c.get(AgeBand.TEEN), c.get(AgeBand.ADULT),
                c.get(AgeBand.SENIOR), c.getLastBirths(), c.getLastDeaths(),
                mg.getLastTarget(), mg.getLastArrivals(), mg.getLastDepartures(), mg.getLastCrowding(),
                mg.getLastResidentsPerJob(), mg.getLastAffordabilityPull(), mg.getLastCrimePull(),
                mg.getLastCrimeDepartures(), mg.getLastSeniorPull(), mg.getLastDecliningShare(),
                re.getFamilyHomes(), re.getStudioHomes(), re.familyPressure(), re.studioPressure(),
                g.getPopulationManager().getTotalJobs(), g.getPopulationManager().getUnemploymentRate(),
                re.getHouseholdCount());
    }

    /** The landlords' month, one row of <prefix>-house.csv (0.7.11). */
    static void traceHouse(Game g) {
        if (traceHouse == null) return;
        ham.citybuildersim.sectors.RealEstate re = g.getSectors().realEstate();
        BusinessDebtManager cr = g.getEconomyManager().getBusinessDebtManager();
        String key = re.key();
        long jobs = g.getPopulationManager().getTotalJobs();
        long capacity = g.getHouseholdCapacity();
        double mortgages = cr.getMortgagePrincipal(key);
        String why = String.valueOf(g.getLastInvestmentForTrace(key)).replace(',', ';');
        traceHouse.printf(java.util.Locale.ROOT,
                "%d,%d,%d,%.1f,%d,%d,%.4f,%.4f,%.5f,%.5f,%.5f,%.5f,%.5f,%.3f,%.3f,%.3f,%d,%.3f,%.3f,"
                        + "%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%.3f,%.3f,%.3f,%d,%d,%.3f,%.3f,%.3f,%s%n",
                g.getMonth(), g.getPopulationManager().getPopulation(), re.getHomes(), re.getHouseholdCount(),
                capacity, jobs, jobs * 2.25 / Math.max(1, capacity), re.housingPressure(),
                re.getRentPrice(), re.getStudioRentPrice(), re.rentRequired(true), re.rentRequired(false),
                re.rentBreakEven(), g.getEconomyManager().getSectorCash(key), cr.getAssets(key),
                cr.getPrincipal(key), cr.getMortgageCount(key), mortgages, cr.getPrincipal(key) - mortgages,
                cr.getMortgageRate(key), cr.getInsuredMortgageRate(), cr.getPrimeRate(), cr.getRate(key),
                g.getDebtManager().getPolicyRate(), g.getPriceIndex().getIndex(), g.getPriceIndex().inflation(),
                g.getPopulationManager().getUnemploymentRate(),
                cr.getPremiumsThisMonth(), cr.getInsuredWrittenOffThisMonth(), cr.getMortgageRepaidThisMonth(key),
                cr.getRenewedThisMonth(), cr.getFallenDueThisMonth(), re.statement().netIncome,
                g.getEconomyManager().getEquityRaised(key), g.getEconomyManager().getDividendsPaid(key), why);
    }

    static synchronized void traceClose() {
        if (traceMonths != null) traceMonths.close();
        if (traceBorrow != null) traceBorrow.close();
        if (traceHouse != null) traceHouse.close();
        if (tracePop != null) tracePop.close();
        if (traceBank != null) traceBank.close();
        if (traceBonds != null) traceBonds.close();
        if (traceBuild != null) traceBuild.close();
        if (traceLabour != null) traceLabour.close();
        traceMonths = traceBorrow = traceHouse = tracePop = traceBank = traceBonds = traceBuild = traceLabour = null;
    }

    /**
     * -Dplaytest.autopilot=true (0.7.0): the rule holds the dial from founding,
     * through the game's own autopilot (DebtManager), and the advisor keeps
     * its hands off it. Off by default, which is the run as it always was. A
     * held rate (-Dplaytest.policyRate) takes the dial back from the rule the
     * month it starts holding, as a player's hand would.
     */
    static final boolean AUTOPILOT = Boolean.getBoolean("playtest.autopilot");

    /**
     * -Dplaytest.rollover=MANUAL|SAME_STRUCTURE|TWELVE_MONTH_BILL (0.7.13):
     * the treasury's rollover for the run (Rollover). SAME_STRUCTURE when
     * unset - what a new game founds with, so a run is played the way a
     * player now plays; MANUAL is every run before 0.7.13, to the byte.
     */
    static final Rollover.Mode ROLLOVER = Rollover.Mode.valueOf(
            System.getProperty("playtest.rollover", "SAME_STRUCTURE").trim().toUpperCase(java.util.Locale.ROOT));

    /* =====================================================================
       THE CITY'S FUND AND THE BANK'S RESCUE, STATED (0.7.14)

       -Dplaytest.rescue=AUTO|BUTTON, AUTO when unset - what a new game has
       (Game.newGame()): the city resolves a failed bank for its shares the
       month it fails. BUTTON presses the Bank tab's button the month the
       bank is found frozen, which is the same resolution a month's lag
       later. Either replaces the loop this harness ran until 0.7.14, which
       every month put min(needed, a quarter of the treasury) into a failed
       bank or a standing one under its minimum as a gift: the quarter cap
       is gone with the gift - a resolution is a promise, paid whole and
       advanced by the central bank past the treasury's cash, and the
       preferred is bought whole, the funding page's bond raising what the
       treasury lacks first.

       -Dplaytest.preferred=ACCEPT|DECLINE, ACCEPT when unset: what the
       player answers when a standing bank under its minimum asks the city to
       buy its preferred.

       -Dplaytest.fund=<dial>, 0 when unset: the fund's dial as a share of
       the year's surplus - 1 for 100%, 3 for 300% ("100%" reads 1).
       ===================================================================== */

    /** The rescue setting under -Dplaytest.rescue, AUTO when unset. */
    static final boolean RESCUE_AUTO = !"BUTTON".equalsIgnoreCase(System.getProperty("playtest.rescue", "AUTO").trim());

    /** The answer to the bank's offer under -Dplaytest.preferred, ACCEPT when unset. */
    static final boolean PREFERRED_ACCEPT = !"DECLINE".equalsIgnoreCase(System.getProperty("playtest.preferred", "ACCEPT").trim());

    /** Whether the world sells short under -Dplaytest.shorts, on when unset; "off" is the counterfactual (EM2): the market without them, to see what they change. */
    static final boolean SHORTS = !"off".equalsIgnoreCase(System.getProperty("playtest.shorts", "on").trim());

    /** The fund's dial under -Dplaytest.fund, 0 when unset. */
    static final double FUND_DIAL = fundDial(System.getProperty("playtest.fund", "0"));

    static double fundDial(String s) {
        String t = s.trim();
        if (t.endsWith("%")) return Double.parseDouble(t.substring(0, t.length() - 1).trim()) / 100;
        return Double.parseDouble(t);
    }

    /* =====================================================================
       WAGES AGAINST THE INDEX (2026-09-21)

       A measurement on 2026-09-15 put the wage index, costOfLiving, at 2.648
       against a price index of 1.993 on a played city: wages a third above
       the level they are written to chase, a free real-wage gain compounding
       for the life of a run. -Dplaytest.wages=true prints, at every
       checkpoint and at the end, the three figures that say whether that is
       still true: costOfLiving, the price index, and the level the two-year
       lag IMPLIES - this harness's own copy of LabourMarket's recurrence as
       it stood until 0.7.42, walked a DRIFT_PER_MONTH of the way each month
       toward the index the month was handed. A second indexation, a jump on
       a reform or a load, or any path that moves the wage index without the
       lag, shows as the two drifting apart. Unset, nothing is computed or
       printed. SINCE 0.7.42 THE COPY IS THE CHASE ALONE: once the basket is
       based a wage takes half its indexing from expected inflation and a
       forty-eighth of the gap (LabourMarket, HALF WHAT PEOPLE EXPECT, HALF
       THE CHASE), which this copy does not, so the two part by that too -
       LabourCheck.wagesAgainstTheIndex() holds the new recurrence.
       ===================================================================== */

    /** -Dplaytest.wages=true: the wage index, the price index and the lag-implied level at each checkpoint. */
    static final boolean WAGES = Boolean.getBoolean("playtest.wages");

    /* =====================================================================
       THE CITY'S OWN PAPER, FOR THE ENSEMBLE (2026-09-21)

       The fix that makes the bank pay for the city's paper was measured on
       the eight seeds and moved none of them, because none of them ever
       owes a dollar at home: the advisor borrows only where the money is
       cheaper, and the world's is - one dollar bond around month 1,092 in
       six seeds of eight (3 and 5 never borrow), and an attentive player
       $2.4B of them. A mechanic the fixture never touches is a mechanic no
       run has tested (K1). -Dplaytest.borrowAtHome=true sends the same
       borrowing, at the same moments and for the same money, to the city's
       own term bond instead - the naive player who never looked at the
       dollar rate - so the bank has paper to pay for. Unset, the run is the
       run it always was.
       ===================================================================== */

    /** -Dplaytest.borrowAtHome=true: the advisor's borrowing goes to the city's own term bonds, never abroad. */
    static final boolean BORROW_AT_HOME = Boolean.getBoolean("playtest.borrowAtHome");

    /* =====================================================================
       THE HOLDINGS DIAL, HELD (0.7.1)

       Jerus: "the central bank would buy gbonds or sell gbonds from thin air
       ... like QE and QT". -Dplaytest.qeShare=<share> sets the central bank's
       holdings dial - the share of the city's term paper it aims to hold,
       CentralBank.getTargetShare() - from the month the policy flag holds
       its rate, the first past HELD_AFTER, to the end of
       the run: set, and left. It only has paper to buy in a run that issues
       it at home (-Dplaytest.borrowAtHome). Unset, the dial stays at zero and
       the run is the run it always was.
       ===================================================================== */

    /** The holdings dial under -Dplaytest.qeShare, or null when nobody sets it. */
    static final Double QE_SHARE = System.getProperty("playtest.qeShare") == null
            ? null : Double.valueOf(System.getProperty("playtest.qeShare"));

    /* =====================================================================
       THE CEILING, SET (0.7.2)

       Batch B: "the ceiling is small in a small city" - six months of
       revenue binds within months of first drawing. The ceiling is the
       player's dial now (CentralBank.setAdvancesCeilingMonths()), and
       -Dplaytest.advancesMonths=<n> sets it at founding and leaves it, so the
       broke seeds can be run at 12 and 24. Unset, it is
       CentralBank.DEFAULT_ADVANCES_MONTHS and the run is the run it always was.
       ===================================================================== */

    /** The advances ceiling under -Dplaytest.advancesMonths, in months of revenue, or null for the default. */
    static final Double ADVANCES_MONTHS = System.getProperty("playtest.advancesMonths") == null
            ? null : Double.valueOf(System.getProperty("playtest.advancesMonths"));

    /* =====================================================================
       THE TARGET, SET (0.7.4)

       The inflation target is the player's dial since 0.7.4
       (DebtManager.setInflationTarget()), and -Dplaytest.inflationTarget=
       <fraction> sets it at founding and leaves it, beside the held rate and
       the autopilot, so an ensemble can hold it: the advisor's rule and the
       autopilot's both aim at it. Unset, it is
       DebtManager.DEFAULT_INFLATION_TARGET and the run is the run it always
       was, to the byte.
       ===================================================================== */

    /**
     * THE MONEY GATE, FOR THE COUNTERFACTUAL (0.7.82, batch O5; turned round
     * at 0.7.112): since 0.7.112 the refiners' spread planner tests every
     * order on its whole cost, whoever pays (SpreadPlanner.ON_ITS_WHOLE_COST,
     * Jerus's decision A), and -Dplaytest.moneyGate=borrowing has it test
     * what the order borrows, the rule to 0.7.111 (ON_ITS_BORROWING);
     * "whole", the counterfactual until then, is the rule in force. Unset, a
     * no-op. The refiners' planner alone: Game.consider()'s rule since
     * 0.7.113 (Game.orderGate()) is not switched by it.
     */
    static final String MONEY_GATE = System.getProperty("playtest.moneyGate", "").trim();

    /** -Dplaytest.refinery=true (0.7.82): the refiners' planner yearly - its outlook and its best candidates under both money gates (refineryLine()). */
    static final boolean REFINERY_TRACE = Boolean.getBoolean("playtest.refinery");

    /** The inflation target under -Dplaytest.inflationTarget, a fraction a year, or null for the default. */
    static final Double INFLATION_TARGET = System.getProperty("playtest.inflationTarget") == null
            ? null : Double.valueOf(System.getProperty("playtest.inflationTarget"));

    /*
     * THE DEFENCE OVER THE RUN (0.7.2): the dollars the central bank sold
     * defending the currency, in total and in its biggest month, and how many
     * months it sold anything. The vault at the end says what is left; these
     * say whether it was ever used, which the vault's endpoint cannot - a
     * vault spent and rebuilt by the advisor reads like one never touched.
     */
    static int monthsDefended, peakDefenceMonth;
    static double defendedUsdRun, peakDefenceUsd;

    /*
     * THE D$ OVER THE RUN (XR1, 2026-10-21): how the float behaved in this
     * city, counted a month at a time (countTheFloat()) and printed as one
     * line beside the currency's (docs/studies/spec-exchange-rates.md, 1.1:
     * "volatility 1.2% a year, a longest run of 78 months" was what the old
     * rule measured). The month's move is ForeignAccounts.getLastMove(), the
     * six forces added. The volatility is the standard deviation of the
     * monthly move times the root of twelve, from FLOAT_FROM_MONTH on - the
     * first years are a founding's, not a float's; the run one way is the most
     * months in a row the rate moved the same side (a move under a billionth
     * is none); far from parity is more than 25% either side in logs, as the
     * study counted it. The treasury dealt in a month when it had dealt since
     * the last reprice as the month began (the player's moves between months)
     * or bought or sold in the month itself.
     */
    static final int FLOAT_FROM_MONTH = 60;
    static int floatMonths, floatRun, floatRunLongest, floatSign, floatFarFromParity, floatDealt, floatMarketOver2;
    static double floatSum, floatSum2, floatBiggest;
    /** What the treasury had dealt since the last reprice when the month began: run() reads it before the month runs. */
    static double floatDealtBefore;

    /** Clears THE D$ OVER THE RUN: a run's counts start from nothing (main() at its start; a harness before it plays a city of its own). */
    static void resetTheFloat() {
        floatMonths = floatRun = floatRunLongest = floatSign = floatFarFromParity = floatDealt = floatMarketOver2 = 0;
        floatSum = floatSum2 = floatBiggest = floatDealtBefore = 0;
    }

    /** The D$'s month, for THE D$ OVER THE RUN: called once a month from audit(), after the defence is counted. */
    static void countTheFloat(Game g) {
        ForeignAccounts fa = g.getForeignAccounts();
        double move = fa.getLastMove();
        if (!Double.isFinite(move)) return;
        if (g.getMonth() >= FLOAT_FROM_MONTH) {
            floatMonths++;
            floatSum += move;
            floatSum2 += move * move;
        }
        int sign = move > 1e-9 ? 1 : move < -1e-9 ? -1 : 0;
        floatRun = sign != 0 && sign == floatSign ? floatRun + 1 : sign != 0 ? 1 : 0;
        floatSign = sign;
        floatRunLongest = Math.max(floatRunLongest, floatRun);
        if (fa.getParity() > 0 && fa.getRate() > 0
                && Math.abs(Math.log(fa.getRate() / fa.getParity())) > Math.log(1.25)) floatFarFromParity++;
        if (floatDealtBefore != 0 || fa.getBoughtThisMonth() + fa.getSoldThisMonth() > 0) floatDealt++;
        if (Math.abs(fa.getMoveMarket()) > .02) floatMarketOver2++;
        if (Math.abs(move) > Math.abs(floatBiggest)) floatBiggest = move;
    }

    /** The D$'s volatility a year over the run from FLOAT_FROM_MONTH: the standard deviation of the monthly log move times the root of twelve; 0 before it has months. */
    static double floatVolatility() {
        if (floatMonths < 2) return 0;
        double mean = floatSum / floatMonths;
        return Math.sqrt(Math.max(0, floatSum2 / floatMonths - mean * mean)) * Math.sqrt(12);
    }

    /**
     * Seeds the D$'s market from the ensemble seed (XR1): Game founds every city's
     * market from its world seed (Game.marketSeedFor()), which is the same for the
     * ensemble's sixteen cities, so each takes a market of its own - the world's
     * market seed mixed with the seed. Seed 0 is the default run, untouched.
     * Called at the founding, before the first month, by main() and the ensemble.
     */
    public static void seedMarket(Game g, int seed) {
        if (seed == 0) return;
        ForeignAccounts fa = g.getForeignAccounts();
        fa.setMarketSeed(World.mix(fa.getMarketSeed() ^ (seed * 0x9E3779B97F4A7C15L)));
    }

    /**
     * THE LAND OFFICE OVER THE RUN (0.7.6): months the city bought land abroad
     * and what it cost in local money at the day's rates - against the dollars
     * ForeignAccounts counts, which is what the same land would have cost at
     * the founding rate of 1.00. The difference is what the currency did to
     * the price of land.
     */
    static int monthsLandBought;
    static double landLocalRun;
    /** The vault's life: its lowest reading and when, and the first month the founders' dollars were half gone and all but gone - the question the defence's dials are asked. */
    static int vaultLowMonth, halfGoneMonth, emptyMonth;
    static double vaultLow = Double.MAX_VALUE;

    /** The lag-implied wage index, walked month by month beside the game's own; NaN until the first month. */
    static double lagImplied = Double.NaN;

    /** One month of the lag, on the index that month was handed. */
    static void walkLag(Game g, double indexHanded) {
        if (Double.isNaN(lagImplied)) return;
        double target = 1 + (indexHanded - 1) * LabourMarket.COST_OF_LIVING_PASS_THROUGH;
        lagImplied += (target - lagImplied) * LabourMarket.DRIFT_PER_MONTH;
    }

    /** The three figures on one line, for a checkpoint or the end. */
    static String wageEra(Game g) {
        LabourMarket wages = g.getLabourMarket();
        double index = g.getPriceIndex().getIndex();
        return String.format("       wages  costOfLiving %.4f  price index %.4f  lag-implied %.4f"
                        + " (off by %+.2e)  target %.4f  wages/index %.3f",
                wages.getCostOfLiving(), index, lagImplied,
                wages.getCostOfLiving() - lagImplied, wages.getLivingTarget(),
                index > 0 ? wages.getCostOfLiving() / index : 0);
    }

    /**
     * Under the schools flag: the basic ladder, then a college, then a
     * university, each when the city is big enough to carry it, and more of
     * each as it grows - asked at every stop, so the schools arrive with the
     * people rather than a quarter-century late.
     *
     * PROPORTIONATE, BECAUSE THE FIRST DRAFT WAS NOT. It put one of each up
     * with the founding, and a University is $210M, three hundred and
     * sixty-one posts and $620k a month of upkeep on a town of three hundred
     * people making $1.8M a month: both control seeds went $180M-$290M
     * overdrawn by month 263 and $3-4B by month 600, and seed 1's overdraft
     * compounded without bound - $1.4T at month 801, $1,378T at 1,033, and
     * a NaN at 1,632 - which is a finding about the treasury's floor, filed,
     * and not what this flag is for. The thresholds below are what a city
     * can pay for: the ladder from a thousand people, a high school from two
     * thousand, a college from five, a university from ten, and one more of
     * each per the people it serves after that.
     */
    static void ensureSchools(Game g) {
        if (!SCHOOLS) return;
        long people = g.getPopulationManager().getPopulation();
        ensure(g, "Elementary School", people < 1_000 ? 0 : (int) (1 + people / 10_000));
        ensure(g, "Middle School", people < 1_000 ? 0 : (int) (1 + people / 10_000));
        ensure(g, "High School", people < 2_000 ? 0 : (int) (1 + people / 15_000));
        ensure(g, "Community College", people < 5_000 ? 0 : (int) (1 + people / 40_000));
        ensure(g, "University", people < 10_000 ? 0 : (int) (1 + people / 40_000));
    }

    /**
     * Under the childcare flag (0.7.71, batch N2): when NEEDS YOU lists
     * childcare, the build advice's own card for it - the size that fits the
     * need (since 0.7.101 its order over its life for the places it will fill,
     * BuildAdvice.lifePerServed()) and the count that keeps it ahead
     * at its projection, as "Build all three" would place it - through
     * build(), which buys the ground and borrows as for any order. Nothing
     * while what is on site keeps it ahead (suggestFor() says nothing).
     *
     * A FLAG, AS THE SCHOOLS ARE, AND OFF BY DEFAULT. The advisor ranks
     * constraints by the output each costs, and childcare costs none: what
     * it moves is births and the young's deaths (Healthcare.CHILDCARE_SWING,
     * CHILDCARE_BIRTH_BONUS). So the default player has never built any,
     * and its city ran on the founding's 201 places to the end (coverage
     * 3.3% at m1,000, 0.3% at m4,000). With this flag on, measured
     * (runs/fixN2-notes.md): at 0.7.70's sizes the city held 262 Home
     * Daycares at m1,000 and 3,134 childcare buildings against 2,123 homes at
     * m4,000 (1.48 a home building, Jerus's "5k daycares and 2k residential
     * buildings"); at 0.7.71's, 35 and 247 (0.10), 235 of them Large - and
     * the city 309,000 at m4,000 where the default's was 477,000, a choice
     * about the default player that is Jerus's, so the default stays.
     */
    static void childcareWhenNeeded(Game g) {
        if (CHILDCARE) orderChildcare(g);
    }

    /** The rule itself, flag or none (ChildcareCheck plays it): the advice's childcare card when NEEDS YOU lists childcare, placed; that suggestion, or null when nothing was ordered. */
    static BuildAdvice.Suggestion orderChildcare(Game g) {
        BuildAdvice.Measure m = BuildAdvice.Measure.care(CareType.CHILDCARE);
        java.util.List<CityNeeds.Need> all = CityNeeds.measure(g, CityNeeds.PLAIN);
        CityNeeds.Need need = BuildAdvice.needFor(all, m);
        if (need == null || !CityNeeds.biting(all).contains(need)) return null;
        BuildAdvice.Suggestion s = BuildAdvice.suggestFor(g, need, m, g.getCash(),
                g.getLandManager().getAvailableSqFt());
        if (s == null || !build(g, s.template().getName(), s.count())) return null;
        childcareOrders++;
        childcareBuilt.merge(s.template().getName(), s.count(), Long::sum);
        return s;
    }

    /**
     * Under the autobuild flag (0.7.73, N4): the ground automatic building
     * said it was held back for, bought as the inbox's notice asks ("Buy land
     * at the land office") - each such order's ground less what is free, by
     * the build shortcut's rule that build() buys with (Game.bestOffer(
     * LandNeed.shortfall())). Until 0.7.77 automatic building bought no land
     * itself and a player read the notice and bought it; since then it buys
     * its orders' own bare ground (AutoBuilder, THE GROUND ITS ORDERS NEED),
     * and holds one for ground only where no bare offer is to be had - which
     * the player, reading the notice, still buys by the shortcut's rule.
     */
    static void groundForAutoBuild(Game g) {
        double wanted = 0;
        for (AutoBuilder.Step st : g.getAutoBuilder().steps()) {
            if (st.outcome() != AutoBuilder.Outcome.HELD || st.cut() != AutoBuilder.Cut.GROUND) continue;
            BuildingsTemplate t = template(g, st.building());
            if (t != null) wanted += t.getLandSqFt() * (double) st.wanted();
        }
        int guard = 0;
        while (wanted > g.getLandManager().getAvailableSqFt() && guard++ < 60) {
            LandParcel covers = g.bestOffer(Game.LandNeed.shortfall(wanted - g.getLandManager().getAvailableSqFt()));
            // ...none wholly across the water (ET5): when no offer covers it the shortfall's best is the room's, which on a shelf of nothing else is ground no port links.
            if (covers == null || !LandMarket.hasLinkedDry(covers) || !g.buyLandParcel(covers.getId())) break;
            autoBuildGroundBought++;
        }
    }

    /** Offers bought for automatic building's ground (the autobuild flag). */
    static int autoBuildGroundBought = 0;

    /**
     * CHILDCARE ON THE MAP (0.7.139, batch CC1). Jerus, 2026-10-10: "real
     * life doesnt have that many like even with the expanded facilities i
     * still check the map and its quite the bit of childcares". So the run
     * says what it stands at CHILDCARE_SEEN's months, whoever built it (the
     * childcare flag, automatic building, or nobody but the founders): each
     * centre by size, the places with the founding's, the places the city
     * wants at CareType's weights against its babies and children, the
     * month's coverage and the home buildings - a reading, the run unmoved.
     */
    static final int[] CHILDCARE_SEEN = { 1_000, 2_000, 3_000, 4_000 };

    /** ...what it said at each, in order. */
    static final java.util.List<String> childcareSeen = new java.util.ArrayList<>();

    static void noteChildcare(Game g, int month) {
        if (java.util.Arrays.stream(CHILDCARE_SEEN).noneMatch(m -> m == month)) return;
        PopulationCohorts c = g.getCohorts();
        double kids = c.get(AgeBand.BABY) + c.get(AgeBand.CHILD);
        childcareSeen.add(String.format("m%,d %,d centre(s) (%,d Small, %,d Childcare Centre, %,d Large) and the"
                + " founding's %,.0f = %,.0f places for %,.0f wanted of %,.0f babies and children, %.0f%% covered,"
                + " %,d home building(s)", month, qtyOf(g, 15) + qtyOf(g, 16) + qtyOf(g, 17), qtyOf(g, 15), qtyOf(g, 16),
                qtyOf(g, 17), Healthcare.foundingCapacity(CareType.CHILDCARE),
                g.getBuildingManager().getCareCapacity(CareType.CHILDCARE),
                CareType.CHILDCARE.populationServed(c), kids,
                g.getHealthcare().getCoverage(CareType.CHILDCARE) * 100, homeBuildings(g)));
    }

    /**
     * -Dplaytest.budget=N (0.7.139, batch CC1): every N months the treasury's
     * month, line by line - what came in and what went out, care by kind and
     * childcare's own running (its centres' posts and upkeep) beside it. The
     * instrument that says on what a stalled village stands still; the run
     * itself unmoved. Unset or 0, nothing.
     */
    static final int BUDGET_EVERY = Integer.getInteger("playtest.budget", 0);

    static void budgetLine(Game g, int month) {
        if (BUDGET_EVERY <= 0 || month % BUDGET_EVERY != 0) return;
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        BuildingManager bm = g.getBuildingManager();
        double[] wages = g.getPopulationManager().getWagesPerType(), fill = g.getPopulationManager().getJobFillRate();
        double[] run = new double[3];
        CareType[] kinds = { CareType.CHILDCARE, CareType.GENERAL, CareType.SENIOR };
        for (int i = 0; i < 3; i++) run[i] = bm.getCarePayroll(kinds[i], wages, fill) + bm.getCareUpkeep(kinds[i]);
        out.printf("BUDGET m%-4d pop %,d | in $%,.0fk: tax %,.0fk (wages %,.0fk), care fees %,.0fk, contributions %,.0fk,"
                + " premiums %,.0fk | out $%,.0fk: health %,.0fk (centres' running: childcare %,.0fk, general %,.0fk,"
                + " senior %,.0fk), education %,.0fk, safety %,.0fk, transit %,.0fk, pensions %,.0fk, EI %,.0fk,"
                + " interest %,.0fk, capital %,.0fk | balance %,.0fk; childcare %,.0f places for %,.0f wanted%n",
                month, g.getPopulationManager().getPopulation(), na.getTotalRevenue(), CityNeeds.taxRaised(g),
                na.getTaxWage(), na.getHealthFees(), na.getContributions(), na.getEiPremiums() + na.getHealthPremiums(),
                na.getTotalExpenses(), na.getHealthSpending(), run[0], run[1], run[2], na.getEducationSpending(),
                na.getSafetySpending(), na.getTransitSpending(), na.getPensions(), na.getEiBenefits(),
                na.getInterestExpense(), na.getCapitalSpending(), na.getBalance(),
                bm.getCareCapacity(CareType.CHILDCARE), CareType.CHILDCARE.populationServed(g.getCohorts()));
    }

    /** What the childcare flag has ordered: orders, and buildings by name. */
    static int childcareOrders = 0;
    /** ...the buildings, by name. */
    static final java.util.Map<String, Long> childcareBuilt = new java.util.TreeMap<>();

    /** What the flag has ordered of each school, so one under construction is not ordered twice. */
    static final java.util.Map<String, Integer> schoolsOrdered = new java.util.HashMap<>();

    static void ensure(Game g, String name, int want) {
        long have = Math.max(qty(g, name), schoolsOrdered.getOrDefault(name, 0));
        if (have < want && build(g, name, want - have)) schoolsOrdered.put(name, want);
    }

    /** ...and how many things it will fix when it does look. */
    static int movesPerLook() { return ATTENTIVE ? 8 : 3; }

    /**
     * WHAT THE CITY DOES NEXT, AND WHY THIS IS NOT A LIST OF RULES ANY MORE.
     *
     * THE OLD SHAPE AND WHAT IT COST. This was an ordered sequence of ifs, each
     * with a hard cap on it - build roads while there are fewer than 40, build
     * a food plant while there are fewer than 8, and so on. Every one of those
     * numbers was invented, none of them was ever revisited, and three of them
     * turned out in a single afternoon to have been silently deciding what the
     * SIMULATION appeared to do:
     *
     *   - no clinic rule at all, so healthcare coverage sat at 1% for four
     *     thousand months and the city ran permanently at the untreated sick
     *     rate. Thirty of the forty points of "the sickness doom loop" - written
     *     up three times as a defect in the model - were this.
     *   - no cemetery rule, so 10,754 bodies went unburied and the death-care
     *     mechanic quietly stopped existing.
     *   - `Paved Road < 40`, in a city of 198,000, so roads sat at 35%
     *     throughput, the shops could deliver a fifth of what households planned
     *     to buy, and two thirds of the city went hungry. Read as a retail
     *     problem for weeks.
     *
     * A cap that never binds costs nothing. A cap that binds is a conclusion
     * about the game, written years earlier by somebody who was thinking about
     * something else, and it is indistinguishable from the model's own
     * behaviour when you read the output.
     *
     * WHAT REPLACES IT. Every candidate is priced in the same unit - the
     * monthly output it restores or unlocks - and divided by what it costs. The
     * best score wins. Nothing has a cap, because nothing needs one: a road
     * stops being worth buying when roads stop being what is throttling the
     * city, and that is measured rather than asserted.
     *
     * AND IT RANKS CONSTRAINTS, NOT PURCHASES. The first attempt scored every
     * building by gain-per-dollar and was measurably worse than the rule list
     * it replaced - population 198,000 -> 90,000, with power sitting at 8% for
     * three centuries. The probe said why in one line:
     *
     *     Coal Power Plant    cost 197,640   gain 531   score 0.0027
     *     Gravel Road         cost   1,800   gain  75   score 0.0417
     *
     * A power plant costs a hundred and ten times a gravel road. Crediting each
     * candidate with the whole gap it addresses is fine when the candidates are
     * the same size and nonsense when they are not: the road was credited with
     * closing a road shortfall it could never close, won every month for ever,
     * and the city ran on 8% power while buying its eighty-third gravel road.
     * Per-dollar comparison across two orders of magnitude of scale is not a
     * comparison, it is a preference for cheap things.
     *
     * So the ranking is over CONSTRAINTS - what is this shortage costing the
     * city a month - and the purchase is chosen inside the winner. Which is
     * what a player does: see that power is at 8%, decide power is the problem,
     * then ask which power building. Two decisions, neither of which requires
     * pricing a hospital against a road.
     *
     * The caps are still gone, which was the point of the rewrite. Nothing says
     * "at most 40 roads"; roads stop winning when roads stop being what the
     * city is losing most output to, and that is measured every month.
     */
    static String advise(Game g) {

        EconomyManager e = g.getEconomyManager();
        PopulationManager p = g.getPopulationManager();
        BuildingManager b = g.getBuildingManager();
        LandManager land = g.getLandManager();
        Health health = g.getHealth();

        double gdp = Math.max(1, e.getMonthGdp());
        long population = p.getPopulation();
        double perHead = population > 0 ? gdp / population : 0;

        /* ================================================================
           THE TWO THINGS THAT ARE NOT PURCHASES, done first and for free.

           Neither costs a move, because neither is a month's work. Setting a
           subsidy and topping up a reserve are decisions you make while doing
           something else - and the construction subsidy in particular has to
           be set BEFORE the depot rule can ever be reached, which is the
           ordering fault that cost a whole playtest the last time this file
           was rewritten.
           ================================================================ */

        if (!g.isAutoSubsidised(Sectors.CONSTRUCTION)) {
            g.setAutoSubsidised(Sectors.CONSTRUCTION, true);
        }

        /*
         * ...AND IT SETS THE POLICY RATE.
         *
         * K1, earned by shipping out-migration that fired zero times in 4,002
         * months: a mechanic the fixture never touches is a mechanic no run has
         * ever tested. The advisor ranks constraints by output lost and
         * inflation is not one of those, so without this rule the rate dial
         * would sit at 3% for three centuries and the whole of phase 5's
         * monetary half would go unexercised.
         *
         * It follows the advisory rule, moving a quarter of the way each time,
         * because that is what the screen recommends and a fixture should play
         * the game the way it is taught rather than better than it is taught.
         */
        DebtManager market = g.getDebtManager();
        // ...unless -Dplaytest.policyRate holds it - see THE RATE, HELD - or
        // the rule has the dial (-Dplaytest.autopilot, see AUTOPILOT).
        if (g.getPriceIndex().hasRate() && !holdsPolicyRate(g)
                && !g.getDebtManager().isAutopilot()) {
            double advised = market.advisedPolicyRate(g.getPriceIndex().ruleInflation());   // what the screen advises, on the core (ASH2)
            double now = market.getPolicyRate();
            market.setPolicyRate(now + (advised - now) * .25);
        }

        /*
         * THE WAR CHEST. Hot money that is not backed by reserves is one shock
         * away from leaving, and reserves are the only defence the city has -
         * so a careful treasury tops them up while it still can. Deliberately
         * a rule rather than a scored move: the return on insurance is a loss
         * that does not happen, and scoring that against a grocery store would
         * be inventing a number to compare with a measured one.
         */
        CapitalFlows hot = g.getCapitalFlows();
        double wanted = hot.getStock() * CapitalFlows.PANIC_BACKING * 1.5;
        double held = g.getForeignAccounts().getReserves();
        if (wanted > held) {
            double top = Math.min(wanted - held, g.getCash() * .10);
            if (top > 0) g.buyForeignCurrency(top);
        }

        /* ================================================================
           AND EVERYTHING THAT IS A PURCHASE.
           ================================================================ */

        java.util.List<Move> moves = new java.util.ArrayList<>();

        /*
         * GROUND KEPT AHEAD (0.7.58, batch J1d), the way the build advice
         * keeps slack - Jerus, of the advice: "it doesnt build any slack".
         * When a look finds more of the city's dry ground built on than
         * groundAheadUtilisation() allows - the ground the city will be using
         * BuildAdvice.HORIZON months out, by the businesses' growthFactor(),
         * with BuildAdvice.SLACK past it - the player buys the best value
         * (Game.bestOffer(LandNeed.room())) until it does not, spending no
         * more than GROUND_AHEAD_CASH_SHARE of the cash. A rule, as the war
         * chest is, not a scored move; the room-to-grow move below is still
         * scored when the ground is past the same line (roomToGrow(); past .85
         * until 0.7.67, batch M3b).
         *
         * WHY: that move buys one offer a move, three moves a look, and a look
         * comes six to a hundred and twenty months apart. On the world's land
         * (0.7.57 to 0.7.66) an offer was a multiple of 1% of the city, where
         * 0.7.55's parcels had a floor of a block more for every forty owned,
         * and the cheapest a square foot is the oldest, listed when the city
         * was smaller: in months 300-1,000 a look's offers added 8.7% to the
         * city's ground where 0.7.55's added 17.1%, and from month 1,000 to
         * 3,000 the city was half 0.7.55's size (19,846 and 59,965 people on
         * average against 41,222 and 126,562). Keeping its ground ahead, it is
         * 43,217 and 119,800 (runs/fixJ1d-notes.md).
         *
         * ...AND ACROSS THE SKIP AFTER IT (LP-G1): the line holds HORIZON
         * months' growth, and the skip that follows a look can be twenty
         * times that, so the skip looks at the ground again each HORIZON
         * months (skipWatchingGround(), THE GROUND, WATCHED ACROSS A SKIP).
         */
        keepGroundAhead(g);
        // ...and the ground automatic building was held back for (0.7.73, -Dplaytest.autobuild).
        if (AUTOBUILD) groundForAutoBuild(g);

        // Iron, a whole field at a time (0.7.64, batch L): a rule, as the
        // ground kept ahead is - see ironWhenNeeded().
        ironWhenNeeded(g);

        // ...and a sea terminal when a kind's trade would fill most of a berth (0.7.86, batch O9): portsWhenNeeded().
        portsWhenNeeded(g);

        /* --- room to grow. Not a building, and it gates every building. --- */
        double roomLost = roomToGrow(g);
        if (roomLost > 0) {
            LandParcel room = land.getMarket().bestValue();
            // ...not an offer wholly across the water (ET5): ground no port links is no room, and the same offer would be bought every month.
            if (room != null && LandMarket.hasLinkedDry(room)) {
                moves.add(new Move("bought room to grow", roomLost, () -> {
                    boolean bought = g.buyLandParcel(room.getId());
                    // ...or, the cash short of it while a sector waits on ground, a share of the cash and the funding page's bond (FB11).
                    if (!bought && fundGround(g, room, Math.max(0, g.getCash()) * GROUND_AHEAD_CASH_SHARE, "room to grow") != null) {
                        bought = true;
                        roomMovesFunded++;
                    }
                    if (bought) roomMovesBought++;
                    return bought;
                }));
            }
        }

        // ...unless automatic building has the city's works (0.7.73, -Dplaytest.autobuild).
        if (!AUTOBUILD) {
            /* --- the four throttles, each priced at the output it is costing --- */
            /*
             * POWER, AND BOTH OF IT, for exactly the reason the roads below are
             * offered three ways. This rule only ever built Coal Power Plants,
             * which was fine while a coal plant was the only generator in the game
             * and stopped being fine on 2026-09-09 when the Wind Farm arrived: a
             * Wind Farm is $31.8M and 1,800 construction points against a coal
             * plant's $1.43B and 120,000, so it is the only power a young city can
             * actually reach, and the two were costed so each won a band of LAND
             * prices. It offered both by the same throttle, gdp x (1 - the month's
             * energy ratio), at the same value and separated by the nudge in listing
             * order - and the Wind Farm was listed first, so it always won, and the
             * band was never offered.
             *
             * ...AND BY THE ADVICE, SINCE PW1 (2026-11-11). The dispatch gives a
             * Wind Farm its half-block's share, about a third of its average in the
             * calm halves (PowerDispatch.WIND_FIRM), and a half-block short clears at
             * the cap. Measured on this player's own city over 2,400 months: it never
             * built a Coal Power Plant, only Wind Farms (16 at month 700, 103 at
             * 2,400), and from month 960 it was short in two or three of the six
             * half-blocks in 164 of 240 sampled months, its energy price the cap's,
             * while the advice's own figure (1.07 at month 605, 9.1 at 2,405) said
             * to order coal, whose firm kW is cheaper than wind's. It buys power as
             * it buys roads (powerByNeed(), the roads' way since 0.7.103): the
             * advice's card for power and then the next in its ranking, each a move
             * of its own, nothing when what is on site keeps power ahead. The value is
             * the output at risk: the month's ratio short, or the share of the calm
             * peak's draw the firm supply leaves uncovered at the advice's own yellow
             * line (1 - BuildAdvice.served() x CityNeeds.POWER_YELLOW, PW3), whichever
             * is larger - so it orders when the advice does, a coal plant's build
             * ahead of the shortage. Valued at the shortage alone (1 - served), it
             * ordered only once a block was short: 66 of 240 sampled months short,
             * the energy at $3,530 a MWh at month 1,803.
             */
            BuildAdvice.Measure powerM = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
            double powerGain = gdp * Math.max(1 - g.getEnergyRatio(),
                    1 - BuildAdvice.served(g, powerM, java.util.Map.of()) * CityNeeds.POWER_YELLOW);
            for (BuildAdvice.Suggestion s : powerByNeed(g, powerM, g.getLandManager().getAvailableSqFt())) {
                String name = s.template().getName();
                long n = s.count();
                moves.add(new Move(name.equals("Wind Farm") ? "wind farm" : name.equals("Coal Power Plant") ? "power plant" : name,
                        powerGain * (1 - moves.size() * 1e-6), () -> build(g, name, n)));
            }
            addWater(moves, g, gdp * (1 - g.getWaterRatio()));

            /*
             * ROADS, AND ALL THREE OF THEM. The old rule only ever built Paved
             * Roads and stopped at forty; three_roads.md costed a Gravel Road, a
             * Paved Road and an Elevated Highway so that each is the cheapest per
             * trip across a band of land prices, and the advisor never used two of
             * them. Offered as three moves now, so the price of land picks.
             */
            /*
             * ...AND THE THREE THAT ARE NOT ROADS AT ALL (2026-09-16).
             *
             * A Bus Network, a Light Rail Line and a Metro Line have been in the
             * catalogue since transit was built and this advisor had never once
             * bought one - so four thousand months of playtest measured a city
             * whose only answer to congestion was tarmac. That did not matter while
             * a commuter cost the road one trip and nothing could change it. Cars
             * changed it, and the eight seeds said so in one number: population
             * 191,000 -> 132,000, with the advisor doubling its road building and
             * still finishing at 66% throughput on land that was 90% used.
             *
             * A city that cannot build its way out with roads and will not build a
             * bus is not a pessimistic measurement, it is the wrong one. A player
             * would build the bus.
             *
             * WHAT DECIDES BETWEEN THEM IS THE CATALOGUE, not an ordering written
             * here, which is the same promise the three roads above are supposed to
             * keep. Every candidate is costed in TRIPS TAKEN OFF THE ROAD PER
             * DOLLAR and they are offered best-first:
             *
             *     Gravel Road      900 trips / $2,326k   = 0.387
             *     Bus Network    2,500 riders / $12,000k = 0.208 x the car factor
             *
             * ...so a bus loses outright in a city where nobody drives, and wins
             * once about half the households own a car, because a rider taken off
             * the street is worth whatever a driver was costing it. Nobody chose
             * that crossover; it falls out of two prices that were set months
             * apart for other reasons, and it is exactly where it should be.
             *
             * AND A BUS RELIEVES NOTHING IN A CITY THAT IS ALREADY FULL OF BUSES.
             * The room below is the real one - the transit share ceiling, and the
             * road that has to exist underneath it - so the advisor stops buying
             * them when they stop working rather than when a cap says to.
             */
            double roadGain = gdp * (1 - g.getRoadRatio());
            addRoadThrottle(moves, g, roadGain);

            /* --- and the two health terms, which are throttles wearing a hat --- */
            double treatable = Math.max(0, health.getBaselineRate() - Health.WELL_SERVED_RATE);
            addThrottle(moves, g, "Walk-in Clinic", "clinics", gdp * treatable);
            addThrottle(moves, g, "Community Health Centre", "health centre", gdp * treatable);
            addThrottle(moves, g, "General Hospital", "hospital", gdp * treatable);

            if (g.getHealthcare().getUnburied() > 0) {
                double buryGain = gdp * health.getUnburiedRate();
                addThrottle(moves, g, "Municipal Cemetery", "cemetery", buryGain);
                addThrottle(moves, g, "Crematorium", "crematorium", buryGain);
            }

            /*
             * --- crime, and the police and the cells for it (2026-09-11) ---
             *
             * What crime costs a month: what is stolen, the work the injured do not
             * do, and the output of the people who do not come - the size the
             * crime pull takes off the city. A police station is bought when what
             * it would take off that is more than the station costs to run, which
             * is the rule a player would use; and the cells when the police are
             * catching people with nowhere to put them, sized to what they catch.
             */
            Crime crime = g.getCrime();
            if (crime.getCrimes() > 0 && crime.getPopulation() > 0) {
                double crimeCost = crime.getStolen() + gdp * crime.getInjuredShare()
                        + gdp * (1 - Migration.crimePull(crime.getRateVsCanada()));
                for (String police : new String[] {"Police Station", "Police Headquarters"}) {
                    BuildingsTemplate t = template(g, police);
                    if (t == null || crime.getCoverage() >= 1) continue;
                    double after = Crime.coverageOf(crime.getOfficers() + t.getCapacity(),
                            crime.getPopulation());
                    double saved = crimeCost * (1 - crime.crimesAt(after) / crime.getCrimes());
                    if (saved > runningCost(g, t)) {
                        // As many as full coverage needs and no more: past it, a
                        // station takes nothing off. Ordered by the gap in
                        // officers, not by the share of output crime is costing -
                        // which ordered six stations for a city of sixteen
                        // thousand that needed one.
                        double short_ = crime.getPopulation() * Crime.FULL_OFFICERS_PER_100K / 100_000.0
                                - crime.getOfficers();
                        int needed = (int) Math.max(1, Math.ceil(short_ / t.getCapacity()));
                        addThrottle(moves, g, police, "police", saved, (needed - .5) / 25.0);
                    }
                }
                // A quarter of a jail's worth of people with nowhere to go, before a
                // $360M building: a town that catches one a month sends them to the county.
                double cellsWanted = crime.getNotHeld() * Crime.SENTENCE_MONTHS;
                if (cellsWanted >= 75) {
                    String prison = cellsWanted >= 300 ? "Penitentiary" : "Jail";
                    addThrottle(moves, g, prison, "prison", crimeCost);
                }
            }
        }

        /* --- somewhere to live, and somewhere to shop --- */

        /*
         * TWO SHORTAGES, AND THIS ADVISOR COULD ONLY SEE ONE OF THEM.
         *
         * getTotalHouseCapacity() is BEDS. Since homes got SIZES (2026-09-07) a
         * city can have a bed for everybody and nowhere for a family to live -
         * FamilyModel's own comment says so in as many words: "A city with a
         * studio for every household is at one-home-each by the count below and
         * returns 1 - room to spare - while every family in it has nowhere to
         * go." The advisor never caught up, and so it read one number that
         * cannot answer the question.
         *
         * MEASURED, in the transport ensemble: a city of 42,548 people with
         * 46,856 beds, 14,348 doors and 14,621 households. homesShort was
         * MINUS four thousand, so housing was never even considered - while a
         * thousand households had nowhere and Real Estate, deep in debt after
         * the bust, could not finance a block either. Nobody built anything for
         * a hundred and forty-one months and the run flagged people sleeping
         * outside.
         *
         * A player looking at "1,137 households with nowhere" builds houses.
         * FamilyModel already knows that number as a fact rather than an
         * estimate: whoever BOTH valves failed to place.
         *
         * THE DOUBLED-UP ARE DELIBERATELY NOT IN IT, and the first draft had
         * them and was wrong. Sharing a flat is the second valve WORKING, not
         * failing, and it is positive in any young city with people arriving -
         * so an advisor that read it built housing every month of every run,
         * and FoodProcessingCheck's fixture city went from month 98 to month
         * 185 with ten times the price level. The failure to react to is the
         * one the run flags: somebody with nowhere at all.
         *
         * ...AND THE OVERCROWDED ARE IN IT (RES3c, 2026-11-25). Since call A a
         * household the census line has no room for lives past it rather than
         * nowhere (HousingMarket.overcrowding()): that is past both valves, the
         * failure the 1891 census counted, not a flat shared within the line,
         * and a player reads it as homes wanting (Game.getHouseholdsWantingAHome()).
         */
        double homesShort = population - b.getTotalHouseCapacity();
        FamilyModel fam = g.getFamilies();
        double doorsShort = g.getHouseholdsWantingAHome();
        if (homesShort > -4 || doorsShort > 0) {
            /*
             * Priced on the output the people it houses would produce, less a
             * discount because they arrive over the years rather than next
             * month. Growth is worth less per dollar than restoration, and it
             * should be - a city that builds houses while its power is out has
             * simply moved the shortage.
             *
             * A DOOR SHORTAGE IS COUNTED IN HOUSEHOLDS, so it is put on the
             * same footing as the bed shortage by the city's own average household
             * size before the two are compared.
             */
            double housingGain = perHead * Math.max(20,
                    Math.max(homesShort, doorsShort * Math.max(1, fam.averageHouseholdSize()))) * GROWTH_DISCOUNT;
            addThrottle(moves, g, "House", "houses", housingGain);
            addThrottle(moves, g, "Low-Rise Apartments", "apartments", housingGain);
            addThrottle(moves, g, "Studio Apartments", "studios", housingGain);
        }

        double shopShort = population - b.getTotalStoreCoverage();
        if (shopShort > 0) {
            double shopGain = perHead * shopShort * GROWTH_DISCOUNT;
            addThrottle(moves, g, "Convenience Store", "shops", shopGain);
            addThrottle(moves, g, "Small Grocery Store", "grocery", shopGain);
        }

        /* --- the builders, without whom none of the above arrives --- */
        double capacity = b.getTotalConstructionCapacity();
        double wantedCapacity = Math.max(1500, population * .02);
        if (capacity < wantedCapacity) {
            addThrottle(moves, g, "Construction Depot", "depot",
                    gdp * (wantedCapacity - capacity) / wantedCapacity * GROWTH_DISCOUNT);
        }
        /*
         * NO MATERIALS PLANT FROM THE TREASURY (2026-09-11). The advisor used
         * to buy one whenever the yard ran short of a stock per resident,
         * which was the city stocking its own works yard. The plant is the
         * seventh sector's now, and since the crews draw material as they
         * build the yard is short in every month anything is being built -
         * so the rule bought four plants a run for a private sector that
         * was building its own, and the sector, handed plant it had not
         * planned for, defaulted on the ones it had. A player may still
         * gift one from the build screen; the advisor lets the market do it.
         */

        /* --- food the city grows rather than buys --- */
        /*
         * ON WHAT THE MILLS CAN MAKE, NOT ON WHAT IS IN THE SHED (2026-09-10).
         *
         * This read `foodInventory < population x 2`, which was a reading of
         * need while a plant ran at nameplate and the shed filled. Since the
         * distress batch a plant idles at STOCK_MONTHS (two) of the shops'
         * demand - and the shops' demand is min(coverage, population), which
         * is below population whenever a shop is short and the shed is drawn
         * down by a month's sales before this reads it - so the condition
         * was true at almost every stop of every run: 163 to 185 Food
         * Processing Plants a run, one per stop, $2bn of public money handed
         * to the food sector, which exported the spare nameplate at the
         * world's price and ended runs holding $25-51bn. Every "big" city in
         * the first ensembles was this, and it was the harness, not the game.
         *
         * A player builds a mill when the city cannot feed itself: when the
         * mills' nameplate is below what the shops will want. That is the
         * figure the planner and the throttle both work from.
         */
        if (b.getFoodProduction() < Math.min(b.getTotalStoreCoverage(), population)) {
            addThrottle(moves, g, "Bakery", "food plant",
                    gdp * .05);
        }

        /*
         * --- ore, which is the one thing the private sector cannot buy ---
         * A rule since 0.7.64, called with the ground kept ahead above
         * (ironWhenNeeded()). Until then a move here, "bought a deposit",
         * bought the richest offer in iron (sites a dollar) out of the cash
         * whenever every site the city owned had a mine on it or ordered,
         * whether or not a mine would pay, weighed at gdp x .03 against the
         * look's other moves.
         */
        /*
         * ...AND ONLY A MINE THAT WOULD PAY (2026-09-10). A deposit the city
         * owns is not a reason to sink a mine on it, and this used to be one:
         * the city built a mine, handed it to the mining sector, watched it
         * lose money at the export floor with the currency at half of
         * parity, watched the distress rule scrap it, saw the deposit
         * unworked again, and built another - 136 to 155 Iron Mines a run,
         * $4.5-6.5bn written off, twenty-two write-downs on the sector that
         * was given them. The screen the private sector uses is the one a
         * player would read: what one of these would clear, at the price
         * and the staffing the mines actually get.
         */
        if (land.hasUnminedDeposit(g.minesCommitted()) && wouldPay(g, nameOf(g, Mining.IRON_MINE), Sectors.MINING)) {
            addThrottle(moves, g, nameOf(g, Mining.IRON_MINE), "mine", gdp * .05);
        }

        /*
         * --- and oil, when the city's fuel is a bill abroad (0.7.62, batch K;
         * spec-land 3's K entry) ---
         *
         * The richest offer in oil, sites a dollar, while the fuel the world
         * sold the city last month - its drivers' and its railway's - passes
         * OIL_FUEL_IMPORTS_SHARE of a month's GDP and every oil site it owns
         * has a well on it or ordered. The wells and the refinery are left to
         * the investors (spec star 13), so what follows a purchase is the
         * private response this tests. The deposit's weight, as iron's.
         */
        if (fuelBoughtAbroad(g) > OIL_FUEL_IMPORTS_SHARE * gdp && land.getOilSites() <= g.wellsCommitted()) {
            LandParcel oil = land.getMarket().richest(Resource.OIL);
            if (oil != null) {
                moves.add(new Move("bought oil", gdp * .03, () -> {
                    boolean bought = g.buyLandParcel(oil.getId());
                    if (bought) oilBought++;
                    return bought;
                }));
            }
        }

        /* --- and jobs, when there are people with nothing to do --- */
        double idle = p.getWorkforce() - p.getTotalJobs();
        if (idle > 0) {
            double jobGain = perHead * idle * GROWTH_DISCOUNT;
            // Same test as the mine: 72 foundries went up in one run for the
            // jobs alone, into a market that could not pay for the steel.
            // By its id since 0.7.120 (batch I3): the Steel Foundry is the
            // Electric Arc Furnace now, on scrap.
            if (wouldPay(g, nameOf(g, HeavyIndustry.ARC_FURNACE), Sectors.HEAVY_INDUSTRY)) {
                addThrottle(moves, g, nameOf(g, HeavyIndustry.ARC_FURNACE), "foundry", jobGain);
            }
            addThrottle(moves, g, "Industrial Bakery", "mill", jobGain);
        }

        /* ================================================================
           AND THE BEST OF THEM WINS.
           ================================================================ */

        moves.sort((x, y) -> Double.compare(y.lost(), x.lost()));
        for (Move m : moves) {
            if (m.lost() <= 0) break;
            if (m.act().getAsBoolean()) return m.label();
        }
        return null;
    }

    /*
     * IRON, A WHOLE FIELD AT A TIME (0.7.64, batch L). Jerus, 2026-10-07:
     * "Yes whole iron fields as one offer, yes that means significant
     * investment." An offer holds every field centred on its ground whole
     * (CityLand), so the default world's founding field was 35 sites and
     * 449 Mt in one offer of about US$180M, and its nearest one-site fields
     * about US$5.1M of ore each with their ground (to 0.7.98; since 0.7.99,
     * batch W1, the deposits are fewer and bigger, and no offer near the
     * playtest's city holds iron: it finds none listed). The player's rule, a
     * sensible player's:
     *
     *   - WHEN IT NEEDS IRON: an Iron Mine would pay on the private sector's
     *     screen (wouldPay()) - the test it already reads before it sinks a
     *     mine; a field nobody would work is not worth a field's price;
     *   - AND OWNS NO UNWORKED SITE: every iron site it owns has a mine on it
     *     or ordered (Game.minesCommitted()), the old move's test;
     *   - IT BUYS THE CHEAPEST WHOLE-FIELD OFFER STANDING
     *     (LandMarket.cheapestWith()), whatever its size;
     *   - WHEN THE MINES IT WILL BUILD PAY THE FIELD BACK (0.7.67, batch M3b):
     *     the mines the field would carry earn in a month at least the level
     *     payment that repays its price over BUILD_BOND_YEARS, the funding
     *     page's own term, at the rate the market quotes for that much money
     *     (fieldPayment()). The mines are the ones the city could staff
     *     (Sector.staffableCount(), every planner's test before it builds
     *     posts), up to the field's sites, each that would pay on the mining
     *     sector's own screen with the ones before it lifting: the mills'
     *     projected demand first, the rest at the export price
     *     (fieldEarnings()). Jerus, of the build advice: "take into account
     *     the same as businesses do, aka a projection". Not paying back, it
     *     asks again at the next look, counted;
     *   - ONCE IT CAN PAY FOR IT: out of the cash when the cash covers it, as
     *     the land office's Buy does; short, with the land office's funding
     *     page's bond - BUILD_BOND_YEARS, sized to Game.landCashGap() - when
     *     the player's own test for borrowing passes (canService(): a year
     *     of principal and interest on all it owes with the bond in it within
     *     DEBT_SERVICE_LIMIT of the tax take, the test every building it
     *     borrows for passes). Neither, it asks again at the next look: it
     *     waits only until the city can carry the cheapest field standing,
     *     and never for a cheaper one to be listed.
     *
     * A rule, as the ground kept ahead is, not a scored move: a look carries
     * out its one weightiest move that succeeds, and when the city buys its
     * iron should not hang on what else the look found.
     *
     * WHY THE PAYBACK (M3b): wouldPay() asks of one more mine, and the
     * borrowing test of the city's tax take; neither asks whether the field
     * is worth its price. On the block grid the founding field's offer can
     * be the cheapest holding iron, and the rule bought all 35 sites for
     * what the borrowing test would carry: the 0.7.67 playtest at month 356
     * with 2,759 people, US$206.2M on a D$251.6M bond, worked by two mines
     * at month 608 and three at month 759; with the room move priced from
     * the line, at month 123 with 666 people on a D$271.4M bond, the tax
     * take the test read that month raised sevenfold (D$5.1M against
     * D$0.74M) by the building the city had borrowed for the month before.
     * On 0.7.67's ensemble seeds 0 and 4 took it on the bond with 869 and
     * 2,273 people (runs/fixM3b-notes.md).
     */
    static void ironWhenNeeded(Game g) {
        LandManager land = g.getLandManager();
        if (land.getIronDeposits() > g.minesCommitted()) return;
        if (!wouldPay(g, nameOf(g, Mining.IRON_MINE), Sectors.MINING)) return;
        if (firstIronNeedMonth == 0) firstIronNeedMonth = g.getMonth();
        LandParcel field = land.getMarket().cheapestWith(Resource.IRON);
        if (field == null) {
            ironNoneListed++;
            return;
        }
        // ...its fields weighed by the mine that fits each, by type and size (0.7.142, BuildAdvice's BY THE FIELDS IT HOLDS).
        if (!(BuildAdvice.fieldEarnings(g, field)[1] >= fieldPayment(g, field))) {
            ironDoesNotPay++;
            return;
        }
        int sitesBefore = land.getIronDeposits();
        String paid = buyWhole(g, field, "an iron field");
        if (paid == null) {
            ironCouldNotPay++;
            return;
        }
        ironFieldsBought++;
        if (paid.equals("bond")) ironFieldsOnBond++;
        if (firstIronMonth == 0) {
            firstIronMonth = g.getMonth();
            firstIron = String.format("m%d: %s, %d site(s), %,.1f Mt, US$%,.0fk, %s (the city %,d people)",
                    g.getMonth(), field.where(), land.getIronDeposits() - sitesBefore, field.getIronTonnes() / 1e6,
                    field.getPriceUsd(), paid.equals("bond") ? "the funding page's bond for the rest" : "out of the cash",
                    g.getPopulationManager().getPopulation());
        }
    }

    /**
     * Buys an offer as the land office does (0.7.64): out of the cash when it
     * covers it - "cash" - or, converting and short, the funding page's
     * BUILD_BOND_YEARS bond for the gap when canService() carries it, then
     * the offer - "bond"; null when nothing was bought. Paying from the vault
     * is not this rule's (the playtest converts): null.
     */
    static String buyWhole(Game g, LandParcel p, String purpose) {
        java.util.List<Integer> ids = java.util.List.of(p.getId());
        if (!g.landNeedsFunding(ids)) return g.buyLandParcel(p.getId()) ? "cash" : null;
        if (g.isLandPaidFromVault()) return null;
        double gap = g.landCashGap(ids);
        if (!canService(g, gap)) return null;
        g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, g.fundingLot("Term"));
        notePaper(g, purpose + " (the land office's funding page)");   // the trace; nothing else reads it
        if (g.landNeedsFunding(ids)) return null;
        return g.buyLandParcel(p.getId()) ? "bond" : null;
    }

    /** Over the run (0.7.64): iron offers bought, how many on the funding page's bond, the first look that needed iron, the first purchase's month and words, and the looks that needed iron and could not pay for the cheapest field or found none listed. */
    static int ironFieldsBought, ironFieldsOnBond, firstIronNeedMonth, firstIronMonth, ironCouldNotPay, ironNoneListed;
    static String firstIron = "never";

    /** Over the run (0.7.67, M3b): the looks that needed iron whose cheapest field would not pay itself back (fieldEarnings() under fieldPayment()). */
    static int ironDoesNotPay;

    /** What a field of `sites` iron sites would earn the city's mines a month (0.7.67, M3b): {mines, their monthly profit} - the build advice's since 0.7.101 (BuildAdvice.fieldEarnings(), moved there whole so Build's no-deposit page says what this rule says). */
    static double[] fieldEarnings(Game g, int sites) {
        return BuildAdvice.fieldEarnings(g, sites);
    }

    /** The month's payment that repays a field's price here over Game.BUILD_BOND_YEARS (0.7.67, M3b) - the build advice's since 0.7.101 (BuildAdvice.fieldPayment()). */
    static double fieldPayment(Game g, LandParcel field) {
        return BuildAdvice.fieldPayment(g, field);
    }

    /** The share of a month's GDP the fuel bought abroad has to pass before the test player buys oil (0.7.62): spec-land 3's K entry, 1%. */
    static final double OIL_FUEL_IMPORTS_SHARE = .01;

    /** Offers with oil the test player bought over the run (0.7.62). */
    static int oilBought;

    /**
     * The fuel the world sold the city last month (0.7.62): its drivers'
     * (Game.getHouseholdFuelImports()) and its railway's (Freight.getFuelImported())
     * - their petrol and its diesel since 0.7.76 - and since 0.7.83 (batch O6)
     * the drivers' petrol the grocers' forecourts imported for them
     * (Retail.getFuelImported(); the households' own is nothing from then on)
     * and the diesel the businesses' vans burned (Sector.getFleetDieselImported(),
     * star O6: fuel bought abroad is fuel bought abroad, whoever burns it).
     */
    static double fuelBoughtAbroad(Game g) {
        double vans = 0;
        for (Sector s : g.getSectors().all()) vans += s.getFleetDieselImported();
        return g.getHouseholdFuelImports() + g.getSectors().freight().getFuelImported()
                + g.getSectors().retail().getFuelImported() + vans;
    }

    /** Over the run (0.7.62): the drivers' and the railway's fuel, what of it was bought abroad, the first well and refinery, and the most refineries standing. */
    static double fuelBillRun, fuelAbroadRun;
    static int firstWellMonth, firstRefineryMonth; static long mostRefineries;

    /** ...and the wells' decline over the run (0.7.84, batch O7; spec-oil 2.6): the crude they lifted and the most standing. */
    static double crudeLiftedRun;
    static long mostWells;

    /** ...and the refinery's products over the run (0.7.76, batch O1): made, by product, and what of them its tanks could not hold (spec-oil 6's joint-products risk). */
    static final java.util.Map<Good, Double> refinedRun = new java.util.EnumMap<>(Good.class);
    static double refinedWrittenOff;

    /**
     * THE PHASE-1 BUYERS OVER THE RUN (0.7.83, batch O6; spec-oil 2.5 and 6's
     * measure-first 4 and 5): the vans' diesel against the businesses'
     * payrolls; the drivers' petrol at the pump against what it cost at
     * wholesale, and the litres past the stations; the stations at the end and
     * at most, and the cars a station at the end; the lubricants the factories
     * bought and the bitumen the roads took; and the lubricants the refiners
     * made against the crude they ran.
     */
    static double vanDieselRun, vanDieselLitresRun, payrollRun, pumpBillRun, pumpWholesaleRun, pumpLitresRun, queueLitresRun;
    static double lubricantsBoughtRun, lubricantsImportedRun, crudeRefinedLitresRun;
    static int mostStations, firstStationMonth;

    static void countFuel(Game g) {
        // The drivers' petrol at what it cost wholesale since 0.7.83 (their bill is the pump's), so the share
        // bought abroad stays a share of what the fuel cost the city; the vans' diesel below.
        ham.citybuildersim.sectors.Retail pump = g.getSectors().retail();
        double drivers = Double.isFinite(pump.getWholesaleLitre())
                ? pump.getWholesaleLitre() * (pump.getPumpLitres() + pump.getQueueLitres()) : g.getHouseholdFuel();
        fuelBillRun += drivers + g.getSectors().freight().getFuelBill();
        fuelAbroadRun += fuelBoughtAbroad(g);
        for (Sector s : g.getSectors().all()) {
            vanDieselRun += s.getFleetDieselCost();
            vanDieselLitresRun += s.getFleetDieselLitres();
            fuelBillRun += s.getFleetDieselCost();
            payrollRun += Math.max(0, s.getPayroll());
            Sector.Input lub = s.inputRow(Good.LUBRICANTS);
            if (lub != null) {
                lubricantsBoughtRun += Math.max(0, lub.boughtLocal) + Math.max(0, lub.imported);
                lubricantsImportedRun += Math.max(0, lub.imported);
            }
        }
        ham.citybuildersim.sectors.Retail shops = g.getSectors().retail();
        pumpBillRun += shops.getFuelBill();
        if (Double.isFinite(shops.getWholesaleLitre())) {
            pumpWholesaleRun += shops.getWholesaleLitre() * (shops.getPumpLitres() + shops.getQueueLitres());
        }
        pumpLitresRun += shops.getPumpLitres();
        queueLitresRun += shops.getQueueLitres();
        mostStations = Math.max(mostStations, shops.stationsStanding());
        if (firstStationMonth == 0 && shops.stationsStanding() > 0) firstStationMonth = g.getMonth();
        Sector.Input crude = g.getSectors().refining().inputRow(Good.CRUDE);
        if (crude != null) crudeRefinedLitresRun += (Math.max(0, crude.boughtLocal) + Math.max(0, crude.imported))
                * ham.citybuildersim.sectors.Refining.CRUDE_LITRES_PER_TONNE;
        Sector refiners = g.getSectors().refining();
        for (Good p : refiners.goodsMade()) {
            Sector.Output o = refiners.outputRow(p);
            if (o == null) continue;
            refinedRun.merge(p, o.produced + o.exportBound, Double::sum);
            refinedWrittenOff += o.writtenOff;
        }
        long wells = qty(g, "Oil Well"), refineries = qty(g, "Oil Refinery");
        if (firstWellMonth == 0 && wells > 0) firstWellMonth = g.getMonth();
        mostWells = Math.max(mostWells, wells);
        Sector.Output lifted = g.getSectors().oil().outputRow(Good.CRUDE);
        if (lifted != null) crudeLiftedRun += Math.max(0, lifted.produced);
        if (firstRefineryMonth == 0 && refineries > 0) firstRefineryMonth = g.getMonth();
        mostRefineries = Math.max(mostRefineries, refineries);
        countRefiners(g);
        if (REFINERY_TRACE && g.getMonth() % 12 == 0) out.println(refineryLine(g));
        countPorts(g);
    }

    /* =====================================================================
       THE PORTS (0.7.86, batch O9; docs/studies/spec-oil.md 5's O9 row)

       The test player's rule, at each look: while the city owns coast
       (Game.hasCoastFor()), when a kind's tonnes across the boundary that
       could go by sea last month (Ports.carriable(): crude left out while
       the refiners' tanks have no room for a tanker's cargo) are more than
       the berths of that kind standing and on site by WORTH_A_BERTH of a
       berth's month, it orders the terminals of that kind the tonnes pay back
       through build(), as every city order is placed (ground bought, the bond
       when the cash is short): the COUNT, in one order, a kind at each look
       (SL1, 2026-10-28; it was one a kind a look, and a fast-growing city lagged),
       the berths on site counted against the next look. A rule, as the
       iron is, not a scored move:
       what a terminal is worth is the band it narrows, which no move here
       prices.

       FR3 (docs/queue/FR3.md 5.1): the berth is now paid for by port dues,
       so "worth a berth" is the dues' own break-even, Ports.berthPaysBack()
       - the same WORTH_A_BERTH of a berth's month at the default dial, the
       threshold over the dial otherwise - and of a kind's terminals the
       largest that pays back is the one ordered (the Bulk Terminal, else the
       Bulk Berth). The advice and the auto-builder choose by the same rule
       (BuildAdvice, Kind.PORT).

       SL1 (2026-10-28): a terminal is a large modern real terminal now (the
       General Cargo Terminal 2 Mt a year, not 450,000 t), and of the chosen
       terminal the count Ports.orderCount() gives is ordered - the
       Ports.payingCount() the uncovered tonnes pay back, each counted after
       the ones before it, so a city that has outgrown its berths by several
       can order several at once, with one at least. Once there is a need,
       the first of a template may qualify on whole trade (Ports.payingTerminal()).
       This lets a young city's Bulk Berths give way to a Bulk Terminal.
       PTW1 requires uncovered tonnes to pay back any repeat of a template
       with finished units standing.
       ===================================================================== */

    /** Terminals the test player ordered, by name; the looks that found a berth's worth with no coast; the first terminal's month. */
    static final java.util.Map<String, Integer> terminalsOrdered = new java.util.TreeMap<>();
    static int portsNoCoast, firstTerminalMonth;

    /** The boats over the run: calls, the most in a month and when; the tonnes by sea and across the boundary; months crude was held back for room. */
    static long callsRun;
    static int mostCalls, mostCallsMonth, lastCalls, heldBackMonths;
    static double seaTonnesRun, boundaryTonnesRun;

    /** -Dplaytest.ports=true (0.7.86): the ports yearly - each kind's tonnes across the boundary, its berths, its share at sea and the month's calls (portsLine()). */
    static final boolean PORTS_TRACE = Boolean.getBoolean("playtest.ports");

    static void portsWhenNeeded(Game g) {
        Ports ports = g.getPorts();
        BuildingManager b = g.getBuildingManager();
        double[] standing = Ports.berths(b), onSite = Ports.berthsOnSite(b);
        // The port dues dial (FR3): a berth pays back at WORTH_A_BERTH / dial of its month (Ports.berthPaysBack()).
        double dial = g.getEconomyManager().getTaxPolicy().getPortDues();
        for (Ports.Cargo k : Ports.Cargo.values()) {
            double uncovered = ports.uncovered(k, standing, onSite);
            BuildingsTemplate t = terminalFor(g, k, uncovered, ports.carriable(k), dial);
            if (t == null) continue;
            // ...as many of it as the uncovered tonnes pay back, each counted after the ones before it, and one at least (SL1: Ports.orderCount()), in one order.
            int n = Ports.orderCount(t, uncovered, dial);
            if (!g.hasCoastFor(t, n)) {
                portsNoCoast++;
                return;
            }
            if (build(g, t.getName(), n)) {
                terminalsOrdered.merge(t.getName(), n, Integer::sum);
                if (firstTerminalMonth == 0) firstTerminalMonth = g.getMonth();
            }
        }
    }

    /** The sea terminals standing, all kinds. */
    static long terminalsStanding(Game g) {
        long n = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (Ports.isPort(t)) n += g.getBuildingManager().getQuantity(t.getId());
        return n;
    }

    /**
     * The largest known terminal that pays back at the port dues dial
     * (Ports.payingTerminal()). At least one must pay back on uncovered
     * tonnes. A template's first terminal may then qualify on whole trade
     * (SL1). A repeat of a standing template must pay back on uncovered
     * tonnes (PTW1).
     */
    static BuildingsTemplate terminalFor(Game g, Ports.Cargo k, double uncovered, double carriable, double dial) {
        return Ports.payingTerminal(k, g.getBuildingManager(), uncovered, carriable, dial, null);
    }

    /** The month's boats and sea tonnes, counted (the calls without their quays: the map places them, since 0.7.97 on its sea routes). */
    static void countPorts(Game g) {
        Ports ports = g.getPorts();
        int calls = BoatSchedule.of(g.getMonth(), ports, java.util.List.of(), 0, 0).callCount();
        callsRun += calls;
        lastCalls = calls;
        if (calls > mostCalls) {
            mostCalls = calls;
            mostCallsMonth = g.getMonth();
        }
        seaTonnesRun += ports.seaTonnes();
        for (Ports.Cargo k : Ports.Cargo.values()) boundaryTonnesRun += ports.tradeIn(k) + ports.tradeOut(k);
        if (ports.getHeldBack() > 0) heldBackMonths++;
        if (PORTS_TRACE && g.getMonth() % 12 == 0) out.println(portsLine(g, calls));
    }

    /** The ports this month, a line: by kind, tonnes in and out across the boundary, the berths standing, the share in force and the sea tonnes; the calls. */
    static String portsLine(Game g, int calls) {
        Ports ports = g.getPorts();
        double[] berths = Ports.berths(g.getBuildingManager());
        StringBuilder s = new StringBuilder(String.format("  PORTS m%d coast %s:", g.getMonth(),
                g.getLandManager().getSeaKm2() > 0 ? String.format("%.2f km2", g.getLandManager().getSeaKm2()) : "none"));
        for (Ports.Cargo k : Ports.Cargo.values()) {
            s.append(String.format(" %s in %,.0f out %,.0f berths %,.0f share %.3f sea %,.0f;", k.name(),
                    ports.tradeIn(k), ports.tradeOut(k), berths[k.ordinal()], ports.share(k), ports.seaIn(k) + ports.seaOut(k)));
        }
        s.append(String.format(" crude %,.0f held back %,.0f; calls %d", ports.crudeTrade(), ports.getHeldBack(), calls));
        return s.toString();
    }

    /**
     * THE SPREAD PLANNER'S BUILDINGS OVER THE RUN (0.7.82, batch O5): each of
     * the refiners' buildings opened and sold back, and the crude units and
     * the conversion units standing at most. Which rule sold one follows from
     * Refining.mayRetire(): a crude unit the distress rule sells, and since
     * 0.7.105 the spare-capacity rule too once the run has left nameplate
     * idle six months (Refining, THE RUN); a conversion unit only once its
     * kind has stood idle six months, which the spare-capacity rule sells
     * first.
     */
    static final java.util.Map<String, Long> refinersOpened = new java.util.TreeMap<>(), refinersSold = new java.util.TreeMap<>();
    /**
     * Each refiner's count last month, by template id (R1d): the refiners' known templates grow as a 1900 city
     * researches them, so a count kept by the list's index ran past the first month's list (month 157 of the default
     * playtest, once 1900 became the default founding).
     */
    static final java.util.Map<Integer, Long> refinersLast = new java.util.HashMap<>();
    static long mostCrudeUnits, mostConversionUnits; static int firstRefinerMonth;

    static void countRefiners(Game g) {
        BuildingManager b = g.getBuildingManager();
        long crude = 0, units = 0;
        for (BuildingsTemplate t : b.getTemplatesBySector(Sectors.REFINING)) {
            long q = b.getQuantity(t.getId()), last = refinersLast.getOrDefault(t.getId(), 0L);
            if (ham.citybuildersim.sectors.Refining.isCrudeUnit(t)) crude += q; else units += q;
            if (q > last) refinersOpened.merge(t.getName(), q - last, Long::sum);
            if (q < last) refinersSold.merge(t.getName(), last - q, Long::sum);
            refinersLast.put(t.getId(), q);
        }
        if (firstRefinerMonth == 0 && crude + units > 0) firstRefinerMonth = g.getMonth();
        mostCrudeUnits = Math.max(mostCrudeUnits, crude);
        mostConversionUnits = Math.max(mostConversionUnits, units);
    }

    /** The refiners' planner this month, a line: what is short and spare, and the best-earning candidate (and the Oil Refinery's package) with the hurdle each money gate asks of it. */
    static String refineryLine(Game g) {
        ham.citybuildersim.sectors.Refining r = g.getSectors().refining();
        BusinessInvestment plans = g.getBusinessInvestment();
        ham.citybuildersim.sectors.Refining.Outlook o = r.outlook(plans);
        ham.citybuildersim.sectors.SpreadPlanner p = r.planner();
        StringBuilder sb = new StringBuilder(String.format("REFINERY m%-4d room %,.0f L spare %,.0f t cash %,.0fk losses %d |",
                g.getMonth(), o.room(), o.spareCrude(), r.getCash(), plans.getLossMonths(r.key())));
        ham.citybuildersim.sectors.SpreadPlanner.MoneyGate was = p.moneyGate();
        for (ham.citybuildersim.sectors.SpreadPlanner.MoneyGate mg : new ham.citybuildersim.sectors.SpreadPlanner.MoneyGate[] {
                ham.citybuildersim.sectors.SpreadPlanner.ON_ITS_BORROWING, ham.citybuildersim.sectors.SpreadPlanner.ON_ITS_WHOLE_COST }) {
            p.setMoneyGate(mg);
            List<ham.citybuildersim.sectors.SpreadPlanner.Candidate> all = ham.citybuildersim.sectors.Refining.appraise(o,
                    g.getBuildingManager().getTemplatesBySector(r.key()), p.city(r, plans, g));
            ham.citybuildersim.sectors.SpreadPlanner.Candidate top = null;
            for (ham.citybuildersim.sectors.SpreadPlanner.Candidate c : all) {
                if (c.failed() == ham.citybuildersim.sectors.SpreadPlanner.Gate.FEED) continue;
                if (top == null || c.score() > top.score()) top = c;
            }
            for (ham.citybuildersim.sectors.SpreadPlanner.Candidate c : all) {
                if (c != top && !"Oil Refinery".equals(c.template().getName())) continue;
                if (mg == ham.citybuildersim.sectors.SpreadPlanner.ON_ITS_WHOLE_COST && c != top) continue;
                double hurdle = p.hurdle(r, plans, g, c.cost());
                sb.append(String.format(" %s %s: earns %,.1fk on %,.0fk (%.4f%%/mo), hurdle %,.1fk (%.4f%%/mo) %s |",
                        mg, c.template().getName() + (c.with().isEmpty() ? "" : "+" + c.with().size()), c.earns(), c.cost(),
                        100 * c.score(), hurdle, c.cost() > 0 ? 100 * hurdle / c.cost() : 0,
                        c.passes() ? "PASS" : c.failed().name()));
            }
        }
        p.setMoneyGate(was);
        return sb.toString();
    }

    /**
     * How much of a gain arrives later rather than now.
     *
     * Restoring a throttle pays this month; a house pays when somebody moves
     * into it and takes a job. Without a discount the advisor builds for a city
     * that does not exist yet while the one that does sits in the dark - which
     * is the failure mode the old ordering was hand-built to avoid, and this is
     * the one number that replaces that ordering.
     */
    static final double GROWTH_DISCOUNT = .15;

    /**
     * The share of the treasury's cash one look spends keeping ground ahead
     * (0.7.58, J1d): a tenth, the share the war chest tops the reserves up
     * from and the every-13th-stop purchase is held under.
     */
    static final double GROUND_AHEAD_CASH_SHARE = .10;

    /** Over the run: offers bought to keep ground ahead, their dry square feet and US dollars (thousands), and the looks the cash share stopped short. */
    static int groundAheadBought, groundAheadShort;
    static double groundAheadSqFt, groundAheadUsd;

    /** Over the run (FB11): the offers of those bought on the funding page's bond (fundGround()), and the local money the bonds raised. */
    static int groundAheadFunded, roomMovesFunded;
    static double groundAheadBorrowed;

    /** ...and the bonds fundGround() sold that bought no ground (an auction short of the gap, or the office refusing the offer), with what they raised: the money stays in the treasury, as buyWhole() leaves it (REV-FB11). */
    static int groundBondsUnspent;
    static double groundBondsUnspentRaised;

    /*
     * GROUND FUNDED WHEN A SECTOR WAITS ON IT (FB11, ER1-F, 2026-11-25).
     *
     * The player keeps ground ahead out of a tenth of the cash
     * (GROUND_AHEAD_CASH_SHARE), and the room-to-grow move out of the
     * cash; the land office sells whole offers. When a sector's plan or the
     * landlords' order was refused for want of ground last month
     * (Game.getLandBlockedSectors(), the "nowhere to build" notice's), the
     * offer is bought anyway: the share's part out of the cash, the rest on
     * the land office's funding page - the BUILD_BOND_YEARS bond buyWhole()
     * and the funding page borrow on - when the player's own test for
     * borrowing (canService()) carries it. The price, the whole offer, the
     * seller's payment and the vault are the land office's, as before.
     *
     * WHY: ER1 (docs/queue/ER1-notes.md) found Rotterdam's Earth city held at
     * about 33,000 people for six hundred months with a works that would pay
     * waiting on one plot, and HT1 (docs/queue/FB11H.md) the ensemble's seed
     * 14 with 4.4 households unplaced at month 456: in both the look found the
     * city past its line and the offer past a tenth of the cash, and bought
     * nothing while the share stayed below the offer. Measured on 0.9.206
     * (docs/queue/FB11-notes.md), Rotterdam's 1900 city from month 900 to
     * 1,300: the ground full and the landlords waiting on it 283 months of
     * 401, 68 of 76 looks held by the share with up to 394k in the treasury,
     * 42,503 people at the end; funded, 4 months waiting and 443,756 people,
     * its debt no more of its output than before.
     */

    /** -Dplaytest.groundFunding=off plays the player as it was until FB11, no ground funded (the run is then the old one to the byte), for a trace to set beside; on when unset. */
    static final boolean GROUND_FUNDING = !"off".equalsIgnoreCase(System.getProperty("playtest.groundFunding", "on").trim());

    /** Whether a sector waits on ground (FB11): last month's plans or landlords' orders refused for want of it, as Game.getLandBlockedSectors() keeps them. */
    static boolean groundDemanded(Game g) {
        return !g.getLandBlockedSectors().isEmpty();
    }

    /**
     * Buys a whole offer the cash share cannot pay while ground is demanded (FB11, see the banner): at most {@code share} of
     * local money out of the cash, the rest borrowed first on the funding page's BUILD_BOND_YEARS bond when canService()
     * carries it. An overdrawn treasury's overdraft is in the gap, as buyWhole()'s Game.landCashGap() counts it: the bond's
     * proceeds would otherwise clear the overdraft and leave the offer unpaid (REV-FB11). "bond" when bought; null, and nothing
     * borrowed, when no sector waits on ground, the land is paid from the vault (buyWhole()'s rule), or the city could not
     * service the debt; null after borrowing only when the bond raised less than asked or the office then refused the offer -
     * the money raised stays in the treasury, as buyWhole() leaves it, counted in groundBondsUnspent.
     */
    static String fundGround(Game g, LandParcel p, double share, String purpose) {
        if (!GROUND_FUNDING || p == null || !groundDemanded(g) || g.isLandPaidFromVault()) return null;
        double local = p.localPrice(g.getForeignAccounts().getRate());
        double fromCash = Math.max(0, Math.min(share, g.getCash()));
        double gap = Math.max(local - fromCash, g.landCashGap(java.util.List.of(p.getId())));
        if (!(gap > 0) || !canService(g, gap)) return null;
        double before = g.getCash();
        g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, g.fundingLot("Term"));
        notePaper(g, purpose + " (the land office's funding page)");   // the trace; nothing else reads it
        if (g.getCash() - before >= gap - FUNDED_SLACK * local && g.canAffordParcel(p) && g.buyLandParcel(p.getId())) return "bond";
        if (g.getCash() != before) {
            groundBondsUnspent++;
            groundBondsUnspentRaised += g.getCash() - before;
        }
        return null;
    }

    /** What a bond may fall short of the gap it was asked for and still fund the offer (FB11): a millionth of the price, the bond auction's rounding, not a part of the cash share. */
    static final double FUNDED_SLACK = 1e-6;

    /**
     * The most of its dry ground a look leaves built on (0.7.58, J1d): the
     * ground in use grown BuildAdvice.HORIZON months by the businesses'
     * growthFactor(), with BuildAdvice.SLACK past it - the build advice's
     * own sizing (0.7.51), applied to the ground. About .95 in a city that
     * is not growing, lower in one that is.
     */
    static double groundAheadUtilisation(Game g) {
        return 1 / (g.getBusinessInvestment().growthFactor(BuildAdvice.HORIZON) * (1 + BuildAdvice.SLACK));
    }

    /**
     * ROOM TO GROW, PRICED FROM THE LINE (0.7.67, batch M3b): the output a
     * look's room-to-grow move is weighed at - none while no more of the
     * dry ground is built on than groundAheadUtilisation(), rising to the
     * whole month's GDP when all of it is, because a city with no ground
     * stops entirely (measured, in an earlier playtest: it ran down to 8,000
     * spare square feet with $106M in the bank and then shed its
     * construction sector from 2,900 capacity to 100 over four months).
     *
     * WHY: the move was priced from .85, gdp x (u - .85) / .15, from before
     * the ground was kept ahead (0.7.58). keepGroundAhead() leaves a look at
     * the line, .92 to .95, where the projection says the ground holds six
     * months' growth with the slack - and there the old price claimed 45 to
     * 67% of the month's output was being lost for want of ground, and beat
     * the power and the roads the city was short of. On 0.7.67's ensemble the
     * move won 670 of 1,036 moves to month 1,200 (0.7.63: 711 of 1,048), 388
     * of them over a throttle costing 10% of output or more. Seed 14 drew it
     * at months 477-490: all six moves bought ground (8 offers, 0.66 km2)
     * while power stood at 73% and the roads at 83%; a 120-month skip later
     * they ran at 54% and 45%, its plants at 23% of nameplate, and its jobs
     * fell from 4,337 to 1,614 (runs/fixM3b-notes.md). One line now says how
     * much ground is enough: the build advice's, which keepGroundAhead()
     * already keeps.
     */
    static double roomToGrow(Game g) {
        LandManager land = g.getLandManager();
        // ...of the ground a building may use since ET2 (LandManager.getUsedShare(): the steep is not room).
        double used = land.getUsedShare();
        double line = groundAheadUtilisation(g);
        if (!(used > line)) return 0;
        return Math.max(1, g.getEconomyManager().getMonthGdp()) * Math.min(1, (used - line) / (1 - line));
    }

    /** Over the run (0.7.67, M3b): offers the room-to-grow move bought. */
    static int roomMovesBought;

    /**
     * GROUND KEPT AHEAD (see advise()): buys the best value for room while
     * more of the dry ground is built on than groundAheadUtilisation(), the
     * offers together costing no more than GROUND_AHEAD_CASH_SHARE of the
     * cash at the look. Stops at the first offer past what is left of that
     * share, and counts the look as stopped short. Made at each of the
     * advisor's looks and, since LP-G1, inside a skip whenever
     * BuildAdvice.HORIZON months have passed since the last
     * (skipWatchingGround()).
     */
    static void keepGroundAhead(Game g) {
        LandManager land = g.getLandManager();
        // ...a look at the ground, whoever makes it: the skip's next is BuildAdvice.HORIZON months from here (LP-G1, skipWatchingGround()).
        groundLooked.put(g, g.getMonth());
        double most = groundAheadUtilisation(g);
        // ...and while ground the city owns lies across the water, the island is linked as the AutoBuilder links it (AL1): the same rule, BuildAdvice.linkFor().
        if (land.getOwnedSqFt() > 0 && land.getUsedShare() > most && land.getLandmasses().anyUnlinked()) linkIslands(g);
        double budget = Math.max(0, g.getCash()) * GROUND_AHEAD_CASH_SHARE;
        boolean traceGround = Boolean.getBoolean("cbs.pw5.traceFixtures") && g.getMonth() >= 700 && g.getMonth() <= 835;
        // ...or inside -Dplaytest.groundTrace's window (LP-G1), to the error stream, which the ensemble does not quiet.
        PrintStream tr = groundTraced(g) ? System.err : out;
        traceGround |= groundTraced(g);
        if (traceGround)
            tr.printf("PW5_GROUND_LOOK month=%d cash=%.9f budget=%.9f used=%.12f threshold=%.12f freeSqFt=%.9f%n",
                    g.getMonth(), g.getCash(), budget, land.getUsedShare(), most, (double) land.getAvailableSqFt());
        int guard = 0;
        while (land.getOwnedSqFt() > 0 && land.getUsedShare() > most
                && guard++ < 60) {
            LandParcel best = g.bestOffer(Game.LandNeed.room());
            // ...and none wholly across the water (ET5): the used share reads the linked ground, so it would not move and the loop would buy on.
            if (best == null || !LandMarket.hasLinkedDry(best)) {
                if (traceGround) tr.printf("PW5_GROUND_NONE month=%d offer=%s%n", g.getMonth(), best == null ? "none" : "unlinked");
                break;
            }
            double local = best.localPrice(g.getForeignAccounts().getRate());
            if (traceGround)
                tr.printf("PW5_GROUND_OFFER month=%d id=%s price=%.9f budget=%.9f sizeSqFt=%.9f%n",
                        g.getMonth(), best.getId(), local, budget, (double) best.getSizeSqFt());
            double cashBefore = g.getCash();
            boolean onBond = false;
            if (local > budget || !g.canAffordParcel(best)) {
                // ...unless a sector waits on ground: then the land office's funding page lends what the share cannot pay (FB11, ER1-F).
                String funded = fundGround(g, best, budget, "ground kept ahead");
                if (funded == null) {
                    if (traceGround) tr.printf("PW5_GROUND_HELD month=%d reason=%s demanded=%b%n", g.getMonth(),
                            local > budget ? "cash-share" : "cannot-afford", groundDemanded(g));
                    groundAheadShort++;
                    break;
                }
                onBond = true;
                groundAheadFunded++;
                groundAheadBorrowed += g.getCash() - cashBefore + local;
            } else if (!g.buyLandParcel(best.getId())) break;
            if (traceGround) tr.printf("PW5_GROUND_BOUGHT month=%d id=%s price=%.9f fromCash=%.9f%n", g.getMonth(), best.getId(), local,
                    cashBefore - g.getCash());
            // ...the share spent by the offer's price as before, or, funded, by the fall in the cash the look began with: a bond's surplus comes back to
            // the share before the next offer borrows again, an overdraft it cleared does not (REV-FB11).
            budget -= onBond ? Math.max(0, cashBefore) - g.getCash() : local;
            groundAheadBought++;
            groundAheadSqFt += best.getSizeSqFt();
            groundAheadUsd += best.getPriceUsd();
        }
    }

    /* =====================================================================
       THE GROUND, WATCHED ACROSS A SKIP (LP-G1, 2026-11-23)

       keepGroundAhead() leaves room for BuildAdvice.HORIZON months of the
       businesses' growth with BuildAdvice.SLACK past it, and until LP-G1 ran
       only at the advisor's looks - which the rhythm puts six to a hundred
       and twenty months apart. Each long skip spent its six months' reserve
       and then held the landlords' orders for land until the next look:
       WHY, measured (docs/queue/PW5-notes.md): the default playtest's seed 0
       looked at its ground at m743 (0.935 built on against its 0.946 line,
       nothing bought) and next at m805; from m760 the housing order said
       "no land - needs 5,570 m², 922 m² free" with no home on site, full
       power, unlimited mortgage capital and builders to spare, and 12.3
       households had nowhere at m807. Native main showed the same hold
       (looks m741 then m804), and the ensemble's seed 9 made no look from
       m500 to m603 and flagged m605. The forecast was not what failed: the
       ground went at about the rate the line allowed for, for ten times as
       long.

       So the look's timing is made to agree with its horizon: inside a skip
       the player looks at its ground (keepGroundAhead(), the whole of it:
       the same line, the same best value, the same GROUND_AHEAD_CASH_SHARE
       of the cash at that look, the same hold when the share cannot pay)
       whenever HORIZON months have passed since its last look at it, and
       at no other time. The skip's length, the advisor's looks and moves,
       and every other rule are as they were. A look the share cannot cover
       still buys nothing and pays nothing, and the next is HORIZON months on.

       WHO WATCHES. The player: main()'s loop, earthCity()'s and the
       ensemble's controller (in tools/ensemble), the runs that judge the
       city. Not probePlay(), nor the rhythms AuctionCheck, AutoBuildCheck,
       HomeRailCheck and SectorStatementCheck copy by hand: those build the
       towns their harnesses wrote premises on, and a town no longer held for
       land is another town - measured, KeptCheck's town at m605 grew from
       2,518 people to 21,945, its Bank Overview took a new sentence in
       the month and its 2 GB heap ran out at section 63, none of it ground.
       Held for land, the player's city grew slowly; watched, it grows as
       fast as the rest of the model lets it: the default seed 0 ends at
       5.7 million people where it ended at 1.3 million, in about twice the
       time (docs/queue/LP-G1-notes.md).
       ===================================================================== */

    /** -Dplaytest.groundWatch=off plays the skip as it was until LP-G1, no look inside it, for a trace to set beside (the run is then the old one to the byte); on when unset. */
    static final boolean GROUND_WATCH = !"off".equalsIgnoreCase(System.getProperty("playtest.groundWatch", "on").trim());

    /** The month each city's ground was last looked at (keepGroundAhead()), by the city: weakly held, so a harness's cities are let go. */
    private static final java.util.Map<Game, Integer> groundLooked =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /** Over the run (LP-G1): the ground looks made inside a skip, and the most months a skip let the ground go without one. */
    static int groundLooksInSkips, longestGroundGap;

    /** Whether the city's ground is due a look: never looked at, last looked at in a month after this one, or BuildAdvice.HORIZON months or more ago. */
    static boolean groundLookDue(Game g) {
        Integer last = groundLooked.get(g);
        return last == null || g.getMonth() < last || g.getMonth() - last >= BuildAdvice.HORIZON;
    }

    /** The months since the city's ground was last looked at, 0 when it never was (or was in a later month). */
    static int monthsSinceGroundLook(Game g) {
        Integer last = groundLooked.get(g);
        return last == null || g.getMonth() < last ? 0 : g.getMonth() - last;
    }

    /**
     * The skip, its ground watched (see the banner): `months` months run one at a time through `month` (the caller's own
     * month: runPlayer(), earthCity()'s, the ensemble's), a ground look before any month it falls due.
     */
    static void skipWatchingGround(Game g, int months, Runnable month) {
        for (int i = 0; i < months; i++) {
            if (GROUND_WATCH && groundLookDue(g)) {
                groundLooksInSkips++;
                if (groundTraced(g)) System.err.printf("LPG1_SKIP_LOOK month=%d since=%d%n", g.getMonth(), monthsSinceGroundLook(g));
                keepGroundAhead(g);
            }
            month.run();
            longestGroundGap = Math.max(longestGroundGap, monthsSinceGroundLook(g));
        }
    }

    /** -Dplaytest.groundTrace=FROM-TO (LP-G1): the months whose ground looks and landlords are traced, to the error stream; unset, none and the run as it was. */
    static final int[] GROUND_TRACE = groundTraceWindow(System.getProperty("playtest.groundTrace"));

    static int[] groundTraceWindow(String s) {
        if (s == null) return null;
        String[] two = s.trim().split("-");
        return two.length == 2 ? new int[] {Integer.parseInt(two[0].trim()), Integer.parseInt(two[1].trim())} : null;
    }

    static boolean groundTraced(Game g) {
        return GROUND_TRACE != null && g.getMonth() >= GROUND_TRACE[0] && g.getMonth() <= GROUND_TRACE[1];
    }

    /** The trace's month (run()): the households nowhere, the homes standing and on site, the ground against the line, the months since a look, and the landlords' order. */
    static void traceGroundMonth(Game g) {
        if (!groundTraced(g)) return;
        LandManager land = g.getLandManager();
        System.err.printf("LPG1_MONTH month=%d unplaced=%.9f homes=%d onSite=%.0f used=%.12f line=%.12f freeSqFt=%.0f since=%d heldForLand=%b cash=%.3f order=%s%n",
                g.getMonth(), g.getFamilies().getStillUnplaced(), g.getBuildingManager().getTotalHomes(),
                (double) g.getBuildingManager().getHousingInventory().pipelineHomes(), land.getUsedShare(),
                groundAheadUtilisation(g), (double) land.getAvailableSqFt(), monthsSinceGroundLook(g),
                g.getLandBlockedSectors().contains(Sectors.REAL_ESTATE), g.getCash(), g.getLastInvestment(Sectors.REAL_ESTATE));
    }

    /** Over the run (AL1): the bridges and the sea terminals the test player ordered to link an island, and the links it could not order (none can be made, or an order was refused). */
    static int islandBridges, islandPorts, islandLinksHeld;

    /**
     * THE ISLAND LINK (AL1, 2026-11-09): the test player links an island as the AutoBuilder does, by the same rule -
     * BuildAdvice.linkFor() - when its own measure of the ground running low says so (keepGroundAhead()). Each order goes
     * through build(), which buys linked ground and borrows on NEEDS_FUNDING as the player's other orders do: a bridge
     * toward the island (Game.chooseBridgeLandmass()), a terminal on the island's own shore (Game.choosePortLandmass(),
     * no linked ground bought for it: it stands on the island's room), a terminal on linked ground by the rule. A link
     * none can be made of, or an order refused, is counted held and tried again at the next look. Nothing is printed
     * unless a link was ordered or held (the default playtest's trace is a generated world's: one landmass, no link).
     */
    static void linkIslands(Game g) {
        BuildAdvice.Link l = BuildAdvice.linkFor(g);
        if (l == null) return;
        if (l.kind() == BuildAdvice.LinkKind.NONE) {
            islandLinksHeld++;
            return;
        }
        for (BuildAdvice.LinkOrder o : l.orders()) {
            BuildingsTemplate t = o.template();
            boolean ordered;
            if (l.kind() == BuildAdvice.LinkKind.BRIDGE) {
                g.chooseBridgeLandmass(t, l.landmass());
                ordered = build(g, t.getName(), 1);
                if (ordered) islandBridges++;
            } else if (o.asked() == Landmasses.RULE) {
                ordered = build(g, t.getName(), 1);
                if (ordered) islandPorts++;
            } else {
                g.choosePortLandmass(t, o.asked());
                ordered = build(g, t.getName(), 1, false);
                if (ordered) islandPorts++;
            }
            if (!ordered) {
                islandLinksHeld++;
                return;
            }
        }
    }

    /**
     * Whether the city has a coast for a desalination plant: it owns sea and the model would stand a plant on it (ET5). On a city of one
     * landmass Game.hasCoastFor() is the owned-sea test alone, as ever; on a city with ground off home a plant wants shore on a linked
     * landmass, and sea beside an island no port links is a plant refused NO_COAST every month, with no coast ever bought.
     */
    static boolean desalinationHasCoast(Game g) {
        return g.getLandManager().getSeaKm2() > 0 && g.hasCoastFor(template(g, "Desalination Plant"), 1);
    }

    /**
     * WATER, AND WHERE IT COMES FROM (0.7.59, batch J2; spec-land 3, J2's
     * playtest rule). A Water Treatment Plant treats no more than the city's
     * lakes and river yield (UtilitiesHandler, THE FRESH WATER LIMIT), so a
     * shortage is met with a water plant only while one more would deliver:
     * while the fresh water left under the limit, after the plants standing
     * and on site, covers what is short or a whole plant, and then no more
     * plants than that water feeds. When it does not - the limit binds -
     * the player builds desalination if the city owns sea; otherwise buys
     * the offer with the most lake or river a dollar
     * (LandMarket.bestFresh()); and with no fresh water on offer, the
     * cheapest offer with sea (Game.bestOffer(LandNeed.coast())), the
     * desalination plant following at a later move. Each priced, as the
     * plant always was, at the output the shortage is costing.
     */
    static void addWater(java.util.List<Move> moves, Game g, double lost) {
        if (lost <= 0) return;
        UtilitiesHandler u = g.getServicesManager().getUtilitiesHandler();
        BuildingsTemplate plant = template(g, "Water Treatment Plant");
        if (plant == null) return;
        double fill = u.getAverageUtilityFill();
        double onSite = 0;
        for (BuildingsStacks s : g.getBuildingManager().getStacksUnderConstruction()) {
            if (s.getBuilding().isFreshWater()) onSite += s.getUnderConstruction() * s.getBuilding().getProduction1();
        }
        double headroom = Math.max(0, u.getFreshCap() - (u.getFreshNameplate() + onSite) * fill);
        double shortage = Math.max(0, u.getWaterConsumption() - u.getWaterProduction());
        double onePlant = plant.getProduction1() * fill;
        if (headroom >= Math.min(shortage, onePlant)) {
            // No more plants than the fresh water left feeds, the last of them in part.
            int fed = (int) Math.max(1, Math.min(25, Math.ceil(headroom / Math.max(1, onePlant))));
            double gap = lost / Math.max(1, g.getEconomyManager().getMonthGdp());
            addThrottle(moves, g, "Water Treatment Plant", "water plant", lost, Math.min(gap, (fed - .5) / 25.0));
            return;
        }
        LandManager land = g.getLandManager();
        if (desalinationHasCoast(g)) {
            addThrottle(moves, g, "Desalination Plant", "desalination", lost);
            return;
        }
        LandParcel lake = land.getMarket().bestFresh();
        LandParcel buy = lake != null ? lake : g.bestOffer(Game.LandNeed.coast());
        // ...never one wholly across the water (ET5): its sea is no shore on a landmass a port links, and its lake no water a plant at home can draw.
        if (buy == null || !LandMarket.hasLinkedDry(buy)) return;
        waterLandOffered++;
        moves.add(new Move(lake != null ? "bought fresh water" : "bought a coast",
                lost * (1 - moves.size() * 1e-6), () -> {
                    if (!g.buyLandParcel(buy.getId())) return false;
                    if (lake != null) freshBought++; else coastsBought++;
                    return true;
                }));
    }

    /** Over the run: offers bought for their lakes and river past the fresh water limit, offers bought for a coast, and the moves that offered either (0.7.59). */
    static int freshBought, coastsBought, waterLandOffered;

    /**
     * THE CITY MAP, WATCHED (0.7.60, batch J3): the run asks for its city's
     * map at the founding, so every month keeps it up (Game.reconcileMap())
     * and every save writes its sidecar - nothing in the model reads it, so
     * the traces are the proof. The months it was kept, the months its
     * districts did not sum to the buildings (a finding), and the reloads
     * that read it back the same.
     */
    static int mapMonths, mapMismatches, mapReloads, mapReloadsSame;
    /** Actual played-city months whose saved sidecars were accepted directly, including every source journal (DM2). */
    static final List<Integer> mapSidecarMonths = new ArrayList<>();

    /*
     * ===== THE LAYOUT, WATCHED (batch CL3, 2026-10-21) =====
     *
     * The city map's plan of every district, month after month through four windows
     * of LAYOUT_WINDOW months (after TARGET_MONTHS / 4, / 2, 3 / 4 and the last
     * LAYOUT_WINDOW; only those that fit in the run), each district planned through
     * the map's own chain (planned(), planJobs(), adopt(), then packed()) and
     * snapshotted: its boxes as sorted {type, x, y} longs, the ones packed at the
     * edge left out, and their count by type. What it counts on the playtest's real
     * city, in three parts:
     *
     *  - THE MOVES. A box that stood on a street one month and is gone the next
     *    while its type did not fall in that district moved: per district and
     *    type, moved += max(0, boxes of the type gone - max(0, its count before -
     *    its count now)). A district whose carry in changed between the two months
     *    (carriedLog(d), pair by pair, since PT1-M4; carried(d)[0] counts it by type
     *    and missed a log rewritten in its middle that nets to the same counts) is
     *    the spill's, which a departure in the district before can move: counted
     *    apart. A box that left because a run laid in that month lies across it, or
     *    beside a highway laid in it (its verge), moved off the run (MF1, batch
     *    BUILDINGS MOVE OFF A RUN; Jerus, 2026-10-23: "Buildings move off"): counted
     *    apart too, and no move. One a mine's or a well's ground born in that month
     *    crosses moved off that ground (DM2's law, MapCheck 2h-c; DM5): counted apart
     *    again, and flagged "a building a mine moved is in its way again" where its
     *    kind has new boxes on a resource's field in the district that no arrival and
     *    no run explains - DM5's law, that what a mine moves is never built on a field
     *    again, where the next ring would move it. Any other move is flagged "a
     *    building on the map moved".
     *  - THE RING. At the last window's last month, flagged "industry stands in a ring
     *    beyond the homes" when more than LAYOUT_RING_INDUSTRY_SHARE of industry's boxes
     *    stand beyond the homes' edge, the LAYOUT_RING_HOMES_EDGE percentile of the
     *    homes' band's distances from the founding site; and "industry stands in a rim
     *    around the homes" when less than LAYOUT_RING_INDUSTRY_FLOOR of them stand
     *    nearer than the homes' middle, their LAYOUT_RING_HOMES_MIDDLE percentile
     *    (Jerus, 2026-10-20: "residential in middle then industrial in the outer rim,
     *    always"; the rim inside the city's extent, REV-NRG1). Each
     *    use's mean distance, the spread and the ring every LAYOUT_RING_EVERY months
     *    are printed, read and not flagged. Every box the map draws counts: each
     *    plan's, and since CL7 its band's packing at the city's edge, which the watch
     *    had never read (seed 0's m4005: 104,580 houses at the rim, 30% of the drawn
     *    city). WHY (NRG1, 2026-12-09): until NRG1 the flag was industry's mean
     *    farther than the homes', which is not reality's law: a modern metro's industry
     *    stands at or beyond its housing's mean distance, in sectors among it
     *    (docs/queue/NRG1-notes.md). That test was a near tie whose sign followed the
     *    path: red on 0.9.306's night (industry 56.52 km against the homes' 54.80, 16.1%
     *    of industry beyond the edge) and green on 0.9.307's.
     *  - THE OLDEST WORKS. The industry boxes of the first window's first month that
     *    has any (the playtest's city has none at m1001), and how many stand where
     *    they stood at the last window's last month; flagged "an old works moved"
     *    where a district holds no fewer of a type than it did and fewer of its old
     *    boxes stand - not counting the old works a run laid since lies across or
     *    beside, which moved off it (MF1: counted apart), nor the oldest its own count
     *    kept that its plan had sent on to the next district (THE WORKS SENT ON, RN1-H-M).
     *
     * WHY: CL3 promises that a building stays where it was put and that the uses no
     * longer ring, and a promise of that kind is the finding only when it is counted
     * on a real city; the playtest's is the one the batch measures on. A window's
     * first month is the month after its start, so the last window ends on the
     * run's last month. It is armed by main() once the run has its map (layoutOn):
     * the ensemble and the harnesses that borrow run() never ask the map for
     * anything and never come here. Nothing in the model reads the map and nothing
     * here writes a trace, so the eight CSVs are the proof it changed nothing.
     */
    static boolean layoutOn;
    /** How many months a window of the layout's watch is. */
    static final int LAYOUT_WINDOW = 13;
    /** The months each window follows: TARGET_MONTHS / 4, / 2, 3 / 4 and TARGET_MONTHS - LAYOUT_WINDOW, those that fit in the run and clear the window before. */
    static final int[] LAYOUT_STARTS = layoutStarts(TARGET_MONTHS);

    static int[] layoutStarts(int target) {
        int[] want = { target / 4, target / 2, target * 3 / 4, target - LAYOUT_WINDOW };
        List<Integer> kept = new ArrayList<>();
        int end = 0;
        for (int s : want) {
            if (s < 1 || s + LAYOUT_WINDOW > target || s < end) continue;
            kept.add(s);
            end = s + LAYOUT_WINDOW;
        }
        return kept.stream().mapToInt(Integer::intValue).toArray();
    }

    /** One district in one month: its boxes {type << 40 | x << 20 | y} sorted and each one's size (dims: w - 1 << 5 | h - 1, MF1), its count of boxes by type, what was carried in to it by type (null for none) and as the {month, code} pairs it came in (carryLog, null for none), and the model's own count by type (a finding's detail, not the test). */
    static final class LayoutSnap {
        long[] boxes;
        int[] dims;
        int[] byType;
        int[] carryIn;
        int[] carryLog;
        int[] counted;
    }

    /** The month before's snapshot of every district, by layoutKey(), and its month (the window's first month has none). */
    static Map<Long, LayoutSnap> layoutPrev;
    static int layoutPrevMonth;
    /** Over the run: months planned, month pairs compared, boxes compared, boxes that moved outside the spill's districts and inside them, and the nanoseconds the windows took. */
    static int layoutMonths, layoutPairs;
    static long layoutBoxes, layoutMoved, layoutMovedInSpill, layoutNanos;
    /** ...and the boxes that left a district in a month pair because a run laid in that month lies across them or beside them (MF1): moved off it, counted apart and not flagged. */
    static long layoutMovedOffRun;
    /** ...and those a mine's or a well's ground born in that month crosses (DM5): moved off it, counted apart and not flagged; those of them found built on a resource's field again are, and their count. */
    static long layoutMovedOffMine, layoutBackOnField;
    /** The spill's moves by the month they were found in (the month pair ending there): how many pairs had any, and when. */
    static final java.util.TreeMap<Integer, Long> layoutSpillByMonth = new java.util.TreeMap<>();
    /** The first window's first month: its month, each district's industry boxes (sorted keys) and its count of boxes by type. */
    static int layoutOldMonth;
    /** ...each district's industry boxes, by its key... */
    static final Map<Long, long[]> layoutOldBoxes = new java.util.HashMap<>();
    /** ...and each of those boxes' size (LayoutSnap.dims), in the same order. */
    static final Map<Long, int[]> layoutOldDims = new java.util.HashMap<>();
    /** ...and each district's count of boxes by type. */
    static final Map<Long, int[]> layoutOldCounts = new java.util.HashMap<>();
    /** ...and each district's model count of every type (District.count()) then and the lowest it has been in any month since: a finding's detail (an old works that left in a dip of its type's count did not move), not the test. */
    static final Map<Long, int[][]> layoutOldModel = new java.util.HashMap<>();
    /** The ring at the last window's last month and its month: {homes km, homes boxes, industry km, industry boxes, outer km, outer boxes}, every box the map draws (its plans' and, since CL7, its packing at the city's edge); null until then. */
    static double[] layoutRing;
    /** The same of the plans' boxes alone, the packing at the city's edge left out: the watch's count until CL7, for the report. */
    static double[] layoutRingPlans;
    /** Every drawn box's km at the ring's month, sorted: {the homes' band, industry} (NRG1); null until then. */
    static double[][] layoutSpread;
    /** The boxes the map's packing drew at the ring's month (CityMap.packedCounts(), less those with no ground): what the ring's packed boxes are held against in the report. */
    static long layoutPackedDrawn;
    static int layoutRingMonth;
    /** The old works at the last window's last month: how many there were, how many stand where they stood, and the same for the types whose count held. */
    static long layoutOldN, layoutOldStand, layoutOldHeldN, layoutOldHeldStand;
    /** ...and how many of them are not where they stood because a run laid after the oldest works were kept lies across them or beside them: moved off it (MF1), counted apart and not flagged. */
    static long layoutOldMovedOff;
    /** The districts a spill reached when the oldest works were kept (a carry in), and the old works in a district a spill reached then or at the end, counted apart: a district joining the map's order ahead of them hands the chain's carry on afresh, and what was carried in comes before them by month. */
    static final java.util.Set<Long> layoutOldSpill = new java.util.HashSet<>();
    static long layoutOldSpillN, layoutOldSpillStand;
    /**
     * THE WORKS SENT ON (RN1-H-M, 2026-11-20). Each district's own live instances of each industry type it drew a box of when the oldest
     * works were kept, by the month each came in (its log read as CL3 reads it, a departure taking the newest), and of those the ones its
     * plan had sent on to the next district (the arrival pairs of its carry out still live, CityMap.carriedOnLog()) - by district key, then
     * type id; a type it drew no box of is null.
     * WHY: the watch protected the district's own count's lowest since of its boxes, as if its boxes then were its oldest instances. On the
     * playtest's founding district they were not: its first Industrial Bakery (m43) found no estate cell and was sent on at its arrival,
     * the second (m365) stood, and when the count fell 4 to 1 at m906-908 CL3's rule took the newest three, the m365 one among them, and kept
     * the m43 one - still where it was sent. A departure, no box moved; the watch called it "an old works moved". Of the oldest the count
     * kept, those sent on are not the district's to stand: kept = min(had, the count then, its lowest since - the sent on among the oldest).
     */
    static final Map<Long, int[][]> layoutOldLive = new java.util.HashMap<>(), layoutOldSent = new java.util.HashMap<>();
    /** ...and how many of the old works the counts kept were instances sent on, over the districts the watch judged (not those a spill reached): the term at work, counted. */
    static long layoutOldSentOn;
    /** Whether the watch counts the works sent on (true in play): a harness sets it false to judge a city by the law as it stood before RN1-H-M. */
    static boolean layoutCountsSentOn = true;

    /** The old works' state forgotten, so a harness can keep and judge a city of its own: what layoutKeepOldWorks() keeps and layoutFinish() counts, and the finding it may have flagged. */
    static void layoutOldForget() {
        layoutOldMonth = 0;
        layoutOldBoxes.clear();
        layoutOldDims.clear();
        layoutOldCounts.clear();
        layoutOldModel.clear();
        layoutOldSpill.clear();
        layoutOldLive.clear();
        layoutOldSent.clear();
        layoutOldN = layoutOldStand = layoutOldHeldN = layoutOldHeldStand = layoutOldMovedOff = layoutOldSpillN = layoutOldSpillStand = layoutOldSentOn = 0;
        findings.remove("an old works moved");
    }

    /** District d's own live instances of type t, by the month each came in (ascending): its log read as CL3 reads it, each departure taking the newest. */
    static int[] layoutLiveMonths(CityMap.District d, int t) {
        int[] stack = new int[8];
        int n = 0;
        for (int r = 0; r < d.logN; r++) {
            if (d.logType[r] != t) continue;
            int ch = d.logChange[r];
            if (ch < 0) {
                n = Math.max(0, n + ch);
                continue;
            }
            if (n + ch > stack.length) stack = java.util.Arrays.copyOf(stack, Math.max(2 * stack.length, n + ch));
            for (int j = 0; j < ch; j++) stack[n++] = d.logMonth[r];
        }
        return java.util.Arrays.copyOf(stack, n);
    }

    /** The months the instances of type t a carry's {month, code} pairs bring came in that have not left again (a pair ~k takes the k-th pair's back), ascending. */
    static int[] layoutSentMonths(int[] pairs, int t) {
        if (pairs == null) return new int[0];
        int n = pairs.length / 2;
        boolean[] gone = new boolean[n];
        for (int k = 0; k < n; k++) {
            int code = pairs[2 * k + 1];
            if (code < 0 && ~code < k) gone[~code] = true;
        }
        int[] out = new int[n];
        int c = 0;
        for (int k = 0; k < n; k++) if (pairs[2 * k + 1] == t && !gone[k]) out[c++] = pairs[2 * k];
        out = java.util.Arrays.copyOf(out, c);
        java.util.Arrays.sort(out);
        return out;
    }

    /**
     * Of the `low` oldest of a district's own live instances of a type (live: the months they came in, ascending), how many its plan had sent on
     * (sent: their months, ascending). Where a month holds both, the drawn ones are counted first among the oldest, so only those sent on that
     * the oldest must take are counted: ties go to the drawn wherever the months allow, and the watch is never slacker than the instances say.
     */
    static int layoutSentAmongOldest(int[] live, int[] sent, int low) {
        if (live == null || sent == null || sent.length == 0 || low <= 0) return 0;
        int s = 0, left = low, i = 0, j = 0;
        while (left > 0 && i < live.length) {
            int month = live[i], cl = 0, cs = 0;
            while (i < live.length && live[i] == month) { cl++; i++; }
            while (j < sent.length && sent[j] < month) j++;
            while (j < sent.length && sent[j] == month) { cs++; j++; }
            int take = Math.min(left, cl);
            s += Math.max(0, take - (cl - Math.min(cs, cl)));
            left -= take;
        }
        return s;
    }

    /** Whether a carry in, counted by type, holds anything. */
    static boolean layoutCarries(int[] carryIn) {
        if (carryIn == null) return false;
        for (int c : carryIn) if (c > 0) return true;
        return false;
    }

    /** Which window a month falls in (its index in LAYOUT_STARTS), -1 for none. */
    static int layoutWindowOf(int month) {
        for (int w = 0; w < LAYOUT_STARTS.length; w++) {
            if (month > LAYOUT_STARTS[w] && month <= LAYOUT_STARTS[w] + LAYOUT_WINDOW) return w;
        }
        return -1;
    }

    /** A district's place in a map, the same in every month: its column and row from the founding site's. */
    static long layoutKey(CityMap.District d) {
        return ((long) d.dx << 32) | (d.dy & 0xFFFFFFFFL);
    }

    /** What the playtest's month asks of the watch, after the month ran: nothing outside a window, else the month planned, compared with the month before, and the first and last months' counts. */
    static void layoutMonth(Game g) {
        int month = g.getMonth();
        int w = layoutWindowOf(month);
        long t0 = System.nanoTime();
        try {
            CityMap m = g.getCityMap();
            if (layoutOldMonth != 0) layoutTrackLow(m);
            if (month % LAYOUT_RING_EVERY == 0) {
                layoutSnapshot(m);   // every district planned, as at a window's month
                layoutRingsAt.add(layoutRingPhrase(m, month));
            }
            if (w < 0) {
                layoutPrev = null;
                return;
            }
            Map<Long, LayoutSnap> now = layoutSnapshot(m);
            layoutMonths++;
            if (layoutPrev != null && layoutPrevMonth == month - 1) layoutCompare(g, m, month, layoutPrev, now);
            layoutPrev = now;
            layoutPrevMonth = month;
            if (month == LAYOUT_STARTS[w] + 1) layoutBandsAt.add(layoutBandsOf(m, month, now));
            if (layoutOldMonth == 0 && w < LAYOUT_STARTS.length - 1 && month == LAYOUT_STARTS[w] + 1) layoutKeepOldWorks(m, month, now);
            if (w == LAYOUT_STARTS.length - 1 && month == LAYOUT_STARTS[w] + LAYOUT_WINDOW) layoutFinish(g, m, month, now);
        } catch (RuntimeException e) {
            flag(month, "the layout watch threw", e.toString());
            layoutOn = false;
        } finally {
            layoutNanos += System.nanoTime() - t0;
        }
    }

    /**
     * Every district planned through the map's own chain, each one's boxes decoded (CL3Probe's way: tile k, x = b & 31,
     * y = (b >> 5) & 31, type = b >>> BOX_TYPE_SHIFT), the packed ones left out. A district is read as soon as a job
     * leaves its plan current, so none is planned again only to be read.
     * WHY: the map keeps the last PLANS_KEPT districts drawn; read after the whole city was planned, every district
     * before them was planned a second time to be read, with the month before's snapshot and most of this one's held,
     * and at the dry run's m2389 (RES3, 188 districts, 10.8 million people) one of those plans ran the 2 GB heap out in
     * DistrictPlan's overflow log. Read when current, a plan is the one the city draws: nothing the model reads moves
     * while the snapshot is made. What no job left current (an edge district whose band's packing came after its plan
     * had left the cache) is read last, through drawnOf(), as before.
     */
    static Map<Long, LayoutSnap> layoutSnapshot(CityMap m) {
        List<CityMap.District> ds = new ArrayList<>(m.districts());
        int nt = m.types().length;
        Map<Long, LayoutSnap> out = new java.util.HashMap<>();
        java.util.Set<CityMap.District> unread = new java.util.LinkedHashSet<>(ds);
        for (CityMap.District d : ds) {
            if (!unread.contains(d)) continue;
            if (!m.planned(d)) {
                for (CityMap.Job j : m.planJobs(d)) {
                    j.run();
                    m.adopt(j);
                    layoutReadCurrent(m, unread, nt, out);
                }
            }
            layoutReadCurrent(m, unread, nt, out);
        }
        m.packed();
        for (CityMap.District d : unread) layoutRead(m, d, nt, out);
        return out;
    }

    /** Reads every district not yet read whose plan is current, while the map still has it drawn. */
    private static void layoutReadCurrent(CityMap m, java.util.Set<CityMap.District> unread, int nt, Map<Long, LayoutSnap> out) {
        for (java.util.Iterator<CityMap.District> it = unread.iterator(); it.hasNext(); ) {
            CityMap.District d = it.next();
            if (!m.planned(d)) continue;
            layoutRead(m, d, nt, out);
            it.remove();
        }
    }

    /** One district's snapshot, by layoutKey(): its plan as drawnOf() gives it (planned here if it is not current). */
    private static void layoutRead(CityMap m, CityMap.District d, int nt, Map<Long, LayoutSnap> out) {
        CityMap.Drawn dr = m.drawnOf(d);
        if (dr == null) return;
        int total = 0;
        for (int[] bx : dr.boxes) if (bx != null) total += bx.length;
        long[] keys = new long[total];
        int n = 0;
        LayoutSnap s = new LayoutSnap();
        s.byType = new int[nt];
        for (int k = 0; k < CityMap.TILES; k++) {
            int[] bx = dr.boxes[k];
            if (bx == null) continue;
            long tx = (long) (k % CityMap.TILES_A_SIDE) * World.TILE, ty = (long) (k / CityMap.TILES_A_SIDE) * World.TILE;
            for (int b : bx) {
                if ((b & CityMap.PACKED_BIT) != 0) continue;
                int type = b >>> CityMap.BOX_TYPE_SHIFT;
                keys[n++] = ((((long) type << 40) | ((tx + (b & 31)) << 20) | (ty + ((b >> 5) & 31))) << 10) | (((b >> 10) & 31) << 5) | ((b >> 15) & 31);
                if (type < nt) s.byType[type]++;
            }
        }
        java.util.Arrays.sort(keys, 0, n);
        s.boxes = new long[n];
        s.dims = new int[n];
        for (int i = 0; i < n; i++) {
            s.boxes[i] = keys[i] >> 10;
            s.dims[i] = (int) (keys[i] & 1023);
        }
        s.carryIn = m.carried(d)[0];
        s.carryLog = m.carriedLog(d);
        s.counted = new int[nt];
        for (int t = 0; t < nt; t++) s.counted[t] = d.count(t);
        out.put(layoutKey(d), s);
    }

    /**
     * Whether two carries in leave a district the same history (none is an empty list): the same {month, code} pairs in the same
     * order, or the one the other with pairs appended - CL3's promise is that an arrival appended moves no box already drawn, so a
     * move beside an append is a move. Only a rewrite inside the pairs the two have in common is a different history, whose moves
     * are the spill's. Not the counts by type, as this was before PT1-M4: the squaring of an upstream log with its plan's counts
     * changes it in its middle (DistrictPlan, OVERFLOW LOG), and a re-deal of the works on their sites (a Large Open-Pit Mine opening
     * at m3991 took 12 Iron Mines from district (2,0) to (1,0)) puts back 12 arrivals at the months they came in and takes them away
     * at the deal's: the counts by type are as they were, the log is not, and a district after it replays a different history.
     */
    static boolean layoutSameCarry(int[] a, int[] b) {
        int na = a == null ? 0 : a.length, nb = b == null ? 0 : b.length;
        int common = Math.min(na, nb);
        for (int i = 0; i < common; i++) if (a[i] != b[i]) return false;
        return true;
    }

    /** A building type's words for a finding: its name by id, else its id. */
    static String layoutName(Game g, int type) {
        String name = g == null ? null : nameOf(g, type);
        return name == null ? "type " + type : name;
    }

    /**
     * Two months' snapshots compared district by district (the districts in both): the moves, as the section above counts them. A box that
     * left because a run laid in the month lies across it or beside it (a highway's verge) moved off it (MF1): counted apart, not a move. A
     * box a mine's ground born in the month crosses too (DM5), and none of them may be built on a field again (layoutBackOnField()).
     * A box a mine moved that the plan sent on is in both, the boxes gone and the type's fall in count: only the part of the mine's
     * the fall cannot hold is taken away a second time, the fall's share no more than the district's own pairs sent on that month
     * of the type (CityMap.carriedOnLog()), else each box sent on hid a box of its type that moved (REV-DM5).
     */
    static void layoutCompare(Game g, CityMap m, int month, Map<Long, LayoutSnap> before, Map<Long, LayoutSnap> now) {
        layoutPairs++;
        for (Map.Entry<Long, LayoutSnap> e : now.entrySet()) {
            LayoutSnap a = before.get(e.getKey()), b = e.getValue();
            if (a == null) continue;
            long key = e.getKey();
            layoutBoxes += a.boxes.length;
            // The boxes of each type in the month before that are not in this one: both lists are sorted, so one walk.
            int[] gone = new int[Math.max(a.byType.length, b.byType.length)];
            int[] goneAt = new int[8];
            int ng = 0, i = 0, j = 0;
            while (i < a.boxes.length) {
                if (j >= b.boxes.length || a.boxes[i] < b.boxes[j]) {
                    gone[(int) (a.boxes[i] >>> 40)]++;
                    if (ng == goneAt.length) goneAt = java.util.Arrays.copyOf(goneAt, 2 * ng);
                    goneAt[ng++] = i;
                    i++;
                } else if (a.boxes[i] == b.boxes[j]) {
                    i++;
                    j++;
                } else {
                    j++;
                }
            }
            // ...those among them a run laid this month lies across or beside moved off it, by type.
            int[] off = null, offMine = null, sentOn = null;
            if (ng > 0) {
                CityMap.District d = m.district((int) (key >> 32), (int) key);
                boolean[] marks = layoutRunMarks(m, d, month, month), mine = layoutMineMarks(m, d, month, month);
                for (int q = 0; q < ng && (marks != null || mine != null); q++) {
                    long box = a.boxes[goneAt[q]];
                    if (marks != null && layoutBoxHit(marks, box, a.dims[goneAt[q]])) {
                        if (off == null) off = new int[gone.length];
                        off[(int) (box >>> 40)]++;
                    } else if (mine != null && layoutBoxHit(mine, box, a.dims[goneAt[q]])) {
                        if (offMine == null) offMine = new int[gone.length];
                        offMine[(int) (box >>> 40)]++;
                    }
                }
                if (offMine != null && layoutSameCarry(a.carryLog, b.carryLog)) layoutBackOnField(g, m, d, month, a, b, off, offMine);
                if (offMine != null) sentOn = layoutSentOn(m, d, month, gone.length);
            }
            int moved = 0;
            StringBuilder which = new StringBuilder();
            for (int t = 0; t < gone.length; t++) {
                if (gone[t] == 0) continue;
                int fell = Math.max(0, (t < a.byType.length ? a.byType[t] : 0) - (t < b.byType.length ? b.byType[t] : 0));
                int offRun = off == null ? 0 : off[t], offPit = offMine == null ? 0 : offMine[t];
                layoutMovedOffRun += offRun;
                layoutMovedOffMine += offPit;
                int pitSent = Math.min(offPit, Math.min(fell, sentOn == null ? 0 : sentOn[t]));
                int mv = Math.max(0, gone[t] - fell - offRun - (offPit - pitSent));
                if (mv == 0) continue;
                moved += mv;
                if (which.length() < 200) which.append(which.length() > 0 ? ", " : "").append(mv).append(" x ").append(layoutName(g, t))
                        .append(" (drawn ").append(t < a.byType.length ? a.byType[t] : 0).append("->").append(t < b.byType.length ? b.byType[t] : 0)
                        .append(", counted ").append(a.counted[t]).append("->").append(b.counted[t]).append(')');
            }
            if (moved == 0) continue;
            if (layoutSameCarry(a.carryLog, b.carryLog)) {
                layoutMoved += moved;
                flag(month, "a building on the map moved", String.format("district (%d,%d), m%d to m%d: %d of its %d boxes moved: %s",
                        (int) (key >> 32), (int) key, month - 1, month, moved, a.boxes.length, which), moved);
            } else {
                layoutMovedInSpill += moved;
                layoutSpillByMonth.merge(month, (long) moved, Long::sum);
            }
        }
    }

    /** The buildings district d sent on to the next in the month, by type: its carry out's arrival pairs of that month (a departure's code is ~pair). */
    static int[] layoutSentOn(CityMap m, CityMap.District d, int month, int nt) {
        int[] o = m.carriedOnLog(d), by = new int[nt];
        for (int q = 0; o != null && q + 1 < o.length; q += 2) if (o[q] == month && o[q + 1] >= 0 && o[q + 1] < nt) by[o[q + 1]]++;
        return by;
    }

    /**
     * The plots the runs laid in the months low to high put a run on or, for a highway, beside it (the plots a building moves off,
     * MF1: DistrictPlan's BUILDINGS MOVE OFF A RUN), a flag a plot of district d's frame; null for none. Read from the records of
     * the district's plan input as the map holds it now (frame coordinates are the boxes' keys').
     */
    static boolean[] layoutRunMarks(CityMap m, CityMap.District d, int low, int high) {
        DistrictPlan.Input in = m.planInputHere(d);
        int f = DistrictPlan.FRAME;
        boolean[] marks = null;
        for (int q = 0, n = in.fixedLog == null || in.fixedLogMonth == null ? 0 : Math.min(in.fixedLog.length, in.fixedLogMonth.length); q < n; q++) {
            int month = in.fixedLogMonth[q], p = in.fixedLog[q] >>> 8, after = in.fixedLog[q] & 15;
            if (month < low || month > high || after == 0) continue;
            if (marks == null) marks = new boolean[f * f];
            int ring = after == DistrictPlan.FIXED_HIGHWAY ? 1 : 0, x = p % f, y = p / f;
            for (int yy = Math.max(0, y - ring); yy <= Math.min(f - 1, y + ring); yy++) for (int xx = Math.max(0, x - ring); xx <= Math.min(f - 1, x + ring); xx++) marks[yy * f + xx] = true;
        }
        // A newly kept wall way is a dated displacement too (DM2). Only boxes crossing its recorded plots qualify.
        if (in.wallMonth != null && in.wallChange != null) {
            for (int q = 0; q < in.wallMonth.length; q++) {
                if (in.wallMonth[q] < low || in.wallMonth[q] > high || (in.wallChange[q] & 1) == 0) continue;
                if (marks == null) marks = new boolean[f * f];
                marks[in.wallChange[q] >>> 1] = true;
            }
        }
        return marks;
    }

    /** The plots of district d's frame a mine or a well born in the months low to high stands on (the source journal's records, DM2), a flag a plot; null for none. */
    static boolean[] layoutMineMarks(CityMap m, CityMap.District d, int low, int high) {
        DistrictPlan.Input in = m.planInputHere(d);
        boolean[] marks = null;
        for (int q = 0, n = in.siteLog == null || in.siteLogMonth == null ? 0 : Math.min(in.siteLog.length, in.siteLogMonth.length); q < n; q++) {
            int r = in.siteLog[q];
            if (in.siteLogMonth[q] < low || in.siteLogMonth[q] > high || (r & 3) != DistrictPlan.SITE_MINED || (r >>> 2 & 3) == DistrictPlan.SITE_MINED) continue;
            if (marks == null) marks = new boolean[DistrictPlan.AREA];
            marks[r >>> 4] = true;
        }
        return marks;
    }

    /**
     * DM5's law on a district a mine's ground moved boxes in: of each kind moved (offMine), the boxes new in it that stand on a resource's
     * field are no more than the month's arrivals of the kind (the district's log's and the carry's) and those a run moved (off), which may
     * be built there. More are boxes the mine moved built in its way again, flagged and counted.
     */
    private static void layoutBackOnField(Game g, CityMap m, CityMap.District d, int month, LayoutSnap a, LayoutSnap b, int[] off, int[] offMine) {
        DistrictPlan.Input in = m.planInputHere(d);
        boolean[] field = new boolean[DistrictPlan.AREA];
        for (int p = 0; p < field.length; p++) field[p] = in.site[p] == DistrictPlan.SITE_FIELD;
        int[] back = new int[offMine.length];
        for (int i = 0, j = 0; j < b.boxes.length; j++) {
            while (i < a.boxes.length && a.boxes[i] < b.boxes[j]) i++;
            int type = (int) (b.boxes[j] >>> 40);
            if (i < a.boxes.length && a.boxes[i] == b.boxes[j] || type >= back.length || offMine[type] == 0) continue;
            if (layoutBoxHit(field, b.boxes[j], b.dims[j])) back[type]++;
        }
        for (int q = 0; in.logMonth != null && q < in.logMonth.length; q++) {
            if (in.logMonth[q] == month && in.logChange[q] > 0 && in.logType[q] < back.length) back[in.logType[q]] -= in.logChange[q];
        }
        int had = a.carryLog == null ? 0 : a.carryLog.length;
        for (int q = had; b.carryLog != null && q + 1 < b.carryLog.length; q += 2) {
            if (b.carryLog[q + 1] >= 0 && b.carryLog[q + 1] < back.length) back[b.carryLog[q + 1]]--;
        }
        for (int t = 0; t < back.length; t++) {
            int n = Math.min(offMine[t], back[t] - (off == null ? 0 : off[t]));
            if (n <= 0) continue;
            layoutBackOnField += n;
            flag(month, "a building a mine moved is in its way again", String.format("district (%d,%d), m%d: %d x %s of the %d a mine's ground moved stand on a resource's field again",
                    d.dx, d.dy, month, n, layoutName(g, t), offMine[t]), n);
        }
    }

    /** Whether the box {key, dims} of a LayoutSnap has a plot among the marks (layoutRunMarks()). */
    static boolean layoutBoxHit(boolean[] marks, long key, int dims) {
        int f = DistrictPlan.FRAME, x = (int) (key >> 20 & 0xFFFFF), y = (int) (key & 0xFFFFF), w = (dims >> 5) + 1, h = (dims & 31) + 1;
        for (int yy = y; yy < Math.min(f, y + h); yy++) for (int xx = x; xx < Math.min(f, x + w); xx++) if (marks[yy * f + xx]) return true;
        return false;
    }

    /**
     * The mean distance from the founding site of the boxes of each use (CL3Probe's measure: a box's middle from the founding site, in the
     * district's frame, in km), every box the map draws: each district's plan's and its band's packing at the city's edge (CL7). Into
     * `plans`, when given, the same of the plans' boxes alone, the packing left out: the watch's count until CL7.
     * WHY (CL7, 2026-12-07): the packing is the band's (CityMap.packedIn()), and no plan's box carries PACKED_BIT, so the watch read the
     * plans' boxes alone and never saw a packed one. On seed 0's month 4,005 (main 3f84a1bb5, the laptop) 105,680 boxes stood packed at the
     * rim, 104,580 of them homes at 107.6 km: 30% of the drawn city, and the ring the watch flagged was the plans' (homes 58.66 km against
     * industry's 63.22), where the map drew homes at 73.41 against 65.79.
     */
    static double[] layoutRingOf(CityMap m, double[] plans) {
        return layoutRingOf(m, plans, null);
    }

    /** Every drawn box's km from the founding site, a growing list a band (0 the homes' band, 1 industry, 2 the outer kinds): the spread the ring's means are of (NRG1). */
    static final class RingKm {
        final double[][] km = { new double[1024], new double[1024], new double[1024] };
        final int[] n = new int[3];
        final Map<Integer, Integer> packedByBand = new java.util.TreeMap<>();
        int packedDrawn;

        void add(int band, double v) {
            if (n[band] == km[band].length) km[band] = java.util.Arrays.copyOf(km[band], km[band].length * 2);
            km[band][n[band]++] = v;
        }

        double[] sorted(int band) {
            double[] s = java.util.Arrays.copyOf(km[band], n[band]);
            java.util.Arrays.sort(s);
            return s;
        }
    }

    /** layoutRingOf, each drawn box's km also into `spread` when given. */
    static double[] layoutRingOf(CityMap m, double[] plans, RingKm spread) {
        BuildingVisual.Type[] types = m.types();
        // 0-2 every box drawn, 3-5 the plans' alone.
        double[] dist = new double[6];
        long[] n = new long[6];
        for (CityMap.District d : m.districts()) {
            CityMap.Drawn dr = m.drawnOf(d);
            if (spread != null && m.isEdge(d)) {
                spread.packedByBand.merge(CityMap.bandOf(d), m.packedDrawnInBand(d), Math::min);
            }
            if (dr == null) continue;
            DistrictPlan.Input in = m.planInputHere(d);
            int[][] packed = m.packedIn(d);
            for (int q = 0; q < 2 * CityMap.TILES; q++) {
                int k = q % CityMap.TILES;
                int[] bx = q < CityMap.TILES ? dr.boxes[k] : packed == null ? null : packed[k];
                if (bx == null) continue;
                long tx = (long) (k % CityMap.TILES_A_SIDE) * World.TILE, ty = (long) (k / CityMap.TILES_A_SIDE) * World.TILE;
                for (int b : bx) {
                    int type = b >>> CityMap.BOX_TYPE_SHIFT;
                    BuildingVisual.Type t = type < types.length ? types[type] : null;
                    if (t == null) continue;
                    int bw = ((b >> 10) & 31) + 1, bh = ((b >> 15) & 31) + 1;
                    int band = layoutBand(t);
                    double km = Math.hypot(tx + (b & 31) + bw / 2.0 - in.hubX, ty + ((b >> 5) & 31) + bh / 2.0 - in.hubY) * World.PLOT_M / 1000;
                    dist[band] += km;
                    n[band]++;
                    if (spread != null) spread.add(band, km);
                    if (q >= CityMap.TILES) {
                        if (spread != null) spread.packedDrawn++;
                        continue;
                    }
                    dist[3 + band] += km;
                    n[3 + band]++;
                }
            }
        }
        double[] ring = new double[12];
        for (int j = 0; j < 6; j++) {
            ring[2 * j] = n[j] > 0 ? dist[j] / n[j] : 0;
            ring[2 * j + 1] = n[j];
        }
        if (plans != null) System.arraycopy(ring, 6, plans, 0, 6);
        return java.util.Arrays.copyOf(ring, 6);
    }

    /** A use's band: 2 the outer kinds, 1 industry (not outer), 0 the homes band (the rest). */
    static int layoutBand(BuildingVisual.Type t) {
        return t.outer() ? 2 : t.cls() == BuildingVisual.INDUSTRY ? 1 : 0;
    }

    /** How many boxes each window's first month holds in the homes' band, in industry and in the outer kinds, one phrase a window: what the oldest works are read against. */
    static final List<String> layoutBandsAt = new ArrayList<>();
    /** How many months apart the report reads the ring through the run, not only at its end (NRG1). */
    static final int LAYOUT_RING_EVERY = 500;
    /** RIM1 measures housing capacity at the last month of the seed-zero nightly city. */
    static final int LAYOUT_PACKED_WATCH_MONTH = 4000;
    /** The homes' band's outer edge for the ring: the distance from the founding site that nine boxes of the band in ten stand within (NRG1). */
    static final double LAYOUT_RING_HOMES_EDGE = 0.9;
    /** Industry is a ring outside the city when more than this share of its boxes stands beyond the homes' edge: a third, above every real metro's share found, Osaka's at most 23.6% (NRG1). */
    static final double LAYOUT_RING_INDUSTRY_SHARE = 1.0 / 3;
    /** The homes' band's middle for the rim: the distance from the founding site that half the band's boxes stand within (NRG1). */
    static final double LAYOUT_RING_HOMES_MIDDLE = 0.5;
    /** Industry is a rim around the homes when less than this share of its boxes stands nearer the founding site than the homes' middle: a quarter, under Osaka's least, 33.4% at its bands' edges (NRG1). */
    static final double LAYOUT_RING_INDUSTRY_FLOOR = 0.25;

    /** The homes' edge, km: the LAYOUT_RING_HOMES_EDGE percentile of the homes' band's boxes, sorted. */
    static double layoutRingEdge(double[] homesSorted) {
        return ringQuantile(homesSorted, LAYOUT_RING_HOMES_EDGE);
    }

    /** The share of industry's boxes standing beyond the homes' edge, farther from the founding site than it; both sorted km. */
    static double layoutRingBeyond(double[] homesSorted, double[] industrySorted) {
        return ringBeyond(industrySorted, layoutRingEdge(homesSorted));
    }

    /** The homes' middle, km: the LAYOUT_RING_HOMES_MIDDLE percentile of the homes' band's boxes, sorted. */
    static double layoutRingMiddle(double[] homesSorted) {
        return ringQuantile(homesSorted, LAYOUT_RING_HOMES_MIDDLE);
    }

    /** The share of industry's boxes standing nearer the founding site than the homes' middle; both sorted km. */
    static double layoutRingInside(double[] homesSorted, double[] industrySorted) {
        return ringBelow(industrySorted, layoutRingMiddle(homesSorted));
    }

    /** THE RING'S LAW, ITS OUTER ARM (NRG1): industry is a ring outside the city when more than LAYOUT_RING_INDUSTRY_SHARE of it stands beyond the homes' edge. */
    static boolean layoutRingFlags(double beyondShare) {
        return beyondShare > LAYOUT_RING_INDUSTRY_SHARE;
    }

    /** THE RING'S LAW, ITS INNER ARM (NRG1, REV-NRG1): industry is a rim around the homes when less than LAYOUT_RING_INDUSTRY_FLOOR of it stands nearer than their middle. */
    static boolean layoutRimFlags(double insideShare) {
        return insideShare < LAYOUT_RING_INDUSTRY_FLOOR;
    }
    /** The ring every LAYOUT_RING_EVERY months, one phrase each (every box drawn, then the plans' alone): the margin by month (NRG1). */
    static final List<String> layoutRingsAt = new ArrayList<>();

    static String layoutRingPhrase(CityMap m, int month) {
        double[] plans = new double[6], r = layoutRingOf(m, plans);
        return String.format("m%d %.2f / %.2f (plans %.2f / %.2f)", month, r[0], r[2], plans[0], plans[2]);
    }

    static String layoutBandsOf(CityMap m, int month, Map<Long, LayoutSnap> now) {
        BuildingVisual.Type[] types = m.types();
        long[] n = new long[3];
        for (LayoutSnap s : now.values()) {
            for (int t = 0; t < s.byType.length; t++) if (s.byType[t] > 0 && types[t] != null) n[layoutBand(types[t])] += s.byType[t];
        }
        return String.format("m%d %,d / %,d / %,d", month, n[0], n[1], n[2]);
    }

    /**
     * The oldest works: every district's industry boxes and its count of boxes by type, kept at the first window's first
     * month that has industry on the map (the playtest's city has none at m1001, a village of 176 boxes: kept there the
     * test would hold nothing), to be found again at the end. Not kept in the last window, which is the end.
     */
    static void layoutKeepOldWorks(CityMap m, int month, Map<Long, LayoutSnap> now) {
        BuildingVisual.Type[] types = m.types();
        Map<Long, long[]> boxes = new java.util.HashMap<>();
        Map<Long, int[]> dims = new java.util.HashMap<>();
        long total = 0;
        for (Map.Entry<Long, LayoutSnap> e : now.entrySet()) {
            long[] mine = new long[e.getValue().boxes.length];
            int[] size = new int[mine.length];
            int n = 0;
            for (int i = 0; i < e.getValue().boxes.length; i++) {
                long k = e.getValue().boxes[i];
                int type = (int) (k >>> 40);
                if (type < types.length && types[type] != null && layoutBand(types[type]) == 1) {
                    mine[n] = k;
                    size[n++] = e.getValue().dims[i];
                }
            }
            boxes.put(e.getKey(), java.util.Arrays.copyOf(mine, n));
            dims.put(e.getKey(), java.util.Arrays.copyOf(size, n));
            total += n;
        }
        if (total == 0) return;
        layoutOldMonth = month;
        layoutOldBoxes.putAll(boxes);
        layoutOldDims.putAll(dims);
        for (Map.Entry<Long, LayoutSnap> e : now.entrySet()) if (layoutCarries(e.getValue().carryIn)) layoutOldSpill.add(e.getKey());
        for (Map.Entry<Long, LayoutSnap> e : now.entrySet()) layoutOldCounts.put(e.getKey(), e.getValue().byType);
        for (CityMap.District d : m.districts()) {
            int[] counted = new int[types.length];
            for (int t = 0; t < types.length; t++) counted[t] = d.count(t);
            layoutOldModel.put(layoutKey(d), new int[][] { counted, counted.clone() });
            // THE WORKS SENT ON (RN1-H-M): for each type it drew an industry box of, its own live instances by month and those its plan had sent on.
            long[] mine = boxes.get(layoutKey(d));
            if (mine == null || mine.length == 0) continue;
            int[][] live = new int[types.length][], sent = new int[types.length][];
            int[] out = m.carriedOnLog(d);
            for (long k : mine) {
                int t = (int) (k >>> 40);
                if (live[t] != null) continue;
                live[t] = layoutLiveMonths(d, t);
                sent[t] = layoutSentMonths(out, t);
            }
            layoutOldLive.put(layoutKey(d), live);
            layoutOldSent.put(layoutKey(d), sent);
        }
    }

    /** Every month since the oldest works were kept: each district's lowest model count of every type so far. */
    static void layoutTrackLow(CityMap m) {
        for (CityMap.District d : m.districts()) {
            int[][] kept = layoutOldModel.get(layoutKey(d));
            if (kept == null) continue;
            for (int t = 0; t < kept[1].length; t++) kept[1][t] = Math.min(kept[1][t], d.count(t));
        }
    }

    /** The last window's last month: the ring, and the oldest works found again where they stood. */
    static void layoutFinish(Game g, CityMap m, int month, Map<Long, LayoutSnap> now) {
        layoutRingMonth = month;
        layoutRingPlans = new double[6];
        RingKm spread = new RingKm();
        layoutRing = layoutRingOf(m, layoutRingPlans, spread);
        layoutSpread = new double[][] { spread.sorted(0), spread.sorted(1) };
        layoutPackedDrawn = 0;
        for (var band : spread.packedByBand.entrySet()) {
            if (band.getValue() < 0) {
                flag(month, "the map's ring missed a band's current packing", "band " + band.getKey(), 1);
            } else layoutPackedDrawn += band.getValue();
        }
        if (layoutPackedDrawn != spread.packedDrawn) {
            flag(month, "the map's ring and packing counted different numbers of boxes",
                    spread.packedDrawn + " read, " + layoutPackedDrawn + " packed", Math.abs(layoutPackedDrawn - spread.packedDrawn));
        }
        if (month == LAYOUT_PACKED_WATCH_MONTH && Integer.getInteger("playtest.seed", 0) == 0) {
            BuildingsTemplate house = g.getBuildingManager().getTemplateByName("House");
            BuildingVisual.Type t = m.types()[house.getId()];
            double allowance = Math.max(0, 1 - t.plots() / BuildingVisual.cells(t));
            long drawn = (long) (layoutRing[1] + layoutRing[3] + layoutRing[5]);
            long limit = (long) Math.ceil(drawn * allowance);
            if (drawn == 0 || layoutPackedDrawn > limit) {
                flag(month, "the map packs more than the difference between the house lot and its drawn plots",
                        String.format("%,d packed of %,d drawn, at most %,d (%.2f%%)", layoutPackedDrawn, drawn, limit, 100 * allowance),
                        Math.max(1, layoutPackedDrawn - limit));
            }
        }
        double[] homes = layoutSpread[0], industry = layoutSpread[1];
        if (homes.length > 0 && industry.length > 0) {
            double edge = layoutRingEdge(homes), beyond = layoutRingBeyond(homes, industry);
            if (layoutRingFlags(beyond)) {
                flag(month, "industry stands in a ring beyond the homes", String.format("m%d: %.1f%% of industry (%,d boxes) beyond %.2f km, the homes' band's"
                        + " %.0fth percentile (%,d boxes); the means: industry %.2f km from the founding site, the homes' band %.2f, the outer kinds %.2f (%.0f)",
                        month, 100 * beyond, industry.length, edge, 100 * LAYOUT_RING_HOMES_EDGE, homes.length, layoutRing[2], layoutRing[0],
                        layoutRing[4], layoutRing[5]), beyond);
            }
            double middle = layoutRingMiddle(homes), inside = layoutRingInside(homes, industry);
            if (layoutRimFlags(inside)) {
                flag(month, "industry stands in a rim around the homes", String.format("m%d: %.1f%% of industry (%,d boxes) nearer than %.2f km, the homes' band's"
                        + " %.0fth percentile (%,d boxes); the means: industry %.2f km from the founding site, the homes' band %.2f, the outer kinds %.2f (%.0f)",
                        month, 100 * inside, industry.length, middle, 100 * LAYOUT_RING_HOMES_MIDDLE, homes.length, layoutRing[2], layoutRing[0],
                        layoutRing[4], layoutRing[5]), inside);
            }
        }
        if (layoutOldMonth == 0) return;
        for (Map.Entry<Long, long[]> e : layoutOldBoxes.entrySet()) {
            LayoutSnap s = now.get(e.getKey());
            long[] old = e.getValue();
            int[] then = layoutOldCounts.get(e.getKey());
            int nt = then.length;
            int[] had = new int[nt], stand = new int[nt], displaced = new int[nt];
            // The old boxes a run laid since they were kept lies across or beside moved off it (MF1), and those on a mine's ground born since (DM5): not where they stood, and no finding.
            CityMap.District at = m.district((int) (e.getKey() >> 32), (int) (long) e.getKey());
            boolean[] marks = layoutRunMarks(m, at, layoutOldMonth + 1, Integer.MAX_VALUE), mine = layoutMineMarks(m, at, layoutOldMonth + 1, Integer.MAX_VALUE);
            int[] size = layoutOldDims.get(e.getKey());
            for (int i = 0; i < old.length; i++) {
                long k = old[i];
                int type = (int) (k >>> 40);
                had[type]++;
                if (s != null && java.util.Arrays.binarySearch(s.boxes, k) >= 0) stand[type]++;
                else if (marks != null && layoutBoxHit(marks, k, size[i]) || mine != null && layoutBoxHit(mine, k, size[i])) displaced[type]++;
            }
            for (int t = 0; t < nt; t++) {
                if (had[t] == 0) continue;
                layoutOldN += had[t];
                layoutOldStand += stand[t];
                layoutOldMovedOff += displaced[t];
                boolean held = s != null && t < s.byType.length && s.byType[t] >= then[t];
                if (!held) continue;
                layoutOldHeldN += had[t];
                layoutOldHeldStand += stand[t];
                // A departure takes the newest of a type, so the oldest of the district's own stand while its own count never
                // fell below them: of those standing then, no fewer than its own count then and its lowest since (the rest may
                // have been carried here from the district before, or left and come again).
                long key = e.getKey();
                int[][] model = layoutOldModel.get(key);
                int kept = model == null ? had[t] : Math.min(had[t], Math.min(model[0][t], model[1][t]));
                if (layoutOldSpill.contains(key) || (s != null && layoutCarries(s.carryIn))) {
                    // A district a spill reached: counted apart, not flagged (see layoutOldSpill).
                    layoutOldSpillN += kept;
                    layoutOldSpillStand += Math.min(stand[t], kept);
                    continue;
                }
                // Of the oldest its own count kept, those its plan had sent on are not its boxes to stand (THE WORKS SENT ON, RN1-H-M).
                int[][] live = layoutOldLive.get(key), sent = layoutOldSent.get(key);
                int sentOn = !layoutCountsSentOn || model == null || live == null || sent == null ? 0 : layoutSentAmongOldest(live[t], sent[t], model[1][t]);
                if (sentOn > 0) {
                    int was = kept;
                    kept = Math.min(had[t], Math.min(model[0][t], model[1][t] - sentOn));
                    layoutOldSentOn += was - kept;
                }
                if (stand[t] + displaced[t] < kept) {
                    flag(month, "an old works moved", String.format("district (%d,%d), %s: %d of the %d standing at m%d are not where they stood at m%d,"
                            + " and the district holds %d of the type now against %d then (the model's count of it %d then, as low as %d in between, %d of the oldest it kept sent on;"
                            + " %d of them moved off a run or a mine's ground)",
                            (int) (key >> 32), (int) key, layoutName(g, t), had[t] - stand[t], had[t], layoutOldMonth, month, s.byType[t], then[t],
                            model == null ? -1 : model[0][t], model == null ? -1 : model[1][t], sentOn, displaced[t]), had[t] - stand[t]);
                }
            }
        }
    }

    /** The report's lines for the watch: the windows, the moves a month, the ring, the oldest works; the run's seconds beside the windows'. */
    static List<String> layoutLines(long runSeconds) {
        List<String> out = new ArrayList<>();
        if (LAYOUT_STARTS.length == 0 || layoutMonths == 0) {
            out.add("  the layout, watched (CL3): the run reached no window");
            return out;
        }
        StringBuilder starts = new StringBuilder();
        for (int s : LAYOUT_STARTS) starts.append(starts.length() > 0 ? ", " : "").append('m').append(s);
        double perMonth = layoutPairs > 0 ? layoutMoved / (double) layoutPairs : 0, perMonthSpill = layoutPairs > 0 ? layoutMovedInSpill / (double) layoutPairs : 0;
        out.add(String.format("  the layout, watched (CL3): %d window(s) of %d month(s) after %s, %,d month(s) planned and %,d month pair(s) compared;"
                        + " of %,d box(es) compared %,d moved outside the spill's districts (%.3f%% of them, %.2f a month) and %,d inside them, where the carry in"
                        + " changed (%.2f a month); the windows took %.1f s of the run's %,d s",
                LAYOUT_STARTS.length, LAYOUT_WINDOW, starts, layoutMonths, layoutPairs, layoutBoxes, layoutMoved,
                layoutBoxes > 0 ? layoutMoved * 100.0 / layoutBoxes : 0, perMonth, layoutMovedInSpill, perMonthSpill,
                layoutNanos / 1e9, runSeconds));
        out.add(String.format("  ...moved off a run (MF1, counted apart and not a finding): %,d box(es) left a district in a month pair because a run laid in that month lies across them or beside a highway laid in it;"
                + " %,d of the oldest works are not where they stood for a run laid, or a mine born, after they were kept", layoutMovedOffRun, layoutOldMovedOff));
        out.add(String.format("  ...moved off a mine's ground (DM5, counted apart): %,d box(es) left a district in a month pair because a mine or a well born in that month took the ground they stood on;"
                + " %,d of them were built on a resource's field again, in the way of the next (a finding)", layoutMovedOffMine, layoutBackOnField));
        if (!layoutSpillByMonth.isEmpty()) {
            StringBuilder when = new StringBuilder();
            int shown = 0;
            for (Map.Entry<Integer, Long> e : layoutSpillByMonth.entrySet()) {
                if (shown++ == 6) { when.append(", ..."); break; }
                when.append(when.length() > 0 ? ", " : "").append(String.format("m%d to m%d %,d", e.getKey() - 1, e.getKey(), e.getValue()));
            }
            out.add(String.format("  ...the spill's moves in %d of the %d month pair(s): %s", layoutSpillByMonth.size(), layoutPairs, when));
        }
        String ring = layoutRing == null ? "not reached"
                : String.format("m%d, mean km from the founding site: homes' band %.2f (%,.0f boxes), industry %.2f (%,.0f), the outer kinds %.2f (%,.0f) - industry %s",
                layoutRingMonth, layoutRing[0], layoutRing[1], layoutRing[2], layoutRing[3], layoutRing[4], layoutRing[5],
                layoutRing[2] > layoutRing[0] ? "farther than the homes' (a reading since NRG1, no finding)" : "no farther than the homes'")
                + " (boxes at the windows' first months, homes' band / industry / outer: " + String.join(", ", layoutBandsAt) + ")";
        String old = layoutOldMonth == 0 || layoutRing == null ? "not measured (no industry on the map at a window's first month before the last window)"
                : String.format("%,d of %,d industry box(es) of m%d stand where they stood at m%d (%,d of %,d in the types whose district count held;"
                + " of the oldest its own count kept, %,d of %,d stand in the districts a spill reached, counted apart; %,d its plan had sent on, not its to stand)",
                layoutOldStand, layoutOldN, layoutOldMonth, layoutRingMonth, layoutOldHeldStand, layoutOldHeldN, layoutOldSpillStand, layoutOldSpillN, layoutOldSentOn);
        out.add("  ...the ring at " + ring + "; the oldest works: " + old);
        if (layoutRing != null) {
            // CL7: the packing's boxes, by band, and the plans' alone (the watch's count until CL7).
            double[] p = layoutRingPlans, r = layoutRing, kmOf = new double[3];
            long[] nOf = new long[3];
            for (int b = 0; b < 3; b++) {
                nOf[b] = Math.round(r[2 * b + 1] - p[2 * b + 1]);
                kmOf[b] = nOf[b] > 0 ? (r[2 * b] * r[2 * b + 1] - p[2 * b] * p[2 * b + 1]) / nOf[b] : 0;
            }
            out.add(String.format("  ...of it packed at the city's edge: %,d box(es) of the %,d the map's packing drew - the homes' band %,d at %.2f km, industry %,d at %.2f,"
                    + " the outer kinds %,d at %.2f; the plans' boxes alone (the watch's count until CL7): the homes' band %.2f (%,.0f), industry %.2f (%,.0f), the outer kinds %.2f (%,.0f)",
                    nOf[0] + nOf[1] + nOf[2], layoutPackedDrawn, nOf[0], kmOf[0], nOf[1], kmOf[1], nOf[2], kmOf[2], p[0], p[1], p[2], p[3], p[4], p[5]));
            // NRG1: the margin by window, and the spread the means are of.
            out.add("  ...the ring every " + LAYOUT_RING_EVERY + " months, homes' band / industry km, every box drawn (the plans' alone): " + String.join(", ", layoutRingsAt));
            if (layoutSpread != null && layoutSpread[0].length > 0 && layoutSpread[1].length > 0) {
                double[] h = layoutSpread[0], ind = layoutSpread[1];
                double beyond = layoutRingBeyond(h, ind), inside = layoutRingInside(h, ind);
                out.add(String.format("  ...the spread at m%d, km at the 10th / 25th / 50th / 75th / 90th percentile: the homes' band %s, industry %s; industry nearer than the homes'"
                        + " %.0fth percentile, their middle, %.1f%% (a rim under %.0f%%: %s), beyond their %.0fth percentile, the ring's edge, %.1f%% (a ring past %.0f%%: %s);"
                        + " an industry box farther out than a box of the homes' band in %.1f%% of pairs", layoutRingMonth, ringQuantiles(h), ringQuantiles(ind),
                        100 * LAYOUT_RING_HOMES_MIDDLE, 100.0 * inside, 100 * LAYOUT_RING_INDUSTRY_FLOOR, layoutRimFlags(inside) ? "A RIM" : "no rim",
                        100 * LAYOUT_RING_HOMES_EDGE, 100.0 * beyond, 100 * LAYOUT_RING_INDUSTRY_SHARE, layoutRingFlags(beyond) ? "A RING" : "no ring",
                        100.0 * ringFarther(ind, h)));
            }
        }
        return out;
    }

    /** The value at quantile q of a sorted array (the nearest rank). */
    static double ringQuantile(double[] sorted, double q) {
        return sorted[Math.min(sorted.length - 1, Math.max(0, (int) Math.ceil(q * sorted.length) - 1))];
    }

    static String ringQuantiles(double[] sorted) {
        return String.format("%.2f / %.2f / %.2f / %.2f / %.2f", ringQuantile(sorted, 0.1), ringQuantile(sorted, 0.25), ringQuantile(sorted, 0.5),
                ringQuantile(sorted, 0.75), ringQuantile(sorted, 0.9));
    }

    /** The share of a sorted array strictly below x. */
    static double ringBelow(double[] sorted, double x) {
        int i = java.util.Arrays.binarySearch(sorted, x);
        if (i < 0) return (-i - 1) / (double) sorted.length;
        while (i > 0 && sorted[i - 1] == x) i--;
        return i / (double) sorted.length;
    }

    /** The share of a sorted array strictly above x. */
    static double ringBeyond(double[] sorted, double x) {
        int i = java.util.Arrays.binarySearch(sorted, x);
        if (i < 0) return (sorted.length - (-i - 1)) / (double) sorted.length;
        while (i < sorted.length - 1 && sorted[i + 1] == x) i++;
        return (sorted.length - 1 - i) / (double) sorted.length;
    }

    /** The share of pairs (a, b), a from `a` and b from `b`, both sorted, with a farther than b, a tie counted half. */
    static double ringFarther(double[] a, double[] b) {
        double sum = 0;
        int lo = 0, hi = 0;
        for (double x : a) {
            while (lo < b.length && b[lo] < x) lo++;
            if (hi < lo) hi = lo;
            while (hi < b.length && b[hi] <= x) hi++;
            sum += lo + (hi - lo) / 2.0;
        }
        return sum / ((double) a.length * b.length);
    }

    /**
     * The road constraint, and every way there is of easing it.
     *
     * Three roads and three transit lines, each costed in the trips a dollar
     * takes off the street, offered best-first so that the tie-break inside
     * addThrottle picks the best rather than the first one somebody typed. See
     * the note at the call site for why transit is in here at all. The roads
     * keep the best road's place among them but are offered as the build
     * advice's cards - which road since 0.7.70, how many since 0.7.103
     * (roadsByNeed(); below).
     */
    static void addRoadThrottle(java.util.List<Move> moves, Game g, double lost) {
        if (lost <= 0) return;
        InfrastructureManager roads = g.getInfrastructureManager();
        double gdp = Math.max(1, g.getEconomyManager().getMonthGdp());
        double roadGap = lost / gdp;

        /*
         * WHAT A RIDER IS WORTH, which is the whole of why transit is offered
         * beside tarmac rather than instead of it: taking one commuter off the
         * street saves whatever that commuter was costing it, and a driver
         * costs carRoadFactor times what a walker does.
         */
        double perRider = roads.carRoadFactor();
        double ceiling = roads.getLoad(Traffic.COMMUTERS) * InfrastructureManager.TRANSIT_MAX_SHARE;
        double underneath = roads.getCapacity() * InfrastructureManager.TRANSIT_NEEDS_ROAD;
        double room = Math.max(0, Math.min(ceiling, underneath) - roads.getUsableTransit());

        java.util.List<double[]> order = new java.util.ArrayList<>();
        java.util.List<String[]> names = new java.util.ArrayList<>();
        String[][] candidates = {
            { "Gravel Road", "gravel road" }, { "Paved Road", "roads" },
            { "Elevated Highway", "highway" }, { "Bus Network", "buses" },
            { "Light Rail Line", "light rail" }, { "Metro Line", "metro" },
        };
        for (String[] candidate : candidates) {
            BuildingsTemplate t = template(g, candidate[0]);
            if (t == null || t.getCashCost() <= 0) continue;
            double seats = t.getTransitCapacity();
            double trips, gap;
            if (seats > 0) {
                if (room <= 0) continue;                 // the buses are already full
                trips = Math.min(seats, room) * perRider;
                // ...and never order more of them than the city could use:
                // room / seats LINES, and gap is a share of addThrottle()'s 25
                // at a full outage, so the lines over 25 (0.7.67, M3b). Until
                // then the cap was 25 times too loose: ensemble seed 14, its
                // roads at 66% after its plants closed, ordered 16 Bus Networks
                // in two moves (months 613-614) for a city of 8,000, and their
                // crews' wages, the treasury's since 0.7.49, ran from D$28M to
                // D$130M a month - half to all of its revenue - with the cash
                // below nothing from month 654 (runs/fixM3b-notes.md).
                gap = Math.min(roadGap, room / seats / 25.0);
                /*
                 * ...NOR MORE THAN THE OUTPUT AND THE FARES THEY GIVE BACK PAY
                 * THE WAGES OF (0.7.49, D3). The treasury pays transit's crews
                 * since B9, and a Bus Network is a post per ten seats: this
                 * player had 25 of them at m1000 in a city of 15,740, and at
                 * the transit spec's checkpoints their bill, unpaid, was up to
                 * 54% of a month's output. Jerus chose to teach it to count
                 * the wages: the police station's rule above - bought when
                 * what it takes off is more than it costs to run - with the
                 * riders' fares counted (linesThatPay()).
                 */
                int lines = linesThatPay(g, t, (int) Math.max(1, Math.min(25, Math.ceil(gap * 25))));
                if (lines <= 0) continue;
                gap = Math.min(gap, (lines - .5) / 25.0);
            } else {
                trips = t.getCapacity();
                gap = roadGap;
            }
            if (trips <= 0) continue;
            order.add(new double[] { trips / t.getCashCost(), gap });
            names.add(candidate);
        }
        /*
         * ...AND WHICH ROAD IS THE BUILD ADVICE'S (0.7.70, N1). Jerus: "the
         * game still recommends gravel roads, even when i think paved roads
         * are better". This player ranked the three roads by their capacity
         * over the template's founding cash cost - gravel first in every
         * city, at any price of ground: 124 of the 126 road orders of the
         * 0.7.69 run were gravel. A sensible player asks the advice which
         * road. So the roads keep their place among the moves - the best
         * road's trips a founding dollar, as before, against the lines' - and
         * are offered in the advice's order inside it. Whether a road or a
         * line eases the road stays this player's own rule (star N1-6): the
         * lines' place, their caps and linesThatPay() are untouched.
         *
         * ...AND HOW MANY, BY NEED (0.7.103, batch P4; Jerus, 2026-10-10:
         * "Fix the test player too"). It ordered ceil(25 x the share of
         * output lost to the road) of whichever road won, whatever the trips
         * - ten Gravel Roads for 294 people at month 32, $56.5M of its $71M -
         * and once each road kind carried its own repairs (A11: gravel 3% of
         * its price a year, CIRC 2016) their bill passed the town's tax and
         * it stood at about 250 people for 1,800 months. A sensible player
         * orders what the advice says: its own road (BuildAdvice.suggestFor()
         * on the road, the least over its life for each trip it will take off
         * - lifePerServed(), the road's own repairs in it - the city's gravel
         * roads paved among them) and its own count, the least that keeps the
         * road ahead at the demand it opens to (count(), the projection and
         * the slack every card is sized with). Nothing ordered when what is on
         * site already keeps it ahead. The lines are left out of that ranking
         * (they are this player's own moves below); where the money or the
         * ground will not run to the advice's card the next in its ranking
         * is offered after it, as the roads were offered after one another.
         */
        BuildAdvice.Measure roadM = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        double free = g.getLandManager().getAvailableSqFt();
        double roadsKey = Double.NEGATIVE_INFINITY;
        java.util.Map<String, String> roadLabels = new java.util.HashMap<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            BuildingsTemplate t = template(g, names.get(i)[0]);
            if (t.getTransitCapacity() > 0) continue;
            roadsKey = Math.max(roadsKey, order.get(i)[0]);
            roadLabels.put(names.get(i)[0], names.get(i)[1]);
            order.remove(i);
            names.remove(i);
        }
        /*
         * ...TWO NEEDS SINCE FR7 (2026-10-18; Jerus's star 4): the highways'
         * card, for the through trips with no highway to take them
         * (BuildAdvice.Kind.HIGHWAYS), and the streets' (Kind.ROADS), each by
         * its own measure and its own count. The highways come first: they
         * take the through trips off the streets, and the streets' card is
         * then sized with the highways on site opening. A big city orders
         * both, month after month, as both needs grow.
         */
        java.util.List<BuildAdvice.Suggestion> roadAdvice = new java.util.ArrayList<>();
        if (roadsKey > Double.NEGATIVE_INFINITY) {
            roadAdvice.addAll(roadsByNeed(g, BuildAdvice.Measure.of(BuildAdvice.Kind.HIGHWAYS), free, roadLabels.keySet()));
            roadAdvice.addAll(roadsByNeed(g, roadM, free, roadLabels.keySet()));
        }
        // Best trips per dollar first. A plain insertion sort: the lines.
        for (int i = 1; i < order.size(); i++) {
            for (int k = i; k > 0 && order.get(k)[0] > order.get(k - 1)[0]; k--) {
                java.util.Collections.swap(order, k, k - 1);
                java.util.Collections.swap(names, k, k - 1);
            }
        }
        // ...the roads at the best road's key, ahead of a line it ties with, as the roads were listed.
        int line = 0;
        while (line < order.size() && order.get(line)[0] > roadsKey) {
            addThrottle(moves, g, names.get(line)[0], names.get(line)[1], lost, order.get(line)[1]);
            line++;
        }
        for (BuildAdvice.Suggestion s : roadAdvice) {
            long n = s.count();
            if (s.paving()) {
                moves.add(new Move("paved gravel", lost * (1 - moves.size() * 1e-6), () -> pave(g, n)));
            } else {
                String name = s.template().getName();
                moves.add(new Move(roadLabels.getOrDefault(name, name), lost * (1 - moves.size() * 1e-6),
                        () -> build(g, name, n)));
            }
        }
        for (; line < order.size(); line++) {
            addThrottle(moves, g, names.get(line)[0], names.get(line)[1], lost, order.get(line)[1]);
        }
    }

    /**
     * The roads by need (0.7.103, batch P4): the build advice's card for the
     * road (BuildAdvice.suggestFor(), no NEEDS YOU row, the cash and the free
     * ground as they stand, its own slack) among the road kinds named and the
     * city's gravel roads paved - every other building that eases the road,
     * the transit lines, left out - and after it the next in its ranking, and
     * the next: each a card on its own, for when the money or the ground will
     * not run to the one before. Empty when what is on site keeps the road
     * ahead at its projection.
     */
    static java.util.List<BuildAdvice.Suggestion> roadsByNeed(Game g, BuildAdvice.Measure roadM, double free,
                                                             java.util.Set<String> roads) {
        java.util.Set<BuildingsTemplate> skip = new java.util.HashSet<>();
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (!roads.contains(t.getName())) skip.add(t);
        }
        java.util.List<BuildAdvice.Suggestion> out = new java.util.ArrayList<>();
        boolean noPaving = false;
        for (int i = 0; i <= roads.size(); i++) {
            BuildAdvice.Suggestion s = BuildAdvice.suggestFor(g, null, roadM, g.getCash(), free, BuildAdvice.SLACK,
                    skip, noPaving);
            if (s == null || s.count() <= 0) break;
            out.add(s);
            if (s.paving()) noPaving = true;
            else skip.add(s.template());
        }
        return out;
    }

    /**
     * The power by need (PW1, 2026-11-11): the build advice's card for power
     * (BuildAdvice.suggestFor(), no NEEDS YOU row, the cash and the free ground
     * as they stand, its own slack) among the generators, every other building
     * left out, and after it the next in its ranking, each template once: for
     * when the money or the ground will not run to the one before. Empty when
     * what is on site keeps power ahead at its projection.
     */
    static java.util.List<BuildAdvice.Suggestion> powerByNeed(Game g, BuildAdvice.Measure powerM, double free) {
        java.util.Set<BuildingsTemplate> skip = new java.util.HashSet<>();
        int plants = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getCategory() != BuildingType.ELECTRICITY) skip.add(t);
            else plants++;
        }
        java.util.List<BuildAdvice.Suggestion> out = new java.util.ArrayList<>();
        for (int i = 0; i < plants; i++) {
            BuildAdvice.Suggestion s = BuildAdvice.suggestFor(g, null, powerM, g.getCash(), free, BuildAdvice.SLACK,
                    skip, false);
            if (s == null || s.count() < 1) break;
            out.add(s);
            skip.add(s.template());
        }
        return out;
    }

    /**
     * Paves n gravel roads (0.7.70, N1): out of the cash, or, short of it,
     * with the long bond build() borrows on, sized to what the cash is short
     * of, when the city can service it (canService()).
     */
    static boolean pave(Game g, long n) {
        Game.BuildQuote q = g.quotePave(n);
        if (q == null) return false;
        if (q.total > g.getCash()) {
            double needed = Math.max(q.total - g.getCash(), borrowingFloor(g));
            if (canService(g, needed)) {
                g.handleLongBondForCash(needed, 20, g.fundingLot("Term"));
                notePaper(g, n + " x paving");
            }
        }
        boolean paved = g.paveRoads(n);
        refusal(ConstructionControl.PAVE_FROM + (paved ? ": PAVED" : ": not paved"));
        if (paved) { pavings++; roadsPaved += n; }
        return paved;
    }

    /** Over the run (0.7.70): the pavings ordered and the gravel roads in them. */
    static int pavings; static long roadsPaved;

    /**
     * Adds one building as a way of relieving a constraint worth `lost` a month.
     *
     * Candidates for the SAME constraint are given the same figure and are
     * separated by a nudge in listing order, so the list stays a ranking of
     * shortages with the alternatives for each sitting together. Cost does not
     * enter here at all - that was the mistake this rewrite exists to undo -
     * beyond build() refusing what the city cannot fund.
     */
    static void addThrottle(java.util.List<Move> moves, Game g,
                            String name, String label, double lost) {
        addThrottle(moves, g, name, label, lost, lost / Math.max(1, g.getEconomyManager().getMonthGdp()));
    }

    /**
     * @param gap the share of output this shortage is costing, 0-1, which sets
     *            how many of the building to order
     */
    static void addThrottle(java.util.List<Move> moves, Game g,
                            String name, String label, double lost, double gap) {
        if (lost <= 0) return;
        BuildingsTemplate t = template(g, name);
        if (t == null) return;

        /*
         * ORDERED IN PROPORTION TO THE SHORTAGE, and this was the second thing
         * the rewrite got wrong. Buying ONE of whatever wins meant roads sat at
         * 64% for three centuries in a growing city: the advisor bought a road
         * every time roads won, roads won every month, and one road a month
         * never caught a city adding thousands of people a year. It was
         * perfectly responsive and far too small.
         *
         * A player looking at 36% of their output going missing does not buy
         * one road. Twenty-five is the scale at which a full outage orders a
         * serious block of building and a 4% shortfall orders one.
         */
        int quantity = (int) Math.max(1, Math.min(25, Math.ceil(gap * 25)));
        moves.add(new Move(label, lost * (1 - moves.size() * 1e-6),
                () -> build(g, name, quantity)));
    }

    /**
     * The most of these transit lines, up to most, that pay their way this
     * month (0.7.49, D3): the output the road gives back with them standing
     * (the month's GDP times the throughput they add, on the network as it
     * would be - InfrastructureManager.with()) and a month of fares from the
     * riders they add, against their running cost (runningCost()), all k of
     * them. The first k from most down that pays; 0 when none does. Myopic
     * on purpose, and blind to lines already on site: Jerus asked for the
     * wages, and counting the sites was measured to cost a tenth of the
     * city at m4000 (the transit spec's ★10).
     */
    static int linesThatPay(Game g, BuildingsTemplate t, int most) {
        InfrastructureManager roads = g.getInfrastructureManager();
        double gdp = Math.max(1, g.getEconomyManager().getMonthGdp());
        double now = roads.getThroughputRatio(), ridersNow = roads.getTransitRiders();
        double pass = g.getEconomyManager().getTaxPolicy().monthlyFare();
        double run = runningCost(g, t);
        for (int k = most; k >= 1; k--) {
            double[] streams = new double[Traffic.values().length];
            for (Traffic s : Traffic.values()) streams[s.ordinal()] = k * t.loadOf(s);
            InfrastructureManager after = roads.with(0, 0, k * t.getTransitCapacity(), k * t.getRoadLoad(), streams);
            double gain = gdp * (after.getThroughputRatio() - now);
            double fares = (after.getTransitRiders() - ridersNow) * pass;
            if (gain + fares >= k * run) return k;
        }
        return 0;
    }

    /** What one of these costs the city a month to run, fully staffed at today's wages. */
    static double runningCost(Game g, BuildingsTemplate t) {
        double[] wages = g.getPopulationManager().getWagesPerType();
        double pay = 0;
        for (JobType job : JobType.values()) {
            int n = t.getJobs(job);
            if (n > 0 && wages != null && job.ordinal() < wages.length) pay += n * wages[job.ordinal()];
        }
        return pay + t.getUpkeep();
    }

    /** Whether one of these would clear its own running costs, on the private sector's screen. */
    static boolean wouldPay(Game g, String name, String sector) {
        BuildingsTemplate t = template(g, name);
        return t != null && g.getBusinessInvestment().order(sector, t, 1).profit() > 0;
    }

    static long qty(Game g, String name) {
        BuildingsTemplate t = template(g, name);
        return t == null ? 0 : g.getBuildingManager().getQuantity(t.getId());
    }

    /** ...of a building by its permanent id (0.7.71: the childcare ids, renamed). */
    static long qtyOf(Game g, int id) {
        return g.getBuildingManager().getQuantity(id);
    }

    /** A building's name by its permanent id, null with none (0.7.120, batch I3; spec-materials 4): the player finds the Iron Mine and the Electric Arc Furnace by their ids, so a rename - the Steel Foundry's at I3 - cannot lose them. */
    static String nameOf(Game g, int id) {
        BuildingsTemplate t = g.getBuildingManager().getTemplate(id);
        return t == null ? null : t.getName();
    }

    /** The city's home buildings standing, every RESIDENTIAL type (0.7.71: what childcare is counted against). */
    static long homeBuildings(Game g) {
        long n = 0;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getCategory() == BuildingType.RESIDENTIAL) n += g.getBuildingManager().getQuantity(t.getId());
        }
        return n;
    }

    /** The founding village's builds: build(), and on an Insane founding the funding page's bond for a stage the treasury is short of (0.7.14). Every other founding, build() to the byte. */
    static boolean villageBuild(Game g, String name, int quantity) {
        return FOUNDING == Founding.Preset.INSANE ? buildOnTheFundingPage(g, name, quantity) : build(g, name, quantity);
    }

    /**
     * Orders a building the way the screens do: check land, buy some if short,
     * borrow if the treasury cannot cover it, then place the order.
     */
    static boolean build(Game g, String name, long quantity) {
        return build(g, name, quantity, true);
    }

    /** ...without the linked ground bought first (`buyGround` false): an island link's terminal stands on the island's own room, and no ground of the linked pool is wanted for it (AL1). */
    static boolean build(Game g, String name, long quantity, boolean buyGround) {

        BuildingsTemplate t = template(g, name);
        if (t == null) return false;

        /*
         * Land first, exactly as buildStack() checks it first - AND WHAT THE
         * BUILD SHORTCUT BUYS (0.7.58, batch J1c; the shortcut since 0.7.61): the
         * cheapest offer of bare ground, no ore to pay for, whose dry ground
         * covers the shortfall (Game.bestOffer(LandNeed.shortfall())),
         * and, when none covers it, the most dry ground a dollar the city can
         * afford, then the shortfall that is left. Until 0.7.58 this bought
         * the cheapest offer standing, which on forty offers is nearly always
         * the smallest: purchases fell to 0.04-0.15 km2 a time in the middle
         * of the run, and the city was half the size from month 1,000 to
         * 3,000 (fixJ1b-notes).
         */
        int guard = 0;
        while (buyGround && g.getLandManager().getAvailableSqFt() < t.getLandSqFt() * quantity
                && guard++ < 60) {
            double shortfall = t.getLandSqFt() * quantity - g.getLandManager().getAvailableSqFt();
            LandParcel covers = g.bestOffer(Game.LandNeed.shortfall(shortfall));
            if (covers == null) {
                g.getLandManager().updateMarket(g.getPopulationManager().getPopulation());
                covers = g.bestOffer(Game.LandNeed.shortfall(shortfall));
            }
            // ...none wholly across the water (ET5), as groundForAutoBuild(): it would not cover the shortfall and the loop would buy on.
            if (covers == null || !LandMarket.hasLinkedDry(covers) || !g.buyLandParcel(covers.getId())) break;
        }

        Game.BuildResult result = g.buildStack(t, quantity, false);

        if (result == Game.BuildResult.NO_LAND) {
            refusal(name + ": no land");
        }

        if (result == Game.BuildResult.NEEDS_FUNDING) {
            // A city borrows for capital projects. Long bonds, because the
            // whole point of the instrument is small monthly payments.
            double needed = Math.max(t.getCashCost() * quantity * 1.6, borrowingFloor(g));
            if (canService(g, needed)) {
                /*
                 * AND IT TAKES THE CHEAPER MONEY, which is what a treasury
                 * does and what makes this a test rather than a demonstration.
                 *
                 * The playtest is the only thing that runs the foreign
                 * instruments for four thousand months against a real currency,
                 * a real export base and a real bank; a rule that never
                 * borrowed abroad would leave every one of those months
                 * unexercised. Taking whichever is cheaper is also the naive
                 * strategy a first-time player will follow, which is exactly
                 * the one worth knowing the consequences of.
                 *
                 * 2026-10-26, batch CC1-S: it took the cheaper money by the
                 * rates BEFORE the sale, and a sale moves them. At month 31-33
                 * the world's rate stood at 2.00% against the city's 3.00%, so
                 * the founding bakeries' $28.8M went abroad; but the quote for
                 * that sale was 18.45% abroad (priced with the sale in it, a
                 * small economy's dollar debt) against 3.03% at home, where the
                 * market would have placed it. The village took the dollar bond
                 * in seeds 0, 4 and 5 and in the default run: about $440k a
                 * month for twenty years, a quarter to nearly half of its
                 * tax, and no cash left to buy ground with. borrowsAbroad()
                 * asks the two quotes for the sale itself, which is what a
                 * treasury reads. Since QB1 this is the default; setting
                 * -Dplaytest.quotedBorrowing=false replays the old rule using
                 * the rates before the sale for comparison.
                 */
                if (QUOTED_BORROWING ? borrowsAbroad(g, needed) : abroadByTheRatesBefore(g)) {
                    double rateAbroad = abroadQuote(g, needed).marketRate();   // asked before the sale is booked: after it the debt is in the curve
                    g.handleForeignLogic("Term", usdFor(g, needed),
                            20, BondMarket.fundingLot(g, "Term", "USD"), false);
                    bondsAbroad++;
                    dearestAbroad = Math.max(dearestAbroad, rateAbroad);
                } else {
                    g.handleLongBondForCash(needed, 20, g.fundingLot("Term"));
                    bondsAtHome++;
                }
                notePaper(g, quantity + " x " + name);   // the trace (0.7.10); nothing else reads it
                result = g.buildStack(t, quantity, false);
            }
        }

        if (result == Game.BuildResult.NEEDS_FUNDING) {
            refusal(name + ": no money");
        } else if (result == Game.BuildResult.SUCCESS) {
            refusal(name + ": BUILT");
        }

        return result == Game.BuildResult.SUCCESS;
    }

    /**
     * Whether the advisor can afford the PAYMENTS, not whether it likes the size.
     *
     * WHY THE PRINCIPAL LIMIT HAD TO GO
     *
     * This used to be "borrow while principal < 60 months of tax revenue".
     * Before the debt market was repriced, that was a workable proxy, because
     * every loan cost about the same: a city with no debt was quoted 1% whatever
     * it asked for. It is meaningless now. The same principal can cost 1% or
     * 20% depending on how large it is relative to the city, so a limit written
     * in units of principal says nothing about whether the city can pay.
     *
     * Left alone through the repricing it did what you would expect: the advisor
     * kept borrowing five years of revenue at rates approaching the ceiling, the
     * interest ate the budget, and the 4,000-month run finished at 6,372 people
     * and 3,453 months in emergency funding - against 39,875 before. Every
     * number in that run was about this line.
     *
     * A debt-service ratio is what a real municipal borrower actually tests, and
     * it self-scales: as the quoted rate rises, the amount that passes falls.
     *
     * AND THE PRINCIPAL WITH IT (ARL1, 2026-11-30)
     *
     * Until ARL1 the service was the interest alone, on the whole debt at the
     * rate quoted for the next bond: no principal, and not what the book pays.
     * A city that had borrowed dear and was now quoted cheap tested at the
     * cheap rate, and one could owe what it could never repay: FB11's
     * Rotterdam (today's founding) paid 32-37% of its tax in interest at
     * m800-1200 under it (docs/queue/FB11-notes.md 8). The test is Ontario's
     * Annual Repayment Limit now (O. Reg. 403/02): the average annual
     * principal and interest on all the city owes, the bond asked for in it,
     * within a quarter of its own-source revenue, which leaves out other
     * governments' grants. yearOfService() is the book's half; the tax
     * take (the taxes, the fees, the premiums and the contributions,
     * EconomyManager.getTaxIncome()) is the revenue, as it was: the land it
     * sells, its fund's transfer and its central bank's remittance are not in
     * it. The test player's rule, not the game's: the player borrows as before.
     */
    static final double DEBT_SERVICE_LIMIT = .25;

    /** Local per USD, for turning a local-money need into a dollar ask. */
    static double fxRate(Game g) { return g.getForeignAccounts().getRate(); }

    /** A figure in founding money in today's unit (REV-CUR1 4 and 11): the playtest's own floors and the audits' cents, the same real size after the moneys reform themselves. */
    static double founding(Game g, double inFoundingMoney) { return inFoundingMoney / g.getDenomination().getUnit(); }

    /* Each of the playtest's founding-money sites through a function of its own, which MoneyReformCheck holds on a reformed city (REV-CUR1 delta 2, 12). */

    /** A local sum in US dollars at today's rate, the rate floored at the founding's cent in today's unit: the build's loan abroad, its quote, and the cheap money's ask. */
    static double usdFor(Game g, double local) { return local / Math.max(founding(g, .01), fxRate(g)); }

    /** ...and US dollars in local money the same way: the cheap money borrowed at home. */
    static double localFor(Game g, double usd) { return usd * Math.max(founding(g, .01), fxRate(g)); }

    /** The least the playtest borrows for a build or the paving, D$5M at the founding's prices, in today's unit. */
    static double borrowingFloor(Game g) { return founding(g, 5000 * PriceLevel.FACTOR); }

    /** The forgiven debt past which the defaults' run notes a default, the same founding sum in today's unit. */
    static double forgivenFloor(Game g) { return founding(g, 5_000 * PriceLevel.FACTOR); }

    /** The central bank's audit cent, the founding's in today's unit: the money made and M0's move. */
    static double auditCent(Game g) { return founding(g, .01); }

    /** CC1-S: the share of the city's own quote for a sale that the dollar quote for it must come under for the build to borrow abroad. */
    static final double ABROAD_SHARE = .8;

    /** The build compares quotes for the sale by default (QB1); -Dplaytest.quotedBorrowing=false keeps the old rates-before-sale counterfactual. */
    static final boolean QUOTED_BORROWING = Boolean.parseBoolean(System.getProperty("playtest.quotedBorrowing", "true"));

    /** The build's rule before QB1: abroad when the world's rate before the sale is under ABROAD_SHARE of the city's own. */
    static boolean abroadByTheRatesBefore(Game g) {
        DebtManager m = g.getDebtManager();
        return !BORROW_AT_HOME && m.foreignWindowOpen() && m.foreignRate() < m.getRate() * ABROAD_SHARE;
    }

    /** CC1-S: the build's bonds over the run, taken at home and abroad, and the dearest rate (marketRate) it took abroad. */
    static int bondsAtHome, bondsAbroad;
    static double dearestAbroad;

    /** The 20-year dollar term bond for a local-money need, as the build would sell it; books nothing. */
    static DebtQuote abroadQuote(Game g, double needed) {
        return g.quoteForeign("Term", usdFor(g, needed), 20, BondMarket.fundingLot(g, "Term", "USD"));
    }

    /**
     * Whether the build's borrowing for this sale goes abroad: the window open
     * and the quote for THIS sale, with the sale in it, under ABROAD_SHARE of
     * the city's own quote for it. Books nothing.
     */
    static boolean borrowsAbroad(Game g, double needed) {
        if (BORROW_AT_HOME || !g.foreignWindowOpen()) return false;
        DebtQuote abroad = abroadQuote(g, needed);
        return !abroad.isEmpty()
                && abroad.marketRate() < ABROAD_SHARE * g.getDebtManager().quoteRate(needed);
    }

    /** The test's year, in months (ARL1). */
    static final int SERVICE_YEAR = 12;

    /** The player's test counts principal and the book's own coupons by default (ARL1); -Dplaytest.servicing=interest keeps the rule before it (interestRuleLends()), for the paired traces. */
    static final boolean SERVICE_PRINCIPAL = !"interest".equalsIgnoreCase(System.getProperty("playtest.servicing", "principal").trim());

    /**
     * What a year of the city's paper asks (ARL1), in local money: every piece's own coupon, a year of it as next month pays it
     * (Debt.getMonthlyCoupon()), and its principal level over the term it was sold for, which is an average year of it. A bullet
     * is counted as the sinking fund a municipality pays into for one, not as nothing until the year it is due; a serial bond
     * as its slice, which is what it repays each year; a note, whose discount is in its face, as the face it repays inside the
     * year; a linked bond as its indexed principal. Dollar paper is in local money at today's rate. Reads, and books nothing.
     */
    static double yearOfService(Game g) {
        double year = 0;
        for (Debt d : g.getDebtManager().getDebt()) {
            year += d.getMonthlyCoupon() * SERVICE_YEAR
                    + Math.max(d.getFaceValue(), d.getOustandingPrincipal()) * SERVICE_YEAR / Math.max(SERVICE_YEAR, d.getDuration());
        }
        return year;
    }

    /** ...and what `extra` of new borrowing adds to it: the funding page's BUILD_BOND_YEARS bond at the rate quoted for that term with the loan in it, and its principal level over the term. */
    static double yearOfServiceOn(Game g, double extra) {
        return extra * (g.getDebtManager().quoteRate(extra, Game.BUILD_BOND_YEARS * SERVICE_YEAR) + 1.0 / Game.BUILD_BOND_YEARS);
    }

    /** The rule before ARL1: the interest alone, on the whole debt with the loan in it, at the rate quoted for the loan, within DEBT_SERVICE_LIMIT of the month's revenue. */
    static boolean interestRuleLends(Game g, double extra, double monthlyRevenue) {
        DebtManager market = g.getDebtManager();
        // Quoted WITH the new loan in it, which is the whole point of the repricing: ask what this specific borrowing would cost,
        // not what the balance sheet happens to look like before the money arrives.
        return (market.getAllPrincipal() + extra) * market.quoteRate(extra) / SERVICE_YEAR <= monthlyRevenue * DEBT_SERVICE_LIMIT;
    }

    /** ARL1: what the player's test was asked, what it refused, those of them the interest rule would have lent, and the first of these in words; printed at the end. */
    static int servicingAsked, servicingRefused, servicingRefusedInterestLent;
    static String servicingFirstRefused = "none";

    static boolean canService(Game g, double extra) {

        double monthlyRevenue = Math.max(g.getEconomyManager().getTaxIncome(), 0);
        servicingAsked++;
        if (monthlyRevenue <= 0) {
            servicingRefused++;
            return false;   // nothing to service it with
        }

        boolean interestLends = interestRuleLends(g, extra, monthlyRevenue);
        double book = yearOfService(g), added = yearOfServiceOn(g, extra), revenue = monthlyRevenue * SERVICE_YEAR;
        boolean lends = SERVICE_PRINCIPAL ? book + added <= revenue * DEBT_SERVICE_LIMIT : interestLends;
        if (!lends) {
            servicingRefused++;
            if (interestLends && servicingRefusedInterestLent++ == 0) {
                servicingFirstRefused = String.format("m%d, a bond for %,.0f: the book's year %,.0f (%.1f%% of the revenue's %,.0f)"
                        + " and the bond's %,.0f, %.1f%% together; debt %,.0f, %,d people", g.getMonth(), extra, book,
                        book / revenue * 100, revenue, added, (book + added) / revenue * 100,
                        g.getDebtManager().getAllPrincipal(), g.getPopulationManager().getPopulation());
            }
        }
        return lends;
    }


    /**
     * Why the advisor could not do the thing it wanted to.
     *
     * A city that stops growing is the single most interesting thing a long run
     * can show, and "it stopped" is not a diagnosis. Counting the refusals says
     * whether it ran out of land, money, or ideas.
     */
    static final Map<String, Integer> refusals = new LinkedHashMap<>();

    static void refusal(String why) {
        refusals.merge(why, 1, Integer::sum);
    }

    static BuildingsTemplate template(Game g, String name) {
        // ...or by its permanent id, "#11" (byId(): a fixture's list of orders, 0.7.120).
        if (name != null && name.startsWith("#")) return g.getBuildingManager().getTemplate(Integer.parseInt(name.substring(1)));
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        return null;
    }

    /** A building named by its permanent id in a fixture's list of orders, "#11", which template() reads (0.7.120, batch I3): the lists name the arc furnaces and the Iron Mine so, a name being a label the chains rename. */
    static String byId(int id) {
        return "#" + id;
    }

    /* ===================================================================
       RUNNING MONTHS

       Every month is audited whether it was played by hand or inside a skip.
       A hundred-month skip that quietly breaks something at month 40 and
       repairs it by month 100 would otherwise look identical to one that
       never had a problem - which is the same reason TimeSkipReport samples
       month by month instead of diffing the endpoints.
       =================================================================== */

    static int refusedSkips = 0;

    /*
     * THE CITY'S PAPER AND THE BANK THAT HOLDS IT, over the run (2026-09-21).
     *
     * Until 0.6.11 the bank took every bond the city sold onto its book and
     * never handed over the money - the settlement was snapshotted after the
     * top-of-month clear, so it was always zero (see Game, THE BANK PAYS FOR
     * THE CITY'S PAPER). The endpoint lines cannot show what that did: a city
     * owes nothing at month 4,002 in most seeds, and the bank's strain at the
     * end is one month of four thousand. So the run counts the months the
     * city owed anything, how much at the most, what the bank actually paid
     * for the paper, and the bank's strain month by month - the four figures
     * the measurement of the fix is written in.
     */
    static int monthsOwing, monthsOwingAtHome, worstStrainMonth, peakCityDebtMonth;
    static int strainMonths, monthsWithoutCapacity;
    static double strainSum, worstStrain, peakCityDebt, paperSettledRun;

    /*
     * THE CENTRAL BANK OVER THE RUN (0.7.0): the most the treasury owed it,
     * how long the ceiling bound, and the most the arrears rule left unpaid.
     * Counted a month at a time, because the endpoint of a city that ran dry
     * for a century and recovered looks like one that never did.
     */
    static int monthsAtCeiling, monthsOnAdvances, peakAdvancesMonth, peakArrearsMonth, firstAdvanceMonth;
    static double peakAdvances, peakArrears;

    /*
     * WHO HELD THE CITY'S PAPER OVER THE RUN (0.7.1): what the households paid
     * at the settles and in how many months, what the bank's desk bought back
     * from them and in how many, and what the central bank bought and sold -
     * counted a month at a time, because a mechanic nobody counts is a
     * mechanic nobody knows fired (the README's third rule).
     */
    static int monthsHouseholdsBought, monthsDeskBought, monthsCentralBankTraded;
    /*
     * THE LANDLORDS' GLUT (RN1, 2026-11-09): the months a leg of the rent was
     * under GLUT_PRESSURE while a carry lift was waiting, so its rent was left
     * at its own cost times its scarcity. Counted a month at a time and not
     * asserted: the default game may well show none.
     */
    static int monthsStudioLiftWaived, monthsFamilyLiftWaived;
    static double householdsBoughtRun, deskBoughtRun, couponsToHouseholdsRun;
    // ...and the businesses' (CD2, slice 4).
    static int monthsFirmsBought;
    static double couponsToFirmsRun;
    // ...and the world's (CD2, slice 5): the months it bought, the months its paper went home through the desk, and what it was paid.
    static int monthsWorldBought, monthsWorldSold;
    static double couponsToWorldRun, principalToWorldRun, peakWorldPaper;

    /*
     * The most the central bank's holdings took off the long end, and when:
     * the twenty-year paper a borrowing seed sells matures inside the run, so
     * by month 4,002 the central bank usually holds none of it and the
     * endpoint's compression reads zero. The peak is the figure the holdings
     * dial is measured by.
     */
    static int peakCompressionMonth;
    static double peakCompression, longRateAtPeak, heldShareAtPeak;

    static void countTheGlut(Game g) {
        ham.citybuildersim.sectors.RealEstate re = g.getSectors().realEstate();
        if (re.glutWaivesLift(false)) monthsStudioLiftWaived++;
        if (re.glutWaivesLift(true)) monthsFamilyLiftWaived++;
    }

    /** The model's thread, whose CPU the benchmark reads (the model runs on the thread that calls simulateMonths). */
    static final java.lang.management.ThreadMXBean THREADS = java.lang.management.ManagementFactory.getThreadMXBean();

    /**
     * SSP1: the month's cost, the benchmark the gate records: the model thread's CPU over months BENCH_FROM to BENCH_TO of this city, a
     * month, and what the city holds at the end, its size beside its cost. A record, not a verdict: the gate compares it with main's
     * (docs/contract.md), and no load on the box can turn it red. WHY (SSP1, 2026-12-09): the month in KeptCheck's city went from 124 ms
     * to 534 ms as the city aged while its people halved (the home market's rows, 143,312 at month 1224), and nothing recorded the
     * game's speed, so nobody saw it until the suite took four times as long.
     */
    static void monthCost(Game g) {
        out.println("\n--- the month's cost: the model's CPU over months " + BENCH_FROM + " to " + BENCH_TO + " of this city (SSP1) ---\n");
        if (benchMonths == 0) { out.println("  not timed: the run ended before month " + BENCH_FROM); return; }
        int rows = g.getSectors().realEstate().homeMarket().cohorts().size();
        double month = benchCpu / 1e6 / benchMonths, stick = yardCpu / 1e6 / Math.max(1, yardRuns);
        out.printf(Locale.ROOT, "  %s%.1f ms a month (%d months timed, %.1f ms of wall a month); at month %d: %d people, %d sectors, %d rows of the home market%n",
                MONTH_COST_LINE, month, benchMonths, benchWall / 1e6 / benchMonths, g.getMonth(),
                g.getEconomyManager().getPopulation(), Sectors.KEYS.length, rows);
        out.printf(Locale.ROOT, "  %s%.2f yardsticks a month (yardstick %d: %.2f ms, %d times in the window)%n", YARDSTICK_LINE, month / stick, YARDSTICK, stick, yardRuns);
    }

    /** The line's opening words for the month in yardsticks, the figure a gate judges (the ms move with the box's load, this does not). */
    static final String YARDSTICK_LINE = "MONTH IN YARDSTICKS ";

    /** The yardstick's edition: raise it when the yardstick's work changes, for tools/cost.sh judges a gate only against rows of the same edition. */
    static final int YARDSTICK = 2;

    /** How many months before the window the yardstick is already taken, untimed, for its compiling. */
    static final int YARDSTICK_WARMUP = 100;

    /** The yardstick's CPU, in nanoseconds, and how many were timed (yardstick()). */
    static long yardCpu;
    static int yardRuns;
    static volatile double yardSink;

    /**
     * SSP1, YS1: the yardstick, a fixed piece of work timed on the model's thread by the same clock before every month of the window, a
     * third of it each in memory read at random past the core's own caches, in powers and logarithms, and in calls to objects of three
     * kinds. The month over the yardstick reads the game, not the box: a load that slows one slows the other as much. Reads and writes
     * nothing of the game's. WHY (YS1, 2026-12-11): the first one, 20 samples of one long method filling a fresh 16 MB array, read 4.97
     * to 9.72 ms in five runs side by side where the month moved 1.6%, spread 14% on one model at the gate and stopped two batches of
     * text. Small methods compile whole, the ground is made once outside the clock, and 400 samples meet the load the months meet:
     * docs/queue/YS1-notes.md has the kernels tried and the spread left.
     */
    static void yardstick(boolean timed) {
        double s = Yard.INTS[0];
        long cpu0 = THREADS.getCurrentThreadCpuTime();
        for (int i = 0; i < 40; i++) s += Yard.reads();
        for (int i = 0; i < 260; i++) s += Yard.powers();
        for (int i = 0; i < 64; i++) s += Yard.calls();
        if (timed) { yardCpu += THREADS.getCurrentThreadCpuTime() - cpu0; yardRuns++; }
        yardSink = s;
    }

    /** The yardstick's ground, made at its first untimed taking, and its three kinds of work, each a third of its time on the gate box. */
    static final class Yard {
        interface Shape { double area(double s); }
        record Square(double x) implements Shape { public double area(double s) { return x * x * s; } }
        record Circle(double r) implements Shape { public double area(double s) { return 3.14 * r * r + s; } }
        record Wedge(double a, double b) implements Shape { public double area(double s) { return a * b / (2 + s); } }

        static final int[] INTS = new int[1 << 22];
        static final double[] A = new double[4096], B = new double[4096];
        static final Shape[] SHAPES = new Shape[4096];
        static long seed = 42;
        static {
            for (int i = 0; i < INTS.length; i++) INTS[i] = i * 31;
            for (int i = 0; i < A.length; i++) {
                A[i] = 1 + draw(24) * 1e-6;
                B[i] = 1 + draw(24) * 1e-6;
                int k = draw(4);
                SHAPES[i] = k < 6 ? new Square(k) : k < 11 ? new Circle(k) : new Wedge(k, 2);
            }
        }

        static int draw(int bits) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            return (int) (seed >>> 64 - bits);
        }

        static double reads() {
            double s = 0;
            for (int i = 0; i < 10_000; i++) s += INTS[draw(22)];
            return s;
        }

        static double powers() {
            double s = 0;
            for (int i = 0; i < 400; i++) s += Math.log1p(A[i]) * Math.exp(-B[i] * 1e-3) + Math.pow(1.01, B[i] % 50);
            return s;
        }

        static double calls() {
            double s = 0;
            for (Shape x : SHAPES) s += x.area(s * 1e-9);
            return s;
        }
    }

    static void countTheHolders(Game g) {
        double bought = g.getHouseholdsBoughtPaper();
        if (bought > 0) { monthsHouseholdsBought++; householdsBoughtRun += bought; }
        double desk = g.getBank().getPaperBoughtFromHouseholds();
        if (desk > 0) { monthsDeskBought++; deskBoughtRun += desk; }
        CentralBank cb = g.getCentralBank();
        if (cb.getBoughtPaper() > 0 || cb.getSoldPaper() > 0) monthsCentralBankTraded++;
        couponsToHouseholdsRun += g.getCouponsToHouseholds();
        if (g.getFirmsBoughtPaper() > 0) monthsFirmsBought++;
        couponsToFirmsRun += g.getCouponsToFirms();
        if (g.getWorldBoughtPaper() > 0) monthsWorldBought++;
        if (g.getPaperBoughtFromWorld() > 0) monthsWorldSold++;
        couponsToWorldRun += g.getCouponsToWorld();
        principalToWorldRun += g.getPrincipalToWorld();
        peakWorldPaper = Math.max(peakWorldPaper, g.getCapitalFlows().getPaper());
        DebtManager dm = g.getDebtManager();
        double off = dm.compression(600);
        if (off > peakCompression) {
            peakCompression = off;
            peakCompressionMonth = g.getMonth();
            longRateAtPeak = dm.curveRate(600);
            heldShareAtPeak = dm.centralBankShareOfTerm();
        }
    }

    /*
     * THE CURVE, COUNTED (CD1, 2026-10-20). The curve is priced on the dial
     * the market expects, so a run says how often it came out inverted (the
     * ten-year under the one-year), how often steep (the ten-year over the
     * one-year by two points or more) and the widest gap it ever saw between
     * today's dial and where the market expected it to settle - a curve that
     * never leaves the same shape would be a curve nobody had tested.
     */
    static int monthsCurveInverted, monthsCurveSteep;
    static double widestExpectedMove;

    static void countTheCurve(Game g) {
        DebtManager dm = g.getDebtManager();
        double year = dm.curveRate(12), decade = dm.curveRate(120);
        if (decade < year) monthsCurveInverted++;
        if (decade - year > .02) monthsCurveSteep++;
        widestExpectedMove = Math.max(widestExpectedMove,
                Math.abs(dm.expectedDialIn(0) - dm.expectedDialIn(YieldCurve.HORIZON - 1)));
    }

    static void countTheCentralBank(Game g) {
        CentralBank cb = g.getCentralBank();
        double owed = cb.getAdvancesToTreasury();
        if (owed > 0) monthsOnAdvances++;
        if (owed > 0 && firstAdvanceMonth == 0) firstAdvanceMonth = g.getMonth();
        if (cb.ceilingBound()) monthsAtCeiling++;
        if (owed > peakAdvances) { peakAdvances = owed; peakAdvancesMonth = g.getMonth(); }
        double unpaid = g.getArrearsTotal();
        if (unpaid > peakArrears) { peakArrears = unpaid; peakArrearsMonth = g.getMonth(); }
    }

    static void countTheCitysPaper(Game g) {
        DebtManager paper = g.getDebtManager();
        double owed = paper.getAllPrincipal();
        if (owed > 0) monthsOwing++;
        if (paper.getDomesticPrincipal() > 0) monthsOwingAtHome++;
        if (owed > peakCityDebt) { peakCityDebt = owed; peakCityDebtMonth = g.getMonth(); }
        paperSettledRun += g.getCityPaperSettled();
        double strain = g.getBank().strain();
        if (strain == Double.MAX_VALUE) { monthsWithoutCapacity++; return; }
        strainSum += strain;
        strainMonths++;
        if (strain > worstStrain) { worstStrain = strain; worstStrainMonth = g.getMonth(); }
    }

    static void run(Game g, int months) {
        run(g, months, false);
    }

    /**
     * The automated player's months, with its January wealth decision (GV1).
     * Harnesses borrow run() to advance their own fixtures and keep the policy
     * they supplied. The playtest, ensemble and WealthRun opt in here.
     */
    static void runPlayer(Game g, int months) {
        run(g, months, true);
    }

    /** Harness-only first-district census, enabled with -Dcbs.pw5.firstDistrict=true. */
    private static boolean pw5DistrictReported;

    /** Optional harness-only passive reader; default null, no model seam. */
    static java.util.function.BiConsumer<Game,Boolean> passiveObserver;

    private static void run(Game g, int months, boolean playGovernmentPolicy) {
        WindowWatch.on(g);
        for (int i = 0; i < months; i++) {

            int before = g.getMonth();
            if (passiveObserver != null) passiveObserver.accept(g, true);
            AutoBuilder works = g.getAutoBuilder();
            boolean worksOn = works.isOn(), worksOver = !works.within(g);
            int worksOrders = works.getOrders();
            // The two instruments, both off by default: the dial held for the
            // month about to run, and the index that month will hand the wages.
            if (holdsPolicyRate(g)) g.getDebtManager().takeTheDial(POLICY_RATE);
            if (QE_SHARE != null && g.getMonth() > HELD_AFTER
                    && g.getCentralBank().getTargetShare() != QE_SHARE) {
                g.getCentralBank().setTargetShare(QE_SHARE);
            }
            double indexHanded = g.getPriceIndex().getIndex();
            if (WAGES && Double.isNaN(lagImplied)) lagImplied = g.getLabourMarket().getCostOfLiving();
            floatDealtBefore = g.getForeignAccounts().getDealtSinceReprice();
            // The food law's opening stock (GT1): taken here, after the player's move and before the month runs.
            breadOpening = g.getSectors().industry().getStock(Good.BREAD);
            if (retirementWatch != null) retirementWatch.before(g);
            boolean timed = g.getMonth() >= BENCH_FROM && g.getMonth() < BENCH_TO;   // SSP1: the month-cost benchmark (monthCost())
            if (g.getMonth() >= BENCH_FROM - YARDSTICK_WARMUP && g.getMonth() < BENCH_TO) yardstick(timed);
            long cpu0 = timed ? THREADS.getCurrentThreadCpuTime() : 0, wall0 = timed ? System.nanoTime() : 0;
            int completed = g.simulateMonths(1);
            if (timed) { benchCpu += THREADS.getCurrentThreadCpuTime() - cpu0; benchWall += System.nanoTime() - wall0; benchMonths += completed; }
            if (completed > 0) {
                bankFundingCompletedMonths += completed;
                auditBankFunding(g);
            }
            // The player's annual move sees every completed January, including one crossed inside a long skip (GV1/GV2).
            if (playGovernmentPolicy && g.getMonth() > before) GovernmentPlayer.step(g);
            if (Boolean.getBoolean("cbs.pw5.firstDistrict") && !pw5DistrictReported
                    && g.getBuildingManager().getQuantity(Substations.ID) > 0) {
                pw5DistrictReported = true;
                BuildingsTemplate wire = g.getBuildingManager().getTemplate(Substations.ID);
                out.printf("FIRST_DISTRICT seed=%d pathSeed=%d before=%d month=%d districts=%d builders=%d potentialBuilders=%d repairsStanding=%.6f repairsCharged=%.6f wireRepairsEach=%.6f site=%d potentialSite=%d%n",
                        Integer.getInteger("playtest.seed", 0), PATH_SEED, before, g.getMonth(),
                        g.getBuildingManager().getQuantity(Substations.ID), g.getConstructionOutput(), g.getConstructionOutputAtEveryPost(),
                        g.getMaintenancePoints(), g.getEconomyManager().getMaintenancePointsTotal(),
                        wire.getConstructionPoints() * wire.repairsPerYear() / 12, g.getBuildingOutput(), g.getBuildingOutputAtEveryPost());
            }
            if (Boolean.getBoolean("cbs.pw5.traceFixtures") && g.getMonth() >= 760 && g.getMonth() <= 825) {
                BuildingsTemplate wire = g.getBuildingManager().getTemplate(Substations.ID);
                double wireRepairPoints = g.getBuildingManager().getQuantity(Substations.ID)
                        * wire.getConstructionPoints() * wire.repairsPerYear() / 12;
                out.printf("PW5_HOMES month=%d unplaced=%.9f households=%.9f homes=%d pipeline=%.9f capacity=%d builders=%d repairsStanding=%.9f repairsCharged=%.9f standingWireRepairs=%.9f site=%d capitalRoom=%.9f %s order=%s%n",
                        g.getMonth(), g.getFamilies().getStillUnplaced(), (double) g.getFamilies().totalHouseholds(),
                        g.getBuildingManager().getTotalHomes(), (double) g.getBuildingManager().getHousingInventory().pipelineHomes(),
                        g.getHouseholdCapacity(), g.getConstructionOutput(), g.getMaintenancePoints(),
                        g.getEconomyManager().getMaintenancePointsTotal(), wireRepairPoints, g.getBuildingOutput(),
                        g.getEconomyManager().getBusinessDebtManager().capitalRoom(Sectors.REAL_ESTATE),
                        SubstationCheck.gridReading(g), g.getLastInvestment(Sectors.REAL_ESTATE));
            }
            if (g.hasCityMap()) {
                mapMonths++;
                /*
                 * ...THE BUILDINGS ON THE CITY'S GROUND (0.7.103, batch P4). The
                 * buildings at sea - an Offshore Platform, its wells, a crude
                 * pipeline (BuildingVisual.Type.sea()) - stand on none of the
                 * city's dry ground, so no district holds them since 0.7.91;
                 * the map draws them from the oil's records (CityMap, THE OIL
                 * AT SEA). This compared every type's count, and no run had
                 * built one until the road by need's (the first well m3884,
                 * a platform m3911): 95 months flagged for a building the map
                 * holds by design in no district. Those types are left out of
                 * the sum; every building on the ground is compared as before.
                 */
                long[] onGround = g.getMapCounts();
                BuildingVisual.Type[] mapTypes = g.getMapTypes();
                for (int q = 0; q < onGround.length && q < mapTypes.length; q++) {
                    if (mapTypes[q] != null && mapTypes[q].sea()) onGround[q] = 0;
                }
                if (!java.util.Arrays.equals(g.getCityMap().totals(), onGround)) {
                    mapMismatches++;
                    flag(g.getMonth(), "the city map's districts do not sum to the buildings", "month " + g.getMonth());
                }
                // ...and (CL3) its layout, through the windows: THE LAYOUT, WATCHED. Armed by main() alone, so the ensemble's months, which have no map, never come here.
                if (layoutOn) layoutMonth(g);
            }
            lifetimeWriteOffs += g.getBank().getWriteOffs();
            lifetimeHouseholdWriteOffs += g.getHouseholdBalance().getWrittenOff();
            // ...and the stock the accounts added back (0.7.136, batch FX1).
            countAddedBack(g);

            /*
             * THE PLAYER RESOLVES A FAILED BANK AND ANSWERS ITS OFFER (0.7.14),
             * because a player would - a frozen bank means no credit, and no
             * credit means nothing gets built. On the button (-Dplaytest.rescue=
             * BUTTON) it presses the month it finds the bank frozen; automatic,
             * the month did it. A standing bank under its minimum asks the city
             * for preferred, and the player answers (-Dplaytest.preferred). See
             * THE CITY'S FUND AND THE BANK'S RESCUE, STATED.
             */
            if (!RESCUE_AUTO && g.canResolveBank()) {
                double paid = g.resolveBank();
                if (paid > 0) buttonPresses++;
            }
            if (g.isPreferredOfferPending()) {
                if (PREFERRED_ACCEPT) acceptTheOffer(g);
                else g.declinePreferredOffer();
            }
            watchTheStake(g);
            watchTheLedger(g);

            // ...and its equity's two parts (0.7.13, round 2): how low paid in
            // runs - a buyback comes off it at all it cost - and the most the
            // two ever leave its equity unexplained.
            Bank parts = g.getBank();
            if (parts.knowsEquitySplit()) {
                if (parts.paidInCapital() < lowestPaidIn) {
                    lowestPaidIn = parts.paidInCapital();
                    lowestPaidInMonth = g.getMonth();
                }
                worstSplitOff = Math.max(worstSplitOff, Math.abs(parts.equitySplitResidual()));
            }

            if (g.getMonth() == before) {
                /*
                 * A SKIP THAT DID NOT RUN THE MONTH. Until 0.7.14 this was the
                 * empty treasury: simulateMonths() refused to run while cash
                 * <= 0, the play clock ran on (nextMonth(), drawing the
                 * central bank's advance), and this stepped as a player would,
                 * because a city that cannot pay its bills is a state the game
                 * has to keep working in, not one to stop testing at. Since
                 * 0.7.15 the skip runs through an empty treasury on the
                 * advances, as play does (Jerus: "Skip runs too"), so the
                 * month the playtest ran is the month a skip runs, and this is
                 * left for a skip that ran nothing at all - a month that threw
                 * inside it (Game.takeSkipFailure()), stepped again below where
                 * nothing catches it. The count stays in the trace; 0.7.14's
                 * ensembles had thousands of these, in Insane and at a held 25%.
                 */
                refusedSkips++;
                g.toggleNextMonth();

                if (g.getMonth() == before) {
                    flag(before, "the city could not advance even one month",
                            "cash " + g.getCash());
                    return;
                }
                bankFundingCompletedMonths++;
                auditBankFunding(g);
            }
            if (WAGES) walkLag(g, indexHanded);
            if (retirementWatch != null) retirementWatch.after(g);
            countTheCitysPaper(g);
            countTheCentralBank(g);
            countTheHolders(g);
            countTheGlut(g);
            countTheCurve(g);
            audit(g);
            // The moneys' own reform on its real date against its twin (REV-CUR1 2), where the run reaches a year past it.
            if (g.getMonth() == MoneyReform.nextDate(1) - 2 && g.getMoneyReform().isOn() && TARGET_MONTHS > g.getMonth() + TWIN_MONTHS) scheduledReformTwins(g);
            countWorks(g, worksOn, worksOver, worksOrders);
            if (passiveObserver != null) passiveObserver.accept(g, false);
            traceMonth(g);
            traceGroundMonth(g);
            if (monthObserved != null) monthObserved.accept(g);
        }
    }

    /* ===================================================================
       SAVE / RELOAD, MID-RUN

       The strongest single check here. Everything the city holds has to
       survive a round trip, on whatever state a real run happens to be in -
       which is a far wider range of states than any fixture builds
       deliberately.
       =================================================================== */

    /* ===================================================================
       THE MONEYS' OWN REFORM ON ITS REAL DATE, AGAINST ITS TWIN (REV-CUR1 2)

       The played city is saved at the month before the month before the
       first shared date, and two copies of the save are played across the
       date: one as saved, the switch on, which drops at the date the zeros
       its own prices count (Game.reformTheMoneys(): MoneyReform.isDate()
       and zerosIn(), no test hook), and one with the switch off, which holds its unit and tells nothing.
       The reform is told once, in its month. They are
       one city in two units: the people to the person and every money figure
       over the factor, to the billionth, from the month before the date to
       the month before the residue's (TWIN_RESIDUE_AT: the whole year after,
       as measured), each month; past it, the first month they part is said
       (the pairs by seed judge past it). One copy is
       held at a time beside the played city: the first's months are kept as
       figures. DenominationCheck holds the same law on the button's reform.
       =================================================================== */

    /** The months the twins play from the save: the month before the date, the date's, and a year after it. */
    static final int TWIN_MONTHS = 14;

    /**
     * The month after the date in which the played city's twins first part, counted from the date, as LongPlaytest measured it on its own
     * city (REV-CUR1 delta 2, 11): every month before it, from the month before the date, is held to the billionth; from it the first
     * parting is said. Measured on the gate box (2026-12-14), the twins never part in the year after (1.25e-10 apart at its last month),
     * so the whole year is held. Twins that part sooner left a figure in the old money, or met the residue of a division by a power of
     * ten (a bond face that rounds to nought in one twin and to 1e-22 in the other, BondMarket's settle): the twins' save
     * (-Dplaytest.twins) replayed tells which, and only the residue moves this to the month it was measured.
     */
    static final int TWIN_RESIDUE_AT = TWIN_MONTHS - 1;

    /** The most the twins may part by while they are held: a billionth of a figure, or no person. */
    static final double TWIN_HELD_TO = 1e-9;

    /**
     * A twin month's gap: 1 if the people differ, else the largest relative gap of the price index and of every money figure,
     * the reformed copy's read at the factor between the two units.
     */
    static double twinGap(double[] on, double[] off) {
        double f = on[0] / off[0], gap = on[1] == off[1] ? 0 : 1;
        gap = Math.max(gap, Math.abs(on[2] - off[2]) / Math.max(1e-12, Math.abs(off[2])));
        for (int c = TWIN_MONEY_FROM; c < on.length; c++)
            gap = Math.max(gap, Math.abs(on[c] * f - off[c]) / Math.max(1e-12, Math.abs(off[c])));
        return gap;
    }

    /** The months, from the one after the save, in which the twins part past TWIN_HELD_TO while they are held to it (before TWIN_RESIDUE_AT). */
    static List<Integer> twinsPartedWhileHeld(double[][] on, double[][] off, int saved, int date) {
        List<Integer> parted = new ArrayList<>();
        for (int k = 0; k < TWIN_MONTHS; k++) {
            int month = saved + 1 + k;
            if (month < date + TWIN_RESIDUE_AT && twinGap(on[k], off[k]) > TWIN_HELD_TO) parted.add(month);
        }
        return parted;
    }

    /** Each twin month's figures: the unit, the people, the price index, the inbox's reform notices that month, then the money (GDP, its year, rent, the rate, cash, debt, deposits). */
    static final int TWIN_MONEY_FROM = 4;

    /** The twin row's column of the reform notices the inbox raised that month. */
    static final int TWIN_NOTICES = 3;

    static void scheduledReformTwins(Game g) {
        int saved = g.getMonth(), date = MoneyReform.nextDate(saved);
        GameFiles files = GameFiles.scratch("playtest-twins");
        try {
            if (!g.saveGame(TWIN_SLOT, "playtest twins m" + saved).ok) { flag(saved, "the twins' save failed", "slot " + TWIN_SLOT); return; }
            g.awaitSaves();
            java.nio.file.Path from = g.getGameFiles().saveFile(TWIN_SLOT).getParent(), to = files.saveFile(TWIN_SLOT).getParent();
            Files.createDirectories(to);
            String stem = g.getGameFiles().saveFile(TWIN_SLOT).getFileName().toString().replace(".json", "");
            try (var held = Files.list(from)) {
                for (java.nio.file.Path p : held.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().startsWith(stem)).toList())
                    Files.copy(p, to.resolve(p.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            // -Dplaytest.twins=<folder>: the save kept there too, for a probe to replay the date (CUR1's trace).
            String keep = System.getProperty("playtest.twins");
            if (keep != null) {
                Files.createDirectories(java.nio.file.Path.of(keep));
                try (var held = Files.list(to)) {
                    for (java.nio.file.Path p : held.filter(Files::isRegularFile).toList())
                        Files.copy(p, java.nio.file.Path.of(keep).resolve(p.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (java.io.IOException e) {
            flag(saved, "the twins' save could not be copied", e.toString());
            return;
        }
        double[][] on = twinMonths(files, true), off = twinMonths(files, false);
        if (on == null || off == null) { flag(saved, "a twin did not load", "slot " + TWIN_SLOT); return; }
        int zeros = MoneyReform.zerosIn(off[date - saved - 2][2] / off[date - saved - 2][0], MoneyReform.DATE_AT);
        double factor = on[date - saved - 1][0] / off[date - saved - 1][0];
        out.printf("  the moneys' own reform on its date, against its twin: saved m%d, the date m%d; the prices %.1f times the founding's, %d zeros; the unit moved %,.0f times%n",
                saved, date, off[date - saved - 2][2] / off[date - saved - 2][0], zeros, factor);
        if (!(zeros > 0) || factor != Math.pow(10, zeros) || on[date - saved - 2][0] != off[date - saved - 2][0])
            flag(date, "the moneys' own reform did not drop on its date the zeros the prices count", "zeros " + zeros + ", the unit moved " + factor);
        for (int month : twinsPartedWhileHeld(on, off, saved, date)) {
            int k = month - saved - 1;
            double gap = twinGap(on[k], off[k]);
            flag(month, "the twins across the moneys' own reform part before the residue's month", String.format("%.3g apart: %s", gap, twinParts(on[k], off[k], on[k][0] / off[k][0])), gap);
        }
        int firstParted = -1;
        double lastGap = 0;
        String partedBy = "";
        for (int k = 0; k < TWIN_MONTHS; k++) {
            double gap = twinGap(on[k], off[k]);
            if (gap > TWIN_HELD_TO && firstParted < 0) {
                firstParted = saved + 1 + k;
                partedBy = twinParts(on[k], off[k], on[k][0] / off[k][0]);
            }
            lastGap = gap;
        }
        int told = 0, offTold = 0;
        boolean offMoved = false;
        for (int k = 0; k < TWIN_MONTHS; k++) {
            told += (int) on[k][TWIN_NOTICES];
            offTold += (int) off[k][TWIN_NOTICES];
            offMoved |= off[k][0] != off[0][0];
        }
        if (told != 1 || on[date - saved - 1][TWIN_NOTICES] != 1)
            flag(date, "the moneys' own reform was not told once, in its month", told + " notices, " + (int) on[date - saved - 1][TWIN_NOTICES] + " in the date's month");
        if (offTold != 0 || offMoved)
            flag(date, "the switch off did not hold the unit and the inbox still", offTold + " notices, the unit " + (offMoved ? "moved" : "held"));
        out.printf("  ...the same city in both units to the billionth from m%d to m%d; %s; %.3g apart at m%d%n", saved + 1, date + TWIN_RESIDUE_AT - 1,
                firstParted < 0 ? "and to the end of the year after" : "first parted at m" + firstParted + " (" + partedBy + ")", lastGap, saved + TWIN_MONTHS);
    }

    /** The twin row's figures a month parts by, each named with its two readings (the reformed copy's in the plain one's unit). */
    static String twinParts(double[] on, double[] off, double f) {
        String[] names = { "unit", "people", "price index", "notices", "month's GDP", "year's GDP", "rent", "rate", "cash", "debt", "deposits" };
        StringBuilder s = new StringBuilder();
        for (int c = 1; c < on.length; c++) {
            if (c == TWIN_NOTICES) continue;
            double a = c < TWIN_MONEY_FROM ? on[c] : on[c] * f;
            if (Math.abs(a - off[c]) > 1e-9 * Math.max(1e-12, Math.abs(off[c])))
                s.append(s.length() == 0 ? "" : ", ").append(String.format("%s %.10g on, %.10g off", names[c], a, off[c]));
        }
        return s.toString();
    }

    /** A save's slot for the twins, in their own scratch folder: never a player's. */
    static final int TWIN_SLOT = 10;

    /** One twin, loaded from the twins' folder with the switch as given and played TWIN_MONTHS months, its figures each month; null if it will not load. */
    static double[][] twinMonths(GameFiles files, boolean on) {
        Game copy = new Game(files);
        PrintStream real = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
        try {
            copy.loadGameSave(TWIN_SLOT);
            if (copy.getLoadFailure() != null) return null;
            copy.getMoneyReform().setOn(on);
            double[][] rows = new double[TWIN_MONTHS][];
            for (int k = 0; k < TWIN_MONTHS; k++) {
                copy.toggleNextMonth();
                rows[k] = new double[] { copy.getDenomination().getUnit(), copy.getPopulationManager().getPopulation(), copy.getPriceIndex().getIndex(),
                        copy.getInbox().all().stream().filter(n -> n.getKey().equals("moneys-reformed") && n.getRaised() == copy.getMonth()).count(),
                        copy.getEconomyManager().getMonthGdp(), copy.getEconomyManager().getYearGdp(), DenominationCheck.rent(copy),
                        copy.getForeignAccounts().getRate(), copy.getCash(), copy.getDebtManager().getAllPrincipal(), copy.getBank().getDeposits() };
            }
            copy.awaitSaves();
            return rows;
        } finally {
            System.setOut(real);
        }
    }

    static void roundTrip(Game g, GameFiles files, int slot) {

        double cash = g.getCash();
        double income = g.getIncome();
        long pop = g.getPopulationManager().getPopulation();
        long workforce = g.getPopulationManager().getWorkforce();
        double gdp = g.getEconomyManager().getMonthGdp();
        double retail = g.getSectors().retail().statement().revenue;
        double interest = g.getEconomyManager().getExpenses();
        int month = g.getMonth();

        if (!g.saveGame(slot, "playtest m" + month).ok) {
            flag(month, "a save failed", "slot " + slot);
            return;
        }

        Game back = new Game(files);
        back.loadGameSave(slot);

        if (back.getLoadFailure() != null) {
            flag(month, "a load failed", back.getLoadFailure());
            return;
        }
        // The city map (0.7.60): read back from its sidecar, the same map.
        if (g.hasCityMap()) {
            mapReloads++;
            back.getCityMap(); // A native load defers decoding its saved sidecar until the first map request.
            if (back.hasCityMap() && back.getCityMap().same(g.getCityMap())) mapReloadsSame++;
            else flag(month, "the city map across a save", "slot " + slot);
            try {
                byte[] bytes = Files.readAllBytes(files.mapFile(slot));
                CityMap direct = CityMap.readSidecar(bytes, back.getCityLand(), back.getLandManager()::remainingByHolding,
                        back.getMapTypes(), month, CityMap.stampIn(bytes), back.getLandmassPicture(), back.getBridgePicture());
                if (direct != null && direct.same(g.getCityMap())) mapSidecarMonths.add(month);
                else flag(month, "the played city sidecar was refused or lost history", "slot " + slot);
            } catch (java.io.IOException e) {
                flag(month, "the played city sidecar could not be read", e.toString());
            }
        }

        same(month, "cash across a save", back.getCash(), cash);
        same(month, "next-month income across a save", back.getIncome(), income);
        same(month, "monthly GDP across a save", back.getEconomyManager().getMonthGdp(), gdp);
        same(month, "retail revenue across a save",
                back.getSectors().retail().statement().revenue, retail);
        same(month, "accrued city interest across a save",
                back.getEconomyManager().getExpenses(), interest);

        // Component by component, so a drift names itself instead of being
        // reported as "the income moved" three thousand months from its cause.
        EconomyManager was = g.getEconomyManager();
        EconomyManager now = back.getEconomyManager();
        same(month, "  ...business tax", now.getBusinessTax(), was.getBusinessTax());
        same(month, "  ...wage tax", now.getWageTax(), was.getWageTax());
        same(month, "  ...sales tax", now.getSalesTax(), was.getSalesTax());
        same(month, "  ...property tax", now.getTotalPropertyTax(), was.getTotalPropertyTax());
        same(month, "  ...industrial tax", now.getIndustrialTax(), was.getIndustrialTax());
        same(month, "  ...utility income",
                back.getServicesManager().getServiceNetIncome(),
                g.getServicesManager().getServiceNetIncome());
        for (Sector s : g.getSectors().all()) {
            Sector t = back.getSectors().byKey(s.key());
            same(month, "  ..." + s.key() + " net income", t.getNetIncome(), s.getNetIncome());
            same(month, "  ..." + s.key() + " cash", t.getCash(), s.getCash());
            same(month, "  ..." + s.key() + " month in progress", t.pending().revenue(), s.pending().revenue());
            /*
             * The named halves of revenue that are not a good - the builders'
             * work recognised against their repair bill. Saved like the rest
             * of the struck month, so compared like the rest of it.
             */
            for (String part : s.otherRevenueParts().keySet()) {
                same(month, "  ..." + s.key() + " " + part,
                        t.otherRevenueParts().getOrDefault(part, 0.0),
                        s.otherRevenueParts().get(part));
            }
            same(month, "  ..." + s.key() + " named revenue parts",
                    t.otherRevenueParts().size(), s.otherRevenueParts().size());
            for (Good good : Good.values()) {
                same(month, "  ..." + s.key() + " " + good + " stock", t.getStock(good), s.getStock(good));
                /*
                 * AND THE PER-GOOD MONEY THE STATEMENT OPENS INTO. A breakdown
                 * that is written but not restored is invisible until somebody
                 * reloads a game and clicks Revenue, which is the worst place
                 * to find it. Both maps, both sides of each, on the struck
                 * month AND on the month in progress - the ledger is saved for
                 * the same reason the statement is, and either one going
                 * missing loses a screen. See Sector.Split and SectorState.
                 */
                Sector.Split soldWas = s.statement().sold.get(good);
                Sector.Split soldIs = t.statement().sold.get(good);
                same(month, "  ..." + s.key() + " " + good + " sold at home",
                        soldIs == null ? 0 : soldIs.atHome, soldWas == null ? 0 : soldWas.atHome);
                same(month, "  ..." + s.key() + " " + good + " sold abroad",
                        soldIs == null ? 0 : soldIs.abroad, soldWas == null ? 0 : soldWas.abroad);
                Sector.Split boughtWas = s.statement().bought.get(good);
                Sector.Split boughtIs = t.statement().bought.get(good);
                same(month, "  ..." + s.key() + " " + good + " bought here",
                        boughtIs == null ? 0 : boughtIs.atHome, boughtWas == null ? 0 : boughtWas.atHome);
                same(month, "  ..." + s.key() + " " + good + " imported",
                        boughtIs == null ? 0 : boughtIs.abroad, boughtWas == null ? 0 : boughtWas.abroad);
                Sector.Split pendWas = s.pending().sold.get(good), pendIs = t.pending().sold.get(good);
                same(month, "  ..." + s.key() + " " + good + " sold, unstruck",
                        pendIs == null ? 0 : pendIs.total(), pendWas == null ? 0 : pendWas.total());
                Sector.Split pbWas = s.pending().bought.get(good), pbIs = t.pending().bought.get(good);
                same(month, "  ..." + s.key() + " " + good + " bought, unstruck",
                        pbIs == null ? 0 : pbIs.total(), pbWas == null ? 0 : pbWas.total());
            }
        }
        for (GoodsMarket m : g.getMarkets().all()) {
            same(month, "  ..." + m.good() + " price",
                    back.getMarkets().get(m.good()).getLocalPrice(), m.getLocalPrice());
        }

        /*
         * THE BORROWER'S RECORD. The loans were always restored; the count of
         * write-downs and the months of ban left were not, and nothing here
         * compared them - which is why 49 reloads came back "matched" with a
         * sector's twelve restructures reading zero. A record that is not
         * compared is not carried.
         */
        BusinessDebtManager creditWas = was.getBusinessDebtManager();
        BusinessDebtManager creditNow = now.getBusinessDebtManager();
        for (String sector : Sectors.KEYS) {
            if (creditNow.getRestructureCount(sector) != creditWas.getRestructureCount(sector)) {
                flag(month, "a sector's DEFAULT RECORD did not survive the save",
                        sector + ": " + creditWas.getRestructureCount(sector)
                        + " restructures -> " + creditNow.getRestructureCount(sector));
            }
            if (creditNow.getBlockedMonths(sector) != creditWas.getBlockedMonths(sector)) {
                flag(month, "a sector's BORROWING BAN did not survive the save",
                        sector + ": " + creditWas.getBlockedMonths(sector)
                        + " months left -> " + creditNow.getBlockedMonths(sector));
            }
        }
        same(month, "the bank's lifetime resolution loss across a save",
                back.getBank().getResolutionLoss(), g.getBank().getResolutionLoss());
        // ...and what it has set aside, the target it chose, and its month (0.7.8).
        same(month, "the bank's allowance across a save",
                back.getBank().getAllowance(), g.getBank().getAllowance());
        same(month, "...the capital target it chose",
                back.getBank().capitalTarget(), g.getBank().capitalTarget());
        same(month, "...the month's provision",
                back.getBank().provisions(), g.getBank().provisions());
        same(month, "...what it kept this month",
                back.getBank().getNetIncome(), g.getBank().getNetIncome());
        same(month, "...and what it paid its owners over the year",
                back.getBank().dividendsOverYear(), g.getBank().dividendsOverYear());
        same(month, "what the sectors hold abroad across a save",
                back.getOutwardInvestment().totalUsd(), g.getOutwardInvestment().totalUsd());
        same(month, "...and the rate it was valued at",
                back.getOutwardInvestment().getLastRate(), g.getOutwardInvestment().getLastRate());
        same(month, "...and the financial account the rate is priced on",
                back.getForeignAccounts().monthlyFinancialAccount(), g.getForeignAccounts().monthlyFinancialAccount());
        // The vault is kept in dollars since 2026-09-21, in a slot of its own
        // at the end of the array; the local figure in slot 19 is derived.
        same(month, "the vault, in dollars, across a save",
                back.getForeignAccounts().getReservesUsd(), g.getForeignAccounts().getReservesUsd());
        // The register: every company's shares in issue and abroad, and the
        // households' own count of what they hold - three stocks nothing can
        // re-derive from the month a save was taken in.
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            same(month, Equity.COMPANIES[c] + "'s shares in issue across a save",
                    back.getEquity().getShares(c), g.getEquity().getShares(c));
            same(month, "...and held abroad",
                    back.getEquity().getForeignShares(c), g.getEquity().getForeignShares(c));
            same(month, "...and held by the households",
                    back.getHouseholdBalance().sharesHeld(c), g.getHouseholdBalance().sharesHeld(c));
            // The exchange: the desk's inventory, the last trade and fair
            // value, and what rests on the book - the next month's waterfall
            // sells into it (0.7.12 round 2).
            same(month, "...and on the desk",
                    back.getEquity().getDealerShares(c), g.getEquity().getDealerShares(c));
            same(month, "...and its price, the last trade",
                    back.getExchange().price(c), g.getExchange().price(c));
            same(month, "...and its fair value",
                    back.getExchange().fair(c), g.getExchange().fair(c));
            same(month, "...and what is bid on its book",
                    back.getExchange().bookOf(c).depth(OrderBook.Side.BUY, 1e-12), g.getExchange().bookOf(c).depth(OrderBook.Side.BUY, 1e-12));
            same(month, "...and asked",
                    back.getExchange().bookOf(c).depth(OrderBook.Side.SELL, 1e300), g.getExchange().bookOf(c).depth(OrderBook.Side.SELL, 1e300));
            same(month, "...and its split factor",
                    back.getExchange().getSplitFactor(c), g.getExchange().getSplitFactor(c));
        }
        same(month, "the bank's securities at the mark across a save",
                back.getBank().getSecurities(), g.getBank().getSecurities());
        // Paper sold since the last settle, which the bank pays for at the
        // next one (2026-09-21) - a stop that borrows and then saves carries it.
        same(month, "the city's paper its bank has not yet paid for, across a save",
                back.getCityPaperUnsettled(), g.getCityPaperUnsettled());
        same(month, "what the households hold abroad across a save",
                back.getHouseholdBalance().totalAbroadUsd(), g.getHouseholdBalance().totalAbroadUsd());
        // The businesses' bonds (0.7.12): every holder's face, the cells' own
        // face of the households' (round 2), what the bank's cost it, and the
        // resting orders.
        BondMarket bondsWas = g.getBondMarket(), bondsNow = back.getBondMarket();
        same(month, "the bonds outstanding across a save", bondsNow.totalFace(), bondsWas.totalFace());
        same(month, "...held by the households", bondsNow.faceHeldByHouseholds(), bondsWas.faceHeldByHouseholds());
        same(month, "...and their claims on them", back.getHouseholdBalance().totalBonds(), g.getHouseholdBalance().totalBonds());
        same(month, "...held by the bank, at what they cost it", bondsNow.bankCost(), bondsWas.bankCost());
        same(month, "...held by the companies", bondsNow.faceHeldByCompanies(), bondsWas.faceHeldByCompanies());
        same(month, "...held abroad", bondsNow.faceHeldByWorld(), bondsWas.faceHeldByWorld());
        same(month, "...and the bank's book of them", back.getBank().getBondBook(), g.getBank().getBondBook());
        same(month, "...and the book's concentration", back.getBank().getConcentrationAddOn(), g.getBank().getConcentrationAddOn());
        int restingWas = 0, restingNow = 0;
        for (CorporateBond b : bondsWas.getBonds()) restingWas += bondsWas.bookOf(b).bids().size() + bondsWas.bookOf(b).asks().size();
        for (CorporateBond b : bondsNow.getBonds()) restingNow += bondsNow.bookOf(b).bids().size() + bondsNow.bookOf(b).asks().size();
        same(month, "...and the orders resting on their books", restingNow, restingWas);
        // The city's fund and the bank's preferred (0.7.14): the fund's cash, its settings and what
        // it is worth, the register's city shares in both books, the bonds' city face, the preferred
        // with its arrears and warrants, and the budget's line for the transfer.
        TreasuryFund fundWas = g.getFund(), fundNow = back.getFund();
        same(month, "the city's fund's cash across a save", fundNow.getCash(), fundWas.getCash());
        same(month, "...its dial", fundNow.getDial(), fundWas.getDial());
        if (fundNow.getRescueMode() != fundWas.getRescueMode() || fundNow.isOfferPending() != fundWas.isOfferPending()
                || fundNow.getResolutions().size() != fundWas.getResolutions().size()) {
            flag(month, "the fund's RESCUE SETTING, OFFER OR RESCUES did not survive the save",
                    fundWas.getRescueMode() + "/" + fundWas.isOfferPending() + "/" + fundWas.getResolutions().size() + " -> "
                    + fundNow.getRescueMode() + "/" + fundNow.isOfferPending() + "/" + fundNow.getResolutions().size());
        }
        same(month, "...what it is worth", back.fundValue(), g.fundValue());
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            same(month, Equity.COMPANIES[c] + ": the city's shares across a save",
                    back.getEquity().getCityShares(c), g.getEquity().getCityShares(c));
            same(month, "...its rescue book's", back.getEquity().getCityRescueShares(c), g.getEquity().getCityRescueShares(c));
        }
        same(month, "the bonds' city face across a save", bondsNow.faceHeldByCity(), bondsWas.faceHeldByCity());
        same(month, "the bank's preferred across a save", back.getBank().preferredOutstanding(), g.getBank().preferredOutstanding());
        same(month, "...its arrears", back.getBank().getPreferredArrears(), g.getBank().getPreferredArrears());
        same(month, "...its warrants' shares", back.getBank().warrantSharesOut(), g.getBank().warrantSharesOut());
        // ...and what each of its holdings cost, and its record (0.7.39, FundLedger).
        same(month, "the fund's cost basis across a save", fundNow.getLedger().acbHeld(), fundWas.getLedger().acbHeld());
        same(month, "...what it realized", fundNow.getLedger().realized(), fundWas.getLedger().realized());
        same(month, "...its rows", fundNow.getLedger().getActivity().size(), fundWas.getLedger().getActivity().size());
        same(month, "the fund's transfer on the budget across a save",
                now.getNationalAccounts().getFundTransfer(), was.getNationalAccounts().getFundTransfer());
        // ...and the city's own rate and its curve, which the fund's bonds are marked on (0.7.14): the
        // debt market's last strike, carried whole (DebtManager.marketToSave()). In millionths of a point.
        same(month, "the city's rate across a save", back.getDebtManager().getRate() * 1e6, g.getDebtManager().getRate() * 1e6);
        same(month, "...and its ten-year rate", back.getDebtManager().curveRate(120) * 1e6, g.getDebtManager().curveRate(120) * 1e6);
        // ...and the auctions it has booked (CD2, D33): a reloaded city keeps the count, or the run's would depend on its saves.
        same(month, "the auctions counted across a save", back.getDebtManager().auctionSales(), g.getDebtManager().auctionSales());
        same(month, "...the tails over a point among them", back.getDebtManager().auctionTailsOverPoint(), g.getDebtManager().auctionTailsOverPoint());
        same(month, "...the short sales", back.getDebtManager().auctionShortSales(), g.getDebtManager().auctionShortSales());
        same(month, "...the face they sold", back.getDebtManager().getAuctionTally().faceSold(), g.getDebtManager().getAuctionTally().faceSold());
        same(month, "...and the largest tail, in millionths of a point", back.getDebtManager().largestTail() * 1e6, g.getDebtManager().largestTail() * 1e6);
        // The long sick (2026-09-11): the ring is a stock, and so is who it killed last month.
        double[] ringNow = back.getSickness().getState(), ringWas = g.getSickness().getState();
        for (int i = 0; i < ringWas.length; i++) {
            same(month, "the sick ring across a save (slot " + i + ")",
                    i < ringNow.length ? ringNow[i] * 1e4 : Double.NaN, ringWas[i] * 1e4);
        }

        /*
         * PRICES THAT ARE CACHES. Each of these is struck once a month and
         * read all month; the load path does not run the strike, so each has
         * to be carried. None was compared here until 2026-09-10, and three
         * were not carried: the economy's exchange rate read the founding 1.0
         * (every import at its founding price, next month's GDP 6.8% low),
         * the land office read its founding ground price (160x too cheap),
         * and the labour market's tightness read a flat 1.00 down the table.
         */
        same(month, "the exchange rate the economy trades at, across a save",
                now.getExchangeRate(), was.getExchangeRate());
        same(month, "the land office's ground price across a save",
                back.getLandManager().getAcquisitionCostPerSqFt(),
                g.getLandManager().getAcquisitionCostPerSqFt());
        same(month, "the land office's block level across a save",
                back.getLandManager().getMarket().getLevel(),
                g.getLandManager().getMarket().getLevel());
        for (WageBand band : WageBand.values()) {
            same(month, "the labour market's tightness across a save (" + band + ")",
                    back.getLabourMarket().getTightness(band),
                    g.getLabourMarket().getTightness(band));
        }
        /*
         * WAGES AGAINST THE INDEX, across a save (2026-09-21). The wage index
         * is a stock walked by a lag, the target it walks toward is struck in
         * the month, and the price index is restruck from its history - three
         * places a reload could leave wages chasing a different level from
         * the one the live city chases. See WAGES AGAINST THE INDEX above.
         */
        same(month, "the wage index across a save",
                back.getLabourMarket().getCostOfLiving(), g.getLabourMarket().getCostOfLiving());
        same(month, "...the level it is walking toward",
                back.getLabourMarket().getLivingTarget(), g.getLabourMarket().getLivingTarget());
        same(month, "...and the price index it is handed",
                back.getPriceIndex().getIndex(), g.getPriceIndex().getIndex());

        if (back.getPopulationManager().getPopulation() != pop) {
            flag(month, "population across a save",
                    back.getPopulationManager().getPopulation() + " != " + pop);
        }
        if (back.getPopulationManager().getWorkforce() != workforce) {
            flag(month, "workforce across a save",
                    back.getPopulationManager().getWorkforce() + " != " + workforce);
        }
    }

    static void same(int month, String what, double actual, double expected) {
        if (Math.round(actual * 10000) != Math.round(expected * 10000)) {
            flag(month, what, String.format("%.4f != %.4f", actual, expected));
        }
    }

    /* =================================================================== */

    static double lifetimeWriteOffs;
    /** The bank's paid-in capital at its lowest, the month, and the most its two parts were ever off its equity (0.7.13, round 2). */
    static double lowestPaidIn = Double.POSITIVE_INFINITY, worstSplitOff;
    static int lowestPaidInMonth = -1;
    static double lifetimeHouseholdWriteOffs;

    /* ---------------- what the accounts added back (0.7.136, batch FX1) ---------------- */

    /** The inventory terms in NationalAccounts.getWrittenOffAddedBack()'s order. */
    static final String[] ADDED_BACK_TERMS = { "food", "materials", "luxuries", "held goods" };
    /** Months each term added a write-off back, the first, and the largest with its month. */
    static final int[] addedBackMonths = new int[ADDED_BACK_TERMS.length], addedBackFirst = { -1, -1, -1, -1 },
            addedBackWorstMonth = new int[ADDED_BACK_TERMS.length];
    static final double[] addedBackWorst = new double[ADDED_BACK_TERMS.length];
    /** The events printed as they happen, each term's first few: enough to say where a trace moved. */
    static final int EVENTS_PRINTED = 12;

    /** The month's write-offs the accounts added back, counted term by term, and each term's first few printed - nothing printed for a harness that borrows run() with no report to print to. */
    static void countAddedBack(Game g) {
        int m = g.getMonth();
        double[] back = g.getEconomyManager().getNationalAccounts().getWrittenOffAddedBack();
        for (int i = 0; i < back.length && i < ADDED_BACK_TERMS.length; i++) {
            if (!(back[i] > 0)) continue;
            if (addedBackMonths[i]++ < EVENTS_PRINTED && out != null) {
                out.printf("   ADDED BACK m%d: %s written off, %,.2f added back to the stock term%n", m, ADDED_BACK_TERMS[i], back[i]);
            }
            if (addedBackFirst[i] < 0) addedBackFirst[i] = m;
            if (back[i] > addedBackWorst[i]) { addedBackWorst[i] = back[i]; addedBackWorstMonth[i] = m; }
        }
    }

    /* ---------------- the city's fund and the bank's rescue (0.7.14) ---------------- */

    /** Presses of the Bank tab's button that resolved the bank (-Dplaytest.rescue=BUTTON). */
    static int buttonPresses;
    /** Offers accepted after borrowing for them on the funding page's bond, and what that bond raised. */
    static int offersFunded;
    static double offerFundingRaised;

    /**
     * ACCEPTS THE BANK'S OFFER, the way the page lets a player: a treasury
     * short of it takes the funding page's first offer - the build screen's
     * twenty-year bond, sized to the gap - and then pays. If it still cannot,
     * the offer waits for next month.
     */
    static void acceptTheOffer(Game g) {
        double gap = g.preferredOfferShortBy();
        if (gap > 0) {
            double before = g.getCash();
            g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, g.fundingLot("Term"));
            notePaper(g, "the bank's preferred (the offer's funding page)");
            if (g.getCash() > before) { offersFunded++; offerFundingRaised += g.getCash() - before; }
        }
        g.acceptPreferredOffer();
    }

    /**
     * THE CITY'S STAKE IN ITS BANK AFTER EACH RESCUE: at the resolution, then
     * five, ten and twenty-five years on, and the first months it is under
     * half and under a tenth - until the next resolution takes it back to
     * everything. One row a resolution.
     */
    static final class Stake {
        int month;
        double at = Double.NaN, five = Double.NaN, ten = Double.NaN, twentyFive = Double.NaN;
        int under50 = -1, under10 = -1, endedBy = -1;
        double lowest = 1;
    }
    static final List<Stake> stakes = new ArrayList<>();
    static int resolutionsSeen;
    /** The fund's value, its cash and the most of any company its market book held, over the run. */
    static double fundPeak, fundCashShareSum;
    static int fundMonths;
    /** The warrants' shares taken at expiry, at the price the month they were taken (share counts move with the exchange's splits, so the count alone does not add up across a run). */
    static double warrantSharesSeen, warrantValueTaken;
    static int warrantExercises;
    static final double[] mostHeld = new double[Equity.COMPANIES.length];
    /** The fund against its cap (RB1): company-months its market book held over OWNERSHIP_LIMIT, of company-months with shares; the months it paid anything of its transfer from idle cash, and that money. */
    static int overCapCompanyMonths, companyMonthsWithShares, idleTransferMonths;
    static double idleTransferPaid;

    static void watchTheStake(Game g) {
        List<TreasuryFund.Resolution> all = g.getFund().getResolutions();
        while (resolutionsSeen < all.size()) {
            if (!stakes.isEmpty() && stakes.get(stakes.size() - 1).endedBy < 0) {
                stakes.get(stakes.size() - 1).endedBy = all.get(resolutionsSeen).month();
            }
            Stake s = new Stake();
            s.month = all.get(resolutionsSeen).month();
            stakes.add(s);
            resolutionsSeen++;
        }
        double stake = g.cityStakeInBank();
        double taken = g.getFund().getWarrantSharesTaken();
        if (taken > warrantSharesSeen) {
            warrantValueTaken += (taken - warrantSharesSeen) * g.getExchange().price(Equity.BANK);
            warrantExercises++;
            warrantSharesSeen = taken;
        }
        if (!stakes.isEmpty()) {
            Stake s = stakes.get(stakes.size() - 1);
            int since = g.getMonth() - s.month;
            if (Double.isNaN(s.at)) s.at = stake;
            if (since >= 60 && Double.isNaN(s.five)) s.five = stake;
            if (since >= 120 && Double.isNaN(s.ten)) s.ten = stake;
            if (since >= 300 && Double.isNaN(s.twentyFive)) s.twentyFive = stake;
            if (stake < .5 && s.under50 < 0) s.under50 = g.getMonth();
            if (stake < .1 && s.under10 < 0) s.under10 = g.getMonth();
            s.lowest = Math.min(s.lowest, stake);
        }
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            double shares = g.getEquity().getShares(c);
            if (!(shares > 0)) continue;
            companyMonthsWithShares++;
            if (g.getEquity().getCityMarketShares(c) > TreasuryFund.OWNERSHIP_LIMIT * shares * (1 + 1e-9)) overCapCompanyMonths++;
        }
        if (g.getFund().getTransferFromIdle() > 0) {
            idleTransferMonths++;
            idleTransferPaid += g.getFund().getTransferFromIdle();
        }
        double value = g.fundValue();
        if (value > 0) {
            fundPeak = Math.max(fundPeak, value);
            fundCashShareSum += g.getFund().getCash() / value;
            fundMonths++;
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                double shares = g.getEquity().getShares(c);
                if (shares > 0) mostHeld[c] = Math.max(mostHeld[c], g.getEquity().getCityMarketShares(c) / shares);
            }
        }
    }

    /* ---------------- the fund's cost basis (0.7.39) ---------------- */

    /**
     * THE FUND'S LEDGER, MONTH BY MONTH (FundLedger; the project's
     * spec-fund-0739.md, 3.7, rule 3 - count a mechanic in a real run): the
     * identity FundLedgerCheck holds on a fixture - realized + the change in
     * unrealized = the change in what the shares and bonds are worth + what
     * sales and maturities brought in - what purchases and rescues cost -
     * read every month of the run, its worst kept; and the rows the month
     * wrote, by kind.
     */
    static double[] ledgerBefore;
    static double ledgerWorst;
    static int ledgerRuleRows, ledgerHandRows, ledgerMatured, ledgerWrittenDown, ledgerRescues;

    static double[] ledgerSnap(Game g) {
        TreasuryFund f = g.getFund();
        FundLedger l = f.getLedger();
        return new double[] { g.fundSharesValue() + g.fundBondsValue(), l.acbHeld() + f.getRescueCost(), l.realized(),
                f.getSharesBought() + f.getBondsBought(), f.getSharesSold() + f.getBondsSold() + f.getPrincipal(),
                f.getRescuesPaid() };
    }

    static void watchTheLedger(Game g) {
        double[] now = ledgerSnap(g);
        if (ledgerBefore != null) {
            double[] was = ledgerBefore;
            double lhs = (now[2] - was[2]) + ((now[0] - now[1]) - (was[0] - was[1]));
            double rhs = (now[0] - was[0]) + (now[4] - was[4]) - (now[3] - was[3]) - (now[5] - was[5]);
            ledgerWorst = Math.max(ledgerWorst, Math.abs(lhs - rhs) / Math.max(1, Math.abs(now[0])));
        }
        ledgerBefore = now;
        List<FundLedger.Activity> rows = g.getFund().getLedger().getActivity();
        for (int i = rows.size() - 1; i >= 0 && rows.get(i).month() == g.getMonth(); i--) {
            FundLedger.Activity a = rows.get(i);
            switch (a.kind()) {
                case FundLedger.BUY, FundLedger.SELL -> { if (a.hand()) ledgerHandRows++; else ledgerRuleRows++; }
                case FundLedger.MATURED -> ledgerMatured++;
                case FundLedger.WRITTEN_DOWN -> ledgerWrittenDown++;
                case FundLedger.RESCUE -> ledgerRescues++;
                default -> { }
            }
        }
    }

    /** A stake, in words: "84.4%", or "-" before it was read. */
    static String pct(double v) { return Double.isNaN(v) ? "-" : String.format("%.1f%%", v * 100); }

    /* ---------------- an Insane founding (0.7.14) ---------------- */

    /** What an Insane city was quoted on day 0 for its village, and what it borrowed in its first year. */
    static DebtQuote dayZeroBond, dayZeroNote;
    static double villageInvoice, firstYearBorrowed;
    static int insaneBorrowings;

    /**
     * THE PLAYER OF AN INSANE CITY BORROWS FIRST: the build screen's
     * twenty-year bond, sized to the village's invoice at a new city's prices
     * (Founding.whatItBuys()), before it places a house - the treasury holds
     * nothing and the clock will not run. What the day-0 quote was is kept
     * for the report.
     */
    static void borrowForTheVillage(Game g) {
        villageInvoice = Founding.whatItBuys(g.getBuildingManager().getTemplates(), 0, 0).village();
        dayZeroBond = g.quoteLongBondForCash(villageInvoice, Game.BUILD_BOND_YEARS, g.fundingLot("Term"));
        dayZeroNote = g.quoteTBill(villageInvoice, Game.BUILD_NOTE_MONTHS, g.fundingLot("Note"));
        double before = g.getCash();
        g.handleLongBondForCash(villageInvoice, Game.BUILD_BOND_YEARS, g.fundingLot("Term"));
        notePaper(g, "the village, borrowed for first (Insane)");
        firstYearBorrowed += Math.max(0, g.getCash() - before);
        insaneBorrowings++;
    }

    /**
     * ...AND BUILDS THE REST OF IT THE SAME WAY: a stage the treasury is
     * short of is borrowed for on the funding page's bond, sized to the gap
     * (Game.buildFundingGap()), and placed - the page a player is shown,
     * where the advisor's own rule (canService()) will not lend to a city
     * with no revenue. Only for an Insane founding's hand-built village.
     */
    static boolean buildOnTheFundingPage(Game g, String name, int quantity) {
        if (build(g, name, quantity)) return true;
        BuildingsTemplate t = template(g, name);
        if (t == null) return false;
        double gap = g.buildFundingGap(t, quantity);
        if (!(gap > 0)) return false;
        double before = g.getCash();
        g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, g.fundingLot("Term"));
        notePaper(g, quantity + " x " + name + " (the funding page, Insane)");
        if (g.getMonth() <= 13) firstYearBorrowed += Math.max(0, g.getCash() - before);
        insaneBorrowings++;
        return build(g, name, quantity);
    }

    /** The copper works the summary counts at the end (CU2), by their names in buildings.json; CopperRefiningCheck's played count reads the line. */
    static final String[] COPPER_WORKS = {"Copper Smelter", "Electrolytic Refinery", "Scrap Copper Refinery", "Rod Mill", "Wire & Cable Works"};

    /** Optional primary-state observers (QR1): founding baseline, then audited months; null in the normal harness. */
    static java.util.function.Consumer<Game> primaryCreated, monthObserved;

    public static void main(String[] args) throws Exception {

        out = System.out;
        resetTheFloat();
        for (int i = 0; i + 1 < args.length; i++) if (args[i].equals("--earth")) EARTH = args[i + 1];

        Path root = TempDirs.create("playtest");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));

        // The game narrates every month. Four thousand months of it is neither
        // fast nor readable, so it goes nowhere.
        PrintStream quiet = new PrintStream(new OutputStream() {
            @Override public void write(int b) { }
            @Override public void write(byte[] b, int off, int len) { }
        });

        // On the flag's preset (0.7.10): Standard when unset. See THE FOUNDING, AS A CHOICE.
        // ...and on the real Earth under --earth (0.7.121): ON THE REAL EARTH.
        Game g = new Game(files, played(EARTH));
        if (primaryCreated != null) primaryCreated.accept(g);
        if (OWNERS != null) g.getHouseholdBalance().setOwnerLine(OWNERS);
        retirementWatch = new RetirementWatch();
        landLedgerMonths = landLedgerDiffMonths = landLedgerWorstMonth = 0;
        landLedgerWorstSqFt = 0;
        bankFundingMonths = bankFundingCompletedMonths = deskStableBoundMonths = 0;
        windowRepricedMonths = windowCalls = windowCallsOwed = 0;
        windowCalled = windowCallsPaid = windowCallsLeft = 0;
        youngTown = new TradeWindow();
        bigCity = new TradeWindow();
        List<String> log = new ArrayList<>();
        long started = System.currentTimeMillis();
        traceOpen();

        System.setOut(quiet);
        try {
            g.run();
            if (monthObserved != null) monthObserved.accept(g);
            /*
             * THE DIAL'S HAND AND THE ROLLOVER, STATED (0.7.13). A new game
             * founds on the autopilot and rolls what falls due in the same
             * structure (Game.newGame()); this run founds through the
             * constructor, which does neither, so the setups say which they
             * are: the default setup is the dial by hand at its default rate,
             * the autopilot setup the autopilot - what they always meant - and
             * the rollover is ROLLOVER's, as a player now gets it.
             */
            g.getDebtManager().setAutopilot(AUTOPILOT);
            g.setRolloverMode(ROLLOVER);
            // ...and its map, kept up from here on (0.7.60): THE CITY MAP, WATCHED.
            g.getCityMap();
            layoutOn = true;
            // ...and the rescue setting and the fund's dial (0.7.14), as the
            // flags say: the constructor founds on the button at 0.
            g.setRescueMode(RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
            g.getExchange().setShortSelling(SHORTS);
            g.setFundDial(FUND_DIAL);
            if (ADVANCES_MONTHS != null) g.getCentralBank().setAdvancesCeilingMonths(ADVANCES_MONTHS);
            if (INFLATION_TARGET != null) g.getDebtManager().setInflationTarget(INFLATION_TARGET);
            // ...and the refiners' money gate (0.7.82; 0.7.112): MONEY_GATE, the counterfactual; unset, the rule in force.
            if ("borrowing".equalsIgnoreCase(MONEY_GATE)) g.getSectors().refining().planner()
                    .setMoneyGate(ham.citybuildersim.sectors.SpreadPlanner.ON_ITS_BORROWING);
            else if ("whole".equalsIgnoreCase(MONEY_GATE)) g.getSectors().refining().planner()
                    .setMoneyGate(ham.citybuildersim.sectors.SpreadPlanner.ON_ITS_WHOLE_COST);

            /* ---------- founding: a few months at a time, by hand ---------- */
            /*
             * ENSEMBLE MODE: -Dplaytest.seed=N nudges the founding order - a few
             * houses more, a month or two longer - so that a set of runs can be
             * compared as a distribution. The game is deterministic and four
             * thousand months amplify any change into a different city, so a
             * single run before and after a change measures the change plus the
             * weather. Six seeds either side is the least that separates them.
             * Seed 0 (the default) is the run as it has always been.
             */
            int seed = Integer.getInteger("playtest.seed", 0);
            // ...and its D$ a market of its own (XR1): seed 0 keeps the world's.
            seedMarket(g, seed);
            /*
             * THE HEALTH DIALS, FOR THE ENSEMBLE (2026-09-19):
             * -Dplaytest.healthFee=<scale> and -Dplaytest.healthPremium=<rate>
             * set the two TaxPolicy dials at the founding and leave them for
             * the run, so eight seeds at a setting can be laid beside eight
             * at the default. Unset, the defaults stand and this is a no-op.
             */
            String feeScale = System.getProperty("playtest.healthFee");
            String premium = System.getProperty("playtest.healthPremium");
            if (feeScale != null) {
                g.getEconomyManager().getTaxPolicy().setHealthFeeScale(Double.parseDouble(feeScale));
            }
            if (premium != null) {
                g.getEconomyManager().getTaxPolicy().setHealthPremiumRate(Double.parseDouble(premium));
            }
            /*
             * THE PRICE OF A PLACE, FOR THE ENSEMBLE (2026-09-21):
             * -Dplaytest.tuitionScale=<x>, -Dplaytest.grantBasis=<WAGE_SHARE |
             * FIXED | SURPLUS_SHARE | TUITION_SHARE>, -Dplaytest.grantAmount=<in
             * the basis's unit> and -Dplaytest.loanRate=<annual> set the four
             * education dials at the founding and leave them for the run.
             *
             * AND -Dplaytest.schools=true BUILDS THE SCHOOLS, because the
             * advisor never does: the default run ends its 4,002 months with
             * "students 0", so a dial on a grant, a loan or a price has
             * nothing to reach in any seed - a mechanic the fixture never
             * touches is a mechanic no run has ever tested, the K1 rule the
             * policy rate above was added under. Under the flag the schools
             * go up as the city grows big enough to carry them - asked at the
             * end of the founding and at every stop after it (ensureSchools) -
             * and the same flag at the default dials is the control. Unset,
             * none of this runs and the output is the run as it has always
             * been.
             */
            String tuitionScale = System.getProperty("playtest.tuitionScale");
            String grantBasis = System.getProperty("playtest.grantBasis");
            String grantAmount = System.getProperty("playtest.grantAmount");
            String loanRate = System.getProperty("playtest.loanRate");
            if (tuitionScale != null) {
                g.getEconomyManager().getTaxPolicy().setTuitionScale(Double.parseDouble(tuitionScale));
            }
            if (grantBasis != null || grantAmount != null) {
                TaxPolicy dials = g.getEconomyManager().getTaxPolicy();
                TaxPolicy.GrantBasis basis = grantBasis == null ? dials.getGrantBasis()
                        : TaxPolicy.GrantBasis.valueOf(grantBasis.trim().toUpperCase());
                double amount = grantAmount == null ? dials.getGrantAmount() : Double.parseDouble(grantAmount);
                dials.setGrant(basis, amount);
            }
            if (loanRate != null) {
                g.getEconomyManager().getTaxPolicy().setStudentLoanRate(Double.parseDouble(loanRate));
            }
            educationSet = tuitionScale != null || grantBasis != null || grantAmount != null
                    || loanRate != null || SCHOOLS;
            // An Insane city borrows first (0.7.14): see borrowForTheVillage().
            if (FOUNDING == Founding.Preset.INSANE) borrowForTheVillage(g);
            // ...and automatic building on from the founding (0.7.73, -Dplaytest.autobuild).
            startAutomaticWorks(g);
            villageBuild(g, "House", 40 + seed % 4);
            villageBuild(g, "Convenience Store", 3);
            /*
             * AND A FIELD, SINCE 2026-09-13. A town is founded where there is
             * food, and since the tenth sector exists the mills the advisor
             * builds have to buy their crops - from the world, at the ceiling,
             * if nobody here grows any. That import bill lands on a city of
             * four hundred people and it shows: without a field the founding
             * transient runs four months and 2.7 households with nowhere,
             * with one it runs a single month and 1.3. A Mixed Farm is $312k
             * and six city blocks, which is what a founding settlement can
             * afford and roughly what it would do.
             */
            villageBuild(g, "Mixed Farm", 2);
            runPlayer(g, 3 + (seed / 4) % 3);
            villageBuild(g, "House", 20 + (seed / 12) % 3);
            runPlayer(g, 4);
            villageBuild(g, "Convenience Store", 2);
            villageBuild(g, "Construction Depot", 1);
            runPlayer(g, 5);
            advise(g);
            runPlayer(g, 6);
            ensureSchools(g);
            childcareWhenNeeded(g);

            log.add(era(g, "founded, played by hand"));

            /* ---------- then the real rhythm ---------- */
            int stop = 0;
            int slot = 1;
            int nextCheckpoint = 250;

            while (g.getMonth() < TARGET_MONTHS) {

                stop++;

                // A skip, of the length a person actually clicks: mostly a
                // year or a decade, occasionally a century.
                int skip = switch (stop % 6) {
                    case 0 -> 100;
                    case 1 -> 12;
                    case 2 -> 24;
                    case 3 -> 60;
                    case 4 -> 6;
                    default -> 120;
                };
                // ...and an attentive player will not let a century go by. See
                // the note on ATTENTIVE above; without the flag this is the
                // same unbounded skip it always was.
                skip = Math.min(skip, longestSkip());
                // ...and across it the player keeps an eye on its ground, a look whenever BuildAdvice.HORIZON months have
                // passed since the last (LP-G1, THE GROUND, WATCHED ACROSS A SKIP); the skip is the same length.
                skipWatchingGround(g, Math.min(skip, TARGET_MONTHS - g.getMonth()), () -> runPlayer(g, 1));
                ensureSchools(g);
                childcareWhenNeeded(g);

                // Look at the city, fix the worst thing, then a few hands-on
                // months watching what that did - the way anyone plays.
                for (int move = 0; move < movesPerLook(); move++) {
                    if (advise(g) == null) break;
                    runPlayer(g, 1);
                }
                runPlayer(g, 2);

                /*
                 * ...AND IT BORROWS ABROAD NOW AND AGAIN.
                 *
                 * The funding path above only reaches for a bond when a build
                 * is refused, and this city is rich enough by year forty that
                 * it never is - so four thousand months went by with the whole
                 * foreign-debt mechanism untouched, and the run proved exactly
                 * nothing about it. This is not the advisor being clever; it is
                 * the harness making sure the code under test actually runs.
                 *
                 * Deliberately naive, in the way a first-time player is naive:
                 * take the cheap dollars when they are on offer, convert them,
                 * spend them at home, and find out later what that costs.
                 */
                if (stop % 19 == 0) {
                    DebtManager m = g.getDebtManager();
                    if (m.foreignWindowOpen() && m.foreignRate() < m.getRate()) {
                        // In US dollars, which the model keeps in their founding units through every reform: the floor is not divided; the rate's is (REV-CUR1 4).
                        double ask = Math.max(5_000 * PriceLevel.FACTOR,
                                usdFor(g, g.getEconomyManager().getMonthGdp() * .5));
                        /*
                         * TWENTY YEARS, home or abroad, since 0.7.1: term
                         * loans are issued at 10, 20, 30, 40 or 50 years
                         * (LongTermBond.MATURITIES), and the twenty-five this
                         * asked for until then is refused. Twenty is the term
                         * the build-funding path above has always used.
                         */
                        if (BORROW_AT_HOME) {
                            // The same money, at home - see THE CITY'S OWN PAPER.
                            double local = localFor(g, ask);
                            g.handleLongBondForCash(local, 20, g.fundingLot("Term"));
                            log.add(String.format("  m%-5d borrowed $%,.0fk at home at %.2f%%",
                                    g.getMonth(), local, m.getRate() * 100));
                        } else {
                            g.handleForeignLogic("Term", ask, 20, BondMarket.fundingLot(g, "Term", "USD"), false);
                            log.add(String.format("  m%-5d borrowed US$%,.0fk abroad at %.2f%%",
                                    g.getMonth(), ask, m.foreignRate() * 100));
                        }
                        notePaper(g, "cheap money taken because it was cheap (every 19th stop)");
                    }
                }

                // Land price used to be a dial the player turned. It is the
                // market's now, so what a player actually does instead is go
                // and buy some - which changes the price by changing how full
                // the city is.
                if (stop % 13 == 0) {
                    LandParcel spare = g.getLandManager().getMarket().bestValue();
                    // What it costs in local money today (0.7.6): priced in dollars.
                    if (spare != null && spare.localPrice(g.getForeignAccounts().getRate())
                            < g.getCash() * .1) {
                        g.buyLandParcel(spare.getId());
                    }
                }

                // Scrap something now and then. Demolition is the one thing a
                // player does that makes the city smaller, and the load path
                // has been wrong about it before.
                if (stop % 19 == 0) {
                    BuildingsTemplate house = template(g, "House");
                    if (house != null && g.getBuildingManager().getQuantity(house.getId()) > 60) {
                        double held = MoneyAudit.householdsHeld(g);
                        g.homesDestroyed(house, 10);   // HO1: lost where they stand, whoever owned them - a home with a family's title is nobody's to retire
                        // HL2: ...and the land's payment the owners took is the player's, between months: the chain reads the gap without it.
                        chainActs += MoneyAudit.householdsHeld(g) - held;
                    }
                }

                // Save and reload against a live city, on whatever state the
                // run happens to be in.
                if (stop % 7 == 0) {
                    roundTrip(g, files, slot);
                    if (primaryCreated != null) primaryCreated.accept(g);
                    slot = (slot % 9) + 1;
                }

                if (g.getMonth() >= nextCheckpoint) {
                    log.add(era(g, "checkpoint"));
                    log.add(creditEra(g));
                    log.add(bankEra(g));
                    if (WAGES) log.add(wageEra(g));
                    nextCheckpoint += 250;
                }
            }

            log.add(era(g, "final"));
            if (WAGES) log.add(wageEra(g));

        } catch (Throwable t) {
            if (passiveObserver != null) throw new IllegalStateException("passive observation stopped", t);
            System.setOut(out);
            out.println("\n!!! THREW at month " + g.getMonth() + ": " + t);
            for (StackTraceElement s : t.getStackTrace()) {
                out.println("      " + s);
                if (s.getClassName().startsWith("ham.")) { }
            }
            flag(g.getMonth(), "the simulation threw", t.toString());
        } finally {
            System.setOut(out);
        }

        long seconds = (System.currentTimeMillis() - started) / 1000;

        /* ---------------------------- the report ---------------------------- */

        out.println("=================================================================");
        out.println("  PLAYED BY: " + (ATTENTIVE
                ? "somebody paying attention - yearly, eight moves a look"
                : "somebody who checks in every few decades - the default"));
        out.println("  LONG PLAYTEST - " + g.getMonth() + " months ("
                + (g.getMonth() / 12) + " years) in " + seconds + "s");
        if (g.getFounding().isOnEarth()) {
            out.println("  ON THE REAL EARTH: " + (earthPlace == null ? "" : earthPlace + ", ")
                    + EarthSite.latLonWords(g.getFounding().getEarthLat(), g.getFounding().getEarthLon()) + ", the site "
                    + String.format("%.0f m", Math.hypot(g.getCityLand().siteX() + 0.5 - World.SIDE / 2.0, g.getCityLand().siteY() + 0.5 - World.SIDE / 2.0) * World.PLOT_M)
                    + " from it; data " + EarthSite.shortId(g.getFounding().getEarthData()));
            // ...and the ground it owns at the end by relief, and what the works stand on of the steep (ET2, BUILDABLE BY SLOPE): a generated world's is all flat, and prints none of this.
            LandManager ground = g.getLandManager();
            out.printf("  ITS GROUND AT THE END: flat %.3f km2, foothill %.3f, steep %.3f (of it very steep %.3f); works on the steep %.3f km2, steep ground no works stands on %.3f%n",
                    LandManager.km2(ground.getFlatSqFt()), LandManager.km2(ground.getFoothillSqFt()), LandManager.km2(ground.getSlopeSqFt()),
                    g.getCityLand().totalReliefKm2(CityLand.RELIEF_VERY_STEEP), LandManager.km2(ground.getWorksOnSlopeSqFt()),
                    LandManager.km2(ground.idleSlopeSqFt()));
            // ...and (ET5) where that ground lies, by landmass, when the city owns any off its home one: a city on one landmass prints nothing here, exactly what it printed before.
            String landmasses = landmassesLine(ground);
            if (landmasses != null) out.println(landmasses);
        }
        out.println("=================================================================\n");

        for (String line : log) {
            out.println(line);
        }

        out.println();
        out.println("  months a skip did not run (stepped instead; an empty treasury until 0.7.15): "
                + refusedSkips);
        out.printf("  most crowded the city ever got: %.0f%% of what its buildings"
                + " comfortably hold (month %d)%n", worstCrowding * 100, worstCrowdingMonth);
        out.printf("  people who moved in: %,.0f   people who left: %,.0f%n",
                totalArrivals, totalDepartures);
        out.printf("  unemployment: %.1f%% at the end, worst %.1f%%%n",
                lastUnemployment * 100, worstUnemployment * 100);
        {
            // The people outside the families (2026-09-11).
            Unemployment u = g.getUnemployment();
            FamilyModel f = g.getFamilies();
            double unhousedFamilies = 0;
            for (double v : f.unhousedPeopleByBand()) unhousedFamilies += v;
            out.printf("  outside the families: on EI %,.0f  off EI %,.0f  unhoused %,.0f (evicted %,.0f)"
                    + "  students %,.0f  orphans %,.0f%n",
                    u.onEi(), u.getOffEi(), unhousedFamilies + u.getUnhoused(), u.getUnhoused(),
                    f.getSeekers(FamilyModel.Seeker.STUDENT), f.getOrphansTotal());
            out.printf("  over the run: %,.0f evicted, %,.0f of them left the city; most with no home %,.0f (month %d); most orphans %,.0f%n",
                    totalEvicted, totalLeftBroke, worstUnhoused, worstUnhousedMonth, worstOrphans);
            out.printf("  EI: $%,.0fk paid last month, $%,.0fk of premiums; grants $%,.0fk;"
                    + " student loans owed $%,.0fk%n",
                    g.getEconomyManager().getEiBenefits(), g.getEconomyManager().getEiPremiums(),
                    g.getEconomyManager().getStudentGrants(), g.getHouseholdBalance().totalStudentDebt());
            HouseholdBalance hb = g.getHouseholdBalance();
            Household poorest = hb.cell(FamilyStructure.SINGLE_ADULT, PayTier.UNSKILLED);
            out.printf("  what one of them has: on EI $%,.1fk saved $%,.1fk owed | EI run out $%,.1fk / $%,.1fk"
                    + " | lost their home $%,.1fk / $%,.1fk | unskilled single $%,.1fk / $%,.1fk%n",
                    hb.unemployed(UnemployedHousehold.Status.ON_EI).savings(), hb.unemployed(UnemployedHousehold.Status.ON_EI).debt(),
                    hb.unemployed(UnemployedHousehold.Status.OFF_EI).savings(), hb.unemployed(UnemployedHousehold.Status.OFF_EI).debt(),
                    hb.unemployed(UnemployedHousehold.Status.UNHOUSED).savings(), hb.unemployed(UnemployedHousehold.Status.UNHOUSED).debt(),
                    poorest.savings(), poorest.debt());
        }
        out.printf("  months with a pay tier in decline: %d   months anybody left: %d%n",
                monthsAnyTierDeclining, monthsPeopleLeft);
        out.printf("  off sick: %.1f%% at the end, worst %.1f%%, %.1f%% averaged over the run%n",
                lastSickRate * 100, worstSickRate * 100,
                monthsObserved > 0 ? workLostToIllness / monthsObserved * 100 : 0);
        out.printf("  outbreaks: %d, ill for %d months of %d%n",
                outbreaks, monthsInOutbreak, monthsObserved);
        {
            Sickness sick = g.getSickness();
            double illTotal = 0;
            for (double v : illnessDeathsByBand) illTotal += v;
            out.printf("  the long sick: %,.0f ill more than two months at the end (worst %,.0f, month %d),"
                    + " %.1f died of it last month, recovery %.0f%%%n",
                    sick.peoplePastTwoMonths(g.getCohorts()), worstLongSick, worstLongSickMonth,
                    sick.getLastDeaths(), sick.getLastRecovery() * 100);
            out.printf("  died of illness over the run: %,.0f of %,.0f deaths (%.1f%%) - babies %,.0f"
                    + "  children %,.0f  teens %,.0f  adults %,.0f  seniors %,.0f%n",
                    illTotal, allDeaths, allDeaths > 0 ? illTotal / allDeaths * 100 : 0,
                    illnessDeathsByBand[0], illnessDeathsByBand[1], illnessDeathsByBand[2],
                    illnessDeathsByBand[3], illnessDeathsByBand[4]);
            // R0b: how often the causes of 1900 fired over the run, each cause's dead from the causes' own book;
            // since MED2 the book holds today's causes too, named shares of the base, so the line is the named causes'
            double causesTotal = 0;
            StringBuilder causeLine = new StringBuilder();
            for (CausesOfDeath.Cause cause : CausesOfDeath.Cause.values()) {
                double dead = g.getCausesOfDeath().getTotalDeaths(cause);
                causesTotal += dead;
                causeLine.append(causeLine.length() == 0 ? "" : ", ").append(cause.label())
                        .append(String.format(" %,.0f", dead));
            }
            out.printf("  died of the named causes over the run: %s (%.1f%% of deaths)%n",
                    causeLine, allDeaths > 0 ? causesTotal / allDeaths * 100 : 0);
            out.printf("  everyone who died over the run: babies %,.0f  children %,.0f  teens %,.0f  adults %,.0f"
                    + "  seniors %,.0f  - of whom orphans %,.0f and with no home %,.0f%n",
                    deathsByBandRun[0], deathsByBandRun[1], deathsByBandRun[2], deathsByBandRun[3],
                    deathsByBandRun[4], orphanDeathsRun, unhousedDeathsRun);
        }
        {
            Crime crime = g.getCrime();
            out.printf("  crime: %.2fx Canada's at the end (%,.0f a year per 100k), mean %.2fx, worst %.2fx in month %d;"
                    + " police coverage %.0f%% at the end, mean %.0f%%%n",
                    crime.getRateVsCanada(), crime.getRatePer100k(),
                    crimeMonths > 0 ? crimeVsSum / crimeMonths : 0, worstCrimeVs, worstCrimeMonth,
                    crime.getCoverage() * 100, crimeMonths > 0 ? coverageSum / crimeMonths * 100 : 0);
            out.printf("  the reasons at the end: no home %.0f  past EI %.0f  short %.0f  on EI %.0f  crowded %.0f"
                    + "  no reason %.0f  too few police %.0f crimes a month%n",
                    crime.getCrimes(Crime.Cause.NO_HOME), crime.getCrimes(Crime.Cause.PAST_EI),
                    crime.getCrimes(Crime.Cause.SHORT_OF_MONEY), crime.getCrimes(Crime.Cause.ON_EI),
                    crime.getCrimes(Crime.Cause.CROWDED), crime.getCrimes(Crime.Cause.NO_CAUSE),
                    crime.getCrimes(Crime.Cause.FEW_POLICE));
            out.printf("  prisons: %,.0f inside at the end (worst %,.0f, %,.0f per 100k), %,.0f caught over the run,"
                    + " %,.0f of them not held; killed %,.0f; stolen $%,.0f; police stations %d, HQs %d, jails %d,"
                    + " penitentiaries %d%n",
                    crime.prisoners(), worstPrisoners, crime.getPrisonersPer100k(), caughtRun, notHeldRun,
                    killedRun, stolenRun * 1000, qty(g, "Police Station"), qty(g, "Police Headquarters"),
                    qty(g, "Jail"), qty(g, "Penitentiary"));
        }

        /* -------------------------------------------------------------------
           BUSINESS SERVICES - and the point of printing it is the MECHANISM,
           not the size of the city.

           The eight-seed median cannot resolve a ten percent effect: the crime
           batch established that seven hundredths of a point on the sick rate
           ends two seeds nine percent smaller. So what has to be visible here
           is whether the thing WORKS - does it open, does it employ the band it
           is meant to, does the wage bill rise as it hires, does the currency
           close it, and did the licence gate ever bind.
           ------------------------------------------------------------------- */
        {
            ham.citybuildersim.sectors.BusinessServices bs = g.getSectors().businessServices();
            double seats = bs.getSeats();
            out.printf("  business services: %,.0f seats (%,.0f support, %,.0f back office, %,.0f engineering)"
                    + " in %d centres, %d offices%n",
                    seats, bs.getCapacity(Good.SUPPORT_WORK), bs.getCapacity(Good.BACK_OFFICE_WORK),
                    bs.getCapacity(Good.ENGINEERING_WORK),
                    qty(g, "Contact Centre") + qty(g, "Shared Services Centre"),
                    qty(g, "Engineering Services Office"));
            if (seats > 0) {
                out.printf("  what the world pays a seat: support $%,.0f  back office $%,.0f  engineering $%,.0f"
                        + " - wages take %.0f%% of it%n",
                        bs.priceOfSeat(Good.SUPPORT_WORK) * 1000,
                        bs.priceOfSeat(Good.BACK_OFFICE_WORK) * 1000,
                        bs.priceOfSeat(Good.ENGINEERING_WORK) * 1000,
                        bs.payrollShare() * 100);
                out.printf("  its books: revenue $%,.0fk, payroll $%,.0fk, net $%,.0fk a month;"
                        + " %d write-down(s), %d month(s) of losses%n",
                        bs.statement().revenue, bs.statement().payroll, bs.statement().netIncome,
                        g.getEconomyManager().getBusinessDebtManager()
                                .getRestructureCount(Sectors.BUSINESS_SERVICES),
                        g.getBusinessInvestment().getLossMonths(Sectors.BUSINESS_SERVICES));
            }
            out.printf("  over the run: %,.0f seats at the peak (month %d), seats standing for %,d months of %d,"
                    + " last in month %,d; $%,.0fk sold abroad%n",
                    peakSeats, peakSeatsMonth, monthsWithSeats, g.getMonth(), lastSeatMonth,
                    serviceExportsRun);
            out.printf("  could it staff one? contact %.0f%%  shared %.0f%%  engineering %.0f%% (it wants %.0f%%)%n",
                    bs.staffing(g.getBuildingManager().getTemplateByName("Contact Centre"), 1).share * 100,
                    bs.staffing(g.getBuildingManager().getTemplateByName("Shared Services Centre"), 1).share * 100,
                    bs.staffing(g.getBuildingManager().getTemplateByName("Engineering Services Office"), 1).share * 100,
                    ham.citybuildersim.sectors.BusinessServices.MIN_STAFFABLE_TO_ORDER * 100);
            double[] sup = g.getPopulationManager().supplyByBand();
            double[] pst = g.getPopulationManager().staffablePostsByBand();
            StringBuilder sb = new StringBuilder("  spare workers by band:");
            for (WageBand b : WageBand.values()) {
                sb.append(String.format("  %s %,.0f", b.name().toLowerCase(),
                        Math.max(0, sup[b.ordinal()] - pst[b.ordinal()])));
            }
            out.println(sb);
            CapitalFlows cf = g.getCapitalFlows();
            out.printf("  the carry trade: $%,.0fk borrowed and standing (peak $%,.0fk) on a %.2f-point spread;"
                    + " $%,.0fk lent and $%,.0fk repaid over the run, $%,.0fk of coupons%n",
                    cf.getCarryStock() * 1000, cf.getPeakCarryStock() * 1000,
                    cf.getCarrySpread() * 100,
                    cf.getLifetimeCarryBorrowed() * 1000, cf.getLifetimeCarryRepaid() * 1000,
                    cf.getLifetimeCarryInterest() * 1000);
            out.printf("  ...against the bank: book $%,.0fk of which carry $%,.0fk, headroom $%,.0fk%n",
                    g.getBank().getBook() * 1000, g.getBank().getCarryBook() * 1000,
                    g.getBank().headroom() * 1000);
            double spare = g.getPopulationManager().spareLicences(JobType.UNIV_HIGHTECH_ENG);
            out.printf("  engineering licences: %,.0f held, %,.0f spare, %,.0f needed to open an office%n",
                    g.getPopulationManager().getLicensed(JobType.UNIV_HIGHTECH_ENG), spare,
                    120 * Game.LICENCE_COVER_TO_OPEN);
        }

        /*
         * The health service, which in this run is a service the advisor never
         * builds - the private sector correctly will not touch healthcare, and
         * nobody is playing. So these lines are the DO-NOTHING case, and that is
         * what makes them worth printing: they are the floor a player is
         * measured against.
         */
        /*
         * THE SECOND-HAND CAR MARKET (2026-09-17), which is a poverty measure
         * dressed as a transport one. A household puts the car up when the wage
         * no longer buys the food and half a year of that gap is more than it
         * has saved or can borrow, so a run where cars change hands every month
         * is a run with families in trouble every month - and the SHARE that
         * found a buyer is the other half of it, because the month everybody is
         * selling is the month nobody is buying.
         */
        out.printf("  the used-car market: %,.0f offered over the run, %,.0f sold"
                + " (%.0f%% found a buyer), %,.0f households gave one up last month%n",
                usedOffered, usedSold, usedOffered > 0 ? usedSold / usedOffered * 100 : 0,
                g.getUsedCarsTraded());
        if (usedSold > 0) {
            out.printf("  ...and it went for %.0f%% of a new car at best, %.0f%% at worst"
                    + " (the floor is %.0f%%, and a city all selling at once reaches it)%n",
                    usedDearest * 100, usedCheapest * 100,
                    HouseholdBalance.USED_CAR_FLOOR * 100);
        }

        Healthcare hc = g.getHealthcare();
        out.printf("  healthcare: $%,.0fk a month, %.0f%% covered by fees%n",
                hc.getGrossCost(), hc.getCostRecovery() * 100);
        /*
         * THE PRICE AT THE CLINIC DOOR (2026-09-19): the two dials, what the
         * premium raised, who the fee turned away, the coverage the sick rate
         * actually read, and the deaths per thousand a year - the figures the
         * ensemble table is read off.
         */
        {
            TaxPolicy dials = g.getEconomyManager().getTaxPolicy();
            HouseholdBalance hb = g.getHouseholdBalance();
            out.printf("  the price at the door: fees x%.2f (break-even x%.2f), premium %.2f%% raised $%,.0fk;"
                    + " priced out last month %,.0f (childcare %,.0f / general %,.0f / senior %,.0f),"
                    + " %,.0f a month over the run, fees skipped $%,.0fk last month and $%,.0fk over the run;"
                    + " could pay: childcare %.0f%% general %.0f%% senior %.0f%%, general coverage %.0f%%;"
                    + " deaths %.2f per 1,000 a year%n",
                    dials.getHealthFeeScale(), hc.breakEvenScale(),
                    dials.getHealthPremiumRate() * 100, g.getEconomyManager().getHealthPremiums(),
                    hc.getPricedOutTotal(), hc.getPricedOut(CareType.CHILDCARE),
                    hc.getPricedOut(CareType.GENERAL), hc.getPricedOut(CareType.SENIOR),
                    monthsObserved > 0 ? pricedOutSum / monthsObserved : 0,
                    hb.getCareSkipped(), careSkippedSum,
                    hc.getAffordability(CareType.CHILDCARE) * 100,
                    hc.getAffordability(CareType.GENERAL) * 100,
                    hc.getAffordability(CareType.SENIOR) * 100,
                    g.getHealth().getCoverage() * 100,
                    personMonths > 0 ? allDeaths / personMonths * 12 * 1000 : 0);
        }
        out.printf("  funerals: %,.0f buried and %,.0f cremated last month,"
                + " %,.0f plots used, %,.0f lying unburied%n",
                hc.getBurials(), hc.getCremations(), hc.getPlotsUsed(), hc.getUnburied());
        out.printf("  the dead waited: anybody unburied at the end of %,d months; death care served first in %,d"
                + " (months %,d to %,d)%n", monthsUnburied, monthsDeathCareFirst, firstDeathCareFirst, lastDeathCareFirst);
        out.printf("  the builders' depots first: a depot on site and served off the top in %,d months (months %,d to %,d),"
                + " %,d of them beside death care; %,.0f points over their crews' share%n",
                monthsBuildersFirst, firstBuildersFirst, lastBuildersFirst, monthsBothFirst, buildersFirstPoints);
        out.printf("  water works first: water short at the end of %,d months, a works of the city's on site in %,d of them; served first in %,d"
                + " (months %,d to %,d), %,.0f points over their crews' share%n",
                monthsWaterShort, monthsWaterShortOnSite, monthsWaterFirst, firstWaterFirst, lastWaterFirst, waterFirstPoints);
        /*
         * THE PRICE OF A PLACE (2026-09-21): the four dials, who is studying,
         * who has graduated, what is owed and what the loans brought in -
         * the figures the setting's ensemble table is read off. Only when an
         * education property was set, so the default run's output is the
         * run as it has always been.
         */
        if (educationSet) {
            TaxPolicy dials = g.getEconomyManager().getTaxPolicy();
            Education schools = g.getEducation();
            HouseholdBalance hb = g.getHouseholdBalance();
            double graduated = 0;
            for (double v : schools.getEverGraduated()) graduated += v;
            double studying = 0;
            for (EducationType type : EducationType.values()) {
                if (type.isAdult()) studying += schools.studentBody(type);
            }
            out.printf("  the price of a place: tuition x%.2f, grant %s at %s, loans at %.2f%%;"
                    + " %,.0f adults studying, %,.0f ever graduated to a higher band;"
                    + " student debt $%,.0fk owed (%,.0fk by graduates), grants $%,.0fk last month and $%,.0fk over the run,"
                    + " interest $%,.1fk last month and $%,.0fk over the run; schools %,.0f fees, %,.0f forgiven, hunger %.1f%%%n",
                    dials.getTuitionScale(), dials.getGrantBasis(),
                    dials.getGrantBasis() == TaxPolicy.GrantBasis.FIXED
                            ? String.format("$%,.0f at founding prices", dials.getGrantAmount() * 1000)
                            : String.format("%.0f%%", dials.getGrantAmount() * 100),
                    dials.getStudentLoanRate() * 100,
                    studying, graduated,
                    hb.totalStudentDebt(), hb.totalGraduateDebt(),
                    g.getEconomyManager().getStudentGrants(), grantsSum,
                    g.getStudentLoanInterest(), studentInterestSum,
                    schools.getFees(), schools.getSubsidy(), hb.getHungerRate() * 100);
        }

        /*
         * THE BANK, which nobody in this harness ever builds.
         *
         * Printed because it is the one building the private sector is meant to
         * put up entirely on its own initiative - the player here never orders
         * one - so this line is the only place a run says whether that actually
         * happens. A run ending with no branches (and, until 0.7.7, a full
         * premium) is the advisor failing to notice, and it is invisible in
         * every other figure.
         */
        /*
         * THE CITY'S ACCOUNT WITH THE WORLD.
         *
         * Printed because the exchange rate in phase two will be driven off it,
         * and a run that ends deep in deficit is a run that would have devalued
         * continuously. Better to know that from the accounting pass than to
         * discover it after the rate starts moving.
         */
        ForeignAccounts fx = g.getForeignAccounts();
        NationalAccounts na = g.getEconomyManager().getNationalAccounts();
        // "the rest" was "scrap" while IRON was scrap and the mills its only buyer (0.7.120: SCRAP is its own good)
        out.printf("  NX breakdown: exports %,.0f | food %,.0f  materials %,.0f  the rest %,.0f  => NX %,.0f%n",
                na.getExports(), na.getImportsFood(), na.getImportsMaterials(),
                na.getImportsRawMaterial(), na.getNetExports());
        /*
         * THE SAME MONTH, AS THE TWO CLASSES THAT MEASURE IT SEE IT.
         *
         * The line above is NationalAccounts - the GDP identity's view of net
         * exports. The line below is ForeignAccounts, which is what the
         * exchange rate is actually priced off. They are two measurements of
         * one quantity and they are printed together because a run has just
         * reported a trade SURPLUS of 264,898 next to a depreciation pressure
         * of +0.95, which is what a large DEFICIT looks like. At most one of
         * them is right.
         */
        WorldEconomy w = g.getWorldEconomy();
        // The rule and the dial, both, when the dial's stop is what binds -
        // the monetary page's reading since 2026-09-21 (DebtManager.ruleRate).
        double ruleSays = g.getDebtManager().ruleRate(g.getPriceIndex().ruleInflation());
        double dialStops = g.getDebtManager().advisedPolicyRate(g.getPriceIndex().ruleInflation());
        out.printf("  monetary policy: rate %.2f%% (%s on %.1f%% core inflation);"
                + " the real rate differential is %+.2f points and holds the D$ %+.1f%%%n",
                g.getDebtManager().getPolicyRate() * 100,
                Math.abs(ruleSays - dialStops) > 1e-9
                        ? String.format("the rule would set %.2f%%, the dial stops at %.2f%%",
                                ruleSays * 100, dialStops * 100)
                        : String.format("the rule advises %.2f%%", dialStops * 100),
                g.getPriceIndex().ruleInflation() * 100,
                fx.getRealRateDifferential() * 100, ForeignAccounts.gapLevelFor(fx.getRealRateDifferential()) * 100);
        if (POLICY_RATE != null) {
            out.printf("  ...HELD at %.2f%% from month %d to the end by -Dplaytest.policyRate,"
                    + " not set by the advisor's rule (see THE RATE, HELD)%n",
                    POLICY_RATE * 100, HELD_AFTER + 1);
        } else if (g.getDebtManager().isAutopilot()) {
            out.printf("  ...SET BY THE RULE every month by the game's own autopilot"
                    + " (-Dplaytest.autopilot), not by the advisor%n");
        }
        // Only when set, so an unset run prints the lines it always did.
        if (INFLATION_TARGET != null) {
            out.printf("  ...the rule AIMING AT %s inflation, set by -Dplaytest.inflationTarget"
                    + " (see THE TARGET, SET)%n",
                    DebtManager.targetWords(g.getDebtManager().getInflationTarget()));
        }
        // Both instruments, side by side on purpose: the headline is what the
        // band is doing and the realised figure is what the level did. They
        // disagreed for weeks on this line and nobody put them together.
        out.printf("  the world: prices %.3f since founding, headline %.1f%%/yr,"
                + " realised %.1f%%/yr; parity is %.3f and the rate is %.3f (%+.0f%% off it)%n",
                w.getPriceLevel(), w.getInflation() * 100, w.realisedInflation() * 100,
                fx.getParity(), fx.getRate(), fx.deviationFromParity() * 100);
        // Averaged as the index compounds, not as a mean of twelve-month
        // readings: the rate that takes founding prices to these.
        out.printf("  the currency over the run: its dearest dollar %.3f local (m%d), %d months weaker than"
                + " %.0fx parity; prices averaged %+.2f%%/yr%n",
                peakRate, peakRateMonth, monthsFarFromParity, FAR_FROM_PARITY,
                (Math.pow(Math.max(1e-9, g.getPriceIndex().getIndex()), 12.0 / Math.max(1, g.getMonth())) - 1) * 100);
        // Freight's trucks over the run (FR2): see FREIGHT'S TRUCKS OVER THE RUN.
        ham.citybuildersim.sectors.Haulage haulEnd = g.getSectors().freight().haulage();
        out.printf("  freight's trucks over the run: short of the city's legs %d month(s), %d under 90%% (first m%d; at worst %.0f%% carried, m%d);"
                + " a sector short of what it was carried the month before %d month(s), at worst a sector carried %.0f%% (%s, m%d);"
                + " %,.0f trucks and %,.0f depot places at the most; $%,.0fk billed for %,.0f t of city legs; now %,.0f trucks,"
                + " a tonne's leg $%.2f against $%.2f estimated%n",
                haulShortMonths, haulUnder90Months, haulFirstShort, haulWorstShare * 100, haulWorstMonth,
                haulStandingShortMonths, haulWorstSectorShare * 100, haulWorstSector, haulWorstSectorMonth, haulTrucksPeak, haulRoomPeak,
                haulBilledRun, haulCarriedRun, haulEnd.trucks(), haulEnd.getQuote() * 1000, haulEnd.estimate() * 1000);
        // The roads and the rails by year (FR7): see THE ROADS AND THE RAILS BY YEAR.
        StringBuilder byYear = new StringBuilder();
        for (int k = 0; k < BY_YEAR.length; k++) {
            byYear.append(k == 0 ? "" : "; ").append(BY_YEAR[k]).append(byYearFirst[k] == 0 ? " never"
                    : String.format(" from m%d: %,d at m1000, %,d at m2000, %,d at m3000, %,d at the end", byYearFirst[k],
                            byYearAt[k][0], byYearAt[k][1], byYearAt[k][2], qty(g, BY_YEAR[k])));
        }
        out.printf("  the roads and the rails by year (FR7): %s%n", byYear);
        out.printf("  ...NEEDS YOU once a year (FR7): the streets listed in %,d of %,d looks, the highways in %,d, both in %,d (first m%d)%n",
                needsStreets, needsLooks, needsHighways, needsBoth, needsBothFirst);
        // The guard and the dial's path (0.7.2): see THE CURRENCY'S GUARD AND THE DIAL'S PATH.
        int pastOldStop = 0;
        for (double d : dialPath) if (d > OLD_DIAL_STOP + 1e-9) pastOldStop++;
        out.printf("  ...at its guard (%.0f local per USD) %d month(s); the dial over the run: min %.2f%%, median %.2f%%,"
                + " max %.2f%%, %d month(s) above %.0f%%; inflation's median reading %+.1f%%/yr%n",
                fx.getMaxRate(), monthsAtGuard,
                dialPath.stream().mapToDouble(Double::doubleValue).min().orElse(0) * 100,
                median(dialPath) * 100,
                dialPath.stream().mapToDouble(Double::doubleValue).max().orElse(0) * 100,
                pastOldStop, OLD_DIAL_STOP * 100, median(inflationPath) * 100);
        /*
         * THE DEMAND CHANNEL AND WHAT IT LEAVES SAVED (0.7.3). The spend
         * factor's path over the run, and the households' saving rate at the
         * end: everything they hold - savings, the city's paper at their
         * book, the dollars abroad at the month's rate - over a year of their
         * disposable income. A stock over a flow, so it says how many years
         * of income the city's families have put by.
         */
        HouseholdBalance putBy = g.getHouseholdBalance();
        double heldPaper = putBy.totalPaper() * putBy.getPaperRatio();
        double heldAbroad = putBy.totalAbroadUsd() * fx.getRate();
        double disposableYear = g.getHouseholds().getDisposableIncome() * 12;
        out.printf("  the demand channel: savers earn %+.2f%% real at the end, so the households plan %.3f of"
                        + " what they would spend above a basket at zero; over the run min %.3f, median %.3f,"
                        + " max %.3f (lowest m%d, highest m%d)%n",
                g.realDepositRate() * 100, g.spendFactor(),
                spendPath.isEmpty() ? 1 : spendLow, median(spendPath), spendPath.isEmpty() ? 1 : spendHigh,
                spendLowMonth, spendHighMonth);
        out.printf("  ...the bank's margin held its savers under the rate it chose in %d month(s) (first m%d, last m%d);"
                        + " it passed on %.2f of the policy rate on average (%d months with a dial over 0.1%%),"
                        + " a slope of %.2f over the run%n",
                depositCappedMonths, depositCappedFirst, depositCappedLast,
                shareMonths > 0 ? shareSum / shareMonths : 0, shareMonths, depositBeta());
        out.printf("  the households' saving rate: %.2f years of disposable income - $%,.0fk saved, $%,.0fk of"
                        + " the city's paper, $%,.0fk abroad, against $%,.0fk of disposable income a month%n",
                disposableYear > 0 ? (putBy.totalSavings() + heldPaper + heldAbroad) / disposableYear : 0,
                putBy.totalSavings(), heldPaper, heldAbroad, disposableYear / 12);
        out.printf("  the same month, per ForeignAccounts: exports %,.0f  imports %,.0f"
                + "  interest %,.0f  => current account %,.0f%n",
                fx.getExports(), fx.tradeImports(), fx.getForeignInterest(),
                fx.currentAccount());
        out.printf("  ...and trailing: exports %,.0f  imports %,.0f  current %,.0f"
                + "  (pressure is -current/volume = %+.3f)%n",
                fx.monthlyExports(), fx.monthlyImports(), fx.monthlyCurrentAccount(),
                (fx.monthlyExports() + fx.monthlyImports()) > 0
                        ? -fx.monthlyCurrentAccount()
                                / (fx.monthlyExports() + fx.monthlyImports()) : 0);
        out.printf("  shelf price %.4f, food import price %.4f, local food %.4f%n",
                g.getSectors().retail().getStoreSellPrice(),
                g.getSectors().retail().getImportPrice(),
                g.getSectors().retail().getFoodPrice());
        /*
         * THE FOOD CHAIN, FROM THE GROUND UP (2026-09-13). Which farms are
         * standing tells the whole story of the tenth sector: fields while the
         * ground is cheap, glass once it is not. See sectors.Agriculture.
         */
        ham.citybuildersim.sectors.Agriculture fields = g.getSectors().agriculture();
        BuildingManager bm2 = g.getBuildingManager();
        out.printf("  the fields: %d mixed, %d grain, %d under glass on %,.0f acres"
                + " - %.0f%% of what the city eats, crops $%.4f (floor %.4f ceiling %.4f)%n",
                bm2.getQuantity(bm2.getTemplateByName("Mixed Farm").getId()),
                bm2.getQuantity(bm2.getTemplateByName("Grain Farm").getId()),
                bm2.getQuantity(bm2.getTemplateByName("Greenhouse Complex").getId()),
                fields.getLandSqFt() / 43560,
                fields.getSelfSufficiency(g) * 100,
                g.getMarkets().get(Good.CROPS).getLocalPrice(),
                g.getMarkets().get(Good.CROPS).floor(),
                g.getMarkets().get(Good.CROPS).ceiling());
        out.printf("  ...land tax is %.0f%% of what they sold and wages %.0f%%;"
                + " the mills' crop bill is %.0f%% of theirs; ground is $%.2f/sqft%n",
                fields.groundShare() * 100, fields.payrollShare() * 100,
                g.getSectors().industry().cropShare() * 100,
                g.getEconomyManager().getLandPricePerSqFt() * 1000);
        out.printf("  the currency: %.3f local per USD (move %+.2f%%, fair %.3f, openness %.2f,"
                + " cover %s), wages lifted %.1f%%%n",
                fx.getRate(), fx.getLastMove() * 100, fx.getFairLevel(), fx.getOpenness(),
                fx.importCover() == Double.MAX_VALUE ? "inf"
                        : String.format("%.1f mo", fx.importCover()),
                (g.getLabourMarket().getCostOfLiving() - 1) * 100);
        // THE D$ OVER THE RUN (XR1): the float's behaviour in this city, against the old rule's 1.2% a year and 78 months one way.
        out.printf("  the D$: volatility %.1f%% a year (from month %d), longest run one way %d months,"
                + " %d months over 25%% from parity, the defence sold in %d months (US$%,.0fk),"
                + " the treasury dealt in %d months, the market moved it over 2%% in %d months,"
                + " the biggest month %+.1f%%%n",
                floatVolatility() * 100, FLOAT_FROM_MONTH, floatRunLongest, floatFarFromParity,
                monthsDefended, defendedUsdRun, floatDealt, floatMarketOver2, floatBiggest * 100);
        out.printf("  abroad: exports $%,.0fk/mo, imports $%,.0fk/mo,"
                + " foreign interest $%,.0fk/mo%n",
                fx.getExports(), fx.tradeImports(), fx.getForeignInterest());
        out.printf("  since founding: sold $%,.0fk abroad, bought $%,.0fk,"
                + " paid $%,.0fk of foreign interest, took $%,.0fk of capital%n",
                fx.getLifetimeExports(), fx.getLifetimeImports(),
                fx.getLifetimeInterest(), fx.getLifetimeFinancial());
        DebtManager fxMarket = g.getDebtManager();
        out.printf("  borrowed abroad: US$%,.0fk owed, $%,.0fk at home;"
                + " the world charges %.2f%% against %.2f%% at home%s%n",
                fxMarket.getForeignPrincipalUsd(), fxMarket.getForeignPrincipal(),
                fxMarket.foreignRate() * 100, fxMarket.getRate() * 100,
                fxMarket.foreignWindowOpen() ? "" : " (WINDOW SHUT: "
                        + fxMarket.foreignWindowReason() + ")");
        out.printf("  the currency did $%,.0fk to that debt over the run;"
                + " walked away from $%,.0fk; scar %.2f points%n",
                -g.debtExchangeSinceFounding(), fx.getRepudiated(),   // CD9: CD7's booked line, printed as before (a loss positive)
                fxMarket.getDefaultScar() * 100);
        /*
         * WHAT THE SICKNESS IS MADE OF, because the total on its own cannot be
         * acted on. Jerus, looking at 40.9%: "i think more healthcare takes care
         * of the first one or no?" - and the only honest answer is the split,
         * since only the baseline term responds to clinics at all.
         */
        Health hh = g.getHealth();
        PriceIndex px = g.getPriceIndex();
        out.printf("  the level has been between %.3f (m%d) and %.3f (m%d) - a %.2fx swing%n",
                px.getTrough(), px.getTroughMonth(), px.getPeak(), px.getPeakMonth(), px.swing());
        out.printf("  prices: index %.3f since founding (%.0f%% food / %.0f%% rent),"
                + " inflation %+.1f%%/yr; shelf carries a %.2fx scarcity mark-up%n",
                px.getIndex(), px.getFoodWeight() * 100, px.getRentWeight() * 100,
                px.inflation() * 100,
                g.getSectors().retail().getScarcityMultiple());
        ham.citybuildersim.sectors.RealEstate rentCh = g.getSectors().realEstate();
        out.printf("  rent: family %s / studio %s per person of capacity"
                + " - break-even %s, required return %s%n",
                String.format("%.4f", rentCh.getRentPrice()),
                String.format("%.4f", rentCh.getStudioRentPrice()),
                String.format("%.4f", rentCh.rentBreakEven()),
                String.format("%.4f", rentCh.rentRequired()));
        out.printf("  the two markets: %,d family doors at %.2f households each,"
                + " %,d studio doors at %.2f (%,.0f households, %,d doors)%n",
                rentCh.getFamilyHomes(), rentCh.familyPressure(),
                rentCh.getStudioHomes(), rentCh.studioPressure(),
                rentCh.getHouseholdCount(), rentCh.getHomes());
        out.printf("  housing costs %s per person of capacity to supply"
                + " - %s of structure and %s of ground"
                + " (materials %s, land %s/sqft); repairs %s/mo%n",
                String.format("%.2f", rentCh.getStructurePerCapacity()
                        + rentCh.getLandPerCapacity()),
                String.format("%.2f", rentCh.getStructurePerCapacity()),
                String.format("%.2f", rentCh.getLandPerCapacity()),
                String.format("%.3f", g.getBuildingManager().getConstructionMaterialPrice()),
                String.format("%.6f", g.getLandManager().getPricePerSqFt()),
                String.format("%,.0f", rentCh.statement().maintenance));
        out.printf("  wages lifted %.1f%%, the floor is worth %s a month in today's money%n",
                (g.getLabourMarket().getCostOfLiving() - 1) * 100,
                String.format("%.3f", g.getLabourMarket().cashMinimumWage()));
        // ...and against the index they chase, under -Dplaytest.wages.
        if (WAGES) out.println(wageEra(g));
        /*
         * TWO DELIVERY NUMBERS, AND THE GAP BETWEEN THEM IS THE POINT
         * (2026-09-17). The first is what the city ASKED for against what it
         * got; the second is the shops' own performance against the queue they
         * decided they could serve. This line used to print only the second and
         * call it "of what was planned", which read as a comfortable three
         * quarters in a city asking for a hundred and twenty-two times what it
         * received. A basket is one person-month of food, so the shops cap
         * demand in PEOPLE - nobody eats twice - and every dollar past that has
         * nowhere in this game to go. See Retail.getHouseholdShare().
         */
        ham.citybuildersim.sectors.Retail shop =
                (ham.citybuildersim.sectors.Retail) g.getSectors().byKey("Retail");
        out.printf("  hunger: %.0f%% of people short; the city got %.1f%% of the groceries it asked for"
                + " (%,.0f baskets wanted, %,d sold to %,d people)%n",
                g.getHouseholdBalance().getHungerRate() * 100,
                shop.getHouseholdShare() * 100, shop.getHouseholdWant(),
                shop.getProductsSold(), g.getPopulationManager().getPopulation());
        out.printf("  ...and the shops filled %.0f%% of the queue they could serve at all,"
                + " running at %.0f%% (roads %.0f%%)%n",
                shop.getSupplyRatio() * 100, shop.getOperatingRate() * 100,
                g.getInfrastructureManager().getThroughputRatio() * 100);
        /*
         * ...AND THE SECOND DOOR, on the line under the first one because that
         * is the comparison worth making: a city short of shops can be a city
         * with kitchens instead, and a city with neither is a city eating at
         * home whether it wants to or not.
         */
        ham.citybuildersim.sectors.Restaurants kitchens = g.getSectors().restaurants();
        out.printf("  ...and %,.0f meals out, %,.0f asked for against %,d of tables"
                + " at %.2fx the food (%,.0f person-months fed, %.1f%% of the city)%n",
                kitchens.getServed(), kitchens.getWanted(), kitchens.seats(),
                kitchens.getMargin(),
                kitchens.getServed() * ham.citybuildersim.sectors.Restaurants.PERSON_MONTHS_PER_MEAL,
                g.getPopulationManager().getPopulation() > 0
                        ? kitchens.getServed()
                            * ham.citybuildersim.sectors.Restaurants.PERSON_MONTHS_PER_MEAL
                            / g.getPopulationManager().getPopulation() * 100 : 0);
        out.printf("  sickness %.1f%% = baseline %.1f%% (coverage %.0f%%) + outbreak %.1f%%"
                + " + unburied %.1f%% + hunger %.1f%%%s%n",
                hh.getSickRate() * 100, hh.getBaselineRate() * 100, hh.getCoverage() * 100,
                hh.getOutbreakSeverity() * 100, hh.getUnburiedRate() * 100,
                hh.getHungerRate() * 100,
                hh.getSickRate() >= Health.MAX_SICK_RATE - 1e-9 ? "  (AT THE CAP)" : "");
        CapitalFlows hot = g.getCapitalFlows();
        out.printf("  hot money: $%,.0fk here (target $%,.0fk on a %.2f-point spread),"
                + " %.0f%% of the bank's funding%s%n",
                hot.getStock(), hot.getTarget(), hot.getSpread() * 100,
                g.getBank().hotFundingShare() * 100,
                hot.isStopped() ? "  (STOPPED: " + hot.getStopReason() + ")" : "");
        out.printf("  since founding: $%,.0fk came in, $%,.0fk left, across %d sudden stop(s);"
                + " peak $%,.0fk on a peak spread of %.2f points%n",
                hot.getLifetimeArrived(), hot.getLifetimeDeparted(), hot.getStopsSuffered(),
                hot.getPeakStock(), hot.getPeakSpread() * 100);
        // Both, since the vault is kept in dollars (2026-09-21): what it IS,
        // and what it is worth at home today.
        out.printf("  the vault: %s%,.0fk (%s%,.0fk at today's rate), %s months of imports at %s%,.0fk/mo%n",
                Currency.FOREIGN_SYMBOL, fx.getReservesUsd(),
                g.getCurrency().qualifiedSymbol(), fx.getReserves(),
                fx.importCover() == Double.MAX_VALUE ? "inf"
                        : String.format("%.1f", fx.importCover()),
                g.getCurrency().qualifiedSymbol(), fx.monthlyImports());
        // XR4: how often the two mechanics fired in this run - the vault's interest (kept in the vault, in US$) and the money a risk-off sent home.
        out.printf("  interest abroad (XR4): the vault earned US$%,.0fk since founding (US$%,.0fk this month, a %.2f%% yield); risk-offs unwound hot money or the carry in %d month(s): $%,.0fk of hot money and $%,.0fk of the carry%n",
                fx.getVaultInterestUsdLifetime(), fx.getVaultInterestUsd(), fx.getVaultYield() * 100,
                hot.getRiskOffMonths(), hot.getRiskOffDepartedLifetime(), hot.getCarryRiskRepaidLifetime());
        OutwardInvestment abroad = g.getOutwardInvestment();
        out.printf("  abroad, the sectors' own: US$%,.0fk (%s at today's rate), %.0f%% of their wealth wanted"
                + " on a %.2f-point spread; sent $%,.0fk, brought home $%,.0fk, earned $%,.0fk since founding; peak US$%,.0fk%n",
                abroad.totalUsd(), String.format("$%,.0fk", abroad.totalLocalValue()),
                abroad.getTargetShare() * 100, abroad.getSpread() * 100,
                abroad.getLifetimeOut(), abroad.getLifetimeHome(), abroad.getLifetimeInterest(), abroad.getPeakUsd());
        HouseholdBalance savers = g.getHouseholdBalance();
        out.printf("  abroad, the households' own: US$%,.0fk ($%,.0fk at today's rate) against $%,.0fk saved at home;"
                + " this month sent $%,.0fk, brought home $%,.0fk, earned $%,.0fk there%n",
                savers.totalAbroadUsd(), savers.totalAbroadValue(), savers.totalSavings(),
                savers.getSentAbroad(), savers.getBroughtHome(), savers.getForeignInterest());
        Equity owners = g.getEquity();
        StringBuilder held = new StringBuilder();
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            if (owners.getShares(c) <= 0) continue;
            held.append(String.format("%s %.0f%% abroad, ", Equity.COMPANIES[c], owners.foreignShare(c) * 100));
        }
        out.printf("  the owners: raised $%,.0fk at home and $%,.0fk abroad in %d offerings;"
                + " paid $%,.0fk of dividends to the households and $%,.0fk abroad; %s%n",
                owners.getLifetimeRaisedHome(), owners.getLifetimeRaisedAbroad(), owners.getOfferings(),
                owners.getLifetimeDividendsHome(), owners.getLifetimeDividendsAbroad(),
                held.length() > 0 ? held.substring(0, held.length() - 2) : "nobody owns anything");
        out.printf("  the record: $%,.0fk cumulative balance since founding;"
                + " net position $%,.0fk (%s)%n",
                fx.getCumulativeBalance(), fx.netForeignPosition(),
                fx.inDeficit() ? "owes the world more than it holds there" : "in the clear");

        Bank bnk = g.getBank();
        out.printf("  the bank: equity $%,.0fk against a book of $%,.0fk"
                + " (%.1f%% - the ratio requires %.0f%%)%n",
                bnk.equity(), bnk.getBook(),
                Math.min(999, bnk.capitalRatio()) * 100, Bank.CAPITAL_RATIO * 100);
        out.printf("  written off over the run: $%,.0fk, of which $%,.0fk was families%n",
                lifetimeWriteOffs, lifetimeHouseholdWriteOffs);
        // ...and the stock the accounts added back, term by term (0.7.136, batch FX1).
        StringBuilder backLine = new StringBuilder();
        for (int i = 0; i < ADDED_BACK_TERMS.length; i++) {
            backLine.append(String.format("%s %d month(s)", ADDED_BACK_TERMS[i], addedBackMonths[i]));
            if (addedBackMonths[i] > 0) {
                backLine.append(String.format(" (first m%d, largest $%,.0fk m%d)", addedBackFirst[i],
                        addedBackWorst[i], addedBackWorstMonth[i]));
            }
            backLine.append(i < ADDED_BACK_TERMS.length - 1 ? "; " : "");
        }
        out.printf("  stock written off, added back to the accounts: %s%n", backLine);
        /*
         * THE CITY'S CAPITAL IN ITS BANK, ITS STAKE AND ITS FUND (0.7.14),
         * each line stating its setting, as the rollover's does.
         */
        TreasuryFund fundEnd = g.getFund();
        double resolvedPaid = 0, resolvedFromCash = 0, resolvedAdvanced = 0, ownersLostHh = 0, ownersLostWorld = 0,
                ownersLostFund = 0;
        for (TreasuryFund.Resolution r : fundEnd.getResolutions()) {
            resolvedPaid += r.paid(); resolvedFromCash += r.fromCash(); resolvedAdvanced += r.advanced();
            ownersLostHh += r.householdsValue(); ownersLostWorld += r.worldValue(); ownersLostFund += r.fundValue();
        }
        out.printf("  it failed %d time(s); the city put $%,.0fk of capital back in: $%,.0fk resolving it and $%,.0fk"
                        + " of preferred%n",
                bnk.getFailures(), resolvedPaid + fundEnd.getPreferredBought(), resolvedPaid, fundEnd.getPreferredBought());
        out.printf("  the rescues over the run (%s): %d resolution(s)%s paid $%,.0fk, $%,.0fk from the treasury's cash"
                        + " and $%,.0fk for the central bank to advance; the old owners lost $%,.0fk at the last price"
                        + " (households $%,.0fk, abroad $%,.0fk, the fund's own $%,.0fk); holes $%,.0fk in all%n",
                RESCUE_AUTO ? "AUTOMATIC" : "BUTTON", fundEnd.getResolutions().size(),
                RESCUE_AUTO ? "" : String.format(" (%d press(es) of the button)", buttonPresses),
                resolvedPaid, resolvedFromCash, resolvedAdvanced, ownersLostHh + ownersLostWorld + ownersLostFund,
                ownersLostHh, ownersLostWorld, ownersLostFund, bnk.getShortfallLifetime());
        {
            StringBuilder st = new StringBuilder();
            for (Stake s : stakes) {
                st.append(String.format(" m%d %s -> 5y %s, 10y %s, 25y %s, lowest %s%s%s%s;", s.month, pct(s.at),
                        pct(s.five), pct(s.ten), pct(s.twentyFive), pct(s.lowest),
                        s.under50 >= 0 ? String.format(", under half m%d", s.under50) : ", never under half",
                        s.under10 >= 0 ? String.format(", under a tenth m%d", s.under10) : ", never under a tenth",
                        s.endedBy >= 0 ? String.format(" (resolved again m%d)", s.endedBy) : ""));
            }
            out.printf("  the city's stake in the bank: %s at the end, %,.3f of %,.3f shares;%s%n",
                    pct(g.cityStakeInBank()), g.getEquity().getCityShares(Equity.BANK), g.getEquity().getShares(Equity.BANK),
                    stakes.isEmpty() ? " never rescued" : st.toString());
        }
        out.printf("  the preferred over the run (%s): %d offer(s), %d accepted (%d after borrowing $%,.0fk on the"
                        + " funding page), %d declined; bought $%,.0fk; dividends $%,.0fk paid, $%,.0fk in arrears at"
                        + " the end; redeemed $%,.0fk; warrants bought back $%,.0fk, exercised %d time(s) into shares"
                        + " worth $%,.0fk when taken; new shares sold to repay $%,.0fk (%d repayment(s) left part-paid for a month);"
                        + " $%,.0fk outstanding at the end%n",
                PREFERRED_ACCEPT ? "ACCEPT" : "DECLINE", fundEnd.getOffersMade(), fundEnd.getOffersAccepted(),
                offersFunded, offerFundingRaised, fundEnd.getOffersDeclined(), fundEnd.getPreferredBought(),
                fundEnd.getPreferredDividends(), bnk.getPreferredArrears(), fundEnd.getPreferredRedeemed(),
                fundEnd.getWarrantsBoughtBack(), warrantExercises, warrantValueTaken, bnk.getRepaymentRaisedLifetime(),
                bnk.getRepaymentShortLifetime(), bnk.preferredOutstanding());
        {
            StringBuilder book = new StringBuilder();
            for (int c = 0; c < Equity.COMPANIES.length; c++) {
                double shares = g.getEquity().getShares(c);
                double now = shares > 0 ? g.getEquity().getCityMarketShares(c) / shares : 0;
                if (now > 0 || mostHeld[c] > 0) {
                    book.append(String.format(" %s %.1f%% (most %.1f%%);", Equity.COMPANIES[c], now * 100, mostHeld[c] * 100));
                }
            }
            out.printf("  the city's fund over the run (dial %.0f%%): worth $%,.0fk at the end (cash $%,.0fk, shares"
                            + " $%,.0fk, bonds $%,.0fk, the rescue book $%,.0fk), at most $%,.0fk; paid in $%,.0fk from"
                            + " the surplus and $%,.0fk from the treasury's cash; its withdrawal at %s a month $%,.0fk paid and"
                            + " $%,.0fk short; dividends $%,.0fk (the rescue book's $%,.0fk), coupons $%,.0fk; bought"
                            + " shares $%,.0fk and bonds $%,.0fk, sold $%,.0fk and $%,.0fk; its cash a mean %.1f%% of"
                            + " its value; its market book at the end:%s%n",
                    FUND_DIAL * 100, g.fundValue(), fundEnd.getCash(), g.fundMarketSharesValue(), g.fundBondsValue(),
                    g.fundRescueValue(), fundPeak, fundEnd.getPaidInFromSurplus(), fundEnd.getPaidInFromCash(),
                    DecisionLog.pct2(fundEnd.getWithdrawal()), fundEnd.getTransfersPaid(), fundEnd.getTransfersShort(),
                    fundEnd.getDividendsMarket() + fundEnd.getDividendsRescue(), fundEnd.getDividendsRescue(),
                    fundEnd.getCoupons(), fundEnd.getSharesBought(), fundEnd.getBondsBought(),
                    fundEnd.getSharesSold(), fundEnd.getBondsSold(),
                    fundMonths > 0 ? fundCashShareSum / fundMonths * 100 : 0,
                    book.length() > 0 ? book.toString() : " nothing");
            // ...and against its cap (RB1): the company-months over the limit, the most of any company against the fixed point
            // L x s / (s - b) at the fastest buyback a month can be (Exchange.BUYBACK_PACE a year, filled at the desk's bid, the emigrants' price, the cheapest, which retires the most shares for the money), and the idle cash it paid the budget.
            double mostOfAny = 0;
            for (double most : mostHeld) mostOfAny = Math.max(mostOfAny, most);
            double fastestBuyback = Exchange.BUYBACK_PACE / 12 / (1 - Exchange.SPREAD / 2);
            double fixedPoint = TreasuryFund.OWNERSHIP_LIMIT * TreasuryFund.LIMIT_SALE_SHARE / (TreasuryFund.LIMIT_SALE_SHARE - fastestBuyback);
            out.printf("  the fund against its cap (RB1): %,d of %,d company-months over the %.0f%%, the most of any company %.1f%%"
                            + " against the fixed point %.1f%% at the fastest buyback; its idle cash to the budget in %,d months, $%,.0fk,"
                            + " %.1f%% of its withdrawal paid%n",
                    overCapCompanyMonths, companyMonthsWithShares, TreasuryFund.OWNERSHIP_LIMIT * 100, mostOfAny * 100,
                    fixedPoint * 100, idleTransferMonths, idleTransferPaid,
                    fundEnd.getTransfersPaid() > 0 ? idleTransferPaid / fundEnd.getTransfersPaid() * 100 : 0);
            // ...and what its holdings cost (0.7.39, FundLedger): counted over the run, and the identity's worst month.
            FundLedger ledger = fundEnd.getLedger();
            double unrealized = 0, cost = 0;
            for (FundView.Position p : FundView.positions(g)) {
                if (!(p.isShare() || p.isBond()) || Double.isNaN(p.unrealized())) continue;
                unrealized += p.unrealized();
                cost += p.acb();
            }
            out.printf("  the fund's cost basis over the run: %d lot-month(s) traded by the rule and %d by the hand;"
                            + " %d bond lot(s) repaid and %d written down; %d rescue(s); realized $%,.0fk; unrealized"
                            + " $%,.0fk at the end on a cost of $%,.0fk; its purchases and proceeds off the fund's"
                            + " counters by $%,.2fk and $%,.2fk; the identity's worst month off by %.1e of what it held%n",
                    ledgerRuleRows, ledgerHandRows, ledgerMatured, ledgerWrittenDown, ledgerRescues, ledger.realized(),
                    unrealized, cost, ledger.purchases() - fundEnd.getSharesBought() - fundEnd.getBondsBought(),
                    ledger.proceeds() - fundEnd.getSharesSold() - fundEnd.getBondsSold() - fundEnd.getPrincipal(),
                    ledgerWorst);
        }
        if (FOUNDING == Founding.Preset.INSANE) {
            out.printf("  the Insane founding: the land bond US$%,.0fk at %.0f%% for %d years; the village invoiced"
                            + " $%,.0fk; the day-0 quote for it: the %d-year bond %s, the %d-month note %s; borrowed"
                            + " $%,.0fk in its first year in %d issue(s) on the funding page%n",
                    Founding.landBondUsd(g.getLandManager().getCityLand()), Founding.INSANE_LAND_COUPON * 100, Founding.INSANE_LAND_YEARS,
                    villageInvoice, Game.BUILD_BOND_YEARS,
                    dayZeroBond == null ? "-" : String.format("at %.2f%% for $%,.0fk of face, bringing $%,.0fk",
                            dayZeroBond.marketRate() * 100, dayZeroBond.faceValue(), dayZeroBond.cashReceived()),
                    Game.BUILD_NOTE_MONTHS,
                    dayZeroNote == null ? "-" : String.format("at %.2f%% for $%,.0fk of face, bringing $%,.0fk",
                            dayZeroNote.marketRate() * 100, dayZeroNote.faceValue(), dayZeroNote.cashReceived()),
                    firstYearBorrowed, insaneBorrowings);
        }
        out.printf("  its equity at the end: paid in $%,.0fk, retained $%,.0fk; paid in at its lowest $%,.0fk (m%d);"
                        + " the two off its equity by at most $%.6fk%n",
                bnk.paidInCapital(), bnk.retainedEarnings(),
                lowestPaidInMonth < 0 ? 0 : lowestPaidIn, Math.max(0, lowestPaidInMonth), worstSplitOff);
        out.printf("  banking: %,.0f branch(es), $%,.0fk deposited, $%,.0fk lent,"
                + " %.0f%% of capacity, prime %.2f%% on a dial of %.2f%%%n",
                bnk.getBranches(), bnk.getDeposits(), bnk.getBook(),
                Math.min(999, bnk.strain()) * 100,
                bnk.prime(g.getDebtManager().getPolicyRate()) * 100,
                g.getDebtManager().getPolicyRate() * 100);
        out.println(bankEra(g));
        {
            // Its capital over the run (0.7.8) - see THE BANK'S CAPITAL, YEAR BY YEAR.
            int growth = 0;
            for (double[] y : bankYears) if (y[1] > 0) growth++;
            out.printf("  the bank's capital over %d growth year(s) of %d: ratio %s, target %s, return on equity %s,"
                    + " provisions over its loans %s, paid out %s of its profit%n",
                    growth, bankYears.size(), yearSpread(2, 100), yearSpread(3, 100), yearSpread(4, 100),
                    yearSpread(5, 100), yearSpread(6, 100));
            out.printf("  ...over the run: dividends $%,.0fk, its own shares bought back $%,.0fk and issued $%,.0fk,"
                    + " provisions $%,.0fk (%.2f%% of its average loans a year; written off %.2f%%);"
                    + " lending rationed %d month(s), only to keep borrowers going %d;"
                    + " rebuilding %d, paying out %d, returning excess %d; worst year on record %.2f%% of its book,"
                    + " so a target of %.2f%% (%s); allowance $%,.0fk at the end%n",
                    runDividends, runBuybacks, runIssued, runProvisions,
                    runLoanMonths > 0 ? runProvisions / (runLoanMonths / 12) * 100 : 0,
                    runLoanMonths > 0 ? runWrittenOff / (runLoanMonths / 12) * 100 : 0,
                    rationedMonths, keepGoingMonths,
                    rebuildingMonths, payingMonths, returningMonths, bnk.getWorstLossRate() * 100,
                    bnk.capitalTarget() * 100, bnk.payoutDecision(), bnk.getAllowance());
            // How the defaults arrived (0.7.8) - see HOW THE DEFAULTS ARRIVE.
            out.printf("  the defaults over the run: %d whole-sector backstop(s); a slice written off in %d month(s),"
                    + " news in %d, $%,.0fk in slices; the largest month $%,.0fk, %.1f%% of the equity it opened"
                    + " with (m%d); %d sector-month(s) past the watch line and %d past the default point, the"
                    + " longest spell %d months (%s, to m%d), $%,.0fk lent to sectors past the line;"
                    + " %.1f%% of what was written off was already set aside; %d notice(s) raised%n",
                    backstops, sliceMonths, newsMonths, sliceWrittenOff, worstWriteOff, worstWriteOffShare * 100,
                    worstWriteOffMonth, pastWatchMonths, pastTriggerMonths, longestWatchSpell, longestWatchSector,
                    longestWatchMonth, lentPastWatch,
                    runWrittenOff > 0 ? runAllowanceUsed / runWrittenOff * 100 : 0, defaultNotices);
            out.printf("  the wait on ground over the run: %d month(s) a sector waited, %d \"nowhere to build\" notice(s) raised%n",
                    landWaitMonths, landWaitNotices);
            // The price and the plant (0.7.8, round 2) - see countPriceAndPlant().
            out.printf("  the price and the plant over the run: %d loan(s) written past the watch line, %d past 1.0"
                    + " ($%,.0fk, %d of them projects; rates averaging %.2f%%, at most %.2f%%) and %d past the default"
                    + " point ($%,.0fk, averaging %.2f%%, at most %.2f%%); plans declined on their price %s;"
                    + " plant retired and sold as material: %d building(s) by the distress rule and %d by the spare-capacity"
                    + " rule %s, %,.0f units of which the builders bought %,.0f for $%,.0fk ($%,.0fk of it the distress rule's)"
                    + " and built with %,.0f, holding %,.0f at the end%n",
                    loansPastWatch, loansPastOne, lentPastOne, projectsPastOne,
                    loansPastOne > 0 ? rateSumPastOne / loansPastOne * 100 : 0, rateMaxPastOne * 100,
                    loansPastT, lentPastT, loansPastT > 0 ? rateSumPastT / loansPastT * 100 : 0, rateMaxPastT * 100,
                    refusedOnPrice.isEmpty() ? "never" : refusedOnPrice.toString(),
                    salvageBuildingsDistress, salvageBuildingsSpare, salvageSpareBySector, salvageUnits, salvageUnitsBought, salvagePaid,
                    salvagePaidDistress, salvageUsed, g.getSectors().construction().getSalvage());
            retirementWatch.report(out);
            out.printf("  allocated land against the footprint (AW2): %d of %d audited months differ by more than 1e-6 sq ft;"
                    + " maximum gap %.6f sq ft at m%d%n", landLedgerDiffMonths, landLedgerMonths, landLedgerWorstSqFt, landLedgerWorstMonth);
            // The landlords' mortgages and the city's insurance (0.7.11) - see countMortgages().
            BusinessDebtManager lenderAtEnd = g.getEconomyManager().getBusinessDebtManager();
            String re = g.getSectors().realEstate().key();
            out.printf("  the landlords' mortgages over the run: %d written for $%,.0fk of loans, %d renewed, %d fell due"
                    + " unrenewed; at the end %d owed, $%,.0fk at %.2f%% (and $%,.0fk of other debt); the insurance took"
                    + " $%,.0fk of premiums and paid $%,.0fk of claims (%s $%,.0fk); what the landlords did, by month: %s%n",
                    mortgagesWritten, mortgagesLent, lenderAtEnd.getRenewedLifetime(), lenderAtEnd.getFallenDueLifetime(),
                    lenderAtEnd.getMortgageCount(re), lenderAtEnd.getMortgagePrincipal(re),
                    lenderAtEnd.getMortgageRate(re) * 100,
                    lenderAtEnd.getPrincipal(re) - lenderAtEnd.getMortgagePrincipal(re), premiumsRun, claimsRun,
                    premiumsRun >= claimsRun ? "ahead" : "behind", Math.abs(premiumsRun - claimsRun), houseReasons);
            // The leverage ratio and the branches (0.7.11, round 2) - see countLeverage().
            Bank bankAtEnd = g.getBank();
            out.printf("  the leverage ratio over the run: the larger requirement in %d of %d month(s) with a bank;"
                    + " at its lowest %.2f%% (m%d); at the end %.2f%% against %.2f%% on the risk-weighted book,"
                    + " targets %.2f%% and %.2f%%; the landlords held for the bank's leverage in %d month(s);"
                    + " branches opened %d %s, closed %d, standing %d%n",
                    leverageMonths, levBankMonths, lowestLeverage < Double.MAX_VALUE ? lowestLeverage * 100 : 0,
                    lowestLeverageMonth, Math.min(999, bankAtEnd.leverageRatio()) * 100,
                    Math.min(999, bankAtEnd.capitalRatio()) * 100, bankAtEnd.leverageTarget() * 100,
                    bankAtEnd.capitalTarget() * 100, mortgagesRefusedForCapital, branchesOpened, openedByStance,
                    branchesClosedSeen, Math.round(bankAtEnd.getBranches()));
            // The businesses' bonds (0.7.12) - see countBonds().
            BondMarket bmEnd = g.getBondMarket();
            out.printf("  the bonds over the run: %d issued for $%,.0fk (costs $%,.0fk); the businesses' debt at most %.1f%%"
                    + " bonds (m%d), bonds owed in %d month(s); at the end %d outstanding, $%,.0fk: households $%,.0fk,"
                    + " the bank $%,.0fk, companies $%,.0fk, the world $%,.0fk; coupons paid households $%,.0fk, the bank"
                    + " $%,.0fk, companies $%,.0fk, abroad $%,.0fk; written off households $%,.0fk, the bank $%,.0fk,"
                    + " companies $%,.0fk, the world $%,.0fk; recovered on defaulted loans %.1f%% of $%,.0fk and on"
                    + " defaulted bonds %.1f%% of $%,.0fk; the book traded $%,.0fk: %.1f%% of what was offered for sale"
                    + " filled, and %d of %d sell orders waited unfilled; the world bought $%,.0fk and sold $%,.0fk;"
                    + " households traded with households %,d times for $%,.0fk%n",
                    bmEnd.getLifeIssues(), bmEnd.getLifeIssued(), bmEnd.getLifeCosts(), bondPeakShare * 100,
                    bondPeakShareMonth, bondMonthsWithBonds, bmEnd.getBonds().size(), bmEnd.totalFace(),
                    bmEnd.faceHeldByHouseholds(), bmEnd.faceHeldByBank(), bmEnd.faceHeldByCompanies(),
                    bmEnd.faceHeldByWorld(), bmEnd.getLifeCouponsHouseholds(), bmEnd.getLifeCouponsBank(),
                    bmEnd.getLifeCouponsCompanies(), bmEnd.getLifeCouponsAbroad(), bmEnd.getLifeLossHouseholds(),
                    bmEnd.getLifeLossBank(), bmEnd.getLifeLossCompanies(), bmEnd.getLifeLossWorld(),
                    bondRunLoansDefaulted > 0 ? (1 - bondRunLoansLost / bondRunLoansDefaulted) * 100 : 0,
                    bondRunLoansDefaulted,
                    bondRunBondsDefaulted > 0 ? (1 - bondRunBondsLost / bondRunBondsDefaulted) * 100 : 0,
                    bondRunBondsDefaulted, bmEnd.getLifeVolume(),
                    bmEnd.getLifePostedSell() > 0 ? bmEnd.getLifeFilledSell() / bmEnd.getLifePostedSell() * 100 : 0,
                    bmEnd.getLifeSellsWaited(), bmEnd.getLifeSellsPosted(), bmEnd.getLifeWorldBought(),
                    bmEnd.getLifeWorldSold(), bmEnd.getLifeBetweenHouseholdsTrades(), bmEnd.getLifeBetweenHouseholds());
            // Its own shares and its desk against its capital (0.7.8, round 4) - see countCapitalLimits().
            out.printf("  its own shares and its desk against its capital: bought back $%,.0fk a year over the run"
                    + " (a growth year's a median %s of the equity it opened with); the desk's inventory at the close"
                    + " a median %.1f%% of its equity (90th percentile %.1f%%, most %.1f%%, m%d), a mean $%,.0fk while"
                    + " a bank stood; its trading result over the run $%,.0fk%n",
                    g.getMonth() > 0 ? runBuybacks / (g.getMonth() / 12.0) : 0, yearSpread(10, 100),
                    quantile(deskOverEquity, .5) * 100, quantile(deskOverEquity, .9) * 100,
                    deskOverEquityMax * 100, deskOverEquityMaxMonth,
                    deskInventoryMonths > 0 ? deskInventorySum / deskInventoryMonths : 0, deskPnlRun);
            // The shares on the book (0.7.12 round 2) - see countShares().
            Exchange exEnd = g.getExchange();
            out.printf("  the shares over the run: the book traded $%,.0fk in %,d trades; %.1f%% of what was offered for"
                    + " sale filled (by value at the price), and %d of %d sell orders waited unfilled; households traded"
                    + " with households %,d times for $%,.0fk; leavers offered $%,.0fk and were paid $%,.0fk; a listed"
                    + " company traded in %.1f%% of its months; the last trade over fair value a median %.3f (10th"
                    + " percentile %.3f, 90th %.3f); ordinary dividends $%,.0fk (no path pays a special one since round 4);"
                    + " what sold, by seller, of what it asked: the desk %.1f%% of $%,.0fk, the world %.1f%% of $%,.0fk,"
                    + " leavers %.1f%% of $%,.0fk, households %.1f%% of $%,.0fk%n",
                    exEnd.getLifeTurnover(), exEnd.getLifeTrades(),
                    exEnd.getLifePostedSellValue() > 0 ? exEnd.getLifeFilledValue() / exEnd.getLifePostedSellValue() * 100 : 0,
                    exEnd.getLifeSellsWaited(), exEnd.getLifeSellsPosted(),
                    exEnd.getLifeBetweenHouseholdsTrades(), exEnd.getLifeBetweenHouseholds(),
                    exEnd.getLifeEmigrantsOffered(), exEnd.getLifeEmigrantsPaid(),
                    shareListedMonths > 0 ? 100.0 * shareTradedMonths / shareListedMonths : 0,
                    quantile(sharePriceOverFair, .5), quantile(sharePriceOverFair, .1), quantile(sharePriceOverFair, .9),
                    ordinaryDividendsRun,
                    pct(exEnd.getLifeFilledSellBy(Exchange.BY_DESK), exEnd.getLifePostedSellBy(Exchange.BY_DESK)), exEnd.getLifePostedSellBy(Exchange.BY_DESK),
                    pct(exEnd.getLifeFilledSellBy(Exchange.BY_WORLD), exEnd.getLifePostedSellBy(Exchange.BY_WORLD)), exEnd.getLifePostedSellBy(Exchange.BY_WORLD),
                    pct(exEnd.getLifeFilledSellBy(Exchange.BY_EMIGRANTS), exEnd.getLifePostedSellBy(Exchange.BY_EMIGRANTS)), exEnd.getLifePostedSellBy(Exchange.BY_EMIGRANTS),
                    pct(exEnd.getLifeFilledSellBy(Exchange.BY_HOUSEHOLDS), exEnd.getLifePostedSellBy(Exchange.BY_HOUSEHOLDS)), exEnd.getLifePostedSellBy(Exchange.BY_HOUSEHOLDS));
            // The default point (0.7.12 round 2) - see countShares().
            StringBuilder bySector = new StringBuilder();
            for (java.util.Map.Entry<String, Double> e : refusedAtLineBySector.entrySet()) {
                bySector.append(String.format(" %s $%,.0fk;", e.getKey(), e.getValue()));
            }
            out.printf("  the default point over the run: the shortfall desk refused $%,.0fk in %d month(s)%s;"
                    + " $%,.0fk of mortgages fell due rather than renew; %d project month(s) refused%n",
                    refusedAtLineRun, refusedAtLineMonths, bySector.length() > 0 ? " (" + bySector.toString().trim() + ")" : "",
                    notRenewedAtLineRun, projectsRefusedAtLine);
            // The desk's caps and the cells' rebalancing (0.7.12 round 3).
            out.printf("  the desk's caps over the run: its bid held by its capital in %,d company-month(s), by POSITION_LIMIT"
                    + " in %,d, by BOOK_LIMIT in %,d, by the float in %,d, by stable cash in %,d; its book at fair value a median %.1f%% of the"
                    + " bank's equity (90th percentile %.1f%%, most %.1f%%) against BOOK_LIMIT %.0f%%, its largest holding"
                    + " a median %.1f%% (90th percentile %.1f%%, most %.1f%%) against POSITION_LIMIT %.0f%%; the cells"
                    + " offered $%,.0fk of shares to rebalance%n",
                    exEnd.getLifeDeskBound(Exchange.BOUND_CAPITAL), exEnd.getLifeDeskBound(Exchange.BOUND_POSITION),
                    exEnd.getLifeDeskBound(Exchange.BOUND_BOOK), exEnd.getLifeDeskBound(Exchange.BOUND_FLOAT),
                    exEnd.getLifeDeskBound(Exchange.BOUND_STABLE),
                    quantile(deskBookAtFair, .5) * 100, quantile(deskBookAtFair, .9) * 100, maxOf(deskBookAtFair) * 100,
                    Exchange.BOOK_LIMIT * 100, quantile(deskLargestPosition, .5) * 100, quantile(deskLargestPosition, .9) * 100,
                    maxOf(deskLargestPosition) * 100, Exchange.POSITION_LIMIT * 100, exEnd.getLifeRebalanceSold());
            if (bankFundingMonths != bankFundingCompletedMonths) {
                flag(g.getMonth(), "a completed month did not get exactly one bank funding audit",
                        bankFundingMonths + " audits for " + bankFundingCompletedMonths + " completed months");
            }
            out.printf("  window collateral and desk funding (CBK3): %d completed months, %d audits; the stable cash budget limited"
                    + " a posted desk bid in %d month(s)%n", bankFundingCompletedMonths, bankFundingMonths, deskStableBoundMonths);
            // ...and the margin calls a collateral repriced under a window already struck left for the next settle (WM1).
            out.printf("  the window's margin calls (WM1): %d month(s) closed over the repriced collateral; %d settle(s) called $%,.2fk,"
                    + " took $%,.2fk of it and left $%,.2fk owed in %d%n", windowRepricedMonths, windowCalls, windowCalled,
                    windowCallsPaid, windowCallsLeft, windowCallsOwed);
            // ...and what it offered over them at fair value (0.7.12 round 4).
            out.printf("  the desk over its caps: month-ends over BOOK_LIMIT %.1f%%, over POSITION_LIMIT %.1f%%; it offered"
                    + " $%,.0fk over its caps at fair value and sold $%,.0fk of it; its trading result $%,.0fk%n",
                    shareOver(deskBookAtFair, Exchange.BOOK_LIMIT), shareOver(deskLargestPosition, Exchange.POSITION_LIMIT),
                    exEnd.getLifeExcessOffered(), exEnd.getLifeExcessSold(), deskPnlRun);
            // The companies' cash (0.7.12 round 4): what the buybacks leave in the till, and where it sits.
            EconomyManager emEnd = g.getEconomyManager();
            double tillsEnd = 0;
            for (String s : Sectors.KEYS) tillsEnd += Math.max(0, emEnd.getSectorCash(s));
            out.printf("  the companies' cash: at the end $%,.0fk in their tills, $%,.0fk abroad, $%,.0fk of other sectors'"
                    + " bonds, no shares; their tills a median $%,.0fk over the run (90th percentile $%,.0fk); over the"
                    + " run they earned $%,.0fk of deposit interest, $%,.0fk of bond coupons and $%,.0fk abroad; their"
                    + " buyback bids left a mean $%,.0fk unspent resting at the month's end%n",
                    tillsEnd, g.getOutwardInvestment().totalLocalValue(), g.getBondMarket().faceHeldByCompanies(),
                    quantile(companyTillsRun, .5), quantile(companyTillsRun, .9),
                    companyDepositInterestRun, g.getBondMarket().getLifeCouponsCompanies(),
                    g.getOutwardInvestment().getLifetimeInterest(),
                    g.getMonth() > 0 ? buybackRestingRun / g.getMonth() : 0);
            // Can't pay means default (0.7.12 round 4).
            StringBuilder why = new StringBuilder();
            for (java.util.Map.Entry<BusinessDebtManager.ShortReason, int[]> e : cannotPayByReason.entrySet()) {
                why.append(String.format(" %s %d ($%,.0fk);", e.getKey(), e.getValue()[0],
                        cannotPayForgivenByReason.getOrDefault(e.getKey(), 0.0)));
            }
            StringBuilder who = new StringBuilder();
            for (java.util.Map.Entry<String, int[]> e : cannotPayBySector.entrySet()) {
                who.append(String.format(" %s %d ($%,.0fk);", e.getKey(), e.getValue()[0],
                        cannotPayForgivenBySector.getOrDefault(e.getKey(), 0.0)));
            }
            // Buy only what it can pay for (round 6).
            int limitedN = 0;
            double[] forgone = new double[3];
            StringBuilder lim = new StringBuilder();
            for (java.util.Map.Entry<String, int[]> e : limitedBySector.entrySet()) {
                double[] f = forgoneBySector.getOrDefault(e.getKey(), new double[3]);
                limitedN += e.getValue()[0];
                for (int i = 0; i < 3; i++) forgone[i] += f[i];
                lim.append(String.format(" %s %d ($%,.0fk: stock $%,.0fk, inputs $%,.0fk, fleet $%,.0fk);",
                        e.getKey(), e.getValue()[0], f[0] + f[1] + f[2], f[0], f[1], f[2]));
            }
            StringBuilder shelf = new StringBuilder();
            for (java.util.Map.Entry<String, double[]> e : shelfShortBySector.entrySet()) {
                shelf.append(String.format(" %s $%,.0fk ($%,.0fk after a cut);", e.getKey(), e.getValue()[0], e.getValue()[1]));
            }
            StringBuilder after = new StringBuilder();
            for (java.util.Map.Entry<String, int[]> e : defaultsAfterCutBySector.entrySet()) {
                after.append(String.format(" %s %d;", e.getKey(), e.getValue()[0]));
            }
            StringBuilder onStock = new StringBuilder();
            for (java.util.Map.Entry<String, double[]> e : defaultsOnStockBySector.entrySet()) {
                onStock.append(String.format(" %s %.0f ($%,.0fk);", e.getKey(), e.getValue()[0], e.getValue()[1]));
            }
            out.printf("  what the cash-flow defaults were for: %,d of them unpaid within what the month paid for stock,"
                    + " $%,.0fk of it:%s %,d no larger than the costs of a bond the shortfall desk sold that month,"
                    + " $%,.0fk%n",
                    defaultsOnStock, defaultsOnStockSum, onStock.length() > 0 ? onStock.toString() : " none;",
                    defaultsOnBondCost, defaultsOnBondCostSum);
            out.printf("  bought only what it could pay for: the limit bound in %,d sector-month(s), $%,.0fk of orders"
                    + " not placed (stock $%,.0fk, inputs $%,.0fk, fleet $%,.0fk); by sector:%s the shelves could not"
                    + " meet $%,.0fk of sales:%s cash-flow defaults in the settle after a cut %,d ($%,.0fk unpaid):%s%n",
                    limitedN, forgone[0] + forgone[1] + forgone[2], forgone[0], forgone[1], forgone[2],
                    lim.length() > 0 ? lim.toString() : " none;",
                    shelfShortBySector.values().stream().mapToDouble(v -> v[0]).sum(),
                    shelf.length() > 0 ? shelf.toString() : " none;",
                    defaultsAfterCut, defaultsAfterCutSum, after.length() > 0 ? after.toString() : " none;");
            int overCeiling = 0, pastLine = 0;
            for (double x : luxuryLeverage) {
                if (x > BusinessDebtManager.MAX_LOAN_TO_ASSETS) overCeiling++;
                if (x > BusinessDebtManager.INSOLVENCY_TRIGGER) pastLine++;
            }
            out.printf("  Luxury Retail's leverage on its quarter: median %.2f, 10th percentile %.2f, 90th %.2f, most %.2f"
                    + " over %,d month(s) with debt; over MAX_LOAN_TO_ASSETS in %,d, past INSOLVENCY_TRIGGER in %,d%n",
                    quantile(luxuryLeverage, .5), quantile(luxuryLeverage, .1), quantile(luxuryLeverage, .9),
                    luxuryLeverage.isEmpty() ? 0 : maxOf(luxuryLeverage), luxuryLeverage.size(), overCeiling, pastLine);
            // Round 7: the money created, by sector; wages over revenue on interim loans; a new sector's first year.
            StringBuilder made = new StringBuilder();
            for (String s : Sectors.KEYS) {
                double f = g.getEconomyManager().getOverdraftForgivenTotal(s);
                if (f > 0) made.append(String.format(" %s $%,.0fk;", s, f));
            }
            StringBuilder spells = new StringBuilder();
            for (java.util.Map.Entry<String, int[]> e : wageSpells.entrySet()) {
                if (e.getValue()[1] >= 12) spells.append(String.format(" %s %d (longest %d months from m%d);",
                        e.getKey(), e.getValue()[0], e.getValue()[1], e.getValue()[2]));
            }
            StringBuilder banned = new StringBuilder();
            for (java.util.Map.Entry<String, Integer> e : bannedFirstYear.entrySet()) {
                banned.append(String.format(" %s (plant m%d, banned m%d);", e.getKey(), firstPlant.get(e.getKey()), e.getValue()));
            }
            out.printf("  the money created, by sector:%s spells of a year or more paying more in wages than it took in, on"
                    + " interim loans:%s new sectors: %d held plant, %d of them banned in their first year:%s%n",
                    made.length() > 0 ? made.toString() : " none;", spells.length() > 0 ? spells.toString() : " none;",
                    firstPlant.size(), bannedFirstYear.size(), banned.length() > 0 ? banned.toString() : " none");
            // Round 8: a new sector's first bill, read on a sheet valued before the lender reads it.
            StringBuilder firstBills = new StringBuilder();
            int firstBillInterim = 0;
            for (java.util.Map.Entry<String, int[]> e : firstBillDefault.entrySet()) {
                firstBillInterim += e.getValue()[1];
                firstBills.append(String.format(" %s (plant m%d, default m%d%s);", e.getKey(), firstPlant.get(e.getKey()),
                        e.getValue()[0], e.getValue()[1] > 0 ? ", lent in the interim" : ""));
            }
            out.printf("  a new sector's first bill: %d of the %d sectors that held plant defaulted on it, %d lent it in the interim:%s%n",
                    firstBillDefault.size(), firstPlant.size(), firstBillInterim, firstBills.length() > 0 ? firstBills.toString() : " none");
            StringBuilder shells = new StringBuilder();
            int shellN = 0;
            for (java.util.Map.Entry<String, Integer> e : shellDefaults.entrySet()) {
                shellN += e.getValue();
                shells.append(String.format(" %s %,d;", e.getKey(), e.getValue()));
            }
            out.printf("  ceiling defaults in the settle after a project loan: %,d; shells, a sector holding no plant that owes something:"
                    + " %,d sector-month(s), the longest %d months (%s from m%d); %,d cash-flow default(s) among them, $%,.1fk unpaid,"
                    + " $%,.1fk lent in the interim, by sector:%s%n",
                    afterProjectCeiling, shellMonths, shellLongest, shellLongestWho, shellLongestFrom, shellN, shellUnpaid, shellInterim,
                    shells.length() > 0 ? shells.toString() : " none");
            // Credit lines stay open (round 5): the doors the capital rule still shuts, and what the line lent past it.
            out.printf("  credit lines stay open: the capital rule on in %,d month(s); it refused a building's loan in"
                    + " %,d sector-month(s) and a new mortgage in %,d; the working-capital line lent $%,.0fk in %,d"
                    + " sector-month(s) while it was on, $%,.0fk of it past what the 0.7.8 rule would have lent%n",
                    ruleOnMonths, projectRefusedForCapital, mortgageRefusedForCapital, lineLentRationedRun,
                    lineRationedMonths, lineLentPastOldRuleRun);
            out.printf("  interim financing: %,d loan(s) written for $%,.0fk; %,d repaid at their term ($%,.0fk),"
                    + " %,d written down again in a later default ($%,.0fk of them written off), %,d outstanding"
                    + " ($%,.0fk); refused %,d time(s) past the line after the write-down and %,d with the bank shut,"
                    + " %,d of them to the backstop; the backstop closed $%,.0fk for a sector inside its ban in %,d"
                    + " month(s)%n",
                    interimWritten, interimWrittenSum, interimRepaid, interimRepaidSum, interimDefaultedAgain,
                    interimWrittenOffSum, emEnd.getBusinessDebtManager().getInterimCount(),
                    emEnd.getBusinessDebtManager().getInterimPrincipal(), interimRefusedPast, interimRefusedShut,
                    backstopForced, backstopInBanSum, backstopInBanMonths);
            out.printf("  can't pay means default: %,d sector-month(s) defaulted for want of cash, $%,.0fk"
                    + " unpaid and $%,.0fk of their debt defaulted in those months; by reason:%s by sector:%s the bank's"
                    + " own state %,d of them; the longest run %d month(s), %s from m%d, %d of them banned; $%,.0fk"
                    + " unpaid while banned; companies sold $%,.0fk of bonds short of money; the till at month-ends short"
                    + " in %,d sector-month(s), $%,.0fk in all (most $%,.0fk), %,d of them ($%,.0fk) left by a project"
                    + " loan's fee that month, with no lender behind it in %,d ($%,.0fk);"
                    + " every overdraft forgiven over the run, the backstop's, $%,.0fk%n",
                    cannotPayMonths, cannotPayForgivenRun, cannotPayDebtDefaultedRun,
                    why.length() > 0 ? why.toString() : " none;", who.length() > 0 ? who.toString() : " none;",
                    cannotPayBankUnderLine, longestCannotPaySpell, longestCannotPaySector, longestCannotPayStart,
                    longestCannotPayBanned, cannotPayForgivenBanned, companiesSoldShortRun,
                    overdraftMonths, overdraftSum, overdraftMax, overdraftProjectMonths, overdraftProjectSum,
                    overdraftNoLenderMonths, overdraftNoLenderSum,
                    forgivenTotal(emEnd));
        }
        // The run, not the endpoint - see THE CITY'S PAPER AND THE BANK THAT HOLDS IT.
        out.printf("  the city's paper over the run: owed in %,d month(s) (%,d of them at home),"
                + " at most $%,.0fk (m%d); the bank handed over $%,.0fk for it;"
                + " its strain averaged %.2f (worst %.2f, m%d; %d month(s) with no capacity)%n",
                monthsOwing, monthsOwingAtHome, peakCityDebt, peakCityDebtMonth, paperSettledRun,
                strainMonths > 0 ? strainSum / strainMonths : 0, worstStrain, worstStrainMonth,
                monthsWithoutCapacity);
        // ...and what the treasury's rollover did with what fell due (0.7.13).
        Rollover roll = g.getRollover();
        out.printf("  the rollover over the run (%s): %,d issue(s) raised $%,.0fk, %,d of them dollar paper"
                        + " rolled at home with the window shut; $%,.0fk netted from the year's surplus;"
                        + " the last %s; $%,.0fk of face issued%n",
                roll.getMode(), roll.getIssuesLifetime(), roll.getRaisedLifetime(),
                roll.getAtHomeForDollarsLifetime(), roll.getNettedLifetime(),
                roll.getLastMonth() < 0 ? "never"
                        : String.format("m%d: $%,.0fk fell due, $%,.0fk netted, $%,.0fk raised",
                                roll.getLastMonth(), roll.getLastDue(), roll.getLastNetted(), roll.getLastRaised()),
                roll.getIssuedLifetime());
        // The city's auctions (CD2, D33): how often the stop sat more than a point over fair, which is what
        // the default cap of one point (Auction.MAX_TAIL) is a judgement about. A count, never a rate to hold to.
        AuctionTally auctions = g.getDebtManager().getAuctionTally();
        out.printf("  Auctions: %,d sale(s), $%,.0fk of $%,.0fk asked; %,d tail(s) over a point (%.1f%%), %,d short;"
                + " the largest tail %.1f bp%n",
                auctions.auctionSales(), auctions.faceSold(), auctions.faceAsked(),
                auctions.auctionTailsOverPoint(), pct(auctions.auctionTailsOverPoint(), auctions.auctionSales()),
                auctions.auctionShortSales(), auctions.largestTail() * 10_000);
        /*
         * WHO HOLDS IT, AND WHAT IT COSTS BY MATURITY (0.7.1): the four holders
         * at the end at face, what the households bought and sold over the run,
         * and the curve's two ends - the ten- and fifty-year rates the city
         * would pay today, and what the central bank's holdings take off the
         * long end.
         */
        DebtManager dm = g.getDebtManager();
        CentralBank holder = g.getCentralBank();
        out.printf("  who holds it at the end: households $%,.0fk, the bank $%,.0fk, the central bank"
                + " $%,.0fk, abroad $%,.0fk (face); the households paid $%,.0fk at %d settle(s),"
                + " sold $%,.0fk back to the desk in %d month(s) and were paid $%,.0fk of coupons;"
                + " the central bank traded in %d month(s), bought $%,.0fk and sold $%,.0fk%n",
                dm.householdPrincipal(), dm.bankPrincipal(), dm.centralBankPrincipal(),
                dm.getForeignPrincipal(), householdsBoughtRun, monthsHouseholdsBought,
                deskBoughtRun, monthsDeskBought, couponsToHouseholdsRun, monthsCentralBankTraded,
                holder.getBoughtPaperLifetime(), holder.getSoldPaperLifetime());
        // ...and the businesses (CD2, slice 4), a line of their own: face held at the end, what
        // they paid for it over the run and what the desk paid them back.
        out.printf("  the businesses hold $%,.0fk of it (face); they paid $%,.0fk at %d settle(s), sold"
                + " $%,.0fk back to the desk and were paid $%,.0fk of coupons%n",
                dm.firmPrincipal(), g.getOutwardInvestment().getLifetimePaperBought(), monthsFirmsBought,
                g.getOutwardInvestment().getLifetimePaperSold(), couponsToFirmsRun);
        // ...and the world (CD2, slice 5): face held at the end and at its most, what it paid over the run, what the
        // desk paid it for the paper that left with its money, and what the city paid it.
        out.printf("  the world holds $%,.0fk of it (face; at most $%,.0fk); it paid $%,.0fk at %d settle(s), sold"
                + " $%,.0fk back to the desk in %d month(s) and was paid $%,.0fk of coupons and $%,.0fk of principal%n",
                dm.worldPrincipal(), peakWorldPaper, g.getCapitalFlows().getLifetimePaperBought(), monthsWorldBought,
                g.getCapitalFlows().getLifetimePaperSold(), monthsWorldSold, couponsToWorldRun, principalToWorldRun);
        out.printf("  the curve at the end: note %.2f%%, 10-year %.2f%%, 50-year %.2f%%;"
                + " the central bank's holdings take %.3f points off the 50-year (dial %.0f%%,"
                + " holding %.1f%% of the term paper)%n",
                dm.curveRate(6) * 100, dm.curveRate(120) * 100, dm.curveRate(600) * 100,
                dm.compression(600) * 100, holder.getTargetShare() * 100,
                dm.centralBankShareOfTerm() * 100);
        out.printf("  the holdings at their most: %.3f points off the 50-year (m%d, holding %.1f%% of the"
                + " term paper, the 50-year at %.2f%%)%n",
                peakCompression * 100, peakCompressionMonth, heldShareAtPeak * 100, longRateAtPeak * 100);
        out.printf("  the curve: %d month(s) inverted (10-year under 1-year), %d steep (10-year over 1-year by 2+ points);"
                + " the widest move the market expected the dial to make %.2f points%n",
                monthsCurveInverted, monthsCurveSteep, widestExpectedMove * 100);
        // ...and the floor split by who holds the paper (0.7.15): the central bank's
        // share at the policy rate, the rest at the bank's floor (DebtManager.floorRate()).
        out.printf("  the floor at the end: %.2f%% (the policy rate %.2f%%, the bank's floor %.2f%%; the central"
                + " bank holds %.1f%% of all the city's paper); it paid the households $%,.0fk for their paper"
                + " over the run, of the $%,.0fk it paid for paper%n",
                dm.floorRate() * 100, dm.getPolicyRate() * 100, dm.bankFloorRate() * 100,
                dm.centralBankShareOfPaper() * 100, holder.getBoughtFromHouseholdsLifetime(),
                holder.getBoughtPaperLifetime());
        // ...and the landlords' glut (RN1): the months the carry lift was waived on a leg under the glut line.
        out.printf("  the landlords' carry lift was waived in %d month(s) on the studio leg and %d on the family leg"
                + " (a leg in glut is not lifted to cover the carry)%n", monthsStudioLiftWaived, monthsFamilyLiftWaived);
        // ...and its own maturing paper, rolled at issue (0.7.15, round 2).
        out.printf("  the central bank rolled $%,.0fk of its own maturing par at issue over the run, paying"
                + " $%,.0fk%n", holder.getParAtIssueLifetime(), holder.getBoughtAtIssueLifetime());

        /*
         * THE CENTRAL BANK (0.7.0): its balance sheet at the end, the money
         * supply, and what the treasury drew on it and left unpaid over the
         * run. The two money figures are the Money page's getters.
         */
        CentralBank cb = g.getCentralBank();
        out.printf("  the central bank: M0 $%,.0fk (reserves $%,.0fk, currency $%,.0fk), M2 $%,.0fk;"
                + " lent the bank $%,.0fk at the window and the treasury $%,.0fk; vault $%,.0fk;"
                + " equity $%,.0fk (a loss of $%,.0fk carried)%n",
                cb.m0(), cb.getReserves(), cb.getCurrency(), g.getM2(),
                cb.getAdvancesToBank(), cb.getAdvancesToTreasury(), cb.getVault(),
                cb.equity(), cb.getLossCarried());
        out.printf("  ...made $%,.0fk and destroyed $%,.0fk since founding; paid the bank $%,.0fk"
                + " on reserves this month at %.2f%%; remitted $%,.0fk to the treasury over the run%n",
                cb.getIssuedLifetime(), cb.getRetiredLifetime(), cb.getInterestOnReserves(),
                g.getDebtManager().getPolicyRate() * 100, cb.getRemittedLifetime());
        // The defence (0.7.2): see THE DEFENCE OVER THE RUN.
        out.printf("  the defence: sold US$%,.0fk of the vault defending the currency over the run, in %,d"
                + " month(s), the most US$%,.0fk (m%d); $%,.0fk of the central bank's equity spent on it; the vault ends at"
                + " US$%,.0fk%n",
                defendedUsdRun, monthsDefended, peakDefenceUsd, peakDefenceMonth,
                cb.getDefendedLifetime(), fx.getReservesUsd());
        out.printf("  the land office: US$%,.0fk paid abroad over the run in %,d month(s), US$%,.0fk of it"
                + " out of the vault; $%,.0fk here at the day's rates, %s%n",
                fx.getLandUsdLifetime(), monthsLandBought, fx.getLandUsdFromVaultLifetime(), landLocalRun,
                fx.getLandUsdLifetime() <= 0 ? "none bought"
                        : String.format("%.1f%% %s than at the founding rate", Math.abs(landLocalRun
                                / fx.getLandUsdLifetime() - 1) * 100,
                                landLocalRun < fx.getLandUsdLifetime() ? "cheaper" : "dearer"));
        out.printf("  ...ground kept ahead (0.7.58): %,d offer(s) bought over the run, %.2f km2 dry, US$%,.0fk; the"
                + " cash share stopped a look short %,d time(s)%n", groundAheadBought,
                LandManager.km2(groundAheadSqFt), groundAheadUsd, groundAheadShort);
        out.printf("  ...and funded while a sector waited on ground (FB11): %,d of them and %,d room move(s) on the funding"
                + " page's bond, %,.0f raised for the ground kept ahead; %,d bond(s) that bought no ground, %,.0f raised by them%n",
                groundAheadFunded, roomMovesFunded, groundAheadBorrowed, groundBondsUnspent, groundBondsUnspentRaised);
        out.printf("  ...the test for borrowing (ARL1, %s): asked %,d time(s), refused %,d, %,d of them a bond the interest alone would"
                + " have lent; the first: %s%n", SERVICE_PRINCIPAL ? "principal and interest" : "interest alone",
                servicingAsked, servicingRefused, servicingRefusedInterestLent, servicingFirstRefused);
        out.printf("  ...and across the skips (LP-G1): %,d ground look(s) inside a skip; the most months a skip let the"
                + " ground go unlooked at, %d (the horizon %.0f)%n", groundLooksInSkips, longestGroundGap, BuildAdvice.HORIZON);
        out.printf("  ...the build's bonds (CC1-S): %,d at home, %,d abroad, the dearest abroad %.2f%%%n",
                bondsAtHome, bondsAbroad, dearestAbroad * 100);
        out.printf("  ...room to grow past the ground-ahead line (0.7.67, M3b): %,d offer(s) bought by the move; %,d Bus"
                + " Network(s), %,d Light Rail Line(s), %,d Metro Line(s) standing at the end%n", roomMovesBought,
                qty(g, "Bus Network"), qty(g, "Light Rail Line"), qty(g, "Metro Line"));
        // ...and the island links (AL1): only when one was ordered or held - a generated world is one landmass, and its trace is what it was.
        if (islandBridges + islandPorts + islandLinksHeld > 0) {
            out.printf("  ...island links (AL1): %,d bridge(s) and %,d sea terminal(s) ordered to link an island, %,d link(s) held%n",
                    islandBridges, islandPorts, islandLinksHeld);
        }
        // ...and the foothill prepared for buildings (ET2, SitePreparation): only when the city prepared any - a generated world is all flat, and its trace is what it was.
        if (g.getLandManager().getPreparedSqFt() > 0) {
            double billedAll = g.getSectors().construction().getBilledPoints();
            out.printf("  ...foothill prepared (ET2): %.3f km2, %,.1f points (%.2f%% of the %,.1f points billed), $%,.0fk before the builders' tax, in %,d order(s)%n",
                    LandManager.km2(g.getLandManager().getPreparedSqFt()), g.preparationPointsBilled(),
                    billedAll > 0 ? 100 * g.preparationPointsBilled() / billedAll : 0, billedAll, g.preparationMoneyBilled(), g.preparationOrders());
        }
        // ...and the highways' and railways' cuts, viaducts and tunnels (ET4, RunWorks): only when a run was ordered on slopes - on flat ground there are none, and the trace is what it was.
        if (g.runWorksOrders() > 0) {
            double billedAll = g.getSectors().construction().getBilledPoints();
            LandManager lm = g.getLandManager();
            out.printf("  ...the runs' works on the slopes (ET4): %,d order(s), %,.1f points (%.2f%% of the %,.1f points billed), $%,.0fk before the builders' tax;"
                            + " the runs' ground at the end flat %.3f km2, foothill %.3f, steep %.3f%n",
                    g.runWorksOrders(), g.runWorksPointsBilled(), billedAll > 0 ? 100 * g.runWorksPointsBilled() / billedAll : 0, billedAll,
                    g.runWorksMoneyBilled(), LandManager.km2(lm.getRunsOnFlatSqFt()), LandManager.km2(lm.getRunsOnFoothillSqFt()),
                    LandManager.km2(lm.getRunsOnSlopeSqFt()));
        }
        out.printf("  ...the road by its life (0.7.70, N1): %,d Gravel Road(s), %,d Paved Road(s), %,d Elevated Highway(s)"
                + " standing at the end; %,d paving(s) of %,d gravel road(s) ordered, %,d being paved%n",
                qty(g, "Gravel Road"), qty(g, "Paved Road"), qty(g, "Elevated Highway"), pavings, roadsPaved,
                g.pavingNow());
        out.printf("  essential works: %d months, automatic building off %d, no order while on and over debt limit %d,"
                + " any service under a fifth served %d%n", worksMonths, worksOffMonths, worksDebtIdleMonths, worksLowMonths);
        out.printf("  ...months under a fifth served %s; minimum served %s%n", worksLow, worksMin);
        out.printf("  ...months under a fifth after founding m%d: %s%n", HELD_AFTER, worksLowLater);
        out.printf("  ...essential works decisions: %s%n", worksReasons);
        out.printf("  ...months under 90%% served: %s%n", worksUnder90);
        out.printf("  ...longest spell under 90%%: %s%n", worksLongest);
        out.printf("  ...last month of that longest spell: %s%n", worksLongestEnd);
        out.printf("  ...pass outcomes during that longest spell: %s%n", worksLongestReasons);
        out.printf("  ...first work's quoted lead near the start of that spell: %s%n", worksLongestLead);
        out.printf("  ...under 90%% by pass outcome/cut: %s%n", worksShortReasons);
        out.printf("  ...automatic power buildings ordered: %s%n", worksPowerOrders);
        out.printf("  ...automatic power buildings ordered by decade: %s%n", worksPowerByDecade);
        out.printf("  ...the power planner (PW3): reserve-test suggestions %d, spread suggestions %d, offers assembled past the listing %d%n",
                BuildAdvice.RESERVE_ORDERS.get(), BuildAdvice.SPREAD_ORDERS.get(), g.getAutoBuilder().getAssembledOffers());
        BuildAdvice.Measure powerMeasure = BuildAdvice.Measure.of(BuildAdvice.Kind.POWER);
        for (BuildingsTemplate plant : g.getBuildingManager().getTemplates()) if (powerMeasure.serves(plant)) {
            out.printf("  ...power comparison at m%d, one %s: %s%n", g.getMonth(), plant.getName(),
                    BuildCard.worksValue(g, plant, powerMeasure).words());
        }
        if (AUTOBUILD) {
            AutoBuilder ab = g.getAutoBuilder();
            out.printf("  ...automatic building (0.7.73, N4, -Dplaytest.autobuild): %,d order(s), %,d building(s), $%,.0fk"
                    + " spent, $%,.0fk borrowed on %,d bond(s); %,d offer(s) of ground bought for it; held back at the last"
                    + " pass: %s%n", ab.getOrders(), ab.getBuildings(), ab.getSpent(), ab.getBorrowed(), ab.getBonds(),
                    autoBuildGroundBought,
                    ab.held().isEmpty() ? "nothing" : String.join(" | ", ab.held()));
        }
        if (CHILDCARE) {
            out.printf("  ...childcare by the advice's card (0.7.71, N2, -Dplaytest.childcare): %,d order(s) %s; %,d Small"
                    + " Childcare Centre(s), %,d Childcare Centre(s), %,d Large Childcare Centre(s) standing at the end"
                    + " against %,d home building(s)%n", childcareOrders, childcareBuilt,
                    qtyOf(g, 15), qtyOf(g, 16), qtyOf(g, 17), homeBuildings(g));
        }
        out.printf("  ...childcare on the map (0.7.139, CC1): %s%n",
                childcareSeen.isEmpty() ? "the run reached none of its months" : String.join("; ", childcareSeen));
        out.printf("  ...iron a whole field at a time (0.7.64): %,d offer(s) bought, %,d on the funding page's bond; first"
                + " needed %s, the first bought %s; looks that needed iron and could not pay %,d, found none listed %,d,"
                + " and whose cheapest field would not pay itself back (0.7.67) %,d; %,d iron site(s) and %d mine(s) at the"
                + " end%n", ironFieldsBought, ironFieldsOnBond,
                firstIronNeedMonth > 0 ? "m" + firstIronNeedMonth : "never", firstIron,
                ironCouldNotPay, ironNoneListed, ironDoesNotPay, g.getLandManager().getIronDeposits(), qtyOf(g, Mining.IRON_MINE));
        UtilitiesHandler water = g.getServicesManager().getUtilitiesHandler();
        if (g.hasCityMap()) {
            CityMap map = g.getCityMap();
            out.printf("  the city map (0.7.60): kept up %,d month(s), its districts off the buildings in %,d; %,d of %,d"
                    + " reload(s) read it back the same; %d district(s) at the end, %,d of its %,d owned iron sites"
                    + " under mines; dropped %d time(s)%n", mapMonths, mapMismatches, mapReloadsSame, mapReloads,
                    map.districts().size(), qtyOf(g, Mining.IRON_MINE), map.ownedSites(Resource.IRON),
                    g.getMapFailures());
            out.println("  direct sidecar reads kept every journal at months " + mapSidecarMonths);
            for (String line : layoutLines(seconds)) out.println(line);
        }
        // A map dropped mid-run is gone from the city, so this is asked whether or not one stands now.
        if (g.getMapFailures() > 0) flag(g.getMonth(), "the city map was dropped", g.getMapFailures() + " time(s)");
        out.printf("  ...water past the fresh water limit (0.7.59): %,d offer(s) bought for lake or river and %,d for a"
                + " coast, of %,d move(s) offered; the city ends with %.2f km2 of lake and river and %.2f of sea, %d water"
                + " plant(s) and %d desalination plant(s), a limit of %,.0f units (rights %,.0f), %.0f%% of the fresh"
                + " plants idle%n", freshBought, coastsBought, waterLandOffered, g.getLandManager().getFreshKm2(),
                g.getLandManager().getSeaKm2(), qty(g, "Water Treatment Plant"), qty(g, "Desalination Plant"),
                water.getFreshCap(), g.getFreshRights(), water.getFreshIdleShare() * 100);
        out.printf("  ...fuel (0.7.62): %,d offer(s) with oil bought; the first well %s, the first refinery %s; at the end"
                + " %d well(s) on %,d oil site(s) with %,.0f t of crude left, and %d refinery(ies), at most %d; the"
                + " drivers', the railway's and (0.7.83) the vans' fuel $%,.0fk over the run at wholesale, %.1f%% of it"
                + " bought abroad%n", oilBought,
                firstWellMonth > 0 ? "m" + firstWellMonth : "never", firstRefineryMonth > 0 ? "m" + firstRefineryMonth : "never",
                qty(g, "Oil Well"), g.getLandManager().getOilSites(), g.getLandManager().getOilReserveTonnes(),
                qty(g, "Oil Refinery"), mostRefineries, fuelBillRun,
                fuelBillRun > 0 ? fuelAbroadRun / fuelBillRun * 100 : 0);
        StringBuilder refined = new StringBuilder();
        for (java.util.Map.Entry<Good, Double> e : refinedRun.entrySet()) {
            if (!(e.getValue() > 0)) continue;
            refined.append(refined.length() == 0 ? "" : ", ").append(e.getKey().label().toLowerCase())
                    .append(String.format(" %,.0f", e.getValue()));
        }
        out.printf("  ...the refinery's products (0.7.76): made over the run %s; written off for want of tank room %,.0f%n",
                refined.length() == 0 ? "none" : refined.toString(), refinedWrittenOff);
        out.printf("  ...the spread planner (0.7.82, money gate %s): the first refiners' building %s; opened %s; sold back"
                        + " %s; at most %d crude unit(s) and %d conversion unit(s)%n",
                g.getSectors().refining().planner().moneyGate(), firstRefinerMonth > 0 ? "m" + firstRefinerMonth : "never",
                refinersOpened.isEmpty() ? "none" : refinersOpened, refinersSold.isEmpty() ? "none" : refinersSold,
                mostCrudeUnits, mostConversionUnits);
        ham.citybuildersim.sectors.Oil oilWells = g.getSectors().oil();
        double wellsAsNew = oilWells.newWellsCapacity(), wellsLift = oilWells.getCapacity(Good.CRUDE);
        out.printf("  ...the wells' decline (0.7.84): %,.0f t of crude lifted over the run, at most %d well(s); %d retired worn"
                        + " out (after %d months); at the end %d on %d dry oil site(s) of %d, lifting %,.0f t a month, %s of new%n",
                crudeLiftedRun, mostWells, g.getWellsWornOut(),
                ham.citybuildersim.sectors.Oil.lifeMonths(ham.citybuildersim.sectors.Oil.WellKind.LAND),
                oilWells.landWellsStanding(), g.getLandManager().getSites(Resource.OIL, true), g.getLandManager().getOilSites(),
                wellsLift, wellsAsNew > 0 ? String.format("%.0f%%", wellsLift / wellsAsNew * 100) : "none");
        ham.citybuildersim.sectors.Retail forecourts = g.getSectors().retail();
        double cars = g.getHouseholdBalance().totalCars();
        out.printf("  ...the phase-1 buyers (0.7.83): the vans' diesel $%,.0fk over the run (%,.0f L), %.2f%% of the"
                        + " businesses' payrolls; lubricants %,.0f L bought (%.1f%% abroad); bitumen %,.1f t drawn for roads"
                        + " ($%,.0fk); the refiners' lubricants %s of the crude they ran%n",
                vanDieselRun, vanDieselLitresRun, payrollRun > 0 ? vanDieselRun / payrollRun * 100 : 0,
                lubricantsBoughtRun, lubricantsBoughtRun > 0 ? lubricantsImportedRun / lubricantsBoughtRun * 100 : 0,
                g.getBitumenTonnes(), g.getBitumenCost(),
                crudeRefinedLitresRun > 0
                        ? String.format("%.2f%%", refinedRun.getOrDefault(Good.LUBRICANTS, 0.0) / crudeRefinedLitresRun * 100)
                        : "none (no crude run)");
        out.printf("  ...the forecourts (0.7.83): the first filling station %s; %d at the end, at most %d; %,.0f car(s) a"
                        + " station at the end; the drivers' petrol %,.0f L at the pump and %,.0f L past the stations over the"
                        + " run, paid %.4fx its wholesale cost; the last month a litre %s at the pump on %s wholesale%n",
                firstStationMonth > 0 ? "m" + firstStationMonth : "never", forecourts.stationsStanding(), mostStations,
                forecourts.stationsStanding() > 0 ? cars / forecourts.stationsStanding() : 0,
                pumpLitresRun, queueLitresRun, pumpWholesaleRun > 0 ? pumpBillRun / pumpWholesaleRun : 0,
                Double.isFinite(forecourts.getPumpPrice()) ? String.format("%.6f", forecourts.getPumpPrice()) : "none",
                Double.isFinite(forecourts.getWholesaleLitre()) ? String.format("%.6f", forecourts.getWholesaleLitre()) : "none");
        out.printf("  ...the ports (0.7.86): %s ordered, the first %s; %d terminal(s) standing at the end; a look found a"
                        + " berth's worth and no coast %d time(s); %,.0f t by sea over the run, %.2f%% of the %,.0f t across"
                        + " the boundary; the boats: %,d calls over the run, at most %d a month (%s), %d the last month; crude"
                        + " held back for room %d month(s)%n",
                terminalsOrdered.isEmpty() ? "no terminal" : terminalsOrdered.toString(),
                firstTerminalMonth > 0 ? "m" + firstTerminalMonth : "never", terminalsStanding(g), portsNoCoast,
                seaTonnesRun, boundaryTonnesRun > 0 ? seaTonnesRun / boundaryTonnesRun * 100 : 0, boundaryTonnesRun,
                callsRun, mostCalls, mostCallsMonth > 0 ? "m" + mostCallsMonth : "never", lastCalls, heldBackMonths);
        // The Ports division over the run (FR3): see THE PORTS DIVISION OVER THE RUN.
        StringBuilder divisionKinds = new StringBuilder(), berthsStanding = new StringBuilder();
        for (Ports.Cargo k : Ports.Cargo.values()) {
            divisionKinds.append(String.format("%s: billed %d month(s), %,.0f t, %s; ", k.label(), portBilledMonths[k.ordinal()],
                    portTonnesRun[k.ordinal()], portLastQuote[k.ordinal()] > 0
                            ? String.format("last quote $%.2f a tonne ($%.2f at founding prices)", portLastQuote[k.ordinal()] * 1000,
                                    portLastQuote[k.ordinal()] * 1000 / Math.max(1e-9, g.getPriceIndex().getIndex())) : "no quote"));
        }
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            long n = Ports.isPort(t) ? g.getBuildingManager().getQuantity(t.getId()) : 0;
            if (n > 0) berthsStanding.append(t.getName()).append(" x").append(n).append(", ");
        }
        out.printf("  Ports division: %shandling billed $%,.0fk and port dues paid $%,.0fk over the run; the best month of"
                        + " uncovered dry bulk %.0f%% of a Bulk Berth's month (m%d) against the %.0f%% a berth is worth; berths standing: %s%n",
                divisionKinds, portHandlingRun, portDuesRun, portBestUncoveredShare * 100,
                portBestUncoveredMonth, Ports.WORTH_A_BERTH * 100,
                berthsStanding.length() > 0 ? berthsStanding.substring(0, berthsStanding.length() - 2) : "none");
        // The city's own bulk on the railway over the run (FR6): see THE CITY'S OWN BULK ON THE RAILWAY OVER THE RUN.
        out.printf("  Home rail: the city's own bulk on rails in %d months (%s), %,.0f t, the quay's %,.0f t in %d months with a port yard;"
                        + " billed $%,.0fk over the run; the last home share %.0f%%.%n",
                homeRailMonths, homeRailFirst > 0 ? "from m" + homeRailFirst : "never", homeRailedRun, quayRailedRun, portYardMonths,
                homeBilledRun, homeLastShare * 100);
        out.printf("  ...the vault at its lowest US$%,.0fk (m%d); half the founders' dollars gone %s; all but a"
                + " hundredth gone %s%n", vaultLow == Double.MAX_VALUE ? 0 : vaultLow, vaultLowMonth,
                halfGoneMonth > 0 ? "by month " + halfGoneMonth : "never",
                emptyMonth > 0 ? "by month " + emptyMonth : "never");
        out.printf("  the treasury's advances: $%,.0fk owed at the end against a ceiling of $%,.0fk"
                + " (%.0f months of revenue%s);"
                + " $%,.0fk printed for it since founding; on advances %,d month(s), at the ceiling"
                + " %,d; at most $%,.0fk (m%d); first drawn %s%n",
                cb.getAdvancesToTreasury(), cb.ceiling(), cb.getAdvancesCeilingMonths(),
                ADVANCES_MONTHS != null ? ", set by -Dplaytest.advancesMonths" : ", the default",
                cb.getPrintedLifetime(),
                monthsOnAdvances, monthsAtCeiling, peakAdvances, peakAdvancesMonth,
                firstAdvanceMonth > 0 ? "in month " + firstAdvanceMonth : "never");
        StringBuilder byLine = new StringBuilder();
        for (java.util.Map.Entry<TreasuryLine, Double> owedOn : g.getArrearsByLine().entrySet()) {
            byLine.append(String.format("%s $%,.0fk, ", owedOn.getKey().label, owedOn.getValue()));
        }
        out.printf("  arrears: $%,.0fk owed and unpaid at the end%s; refused $%,.0fk and paid down"
                + " $%,.0fk over the run; at most $%,.0fk (m%d)%n",
                g.getArrearsTotal(),
                byLine.length() > 0 ? " (" + byLine.substring(0, byLine.length() - 2) + ")" : "",
                g.getArrearsRefusedLifetime(), g.getArrearsPaidLifetime(),
                peakArrears, peakArrearsMonth);

        /*
         * THE CONSERVATION LAWS WERE EXERCISED (GT1). A law a broken system also
         * passes is not a test - ConservationCheck's own words: a warehouse that
         * never sold and never moved balances at 0 in, 0 out, and with no unbilled
         * draw the utility's booking of it is never tried. So the premises are
         * findings too, asserted over the whole run.
         */
        int endMonth = g.getMonth();
        if (foodMonths == 0) {
            flag(endMonth, "the food law was never exercised",
                    "the industry sector had no bread line in any month played");
        } else {
            if (breadSoldRun <= 0) {
                flag(endMonth, "the food law was never exercised: no bread was sold",
                        String.format("%,d month(s) checked, made %,.0f, sold 0", foodMonths, breadMadeRun));
            }
            if (breadHigh <= breadLow) {
                flag(endMonth, "the food law was never exercised: the bread stock never moved",
                        String.format("%,d month(s) checked, the stock stayed at %,.0f", foodMonths, breadLow));
            }
        }
        if (unbilledMonths == 0) {
            flag(endMonth, "the electricity law was never exercised: there was never unbilled draw",
                    "the utility invoiced every watt in every month played");
        }
        out.printf("  conservation (GT1, from ConservationCheck): bread made %,.0f sold %,.0f over %,d month(s), stock ranged %,.0f to %,.0f;"
                        + " electricity and water revenue %s the sectors' bills, and the homes' (PW8), every month; unbilled draw in %,d month(s)%n",
                breadMadeRun, breadSoldRun, foodMonths, foodMonths > 0 ? breadLow : 0, foodMonths > 0 ? breadHigh : 0,
                findings.containsKey(POWER_BROKEN) || findings.containsKey(WATER_BROKEN) ? "did NOT match" : "matched", unbilledMonths);
        homesPowerShare(out, endMonth);
        out.printf("  the sea's water (PW1-W): delivered in %,d month(s); under SEA_MARGIN_SHARE of its output, its power spread over the water served,"
                        + " in %,d; under a tenth of the water served in %,d; its smallest share of the water served %s%n",
                seaMonths, seaIdleMonths, seaSmallMonths, seaMonths > 0 ? String.format("%.4f", seaShareLow) : "none");

        /*
         * CREDIT, BY SECTOR. The bank's line above says what it holds; this
         * says who owes it and who cannot borrow, which is the half nobody
         * could see without writing a probe. A bank with equity and no book
         * is either a city that needs no credit or six sectors that are
         * barred from it, and those are different findings.
         */
        // "went under": the whole-sector backstop only since 0.7.8 - a
        // sector's firms defaulting a slice at a time is not on its record.
        out.println("  credit by sector (cash / assets / owes / rate / went under whole / ban left / loss streak):");
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        java.util.Map<String, Integer> streaks = g.getBusinessInvestment().getLossMonthsState();
        for (String sector : Sectors.KEYS) {
            out.printf("    %-15s $%,14.0fk  $%,14.0fk  $%,12.0fk  %5.2f%%  %3d  %4d mo  %5d mo%n",
                    sector,
                    g.getEconomyManager().getSectorCash(sector),
                    credit.getAssets(sector),
                    credit.getPrincipal(sector),
                    credit.getRate(sector) * 100,
                    credit.getRestructureCount(sector),
                    credit.getBlockedMonths(sector),
                    streaks.getOrDefault(sector, 0));
        }

        // CU2: the copper works standing at the end, by name (spec-world-prices.md 5: main's seeds 1-3 stood 363 to 446 Rod Mills at m2400 on
        // rod priced apart from its cathode); CopperRefiningCheck's played count reads this line
        BuildingManager works = g.getBuildingManager();
        out.printf("  copper works at the end: %s%n", String.join(", ", java.util.Arrays.stream(COPPER_WORKS)
                .map(name -> name + " " + works.countByName(name)).toList()));

        // TPF1 and MTI1: the partners' month and the investors' count, over the run's two windows; flagged here, above the findings.
        tradeFootOverTheRun(out, endMonth);

        out.println("\n--- what the advisor tried, and what happened ---\n");
        refusals.entrySet().stream()
                .sorted((x, y) -> y.getValue() - x.getValue())
                .limit(24)
                .forEach(en -> out.printf("  %-46s %6d%n", en.getKey(), en.getValue()));

        monthCost(g);

        out.println("\n--- findings ---\n");
        if (findings.isEmpty()) {
            out.println("  Nothing. Every month passed the audit and every reload matched.");
        } else {
            for (Map.Entry<String, Finding> entry : findings.entrySet()) {
                Finding f = entry.getValue();
                // A FAIL line each (HS1): the suite's judge names a finding by its text, so a known-reds
                // row can pass one finding and no other; before, every finding read "(no FAIL line)".
                out.printf("  FAIL %-46s %5d time(s), months %d-%d%n",
                        entry.getKey(), f.count, f.firstMonth, f.lastMonth);
                if (f.worst != null) {
                    out.printf("        worst, month %d: %s%n", f.worstMonth, f.worst);
                }
            }
        }

        // -Dplaytest.keep=<folder> (FR7, 2026-10-18): the run's last city kept for a headless render of its map; see keepCity().
        String keep = System.getProperty("playtest.keep");
        if (keep != null) keepCity(g, root, Path.of(keep));
        cleanUp(root);
        System.out.println("--- HA1 money audit fixtures ---");
        MoneyFixtures.run(args);
        System.exit(findings.isEmpty() && MoneyFixtures.fails == 0 ? 0 : 1);
    }

    /**
     * The report's line for the city's ground by landmass (ET5), printed after ITS GROUND AT THE END: "  ITS LANDMASSES AT THE END:
     * Home 177.7 km2, Island 2 3.1 km2 (not linked); terminals off home 0" (LandmassView.reportLine()). Null for a city that owns ground
     * on one landmass - every generated world, and an Earth city whose ground lies on its home landmass - which prints nothing here,
     * exactly what it printed before the line was made (LandmassCheck 11 holds that).
     */
    static String landmassesLine(LandManager ground) {
        String line = LandmassView.reportLine(ground.getLandmasses());
        return line == null ? null : "  " + line;
    }

    /**
     * The run's last city saved as slot 10 and copied into keep/data/saves
     * (FR7, 2026-10-18), for FR7's headless renders of a played city's map
     * (FR7's render tool, beside its notes in docs/queue/FR7/). After the report, so the report is the
     * run's to the byte; unset, nothing is written.
     */
    static void keepCity(Game g, Path root, Path keep) {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            if (!g.saveGame(10, "playtest kept").ok) return;
            Path from = root.resolve("data").resolve(GameFiles.SAVES_FOLDER), to = keep.resolve("data").resolve(GameFiles.SAVES_FOLDER);
            Files.createDirectories(to);
            try (var files = Files.list(from)) {
                for (Path p : (Iterable<Path>) files::iterator) {
                    if (p.getFileName().toString().startsWith("slot-10")) {
                        Files.copy(p, to.resolve(p.getFileName().toString()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        } catch (java.io.IOException e) {
            real.println("  (could not keep the city: " + e.getMessage() + ")");
        } finally {
            System.setOut(real);
        }
    }

    /**
     * A sector's name in three or four characters, for the checkpoint line.
     *
     * Derived from the key so that adding a sector cannot break it: initials
     * for a two-word name, the first three letters otherwise. Retail -> Ret,
     * Real Estate -> RE, Business Services -> BS.
     *
     * ...AND NO TWO ALIKE (0.7.136, batch FX1): Coal Mining and Copper Mining
     * were both CM. Where two of Sectors.KEYS share a tag, each spells its
     * first word out a letter further until they differ - CoaM and CopM -
     * and a tag no other sector shares is as it was (distinctCuts()).
     */
    static String shortTag(String key) {
        if (key == null || key.isEmpty()) return "?";
        String tag = distinctCuts(Sectors.KEYS, LongPlaytest::tagAt).get(key);
        return tag != null ? tag : tagAt(key, 0);
    }

    /** shortTag()'s rule with the first word `extra` letters longer: the initials of a name of several words, the first three letters (and `extra` more) of one. */
    static String tagAt(String key, int extra) {
        String[] words = key.trim().split("\\s+");
        if (words.length > 1) {
            StringBuilder t = new StringBuilder();
            t.append(Character.toUpperCase(words[0].charAt(0)))
                    .append(words[0], 1, Math.min(words[0].length(), 1 + extra));
            for (int i = 1; i < words.length; i++) if (!words[i].isEmpty()) t.append(Character.toUpperCase(words[i].charAt(0)));
            return t.toString();
        }
        return key.substring(0, Math.min(3 + extra, key.length()));
    }

    /**
     * A company's name cut to `letters` characters for a trace line (0.7.136,
     * batch FX1): the whole of a shorter one - "Oil", which the bank trace's
     * substring(0, 4) threw on - and, where two of Equity.COMPANIES (the
     * sectors and the bank) share their first `letters`, as many more as
     * tell them apart ("Copper M", "Copper R"). A name no other shares its
     * cut with is cut as it was, so its columns do not move.
     */
    static String cut(String key, int letters) {
        String c = distinctCuts(Equity.COMPANIES, (k, extra) -> k.substring(0, Math.min(k.length(), letters + extra))).get(key);
        return c != null ? c : key.substring(0, Math.min(key.length(), letters));
    }

    /**
     * Each key's cut, `cut.apply(key, extra)`, its `extra` raised a step at a
     * time for every key whose cut another shares, until no two are alike -
     * or the cuts stop growing, after a key's whole length (0.7.136).
     */
    static Map<String, String> distinctCuts(String[] keys, java.util.function.BiFunction<String, Integer, String> cut) {
        int[] extra = new int[keys.length];
        String[] tags = new String[keys.length];
        for (int round = 0; ; round++) {
            for (int i = 0; i < keys.length; i++) tags[i] = cut.apply(keys[i], extra[i]);
            boolean[] clash = new boolean[keys.length];
            boolean any = false;
            for (int i = 0; i < keys.length; i++) {
                for (int j = i + 1; j < keys.length; j++) {
                    if (tags[i].equals(tags[j])) { clash[i] = clash[j] = true; any = true; }
                }
            }
            if (!any || round >= DISTINCT_ROUNDS) break;
            for (int i = 0; i < keys.length; i++) if (clash[i]) extra[i]++;
        }
        Map<String, String> out = new java.util.LinkedHashMap<>();
        for (int i = 0; i < keys.length; i++) out.put(keys[i], tags[i]);
        return out;
    }

    /** The most letters distinctCuts() adds to a name: past the longest key there is nothing left to add. */
    static final int DISTINCT_ROUNDS = 64;

    /**
     * The business economy at a checkpoint, on one line: per sector its cash,
     * write-downs and months of ban left, then hunger and the shelf.
     *
     * The end-of-run table says where a run finished; this says how it got
     * there, which is the half that was missing when a rule that liquidated
     * sectors was first measured only at month 4,000.
     */
    static String creditEra(Game g) {
        BusinessDebtManager c = g.getEconomyManager().getBusinessDebtManager();
        StringBuilder b = new StringBuilder(String.format("       credit  "));
        // Derived, not listed. A hand-written array of seven was indexed over
        // Sectors.KEYS.length and hard-crashed the whole playtest the day an
        // eighth sector was added - the one thing in the codebase that did.
        for (int i = 0; i < Sectors.KEYS.length; i++) {
            String sec = Sectors.KEYS[i];
            b.append(String.format("%s %s/%d/%d  ", shortTag(sec),
                    money(g.getEconomyManager().getSectorCash(sec)),
                    c.getRestructureCount(sec), c.getBlockedMonths(sec)));
        }
        b.append(String.format("| hunger %.0f%% shelf %.0f%%",
                g.getHouseholdBalance().getHungerRate() * 100,
                g.getHouseholdBalance().getDeliveredShare() * 100));
        return b.toString();
    }

    /**
     * The bank as a business at a checkpoint, on one line (0.7.7): its price
     * build-up at the dial - funds-transfer price, running costs, expected
     * loss and capital charge, adding to prime - then what it paid savers and
     * what share of the dial that was, and over the trailing year its net
     * interest margin, its costs over its revenue, its fees' share of its
     * revenue and its return on equity: the figures a real bank is read by.
     */
    static String bankEra(Game g) {
        Bank bk = g.getBank();
        double pol = g.getDebtManager().getPolicyRate();
        int n = Math.min(bankMonths, 12);
        double nii = 0, fees = 0, other = 0, opex = 0, net = 0, eq = 0, assets = 0, lost = 0, atRisk = 0;
        for (int i = 0; i < n; i++) {
            nii += bankNii[i]; fees += bankFees[i]; other += bankOther[i];
            opex += bankOpex[i]; net += bankNet[i]; eq += bankEquityRing[i]; assets += bankAssetsRing[i];
            lost += bankLossRing[i]; atRisk += bankAtRiskRing[i];
        }
        double revenue = nii + fees + other;
        double years = n / 12.0;
        return String.format("       bank    dial %.2f%%: ftp %.2f + run %.2f + loss %.2f + capital %.2f = prime %.2f%%"
                        + " (household %.2f%%) | savers %.2f%% = %.2f of the dial, held %d mo"
                        + " | trailing year: NIM %.2f%%, costs %.0f%% of revenue, fees %.0f%% of it, ROE %.1f%%,"
                        + " written off %.2f%% of the book"
                        + " | capital %.1f%% (target %.1f%%, top %.1f%%), %s, allowance $%,.0fk (%d sector(s) in stage 2),"
                        + " provisions %.2f%% of its book over its last year",
                pol * 100,
                bk.fundsTransferPrice(pol, Bank.PRIME_TERM_MONTHS) * 100, bk.runningCostRate() * 100,
                bk.expectedLossRate() * 100, bk.capitalCharge(pol, Bank.PRIME_TERM_MONTHS, Bank.RISK_BUSINESS) * 100,
                bk.prime(pol) * 100, bk.householdRate(pol) * 100,
                bk.depositRate() * 100, pol > 0 ? bk.depositRate() / pol : 0, depositCappedMonths,
                assets > 0 && years > 0 ? nii / (assets / n) / years * 100 : 0,
                revenue > 0 ? opex / revenue * 100 : 0,
                revenue > 0 ? fees / revenue * 100 : 0,
                // clamped: a failed bank's equity is a few dollars and its ROE a meaningless eighteen digits
                eq > 0 && years > 0 ? Math.max(-999, Math.min(999, net / (eq / n) / years * 100)) : 0,
                atRisk > 0 && years > 0 ? lost / (atRisk / n) / years * 100 : 0,
                Math.min(999, bk.capitalRatio()) * 100, bk.capitalTarget() * 100, bk.capitalTop() * 100,
                bk.payoutDecision(), bk.getAllowance(), bk.getSectorsWatched().size(),
                bk.trailingLossRate() * 100);
    }

    /** The run's deposit rate regressed on the dial: the share of a move in the policy rate savers saw, over every month. */
    static double depositBeta() {
        if (bankMonths < 2) return 0;
        double nMonths = bankMonths;
        double cov = sharePolicyDeposit / nMonths - (sharePolicy / nMonths) * (shareDeposit / nMonths);
        double var = sharePolicySq / nMonths - (sharePolicy / nMonths) * (sharePolicy / nMonths);
        return var > 1e-12 ? cov / var : 0;
    }

    static String era(Game g, String label) {
        EconomyManager e = g.getEconomyManager();
        PopulationManager p = g.getPopulationManager();
        BuildingManager b = g.getBuildingManager();
        InfrastructureManager roads = g.getInfrastructureManager();

        return String.format(
                "m%-5d %-22s pop %-7d cash %-14s GDP/mo %-11s jobs %-6d "
                + "fill %3.0f%% roads %3.0f%% cars %3.0f%% ride %3.0f%% power %3.0f%% water %3.0f%% "
                + "cityDebt %-12s bizDebt %-11s land %3.0f%% mines %d/%d ore $%.2f fields %3.0f%% crops $%.2f"
                + " px %.2f (%.2f-%.2f)",
                g.getMonth(), label,
                p.getPopulation(),
                money(g.getCash()),
                money(e.getMonthGdp()),
                p.getTotalJobs(),
                (p.getTotalJobs() > 0
                        ? 100.0 * Math.min(p.getWorkforce(), p.getTotalJobs()) / p.getTotalJobs()
                        : 100),
                roads.getThroughputRatio() * 100,
                /*
                 * THE MOTORING, IN TWO FIGURES (2026-09-16), and they belong
                 * beside the road ratio rather than anywhere else because they
                 * are what that ratio is now mostly about. The first is cars
                 * per household; the second is the share of commuters actually
                 * carried off the street. The same argument the price level's
                 * note two fields down makes: a line that carries everything
                 * except the number the mechanic is about cannot be read.
                 */
                roads.getCarOwnership() * 100,
                roads.getLoad(Traffic.COMMUTERS) > 0
                        ? roads.getTransitRiders() / roads.getLoad(Traffic.COMMUTERS) * 100 : 0,
                g.getEnergyRatio() * 100,
                g.getWaterRatio() * 100,
                money(g.getDebtManager().getAllPrincipal()),
                money(e.getBusinessDebtManager().getTotalPrincipal()),
                g.getLandManager().getUtilisation() * 100,
                g.minesCommitted(), g.getLandManager().getIronDeposits(),
                g.getMarkets().get(Good.IRON).getLocalPrice(),
                // What share of its own dinner the city grows, and what a tonne
                // is fetching. The tenth sector in two numbers; see Agriculture.
                Math.min(1, g.getSectors().agriculture().getSelfSufficiency(g)) * 100,
                g.getMarkets().get(Good.CROPS).getLocalPrice(),
                /*
                 * THE PRICE LEVEL, AND THE TWO IT HAS LIVED BETWEEN.
                 *
                 * This line carried population, cash, GDP, jobs, debt, land,
                 * ore and crops and not the one number the whole monetary side
                 * of the game is about - which is why nobody noticed that
                 * cities finishing at 0.98 had spent a century near 2.0. Three
                 * fields, and the pair in brackets is what an endpoint cannot
                 * say. See claude/the-cities-that-empty-out.md.
                 */
                g.getPriceIndex().getIndex(),
                g.getPriceIndex().getTrough(),
                g.getPriceIndex().getPeak());
    }

    /* ===== THE DOOR FOR ui.UiProbe (UP1, 2026-10-23) =====================
     *
     * The window's probe grows this run's city and then opens the real
     * window on it, to time what the interface costs as the city ages. It
     * lives in ui/, and this run's founding, builds and loop are out of its
     * reach, so three public methods hand it the city: the founding and the
     * first builds as main() makes them, the loop to a month, and the mean
     * model month the loop timed. Nothing here is the playtest's trace: no
     * finding is kept, nothing is audited, and the game's narration goes
     * nowhere. The probe's brief is docs/queue/UP1.md.
     * ===================================================================== */

    private static final PrintStream PROBE_QUIET = new PrintStream(new OutputStream() {
        @Override public void write(int b) { }
        @Override public void write(byte[] b, int off, int len) { }
    });

    /** Per-month wall time of the probe's run(g, 1), nanoseconds, by month index. */
    private static final long[] PROBE_MONTH_NANOS = new long[20_000];

    private static int probeStop;

    /**
     * For ui.UiProbe: the city main() founds - Danzik on the flag's preset, or
     * the real Earth round {@code earthSpot} when it is not null - with the
     * first builds and six months played, on {@code files}. The game's
     * narration is discarded.
     */
    public static Game probeCity(GameFiles files, String earthSpot) {
        return probeFounded(files, played(earthSpot));
    }

    /**
     * ...today's city, whatever -Dplaytest.founded says (R1g): for the harnesses whose subject is today's city, every
     * discovery known at the founding and its equipment fitted, or a moment written on today's played path (KeptCheck,
     * GroundSkipCheck). Since R1g, probeCity() founds the 1900 city as the gate's playtest does.
     */
    public static Game probeTodayCity(GameFiles files, String earthSpot) {
        return probeFounded(files, earthSpot == null ? founding() : earthFounding(earthSpot));
    }

    private static Game probeFounded(GameFiles files, Founding city) {
        PrintStream realOut = System.out;
        PrintStream savedReport = out;
        out = PROBE_QUIET;
        System.setOut(PROBE_QUIET);
        try {
            resetTheFloat();
            Game g = new Game(files, city);
            g.run();
            childcareWhenNeeded(g);
            g.getDebtManager().setAutopilot(AUTOPILOT);
            g.setRolloverMode(ROLLOVER);
            g.getCityMap();
            g.setRescueMode(RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
            g.setFundDial(FUND_DIAL);
            seedMarket(g, 0);
            villageBuild(g, "House", 40);
            villageBuild(g, "Convenience Store", 3);
            villageBuild(g, "Mixed Farm", 2);
            probeRun(g, 3);
            villageBuild(g, "House", 20);
            probeRun(g, 4);
            villageBuild(g, "Convenience Store", 2);
            villageBuild(g, "Construction Depot", 1);
            probeRun(g, 5);
            advise(g);
            probeRun(g, 6);
            ensureSchools(g);
            return g;
        } finally {
            out = savedReport;
            System.setOut(realOut);
        }
    }

    /**
     * For ui.UiProbe: the playtest's loop (long skips, the advisor's looks and
     * moves) played on {@code g} until it reaches {@code toMonth}; each month
     * is timed for probeMonthMs().
     */
    public static void probePlay(Game g, int toMonth) {
        PrintStream realOut = System.out;
        PrintStream savedReport = out;
        out = PROBE_QUIET;
        System.setOut(PROBE_QUIET);
        try {
            while (g.getMonth() < toMonth) {
                probeStop++;
                int skip = switch (probeStop % 6) {
                    case 0 -> 100; case 1 -> 12; case 2 -> 24; case 3 -> 60; case 4 -> 6; default -> 120;
                };
                skip = Math.min(skip, longestSkip());
                // ...its skip NOT watched: the probe's town is the fixture its borrowers wrote their premises on (LP-G1, THE GROUND, WATCHED ACROSS A SKIP, who watches).
                probeRun(g, Math.min(skip, Math.max(1, toMonth - g.getMonth())));
                ensureSchools(g);
                childcareWhenNeeded(g);
                for (int move = 0; move < movesPerLook(); move++) {
                    if (advise(g) == null) break;
                    probeRun(g, 1);
                }
                probeRun(g, 2);
            }
        } finally {
            out = savedReport;
            System.setOut(realOut);
        }
    }

    /** For ui.UiProbe: the mean model month, in milliseconds, over the months from (inclusive) to (exclusive) that probePlay() has timed; NaN when none. */
    public static double probeMonthMs(int from, int to) {
        long sum = 0;
        int n = 0;
        for (int m = Math.max(0, from); m < to && m < PROBE_MONTH_NANOS.length; m++) {
            if (PROBE_MONTH_NANOS[m] > 0) { sum += PROBE_MONTH_NANOS[m]; n++; }
        }
        return n == 0 ? Double.NaN : sum / 1e6 / n;
    }

    private static void probeRun(Game g, int months) {
        for (int i = 0; i < months; i++) {
            int m = g.getMonth();
            long t0 = System.nanoTime();
            run(g, 1);
            if (m >= 0 && m < PROBE_MONTH_NANOS.length) PROBE_MONTH_NANOS[m] = System.nanoTime() - t0;
        }
    }

    static String money(double v) {
        double abs = Math.abs(v);
        if (abs >= 1e9) return String.format("$%.1fT", v / 1e9);
        if (abs >= 1e6) return String.format("$%.1fB", v / 1e6);
        if (abs >= 1e3) return String.format("$%.1fM", v / 1e3);
        return String.format("$%.0fk", v);
    }

    /** The most times cleanUp() walks a scratch tree to have it gone: a file renamed or deleted under one walk is found, or not, by the next (RN1-H-M). */
    static final int CLEAN_UP_WALKS = 3;

    /**
     * Deletes a scratch tree, as far as it can, and never throws. WHY (RN1-H-M, the gate's EarthFoundingCheck, 2026-11-20): a file that vanished
     * mid-walk - an autosave's history .tmp, renamed by its writer while the walk listed it - came out of the walk's iterator as an
     * UncheckedIOException, which only IOException was caught against, and it ended the harness after every assertion had passed. Now that
     * is caught too, and the tree is walked again, up to CLEAN_UP_WALKS times, until it is gone.
     */
    static void cleanUp(Path root) {
        for (int walks = 0; walks < CLEAN_UP_WALKS && Files.exists(root); walks++) {
            try (var walk = Files.walk(root)) {
                walk.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); } catch (java.io.IOException ignored) { }
                });
            } catch (java.io.IOException | java.io.UncheckedIOException ignored) { }
        }
    }

    /**
     * Money is conserved: every dollar that leaves a pool arrives in another, or
     * crosses the city's boundary in a way the audit can name.
     *
     * The 29th harness, and the one the other twenty-eight were missing. Every
     * money bug this codebase has had was a flow with one side - a charge with no
     * payee, a tax with no payer - and each was found by hand, months after it
     * started. MoneyAudit strikes the identity every month; this plays a city with
     * all six sectors trading, borrowing, building and being taxed, and demands
     * the residual stay at rounding.
     *
     * Two cities, because a fixture that only ever grows can hide a leak that
     * only opens under stress: one is left to prosper, the other is bankrupted
     * and restructured, taxed hard, and made to import everything.
     */
    static final class MoneyFixtures {

        static int fails = 0;

        static void assertTrue(String label, boolean ok) {
            if (!ok) fails++;
            System.out.printf("%-70s %s%n", label, ok ? "OK" : "FAIL");
        }

        static void quietly(Runnable work) {
            java.io.PrintStream out = System.out;
            System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
            try { work.run(); } finally { System.setOut(out); }
        }

        static BuildingsTemplate t(Game g, String name) {
            for (BuildingsTemplate b : g.getBuildingManager().getTemplates()) {
                if (b.getName().equals(name)) return b;
            }
            throw new IllegalArgumentException("no template " + name);
        }

        /** The worst post-audit drift any month of the last play() saw. See Game.getPostAuditDrift(). */
        static double worstDrift = 0;
        static String worstDriftPool = "";

        /** The households' own lines (HL1), by the label MoneyAudit.households() notes them under. */
        static final String[] OWN_LINES = MoneyAudit.OWN_LINES;
        /** The pools' line for the credit notes on the sales nobody paid (HL2, call 1): what the households' Unfunded line was. */
        static final String UNPAID_LINE = "- sectors SalesUnpaid";

        /** The households' identity (HL1) over one play(): the months struck, the worst, the ones that did not close, and how often each own line fired. */
        static final class HouseholdsRun {
            int months = 0, breaches = 0, seizedMonths = 0;
            /** What the bankrupt's savings repaid the bank with over the run (HouseholdBalance.getSeizedAtBankruptcy()). */
            double seized = 0;
            MoneyAudit.Households worst = MoneyAudit.Households.NONE, firstBreach = null;
            final java.util.Map<String, Integer> fired = new java.util.LinkedHashMap<>();
            /** HL2 (REV-HL2): the months each seller took back its share of a bill nobody paid, the months a share went astray, and the first. */
            final java.util.Map<String, Integer> routed = new java.util.LinkedHashMap<>();
            int routeBreaches = 0;
            String firstRouteBreach = null;
            /** ...and the rent the landlords took back last month, which this month's strike names exempt (Sector.Statement.unpaidExempt). */
            double rentBooked = 0;
        }
        static HouseholdsRun lastRun = new HouseholdsRun();

        /**
         * The routes a bill nobody paid takes in the industrial city (routedMonth()): Real Estate, Retail, the city, the bank and the utility.
         * The sixth, the treasury's (a student instalment back on the loan), is met only where a graduate's take-home falls short of its
         * fixed bills, since the hole falls on the shopping first (REV-HL2 r2); this city meets none, and BankCheck 6b causes it.
         */
        static final java.util.List<String> ROUTES_IN_THE_CITY = java.util.List.of("Real Estate (rent, bays)", "Retail (shopping, fuel)",
                "the city (fees, fares, duty)", "the bank (fee; interest on the card)", "the utility (power)");

        /**
         * HL2 (REV-HL2, P2): the month's bills nobody paid as each seller took its share back (Game.routeUnpaid()), against the whole the
         * settlement found (HouseholdBalance.getUnpaidSales()). Read after the month: the sectors' shares are on their pending ledgers
         * from the settlement to the next strike, the city's was paid out of its cash at the settlement, and the bank, the treasury's
         * student loans and the utility booked the paid part. The card's interest and the student instalment a cell could not fund stay
         * owed (REV-HL2 r2): the bank booked the interest in full and lent the unpaid part on the cards, the treasury the instalments paid.
         * The bank's lending line also includes new and used cars financed after that settlement.
         * Each gap within a cent, or a part in a billion of the whole.
         */
        static void routedMonth(Game g, HouseholdsRun run) {
            HouseholdBalance hb = g.getHouseholdBalance();
            Bank bank = g.getBank();
            Sector.Ledger homes = g.getSectors().realEstate().pending(), shops = g.getSectors().retail().pending();
            double whole = hb.getUnpaidSales();
            double rent = hb.getUnpaid(HouseholdBalance.Unpaid.RENT), parking = hb.getUnpaid(HouseholdBalance.Unpaid.PARKING);
            double accountFee = hb.getUnpaid(HouseholdBalance.Unpaid.ACCOUNT_FEE), studentInterest = hb.getUnpaid(HouseholdBalance.Unpaid.STUDENT_INTEREST);
            double interestKept = hb.getCardInterestKept(), instalmentKept = hb.getInstalmentKept();
            double power = hb.getUnpaid(HouseholdBalance.Unpaid.POWER), city = g.getFeesUnpaidToCity();
            double taken = homes.unpaidSales + shops.unpaidSales + city + accountFee + studentInterest + power;
            double tolerance = Math.max(MoneyAudit.CENT, 1e-9 * Math.abs(whole));
            // The city's part of each row's unpaid fees, as the rows were billed: the clinic's, the schools', the fares and the duty in the fuel.
            HouseholdAccounts rows = g.getHouseholds();
            double fuelBill = g.getMotoring().getFuelBill();
            double duty = fuelBill > 0 ? Math.max(0, Math.min(1, g.getSectors().retail().getFuelDuty() / fuelBill)) : 0;
            double citys = 0;
            for (int r = 0; r < Household.ROWS; r++) {
                double unpaid = hb.getUnpaidRowFees(r), fees = g.getRowFeesSettled(r);
                if (!(unpaid > 0) || !(fees > 0)) continue;
                double part = rows.getRowHealthcare(r) + rows.getRowTuition(r) + rows.getRowFares(r) + rows.getRowFuel(r) * duty;
                citys += Math.max(0, Math.min(unpaid, unpaid * part / fees));
            }
            java.util.Map<String, Double> gaps = new java.util.LinkedHashMap<>();
            gaps.put("every cent of the whole went back to a seller", taken - whole);
            gaps.put("the landlords took back the rent and the bays", homes.unpaidSales - (rent + parking));
            gaps.put("...the rent exempt from the sales tax", homes.unpaidExempt - rent);
            gaps.put("the city gave back its own part of the row fees, row by row", city - citys);
            gaps.put("the budget wrote off what the city gave back", g.getEconomyManager().getNationalAccounts().getFeesUnpaid() - city);
            gaps.put("the bank booked the account fees paid", bank.getAccountFees() - Math.max(0, hb.totalAccountFees() - accountFee));
            gaps.put("the bank booked the cards' interest in full", bank.getInterestFromHouseholds() - bank.getHomeInterest() - hb.totalInterest());
            Motoring motoring = g.getMotoring();
            double carCredit = motoring.getHouseholdCarCredit() + motoring.getUsedCarCredit();
            gaps.put("...and advanced the cards' draws and the credit used to buy cars", bank.getLentToHouseholds() - (hb.totalBorrowed() + carCredit));
            gaps.put("the treasury booked the instalments paid", g.getStudentLoansRepaid() - hb.totalStudentRepaid());
            gaps.put("...and wrote off no instalment it was owed", g.getStudentLoansWrittenOff() - hb.getStudentDebtTakenAway());
            // ...and the rent the last settlement gave back, struck exempt at this month's strike (from the run's second month, its first read).
            if (run.months > 1) gaps.put("last month's rent nobody paid struck exempt", g.getSectors().realEstate().statement().unpaidExempt - run.rentBooked);
            for (var e : gaps.entrySet()) {
                if (Math.abs(e.getValue()) > tolerance) {
                    run.routeBreaches++;
                    if (run.firstRouteBreach == null) run.firstRouteBreach = String.format("m%d %s: off by %,.6f of %,.2f", g.getMonth(), e.getKey(), e.getValue(), whole);
                }
            }
            run.rentBooked = homes.unpaidExempt;
            if (rent + parking > MoneyAudit.CENT) run.routed.merge("Real Estate (rent, bays)", 1, Integer::sum);
            if (shops.unpaidSales > MoneyAudit.CENT) run.routed.merge("Retail (shopping, fuel)", 1, Integer::sum);
            if (city > MoneyAudit.CENT) run.routed.merge("the city (fees, fares, duty)", 1, Integer::sum);
            if (accountFee + interestKept > MoneyAudit.CENT) run.routed.merge("the bank (fee; interest on the card)", 1, Integer::sum);
            if (instalmentKept + studentInterest > MoneyAudit.CENT) run.routed.merge("the treasury (instalment in arrears)", 1, Integer::sum);
            if (power > MoneyAudit.CENT) run.routed.merge("the utility (power)", 1, Integer::sum);
        }

        /** The households' identity closes by the test the pools' does (LongPlaytest.audit()): a cent, or a part in ten million of what moved. */
        static boolean householdsClose(MoneyAudit.Households h) {
            return !(Math.abs(h.residual) > MoneyAudit.CENT && h.relative() > 1e-7);
        }

        /** The same test for a residual that is not the households' own: `residual` read against what the month moved, a cent or a part in ten million. */
        static boolean closes(double residual, MoneyAudit.Households h) {
            return !(Math.abs(residual) > MoneyAudit.CENT && Math.abs(residual) / Math.max(1, h.moved()) > 1e-7);
        }

        /**
         * HL1's old-metal fixtures, press by press: what a yard's pending ledger holds of the households' old metal at the press's end
         * (MoneyAudit.oldMetalInTransit(): in their savings, not yet out of the pools) and how the households' identity closed that month.
         * householdsHeld() carries "- oldMetalInTransit()", so without the carrier it would be higher by the amount in transit: at the close by
         * `now`, at the open by `previous`, the change in what they hold by (now - previous), and the residual, which is that change less what
         * the pools' lines name, by the same: the audit's residual plus (now - previous).
         */
        static final class OldMetalTransit {
            private final Game city;
            private double previous;
            int months = 0, heldMonths = 0, movedMonths = 0, breaches = 0;
            double worstResidual = 0;
            /** The press the amount in transit moved most in: by how much (signed) and the audit struck that month. */
            double movedMostBy = 0;
            MoneyAudit.Households movedMostIn = MoneyAudit.Households.NONE;

            /** Read once the yard is built and before the first press: the amount in transit then is the first press's opening figure. */
            OldMetalTransit(Game city) {
                this.city = city;
                this.previous = MoneyAudit.oldMetalInTransit(city.getSectors());
            }

            /** Read at the end of every press. */
            void pressed() {
                double now = MoneyAudit.oldMetalInTransit(city.getSectors());
                MoneyAudit.Households hh = city.getLastHouseholdsAudit();
                months++;
                if (now > MoneyAudit.CENT) heldMonths++;
                double by = now - previous;
                if (Math.abs(by) > MoneyAudit.CENT) movedMonths++;
                if (!householdsClose(hh)) breaches++;
                if (Math.abs(hh.residual) > Math.abs(worstResidual)) worstResidual = hh.residual;
                if (Math.abs(by) > Math.abs(movedMostBy)) { movedMostBy = by; movedMostIn = hh; }
                previous = now;
            }

            /** The residual of the press the amount moved most in, had the carrier not been counted. */
            double residualWithoutCarrier() {
                return movedMostIn.residual + movedMostBy;
            }
        }

        /** Runs `months` and returns the worst relative residual seen, printing the worst month. */
        static MoneyAudit.Result play(String label, Game g, int months, boolean verbose) {
            MoneyAudit.Result worst = MoneyAudit.Result.NONE;
            double worstRel = -1;
            worstDrift = 0;
            worstDriftPool = "";
            HouseholdsRun run = lastRun = new HouseholdsRun();
            for (int i = 0; i < months; i++) {
                final Game gg = g;
                quietly(() -> gg.simulateMonths(1));
                MoneyAudit.Result r = g.getLastMoneyAudit();
                MoneyAudit.Households hh = g.getLastHouseholdsAudit();
                run.months++;
                routedMonth(g, run);
                if (Math.abs(hh.residual) > Math.abs(run.worst.residual)) run.worst = hh;
                if (!householdsClose(hh)) {
                    run.breaches++;
                    if (run.firstBreach == null) run.firstBreach = hh;
                }
                double seizedNow = g.getHouseholdBalance().getSeizedAtBankruptcy();
                if (seizedNow > MoneyAudit.CENT) { run.seizedMonths++; run.seized += seizedNow; }
                // Fired: more than a cent, so the rounding of a sum of sums is not counted as a mechanic.
                for (String own : OWN_LINES) if (Math.abs(hh.figure(own)) > MoneyAudit.CENT) run.fired.merge(own, 1, Integer::sum);
                // HL2: ...and the months the sellers' credit notes for the sales nobody paid were struck, the pools' line.
                if (r.figure(UNPAID_LINE) > MoneyAudit.CENT) run.fired.merge(UNPAID_LINE, 1, Integer::sum);
                if (verbose) System.out.println("   " + r);
                if (r.relative() > worstRel) { worstRel = r.relative(); worst = r; }
                if (Math.abs(g.getPostAuditDrift()) > Math.abs(worstDrift)) {
                    worstDrift = g.getPostAuditDrift();
                    worstDriftPool = g.getPostAuditDriftPool();
                }
            }
            System.out.printf("   %s: worst month %s%n", label, worst);
            if (worst.relative() >= 1e-4) System.out.print(worst.detail);
            return worst;
        }

        /** HL1's fixture: a played city with care, schools, police, a bus network and three bank branches (the bank's charter is exempt from its operating cost) put up for the last month and held, and Contact Centres if `office`. */
        static Game upkeepCity(GameFiles files, boolean office) {
            Game c = new Game(files);
            quietly(() -> {
                c.run();
                c.setCashForTest(Founding.WEALTHY_CASH);
                c.getLandManager().setOwnedSqFt(c.getLandManager().getOwnedSqFt() + 400_000_000L);
                BuildingManager b = c.getBuildingManager();
                b.addStack(b.getTemplateByName("House"), 400, true);
                b.addStack(b.getTemplateByName("Low-Rise Apartments"), 4, true);
                b.addStack(b.getTemplateByName("Small Grocery Store"), 4, true);
                b.addStack(b.getTemplateByName("Coal Power Plant"), 1, true);
                b.addStack(b.getTemplateByName("Water Treatment Plant"), 1, true);
                b.addStack(b.getTemplateByName("Paved Road"), 10, true);
                b.addStack(b.getTemplateByName("Walk-in Clinic"), 2, true);
                b.addStack(b.getTemplateByName("Elementary School"), 1, true);
                b.addStack(b.getTemplateByName("Police Station"), 2, true);
                // The catalogue gives no road, line or terminal an upkeep, so the transit bill's upkeep part is nothing in any city until one has: the bus is given one.
                b.getTemplateByName("Bus Network").setUpkeep(b.getTemplateByName("Bus Network").getCashCost() * .001);
                b.addStack(b.getTemplateByName("Bus Network"), 3, true);
                if (office) b.addStack(b.getTemplateByName("Contact Centre"), 2, true);
                c.simulateMonths(6);
                // ...the branches last, and held: the branch rule closes a branch the fees do not cover (Bank.branchesToClose()), and a young city's do not.
                c.getBusinessInvestment().holdBranches();
                b.addStack(b.getTemplateByName("Commercial Bank"), 3, true);
            });
            return c;
        }

        /**
         * HL1's bond fixture: section 1's founding city rebuilt (the build list the first play() of this file starts from) and played 120 months,
         * the town whose sectors have issued bonds the households hold, and whose households' books close in every one of those months. (BondCheck's
         * town, tried first, issues bonds from its second year and left 0.01 to 0.5 of its households' money unnamed every month: the contributions
         * and premiums off its payslips, a press out of step, which section 16 causes on this city and householdsInTransit() now carries.)
         */
        static Game foundingCity(GameFiles files) {
            Game c = new Game(files);
            quietly(() -> {
                c.run();
                c.setCashForTest(Founding.WEALTHY_CASH);
                c.getLandManager().setOwnedSqFt(c.getLandManager().getOwnedSqFt() + 400_000_000L);
                c.buildStack(t(c, "House"), 400, false);
                c.buildStack(t(c, "Low-Rise Apartments"), 4, false);
                c.buildStack(t(c, "Small Grocery Store"), 4, false);
                c.buildStack(t(c, "Industrial Bakery"), 3, false);
                c.buildStack(t(c, "Construction Depot"), 3, false);
                c.buildStack(t(c, "Coal Power Plant"), 1, false);
                c.buildStack(t(c, "Water Treatment Plant"), 1, false);
                c.buildStack(t(c, "Paved Road"), 10, false);
                c.buildStack(t(c, "Walk-in Clinic"), 2, false);
                c.buildStack(t(c, "Elementary School"), 1, false);
                // This hand-built preparation has no automatic city builder.
                // Supply real wires as its private stock grows; every district's
                // native capital tariff, filled payroll and repairs still apply.
                for (int month = 0; month < 120; month++) {
                    SubstationCheck.peakWires(c);
                    c.simulateMonths(1);
                }
            });
            return c;
        }

        /** The five upkeeps the treasury paid and the bank's operating cost, each off the getter the audit reads (Game.buyUpkeep()). */
        static double upkeepBills(Game c) {
            return c.getHealthcare().getUpkeep() + c.getEducation().getUpkeep() + c.getEconomyManager().getResearchCosts()
                    + c.getCrime().getUpkeep() + c.getEconomyManager().getTransitUpkeep() + c.getBank().getOperatingCost();
        }

        static void run(String[] args) {
            Locale.setDefault(Locale.CANADA);
            boolean verbose = args.length > 0 && args[0].equals("-v");

            /* ==================== 1. a city that prospers ==================== */
            System.out.println("--- every sector trading, nothing leaks ---");

            Game g = new Game(GameFiles.scratch("moneycheck"));
            g.run();
            // FOUNDED WITHOUT THE FOUNDING'S SCHOOLS (EDU2, 2026-12-01). Section 13's UnsettledIncome is the month the first college's first intake is paid its
            // tuition grant with no student household yet counted, and a founded city has students, and so the household, from its first month since EDU2: 0 of 240
            // months on the bundle. The city with no school of its own is the one whose first intake is the new college's. The founded city's schools are the played run's.
            g.getBuildingManager().setFoundingSchools(FoundingSchools.NONE);
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            g.setCashForTest(Founding.WEALTHY_CASH);
            g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 400_000_000L);
            g.buildStack(t(g, "House"), 400, false);
            g.buildStack(t(g, "Low-Rise Apartments"), 4, false);
            g.buildStack(t(g, "Small Grocery Store"), 4, false);
            g.buildStack(t(g, "Industrial Bakery"), 3, false);
            g.buildStack(t(g, "Construction Depot"), 3, false);
            g.buildStack(t(g, "Coal Power Plant"), 1, false);
            g.buildStack(t(g, "Water Treatment Plant"), 1, false);
            g.buildStack(t(g, "Paved Road"), 10, false);
            g.buildStack(t(g, "Walk-in Clinic"), 2, false);
            g.buildStack(t(g, "Elementary School"), 1, false);

            MoneyAudit.Result worst = play("founding, 120 months", g, 120, verbose);
            assertTrue("a founding city conserves money to within 0.01% of what moved",
                    worst.relative() < 1e-4);

            // Heavy industry and mining need a deposit, which the player buys -
            // in dollars since 0.7.6, converting cash at the day's rate, so the
            // treasury is handed exactly that much local money first.
            LandMarket market = g.getLandManager().getMarket();
            for (LandParcel parcel : market.getListing()) {
                if (parcel.getIronTonnes() > 0) {
                    g.getGovernmentInvestor().spend(-parcel.localPrice(g.getForeignAccounts().getRate()));
                    g.buyLandParcel(parcel.getId());
                    break;
                }
            }
            g.getGovernmentInvestor().spend(-50_000_000 * PriceLevel.FACTOR);
            g.buildStack(g.getBuildingManager().getTemplate(Mining.IRON_MINE), 2, false);
            g.buildStack(g.getBuildingManager().getTemplate(HeavyIndustry.ARC_FURNACE), 1, false);
            g.buildStack(t(g, "Memorial Cemetery"), 1, false);
            g.buildStack(t(g, "Community College"), 1, false);
            /* =================================================================
               AND A BUS, WHICH IS THE WHOLE REASON THIS LINE EXISTS (2026-09-16).

               Transit had been in the game for as long as the modes had, and no
               harness in this suite had ever put a passenger on one - the playtest
               advisor answered every jam with tarmac, and every fixture that
               needed a road bought a road. So the fare, which the city collects
               and NOBODY WAS EVER DEBITED FOR, sat as money from nowhere through
               every run of the very harness that exists to catch money from
               nowhere. It was found the first time the advisor bought a Bus
               Network, and the residual was the fare to six decimals.

               This class's own header says it: "every money bug this codebase has
               had was a flow with one side". The twenty-ninth harness could not
               see this one because its city had no buses, which is the more
               general lesson - a mechanic no fixture exercises has no test,
               whatever the assertion count says.
               ================================================================= */
            g.buildStack(t(g, "Bus Network"), 3, false);
            /*
             * AND A GRANT ON TUITION, SO THE ROWS' OWN LINE HAS A CAUSE (RES3c, 2026-11-26). Since RES3 every cell with
             * a household in it settles its row's share (0894946a7), and HouseholdBalance's UnsettledIncome arises only
             * where a row is handed take-home with no household in it. Play has one: a TUITION_SHARE grant is struck on
             * the student body's tuition once education has enrolled the month's intake, after the census rebuilt the
             * families, so in the month of the new college's first intake the students' row is paid with no student
             * household yet counted (m137 here, the whole row's 0.48). Section 13's count of the own lines reads it.
             * Since TG1 (2026-12-02) the grant pays that pool nothing with no student counted (TaxPolicy.grantBill(), as
             * SURPLUS_SHARE's), and EducationCheck 13b causes the month. The grant stays, so this city's first intake is
             * still that month: section 13 reads the line not firing in it, where on 0.9.256 it fired there.
             */
            g.getEconomyManager().getTaxPolicy().setGrant(TaxPolicy.GrantBasis.TUITION_SHARE, INDUSTRIAL_TUITION_GRANT);

            worst = play("with mines, mills, a cemetery, a college and a bus, 240 months", g, 240, verbose);
            // ...the longest this file plays: the households' books over it are section 13's.
            HouseholdsRun industrialRun = lastRun;
            // TG1: the students the census counts at the end and the month's grant, so section 13 reads a city whose college took its intake under the grant.
            double industrialStudents = g.getFamilies().getSeekers(FamilyModel.Seeker.STUDENT), industrialGrant = g.getEconomyManager().getStudentGrants();
            assertTrue("an industrial city conserves money to within 0.01% of what moved",
                    worst.relative() < 1e-4);
            assertTrue("...and it really did carry passengers, so the fare was really charged",
                    g.getInfrastructureManager().getTransitRiders() > 0
                            && g.getEconomyManager().getTransitFares() > 0);
            /*
             * ...AND SINCE 0.7.49 THE TREASURY PAYS THE BUSES' BILL, and the
             * drivers buy their fuel abroad: the crews' wages were paid by
             * nobody, and a car cost nothing to run. The month's audit names
             * both legs and still closes - the drivers' fuel PetrolFunded and
             * PetrolImports since 0.7.76, what they burn being petrol.
             *
             * ...AND SINCE 0.7.83 (batch O6) THEY BUY IT AT THE PUMP: the grocers'
             * forecourts import it on their own books and sell it to the drivers,
             * so the legs are Retail's - its sales to the households and its
             * imports - and the households' own PetrolFunded and PetrolImports
             * read nothing. Until then the audit had to name those two.
             */
            MoneyAudit.Result busMonth = g.getLastMoneyAudit();
            assertTrue("the bus town's audit closes with the bill paid and the fuel abroad, bought at the pump",
                    busMonth.relative() < 1e-4 && g.getEconomyManager().getTransitBill() > 0 && g.getHouseholdFuel() > 0
                            && g.getSectors().retail().statement().bought.getOrDefault(Good.PETROL, new Sector.Split()).abroad > 0
                            && busMonth.detail.contains("- transit Bill")
                            && busMonth.detail.contains("+ Retail SalesToHouseholds")
                            && busMonth.detail.contains("- Retail Imports")
                            && !busMonth.detail.contains("+ households PetrolFunded")
                            && !busMonth.detail.contains("- households PetrolImports"));

            /* ==================================================================
               AND LAND PAID FOR OUT OF THE VAULT (0.7.6).

               The deposit above was bought the default way - cash converted at
               the day's rate - and the 240 months after it closed. The other way
               moves no local money at all: the vault's dollars go to the seller.
               THE FIXTURE CAUSES IT: the treasury buys the dollars into the vault
               first, so the vault can pay whatever the parcel costs, and the
               parcel is bought with the toggle on.
               ================================================================== */
            System.out.println("\n--- land bought out of the vault: nothing moves the audit cannot see ---");
            LandParcel plot = market.bestValue();
            double plotUsd = plot.getPriceUsd();
            g.getGovernmentInvestor().spend(-plot.localPrice(g.getForeignAccounts().getRate()) * 2);
            g.buyForeignCurrency(plot.localPrice(g.getForeignAccounts().getRate()) * 1.5);
            double cashBefore = g.getCash();
            double vaultBefore = g.getForeignAccounts().getReservesUsd();
            g.setLandPaidFromVault(true);
            boolean bought = g.buyLandParcel(plot.getId());
            g.setLandPaidFromVault(false);
            assertTrue("fixture: the vault paid for a parcel and the treasury's cash did not move",
                    bought && g.getCash() == cashBefore
                            && Math.abs(vaultBefore - g.getForeignAccounts().getReservesUsd() - plotUsd) < 1e-6);
            worst = play("after land out of the vault, 24 months", g, 24, verbose);
            assertTrue("a city that paid for land out of the vault conserves money",
                    worst.relative() < 1e-4);
            assertTrue("...and nothing moved a pool after any month's audit",
                    Math.abs(worstDrift) < MoneyAudit.CENT);

            /* ==================== 2. a city under stress ==================== */
            System.out.println("\n--- broke, banned, taxed and importing: still nothing leaks ---");

            Game s = new Game(GameFiles.scratch("moneycheck"));
            s.run();
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            s.setCashForTest(Founding.WEALTHY_CASH);
            s.getLandManager().setOwnedSqFt(s.getLandManager().getOwnedSqFt() + 100_000_000L);
            s.buildStack(t(s, "House"), 600, false);
            s.buildStack(t(s, "Convenience Store"), 6, false);
            s.buildStack(t(s, "Construction Depot"), 2, false);
            s.buildStack(t(s, "Coal Power Plant"), 1, false);
            // No food industry at all: the shops import every unit they sell.
            // Every tax dial up, so the sectors are taxed on everything they do.
            TaxPolicy policy = s.getEconomyManager().getTaxPolicy();
            policy.setIncomeTaxRate(.35);
            for (String sector : Sectors.KEYS) {
                policy.setProfitOffset(sector, .25);
                policy.setSalesOffset(sector, .10);
            }
            // Take the treasury to the edge so the central bank's advances are
            // drawn and repaid inside the window (emergency notes, before 0.7.0).
            s.setCashForTest(20_000 * PriceLevel.FACTOR);   // today's figure, priced at the founding's level (EP1)

            worst = play("a stressed city, 180 months", s, 180, verbose);
            assertTrue("a stressed city conserves money to within 0.01% of what moved",
                    worst.relative() < 1e-4);

            /*
             * Bankrupt retail by hand and let the restructure and its ban run.
             *
             * SINCE 0.7.8 THE WHOLE-SECTOR RESTRUCTURE IS THE BACKSTOP'S ALONE, a
             * sector with nothing left, so the fixture takes retail there: a
             * loan, and unpaid bills past everything else it owns, which the
             * restructure forgives - money in from outside the city, the case
             * the audit has to see. It used to hand retail the loan's cash and
             * set its assets to -1, which never stuck (the month's check reads
             * the assets off the balance sheet again before it judges); what
             * restructured it was its debt passing 1.5 times its assets later,
             * the second way in, which is a slice a month now - BankCheck (14)
             * audits those.
             */
            BusinessDebtManager credit = s.getEconomyManager().getBusinessDebtManager();
            // ...retail free to go under (EP1): in the draws of 1900 the stressed city's retail had been restructured four times and was inside its ban when
            // the fixture came to it, and a sector inside its ban "is in the episode it started: nothing new is written off or counted"
            // (BusinessDebtManager.restructure()), so the default the fixture causes was no new episode and retail stayed at its four for sixty months. The
            // credit record is put back as it stood with retail's ban out (restoreCreditRecord()), and the default below is a new episode.
            java.util.Map<String, Integer> bans = credit.getBlockedMonthsAll();
            bans.put(Sectors.RETAIL, 0);
            credit.restoreCreditRecord(credit.getRestructureCounts(), bans);
            credit.issueLoan(Sectors.RETAIL, 5_000_000 * PriceLevel.FACTOR, s.getMonth());   // today's figures, priced at the founding's level (EP1)
            double retailOwnsBesidesItsTill = credit.getAssets(Sectors.RETAIL) - credit.getCash(Sectors.RETAIL);
            s.getEconomyManager().setSectorCash(Sectors.RETAIL, -Math.max(0, retailOwnsBesidesItsTill) - 100_000 * PriceLevel.FACTOR);
            int wholeBefore = credit.getRestructureCount(Sectors.RETAIL);

            worst = play("through a restructure, 60 months", s, 60, verbose);
            assertTrue("fixture: retail went under whole, and was restructured",
                    credit.getRestructureCount(Sectors.RETAIL) > wholeBefore);
            assertTrue("a restructure moves no cash the audit cannot see",
                    worst.relative() < 1e-4);

            /* ==================================================================
               AND NOTHING MOVES AFTER THE AUDIT HAS STRUCK.

               The residual every check above asserts on reconciles WITHIN a month.
               It is blind, by construction, to money that moves after the strike:
               such money is missing from the flows and already in the pools by the
               next month's opening read, the two errors cancel exactly, and the
               residual stays at $0.00. Hot money lived in that gap for the whole
               life of the mechanic and 4,002 audited months never said a word.

               THE FIXTURE HAS TO CAUSE THE FLOW. A city whose rates sit under the
               world's attracts no hot money at all - the playtest's does, and its
               stock is zero for 4,002 months - so asserting this on an ordinary
               city proves nothing whatever. The policy rate goes to the maximum
               here, which puts the city well over the world's 2% and makes the
               carry money actually turn up. Without that line this check passes
               against the very bug it exists for; it was tried.
               ================================================================== */
            System.out.println("\n--- a city paying over the world: the money that arrives is audited ---");
            Game hot = new Game(GameFiles.scratch("moneycheck"));
            quietly(hot::run);
            // THE TREASURY THIS FIXTURE WAS WRITTEN AGAINST (0.7.10): its build list
            // is bought out of cash, and a city founds on D$100M since 0.7.10, not the
            // D$2.5B it assumed - so it is given that, the Wealthy preset's, explicitly.
            hot.setCashForTest(Founding.WEALTHY_CASH);
            hot.getLandManager().setOwnedSqFt(hot.getLandManager().getOwnedSqFt() + 400_000_000L);
            hot.buildStack(t(hot, "House"), 400, false);
            hot.buildStack(t(hot, "Small Grocery Store"), 4, false);
            hot.buildStack(t(hot, "Industrial Bakery"), 3, false);
            hot.buildStack(t(hot, "Coal Power Plant"), 1, false);
            hot.buildStack(t(hot, "Water Treatment Plant"), 1, false);
            hot.buildStack(t(hot, "Paved Road"), 10, false);
            hot.getDebtManager().setPolicyRate(DebtManager.MAX_POLICY_RATE);
            worst = play("paying the maximum for fifteen years", hot, 180, verbose);
            CapitalFlows flows = hot.getCapitalFlows();
            System.out.printf("   hot money: $%,.0fk here, $%,.0fk arrived and $%,.0fk left over the run,"
                    + " on a %.2f-point spread%n",
                    flows.getStock() * 1000, flows.getLifetimeArrived() * 1000,
                    flows.getLifetimeDeparted() * 1000, flows.getSpread() * 100);
            assertTrue("fixture: the rate actually brought money in",
                    flows.getLifetimeArrived() > 0);
            assertTrue("...and the audit saw it cross the border",
                    worst.financialIn > 0 || worst.financialOut > 0
                            || hot.getLastMoneyAudit().financialIn > 0);
            assertTrue("a city conserves money with hot money flowing", worst.relative() < 1e-4);
            System.out.printf("   worst drift after a strike: $%,.2f%s%n", worstDrift,
                    worstDriftPool.isEmpty() ? "" : " (" + worstDriftPool + ")");
            assertTrue("...and nothing moved after the audit struck", Math.abs(worstDrift) < MoneyAudit.CENT);

            /* ==================================================================
               4. AND A WORKS THAT MAKES ITS OWN POWER AND BUYS ITS CONSUMABLES
                  ABROAD (0.7.112, batch I2; docs/studies/spec-materials.md 2.5, 2.8).

               Two flows the materials chains bring, neither of which any building
               has yet - so THE FIXTURE CAUSES BOTH: the bakeries are handed power
               of their own (the Industrial Bakery three times its draw, so it
               sells the grid twice that; the Bakery half, so it buys the other
               half) and consumables, before the city founds. The power is the
               treasury's pool paying the bakers', so the audit notes it, each
               side off its own book, and the identity sees a mismatch as a
               residual; the consumables are an import, inside "- Industry
               Imports", and cross the border in TRADE.
               ================================================================== */
            System.out.println("\n--- a works making its own power and buying consumables abroad: still nothing leaks ---");
            Game works = new Game(GameFiles.scratch("moneycheck"));
            quietly(works::run);
            BuildingsTemplate big = t(works, "Industrial Bakery"), small = t(works, "Bakery");
            big.setGen(3.0 * big.getElectricityConsumption());
            small.setGen(.5 * small.getElectricityConsumption());
            big.setConsumables(.001 * big.getCashCost());
            works.setCashForTest(Founding.WEALTHY_CASH);
            works.getLandManager().setOwnedSqFt(works.getLandManager().getOwnedSqFt() + 400_000_000L);
            // THE FIXTURE CAUSES IT (PW1): the merit order pays the works what their kWh clear at, and the founding grid (10,000 kW, free)
            // clears a town of 400 homes at nothing. The homes draw 50 kW each, so the town outruns the grid and the coal plant is the margin.
            t(works, "House").setElectricityConsumption(50);
            // ...standing from the first month (no builders in this town to put them up).
            quietly(() -> {
                works.buildStack(t(works, "House"), 400, true);
                works.buildStack(t(works, "Small Grocery Store"), 4, true);
                works.buildStack(big, 3, true);
                works.buildStack(small, 2, true);
                works.buildStack(t(works, "Coal Power Plant"), 1, true);
                works.buildStack(t(works, "Water Treatment Plant"), 1, true);
                works.buildStack(t(works, "Paved Road"), 10, true);
            });
            // RT2: month 8 still has both kinds; the last power-making bakery retires at month 9, so month 36 caused neither flow.
            worst = play("a city whose bakeries make power and buy consumables, 8 months", works, 8, verbose);
            Sector industry = works.getSectors().byKey(Sectors.INDUSTRY);
            MoneyAudit.Result last = works.getLastMoneyAudit();
            double sold = industry.statement().powerSold;
            Double consumables = industry.statement().otherInputs.get(Sector.CONSUMABLES);
            System.out.printf("   the bakers sold the grid $%,.2fk of power and bought $%,.2fk of consumables abroad last month%n",
                    sold, consumables == null ? 0 : consumables);
            assertTrue("fixture: the bakers sold the grid power and the utility paid them the same, each off its own book",
                    sold > 0 && works.getServicesManager().getUtilitiesHandler().getPowerBought() == works.getEconomyManager().getSectorPowerSold()
                            && works.getEconomyManager().getSectorPowerSold() == sold);
            assertTrue("...and bought consumables abroad, inside their imports", consumables != null && consumables > 0
                    && industry.statement().imports >= consumables);
            assertTrue("a city whose works make power and buy consumables conserves money to within 0.01% of what moved",
                    worst.relative() < 1e-4);
            assertTrue("...and its audit names both: the power as a pair noted beside the utility's bills, the consumables in Industry's"
                    + " imports, in TRADE", last.detail.contains("chk + sectors PowerSold") && last.detail.contains("chk - utilities PowerBought")
                    && last.detail.contains("- Industry Imports") && consumables != null && last.tradeOut >= consumables);

            /* ==================================================================
               OLD STEEL (0.7.123, batch I4; OldMetal): a Scrap Yard buys the
               city's old steel at 70% of scrap's export price from whoever threw
               it out - the households for their cars, paid into their savings as
               the yard buys and out of the yard's cash at its strike, which
               leaves the pools ("- sectors OldMetalToHouseholds"); and a sector
               for its offcuts or its demolitions, a pool paying a pool in the
               strike's window, noted beside it. THE FIXTURE CAUSES IT: the town's
               own cars and offcuts are too few to run a yard, so its pool is
               handed old steel from the households and the fabricators each
               month, more than the yard takes, and the rest goes to landfill.
               ================================================================== */
            System.out.println("\n--- a Scrap Yard buying the city's old steel from the households and a sector: still nothing leaks ---");
            Game yards = new Game(GameFiles.scratch("moneycheck-oldsteel"));
            quietly(yards::run);
            // WN3: Heavy Industry (Iron & Steel) is held out of the planner's retiring as well as its building (Game: a held sector is skipped by both), so
            // the yard the fixture stands is still standing when the audit is read. On the world's band scrap's export price is 0.13 a
            // tonne (0.30 on the literals), the yard buys old steel at 70% of it and sells the scrap at it, and "a Scrap Yard would lose
            // $100k a month": the sector retires it in month 9 after eight months at a loss, the pool goes to landfill from month 10 and
            // the last month's audit has no old steel to name. The fixture is about the money audit's naming of what the yard buys, not
            // whether a yard pays at that price, and an assertion whose subject a planner decides is an assertion about the planner.
            yards.getBusinessInvestment().holdSector(Sectors.HEAVY_INDUSTRY);
            yards.setCashForTest(Founding.WEALTHY_CASH);
            yards.getLandManager().setOwnedSqFt(yards.getLandManager().getOwnedSqFt() + 400_000_000L);
            quietly(() -> {
                yards.buildStack(t(yards, "House"), 400, true);
                yards.buildStack(t(yards, "Small Grocery Store"), 4, true);
                yards.buildStack(t(yards, "Coal Power Plant"), 1, true);
                yards.buildStack(t(yards, "Water Treatment Plant"), 1, true);
                yards.buildStack(t(yards, "Paved Road"), 10, true);
                yards.buildStack(yards.getBuildingManager().getTemplate(ham.citybuildersim.sectors.HeavyIndustry.SCRAP_YARD), 1, true);
            });
            MoneyAudit.Result worstYard = MoneyAudit.Result.NONE;
            double householdsDeclared = 0, sectorsSold = 0, yardBought = 0;
            OldMetalTransit steelTransit = new OldMetalTransit(yards);
            for (int m = 0; m < 24; m++) {
                yards.getOldMetal().carsScrapped(6_000 / OldMetal.STEEL_A_CAR / OldMetal.RECOVERY);
                yards.getOldMetal().fabricated(Sectors.MANUFACTURING, 6_000 / OldMetal.OFFCUTS_A_TONNE_FABRICATED / OldMetal.RECOVERY);
                quietly(() -> yards.simulateMonths(1));
                steelTransit.pressed();
                MoneyAudit.Result r = yards.getLastMoneyAudit();
                if (r.relative() > worstYard.relative()) worstYard = r;
                householdsDeclared += MoneyAudit.oldMetalBoughtOfHouseholds(yards.getSectors());
                for (Sector x : yards.getSectors().all()) {
                    sectorsSold += x.statement().otherParts.getOrDefault(OldMetal.SOLD, 0.0);
                    yardBought += x.statement().otherInputs.getOrDefault(OldMetal.LINE, 0.0);
                }
            }
            System.out.printf("   over 24 months the yard bought $%,.1fk of old steel: $%,.1fk of the households', $%,.1fk of the sectors'%n",
                    yardBought, householdsDeclared, sectorsSold);
            assertTrue("fixture: the yard bought old steel from the households and from a sector",
                    householdsDeclared > 0 && sectorsSold > 0);
            assertTrue("a city whose Scrap Yard buys its old steel conserves money to within 0.01% of what moved, every month",
                    worstYard.relative() < 1e-4);
            assertTrue("...what the yard bought is the households' part and the sectors' together, to the cent: the households' declared as it"
                            + " leaves the pools, the sectors' a pool paying a pool",
                    Math.abs(yardBought - householdsDeclared - sectorsSold) < .01);
            MoneyAudit.Result lastYard = yards.getLastMoneyAudit();
            assertTrue("...and its audit names them: \"- sectors OldMetalToHouseholds\" declared, and the three noted beside it",
                    lastYard.detail.contains("- sectors OldMetalToHouseholds") && lastYard.detail.contains("chk + households OldMetalSold")
                            && lastYard.detail.contains("chk + sectors OldMetalSold") && lastYard.detail.contains("chk - sectors OldMetalBought"));
            // HL1 (2026-11-11; the ensemble found it): the yard pays the households' savings at once and its books strike the purchase a press
            // later, so in a press the savings rise by this month's and the line "- sectors OldMetalToHouseholds" says last month's. The
            // households' held figure takes the amount still on the yard's pending ledger OFF (MoneyAudit.householdsInTransit()).
            System.out.printf("   the households' old steel in transit at a press's end in %d of %d months, moved by more than a cent between"
                            + " two presses in %d; the worst household residual %,.6f (%d months open); the month it moved most (m%d, by %,.4f):"
                            + " %,.6f without the carrier%n",
                    steelTransit.heldMonths, steelTransit.months, steelTransit.movedMonths, steelTransit.worstResidual, steelTransit.breaches,
                    steelTransit.movedMostIn.month, steelTransit.movedMostBy, steelTransit.residualWithoutCarrier());
            assertTrue("fixture: the yard held the households' old steel in transit at a press's end, and the amount moved between two presses",
                    steelTransit.heldMonths >= 1 && steelTransit.movedMonths >= 1);
            assertTrue("the households' books close in every one of the yard's months (worst residual "
                            + String.format("%.6f", steelTransit.worstResidual) + ")", steelTransit.breaches == 0);
            assertTrue("...and the carrier is what closes them: without the old steel in transit, the month it moved most does not close",
                    !closes(steelTransit.residualWithoutCarrier(), steelTransit.movedMostIn));

            /* ==================================================================
               OLD COPPER (0.7.133, batch I8; OldMetal.copper(), the spec's 2.9):
               a Scrap Copper Refinery buys the city's old copper the same way, at
               70% of COPPER_SCRAP's export price - the households' from their
               cars into their savings, out of the pools as the old steel's is,
               and a sector's for its demolitions, a pool paying a pool - and bids
               on the scrap market for the rest. THE FIXTURE CAUSES IT: the town's
               own cars hold too little copper to feed a refinery, so its pool is
               handed old copper from the households and a sector each month,
               more than the refinery takes.
               ================================================================== */
            System.out.println("\n--- a Scrap Copper Refinery buying the city's old copper from the households and a sector: still nothing leaks ---");
            Game refiners = new Game(GameFiles.scratch("moneycheck-oldcopper"));
            quietly(refiners::run);
            refiners.setCashForTest(Founding.WEALTHY_CASH);
            refiners.getLandManager().setOwnedSqFt(refiners.getLandManager().getOwnedSqFt() + 400_000_000L);
            quietly(() -> {
                refiners.buildStack(t(refiners, "House"), 400, true);
                refiners.buildStack(t(refiners, "Small Grocery Store"), 4, true);
                refiners.buildStack(t(refiners, "Coal Power Plant"), 1, true);
                refiners.buildStack(t(refiners, "Water Treatment Plant"), 1, true);
                refiners.buildStack(t(refiners, "Paved Road"), 10, true);
                refiners.buildStack(refiners.getBuildingManager().getTemplate(ham.citybuildersim.sectors.CopperRefining.SCRAP_REFINERY), 1, true);
            });
            MoneyAudit.Result worstCopper = MoneyAudit.Result.NONE;
            double copperHouseholds = 0, copperSectors = 0, copperBought = 0;
            OldMetalTransit copperTransit = new OldMetalTransit(refiners);
            for (int m = 0; m < 24; m++) {
                refiners.getOldMetal().carsScrapped(3_000 / OldMetal.COPPER_A_CAR / OldMetal.RECOVERY);
                refiners.getOldMetal().copper().arise(OldMetal.Source.DEMOLITIONS, Sectors.MANUFACTURING, 3_000 / OldMetal.RECOVERY);
                quietly(() -> refiners.simulateMonths(1));
                copperTransit.pressed();
                MoneyAudit.Result r = refiners.getLastMoneyAudit();
                if (r.relative() > worstCopper.relative()) worstCopper = r;
                copperHouseholds += MoneyAudit.oldMetalBoughtOfHouseholds(refiners.getSectors());
                for (Sector x : refiners.getSectors().all()) {
                    copperSectors += x.statement().otherParts.getOrDefault(OldMetal.SOLD, 0.0);
                    copperBought += x.statement().otherInputs.getOrDefault(OldMetal.LINE, 0.0);
                }
            }
            System.out.printf("   over 24 months the refinery bought $%,.1fk of old copper: $%,.1fk of the households', $%,.1fk of the sectors'%n",
                    copperBought, copperHouseholds, copperSectors);
            assertTrue("fixture: the refinery bought old copper from the households and from a sector",
                    copperHouseholds > 0 && copperSectors > 0 && refiners.getOldMetal().copper().lastBought() > 0);
            assertTrue("a city whose Scrap Copper Refinery buys its old copper conserves money to within 0.01% of what moved, every month",
                    worstCopper.relative() < 1e-4);
            assertTrue("...what it bought is the households' part and the sectors' together, to the cent: the households' declared as it"
                            + " leaves the pools (\"- sectors OldMetalToHouseholds\"), the sectors' a pool paying a pool",
                    Math.abs(copperBought - copperHouseholds - copperSectors) < .01
                            && refiners.getLastMoneyAudit().detail.contains("- sectors OldMetalToHouseholds"));
            // HL1: the same carrier, the refinery's pending ledger (see the old steel above).
            System.out.printf("   the households' old copper in transit at a press's end in %d of %d months, moved by more than a cent between"
                            + " two presses in %d; the worst household residual %,.6f (%d months open); the month it moved most (m%d, by %,.4f):"
                            + " %,.6f without the carrier%n",
                    copperTransit.heldMonths, copperTransit.months, copperTransit.movedMonths, copperTransit.worstResidual, copperTransit.breaches,
                    copperTransit.movedMostIn.month, copperTransit.movedMostBy, copperTransit.residualWithoutCarrier());
            assertTrue("fixture: the refinery held the households' old copper in transit at a press's end, and the amount moved between two presses",
                    copperTransit.heldMonths >= 1 && copperTransit.movedMonths >= 1);
            assertTrue("the households' books close in every one of the refinery's months (worst residual "
                            + String.format("%.6f", copperTransit.worstResidual) + ")", copperTransit.breaches == 0);
            assertTrue("...and the carrier is what closes them: without the old copper in transit, the month it moved most does not close",
                    !closes(copperTransit.residualWithoutCarrier(), copperTransit.movedMostIn));

            /* ==================================================================
               THE CITY'S PAPER ON ITS BOOKS (CD3, spec-city-debt.md section 5;
               TreasuryCheck 9 asserts the books themselves).

               Since CD3 the city carries each piece of its paper at amortised
               cost: its interest is the effective interest, the coupon in cash
               and the discount wearing off, and a buyback gains the carrying
               value less the price. The discount wearing off is an ACCOUNTING
               figure - no pool pays it and no pool receives it - so the audit,
               which counts cash, must not see it, and neither must the cash
               coupons fall short of it. The proof is two facts together:

                 - every month's audit closes, with paper sold under and over par,
                   reopened, and bought back: no double count and no leak, the
                   amortisation having moved no pool the audit could miss;
                 - and the books' interest less the books' amortisation is the
                   coupons the month paid in cash, holder by holder: the
                   households', the businesses', the world's, the central bank's
                   and the bank's share - the one the cash pays the month after
                   and the economy accrues (EconomyManager.getInterestAccrued()).
                   The cash part of the books is the cash, to the cent.

               THE FIXTURE CAUSES EACH CASE. A bill and an amortizing bond are
               sold under par; a ten-year line is opened with the dial high and
               reopened with it low, so the coupon the line prints is over the
               day's yield and the reopening sells over par; and a month on the
               amortizing bond is bought back, at a gain or a loss against its
               carrying value.
               ================================================================== */
            System.out.println("\n--- the city's paper on its books: the amortisation is no money, and the audit closes ---");
            Game paperCity = new Game(GameFiles.scratch("moneycheck-paper"));
            quietly(paperCity::run);
            paperCity.setCashForTest(Founding.WEALTHY_CASH);
            paperCity.getLandManager().setOwnedSqFt(paperCity.getLandManager().getOwnedSqFt() + 400_000_000L);
            quietly(() -> {
                paperCity.buildStack(t(paperCity, "House"), 400, true);
                paperCity.buildStack(t(paperCity, "Small Grocery Store"), 4, true);
                paperCity.buildStack(t(paperCity, "Coal Power Plant"), 1, true);
                paperCity.buildStack(t(paperCity, "Water Treatment Plant"), 1, true);
                paperCity.buildStack(t(paperCity, "Paved Road"), 10, true);
            });
            DebtManager ledger = paperCity.getDebtManager();
            NationalAccounts paperBooks = paperCity.getEconomyManager().getNationalAccounts();
            // Paper sold under par: a bill, an amortizing bond, and a ten-year line at a high dial.
            ledger.setPolicyRate(.06);
            quietly(() -> {
                paperCity.handleTBillLogic(20_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR);
                paperCity.handleMediumBondLogic(30_000 * PriceLevel.FACTOR, 10, 1000 * PriceLevel.FACTOR);
                paperCity.handleLongBondLogic(50_000 * PriceLevel.FACTOR, 10, 1000 * PriceLevel.FACTOR);
            });
            Debt line = ledger.benchmarkLine(10);
            Debt serial = null;
            for (Debt d : ledger.getDebt()) if (d instanceof MediumTermBond) serial = d;
            boolean allUnderPar = ledger.getDebt().size() == 3 && line != null && serial != null;
            for (Debt d : ledger.getDebt()) allUnderPar &= d.getCarryingValue() < d.getOustandingPrincipal();
            assertTrue("fixture: a bill, an amortizing bond and a ten-year line, each sold under par", allUnderPar);
            final Debt serialBond = serial;

            MoneyAudit.Result worstPaper = MoneyAudit.Result.NONE;
            double worstPaperDrift = 0, worstCouponGap = 0, worstCashGap = 0;
            double sumAmortised = 0, boughtBackFor = 0, gainQuoted = 0, gainBooked = 0;
            boolean reopenedOverPar = false, sawPremiumMonth = false, sawDiscountMonth = false, boughtBack = false;
            int amortisingMonths = 0;
            for (int month = 0; month < 36; month++) {
                if (month == 3) {
                    // The dial down: the line's coupon is over the day's yield, and a reopening sells over par.
                    ledger.setPolicyRate(.01);
                    double carryBefore = line.carryingInCurrency(), faceBefore = line.faceInCurrency();
                    int pieces = ledger.getDebt().size();
                    quietly(() -> paperCity.handleLongBondLogic(20_000 * PriceLevel.FACTOR, 10, 1000 * PriceLevel.FACTOR));
                    reopenedOverPar = ledger.getDebt().size() == pieces && ledger.benchmarkLine(10) == line
                            && line.carryingInCurrency() - carryBefore > line.faceInCurrency() - faceBefore + 1;
                }
                if (month == 8) quietly(() -> paperCity.handleTBillLogic(10_000 * PriceLevel.FACTOR, 6, 1000 * PriceLevel.FACTOR));
                if (month == 14 && ledger.getDebt().contains(serialBond)) {
                    gainQuoted = paperCity.repurchaseGain(serialBond);
                    boughtBackFor = paperCity.repurchaseDebt(serialBond);
                    boughtBack = boughtBackFor > 0;
                }
                final Game stepped = paperCity;
                quietly(() -> stepped.simulateMonths(1));
                MoneyAudit.Result r = paperCity.getLastMoneyAudit();
                if (r.relative() > worstPaper.relative()) worstPaper = r;
                worstPaperDrift = Math.max(worstPaperDrift, Math.abs(paperCity.getPostAuditDrift()));
                // The books' interest less the books' amortisation, against the coupons the month paid in cash, holder by holder.
                double booked = ledger.getInterestBooked() - ledger.getAmortisedBooked();
                double paidInCash = paperCity.getCouponsToHouseholds() + paperCity.getCouponsToFirms() + paperCity.getCouponsToWorld()
                        + paperCity.getCentralBank().getPaperCoupons() + paperCity.getEconomyManager().getInterestAccrued()
                        + paperCity.getForeignInterestPaidThisMonth();
                worstCouponGap = Math.max(worstCouponGap, Math.abs(booked - paidInCash));
                worstCashGap = Math.max(worstCashGap, Math.abs(paperBooks.getInterestPaidInCash() - paidInCash));
                sumAmortised += ledger.getAmortisedBooked();
                if (Math.abs(ledger.getAmortisedBooked()) > 0) amortisingMonths++;
                for (Debt d : ledger.getDebt()) {
                    if (d.getLastAmortised() < 0) sawPremiumMonth = true;
                    if (d.getLastAmortised() > 0) sawDiscountMonth = true;
                }
                if (month == 14 && boughtBack) gainBooked = paperBooks.getRetiredGain();
            }
            System.out.printf("   36 months: worst audit %s; %,.2fk of discount amortised; the buyback paid %,.2fk for a quoted gain of %,.2fk%n",
                    worstPaper, sumAmortised, boughtBackFor, gainQuoted);
            assertTrue("fixture: the ten-year line was reopened over par, as one piece, and raised more than the face it added", reopenedOverPar);
            assertTrue("fixture: the books amortised something in most months, a discount wearing off in some pieces and a premium below nothing in another",
                    amortisingMonths >= 30 && sawDiscountMonth && sawPremiumMonth);
            assertTrue("fixture: the amortizing bond was bought back between two presses, at a gain or loss against its carrying value",
                    boughtBack && Math.abs(gainQuoted) > 1);
            assertTrue("the buyback's gain reached the month's books as the gain on debt retired, the carrying value less the price: a loss here, the line having been sold dear",
                    Math.abs(gainBooked - gainQuoted) < 1e-6 && gainQuoted < 0);
            assertTrue("a city whose paper is sold under and over par, reopened and bought back conserves money to within 0.01% of what moved, every month",
                    worstPaper.relative() < 1e-4);
            assertTrue("...and nothing moved a pool after any month's audit struck", worstPaperDrift < MoneyAudit.CENT);
            assertTrue("the books' interest less the amortisation is the coupons the month paid in cash, holder by holder, every month: the amortisation moved no pool",
                    worstCouponGap < MoneyAudit.tolerance(1e-6, paperCity.getCash()));
            assertTrue("...and it is the cash coupons the budget calls its cash interest", worstCashGap < MoneyAudit.tolerance(1e-6, paperCity.getCash()));

            /* ==================== 12. the services' upkeep is bought of Business Services ==================== */
            System.out.println("--- the services' upkeep is bought of Business Services (HL1) ---");
            /*
             * HL1 (2026-11-11): the care, schools, research, safety and transit upkeep and the bank's operating cost left the pools and reached
             * nobody. They are Business Services' other revenue now, booked the moment the buyer pays (Sector.bookUpkeepSold()), struck and banked
             * at its next strike, with the share a sector of its kind imports (BusinessServices.UPKEEP_IMPORTED) booked as an imported service.
             * Between the press that pays and the press that strikes the money is in transit in the seller's pool (MoneyAudit.pools()).
             */
            GameFiles upkeepFiles = GameFiles.scratch("moneycheck-upkeep");
            Game up = upkeepCity(upkeepFiles, true);
            ham.citybuildersim.sectors.BusinessServices office = up.getSectors().businessServices();
            quietly(() -> up.simulateMonths(1));
            MoneyAudit.Result paidMonth = up.getLastMoneyAudit();
            MoneyAudit.Households paidHouseholds = up.getLastHouseholdsAudit();
            double bills = upkeepBills(up);
            // ...the bank's part of them, read in the month it is paid, for the next press to be read against (it has its own input line since the review's finding, HL1 2026-11-11).
            double bankPaid = up.getBank().getOperatingCost();
            System.out.printf("   month paid: seats %.0f; care %.2f, schools %.2f, research %.2f, safety %.2f, transit %.2f of %.2f, bank %.2f; sold %.2f%n",
                    office.getSeats(), up.getHealthcare().getUpkeep(), up.getEducation().getUpkeep(), up.getEconomyManager().getResearchCosts(),
                    up.getCrime().getUpkeep(), up.getEconomyManager().getTransitUpkeep(), up.getEconomyManager().getTransitBill(),
                    up.getBank().getOperatingCost(), office.pending().upkeepSold);
            assertTrue("fixture: a played city with a clinic, a school, a police station, a bus network, three bank branches and an office (seats > 0) paid upkeep on every line but the laboratories' (none stand: DiscoveryCheck's)",
                    office.getSeats() > 0 && up.getHealthcare().getUpkeep() > 0 && up.getCrime().getUpkeep() > 0
                            && up.getEconomyManager().getTransitUpkeep() > 0 && up.getBank().getOperatingCost() > 0 && up.getEducation().getUpkeep() > 0);
            assertTrue("the press the bills are paid, Business Services holds them in transit: its pending upkeepSold is the five upkeeps and the bank's operating cost",
                    bills > 0 && Math.abs(office.pending().upkeepSold - bills) <= MoneyAudit.CENT);
            assertTrue("...and that month's audit closes, with no DOMESTIC care, schools, safety, bank or transit-bill line, each noted as a \"chk\" line instead",
                    paidMonth.relative() < 1e-4 && paidMonth.figure("- care Upkeep") == 0 && paidMonth.figure("- schools Upkeep") == 0
                            && paidMonth.figure("- safety Upkeep") == 0 && paidMonth.figure("- bank Operating") == 0 && paidMonth.figure("- transit Bill") == 0
                            && Math.abs(paidMonth.figure("chk - care Upkeep") - up.getHealthcare().getUpkeep()) <= MoneyAudit.CENT
                            && Math.abs(paidMonth.figure("chk - safety Upkeep") - up.getCrime().getUpkeep()) <= MoneyAudit.CENT
                            && Math.abs(paidMonth.figure("chk - bank Operating") - up.getBank().getOperatingCost()) <= MoneyAudit.CENT
                            && Math.abs(paidMonth.figure("chk - transit Bill") - up.getEconomyManager().getTransitBill()) <= MoneyAudit.CENT
                            && Math.abs(paidMonth.figure("- transit Wages") - up.getEconomyManager().getTransitWages()) <= MoneyAudit.CENT
                            && up.getEconomyManager().getTransitWages() > 0);
            // ...and the households' books close in the month the bank's operating cost is paid: a line no measured city had exercised.
            System.out.printf("   month paid: households %s%n", paidHouseholds);
            assertTrue("...and that month's households' books close too, the bank's operating cost in it (a cent, or a part in ten million of what moved)",
                    householdsClose(paidHouseholds));
            // Saved between the two presses, reloaded below: the money in transit is in the file.
            quietly(() -> up.saveGame(10));
            quietly(() -> up.simulateMonths(1));
            MoneyAudit.Result struckMonth = up.getLastMoneyAudit();
            Sector.Statement officeBooks = office.statement();
            Double upkeepPart = officeBooks.otherParts.get(Sector.UPKEEP_SOLD);
            Double upkeepSupplies = officeBooks.otherInputs.get(ham.citybuildersim.sectors.BusinessServices.UPKEEP_SUPPLIES);
            Double bankSupplies = officeBooks.otherInputs.get(ham.citybuildersim.sectors.BusinessServices.BANK_UPKEEP_SUPPLIES);
            System.out.printf("   month struck: services' line %s of %.2f; bank's line %s of %.2f; Business Services Imports %.2f%n",
                    upkeepSupplies, bills - bankPaid, bankSupplies, bankPaid, struckMonth.figure("- Business Services Imports"));
            assertTrue("the next press, Business Services' statement names the upkeep it sold (Sector.UPKEEP_SOLD in its other revenue), to the cent",
                    upkeepPart != null && Math.abs(upkeepPart - bills) <= MoneyAudit.CENT);
            assertTrue("...and imported the share a sector of its kind imports (BusinessServices.UPKEEP_IMPORTED) of the five services' part of it, as an input line of its own",
                    upkeepSupplies != null
                            && Math.abs(upkeepSupplies - (bills - bankPaid) * ham.citybuildersim.sectors.BusinessServices.UPKEEP_IMPORTED) <= MoneyAudit.CENT);
            assertTrue("...and the same share of the bank's operating cost on a line of its own (BANK_UPKEEP_SUPPLIES), that the national accounts keep out of their imports",
                    bankSupplies != null && bankPaid > 0
                            && Math.abs(bankSupplies - bankPaid * ham.citybuildersim.sectors.BusinessServices.UPKEEP_IMPORTED) <= MoneyAudit.CENT);
            assertTrue("...and that month's audit closes too, the imported shares in its \"- Business Services Imports\" line, both lines together at least",
                    struckMonth.relative() < 1e-4 && upkeepSupplies != null && bankSupplies != null
                            && struckMonth.figure("- Business Services Imports") >= upkeepSupplies + bankSupplies - MoneyAudit.CENT);
            MoneyAudit.Households struckHouseholds = up.getLastHouseholdsAudit();
            System.out.printf("   month struck: households %s%n", struckHouseholds);
            assertTrue("...and that month's households' books close too (a cent, or a part in ten million of what moved)", householdsClose(struckHouseholds));
            Game upBack = new Game(upkeepFiles);
            quietly(() -> { upBack.run(); upBack.loadGame(10); });
            assertTrue("saved between the two presses and reloaded, the money in transit survives the save: the city holds the same upkeep sold",
                    upBack.getLoadFailure() == null
                            && Math.abs(upBack.getSectors().businessServices().pending().upkeepSold - bills) <= MoneyAudit.CENT);
            quietly(() -> upBack.simulateMonths(1));
            Sector.Statement backBooks = upBack.getSectors().businessServices().statement();
            assertTrue("...and the reloaded city's next audit closes, its statement naming the upkeep that was in transit",
                    upBack.getLastMoneyAudit().relative() < 1e-4 && backBooks.otherParts.get(Sector.UPKEEP_SOLD) != null
                            && Math.abs(backBooks.otherParts.get(Sector.UPKEEP_SOLD) - bills) <= MoneyAudit.CENT);
            // A city whose Business Services has no seats: nobody there to do the work, so all of it is bought abroad.
            Game bare = upkeepCity(GameFiles.scratch("moneycheck-upkeep-bare"), false);
            quietly(() -> bare.simulateMonths(1));
            double bareBank = bare.getBank().getOperatingCost();
            quietly(() -> bare.simulateMonths(1));
            Sector.Statement bareBooks = bare.getSectors().businessServices().statement();
            Double bareParts = bareBooks.otherParts.get(Sector.UPKEEP_SOLD);
            double bareSupplies = bareBooks.otherInputs.getOrDefault(ham.citybuildersim.sectors.BusinessServices.UPKEEP_SUPPLIES, 0.0);
            Double bareBankSupplies = bareBooks.otherInputs.get(ham.citybuildersim.sectors.BusinessServices.BANK_UPKEEP_SUPPLIES);
            System.out.printf("   bare city: sold %s; services' line %.2f; bank's line %s of %.2f%n", bareParts, bareSupplies, bareBankSupplies, bareBank);
            assertTrue("a city whose Business Services has no seats imports all of the upkeep it sold: its two input lines are the whole sum",
                    bare.getSectors().businessServices().getSeats() <= 0 && bareParts != null && bareParts > 0
                            && bareBankSupplies != null && Math.abs(bareSupplies + bareBankSupplies - bareParts) <= MoneyAudit.CENT
                            && bare.getLastMoneyAudit().relative() < 1e-4);
            assertTrue("...the bank's line the whole of the bank's operating cost the press before (> 0), the services' line the rest",
                    bareBank > 0 && bareBankSupplies != null && Math.abs(bareBankSupplies - bareBank) <= MoneyAudit.CENT
                            && bareParts != null && Math.abs(bareSupplies - (bareParts - bareBank)) <= MoneyAudit.CENT);
            MoneyAudit.Households bareHouseholds = bare.getLastHouseholdsAudit();
            System.out.printf("   bare city: households %s%n", bareHouseholds);
            assertTrue("...and that month's households' books close too (a cent, or a part in ten million of what moved)", householdsClose(bareHouseholds));

            /* ==================== 13. the households' books close ==================== */
            System.out.println("--- the households' books close (HL1) ---");
            /*
             * HL1 (2026-11-11): the change in what the households hold, month on month, is what the pools paid them less what they paid the pools
             * (MoneyAudit.Households), plus the households' own lines: faults of the model that the audit names and measures (HL2 mends them).
             * The city is the industrial one above, the longest this file plays, its 240 months struck one by one by play().
             */
            System.out.printf("   %d months struck; the worst residual %,.6f (%s)%n",
                    industrialRun.months, industrialRun.worst.residual, industrialRun.worst);
            assertTrue("fixture: the longest city this file plays gave at least 24 months to read",
                    industrialRun.months >= 24);
            assertTrue("every month's households' identity closes by the pools' own test (a cent, or a part in ten million of what moved)"
                            + (industrialRun.firstBreach == null ? "" : ": first to fail " + industrialRun.firstBreach),
                    industrialRun.breaches == 0);
            // The count: how often each own line fired, in months of more than a cent. A mechanic no run exercises has no test.
            StringBuilder counts = new StringBuilder();
            for (String own : OWN_LINES) counts.append(String.format("%n   %-36s %4d of %d months", own, industrialRun.fired.getOrDefault(own, 0), industrialRun.months));
            System.out.println("   the households' own lines fired:" + counts);
            System.out.printf("   a bankrupt's savings repaid the bank in %d of %d months, %,.2f in all (BankCheck causes one)%n",
                    industrialRun.seizedMonths, industrialRun.months, industrialRun.seized);
            // HL2 (call 1): the bills a household could not fund are a credit note on the sellers now, a pools' line, not an own line.
            System.out.printf("   the sellers' credit notes for sales nobody paid struck in %d of %d months%n",
                    industrialRun.fired.getOrDefault(UNPAID_LINE, 0), industrialRun.months);
            assertTrue("the books closed WITH the credit notes, not for want of them: bills went unfunded in this run and the sellers gave them back",
                    industrialRun.fired.getOrDefault(UNPAID_LINE, 0) > 0);
            // HL2 (REV-HL2, P2): ...each bill's share to its own seller, every month (routedMonth()).
            StringBuilder routedCounts = new StringBuilder();
            for (var e : industrialRun.routed.entrySet()) routedCounts.append(String.format("%n   %-36s %4d of %d months", e.getKey(), e.getValue(), industrialRun.months));
            System.out.println("   the sellers that took back a share of a bill nobody paid:" + routedCounts);
            assertTrue("every bill nobody paid went back to its own seller, each its share and every cent of the whole, in every month"
                    + (industrialRun.firstRouteBreach == null ? "" : " (first: " + industrialRun.firstRouteBreach + ")"),
                    industrialRun.routeBreaches == 0);
            assertTrue("...and every seller took a share back in some month (" + industrialRun.routed.keySet() + "): no route lies unused"
                    + " but the student loans' arrears, which BankCheck 6b causes", industrialRun.routed.keySet().containsAll(ROUTES_IN_THE_CITY));
            // TG1 (2026-12-02): income went unsettled here in one month on 0.9.256, m137, the college's first intake paid its tuition grant with no
            // student yet counted (the row's 0.48). Its other doors, shut by TG2 (EDU3, 2026-12-02): a tier's wages paid on the live fill to a row
            // the last census left empty, which the 1900 city above met once on EDU3's course before it (m414, PROFESSIONAL, 0.35), go to the rows
            // the census counts (HouseholdAccounts.strayWages(), EducationCheck 13c; construction overtime enters the tiers' wages, so it too);
            // the grant's back pay of arrears waits for a student (Game.payStudentGrants(), 13d). This city meets none.
            System.out.printf("   the college's students at the end %.1f, the month's tuition grant %,.2f%n", industrialStudents, industrialGrant);
            assertTrue("fixture: the city's college took students under the tuition grant, and the grant was paid them",
                    industrialStudents > 0 && industrialGrant > 0);
            assertTrue("...and income went unsettled in none of its months, the first intake's included (TG1: m137 on 0.9.256, 0.48)",
                    industrialRun.fired.getOrDefault("- households UnsettledIncome", 0) == 0);

            /* ==================== 14. a cent that vanishes from a household is seen ==================== */
            System.out.println("--- and a cent that vanishes from a household is seen (HL1's premise) ---");
            /*
             * The identity is only worth asserting if it can fail. A played city (the one above with no seats at Business Services) has
             * 1% of its households' savings taken out of the cells between two presses with no line, X. The game's own strike read its opening
             * figure AFTER the theft and so closes; a strike from the figure read BEFORE it has to show -X: the savings' interest on the smaller
             * balance is a DOMESTIC line (the deposit interest, struck from the cells at the sync), so it moves with the theft by a line, not
             * by a residual.
             */
            HouseholdBalance books = bare.getHouseholdBalance();
            double allSavings = books.totalSavings();
            double stolen = Math.max(.01 * allSavings, 100 * MoneyAudit.CENT);
            assertTrue("fixture: the city holds savings enough that 1% of them is a hundred cents or more",
                    allSavings > 0 && stolen <= allSavings);
            double heldBefore = MoneyAudit.householdsHeld(bare);
            // Taken from every cell alike, per household: the cells' savings are averages, so the cells' total falls by exactly `stolen`.
            for (Household cell : books.cellsForMarket()) cell.savings *= 1 - stolen / allSavings;
            assertTrue("the theft took what it was meant to: the savings fell by X, to the cent",
                    Math.abs(allSavings - books.totalSavings() - stolen) <= MoneyAudit.CENT);
            quietly(() -> bare.simulateMonths(1));
            MoneyAudit.Households games = bare.getLastHouseholdsAudit();
            MoneyAudit.Households mine = MoneyAudit.households(bare, heldBefore, bare.getLastMoneyAudit());
            System.out.printf("   X %,.2f; the game's strike (opened after the theft) %s%n   a strike opened before it: %s%n", stolen, games, mine);
            assertTrue("the game's own strike, whose opening figure was read after the theft, closes", householdsClose(games));
            assertTrue("...and a strike from the figure read BEFORE the theft shows -X, to the cent",
                    Math.abs(mine.residual + stolen) <= MoneyAudit.CENT);

            /* ==================== 15. a bond's face that no cell holds is named ==================== */
            System.out.println("--- and a bond's face that no cell holds is named (HL1) ---");
            /*
             * HL1 (2026-11-11; the ensemble found it, seeds 10 and 14): a corporate bond keeps the households' face twice, in its own record
             * (CorporateBond.households()) and in each cell's (Household.bondFace(), HouseholdBalance.bondFaceHeld()). The census moves the
             * cells' stocks with its orphan clamps and tells the record nothing, so the two drift; the issuer pays the record, the cells are
             * credited their own, and the difference is money the pools paid that no household was given: "- households BondFaceOrphaned"
             * (BondMarket.getOrphanedToHouseholds(), the coupons' part and the principal's). HL2 reconciles the two records.
             * THE FIXTURE CAUSES THE DRIFT, as the census does, on section 1's founding city rebuilt at its 121st month (foundingCity(): the
             * industrial city above has no bond the households hold left by its end, all its issues having matured): of the households'
             * bonds whose coupon on half the record is twice what the identity can tell from rounding, the one that matures soonest has the
             * face of the cells that hold it halved, the biggest cell first, until the coupon on what the record exceeds the cells by is a
             * few times that. A bond is issued for TERM_MONTHS (ten years), so its maturity is some presses on (printed below), played one
             * by one to it: a few seconds.
             * FC2, 2026-11-24: the bond is chosen by its coupon, not found. On FC2's path the founding city's landlords' order went to
             * the foreign crews from m2 (their bills about 15,350 to m12, an import paid abroad), Industry was short of cash from m7, and
             * its first bond, for a shortfall of $20.82 against little bond room, was $0.80 (the record 0.0731): every cell halved left D
             * 0.0366 and its coupon 0.000033, under a cent, so the orphaned line could not be seen. Chosen by its coupon, the bond is
             * Retail's (due m129, the record 5.41, 1 of 59 cells halved), on any path that issues one.
             * RES3c, 2026-11-26: ...and of an issuer with money in its till. On RES3's path the soonest so chosen was Industry's (due
             * m127), whose till was empty from before m121: its backstop wrote every Industry bond to nothing at m123, so the bond
             * never matured; every bond of an issuer with cash matured in its month (Construction's, Real Estate's, Restaurants').
             * HL2 (item 7, 2026-12-10): THE RECORD NOW FOLLOWS ITS CELLS (BondMarket.followCells(), after the census and at the record
             * date), so the same drift is held from abroad from the next record date, as a leaver's face is, and nothing is orphaned:
             * the coupon on D goes abroad, the principal at maturity pays the cells their own, and the line never fires.
             */
            final String bondLine = "- households BondFaceOrphaned";
            Game bondTown = foundingCity(GameFiles.scratch("moneycheck-bonds"));
            BondMarket bondMarket = bondTown.getBondMarket();
            HouseholdBalance gBooks = bondTown.getHouseholdBalance();
            CorporateBond soonest = null;
            // GDV2: on its path the town at m121 held none (Restaurants' biggest, bond 26, 0.00195 against 0.00207; main's two,
            // 0.0036 and 0.0117): the town is played on a month at a time, its wires each month as foundingCity() lays them,
            // to the first month one is held, at most BOND_TOWN_MONTHS.
            final int BOND_TOWN_MONTHS = 24;
            for (int extra = 0; soonest == null && extra <= BOND_TOWN_MONTHS; extra++) {
                if (extra > 0) quietly(() -> {
                    SubstationCheck.peakWires(bondTown);
                    bondTown.simulateMonths(1);
                });
                // ...one whose coupon on half its record clears twice what the identity can tell from rounding (the visible line below):
                // halving every cell leaves D at most half the record, so a sliver's coupon could never be seen.
                double reach = 2 * 4 * Math.max(MoneyAudit.CENT, 1e-7 * Math.max(1, bondTown.getLastHouseholdsAudit().moved()));
                for (CorporateBond b : bondMarket.getBonds()) {
                    if (!(b.households() > 0) || !(gBooks.bondFaceHeld(b.id) > 0)) continue;
                    if (!(b.households() / 2 * b.coupon / CorporateBond.COUPONS_A_YEAR > reach)) continue;
                    // ...whose issuer can pay it: a till with nothing in it is the one the backstop writes to nothing before its maturity.
                    if (!(bondTown.getEconomyManager().getSectorCash(b.issuer()) > 0)) continue;
                    if (soonest == null || b.maturityMonth() < soonest.maturityMonth()) soonest = b;
                }
            }
            assertTrue("fixture: the bond town's households hold a corporate bond whose coupon on half its record clears twice the visible line", soonest != null);
            if (soonest != null) {
                final int bondId = soonest.id;
                if (Boolean.getBoolean("cbs.pw5.traceFixtures")) {
                    System.out.println("PW5_BOND " + SubstationCheck.gridReading(bondTown));
                    System.out.printf("PW5_BOND issuer=%s cash=%.9f face=%.9f writtenOff=%.9f due=%d now=%d%n",
                            soonest.issuer(), bondTown.getEconomyManager().getSectorCash(soonest.issuer()), soonest.face(),
                            soonest.writtenOff(), soonest.maturityMonth(), bondTown.getMonth());
                }
                assertTrue("fixture: the bond town has real wires for its billed and closing peaks", SubstationCheck.gridCovered(bondTown));
                final double monthlyCoupon = soonest.coupon / CorporateBond.COUPONS_A_YEAR;
                java.util.List<Household> holders = new java.util.ArrayList<>();
                for (Household c : gBooks.cellsForMarket()) if (c.bondFace(bondId) > 0 && c.households() > 0) holders.add(c);
                holders.sort((a, z) -> Double.compare(z.bondFace(bondId) * z.households(), a.bondFace(bondId) * a.households()));
                // Seen from the identity: a residual it can tell from rounding is a cent, and a part in ten million of what the month moves.
                double visible = 4 * Math.max(MoneyAudit.CENT, 1e-7 * Math.max(1, bondTown.getLastHouseholdsAudit().moved()));
                int halved = 0;
                for (Household c : holders) {
                    c.setBondFace(bondId, c.bondFace(bondId) / 2);
                    halved++;
                    if ((soonest.households() - gBooks.bondFaceHeld(bondId)) * monthlyCoupon > visible) break;
                }
                double drift = soonest.households() - gBooks.bondFaceHeld(bondId);
                System.out.printf("   bond %d (%s, maturing m%d, now m%d): the record %,.2f, the cells' own %,.2f; %d of %d holding cells halved,"
                                + " D %,.4f, its coupon a month %,.6f (visible from %,.6f)%n",
                        bondId, soonest.issuer, soonest.maturityMonth(), bondTown.getMonth(), soonest.households(), gBooks.bondFaceHeld(bondId),
                        halved, holders.size(), drift, drift * monthlyCoupon, visible);
                assertTrue("fixture: the bond's record now exceeds the cells' own by D, over a cent", drift > MoneyAudit.CENT);
                assertTrue("fixture: ...and the coupon on D is over what the identity can tell from rounding", drift * monthlyCoupon > visible);

                // The coupon month: one press.
                final double worldBefore = soonest.world();
                quietly(() -> bondTown.simulateMonths(1));
                MoneyAudit.Households couponMonth = bondTown.getLastHouseholdsAudit();
                double orphanedCoupon = bondMarket.getOrphanedToHouseholds();
                double apartAfter = soonest.households() - gBooks.bondFaceHeld(bondId);
                System.out.printf("   the coupon month: the record %,.4f, the cells' own %,.4f, the world's face %,.4f from %,.4f (stranded %,.4f);"
                                + " orphaned %,.6f, the line %,.6f; %s%n",
                        soonest.households(), gBooks.bondFaceHeld(bondId), soonest.world(), worldBefore, bondMarket.getStrandedFace(),
                        orphanedCoupon, couponMonth.figure(bondLine), couponMonth);
                // HL2 (item 7): the record follows its cells, and what it held that no cell did is held from abroad, as a leaver's face is.
                assertTrue("the press's record date made the bond's record its cells' own: " + String.format("%.9f", apartAfter) + " apart",
                        Math.abs(apartAfter) <= Math.max(MoneyAudit.CENT, 1e-9 * soonest.households()));
                assertTrue("...the face no cell held is held from abroad, as a leaver's is: stranded " + String.format("%.4f against D %.4f", bondMarket.getStrandedFace(), drift),
                        bondMarket.getStrandedFace() >= drift * (1 - 1e-9));
                assertTrue("...so no coupon is orphaned: " + String.format("%.9f", orphanedCoupon), Math.abs(orphanedCoupon) <= MoneyAudit.CENT);
                assertTrue("...the own line is silent", Math.abs(couponMonth.figure(bondLine)) <= MoneyAudit.CENT);
                assertTrue("...and the households' books close with nothing named", householdsClose(couponMonth));

                // On to the maturity, every month struck.
                int presses = 1, breaches = 0;
                boolean matured = false;
                double driftBeforeMaturity = drift, maturityFigure = 0;
                MoneyAudit.Households maturityMonth = null;
                while (!matured && presses < CorporateBond.TERM_MONTHS) {
                    double driftBefore = soonest.households() - gBooks.bondFaceHeld(bondId);
                    quietly(() -> bondTown.simulateMonths(1));
                    presses++;
                    MoneyAudit.Households hh = bondTown.getLastHouseholdsAudit();
                    if (!householdsClose(hh)) breaches++;
                    if (!bondMarket.getBonds().contains(soonest)) {
                        if (Boolean.getBoolean("cbs.pw5.traceFixtures"))
                            System.out.printf("PW5_BOND_REMOVED month=%d due=%d issuer=%s cash=%.9f face=%.9f writtenOff=%.9f %s%n",
                                    bondTown.getMonth(), soonest.maturityMonth(), soonest.issuer(),
                                    bondTown.getEconomyManager().getSectorCash(soonest.issuer()), soonest.face(), soonest.writtenOff(),
                                    SubstationCheck.gridReading(bondTown));
                        matured = true;
                        maturityMonth = hh;
                        maturityFigure = hh.figure(bondLine);
                        driftBeforeMaturity = driftBefore;
                    }
                }
                System.out.printf("   %d presses to the maturity: the record less the cells' own at the end of the press before %,.4f, the line"
                                + " in the month it matured %,.4f (%s)%n", presses, driftBeforeMaturity, maturityFigure, maturityMonth);
                assertTrue("the bond matured within its term (m" + soonest.maturityMonth() + ", " + presses + " presses on)",
                        matured && soonest.isMatured(maturityMonth.month));
                assertTrue("...every month on the way closed its households' books", breaches == 0);
                // HL2: no drift is left to pay on: the record was the cells' own at every press's end, and the principal is theirs.
                assertTrue("...no drift was left the press before it matured (" + String.format("%.9f", driftBeforeMaturity) + ")",
                        Math.abs(driftBeforeMaturity) <= Math.max(MoneyAudit.CENT, 1e-9 * Math.max(1, soonest.face())));
                assertTrue("...so the month it matured nothing is orphaned: the line " + String.format("%.9f", maturityFigure),
                        Math.abs(maturityFigure) <= MoneyAudit.CENT);
                assertTrue("...and the households' books close that month, the principal paid to the cells that hold it",
                        maturityMonth != null && householdsClose(maturityMonth));
            }

            /* ==================== 16. what comes off the payslips is in transit a press ==================== */
            System.out.println("--- and the contributions and premiums off the payslips are in transit a press (HL1) ---");
            /*
             * HL1 (2026-11-11; found in BondCheck's town, the one harness city with every lever open): the pension contributions and the EI and
             * health premiums are struck off the staffed wage bill and banked by the treasury at the strike (EconomyManager's stored figures, the
             * lines "+ e Contributions", "+ e EiPremiums", "+ e HealthPremiums"), and Game.syncHouseholdAccounts() charges the households those
             * stored figures at the NEXT press. So in a month the three move the pools are paid this month's and the savings lose last month's,
             * and the households' books missed by the change: 0.01 to 0.5 a month in that town, in 40 months of 40. householdsInTransit() carries
             * them now ("- contributions - EI premiums - health premiums"), as it does the wage tax.
             * THE FIXTURE CAUSES IT on section 15's founding city, whose three promises open at zero (OP1; nothing comes off its payslips but
             * the wage tax): the three rates set to half their caps a press later and to a quarter a year on, so the amount in transit moves
             * from nothing, and twice more.
             * householdsHeld() carries the three with a minus, so without the carrier it would be higher by the stored figure: at the close by
             * this press's, at the open by the last's, and the residual by (now - previous), as the old metal's is.
             */
            Game slips = foundingCity(GameFiles.scratch("moneycheck-payslips"));
            EconomyManager slipsBooks = slips.getEconomyManager();
            TaxPolicy slipsTax = slipsBooks.getTaxPolicy();
            java.util.function.DoubleSupplier offThePayslips =
                    () -> slipsBooks.getContributions() + slipsBooks.getEiPremiums() + slipsBooks.getHealthPremiums();
            assertTrue("fixture: with the three promises at zero nothing comes off the payslips but the wage tax", offThePayslips.getAsDouble() == 0);
            final int slipPresses = 24, ratesSetAt = 1, ratesMovedAt = 13;
            int slipBreaches = 0, slipMoved = 0;
            double slipWorst = 0, slipMovedMostBy = 0, slipPrevious = offThePayslips.getAsDouble();
            MoneyAudit.Households slipMovedMostIn = MoneyAudit.Households.NONE;
            for (int i = 0; i < slipPresses; i++) {
                if (i == ratesSetAt || i == ratesMovedAt) {
                    double share = i == ratesSetAt ? .5 : .25;
                    slipsTax.setContributionRate(share * TaxPolicy.MAX_CONTRIBUTION);
                    slipsTax.setEiPremiumRate(share * TaxPolicy.MAX_EI_PREMIUM);
                    slipsTax.setHealthPremiumRate(share * TaxPolicy.MAX_HEALTH_PREMIUM);
                }
                quietly(() -> slips.simulateMonths(1));
                MoneyAudit.Households hh = slips.getLastHouseholdsAudit();
                double now = offThePayslips.getAsDouble(), movedBy = now - slipPrevious;
                if (!householdsClose(hh)) slipBreaches++;
                slipWorst = Math.max(slipWorst, Math.abs(hh.residual));
                if (Math.abs(movedBy) > MoneyAudit.CENT) slipMoved++;
                if (Math.abs(movedBy) > Math.abs(slipMovedMostBy)) { slipMovedMostBy = movedBy; slipMovedMostIn = hh; }
                if (i == ratesSetAt) {
                    System.out.printf("   the press the rates were set: contributions %,.4f, EI premiums %,.4f, health premiums %,.4f%n",
                            slipsBooks.getContributions(), slipsBooks.getEiPremiums(), slipsBooks.getHealthPremiums());
                    assertTrue("fixture: the treasury banked all three that press",
                            slipsBooks.getContributions() > MoneyAudit.CENT && slipsBooks.getEiPremiums() > MoneyAudit.CENT
                                    && slipsBooks.getHealthPremiums() > MoneyAudit.CENT);
                    assertTrue("...by the lines the pools' identity reads",
                            Math.abs(slips.getLastMoneyAudit().figure("+ e Contributions") - slipsBooks.getContributions()) <= 1e-9
                                    && Math.abs(slips.getLastMoneyAudit().figure("+ e EiPremiums") - slipsBooks.getEiPremiums()) <= 1e-9
                                    && Math.abs(slips.getLastMoneyAudit().figure("+ e HealthPremiums") - slipsBooks.getHealthPremiums()) <= 1e-9);
                }
                slipPrevious = now;
            }
            double slipWithout = slipMovedMostIn.residual + slipMovedMostBy;
            System.out.printf("   %d presses: what comes off the payslips moved by over a cent in %d; worst residual %.3e; m%d moved it most,"
                            + " by %,.4f (%s; without the carrier %,.6f)%n",
                    slipPresses, slipMoved, slipWorst, slipMovedMostIn.month, slipMovedMostBy, slipMovedMostIn, slipWithout);
            assertTrue("fixture: what comes off the payslips moved by over a cent in at least three presses", slipMoved >= 3);
            assertTrue("the households' books close in every one of the " + slipPresses + " months", slipBreaches == 0);
            assertTrue("...and the carrier is what closes them: the month it moved most, the residual without it is over a cent and over a part"
                    + " in ten million of what moved", !closes(slipWithout, slipMovedMostIn));

            causedMonths();
            ownLinesEach();

            System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");

        }

        /* ==================== 17. the lines no measured city exercised have a caused month (HL2) ==================== */

        /**
         * HL2 (item 6): a caused month, read press by press. A line of the pools' identity that no measured city struck is a line the households'
         * identity was never read against in a month it was struck in, and HL1 found two such lines (what comes off the payslips, section 16)
         * a press out of step the moment a fixture caused them. This reads one city press by press and notes, for each line watched, the first
         * press its figure stood over its mark (the pools' audit's own figure, through MoneyAudit.Result.figure()), and in every press, fired or
         * not, whether both identities closed: the pools' and the households', each by the test LongPlaytest.audit() judges a month by.
         */
        static final class CausedMonth {
            /** The presses a caused month is waited for: three years, past any intake, post or loan the levers below set going. */
            static final int BOUND = 36;

            /** A line waited for: `line` in the pools' audit over `over`, noted under `name` (a line watched twice, over two marks, has two names). */
            record Watch(String name, String line, double over) {
                /** The line struck at all: over a cent. */
                static Watch fires(String line) { return new Watch(line, line, MoneyAudit.CENT); }

                /** The line read in the very next press, whatever it stands at (a mark under any figure): the month after a lever is put back, held to both identities. */
                static Watch nextPress(String name, String line) { return new Watch(name, line, Double.NEGATIVE_INFINITY); }
            }

            /** The press a watch was first over its mark in: which press of the section, its figure, and the two audits that month. */
            record Fired(int press, double figure, MoneyAudit.Households households, MoneyAudit.Result pools) {}

            private final Game city;
            private final java.util.List<Watch> watched = new java.util.ArrayList<>();
            final java.util.Map<String, Fired> fired = new java.util.LinkedHashMap<>();
            int presses = 0, householdBreaches = 0, poolBreaches = 0;
            double worstHouseholds = 0, worstPools = 0;

            CausedMonth(Game city) {
                this.city = city;
            }

            /** The pools' identity closes by the test LongPlaytest.audit() judges a month by: a cent, or a part in ten million of what moved; a month never struck does not close. */
            static boolean poolsClose(MoneyAudit.Result r) {
                return r != MoneyAudit.Result.NONE && !(Math.abs(r.residual) > MoneyAudit.CENT && r.relative() > 1e-7);
            }

            /** What a watch's line stood at the press it fired in, or NaN where it has not (so a mark set over it is never passed). */
            double figureOf(String name) {
                Fired f = fired.get(name);
                return f == null ? Double.NaN : f.figure();
            }

            /**
             * Presses one month at a time, at most BOUND presses, until every one of `watches` has fired; each press is read, the ones before the
             * lines fired and the ones after. True if all have fired. The watches are kept for finish().
             */
            boolean press(Watch... watches) {
                return press(() -> { }, watches);
            }

            /** ...with `lever` pulled again before every press after the first (a hand order that stands for its month, offered until it is taken). */
            boolean press(Runnable lever, Watch... watches) {
                java.util.Collections.addAll(watched, watches);
                for (int i = 0; i < BOUND; i++) {
                    if (i > 0) lever.run();
                    quietly(() -> city.simulateMonths(1));
                    presses++;
                    MoneyAudit.Result pools = city.getLastMoneyAudit();
                    MoneyAudit.Households hh = city.getLastHouseholdsAudit();
                    if (hh == MoneyAudit.Households.NONE || !householdsClose(hh)) householdBreaches++;
                    if (!poolsClose(pools)) poolBreaches++;
                    worstHouseholds = Math.max(worstHouseholds, Math.abs(hh.residual));
                    worstPools = Math.max(worstPools, Math.abs(pools.residual));
                    boolean all = true;
                    for (Watch w : watches) {
                        if (fired.containsKey(w.name())) continue;
                        double figure = pools.figure(w.line());
                        if (figure > w.over()) fired.put(w.name(), new Fired(presses, figure, hh, pools));
                        else all = false;
                    }
                    if (all) return true;
                }
                return false;
            }

            /** The mechanism's one line in the log, as section 16 prints its own, and its assertions: each line fired within the bound and its month closed, and every month pressed closed both identities. */
            void finish(String what) {
                StringBuilder line = new StringBuilder("   " + what + ":");
                for (Watch w : watched) {
                    Fired f = fired.get(w.name());
                    if (f == null) line.append(String.format(" %s did not fire;", w.name()));
                    else line.append(String.format(" %s m%d (press %d) %,.4f, households' residual %.3e;", w.name(), f.households().month, f.press(), f.figure(), f.households().residual));
                }
                line.append(String.format(" %d presses, worst households' residual %.3e, worst pools' %.3e", presses, worstHouseholds, worstPools));
                System.out.println(line);
                for (Watch w : watched) {
                    Fired f = fired.get(w.name());
                    assertTrue("fixture: " + what + ": " + w.name() + " fired within " + BOUND + " presses" + (f == null ? "" : " (m" + f.households().month + ")"), f != null);
                    assertTrue("...and the households' books close in that month" + (f == null ? "" : String.format(" (residual %.3e)", f.households().residual)),
                            f != null && householdsClose(f.households()));
                }
                assertTrue("...every one of the " + presses + (presses == 1 ? " month" : " months") + " pressed closed the households' books (" + householdBreaches + " did not)", householdBreaches == 0);
                assertTrue("...and the pools' books closed in every one of them (" + poolBreaches + " did not)", poolBreaches == 0);
            }
        }

        /**
         * HL2 (item 6), the lines no measured city exercised, all eight mechanisms: the schools' fees and payroll, the research payroll, the
         * student grants and loans, the food assistance, the fuel duty, the city's buyback of its own paper from the households, the central
         * bank's buying of the households' paper, and the city fund's trades with the households. One scratch founding city (section 1's,
         * rebuilt at its 121st month, foundingCity()) serves them in turn; each section pulls a lever the model owns (a building, a Research
         * grant, a TaxPolicy dial, a bond sold, a buyback, the central bank's dial, the fund's pay-in and hand sale), presses until the line
         * fires (CausedMonth.BOUND at most) and reads both identities in every press, the month after a dial is put back and the month a
         * buyback between two presses is declared in among them. Nothing is set in a household's savings, and the figures are the audit's own.
         * The fund comes before the two sections that sell the city's paper: run after them (once the households had bought two bonds), the
         * hand sale at a fifth of fair value found no household buyer in 36 presses, so the sale to the households did not fire.
         */
        static void causedMonths() {
            Game caused = foundingCity(GameFiles.scratch("moneycheck-caused"));
            TaxPolicy tax = caused.getEconomyManager().getTaxPolicy();

            /* the schools' fees and payroll: the city's own schools charge and pay, and a college built adds to both */
            System.out.println("--- the schools' fees and payroll: struck in the months a city's schools are open (HL2) ---");
            CausedMonth.Watch fees = CausedMonth.Watch.fires("+ schools Fees"), schoolPay = CausedMonth.Watch.fires("- schools Payroll");
            CausedMonth schools = new CausedMonth(caused);
            schools.press(fees, schoolPay);
            // ...and the lever: the two schools that teach adults, who pay a fee, and whose staff are the faculty. The month a college's intake is charged
            // and its staff are paid, the lines stand over what the schools the city had paid the month the first fired: by a part in a hundred, which is
            // the college's and not a month's drift (the fees move by a part in a thousand a month, the pay by a half in a hundred, and downward).
            final double collegeShare = .01;
            double feesBefore = schools.figureOf(fees.name()), payBefore = schools.figureOf(schoolPay.name());
            quietly(() -> {
                caused.buildStack(t(caused, "Community College"), 1, false);
                caused.buildStack(t(caused, "University"), 1, false);
            });
            CausedMonth.Watch collegeFees = new CausedMonth.Watch("a college built: + schools Fees", fees.line(), feesBefore * (1 + collegeShare));
            CausedMonth.Watch collegePay = new CausedMonth.Watch("a college built: - schools Payroll", schoolPay.line(), payBefore * (1 + collegeShare));
            schools.press(collegeFees, collegePay);
            schools.finish("the schools");

            /* research: a grant buys posts, and the posts' pay is the city's */
            System.out.println("--- the research payroll: struck in the months a grant's posts are filled (HL2) ---");
            double[] wages = caused.getPopulationManager().getWagesPerType();
            final double postsBought = 5;   // each field's grant is this many posts' cost at today's wages; the schools' room buys the whole posts it has room for
            for (ResearchCatalog.Field f : ResearchCatalog.Field.values()) {
                caused.getResearch().setGrant(f, postsBought * Research.postCost(f, wages));
            }
            CausedMonth research = new CausedMonth(caused);
            research.press(CausedMonth.Watch.fires("- research Payroll"));
            int posts = 0;
            for (ResearchCatalog.Field f : ResearchCatalog.Field.values()) posts += caused.getResearch().posts(f);
            assertTrue("fixture: the grants bought posts in the fields (" + posts + ")", posts > 0);
            research.finish("research");

            /* the students' loans: with no grant the students borrow, and the graduates repay and, at a rate, pay interest */
            System.out.println("--- the student loans lent, repaid and paid interest on: struck in the months the students borrow (HL2) ---");
            assertTrue("fixture: no grant on tuition is set, so the students borrow", tax.getGrantBasis() != TaxPolicy.GrantBasis.TUITION_SHARE);
            tax.setStudentLoanRate(.5 * TaxPolicy.MAX_STUDENT_LOAN_RATE);
            CausedMonth loans = new CausedMonth(caused);
            loans.press(CausedMonth.Watch.fires("- treasury StudentLoansLent"), CausedMonth.Watch.fires("+ treasury StudentLoansRepaid"),
                    CausedMonth.Watch.fires("+ treasury StudentLoanInterest"));
            loans.finish("the student loans");

            /* the students' grants: a share of the tuition the student body is charged */
            System.out.println("--- the student grants: struck in the months a grant on tuition is paid to the students (HL2) ---");
            tax.setGrant(TaxPolicy.GrantBasis.TUITION_SHARE, .5 * TaxPolicy.MAX_TUITION_GRANT_SHARE);
            CausedMonth grants = new CausedMonth(caused);
            grants.press(CausedMonth.Watch.fires("- e StudentGrants"));
            grants.finish("the student grants");

            /* food assistance: the voucher is a share of the baskets an eligible household eats */
            System.out.println("--- the food assistance: struck in the months the treasury pays a voucher (HL2) ---");
            tax.setFoodAssistance(.5 * TaxPolicy.MAX_FOOD_ASSISTANCE);
            CausedMonth food = new CausedMonth(caused);
            food.press(CausedMonth.Watch.fires("- treasury FoodAssistance"));
            tax.setFoodAssistance(TaxPolicy.DEFAULT_FOOD_ASSISTANCE);
            food.finish("the food assistance");

            /* fuel duty: the drivers' litres at the pump are charged it, into the treasury with the tax take */
            System.out.println("--- the fuel duty: struck in the months the drivers' petrol is charged it (HL2) ---");
            tax.setFuelDuty(tax.maxFuelDuty() / 2);
            CausedMonth duty = new CausedMonth(caused);
            duty.press(CausedMonth.Watch.fires("+ e FuelDuty"));
            // ...and the dial put back is a move between presses too: the month after reads the duty gone, and its households' books are held to it
            tax.setFuelDuty(TaxPolicy.DEFAULT_FUEL_DUTY);
            duty.press(CausedMonth.Watch.nextPress("the dial put back: + e FuelDuty", "+ e FuelDuty"));
            duty.finish("the fuel duty");

            /* the city's fund and the households: the rule buys with the cash paid in, of the households who sell; a hand sale at a price they take is bought of the fund */
            System.out.println("--- the fund's trades with the households: struck in the months the fund buys shares of them and sells shares to them (HL2) ---");
            final double halfTheTreasury = .5;   // a pay-in the rule spends over the companies the exchange lists, the fixture's size
            // The hand's ask, a ladder: from half of fair value, a step of 1.4 down a press, twelve rungs, then again. A cell takes an ask whose return
            // clears its hurdle (the best of its alternatives and Exchange.HOUSEHOLD_PREMIUM, BAND over), and the world, which bids first
            // (Exchange.takeMonth()'s order), takes it once its return clears the world's (Equity.FOREIGN_PREMIUM over the world rate,
            // FOREIGN_TOLERANCE over): the households buy in the window between, which moves with the city's rates. A fixed fifth found it on
            // HL1's path; on REV-HL2's, Materials, the fund's one holding worth a cent, earned 5.85% at a fifth, under the households' hurdle, and at
            // a twentieth the world took it all in the month.
            final double ladderTop = .5, ladderStep = 1.4;
            final int ladderRungs = 12;
            final double[] paidIn = new double[1];
            quietly(() -> paidIn[0] = caused.fundPayIn(halfTheTreasury * caused.getCash()));
            assertTrue("fixture: the city paid cash into its fund (" + paidIn[0] + ")", paidIn[0] > 0);
            CausedMonth fundTrades = new CausedMonth(caused);
            fundTrades.press(CausedMonth.Watch.fires("- fund SharesBoughtFromHouseholds"));
            // ...offered again before every press, a rung lower, until a cell takes it: a hand's ask stands for its month.
            int[] offered = new int[1], rung = new int[1];
            Runnable offer = () -> {
                offered[0] = 0;
                double priceTheyTake = ladderTop / Math.pow(ladderStep, rung[0]++ % ladderRungs);
                for (int company = 0; company < Equity.COMPANIES.length; company++) {
                    double held = caused.getEquity().getCityMarketShares(company);
                    if (!(held > 0)) continue;
                    final int offering = company;
                    quietly(() -> caused.fundSellShares(offering, held, priceTheyTake * caused.getExchange().fair(offering)));
                    offered[0]++;
                }
            };
            offer.run();
            assertTrue("fixture: the fund holds shares of the market to offer the households (" + offered[0] + " companies)", offered[0] > 0);
            fundTrades.press(offer, CausedMonth.Watch.fires("+ fund SharesSoldToHouseholds"));
            fundTrades.finish("the fund's trades with the households");

            /* the city's buyback of its own paper: the households' share of the price goes into their savings at the press of the button, between two presses */
            System.out.println("--- the city's buyback of its paper from the households: struck in the month after the button is pressed (HL2) ---");
            DebtManager ledger = caused.getDebtManager();
            sellTermPaper(caused);
            CausedMonth buyback = new CausedMonth(caused);
            buyback.press(CausedMonth.Watch.fires("+ households BoughtCityPaper"));
            final Debt bond = heldByHouseholds(ledger);
            assertTrue("fixture: the households hold a piece of the paper the treasury sold", bond != null && bond.householdPrincipal() > 0);
            // The button, pressed between two presses (as the paper's own section 11 presses it): their share of the price is in their savings
            // at once, and the treasury carries it (getBuybackToHouseholdsUnsettled()) until the next month's strike declares it leaving the pools.
            // The face asked is what the treasury's cash covers: the whole piece where it can (the button's own ask), else a share of it, the
            // cheapest slices first (Buyback). On REV-HL2's path the whole piece was quoted 6,858 against a treasury of 6,435 (the fund's pay-in
            // had taken half of it), and a buyback the cash does not cover buys nothing (Game.buyBack()).
            final double cashThen = caused.getCash(), withinTheCash = .95;
            double face = bond == null ? 0 : caused.buybackOfferable(bond);
            Buyback.Result quote = bond == null ? null : caused.quoteBuyback(bond, face, Double.NaN);
            for (int shrink = 0; quote != null && quote.paid() > cashThen && shrink < 8; shrink++) {
                face *= withinTheCash * cashThen / quote.paid();
                quote = caused.quoteBuyback(bond, face, Double.NaN);
            }
            final double faceAsked = face;
            final double[] bought = new double[1];
            if (bond != null) quietly(() -> bought[0] = caused.buyBack(bond, faceAsked, Double.NaN).paid());
            double paidHouseholds = caused.getBuybackToHouseholdsUnsettled();
            assertTrue("fixture: the buyback paid the households something between the presses (" + bought[0] + " in all, for " + faceAsked
                    + " of face; the treasury's cash " + cashThen + ")",
                    bought[0] > 0 && paidHouseholds > 0);
            buyback.press(CausedMonth.Watch.fires("- city BuybackToHouseholds"));
            assertTrue("the month after declares what the households were paid between the presses", Math.abs(buyback.figureOf("- city BuybackToHouseholds") - paidHouseholds) <= MoneyAudit.CENT);
            buyback.finish("the city's buyback");

            /* the central bank buying the households' paper: its dial at the whole of the paper, and the bank with none left to sell it */
            System.out.println("--- the central bank buying the households' paper: struck in the months its dial outruns what the bank can sell it (HL2) ---");
            CentralBank centralBank = caused.getCentralBank();
            double holdingsDial = centralBank.getTargetShare();
            sellTermPaper(caused);
            CausedMonth qe = new CausedMonth(caused);
            qe.press(CausedMonth.Watch.fires("+ households BoughtCityPaper"));
            assertTrue("fixture: the households hold some of the city's term paper for the central bank to buy", ledger.householdPrincipal() > 0);
            centralBank.setTargetShare(CentralBank.MAX_QE_SHARE);
            qe.press(CausedMonth.Watch.fires("- centralbank BoughtFromHouseholds"));
            centralBank.setTargetShare(holdingsDial);
            qe.press(CausedMonth.Watch.nextPress("the dial put back: - centralbank BoughtFromHouseholds", "- centralbank BoughtFromHouseholds"));
            qe.finish("the central bank's purchase");
        }

        /** The treasury sells a twenty-year bond the households bid for: HoldersCheck's size, a fifth of what they could pay (the bid itself is the model's rule). */
        static void sellTermPaper(Game city) {
            final double fifth = .2;
            double ask = Math.max(100 * PriceLevel.FACTOR, fifth * city.getHouseholdBalance().spareForPaper());
            quietly(() -> city.handleLongBondLogic(ask, 20, 100 * PriceLevel.FACTOR));
        }

        /** The piece of the city's term paper the households hold most of, or null where they hold none. */
        static Debt heldByHouseholds(DebtManager ledger) {
            Debt most = null;
            for (Debt d : ledger.getDebt()) {
                if (DebtManager.isTermPaper(d) && d.householdPrincipal() > (most == null ? 0 : most.householdPrincipal())) most = d;
            }
            return most;
        }

        /* ==================== 18. the own lines are held each at nought, not by their sum (HL2, REV-HL2) ==================== */

        /**
         * REV-HL2 (P2): LongPlaytest.ownIsNought() held the own lines' signed sum, so an income handed to a row with nobody to settle
         * (- UnsettledIncome) and the same rent charged to nobody (+ UnsettledRent) cancel in it, as HL1's header warned two of its nine
         * did. It holds each line now. The mutation: a month of the households' identity, closed, whose two lines offset to a nought sum.
         */
        static void ownLinesEach() {
            System.out.println("--- the own lines are held each at nought, not by their sum: two that offset are caught (HL2) ---");
            final double offset = 5;   // the size of the two offsetting lines, five hundred cents, far past the tolerance
            java.util.Map<String, Double> offsetting = new java.util.LinkedHashMap<>();
            offsetting.put("- households UnsettledIncome", offset);
            offsetting.put("+ households UnsettledRent", offset);
            // the identity's own sum, as MoneyAudit.households() adds the two (signed by the label's first character): nought
            double own = -offset + offset;
            MoneyAudit.Households month = new MoneyAudit.Households(1, 100, 100, 0, 0, own, "", offsetting);
            assertTrue("fixture: the month closes and its own sum is nought (own " + month.own + ", residual " + month.residual + ")",
                    month.own == 0 && month.residual == 0 && householdsClose(month));
            assertTrue("...and the two lines stand at " + offset + " each, past a cent",
                    month.figure("- households UnsettledIncome") == offset && month.figure("+ households UnsettledRent") == offset);
            assertTrue("the own lines are not nought that month: each line is held, so the pair is caught", !LongPlaytest.ownIsNought(month));
            MoneyAudit.Households quiet = new MoneyAudit.Households(1, 100, 100, 0, 0, 0, "", java.util.Map.of());
            assertTrue("...and a month with every line at nought passes", LongPlaytest.ownIsNought(quiet));
        }
    }
}
