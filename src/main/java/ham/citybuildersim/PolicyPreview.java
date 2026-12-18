package ham.citybuildersim;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a staged set of the Policy tab's dials would do, by the model's own
 * arithmetic (0.7.36): the tax take under another policy, line by line, and
 * THE BUDGET before and after it - advice, not a model change.
 *
 * WHY. Every dial on the Policy tab is a proposal until it is applied, and
 * the tab shows what it would do first ("a before/after preview once you've
 * moved the dial", Jerus's call in 0.6.x). Nine of those "afters" were the
 * screen's own arithmetic: the tax total summed in the screen with a clamp
 * copied from TaxPolicy (and missing the bank's tax), the pension and the
 * premiums scaled by the ratio of two rates (so a dial at zero previewed
 * nothing), the EI bill scaled from the one the treasury paid rather than
 * restruck on the pool, the savers' rate a share of the dial beside the rate
 * the bank chose. CLAUDE.md's rule is that a screen recomputes nothing, and a
 * rule changed in the model would not have changed on the tab. The Policy
 * spec (runs/spec-policy-0735.md, its section 6.2 and D2) moved every one of
 * them here and onto the classes that own the arithmetic.
 *
 * HOW. The staged set is put through a detached copy of the city's policy
 * (TaxPolicy.copy()), so its own setters clamp it; each line is then the
 * owner's read at the copy - EconomyManager's tax take and payroll lines,
 * Bank.taxAt() through Game.bankTaxUnder(), Unemployment.benefitsAt(),
 * Healthcare's fees at one, Education.billedAt(), the grant's bill and the
 * loan's interest - and the same read at the live policy is the line's
 * "before". THE BUDGET is last month's balance (NationalAccounts.getBalance())
 * plus the sum of every line's after less its before: struck the same way
 * twice, so the difference is the answer even where a line's "before" is not
 * last month's booked figure to the dollar (the bank's tax is NEXT month's,
 * charged in arrears; the sales tax is scaled, D11). At the live policy each
 * sector's and band's tax line is the month's booked figure (property's on
 * the roll as it stands): PolicyPreviewCheck holds it.
 *
 * AND ONE DIAL OFF THE POLICY TAB (0.7.48, C2): the fund's withdrawal, on
 * Finances > The city's fund > Rules & cash - what it would pay next month,
 * from its cash and from its market book, and the fund a year on
 * (fundWithdrawalAt()), struck as TreasuryFund.payTransfer() strikes it.
 *
 * AND ZONING (0.7.107, batch Z1): a zone's held ground, what it keeps from
 * everyone, the price it gives up and its tax relief (zoneAt()), and the
 * forest law's three kinds and its wood (forestAt()), each before and after
 * on a staged Zoning.copy().
 *
 * AND THE RULE'S STRICTNESS (0.7.52): at any step of the dial beside the
 * inflation target, what the bank would aim at, what the rule sets on
 * target and what it would advise at this year's inflation (ruleAt()),
 * struck by DebtManager.ruleRate() at that step; CentralBankCheck 21
 * holds it, the preview at the step in force being the rule's own.
 *
 * WHAT NONE OF IT KNOWS is who changes what they do. A business taxed
 * harder earns less, a dearer clinic turns people away, a cheaper school
 * fills; that arrives in the month's own books, and every card on the tab
 * says so behind its (i). Pure: it reads the city and changes nothing.
 */
public final class PolicyPreview {

    private PolicyPreview() { }

    /* =====================================================================
       THE TAX TAKE UNDER A POLICY (M2)
       ===================================================================== */

    /**
     * The tax a month every line would raise under one policy, struck on this
     * month's books: profit, sales and property by sector key, wage by band,
     * the bank's profit tax at the policy's retail rate (next month's
     * bill - Bank.taxAt()), and the property tax on the homes their owners hold (HO1).
     */
    public record TaxTake(Map<String, Double> profit, Map<String, Double> sales,
                          Map<String, Double> property, Map<WageBand, Double> wage, double bank, double owners) {

        /** One sector's line of a kind, 0 for a sector the map does not hold. */
        public double profit(String key)   { return profit.getOrDefault(key, 0.0); }
        public double sales(String key)    { return sales.getOrDefault(key, 0.0); }
        public double property(String key) { return property.getOrDefault(key, 0.0); }
        public double wage(WageBand band)  { return wage.getOrDefault(band, 0.0); }

        /** Every sector's profit tax and the bank's: the Profit page's head, which NationalAccounts' business line includes the bank in (the spec's B5). */
        public double profitTotal() { return sum(profit) + bank; }
        public double salesTotal()  { return sum(sales); }
        /** Every sector's and the owners' of homes, which the budget's property tax has too (NationalAccounts.getPropertyTax()); the buyers' closing tax is a price's, at no dial's rate. */
        public double propertyTotal() { return sum(property) + owners; }
        public double wageTotal() {
            double t = 0;
            for (double v : wage.values()) t += v;
            return t;
        }

        /** The four taxes together. */
        public double total() { return profitTotal() + salesTotal() + wageTotal() + propertyTotal(); }

        private static double sum(Map<String, Double> m) {
            double t = 0;
            for (double v : m.values()) t += v;
            return t;
        }
    }

    /** The tax take under `p`: every sector's three lines, every band's wage tax and the bank's, each its owner's read. */
    public static TaxTake taxTake(Game g, TaxPolicy p) {
        EconomyManager em = g.getEconomyManager();
        Map<String, Double> profit = new LinkedHashMap<>(), sales = new LinkedHashMap<>(),
                property = new LinkedHashMap<>();
        for (Sector s : g.getSectors().all()) {
            profit.put(s.key(), em.profitTaxUnder(s, p));
            sales.put(s.key(), em.salesTaxUnder(s, p));
            property.put(s.key(), em.propertyTaxUnder(s, p));
        }
        Map<WageBand, Double> wage = new EnumMap<>(WageBand.class);
        for (WageBand band : WageBand.values()) wage.put(band, em.wageTaxUnder(band, p));
        return new TaxTake(profit, sales, property, wage, g.bankTaxUnder(p), em.propertyTaxOnHomesHeldElsewhere(p));
    }

    /* =====================================================================
       THE BUDGET (M8)
       ===================================================================== */

    /** THE BUDGET a month, before and after: last month's balance, and the same plus what the staged set would change. */
    public record Budget(double before, double after) {
        public double change() { return after - before; }
    }

    /**
     * What a staged set would change in the budget a month: every line it
     * reaches, its read under `after` less the same read under `live`, revenue
     * up and spending down. The lines: the four taxes and the bank's (M2);
     * the pension contribution and the EI and health premiums off the wage
     * bill (M3); the pensions (M4); the EI bill on the pool (M5); the clinics'
     * treatment fees at their scale, at full service on both sides (the spec's
     * B13: the fees net of the priced-out against fees at full was a move
     * nobody made); the tuition households pay at the scales and the city's
     * share (`shareNow`, `shareThen`: Education's dial, not the policy's - the
     * share the city waives is forgone revenue, not spending: D13); the
     * students' grant; the interest on the graduates' loans; (0.7.45, the
     * UI spec's B19) the food vouchers at the last sale, foodAssistanceAt();
     * and (0.7.103, Jerus's A7) the fuel duty on the month's litres at the
     * pump, fuelDutyAt(); and (FR4) the port dues on the month's tonnes across
     * the berths, portDuesAt().
     */
    public static double change(Game g, TaxPolicy live, TaxPolicy after, double shareNow, double shareThen) {
        EconomyManager em = g.getEconomyManager();
        double moved = taxTake(g, after).total() - taxTake(g, live).total();

        moved += em.contributionsAt(after.getContributionRate()) - em.contributionsAt(live.getContributionRate());
        moved += em.premiumAt(after.getEiPremiumRate()) - em.premiumAt(live.getEiPremiumRate());
        moved += em.premiumAt(after.getHealthPremiumRate()) - em.premiumAt(live.getHealthPremiumRate());
        moved -= em.pensionsPaidUnder(after) - em.pensionsPaidUnder(live);

        Unemployment u = g.getUnemployment();
        moved -= u.benefitsAt(after.getEiBenefitRate()) - u.benefitsAt(live.getEiBenefitRate());

        Healthcare care = g.getHealthcare();
        moved += care.treatmentFeesAtOne() * (after.getHealthFeeScale() - live.getHealthFeeScale());
        moved -= careWaiverCost(g, after) - careWaiverCost(g, live);

        moved += tuitionPaid(g, after, shareThen) - tuitionPaid(g, live, shareNow);

        moved -= g.studentGrantBillUnder(after.getGrantBasis(), after.getGrantAmount())
                - g.studentGrantBillUnder(live.getGrantBasis(), live.getGrantAmount());

        HouseholdBalance hb = g.getHouseholdBalance();
        moved += hb.studentInterestAt(after.getStudentLoanRate()) - hb.studentInterestAt(live.getStudentLoanRate());

        moved -= foodAssistanceAt(g, after.getFoodAssistance()) - foodAssistanceAt(g, live.getFoodAssistance());
        moved += fuelDutyAt(g, after) - fuelDutyAt(g, live);
        moved += portDuesAt(g, after) - portDuesAt(g, live);
        return moved;
    }

    /* =====================================================================
       THE FUEL DUTY (0.7.103, batch P4; Jerus's A7)
       ===================================================================== */

    /** The litres the drivers bought at the pump last month, at the stations and past them: what a duty is struck on (sectors.Retail). */
    public static double fuelLitres(Game g) {
        ham.citybuildersim.sectors.Retail r = g.getSectors().retail();
        return Math.max(0, r.getPumpLitres()) + Math.max(0, r.getQueueLitres());
    }

    /**
     * What the fuel duty would raise a month under a policy: the month's
     * litres at the pump at its duty a litre as charged (TaxPolicy
     * .chargedFuelDuty()) - at the city's own dial what the month took, to
     * the bit (EconomyManager.getFuelDuty()). The litres held: dearer fuel
     * moves the owners toward the bus a month on (Motoring.journeyFuel()),
     * which this does not know (the tab's CAVEAT).
     */
    public static double fuelDutyAt(Game g, TaxPolicy p) {
        double duty = p.chargedFuelDuty();
        return duty > 0 ? fuelLitres(g) * duty : 0;
    }

    /** ...and a litre at the pump under it: the sign's price today without the city's duty, and the policy's on top. */
    public static double pumpPriceAt(Game g, TaxPolicy p) {
        ham.citybuildersim.sectors.Retail r = g.getSectors().retail();
        double today = r.pumpPriceToday(g);
        if (!(today > 0)) return 0;
        return today - g.getEconomyManager().getTaxPolicy().chargedFuelDuty() + p.chargedFuelDuty();
    }

    /* =====================================================================
       THE PORT DUES (FR4; the dial is FR3's)
       ===================================================================== */

    /** The tonnes that crossed the city's berths last month and were billed, all kinds: what the dues are struck on (sectors.PortDivision). */
    public static double portTonnes(Game g) {
        ham.citybuildersim.sectors.Freight f = g.getSectors().freight();
        if (f == null) return 0;
        double t = 0;
        for (Ports.Cargo kind : Ports.Cargo.values()) t += Math.max(0, f.portDivision().getTonnes(kind));
        return t;
    }

    /**
     * What the port dues would raise a month under a policy: the month's
     * tonnes across the berths, kind by kind, at the kind's default due a
     * tonne (the dial not in it, as the month was billed) times the policy's
     * dial - the division's own sum in its own order
     * (PortDivision.billMonth()), so at the city's dial it is what the month
     * took, to the bit (EconomyManager.getPortDues()). The tonnes and the
     * rates held: the handling carries a dearer due to the shippers, whose
     * profit tax falls by their share of it, which this does not know (the
     * tab's CAVEAT).
     */
    public static double portDuesAt(Game g, TaxPolicy p) {
        ham.citybuildersim.sectors.Freight f = g.getSectors().freight();
        if (f == null) return 0;
        ham.citybuildersim.sectors.PortDivision pd = f.portDivision();
        double dial = p.getPortDues(), total = 0;
        for (Ports.Cargo kind : Ports.Cargo.values()) {
            double dues = pd.getTonnes(kind) * pd.getDuesRate(kind) * dial;
            if (dues > 0 && Double.isFinite(dues)) total += dues;
        }
        return total;
    }

    /**
     * ...and what a tonne of a kind pays to cross a berth under it: the crew's
     * quote in force and the kind's due at the policy's dial (PortDivision
     * .getQuote()'s own sum, so at the city's dial it is the quote to the
     * bit); nothing until a quote has been struck for the kind.
     */
    public static double handlingQuoteAt(Game g, Ports.Cargo kind, TaxPolicy p) {
        ham.citybuildersim.sectors.Freight f = g.getSectors().freight();
        if (f == null || !f.portDivision().isQuoteKnown(kind)) return 0;
        ham.citybuildersim.sectors.PortDivision pd = f.portDivision();
        return pd.getCrewQuote(kind) + pd.getDuesRate(kind) * p.getPortDues();
    }

    /** Whether a kind has a berth to charge on: the division billed it a default due last month (PortDivision.getDuesRate()). */
    public static boolean hasBerth(Game g, Ports.Cargo kind) {
        ham.citybuildersim.sectors.Freight f = g.getSectors().freight();
        return f != null && f.portDivision().getDuesRate(kind) > 0;
    }

    /** THE BUDGET under `after` with the city's share of tuition at `shareThen`: last month's balance, and that plus change(). */
    public static Budget budget(Game g, TaxPolicy after, double shareThen) {
        TaxPolicy live = g.getEconomyManager().getTaxPolicy();
        double before = g.getEconomyManager().getNationalAccounts().getBalance();
        double share = g.getEducation().getTuitionSubsidy();
        return new Budget(before, before + change(g, live, after, share, shareThen));
    }

    /** What households would pay for tuition a month at a policy's scales and a share the city waives: Education.billedAt() less the waiver. */
    public static double tuitionPaid(Game g, TaxPolicy p, double share) {
        double clamped = Math.max(0, Math.min(1, share));
        return g.getEducation().billedAt(p::tuitionScaleOf) * (1 - clamped);
    }

    /** ...and what the city would waive of it. */
    public static double tuitionWaived(Game g, TaxPolicy p, double share) {
        double clamped = Math.max(0, Math.min(1, share));
        return g.getEducation().billedAt(p::tuitionScaleOf) * clamped;
    }

    /* =====================================================================
       THE POLICY RATE, THE FLOOR AND THE PENSIONER
       ===================================================================== */

    /** What savers would earn after inflation next month at this dial (M7): the bank's own choice at it, less the inflation savers expect - Game.realDepositRate()'s rule since 0.7.42, so at the dial in force it parts from the month's own only by the bank's step toward its funding (B1, 0.7.47; until then it took the year's inflation, the rule before 0.7.42). */
    public static double realDepositRateAt(Game g, double policy) {
        return g.getBank().depositRateAt(policy) - g.getExpectations().getExpectedInflation();
    }

    /** ...and the share of their spending above a basket a head the households would plan at it: HouseholdBalance.spendFactor() on that. */
    public static double spendFactorAt(Game g, double policy) {
        return HouseholdBalance.spendFactor(realDepositRateAt(g, policy));
    }

    /**
     * What a real floor at `floor` does to the wages, once they have walked there (about a year at ADJUST_RATE), WG1: the floor lifts only the wages under it
     * (LabourMarket.targetWageAt() has it only in its max()), so it moves the job types whose target at it differs from their target at the floor in force and
     * nobody else - the going rate, the ratios, the band and licence multiples and the cost of living are all outside it. `workers` is the posts filled in
     * those jobs (posts x fill, as PopulationManager.getJobsFilled() counts them, unrounded), `payNow`/`payThen` their monthly pay at the two targets (sums,
     * not averages), and `billNow`/`billThen` the city's whole wage bill at every job's two targets, the posts filled.
     */
    public record FloorMove(double workers, double payNow, double payThen, double billNow, double billThen) { }

    /** Every job's target wage at a real floor, by JobType ordinal: LabourMarket.targetWageAt(), the figure the wages walk to. */
    private static double[] targetsAt(Game g, double floor) {
        LabourMarket m = g.getLabourMarket();
        JobType[] jobs = JobType.values();
        double[] out = new double[jobs.length];
        for (JobType job : jobs) out[job.ordinal()] = m.targetWageAt(job, floor);
        return out;
    }

    /** Whether a job's target at a staged floor (`then`) parts from its target at the floor in force (`now`) by over 1e-9, relative: the one rule floorMoveAt() counts a job as moved by, and FloorView marks it by (WS1). */
    static boolean floorMoves(double now, double then) {
        return Math.abs(then - now) > 1e-9 * Math.max(Math.abs(then), Math.abs(now));
    }

    /**
     * The floor's own move at a staged real floor: see FloorMove. The jobs whose target at it parts from their target at the floor in force (floorMoves())
     * are the ones it moves. Both floors as the dial holds them (floorCappedAt(): under the tie to the average wage, the share held to its bounds), so two
     * settings the month gives the same floor move the same (REV-WGB1).
     */
    public static FloorMove floorMoveAt(Game g, double floor) {
        double[] now = targetsAt(g, floorCappedAt(g, g.getLabourMarket().getMinimumWage()));
        double[] then = targetsAt(g, floorCappedAt(g, floor));
        long[] posts = g.getPopulationManager().getJobs();
        double[] fill = g.getPopulationManager().getJobFillRate();
        double workers = 0, payNow = 0, payThen = 0, billNow = 0, billThen = 0;
        for (int i = 0; i < now.length && i < posts.length; i++) {
            double filled = posts[i] * fill[i];
            billNow += filled * now[i];
            billThen += filled * then[i];
            if (floorMoves(now[i], then[i])) {
                workers += filled;
                payNow += filled * now[i];
                payThen += filled * then[i];
            }
        }
        return new FloorMove(workers, payNow, payThen, billNow, billThen);
    }

    /**
     * What a real floor at `floor` does NEXT MONTH (WGB1): the floor the month strikes from it, and each job's wage after the month's step at it.
     * `floorNow`/`floorThen` the floor in today's money next month at the floor in force and at `floor` (floorNextAt(): the tie to the average wage
     * strikes it as the month turns). For a raised floor, `workers` is TODAY'S GROUP: the posts filled in the jobs paid under `floorThen` today, by
     * band: `passing` those whose wage passes it next month on its own (the same pay at both floors, `passingPay` its sum), `anyway` those it raises
     * whose own target is over it (rising there anyway, `anywayTarget` its sum), the rest raised to it with no rise of their own past it. `falling`
     * is the posts filled paid over it today whose wages fall under it next month, so it holds them at it: not in today's group, in the payroll's
     * change. For a lowered floor, `workers` is the posts filled paid less next month. `payToday`/`payNext` the group's pay a month today and next
     * month at `floor` (sums, not averages); `billNow`/`billThen` the city's whole wage bill next month at the floor in force and at `floor`, the posts
     * filled.
     *
     * WHY (Jerus's screenshot, 2026-12-14). With nobody out of work the unskilled wage, $20, was heading past a floor staged at $21, so its target was the
     * same at both floors, FloorMove counted nobody and the page said "Workers lifted 0", while the next month's max() paid those 83 people $21.
     * REV-WGB1: the first mend counted the jobs whose wage next month differs at the two floors, so a wage under the floor today walking past it
     * left the count and the words, and one over it falling toward it was counted as raised; and it read today's floor, so a floor staged at the
     * average wage under the tie promised the average where the month strikes 70% of it.
     */
    public record FloorHold(double floorNow, double floorThen, double workers, double payToday, double payNext, double passing, double passingPay,
                            double anyway, double anywayTarget, double falling, double billNow, double billThen) { }

    /**
     * The floor in next month's money with the dial set to the real floor `floor` today (WGB1): the month's own functions in the month's order
     * (Game.strikeTheFloor() between the dial and the wages' walk). The dial set at today's cost of living (LabourMarket.floorSetAt(), tieShareSetAt():
     * setMinimumWage()); the cost of living moved (Game.costOfLivingNext(): updateCostOfLiving()), a floor tied to nothing keeping its cash
     * (floorIndexedAt()); the tie struck on the average wage at the new cost of living (floorStruck(): followAverageWage()); the floor's cash at it
     * (cashAt(): cashMinimumWage(), what advanceMonth() holds the wages at). At the floor in force, the tie struck from the share it holds.
     * REV-WGB1: the first mend read today's cost of living, so a $21 floor indexed to $21.02 left out everyone paid $21.01.
     */
    public static double floorNextAt(Game g, double floor) {
        LabourMarket m = g.getLabourMarket();
        double average = g.getPopulationManager().getAverageWage(), inForce = m.getMinimumWage();
        double today = m.getCostOfLiving(), next = g.costOfLivingNext();
        boolean kept = floor == inForce;
        double set = kept ? inForce : m.floorSetAt(floor), share = kept ? m.getTieShare() : m.tieShareSetAt(floor);
        double indexed = m.floorIndexedAt(set, m.cashAt(set, today), next);
        return m.cashAt(m.floorStruck(indexed, share, average, next), next);
    }

    /**
     * A job's wage next month with the dial set to the real floor `floor` today (WGB1): advanceMonth()'s step (LabourMarket.wageStep()) from its wage,
     * toward its own target (marketTarget()) at next month's cost of living (Game.costOfLivingNext()) and this month's multiples, held at floorNextAt().
     * The multiples are the one figure the month refreshes that this cannot know: next month's posts, supply and licences (repriceLabour()).
     * PolicyPreviewCheck holds it to the month on fixed figures exactly, and to the month played within what the refreshed multiples move.
     */
    public static double wageNextAt(Game g, JobType job, double floor) {
        LabourMarket m = g.getLabourMarket();
        return m.wageStep(m.getWage(job), m.marketTarget(job, g.costOfLivingNext()), floorNextAt(g, floor));
    }

    /**
     * The real floor a dial at `floor` holds, in founding money at today's cost of living (REV-WGB1): under the tie to the average wage, the floor the
     * tie strikes from it (LabourMarket.floorSetAt(), tieShareSetAt(), floorStruck(), at the floor in force from the share it holds), so a dial past
     * MAX_TIE_SHARE of the average holds the floor at that share; under the other ties the dial itself, the figure the month keeps. What the page's
     * share of the average wage, the payroll in about a year and the city's own payroll read: two settings the month gives the same floor read the same.
     */
    public static double floorCappedAt(Game g, double floor) {
        LabourMarket m = g.getLabourMarket();
        if (m.getFloorTie() != LabourMarket.FloorTie.AVERAGE_WAGE) return floor;
        double average = g.getPopulationManager().getAverageWage(), inForce = m.getMinimumWage();
        return floor == inForce ? m.floorStruck(inForce, m.getTieShare(), average)
                : m.floorStruck(m.floorSetAt(floor), m.tieShareSetAt(floor), average);
    }

    /** The floor's hold next month at a staged real floor: see FloorHold. */
    public static FloorHold floorHoldAt(Game g, double floor) {
        LabourMarket m = g.getLabourMarket();
        double floorNow = floorNextAt(g, m.getMinimumWage()), floorThen = floorNextAt(g, floor), living = g.costOfLivingNext();
        boolean raised = floorThen > floorNow && floorMoves(floorNow, floorThen), lowered = floorThen < floorNow && floorMoves(floorNow, floorThen);
        long[] posts = g.getPopulationManager().getJobs();
        double[] fill = g.getPopulationManager().getJobFillRate();
        double workers = 0, payToday = 0, payNext = 0, passing = 0, passingPay = 0, anyway = 0, anywayTarget = 0, falling = 0, billNow = 0, billThen = 0;
        for (JobType job : JobType.values()) {
            int i = job.ordinal();
            if (i >= posts.length) break;
            double filled = posts[i] * fill[i];
            double today = m.getWage(job), target = m.marketTarget(job, living);
            double now = m.wageStep(today, target, floorNow), then = m.wageStep(today, target, floorThen);
            billNow += filled * now;
            billThen += filled * then;
            boolean group = raised ? m.isFloorBinding() && today < floorThen : lowered && floorMoves(now, then);
            if (group) {
                workers += filled;
                payToday += filled * today;
                payNext += filled * then;
                if (!raised) continue;
                double walked = m.wageStep(today, target, Double.NEGATIVE_INFINITY);   // the market alone: the same step under no floor
                if (walked >= floorThen) {
                    passing += filled;
                    passingPay += filled * then;
                } else if (target >= floorThen) {
                    anyway += filled;
                    anywayTarget += filled * target;
                }
            } else if (raised && floorMoves(now, then)) {
                falling += filled;
            }
        }
        return new FloorHold(floorNow, floorThen, workers, payToday, payNext, passing, passingPay, anyway, anywayTarget, falling, billNow, billThen);
    }

    /** The city's whole wage bill once wages have walked to a real floor at `floor`, over what it is at the floor in force: FloorMove.billThen() over billNow(), 1 when there is no bill. */
    public static double wageBillMoveAt(Game g, double floor) {
        FloorMove move = floorMoveAt(g, floor);
        return move.billNow() > 0 ? move.billThen() / move.billNow() : 1;
    }

    /**
     * What a full-time job at the floor takes home over what living alone costs (WG1): the cash floor less the payslip's share at the lowest band (the wage tax and
     * the three premiums, TaxPolicy.payslipShare()) over HouseholdAccounts.costOfLivingAlone(). Under 1 the floor alone does not carry a person; 0 when living alone costs nothing.
     */
    public static double floorJobCover(Game g) {
        double cost = g.getHouseholds().costOfLivingAlone();
        if (cost <= 0) return 0;
        double takeHome = g.getLabourMarket().cashMinimumWage() * (1 - g.getEconomyManager().getTaxPolicy().payslipShare(WageBand.values()[0]));
        return takeHome / cost;
    }

    /**
     * What the city's own staff - teachers, doctors and nurses, and the research posts its grants buy (R3b: city-paid jobs, EconomyManager.getResearchPayroll())
     * - cost a month at today's wages: the figure cityPayrollAt() moves, and the one a screen sets a floor's effect against, so that at the floor in force the two
     * are equal. A city with no post held has no research payroll and this is what it was.
     */
    public static double cityPayroll(Game g) {
        return g.getEducation().getPayroll() + g.getHealthcare().getPayroll() + g.getEconomyManager().getResearchPayroll();
    }

    /**
     * What the city's own staff - teachers, doctors and nurses, and the research posts its grants buy (R3b) - would cost a month once wages have walked to a real
     * floor at `floor` (WG1): cityPayroll() plus what the staff's pay moves by, job by job - the three sums the month makes (BuildingManager.getCategoryPayroll() for
     * EDUCATION and HEALTHCARE as Game's care and schools steps call it, Research.payroll() for each field with posts as settleResearchBill() does) taken at every job's
     * target at `floor`, less the same at every job's target at the floor in force. So at the floor in force it is cityPayroll() exactly, and a floor that reaches none
     * of the staff's jobs (it lifts only the wages under it) moves it by nothing. Both floors as the dial holds them (floorCappedAt(), REV-WGB1).
     */
    public static double cityPayrollAt(Game g, double floor) {
        double[] now = targetsAt(g, floorCappedAt(g, g.getLabourMarket().getMinimumWage()));
        double[] then = targetsAt(g, floorCappedAt(g, floor));
        return cityPayroll(g) + (staffPay(g, then) - staffPay(g, now));
    }

    /** The city's staff's pay a month at `wage` a job type: the schools', the care's and the research posts', today's posts, at the fills the month's own sums use. */
    private static double staffPay(Game g, double[] wage) {
        double[] fill = g.getPopulationManager().getJobFillRate();
        double[] researchFill = g.getResearchFill();
        if (researchFill == null) researchFill = fill;
        double pay = g.getBuildingManager().getCategoryPayroll(BuildingType.EDUCATION, wage, fill)
                + g.getBuildingManager().getCategoryPayroll(BuildingType.HEALTHCARE, wage, fill);
        for (ResearchCatalog.Field f : ResearchCatalog.Field.values()) {
            int posts = g.getResearch().posts(f);
            if (posts > 0) pay += Research.payroll(f, posts, wage, researchFill);
        }
        return pay;
    }

    /* =====================================================================
       THE PROMISES, THE CLINIC AND THE SCHOOLS
       ===================================================================== */

    /**
     * What the promises cost the treasury in a month, net of what they
     * collect: the pension's gap, the sectors kept alive, EI past its
     * premiums, the students' grants and - since 0.7.43 - the food vouchers
     * paid at the month's sale - the Policy tab's PROMISES, which
     * the screen summed itself until 0.7.36. NOT the school subsidy, which
     * that sum held (the Policy spec's B17, D13): the tuition the city waives
     * is revenue it does not collect (Education.getSubsidy()), not money out
     * of the treasury.
     */
    public record Promises(double pensionGap, double eiPastPremiums, double subsidies, double grants,
                           double foodAssistance) {
        public double total() { return pensionGap + eiPastPremiums + subsidies + grants + foodAssistance; }
    }

    /** ...this month's. */
    public static Promises promises(Game g) {
        EconomyManager em = g.getEconomyManager();
        return new Promises(em.getPensionShortfall(), Math.max(0, em.getEiBenefits() - em.getEiPremiums()),
                g.getTotalSubsidyPaid(), em.getStudentGrants(), em.getFoodAssistance());
    }

    /**
     * What the food vouchers would have cost at the last sale at a dial of
     * the caller's (0.7.43): each eligible household's voucher at that share
     * of its baskets at the price that sale charged, up to the baskets it got
     * - HouseholdBalance.foodAssistanceAt(). Against the baskets of the sale
     * that has happened: a voucher bids, so the baskets would have moved too.
     *
     * AT THE PRICE THE SALE CHARGED since 0.7.45 (Retail.getChargedPrice()),
     * not the shelf as the bottom of the month repriced it: the vouchers were
     * struck at that price, so at the city's own dial this is what the month
     * paid, to the bit (HouseholdBalance.getFoodAssistancePaid()) - the house
     * rule for a dial card's rows at rest.
     */
    public static double foodAssistanceAt(Game g, double share) {
        return g.getHouseholdBalance().foodAssistanceAt(share, lastSalePrice(g));
    }

    /** ...and the households a voucher would go to at that price, at any dial over 0. */
    public static double foodAssistanceHouseholds(Game g) {
        return g.getHouseholdBalance().householdsEligibleForFoodAssistance(lastSalePrice(g));
    }

    /** ...the same at a dial of the caller's (0.7.45): none at 0, every eligible household at any dial over it. */
    public static double foodAssistanceHouseholdsAt(Game g, double share) {
        return share > 0 ? foodAssistanceHouseholds(g) : 0;
    }

    /** ...and the baskets the vouchers would have paid for at it (0.7.45): foodAssistanceAt() over the price. */
    public static double foodAssistanceBasketsAt(Game g, double share) {
        return g.getHouseholdBalance().foodAssistanceBasketsAt(share, lastSalePrice(g));
    }

    /** The price a basket was charged at the last sale, which the vouchers were struck at (Retail.getChargedPrice()). */
    public static double lastSalePrice(Game g) {
        return g.getSectors().retail().getChargedPrice();
    }

    /** What the treasury paid towards care this month: the service's cost less the fees it collected, the funerals' and the health premium (the Health page's "the treasury's share"). */
    public static double careTreasuryShare(Game g) {
        Healthcare care = g.getHealthcare();
        return care.getGrossCost() - care.getTreatmentFees() - care.getFuneralFees()
                - g.getEconomyManager().getHealthPremiums();
    }

    /** Cost of covering eligible patients at the proposed fee, on this month's places. */
    public static double careWaiverCost(Game g, TaxPolicy policy) {
        return careWaiverCost(g, policy.getHealthFeeScale(), policy.isCareFeeWaiver());
    }

    public static double careWaiverCost(Game g, double feeScale, boolean waive) {
        return waive ? g.getHealthcare().waiverCostAt(feeScale) : 0;
    }

    /** Patient fees at full service, with the city paying the waived portion (B13). */
    public static double patientFeesAt(Game g, double feeScale) {
        Healthcare care = g.getHealthcare();
        return care.treatmentFeesAtOne() * Math.max(0, feeScale)
                - careWaiverCost(g, feeScale, g.getEconomyManager().getTaxPolicy().isCareFeeWaiver());
    }

    /** The treasury's share at full service on both sides of a fee or premium change. */
    public static double careTreasuryShareAt(Game g, double feeScale, double premiumRate) {
        Healthcare care = g.getHealthcare();
        return care.getGrossCost() - patientFeesAt(g, feeScale) - care.getFuneralFees()
                - g.getEconomyManager().premiumAt(premiumRate);
    }

    /**
     * What a place on a course costs a family as a share of a month's wage at
     * a tuition scale and a city share of the caller's: the fee at the scale,
     * less the share, over the best wage somebody who could take the course
     * earns (the unskilled job for a course anybody can take). Education
     * .MAX_BURDEN is where nobody enrols. 0 where nobody earns.
     */
    public static double schoolBurden(Game g, EducationType kind, double scale, double share) {
        LabourMarket m = g.getLabourMarket();
        WageBand from = kind.requires();
        double wage = from == null ? m.getWage(JobType.NO_DIPLOMA) : m.bestWageIn(from);
        double pocket = g.getEducation().feeAtOne(kind) * Math.max(0, scale) * (1 - Math.max(0, Math.min(1, share)));
        return wage > 0 ? pocket / wage : 0;
    }

    /** The fields' ground on the property roll under a policy (the farmland relief, T15): today's land price on the share the policy assesses. */
    public static double farmlandOnRoll(Game g, TaxPolicy p) {
        Sector fields = g.getSectors().byKey(Sectors.AGRICULTURE);
        if (fields == null) return 0;
        return g.getEconomyManager().landValueOf(fields) * p.assessedLandShare(Sectors.AGRICULTURE);
    }

    /** ...and the tax a month the relief forgoes on the rest of it, at the fields' own monthly rate. */
    public static double farmlandForgone(Game g, TaxPolicy p) {
        Sector fields = g.getSectors().byKey(Sectors.AGRICULTURE);
        if (fields == null) return 0;
        return g.getEconomyManager().landValueOf(fields) * (1 - p.assessedLandShare(Sectors.AGRICULTURE))
                * p.effectiveMonthlyPropertyRate(Sectors.AGRICULTURE);
    }

    /** What EI and the grants take from the treasury a month at a premium and a benefit rate of the caller's: the pool's bill at the rate and the grants, less the premiums off the wage bill. */
    public static double eiTreasuryAt(Game g, double premiumRate, double benefitRate) {
        EconomyManager em = g.getEconomyManager();
        return g.getUnemployment().benefitsAt(benefitRate) + em.getStudentGrants() - em.premiumAt(premiumRate);
    }

    /**
     * What the promises the opening sets would cost the treasury a month under a policy, every dial of it together (UX23, Checks to
     * settle 1): the pension's gap, EI past its premiums (promises()' rule, at the rate and premium of the policy) and the food
     * vouchers at the last sale. A dial staged alone is not this: the contribution is what covers the pension that another dial
     * sets, so each is read under the policy with the whole staged set on it. Read-only.
     */
    public static double promisesCostUnder(Game g, TaxPolicy p) {
        EconomyManager em = g.getEconomyManager();
        return pensionGapUnder(g, p) + Math.max(0, g.getUnemployment().benefitsAt(p.getEiBenefitRate()) - em.premiumAt(p.getEiPremiumRate()))
                + foodAssistanceAt(g, p.getFoodAssistance());
    }

    /** ...and what the pension contribution and the EI premium raise for them off the wage bill under it. Read-only. */
    public static double promisesRaisedUnder(Game g, TaxPolicy p) {
        EconomyManager em = g.getEconomyManager();
        return em.contributionsAt(p.getContributionRate()) + em.premiumAt(p.getEiPremiumRate());
    }

    /** The pension's gap under a policy: the pensions at its rate less the contributions at its rate off the wage bill - getPensionShortfall()'s rule (M3, M4). */
    public static double pensionGapUnder(Game g, TaxPolicy p) {
        EconomyManager em = g.getEconomyManager();
        return Math.max(0, em.pensionsPaidUnder(p) - em.contributionsAt(p.getContributionRate()));
    }

    /** ...and what the contributions cover of the pensions under it - getPensionCoverage()'s rule; 1 with nothing owed. */
    public static double pensionCoverageUnder(Game g, TaxPolicy p) {
        EconomyManager em = g.getEconomyManager();
        double owed = em.pensionsPaidUnder(p);
        return owed > 0 ? em.contributionsAt(p.getContributionRate()) / owed : 1;
    }

    /**
     * What one pensioner household would have to spend under `after` (M11):
     * the retired row, whose income is the pension bill, with the bill moved
     * by what the dial's move would change it by at today's seniors -
     * HouseholdBalance.disposableWithRowMoved(). The DIAL's move, so at the
     * city's own policy it is the household's ledger to the bit (its bill was
     * struck a few seniors ago, and the difference is no decision). A pension
     * applied since the month was struck reaches the ledger when the next
     * month runs; until then the "before" is the month the household had.
     */
    public static double pensionerHasUnder(Game g, TaxPolicy after) {
        EconomyManager em = g.getEconomyManager();
        return g.getHouseholdBalance().disposableWithRowMoved(HouseholdAccounts.RETIRED,
                em.pensionsPaidUnder(after) - em.getPensionsPaid());
    }

    /* =====================================================================
       THE FUND'S WITHDRAWAL (0.7.48, C2)
       ===================================================================== */

    /**
     * What the fund's withdrawal would pay the treasury next month at a dial
     * of the caller's, on the fund as it stands: the due; what its cash
     * would pay of it; the rest - over the default sold from its market book
     * (toSell), at or under it not paid (unpaid); and what it would be worth
     * in a year earning nothing.
     */
    public record Withdrawal(double due, double fromCash, double toSell, double unpaid, double yearOn) { }

    /**
     * ...struck as TreasuryFund.payTransfer() strikes it: the due at the
     * rate's whole steps on the value after last month's toRaise
     * (TreasuryFund.valueAfterToRaise(value)) and the idle cash
     * (Game.fundIdleCash(), RB1, RB2) - TreasuryFund.dueAt(), which is
     * Game.fundTransferDue() at the dial in force, to the bit; its cash
     * after what last month's sale still owes (getToRaise()), which the top
     * of the month pays first - the idle cash is read on the cash after it
     * too (Game.fundIdleCash(), RB1-R); and the value times (1 - the rate) to the
     * twelfth, a year of withdrawals with nothing earned - the idle cash
     * in it at the larger of the rate and IDLE_TRANSFER_SHARE, as the due
     * takes it, and the rest at the rate. Prices, dividends
     * and what the book takes of a sale all move it by the month's top.
     */
    public static Withdrawal fundWithdrawalAt(Game g, double rate) {
        TreasuryFund f = g.getFund();
        double value = f.valueAfterToRaise(g.fundValue());
        int steps = TreasuryFund.stepsFor(rate);
        double idle = g.fundIdleCash();
        double due = TreasuryFund.dueAt(steps, value, idle);
        double cash = Math.max(0, f.getCash() - Math.max(0, f.getToRaise()));
        double fromCash = Math.max(0, Math.min(due, cash));
        boolean sells = steps > TreasuryFund.DEFAULT_WITHDRAWAL_STEPS;
        // ...the idle cash held to 0 and the fund's value, as dueAt() holds it.
        double i = idle > 0 ? Math.min(idle, value) : 0;
        double w = steps * TreasuryFund.WITHDRAWAL_STEP;
        double yearOn = !(value > 0) ? 0
                : !(i > 0) ? value * Math.pow(1 - steps * TreasuryFund.WITHDRAWAL_STEP, TreasuryFund.YEAR_MONTHS)
                : (value - i) * Math.pow(1 - w, TreasuryFund.YEAR_MONTHS)
                        + i * Math.pow(1 - (steps > 0 ? Math.max(w, TreasuryFund.IDLE_TRANSFER_SHARE) : 0), TreasuryFund.YEAR_MONTHS);
        return new Withdrawal(due, fromCash, sells ? due - fromCash : 0, sells ? 0 : due - fromCash, yearOn);
    }

    /* =====================================================================
       ZONING (0.7.107, batch Z1; the project's spec-zoning.md 4)

       Zoning's dials before and after, as every dial's: a staged Zoning
       (Zoning.copy() with the dial moved) read against the land as it stands
       (LandManager.heldUnder(), groundUnder()), and the same read of the
       city's own the "before". A zone: what it holds, what that ground would
       fetch at the going price - what it keeps from everyone else - the
       price the city gives up selling it at the zone's share, and the
       property tax a month its assessment forgoes on the ground built in it.
       The law: the forest's three kinds, the ground left free for anyone,
       the wood it keeps standing for ever and the wood that may be cut -
       Forestry's crews on it are I9's (materials). The zone's tax rows are
       the sector's own offsets, previewed where they always were (taxTake()).
       ===================================================================== */

    /**
     * One zone under a zoning, on the land as it stands: its size and what
     * its sector has built in it, square feet; what it holds of the free
     * ground; its price share; the held ground at the going price; the price
     * given up selling that at the zone's share; and the property tax a month
     * forgone on the ground built in it (Z4) - all nothing for a sector with
     * no zone.
     */
    public record ZoneAt(String sector, double sizeSqFt, double usedSqFt, double heldSqFt, double priceShare,
                         double heldAtGoingPrice, double priceGivenUp, double taxRelief) { }

    /** ...struck from LandManager.heldUnder() and the roll's rule: the relief is the zone's built ground (never more than the sector stands on) at the roll's price less the zone's, on the share the roll carries, at the sector's own monthly rate - at the city's own zoning, getAssessedValue()'s difference to the bit's rounding. */
    public static ZoneAt zoneAt(Game g, Zoning z, String sector) {
        LandManager land = g.getLandManager();
        Zoning.Zone zone = z == null ? null : z.zone(sector);
        if (zone == null) return new ZoneAt(sector, 0, 0, 0, 1, 0, 0, 0);
        double going = land.getPricePerSqFt();
        double held = land.heldUnder(z, sector);
        EconomyManager em = g.getEconomyManager();
        TaxPolicy p = em.getTaxPolicy();
        double built = Math.min(g.getBuildingManager().getLandSqFtBySector(sector), zone.usedSqFt());
        double relief = built * em.getLandPricePerSqFt() * (1 - zone.priceShare())
                * p.assessedLandShare(sector) * p.effectiveMonthlyPropertyRate(sector);
        return new ZoneAt(sector, zone.targetSqFt(land.getLinkedOwnedSqFt()), zone.usedSqFt(), held, zone.priceShare(),
                held * going, held * going * (1 - zone.priceShare()), relief);
    }

    /** What a staged zoning would change in the property tax a month: every zone's relief at the city's own zoning less at the staged one's. */
    public static double zoningTaxChange(Game g, Zoning after) {
        Zoning live = g.getZoning();
        double moved = 0;
        for (String key : Sectors.KEYS) moved += zoneAt(g, live, key).taxRelief() - zoneAt(g, after, key).taxRelief();
        return moved;
    }

    /**
     * The forest law under a zoning, on the land as it stands: the
     * protected, working and open forest and the ground free for anyone,
     * square feet; the wood it keeps standing for ever and the wood that may
     * be cut, cubic metres; and the share of the forest's full stock it keeps
     * standing - where the forest settles under the law (spec-zoning 3.3).
     */
    public record ForestAt(double protectedSqFt, double workingSqFt, double openSqFt, double freeForAnyone,
                           double protectedWood, double cuttableWood, double standsForEver) { }

    /** ...struck by LandManager.groundUnder(). */
    public static ForestAt forestAt(Game g, Zoning z) {
        LandManager land = g.getLandManager();
        LandManager.GroundUnder u = land.groundUnder(z);
        double full = land.getOwnedAmount(Resource.FOREST);
        return new ForestAt(u.protectedSqFt(), u.workingSqFt(), u.openSqFt(), u.freeForAnyone(), u.protectedWood(),
                u.cuttableWood(), full > 0 ? u.protectedWood() / full : 0);
    }

    /* =====================================================================
       THE RULE'S STRICTNESS (0.7.52)
       ===================================================================== */

    /**
     * What the rule would do at one step of the strictness dial, at the
     * city's target: the step; what it aims at, in words
     * (DebtManager.aimWords(): "aims under 2.0%, at 1.0%", "acts only past
     * 4.0% (or under 2.0%)"); the rate it sets on target; and its advice at
     * this year's inflation, inside the dial - NaN before there is a year of
     * prices to read.
     */
    public record RuleAt(DebtManager.Strictness step, String aims, double onTarget, double advised) { }

    /** ...struck by DebtManager.ruleRate() and advisedPolicyRate() at that step; at the step in force, the rule's own to the bit. */
    public static RuleAt ruleAt(Game g, DebtManager.Strictness step) {
        DebtManager m = g.getDebtManager();
        PriceIndex px = g.getPriceIndex();
        double target = m.getInflationTarget();
        return new RuleAt(step, DebtManager.aimWords(target, step), DebtManager.ruleRate(target, target, step),
                px.hasRate() ? m.advisedPolicyRate(px.ruleInflation(), step) : Double.NaN);
    }

    /* =====================================================================
       THE LENDING RULES (HO4)

       What a set of the city's lending rules (CreditRules) would make of a
       card and of a first home at today's policy rate, by the model's own
       arithmetic: the bank's card rate under the cap (Bank.cardRate()), the
       share of a balance the minimum asks at it (Bank.minimumShare(), the
       arrears line's divisor), and the underwriting of a home bought with
       the smallest down payment the rules allow (HomeLoan.tier(), the
       kernel's terms). At the rules in force these are the month's own.
       ===================================================================== */

    /**
     * cardRate: the card's rate a year for a holder who owes nothing (its own months owed add RISK_SLOPE, under the same cap);
     * minimumShare: the share of a balance due each month at that rate; down: the smallest down payment a buyer may make
     * (a DOWN_TIERS step, CreditRules.firstTier()); insured: whether a loan with it is insured; premium: the insurance premium
     * as a share of the base loan (CMHC's schedule, and its surcharge past SURCHARGE_PAST_MONTHS); cashAtClosing: the down
     * payment and the closing tax as a share of the price; mortgageRate: the bank's posted rate on such a loan; stressRate:
     * the rate GDS and TDS test it at; loanToIncome: the largest such loan the two tests pass, in years of gross income, the
     * home's tax, heat and fees and every other debt aside; tdsRoom: the share of gross income the buyer's other debt
     * payments may take before they cut that loan (TDS less GDS, never under 0).
     */
    public record Credit(double cardRate, double minimumShare, double down, boolean insured, double premium,
                         double cashAtClosing, double mortgageRate, double stressRate, double loanToIncome, double tdsRoom) { }

    /** A buyer with a gross and a take-home of 1 a month and nothing else to pay, and a home of price 1 that costs nothing to keep: the kernel's terms per unit. */
    private static final HomeLoan.Buyer UNIT_BUYER = new HomeLoan.Buyer(1, 1, 0, 0, 1, 0, 0);
    private static final HomeLoan.Offer UNIT_HOME = new HomeLoan.Offer(1, new HomeLoan.Carry(0, 0, 0, 0, 0));

    /** ...under these rules, at the policy rate in force. The kernel's GDS and TDS multiples are linear in the price, so the largest loan is the unit loan over the larger of them. */
    public static Credit creditAt(Game g, CreditRules r) {
        double policy = g.getDebtManager().getPolicyRate();
        Bank bank = g.getBank();
        double card = bank.cardRate(policy, r);
        double down = HomeLoan.DOWN_TIERS[r.firstTier()];
        boolean insured = HomeLoan.insured(down);
        double rate = bank.homeMortgageRate(policy, insured);
        HomeLoan.Tier t = HomeLoan.tier(UNIT_BUYER, UNIT_HOME, rate, down, r);
        double income = Math.max(t.gdsIncome(), t.tdsIncome());
        return new Credit(card, Bank.minimumShare(card, r.cardMinimum()), down, insured,
                HomeLoan.premiumRate(down, r.amortizationMonths()), t.savings(), rate, rate + r.stressAdd(),
                income > 0 ? t.loan() / income / 12 : 0, Math.max(0, r.tds() - r.gds()));
    }
}
