package ham.citybuildersim.sectors;

import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.BusinessInvestment;
import ham.citybuildersim.Formats;
import ham.citybuildersim.Game;
import ham.citybuildersim.Good;
import ham.citybuildersim.JobType;
import ham.citybuildersim.Sector;

import java.util.List;

/**
 * Somebody else's work, done here, paid for from outside.
 *
 * WHY (2026-09-12). Jerus, on why the city plateaus: every job-creating sector
 * in the game is either a DOMESTIC SERVICE whose demand is the population
 * itself - retail, real estate, construction, healthcare, education, and they
 * scale WITH people so they cannot lead them - or the ONE TRADABLE CHAIN of
 * ore to steel, which geology gates. Once the domestic sectors are saturated
 * and the ore is out, nobody in the city can pay for what another worker would
 * produce. That is the wall, and it sits at eight hundred to fourteen hundred
 * people past their twelve months of EI in every seed.
 *
 * There are exactly three ways out: sell something to foreigners, replace an
 * import, or have the government employ people. Inventing occupations is none
 * of them - a sector only breaks the stalemate if its output can LEAVE THE
 * CITY. This is the first one that does it with labour instead of a deposit.
 *
 * THREE RUNGS, one per rung of the education ladder, so that building a
 * university finally has a payoff other than staffing a hospital:
 *
 *   Contact Centre                support work       mostly unskilled
 *   Shared Services Centre        back-office work   diploma and college
 *   Engineering Services Office   engineering work   licensed engineers, GATED
 *
 * THE MECHANISM IS ALREADY BUILT, which is the best thing about it. An
 * export-only BAND good clears at its FLOOR - there is no local demand to lift
 * it off the bottom - so revenue per seat is fixed by the world and the wage
 * bill is the entire constraint. Which makes the sector self-limiting with no
 * new rule: it hires, the labour market walks that band's wage up on
 * clamp(tightness^0.5, .70, 4.0), unit cost rises, the expansion test
 * (profit >= interest * 1.25) fails, and twenty-four months of losses sheds
 * plant. BusinessInvestment.runningCostOf() already prices a prospective
 * building's payroll at TODAY's wages, so the brake needs no wiring at all.
 *
 * And because the world's price arrives THROUGH THE EXCHANGE RATE, a weak
 * currency wins the city contracts and a strong one kills the sector. That is
 * offshoring, and it is the model working rather than a special case. Rising
 * wages also draw migrants, who add supply, which relieves tightness - so the
 * equilibrium is a BIGGER CITY, which is the entire point of the batch.
 *
 * NO CEILING ON THE WORLD'S APPETITE, per Jerus. The research says the raw wage
 * gap that drives relocation is ten to one but the realised saving is only
 * 45-55%, because telecom, management and attrition eat the rest - so work
 * actually moves at about a 2x loaded-cost ratio, not a wage ratio. The game
 * does not need that separately: the world price already embeds what a client
 * will pay, so local loaded cost crossing it IS the threshold, expressed as a
 * price. What would falsify the design is a seed where this sector employs a
 * third of the workforce and the wage never moves.
 *
 * Calibrated on Nova Scotia's own call-centre decade, which is also the best
 * evidence the shape is right: 3,700 jobs across 13 centres in 1999, 15,693
 * across 53 by 2007 - about 296 seats a centre and 3.5% of provincial
 * employment - landed with roughly $8,800 a job of payroll rebates, paying
 * $8.50-10.50 an hour where one steelworker went from $16 to $8.75, and then
 * shedding two thousand jobs to the Philippines and India inside a decade.
 * Boom and bleed, documented. See claude/business-services.md.
 *
 * AND THE CITY'S OWN UPKEEP IS BOUGHT OF IT (HL1, 2026-11-11): the treasury's
 * care, school, research, safety and transit upkeep and the bank's operating
 * cost are work billed to this sector, which imports the share of it a sector
 * of its kind imports (sellUpkeep() for the services', sellBankUpkeep() for
 * the bank's, on a line of its own; UPKEEP_IMPORTED).
 */
public final class BusinessServices extends Sector {

    public BusinessServices() {
        super("Business Services", "Business Services", BuildingType.BUSINESS_SERVICES);
        makes(Good.SUPPORT_WORK);
        makes(Good.BACK_OFFICE_WORK);
        makes(Good.ENGINEERING_WORK);
        blurb("Sells months of its people's work to clients who are not here - support "
                + "desks, back offices, engineering drawings. It needs no ore and almost "
                + "no ground, only people, so it is the one sector that can grow before "
                + "the city does. The world sets the price; the wage bill decides whether "
                + "it is worth doing. A strong currency closes it.");
    }

    /** Seats of every kind, staffed or not - the sector in one number. */
    public double getSeats() {
        return getCapacity(Good.SUPPORT_WORK)
                + getCapacity(Good.BACK_OFFICE_WORK)
                + getCapacity(Good.ENGINEERING_WORK);
    }

    /**
     * What a seat-month of each kind fetches in the city's own money.
     *
     * The export price, through the exchange rate - which is why this number
     * falls when the currency strengthens and the sector dies without anything
     * having changed about the city.
     */
    public double priceOfSeat(Good g) {
        return markets == null ? 0 : Math.max(0, markets.get(g).netExportPrice());
    }

    /**
     * Payroll as a share of revenue, at the wages the city is paying now.
     *
     * The single number that says whether this sector has a future here. Real
     * contact centres run 67-70%, real shared-services 64-65%, real engineering
     * consultancies about 60-65%. Past 100% the sector is shedding.
     */
    public double payrollShare() {
        // Against what it ACTUALLY billed, not against capacity times price. The
        // first version divided by nameplate and read 69% on a sector whose
        // payroll was 95% of its revenue - the seats it could not staff were
        // counted as earning. A ratio that flatters is worse than no ratio.
        double revenue = statement().revenue;
        return revenue > 0 ? statement().payroll / revenue : 0;
    }

    /* ------------------------------------------------------------------ plan */

    /**
     * Overridden for the same reason Mining and Heavy Industry override it: the
     * generic planner forecasts from LOCAL demand, and BusinessInvestment says
     * so in its own header - "the world is not demand". An export-only good's
     * local demand is zero for ever, so the generic path would decide output is
     * permanently ahead of it and never build anything.
     *
     * What gates it instead is the profit test the brake already applies, plus
     * the licence: a template the city cannot staff the core of is skipped
     * rather than ordered, because buildStack() would refuse it anyway and a
     * sector that keeps asking is a sector that never asks for anything else.
     *
     * NO CAP ON ORDERS, AND THE LICENCES ON SITE COUNT (BA1, 2026-11-02). The
     * sector held to one order on site (BusinessInvestment's cap, gone), so
     * its licence test never met a licence twice; it may now order every month
     * while earlier practices are on site, and a licence holder is "spare"
     * until a practice is staffed (PopulationManager.spareLicences()) - so a
     * test that did not count the licences the practices on site will need
     * would order a second practice on the licences the first is waiting for,
     * and a third. What the sector's own practices on site have asked for
     * comes off the spare licences. Staffing the posts is Sector.staffing()'s,
     * which counts the sector's posts on site as spoken for.
     */
    @Override
    public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game) {

        String sector = key();

        BuildingsTemplate best = null;
        double bestScore = 0;
        Staffing staffingHold = null;
        boolean sawLicenceWall = false;
        JobType wanted = null;
        double shortBy = 0;

        for (BuildingsTemplate t : buildings.getTemplatesBySector(sector)) {

            // A Research Lab's income is a prize, which the profit test below cannot see: investors order labs on their own (Game.considerLabs(), R4), never here.
            if (t.getResearches() != null) continue;

            JobType licence = t.getRequiresLicence();
            double lacking = licencesLacking(t, game);
            if (licence != null && lacking > 0) {
                sawLicenceWall = true;
                if (wanted == null || lacking < shortBy) {
                    wanted = licence;
                    shortBy = lacking;
                }
                continue;
            }

            // Every post fillable at MIN_STAFFABLE_TO_ORDER, and none in a band
            // nobody could fill (0.7.18; see Sector.staffing()).
            BusinessInvestment.OpeningOrder order = plans.order(this, t, 1);
            Staffing staffing = order.staffing();
            double staffable = staffing.share;
            if (!staffing.passes()) {
                staffingHold = Staffing.held(staffingHold, staffing);
                continue;
            }

            double cost = order.cashCost();
            if (cost <= 0) continue;
            // Still discounted as well as floored: the floor says whether any
            // of them is worth opening, the weight says which.
            double score = order.profit() * staffable / cost;
            if (score > bestScore) {
                bestScore = score;
                best = t;
            }
        }

        if (best == null) {
            if (sawLicenceWall && wanted != null) {
                return BusinessInvestment.Decision.no(sector, String.format(
                        "%,.0f more %s before a practice could open",
                        Math.ceil(shortBy), licenceLabel(wanted)));
            }
            if (staffingHold != null) {
                return BusinessInvestment.Decision.unstaffed(sector, staffingHold, staffingHold.why());
            }
            return BusinessInvestment.Decision.no(sector,
                    "the wage bill is above what the world pays for the work");
        }
        if (plans.plotsAvailableFor(best) < 1) {
            return BusinessInvestment.Decision.noLand(sector, plans.landReason(best));
        }
        return new BusinessInvestment.Decision(sector, best, 1,
                "work the world will pay more for than it costs to do here", true);
    }

    /**
     * A price taker with no stock: it shrinks on distress, not on a demand
     * reading. Same as Heavy Industry, and for the same reason - there is no
     * local demand series to compare capacity against.
     */
    @Override
    public double[] retirementDemandAndCapacity(Game game) { return null; }

    /**
     * "Twenty-four months of losses sheds plant", as the header says, and it
     * did not (AQ1): the shortfall desk lent the losses and nothing closed
     * until it refused, then everything closed in a year. Past one hundred
     * per cent of its billing the offices close while it is still lent.
     */
    @Override
    public boolean bleedsWhileLent() { return true; }

    /**
     * How many licences short of opening one of this template the city is (ASH3, finding 15): its own licensed posts at the
     * share Game.licencesNeededFor() holds the first of a kind to, and what the practices on site will ask for, less the
     * licences spare; nothing or less for a template that needs no licence or can open. plan()'s test, and licencesShort()'s.
     */
    private double licencesLacking(BuildingsTemplate t, Game game) {
        JobType licence = t.getRequiresLicence();
        if (licence == null) return 0;
        return game.licencesNeededFor(t, 1) + licencesOnSite(licence, game) - game.getPopulationManager().spareLicences(licence);
    }

    /**
     * The licences of this kind the sector waits on (ASH3, finding 15): what the practice nearest to opening is short of, or
     * nothing when one could open or none asks for the kind. A sector held for want of engineers is demand for the school that
     * makes them (CityNeeds.hires()), which the sector's posts alone never were: a practice that cannot open has no posts for
     * the school's graduates to be counted against.
     */
    public double licencesShort(Game game, JobType licence) {
        double nearest = 0;
        boolean seen = false;
        if (buildings == null) return 0;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(key())) {
            // Skipped as plan() skips them: a lab's licence is not a practice's.
            if (t.getResearches() != null || licence == null || t.getRequiresLicence() != licence) continue;
            double lacking = licencesLacking(t, game);
            if (!(lacking > 0)) return 0;
            nearest = seen ? Math.min(nearest, lacking) : lacking;
            seen = true;
        }
        return nearest;
    }

    /**
     * The licences of one kind this sector's practices on site will ask for
     * when they open (BA1, 2026-11-02): each one's licensed posts at the share
     * Game.licencesNeededFor() holds the first of a kind to.
     */
    private double licencesOnSite(JobType licence, Game game) {
        return buildings.underConstructionBySector(key(),
                b -> b.getRequiresLicence() == licence ? game.licencesNeededFor(b, 1) : 0);
    }

    /**
     * A licence, in words, without reaching into the UI for it - a sector must
     * not depend on the screen that draws it.
     */
    private static String licenceLabel(JobType job) {
        if (job == null) return "licences";
        return switch (job) {
            case UNIV_HIGHTECH_ENG -> "engineering licences";
            case UNIV_DOCTOR       -> "medical licences";
            case UNIV_LAW          -> "law licences";
            case UNIV_FINANCE      -> "finance licences";
            default                -> "licences";
        };
    }

    /* ===== THE CITY'S UPKEEP (HL1, 2026-11-11) =====================================

       What the treasury pays for care, schools, research, safety and the
       transit system's upkeep, and what the bank pays to run, left the audited
       pools and reached nobody: 0.4-4.4% of GDP a year vanishing from the
       households' books' other side, a bill with no seller. It is bought of
       this sector now. The buyer pays exactly what it paid and when it paid it;
       the whole bill is this sector's other revenue the moment it is paid (as
       the old steel is the mills', sellOldMetal()), struck and banked at its
       next strike like any revenue, and the share of it a sector of its kind
       buys abroad (UPKEEP_IMPORTED) is booked as an imported service, so the
       audit's imports, the national accounts and the balance of payments see
       it with no line of their own. No extra payroll, no good, no market: it
       is work billed.

       THE SHARE IT KEEPS FOLLOWS THE SEATS (HL1-R, 2026-11-19). HL1 kept a
       quarter of the city's whole upkeep the moment one seat stood and none
       before: a cliff, a margin with no payroll or capacity behind it (the
       review's low). What this sector keeps is now what its seats can serve:
       a month of every seat at what the world pays for it (upkeepCapacity(),
       the figure the screen shows as price x seats), the bank's bill and the
       services' sharing it, up to the quarter the dial leaves it. Nobody
       here: all of it is bought abroad, as before. Seats for the whole
       quarter: the same quarter, to the bit. In between the kept share rises
       with the seats, and the rest of the bill is imported.

       That is true of the five services' upkeep, which is in G (the care,
       safety and schools' gross cost, the research and transit bills), so
       taking its imported share off GDP is right. The bank's share the money
       audit and the balance of payments see, the national accounts do not
       (HL1, 2026-11-11, the review's finding): the bank is not the government,
       so its operating cost is in no G, and nobody buys its output over a
       counter, so it is in no C; an import whose output is in no final term
       must not be taken off GDP, as the drivers' fuel is not (the accounts
       keep "the world's part of their fuel in neither C nor the imports").
       The bank's part is therefore booked on an input line of its own,
       BANK_UPKEEP_SUPPLIES, which EconomyManager.updateNationalAccounts()
       leaves out of its imports.
       ------------------------------------------------------------------- */

    /**
     * The share of the upkeep it sells the city's services and the bank that it buys abroad when its seats can serve all the rest, the kept
     * share being one less this and no more than what its seats can serve (HL1, HL1-R; measured 2026-11-11 on seeds 0 and 1, months 240-900:
     * the grocers import 0.75-0.78 of their inputs, the restaurants 0.73-0.77, the builders 0.62-0.80).
     */
    public static final double UPKEEP_IMPORTED = 0.75;

    /** The upkeep's name on its input line. */
    public static final String UPKEEP_SUPPLIES = "Upkeep supplies";

    /**
     * The bank's part of the upkeep on an input line of its own, because the national accounts keep it out of their imports: the bank's
     * output is in no term of GDP (HL1, 2026-11-11, the review's finding).
     */
    public static final String BANK_UPKEEP_SUPPLIES = "Bank upkeep supplies";

    /** Upkeep the city's five services have paid (care, schools, research, safety, transit), billed to this sector this month: other revenue now, the imported share its input. */
    public void sellUpkeep(double bill) {
        sellUpkeepOn(UPKEEP_SUPPLIES, bill);
    }

    /** What the bank paid to run this month, billed to this sector: other revenue now, the imported share its input on BANK_UPKEEP_SUPPLIES. */
    public void sellBankUpkeep(double bill) {
        sellUpkeepOn(BANK_UPKEEP_SUPPLIES, bill);
    }

    /** Emergency repairs and replacement services brokered abroad for households (HC1). */
    public void sellHouseholdEmergencies(double bill, double salesTaxRate) {
        if (!(bill > 0)) return;
        bookHouseholdServices(bill);
        // Sector sales tax is a share of the recorded receipt; imported VAT
        // is charged and credited back. Reserve that remittance from the bill.
        double tax = Math.max(0, Math.min(1, salesTaxRate));
        bookImportedService(HOUSEHOLD_SERVICES, bill * (1 - tax));
    }

    /**
     * What a month of its seats could bill at capacity, in the city's own money: every kind's seats at what the world pays for a seat-month
     * (priceOfSeat(), the price the screen shows). The most upkeep the sector can serve in a month, the bank's and the services' together
     * (HL1-R); nothing with no seats, and nothing while a strong currency leaves the work no price.
     */
    public double upkeepCapacity() {
        return getCapacity(Good.SUPPORT_WORK) * priceOfSeat(Good.SUPPORT_WORK)
                + getCapacity(Good.BACK_OFFICE_WORK) * priceOfSeat(Good.BACK_OFFICE_WORK)
                + getCapacity(Good.ENGINEERING_WORK) * priceOfSeat(Good.ENGINEERING_WORK);
    }

    /**
     * What of the upkeep billed since the last strike it has kept, read off the pending ledger it was booked on: the whole sold less the imported
     * lines (HL1-R). A save keeps both, so the month's share of its capacity already served is not a field of its own.
     */
    public double upkeepKept() {
        double imported = pending().otherInputs.getOrDefault(UPKEEP_SUPPLIES, 0.0)
                + pending().otherInputs.getOrDefault(BANK_UPKEEP_SUPPLIES, 0.0);
        return Math.max(0, pending().upkeepSold - imported);
    }

    /**
     * The one body of both: the whole bill is other revenue, and of it the share the seats cannot serve (or the dial's, if more) is booked as
     * an imported service on the line called {@code line}. What it keeps is the dial's quarter of the bill, no more than the room its capacity
     * has left this month (HL1-R; was: the whole quarter from one seat). The services' bill is paid first in the month and the bank's after.
     */
    private void sellUpkeepOn(String line, double bill) {
        if (!(bill > 0) || !Double.isFinite(bill)) return;
        double room = Math.max(0, upkeepCapacity() - upkeepKept());
        bookUpkeepSold(bill);
        bookImportedService(line, Math.max(bill * UPKEEP_IMPORTED, bill - room));
    }

    /* ------------------------------------------------------------ the screen */

    @Override
    public List<Line> ownLines(Game game) {
        List<Line> lines = new java.util.ArrayList<>();
        if (game == null) return lines;
        Formats f = Formats.INSTANCE;

        lines.add(Line.head("What the world pays, a seat a month"));
        Good[] kinds = {Good.SUPPORT_WORK, Good.BACK_OFFICE_WORK, Good.ENGINEERING_WORK};
        double seats = getSeats();
        for (Good g : kinds) {
            double held = getCapacity(g);
            if (held <= 0) continue;
            lines.add(Line.of(g.label(), f.amount(priceOfSeat(g)) + " x " + f.count(held) + " seats"));
        }
        if (seats <= 0) {
            lines.add(Line.note("Nothing standing. This is the only sector whose customer is not "
                    + "in the city, so it can hire before the city has grown - but only while "
                    + "the wage bill stays under what the work fetches abroad."));
            return lines;
        }

        double share = payrollShare();
        Line.Tone tone = share <= 0 ? Line.Tone.MUTED
                : share < .80 ? Line.Tone.GOOD
                : share < 1.0 ? Line.Tone.WARN
                : Line.Tone.BAD;
        lines.add(Line.head("Whether it has a future here"));
        lines.add(Line.of("Wages, as a share of what the work fetches", f.pct(share), tone));
        if (share >= 1.0) {
            lines.add(Line.note("The city costs more than the work is worth. Nothing about the "
                    + "clients has changed - either wages here have risen or the currency has, "
                    + "and this is what closes a contact centre in life too."));
        } else if (share >= .80) {
            lines.add(Line.note("Thin. Real contact centres run about seventy percent and real "
                    + "engineering practices about sixty; past one hundred the offices start "
                    + "closing."));
        }
        return lines;
    }

    /** Its formal statements' format (0.7.74, spec-sector-statements 4.6): a service, read by its revenue a worker. */
    @Override
    public ham.citybuildersim.SectorStatements.Format statementFormat() { return ham.citybuildersim.SectorStatements.Format.CARRIERS; }
}
