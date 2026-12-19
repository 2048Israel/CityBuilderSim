package ham.citybuildersim;

/**
 * The city's residents, treated as one household.
 *
 * Every other participant in this economy had books before this: shops, mills,
 * landlords, builders, the utilities, the city itself. The people did not, even
 * though they are the largest single flow in the game - they earn every wage
 * paid and they are the customer at the other end of every rent cheque and
 * every till.
 *
 * WHERE THE NUMBERS COME FROM
 *
 * Nothing here is estimated or re-derived. Wages are the figure PopulationManager
 * already computes for filled jobs; the wage tax is what the city already
 * collects; rent and shopping are the two halves of consumption that
 * NationalAccounts already measures, because the money households spend IS
 * consumption. Building this account is a matter of putting existing figures on
 * the other side of the ledger from the businesses that receive them.
 *
 * WHAT IT IS FOR
 *
 * It answers a question nothing else in the game could: can the people afford
 * to live here? Retail spending is currently driven by how many residents there
 * are rather than by what they earn - there is no budget constraint anywhere in
 * the model - so households CAN be made to spend more than they take home, and
 * that shortfall would be money appearing from nowhere. Now it is a visible
 * negative line rather than an invisible one.
 *
 * AND NOW, SEVEN SETS OF BOOKS
 *
 * The note that used to sit here said splitting residents into income groups was
 * "the obvious next step" and "a long way off". It is here: the city total, plus
 * one statement per pay tier and one for the retired, who have no tier because
 * they have no earner.
 *
 * NOTHING IN THE SPLIT IS ESTIMATED, which is the only reason it is worth having.
 * Wages come from the job mix by tier. The tax is the SAME banded calculation the
 * city collects, split rather than re-derived. Rent is charged per resident at a
 * uniform price, and shopping is driven by headcount, so allocating both by the
 * people living in each tier's households is exact arithmetic rather than an
 * apportionment.
 *
 * That last point is also the finding. Income across the tiers varies about
 * tenfold; rent and shopping per head do not vary at all, because nothing in the
 * model lets what a household earns affect what it spends. So the poorest tier
 * runs a deficit and the richest banks almost everything, and both are artefacts
 * of a missing budget constraint rather than results. The screen says so.
 */
public class HouseholdAccounts {

    /* --------------------------- this month --------------------------- */
    private double wages;
    private double wageTax;
    private double rent;
    private double shopping;

    /**
     * Pension contributions off the workers, and pensions in to the retired.
     *
     * Two flows in opposite directions between the same two parties, and they
     * must NOT be netted into one line. A worker seeing 5.95% gone from their
     * pay and a pensioner seeing money arrive are different facts about
     * different households, and the whole point of splitting these books by tier
     * was to stop facts about one group being averaged into another.
     */
    private double contributions;
    private double pensions;

    /*
     * THE PEOPLE OUTSIDE THE FAMILIES (2026-09-11): the EI premium off every
     * wage, the EI benefit to the out of work, and the grant to the students.
     * Two flows in opposite directions again, and kept apart for the reason
     * the pension lines are.
     */
    private double eiPremiums;
    private double eiBenefits;
    private double studentGrants;

    /**
     * THE HEALTH PREMIUM (2026-09-19): a share of every wage into the
     * treasury, employee side, in the EI premium's shape. Jerus: "the option
     * to make it an obligatory insurance payment system". Zero until the
     * player sets one, and a save from before it reads zero.
     */
    private double healthPremiums;

    /**
     * The month's EI and grants, from the same figures the treasury books -
     * set before update() or refresh(), which leave them as they are.
     */
    public void setOutsideMoney(double eiPremiums, double eiBenefits, double studentGrants) {
        setOutsideMoney(eiPremiums, eiBenefits, studentGrants, 0);
    }

    /** ...and the health premium beside them, from the figure the treasury books (2026-09-19). */
    public void setOutsideMoney(double eiPremiums, double eiBenefits, double studentGrants,
                                double healthPremiums) {
        this.eiPremiums = Math.max(0, eiPremiums);
        this.eiBenefits = Math.max(0, eiBenefits);
        this.studentGrants = Math.max(0, studentGrants);
        this.healthPremiums = Math.max(0, healthPremiums);
    }

    /*
     * THE OUT OF WORK AT A FAMILY'S TABLE (HF1): of the month's EI, the share paid to claimants who
     * live with another adult, and the out of work at the tables of each tier's households, which that
     * share is put on the tier rows by. Set beside setOutsideMoney(), every month and on the load path;
     * zero, as before HF1, until it is set: every claimant on the out-of-work row.
     */
    private double eiAtTableShare;
    private final double[] atTableByTier = new double[PayTier.values().length];

    /** The claimants' share at a family's table, and the out of work at the tables of each tier (HF1). */
    public void setOutOfWorkAtTables(double claimantShare, double[] outOfWorkByTier) {
        eiAtTableShare = Math.max(0, Math.min(1, claimantShare));
        java.util.Arrays.fill(atTableByTier, 0);
        if (outOfWorkByTier == null) return;
        for (int t = 0; t < atTableByTier.length && t < outOfWorkByTier.length; t++) atTableByTier[t] = Math.max(0, outOfWorkByTier[t]);
    }

    /** The out of work at the tables of a tier's households, as last set (HF1). */
    public double getOutOfWorkAtTable(PayTier tier) { return atTableByTier[tier.ordinal()]; }

    public double getEiPremiums()    { return eiPremiums; }
    public double getEiBenefits()    { return eiBenefits; }
    public double getStudentGrants() { return studentGrants; }

    /** What the people paid the treasury as health premium this month, off their wages. */
    public double getHealthPremiums() { return healthPremiums; }

    /*
     * FOOD ASSISTANCE (0.7.43): what the treasury paid toward the households'
     * groceries at the sale these books settle - the vouchers, up to the
     * baskets got (HouseholdBalance.allocateGroceries()) - in total and by
     * row, each row the cells that were paid. Outside money like EI, from the
     * figure the treasury paid, and set by Game before update() or refresh().
     *
     * IT IS NOT TAKE-HOME. The voucher reached each household's savings at
     * the till, so the waterfall already has it, and a household does not
     * move into a flat of its own on a food voucher: getDisposableIncome()
     * and getRowDisposable() leave it out, and the saving lines - what the
     * month left the households - count it.
     */
    private double foodAssistance;
    private final double[] rowFoodAssistance = new double[Household.ROWS];

    public void setFoodAssistance(double total, double[] byRow) {
        foodAssistance = Math.max(0, total);
        java.util.Arrays.fill(rowFoodAssistance, 0);
        if (byRow != null) {
            for (int r = 0; r < rowFoodAssistance.length && r < byRow.length; r++) {
                rowFoodAssistance[r] = Math.max(0, byRow[r]);
            }
        }
    }

    /* The display reads the last sale and settled board. The decisions that read getRowSaving()
       continue to use the earlier settlement, including its own voucher. */
    private HouseholdBalance ledgers;

    void setStatementLedgers(HouseholdBalance balance) { ledgers = balance; }

    // Only the display reads the reopened journal. The simulation keeps its own working fields.
    private HouseholdJournal reopened;
    private boolean missingDetail;

    public boolean hasDetail() { return !missingDetail; }

    public HouseholdJournal.Activity activity(Household c) {
        if (missingDetail) return null;
        return reopened == null ? HouseholdJournal.Activity.of(c) : reopened.activity(c.key());
    }

    public HouseholdJournal.City cityBooks() {
        if (missingDetail) return null;
        return reopened == null ? HouseholdJournal.City.of(this) : reopened.city();
    }

    public HouseholdJournal.Transfers transfers(FamilyModel families) {
        if (missingDetail || ledgers == null) return null;
        return reopened == null ? HouseholdJournal.Transfers.of(ledgers, families) : reopened.transfers();
    }

    private FeeParts charges(int row) {
        if (reopened != null) return reopened.rows().get(row);
        return new FeeParts(getRowHealthcare(row) + getRowTuition(row), getRowFares(row), getRowFuel(row),
                getRowInterest(row), getRowAccountFees(row), getRowHomeFuel(row), getRowParking(row), getRowPower(row));
    }

    HouseholdJournal journal(FamilyModel families) {
        if (missingDetail || ledgers == null) return null;
        // Even two saves straight after a load get separate maps of the same closing entries.
        var cells = new java.util.LinkedHashMap<String, HouseholdJournal.Activity>();
        for (Household c : ledgers.cells()) cells.put(c.key(), activity(c));
        var rows = new java.util.ArrayList<FeeParts>();
        for (int r = 0; r < ROWS; r++) rows.add(charges(r));
        return new HouseholdJournal(cells, rows, cityBooks(), transfers(families));
    }

    void restoreJournal(HouseholdJournal saved) {
        reopened = saved;
        missingDetail = saved == null;
        for (Household c : ledgers.cells()) {
            HouseholdJournal.Activity entry = activity(c);
            c.allocation = entry == null ? null : entry.allocation();
        }
    }

    private void beginStatement() {
        reopened = null;
        missingDetail = false;
    }

    /** What the treasury paid toward the households' groceries at the sale these books settle. */
    public double getFoodAssistance() { return foodAssistance; }

    /** ...and toward one row's. */
    public double getRowFoodAssistance(int row) { return rowFoodAssistance[row]; }

    /**
     * What the people paid the healthcare service this month.
     *
     * Fees and funerals together, on one line, because they are one bill from
     * the household's point of view - and because the alternative was to credit
     * the city with fee revenue and debit nobody, which is precisely the shape
     * of money-from-nowhere this account exists to make visible.
     */
    private double healthcare;
    private double tuition;
    private double interest;

    /* =====================================================================
       THE FARE (2026-09-16)

       WHAT THIS LINE IS FIXING, and it is not a car mechanic. Transit has been
       in the game since the modes went in, and the fare it charges has been
       CREDITED TO THE CITY AND DEBITED TO NOBODY the whole time: the money
       arrived in the treasury out of thin air, exactly the failure the note on
       the health fees in Game.syncHouseholdAccounts() says these books exist to
       catch, and exactly the failure that note says this codebase has produced
       before.

       WHY NOBODY SAW IT. Nothing had ever built a bus. The playtest advisor
       answered every jam with tarmac - the road throttle offered three roads
       and no transit - so four thousand months a seed, eight seeds a run, for
       as long as transit has existed, not one city ever carried a passenger.
       The first ensemble in which the advisor bought a Bus Network failed the
       money audit on all eight seeds within a few hundred months, and the
       residual was the fare to six decimals: 2,186 riders at $2.50 is $5.47,
       and the audit said 5.465207.

       A HARNESS CANNOT CHECK A THING NOBODY DOES. That is the useful half of
       this and it is worth more than the fix: a mechanic with no player is a
       mechanic with no test, however many assertions surround it.

       AND IT IS A FEE, NOT A PRICE, AS FAR AS THESE BOOKS GO. It sits with the
       health fee and the tuition rather than with the shopping - deducted
       before the food money is counted, split across the rows the way the
       clinic's fees are (by the rows that ride since 0.7.49: THE COMMUTE, BY
       ROW) - because that is what it is: a fixed monthly charge on everybody
       who rides.
       ===================================================================== */
    private double fares;

    /** What the city took in fares this month, told to the households who paid it. */
    public void setTransitFares(double paid) {
        this.fares = Math.max(0, paid);
    }

    public double getFares() { return fares; }

    /* ---------------------- THE COMMUTE, BY ROW (0.7.49) ----------------------
     * Who pays the fares and who the fuel. The fare followed people, every
     * row but the orphans and the prisoners - "the model has no per-row
     * ridership to be exact WITH", the split below said - so the retired,
     * the out of work and the students paid for buses they never rode. The
     * road counts its commuters by row now (HouseholdBalance.
     * commuteWorkersByRow(), and the cars they hold): Game tells these books
     * each row's riders and drivers, and the fares follow the riders and the
     * month's fuel (Motoring.getFuelBill()) the drivers. Within a row both
     * follow people, as the clinic's fee does. A caller that tells no riders
     * keeps the per-head split.
     */
    private double fuel;
    private final double[] riderWeight = new double[Household.ROWS];
    private final double[] driverWeight = new double[Household.ROWS];
    private final double[] rowFuel = new double[Household.ROWS];

    /** ...and the part of it the world was paid (0.7.62): the rest was the refiners', a sale on their statement. Not saved: the load re-tells it from Motoring. */
    private double fuelImports;

    /** The month's fuel bill, every litre of it imported, and each row's riders and drivers (any scale; only their shares are read). Before update() or refresh(). */
    public void setCommute(double fuelBill, double[] riders, double[] drivers) {
        setCommute(fuelBill, fuelBill, riders, drivers);
    }

    /** ...with the part of the bill the world was paid (0.7.62; Motoring.getFuelImports()), never more than the bill. */
    public void setCommute(double fuelBill, double fuelImported, double[] riders, double[] drivers) {
        this.fuel = Double.isFinite(fuelBill) ? Math.max(0, fuelBill) : 0;
        this.fuelImports = Double.isFinite(fuelImported) ? Math.max(0, Math.min(fuel, fuelImported)) : fuel;
        java.util.Arrays.fill(riderWeight, 0);
        java.util.Arrays.fill(driverWeight, 0);
        for (int r = 0; r < Household.ROWS; r++) {
            if (riders != null && r < riders.length && riders[r] > 0) riderWeight[r] = riders[r];
            if (drivers != null && r < drivers.length && drivers[r] > 0) driverWeight[r] = drivers[r];
        }
    }

    /** What the households paid for fuel this month: the refiners' shelf at its price and the world's at the import price (0.7.62); the drivers' petrol is this line and not in the shopping since PD1. */
    public double getFuel() { return fuel; }

    /** ...and what of it was paid to the world (0.7.62): all of it with no refinery. */
    public double getFuelImports() { return fuelImports; }

    /** ...and what this row paid of it. */
    public double getRowFuel(int row) { return rowFuel[row]; }

    /** The fares one person of the row paid this month: the row's fares over its people (the People page's cell panel). */
    public double rowFaresPerHead(int row) { return rowPeople[row] > 0 ? rowFares[row] / rowPeople[row] : 0; }

    /** ...and the fuel. */
    public double rowFuelPerHead(int row) { return rowPeople[row] > 0 ? rowFuel[row] / rowPeople[row] : 0; }

    /* ---------------------- THE HOMES' LAMP OIL AND COAL (R0c, 2026-11-05) ----------------------
     * What the homes paid Retail for the lamp oil and the coal stove's coal (HomeFuel, Retail.sellHomeFuel()):
     * a line of its own beside the drivers' fuel, in the expenses and paid out of the cells' cash where the
     * fuel is (Game.syncHouseholdAccounts(): the row's fees). It follows the DOORS the rent is split by
     * (rowDoors; a flat two families share has one stove), so the rows' parts add to the bill and an
     * orphan's or a prisoner's row, with no door, pays none. Told by Game before update() or refresh(), and
     * only while a share is set or a held sale or bill remains; it is 0 in every played city in R0c and the
     * expenses' sum is then the old sum to the bit (every term is added only when above 0). NOT SAVED:
     * nothing sets it in a played city yet, and R0e saves it when the form goes on.
     */
    private double homeFuel;
    private final double[] rowHomeFuel = new double[Household.ROWS];

    /** ...and the part of it Retail paid the world (Retail's own import, on its own books; the money audit's household import lines read none of it). Never more than the bill. */
    private double homeFuelImports;

    /** The month's home fuel bill and the part of it the world was paid, before update() or refresh(); a bill that is not above 0 (or not a number) reads 0. */
    public void setHomeFuel(double bill, double imported) {
        this.homeFuel = Double.isFinite(bill) ? Math.max(0, bill) : 0;
        this.homeFuelImports = Double.isFinite(imported) ? Math.max(0, Math.min(homeFuel, imported)) : 0;
    }

    /** What the households paid for lamp oil and coal this month. */
    public double getHomeFuel() { return homeFuel; }

    /** ...and what of it Retail paid the world. */
    public double getHomeFuelImports() { return homeFuelImports; }

    /** ...and what this row paid of it. */
    public double getRowHomeFuel(int row) { return rowHomeFuel[row]; }

    /** ...and what one door of the row paid of it (statementFor()). */
    public double rowHomeFuelPerDoor(int row) { return rowDoors[row] > 0 ? rowHomeFuel[row] / rowDoors[row] : 0; }

    /* ---------------------- THE BANK'S ACCOUNT FEE (0.7.7) ----------------------
     * A month's fee on every housed household (Bank, FEES), its own line on
     * these books beside the fees above. Set by row, from
     * HouseholdBalance.accountFeesByRow() - the same census, emptiness and
     * fee the cells are charged at when they settle - BEFORE update() or
     * refresh(), so the saving and the running total see it; updateByTier()
     * leaves the rows as they were set. Carried in the statement's state.
     */
    private double accountFees;
    private final double[] rowAccountFees = new double[Household.ROWS];

    /** What each row's households pay the bank in account fees this month. Null charges nobody. */
    public void setAccountFees(double[] byRow) {
        java.util.Arrays.fill(rowAccountFees, 0);
        accountFees = 0;
        if (byRow == null) return;
        for (int r = 0; r < Math.min(byRow.length, rowAccountFees.length); r++) {
            rowAccountFees[r] = Math.max(0, byRow[r]);
            accountFees += rowAccountFees[r];
        }
    }

    /** What the people were charged in account fees this month; what no savings paid of it the bank takes back (HouseholdBalance.Unpaid.ACCOUNT_FEE, HL2). */
    public double getAccountFees() { return accountFees; }
    public double getRowAccountFees(int row) { return rowAccountFees[row]; }

    private long population;
    private long workforce;
    private long jobsFilled;

    /**
     * Everything households have not spent, accumulated.
     *
     * Not a pot anyone can draw on - nothing in the game lets residents spend
     * savings, and it must not, because that money has no counterparty holding
     * it. It is a running total of the gap between what the people earned and
     * what they paid out, which is the honest way to show whether the city's
     * wages have kept up with its prices over time.
     */
    private double cumulativeSaving;

    /** Feed it the month. Every argument is a figure someone else already had. */
    public void update(double wages, double wageTax, double rent, double shopping,
                       long population, long workforce, long jobsFilled) {
        update(wages, wageTax, rent, shopping, 0, 0, population, workforce, jobsFilled);
    }

    public void update(double wages, double wageTax, double rent, double shopping,
                       double contributions, double pensions,
                       long population, long workforce, long jobsFilled) {
        update(wages, wageTax, rent, shopping, contributions, pensions, 0,
                population, workforce, jobsFilled);
    }

    public void update(double wages, double wageTax, double rent, double shopping,
                       double contributions, double pensions, double healthcare,
                       long population, long workforce, long jobsFilled) {
        update(wages, wageTax, rent, shopping, contributions, pensions, healthcare,
                0, 0, population, workforce, jobsFilled);
    }

    /**
     * @param tuition  what the households paid the schools, net of subsidy - the
     *                 same figure Education collects, not a second copy of it
     * @param interest what they paid the lender on household debt
     */
    public void update(double wages, double wageTax, double rent, double shopping,
                       double contributions, double pensions, double healthcare,
                       double tuition, double interest,
                       long population, long workforce, long jobsFilled) {

        assign(wages, wageTax, rent, shopping, contributions, pensions, healthcare,
                tuition, interest, population, workforce, jobsFilled);
        // ...all of the month but the homes' power, which the settlement bills after this (PW8, REV-PW8 P1-2): accruePower() takes it there.
        cumulativeSaving += getDisposableIncome() + foodAssistance - spendingBeforePower();
    }

    /**
     * The month's homes' power, taken off the running saving once the settlement has billed it (PW8, REV-PW8 P1-2). update() runs
     * before the settlement replaces last month's bill, so the saving took the bill a month late: the first one never, and a save
     * carried a running total one bill behind the statements. The live month only, right after the settlement; nothing billed takes
     * nothing, so a city with no power line accrues to the bit what it did.
     */
    public void accruePower() {
        double power = getPower();
        if (power > 0) cumulativeSaving -= power;
    }

    /**
     * The same figures, WITHOUT adding a month to the running total.
     *
     * For the load path. rebuildSimulationState() has to repopulate this
     * statement or every row on the People screen reads $0 after a reload - but
     * cumulativeSaving is history, it was restored from the save, and calling
     * update() would book the same month onto it a second time.
     *
     * Splitting the two is the honest fix. A month's statement is derived state
     * and can be rebuilt; a running total is a fact about every month that came
     * before and cannot.
     */
    public void refresh(double wages, double wageTax, double rent, double shopping,
                        double contributions, double pensions,
                        long population, long workforce, long jobsFilled) {
        refresh(wages, wageTax, rent, shopping, contributions, pensions, 0,
                population, workforce, jobsFilled);
    }

    public void refresh(double wages, double wageTax, double rent, double shopping,
                        double contributions, double pensions, double healthcare,
                        long population, long workforce, long jobsFilled) {
        refresh(wages, wageTax, rent, shopping, contributions, pensions, healthcare,
                0, 0, population, workforce, jobsFilled);
    }

    public void refresh(double wages, double wageTax, double rent, double shopping,
                        double contributions, double pensions, double healthcare,
                        double tuition, double interest,
                        long population, long workforce, long jobsFilled) {

        assign(wages, wageTax, rent, shopping, contributions, pensions, healthcare,
                tuition, interest, population, workforce, jobsFilled);
    }

    private void assign(double wages, double wageTax, double rent, double shopping,
                        double contributions, double pensions, double healthcare,
                        double tuition, double interest,
                        long population, long workforce, long jobsFilled) {

        this.healthcare = healthcare;
        this.tuition = tuition;
        this.interest = interest;
        this.wages = wages;
        this.wageTax = wageTax;
        this.rent = rent;
        this.shopping = shopping;
        this.contributions = contributions;
        this.pensions = pensions;

        this.population = population;
        this.workforce = workforce;
        this.jobsFilled = jobsFilled;
    }

    /* ----------------------------- the statement ----------------------------- */

    public double getWages()         { return wages; }
    public double getWageTax()       { return wageTax; }
    public double getRent()          { return rent; }
    public double getShopping()      { return shopping; }
    public double getContributions() { return contributions; }
    public double getPensions()      { return pensions; }
    public double getHealthcare()    { return healthcare; }
    public double getTuition()       { return tuition; }
    public double getInterest()      { return interest; }

    /**
     * What the people actually have to spend after the city has taken its share.
     *
     * Pensions are income and contributions are a deduction, so both belong
     * here rather than beside the rent. A pensioner's whole income is on this
     * line; a worker's is this line minus a seventeenth.
     */
    public double getDisposableIncome() {
        return wages - wageTax - contributions - eiPremiums - healthPremiums
                + pensions + eiBenefits + studentGrants;
    }

    /**
     * Everything that leaves a household in a month.
     *
     * ALL OF IT, since 2026-09-07 (Jerus: "have it show all costs, including
     * tuition and healthcare"). Tuition and the interest on household debt were
     * both real money leaving real households and neither appeared on the
     * statement - so the bottom line said a city was saving when its families
     * were paying school fees out of savings they did not have.
     */
    public double getSpending() {
        double spending = spendingBeforePower();
        // ...and the power of the homes the households live in (PW8, HomePower), the same way: none adds nothing.
        double power = getPower();
        return power > 0 ? spending + power : spending;
    }

    /** Everything that leaves a household in a month but its homes' power, which the settlement bills (accruePower()). */
    private double spendingBeforePower() {
        double spending = rent + shopping + healthcare + tuition + fares + fuel + interest + accountFees;
        // ...and the homes' lamp oil and coal (R0c), added only when there is one: with none this is the old sum to the bit.
        if (homeFuel > 0) spending += homeFuel;
        return spending;
    }

    /** Income less tax less everything paid out, and the food assistance in (0.7.43). Negative means living beyond it. */
    public double getNetSaving() {
        return getDisposableIncome() + foodAssistance - getSpending();
    }

    public double getCumulativeSaving() {
        return cumulativeSaving;
    }

    /** For the load path. The running total is history and has to survive a save. */
    public void setCumulativeSaving(double value) {
        this.cumulativeSaving = value;
    }

    /**
     * Saving as a share of take-home pay.
     *
     * The single number worth watching. Real household saving rates sit around
     * 5-15%; a city pushed to 0 is one where the rent and the shops have taken
     * everything, and a negative one is not sustainable in any economy.
     */
    public double getSavingRate() {
        double disposable = getDisposableIncome();
        return (disposable > 0) ? getNetSaving() / disposable : 0;
    }

    /** Rent as a share of take-home. The affordability figure everyone knows. */
    public double getRentBurden() {
        double disposable = getDisposableIncome();
        return (disposable > 0) ? rent / disposable : 0;
    }

    public double getEffectiveTaxRate() {
        return (wages > 0) ? wageTax / wages : 0;
    }

    /* ------------------------------- per head ------------------------------- */

    public double getIncomePerResident() {
        return (population > 0) ? (wages + pensions) / population : 0;
    }

    public double getSpendingPerResident() {
        return (population > 0) ? getSpending() / population : 0;
    }

    /** What a filled job pays on average. Not the same as income per resident. */
    public double getAverageWage() {
        return (jobsFilled > 0) ? wages / jobsFilled : 0;
    }

    /** How many people each working resident is carrying, themselves included. */
    public double getDependencyRatio() {
        return (workforce > 0) ? population / (double) workforce : 0;
    }

    public long getPopulation() { return population; }
    public long getWorkforce()  { return workforce; }
    public long getJobsFilled() { return jobsFilled; }

    /** True when the people are being made to spend more than they earn. */
    public boolean isLivingBeyondIncome() {
        return getNetSaving() < 0;
    }

    /* =====================================================================
       THE SAME STATEMENT, PER PAY TIER

       Seven rows: the six tiers, plus the retired at the end. Held as parallel
       arrays rather than seven objects because every row is the same four
       figures and the screen walks them in order; a class per row would be
       ceremony around an array index.

       The retired row is not an afterthought. Pensioners have NO income in this
       model - there is no pension, no savings drawdown, nothing - so their row
       is pure outgoing, and their deficit is the largest single thing on the
       screen. That is a real gap in the game, and putting it in the same table
       as everyone else is how it stops being invisible.
       ===================================================================== */

    /** Index of the retired row, which sits after the six tiers. */
    public static final int RETIRED = PayTier.values().length;

    /** The out of work, the students and the orphans, after the retired - Household's rows. */
    public static final int UNEMPLOYED = Household.UNEMPLOYED_ROW;
    public static final int STUDENTS = Household.STUDENT_ROW;
    public static final int ORPHANS = Household.ORPHAN_ROW;
    /** ...and the prisoners, since 2026-09-11 (night). */
    public static final int PRISONERS = Household.PRISON_ROW;
    /** ...and the owner families, one two-adult household a company that has listed (BO1). */
    public static final int OWNERS = Household.OWNER_ROW;
    private static final int ROWS = Household.ROWS;

    /** The rows a save from before 2026-09-11 carries: the tiers and the retired. */
    private static final int ROWS_BEFORE_OUTSIDE = RETIRED + 1;

    private final double[] rowWages     = new double[ROWS];
    private final double[] rowTax       = new double[ROWS];
    private final double[] rowRent      = new double[ROWS];
    /** Actual typed rents by row in a live city; a bare accounts fixture keeps its pooled input. */
    private java.util.function.IntToDoubleFunction typedRents = r -> Double.NaN;
    public void setTypedRents(java.util.function.IntToDoubleFunction rents) { typedRents=rents; }
    /** RES4: the row's total parking bill in a live city (the bays its households lease); a bare accounts fixture pays none. */
    private java.util.function.IntToDoubleFunction typedParking = r -> 0;
    public void setTypedParking(java.util.function.IntToDoubleFunction parking) { typedParking=parking; }
    /** ...and what the row's households paid for their bays this month (UX20: a tier's flow), nothing where none is leased or it is not a number. */
    public double getRowParking(int row) { double p = typedParking.applyAsDouble(row); return p > 0 ? p : 0; }
    /** PW8: the row's total power bill in a live city (the homes its households live in); a bare accounts fixture pays none. */
    private java.util.function.IntToDoubleFunction typedPower = r -> 0;
    public void setTypedPower(java.util.function.IntToDoubleFunction power) { typedPower=power; }
    /** ...and what the row's households paid the utility for their homes' power this month, nothing where none is billed or it is not a number. */
    public double getRowPower(int row) { double p = typedPower.applyAsDouble(row); return p > 0 ? p : 0; }
    /** ...and the rows' sum. */
    public double getPower() {
        double total = 0;
        for (int r = 0; r < Household.ROWS; r++) total += getRowPower(r);
        return total;
    }
    private final double[] rowShopping  = new double[ROWS];
    private final double[] rowPeople    = new double[ROWS];
    private final double[] rowHouseholds = new double[ROWS];
    private final double[] rowContributions = new double[ROWS];
    private final double[] rowPensions      = new double[ROWS];
    private final double[] rowHealthcare    = new double[ROWS];
    private final double[] rowTuition       = new double[ROWS];
    private final double[] rowFares         = new double[ROWS];
    private final double[] rowInterest      = new double[ROWS];
    private final double[] rowEiPremiums    = new double[ROWS];
    /**
     * Doors each row's households pay for: one a household, a fifth sharing,
     * none with no home. What the rent is split by since 2026-09-11; the
     * household count itself is rowHouseholds.
     */
    private final double[] rowDoors         = new double[ROWS];
    /** EI to the out of work, grants to the students. */
    private final double[] rowBenefits      = new double[ROWS];
    /** The health premium, a slice off the same payslip the EI premium comes off (2026-09-19). */
    private final double[] rowHealthPremiums = new double[ROWS];

    /* =====================================================================
       WHO PAID FOR CARE, AND WHO WAS TURNED AWAY (2026-09-19)

       The clinic's fees follow heads, below - but since a household can be
       priced out of care, not every head paid. HouseholdBalance strikes, per
       cell, the share of its people who could afford the fee (see
       Household.affordCare()), and hands it here per row; the fee bill is
       then split over the heads WHO PAID, so a row of households the price
       turned away is not billed for the care it did not get. A row's share
       at 1.0 multiplies to exactly what it was, so a city where everybody
       pays splits its bill to the bit as before.

       And the TREATMENT bill beside it, twice over, for the test each
       household makes of its own means next month: what was charged for
       treatment, split over the heads who paid it, and what would have been
       charged had every one of them paid, split over every head. Treatment
       only: the funeral levy is on the same statement line but a fee of
       nothing must leave nobody priced out, and the dead are not a price at
       the clinic door.
       ===================================================================== */

    /** Of each row's people, the share who paid for care last month; null is everybody. */
    private double[] carePaid;

    /** The treatment fees the households were billed - Healthcare.getTreatmentFees() - and the same at full service. */
    private double careBilled, careFull;
    /** Paying heads on EI when the service waived the other two cells' fees, or -1 under the ordinary split. */
    private double onEiPayers = -1;

    /** ...and each by row: the billed over the heads who paid, the full over every head. */
    private final double[] rowCareBilled = new double[ROWS];
    private final double[] rowCareFull = new double[ROWS];

    /**
     * Tells the split who paid for care: the share of each row's people the
     * clinic's fee did not turn away, from HouseholdBalance.carePaidShare().
     * Set before updateByTier(); null, or a missing row, means everybody paid.
     */
    public void setCarePaid(double[] shareByRow) { this.carePaid = shareByRow; }

    /**
     * Tells the split the month's treatment bill, from Healthcare: what was
     * charged (getTreatmentFees) and what would have been at full service
     * (fullTreatmentFees). Set before updateByTier().
     */
    public void setCareBills(double treatmentBilled, double treatmentAtFullService) {
        setCareBills(treatmentBilled, treatmentAtFullService, -1);
    }

    void setCareBills(double treatmentBilled, double treatmentAtFullService, double onEiPayers) {
        this.careBilled = Math.max(0, treatmentBilled);
        this.careFull = Math.max(0, treatmentAtFullService);
        this.onEiPayers = onEiPayers;
    }

    /** Part of the out-of-work row's fees due solely from households on EI. */
    double treatmentOnEi() { return onEiPayers >= 0 ? rowCareBilled[UNEMPLOYED] : 0; }

    private double carePaidOf(int row) {
        return carePaid == null || row >= carePaid.length ? 1
                : Math.max(0, Math.min(1, carePaid[row]));
    }

    /** The treatment fees this row's people were billed, over the heads who paid. */
    public double getRowCareBilled(int row) { return rowCareBilled[row]; }

    /** The treatment fees this row would have been billed had every one of its people paid. */
    public double getRowCareFull(int row) { return rowCareFull[row]; }

    /**
     * Splits the month across the tiers.
     *
     * Called straight after update(), with the totals it was given.
     *
     * SHOPPING FOLLOWS PEOPLE, RENT FOLLOWS HOUSEHOLDS, and getting that wrong
     * was worth a screen. Both were shared out by headcount, on a comment that
     * said rent is `residents * rentPrice` - which stopped being true when
     * dwellings arrived. CommercialHandler.getRentIncome() charges
     * `let homes * averageHomeSize * rentPrice`: the same figure for every let
     * home, whoever is in it, because that is what a landlord charges for - the
     * flat. Splitting it by headcount then billed a family of five five times
     * what it billed a single adult in the identical flat, and made every large
     * household look like it could not afford to live here.
     *
     * Jerus, 2026-09-07: "rent should be charged by household not by head, and
     * grocery is per head." Which is what the engine already did and the books
     * did not.
     *
     * @param wagesPerTier what each tier earned, staffed
     * @param taxPerTier   the banded wage tax on it, split not re-derived
     * @param peoplePerRow residents in each row's households, retired last
     * @param housePerRow  households in each row, retired last
     */
    public void updateByTier(double[] wagesPerTier, double[] taxPerTier,
                             double[] peoplePerRow, double[] housePerRow) {
        updateByTier(wagesPerTier, taxPerTier, peoplePerRow, housePerRow, null, null);
    }

    /**
     * @param spendShare  each row's share of the month's shopping, from
     *                    HouseholdBalance - who could AFFORD to shop, not who
     *                    was hungry. Null falls back to headcount, which is what
     *                    the model did before there was a budget constraint.
     * @param interestPerRow what each row paid the lender on household debt
     */
    public void updateByTier(double[] wagesPerTier, double[] taxPerTier,
                             double[] peoplePerRow, double[] housePerRow,
                             double[] spendShare, double[] interestPerRow) {
        updateByTier(wagesPerTier, taxPerTier, peoplePerRow, housePerRow, spendShare,
                interestPerRow, null);
    }

    /**
     * @param doorsPerRow the doors each row pays rent on - see rowDoors - or
     *                    null for one door a household, as before
     */
    public void updateByTier(double[] wagesPerTier, double[] taxPerTier,
                             double[] peoplePerRow, double[] housePerRow,
                             double[] spendShare, double[] interestPerRow,
                             double[] doorsPerRow) {
        beginStatement();
        java.util.Arrays.fill(rowWages, 0);
        java.util.Arrays.fill(rowTax, 0);
        java.util.Arrays.fill(rowRent, 0);
        java.util.Arrays.fill(rowShopping, 0);
        java.util.Arrays.fill(rowPeople, 0);
        java.util.Arrays.fill(rowHouseholds, 0);
        java.util.Arrays.fill(rowContributions, 0);
        java.util.Arrays.fill(rowPensions, 0);
        java.util.Arrays.fill(rowHealthcare, 0);
        java.util.Arrays.fill(rowTuition, 0);
        java.util.Arrays.fill(rowFares, 0);
        java.util.Arrays.fill(rowFuel, 0);
        java.util.Arrays.fill(rowHomeFuel, 0);
        java.util.Arrays.fill(rowInterest, 0);
        java.util.Arrays.fill(rowEiPremiums, 0);
        java.util.Arrays.fill(rowBenefits, 0);
        java.util.Arrays.fill(rowDoors, 0);
        java.util.Arrays.fill(rowHealthPremiums, 0);
        java.util.Arrays.fill(rowCareBilled, 0);
        java.util.Arrays.fill(rowCareFull, 0);

        // A caller from before the people outside the families had rows hands
        // seven, one from before the prisons ten, and one from before the owner
        // families (BO1) eleven; the missing rows are
        // empty for it.
        peoplePerRow = padOlder(peoplePerRow);
        housePerRow = padOlder(housePerRow);
        interestPerRow = padOlder(interestPerRow);
        spendShare = padOlder(spendShare);

        if (peoplePerRow == null || peoplePerRow.length != ROWS
                || housePerRow == null || housePerRow.length != ROWS) {
            return;   // refused whole, per the standing rule on state arrays
        }

        double heads = 0;
        for (double n : peoplePerRow) heads += n;
        // The orphans are served and charged nothing - nobody can pay for
        // them - so the fees fall on the people who can, as they did before
        // the orphans were counted (2026-09-11). Nor are the prisoners: the
        // prison treats them, on its own upkeep.
        double payingHeads = heads - Math.max(0, peoplePerRow[ORPHANS])
                - Math.max(0, peoplePerRow[PRISONERS]);
        /*
         * ...AND THE HEADS WHO ACTUALLY PAID FOR CARE (2026-09-19): each row's
         * people times the share of them the fee did not turn away, summed in
         * the same order and less the same two rows, so that at a share of
         * exactly 1.0 this is the figure above to the bit.
         */
        double[] carePayingPeople = new double[ROWS];
        double careHeads = 0;
        for (int r = 0; r < ROWS; r++) {
            carePayingPeople[r] = peoplePerRow[r] * carePaidOf(r);
            careHeads += carePayingPeople[r];
        }
        double carePayingHeads = careHeads - Math.max(0, carePayingPeople[ORPHANS])
                - Math.max(0, carePayingPeople[PRISONERS]);
        // Only treatment is waived. Leave the funeral levy on the usual heads.
        double treatmentHeads = carePayingHeads;
        if (onEiPayers >= 0) treatmentHeads += onEiPayers - carePayingPeople[UNEMPLOYED];
        for (int r = 0; r < ROWS; r++) {
            rowDoors[r] = doorsPerRow != null && r < doorsPerRow.length
                    ? Math.max(0, doorsPerRow[r]) : housePerRow[r];
        }
        double doors = 0;
        for (double n : rowDoors) doors += n;

        for (int r = 0; r < ROWS; r++) {
            rowPeople[r] = peoplePerRow[r];
            rowHouseholds[r] = housePerRow[r];

            if (r < PayTier.values().length) {
                if (wagesPerTier != null && r < wagesPerTier.length) rowWages[r] = wagesPerTier[r];
                if (taxPerTier != null && r < taxPerTier.length)     rowTax[r]   = taxPerTier[r];
            }

            double share = heads > 0 ? peoplePerRow[r] / heads : 0;
            double doorShare = doors > 0 ? rowDoors[r] / doors : 0;
            double typed=typedRents.applyAsDouble(r);
            rowRent[r] = Double.isFinite(typed)?typed:rent * doorShare;

            /*
             * THE SHOP FOLLOWS THE BUDGET, not the headcount.
             *
             * This is the whole of the budget constraint as it reaches the
             * books: HouseholdBalance decides how much each row could afford to
             * spend, retail sells what it could, and the takings are split back
             * by who did the spending. A tier that cannot pay now shows up as
             * BUYING LESS, which is a fact about the world, instead of as an
             * unexplained deficit, which was a fact about the model.
             */
            rowShopping[r] = shopping * (spendShare != null && r < spendShare.length
                    ? spendShare[r] : share);

            /*
             * TUITION IS THE STUDENTS' (2026-09-11). Jerus: "students pay it".
             * It used to follow headcount, because the model had no per-tier
             * student count to be exact with; the students are a row now, so
             * the whole bill is theirs. A caller that hands no student row
             * keeps the old split.
             */
            rowTuition[r] = peoplePerRow[STUDENTS] > 0
                    ? (r == STUDENTS ? tuition : 0)
                    : tuition * share;
            rowInterest[r] = interestPerRow != null && r < interestPerRow.length
                    ? interestPerRow[r] : 0;

            /*
             * Healthcare follows PEOPLE, like rent and shopping and for the same
             * reason: the fees are charged per person served and the funeral
             * fees per body, so spreading them by headcount is the same
             * arithmetic read backwards rather than an allocation rule invented
             * here. It is not exact - a tier with more children pays more
             * childcare in reality - but the model has no per-tier child count
             * to be exact WITH, and inventing one would be an estimate wearing
             * a fact's clothes.
             */
            rowHealthcare[r] = r == ORPHANS || r == PRISONERS || carePayingHeads <= 0 ? 0
                    : healthcare * carePayingPeople[r] / carePayingHeads;
            // ...and the treatment part of it, over the same heads, and what
            // it would have been had all of the row's people paid.
            rowCareBilled[r] = r == ORPHANS || r == PRISONERS || carePayingHeads <= 0 ? 0
                    : careBilled * carePayingPeople[r] / carePayingHeads;
            if (onEiPayers >= 0 && r != ORPHANS && r != PRISONERS) {
                double patients = r == UNEMPLOYED ? onEiPayers : carePayingPeople[r];
                rowCareBilled[r] = treatmentHeads > 0 ? careBilled * patients / treatmentHeads : 0;
                rowHealthcare[r] = rowCareBilled[r] + (carePayingHeads > 0
                        ? (healthcare - careBilled) * carePayingPeople[r] / carePayingHeads : 0);
            }
            rowCareFull[r] = r == ORPHANS || r == PRISONERS || payingHeads <= 0 ? 0
                    : careFull * peoplePerRow[r] / payingHeads;
            /*
             * The fare follows the same heads as the clinic's fees, and with
             * the same two exemptions: an orphan and a prisoner pay for
             * nothing, so what they would have paid falls on the people who
             * can. It is not exact - a retired household rides less than a
             * commuting one - but the model had no per-row ridership to be
             * exact WITH until 0.7.49 (below), and inventing one would have
             * been an estimate wearing a fact's clothes. The same sentence the
             * healthcare split makes.
             */
            rowFares[r] = r == ORPHANS || r == PRISONERS || payingHeads <= 0 ? 0
                    : fares * peoplePerRow[r] / payingHeads;
        }
        /*
         * ...AND SINCE 0.7.49 THE FARE FOLLOWS THE RIDERS AND THE FUEL THE
         * DRIVERS, by row (setCommute(), THE COMMUTE, BY ROW): the per-head
         * split above stands only for a caller that told no riders.
         */
        double riding = 0, driving = 0;
        for (int r = 0; r < ROWS; r++) { riding += riderWeight[r]; driving += driverWeight[r]; }
        for (int r = 0; r < ROWS; r++) {
            if (riding > 0) rowFares[r] = fares * riderWeight[r] / riding;
            rowFuel[r] = driving > 0 ? fuel * driverWeight[r] / driving : 0;
        }
        /*
         * ...AND THE HOMES' LAMP OIL AND COAL (R0c, the home form; HomeFuel) follow the DOORS, as the rent does
         * (setHomeFuel()): each row's share of the doors, and none where there is no door. Only with a bill.
         */
        if (homeFuel > 0 && doors > 0) {
            for (int r = 0; r < ROWS; r++) rowHomeFuel[r] = homeFuel * rowDoors[r] / doors;
        }

        strayWages();
        /*
         * Contributions follow WAGES, not people - it is a slice off a payslip,
         * so a tier that earns nothing contributes nothing. The pension goes
         * entirely to the retired row, which is the whole point of it: that row
         * read "earned $0" before this existed.
         */
        double totalWages = 0;
        for (double w : rowWages) totalWages += w;
        for (int r = 0; r < ROWS; r++) {
            rowContributions[r] = totalWages > 0
                    ? contributions * (rowWages[r] / totalWages) : 0;
            // The EI premium is a slice off the same payslip.
            rowEiPremiums[r] = totalWages > 0
                    ? eiPremiums * (rowWages[r] / totalWages) : 0;
            // ...and so is the health premium (2026-09-19).
            rowHealthPremiums[r] = totalWages > 0
                    ? healthPremiums * (rowWages[r] / totalWages) : 0;
        }
        rowPensions[RETIRED] = pensions;
        /*
         * ...THE CLAIMANTS AT A FAMILY'S TABLE ON THEIR FAMILY'S ROW (HF1), by the out of work at each tier's
         * tables: the benefit on that family's ledger, beside its earners' wages. The rest, the alone's, on the
         * out-of-work row as before. Every tier row's benefit is this EI and nothing else (getRowBenefits()).
         */
        double atTables = 0;
        for (double a : atTableByTier) atTables += a;
        double tableEi = atTables > 0 ? eiBenefits * eiAtTableShare : 0;
        for (PayTier tier : PayTier.values()) {
            rowBenefits[tier.ordinal()] = atTables > 0 ? tableEi * atTableByTier[tier.ordinal()] / atTables : 0;
        }
        rowBenefits[UNEMPLOYED] = eiBenefits - tableEi;
        rowBenefits[STUDENTS] = studentGrants;
    }

    /**
     * WAGES GO TO A ROW THE CENSUS COUNTS (TG2, EDU3, 2026-12-02; REV-EDU3). A tier's wages are struck on the live fill and its row's households
     * on the census before it, and graduates re-clear the labour market after the census, so a post can be filled in a tier the census left
     * with no household: its wages were handed to a row with no cell to take them, and HouseholdBalance booked them as UnsettledIncome
     * (LongPlaytest's 1900 city on EDU3's course, m414: one UNIV_SCIENCE post, the PROFESSIONAL row's 0.35). The worker is a household the
     * census counted in another row, so the tier's wages and their tax go to the tiers that hold households, by their people, as tuition
     * goes by headcount with no student row; the payslip's slices (contributions and premiums) follow the wages after this. Nothing moves
     * while every tier paid holds a household, so a month without the lag is the arithmetic it always was, to the bit.
     */
    private void strayWages() {
        int tiers = Math.min(PayTier.values().length, ROWS);
        double wages = 0, tax = 0, people = 0;
        for (int r = 0; r < tiers; r++) {
            if (rowHouseholds[r] > 0) people += rowPeople[r];
            else { wages += rowWages[r]; tax += rowTax[r]; }
        }
        if ((wages == 0 && tax == 0) || !(people > 0)) return;
        for (int r = 0; r < tiers; r++) {
            if (rowHouseholds[r] > 0) {
                rowWages[r] += wages * rowPeople[r] / people;
                rowTax[r] += tax * rowPeople[r] / people;
            } else {
                rowWages[r] = 0;
                rowTax[r] = 0;
            }
        }
    }

    /* =====================================================================
       ONE HOUSEHOLD OF A GIVEN SHAPE, AT A GIVEN TIER

       The tier rows above average across every shape in the tier, and the
       average is the one household nobody lives in: an unskilled single adult
       and an unskilled large family are the same row, and they are the two
       households whose books differ most. Jerus asked for the split, and this
       is where it belongs rather than in the screen - the allocation rule is
       documented six inches above, and a screen that restated it would be wrong
       the first time the rule changed.

       An occupied cell has its own payslip and bills. Only shopping is
       estimated per head. The row rates below serve standalone projections.
       ===================================================================== */

    /** A receipt on the statement. Supplements are shown separately below the payslip. */
    public record Receipt(String key, String label, double amount, boolean supplement) { }

    /** One cell, a weighted mean across stages or a row total. Use the same saved receipts as DebtStatistics.
     * Investment income already includes the dividends and coupons. Bond redemptions include principal. */
    private static final class LedgerTotals {
        double homes, board, paid, food, investments, deposits;
        double net, fixed, payments, interest, payShare, ei, rent, sharedFees, account, parking, power, ownership;
        boolean itemised = true;

        void add(Household c, HouseholdBalance.BoardStrike strike) {
            double n = c.households();
            if (!(n > 0)) return;
            homes += n;
            board += n * strike.in(c);
            paid += n * strike.out(c);
            food += n * c.assistance();
            investments += n * c.investmentIncome;
            deposits += n * c.depositIncome;
            net += n * c.disposable();
            fixed += n * c.bills();
            interest += n * c.interest();
            Household.Allocation a = c.allocation;
            if (a == null) {
                itemised = false;
                return;
            }
            payShare += n * a.payShare();
            ei += n * a.ei();
            rent += n * a.rent();
            sharedFees += n * a.sharedFees();
            account += n * a.account();
            parking += n * a.parking();
            power += n * a.power();
            ownership += n * a.ownership();
            payments += n * a.loanCharges();
        }

        void perHousehold() {
            if (homes <= 0) return;
            board /= homes;
            paid /= homes;
            food /= homes;
            investments /= homes;
            deposits /= homes;
            net /= homes;
            fixed /= homes;
            payments /= homes;
            interest /= homes;
            payShare /= homes;
            ei /= homes;
            rent /= homes;
            sharedFees /= homes;
            account /= homes;
            parking /= homes;
            power /= homes;
            ownership /= homes;
        }
    }

    /** The single list for all statements, both flows and the balance used for cover. All figures in thousands. */
    private static java.util.List<Receipt> receipts(IncomeParts pay, int row, double other, LedgerTotals ledger) {
        return java.util.List.of(
                new Receipt(HouseholdFlow.WAGES, "Wages", pay.wages(), false),
                new Receipt(HouseholdFlow.PENSION, "Pension", pay.pension(), false),
                new Receipt(HouseholdFlow.BENEFITS, row == STUDENTS ? "Student grant" : "EI", pay.benefit(), false),
                new Receipt(HouseholdFlow.OTHER, "Other income", other, false),
                new Receipt(HouseholdFlow.BOARD, "Board received", ledger.board, true),
                new Receipt(HouseholdFlow.INVESTMENTS, "Investment income", ledger.investments, true),
                new Receipt(HouseholdFlow.DEPOSITS, "Deposit interest", ledger.deposits, true),
                new Receipt(HouseholdFlow.FOOD_AID, "Food help", ledger.food, true));
    }

    public enum Basis { HOUSEHOLD, TIER, BASKET, UNSPLIT }

    public record Deductions(double wageTax, double contributions, double ei, double health) {
        private static final Deductions NONE = new Deductions(0, 0, 0, 0);
        double total() { return wageTax + contributions + ei + health; }
    }

    private Deductions deductions(int row, double share) {
        return new Deductions(getRowTax(row) * share, getRowContributions(row) * share,
                getRowEiPremiums(row) * share, getRowHealthPremiums(row) * share);
    }

    /** The fixed total is the ledger's deduction before shopping. The breakdown explains it. */
    public record Statement(double households, double people, java.util.List<Receipt> receipts, Deductions deductions,
                            double fixed, double rent, double boardPaid, FeeParts feeParts, double payments,
                            double ownership, double shopping, Basis basis) {
        public double tax() { return deductions.total(); }
        /** Income on the payslip, before the separate receipts on the ledger. */
        public double income() {
            double sum = 0;
            for (Receipt r : receipts) if (!r.supplement()) sum += r.amount();
            return sum;
        }
        public double takeHome() { return income() - tax(); }
        public double comesIn() {
            double sum = 0;
            for (Receipt r : receipts) sum += r.amount();
            return sum;
        }
        public double foodHelp() {
            for (Receipt r : receipts) if (r.key().equals(HouseholdFlow.FOOD_AID)) return r.amount();
            return 0;
        }
        public double fees() { return Math.max(0, fixed - rent); }
        public double goesOut() { return tax() + fixed + shopping; }
        public double left() { return comesIn() - goesOut(); }
    }

    /** The two original payslip lines, separate from EI and health premiums. */
    public double wageTaxOf(Statement s, PayTier tier) { return s.deductions().wageTax(); }

    public double contributionsOf(Statement s, PayTier tier) { return s.deductions().contributions(); }

    public double rowWageTaxRate(int row) { return rowWages[row] > 0 ? rowTax[row] / rowWages[row] : 0; }

    /** Rent one let home pays, whoever lives in it. Per DOOR since 2026-09-11 - see rowDoors. */
    public double rentPerHousehold() {
        double doors = 0;
        for (double n : rowDoors) doors += n;
        if (doors <= 0) for (double n : rowHouseholds) doors += n;
        return doors > 0 ? rent / doors : 0;
    }

    public double getRowDoors(int row) { return rowDoors[row]; }

    /** What living alone costs a person a month: a home's rent, a basket and the fees (livingAlonePressure()'s figure, and the one the floor's job cover, PolicyPreview.floorJobCover(), is set against). */
    public double costOfLivingAlone() {
        return rentPerHousehold() + shoppingPerHead() + feesPerHead();
    }

    /**
     * How badly a single adult in each tier cannot afford to live alone, 0-1.
     *
     * Jerus, 2026-09-07: "perhaps poor families start living together." Right,
     * and it is the response the model was missing - a household that cannot
     * cover its own front door does not sit there going hungry for twenty
     * months, it gets a flatmate. FamilyModel already knows how to do that; it
     * only ever did it when the city ran out of HOMES. This is the other
     * reason, and the commoner one.
     *
     * 0 means one wage covers a home and a basket with room to spare. 1 means
     * it covers none of it. In between is the share of that tier's single
     * adults who pair up rather than live alone, which is a LEVEL rather than a
     * rate on purpose: FamilyModel rebuilds every household from scratch each
     * month, so anything that had to accumulate would be wiped every tick.
     *
     * Computed here rather than in FamilyModel because it is the household
     * books' arithmetic - rent per door, basket per head, take-home per earner -
     * and FamilyModel has never known what anybody earns.
     */
    public double[] livingAlonePressure(FamilyModel families) {
        double[] out = new double[PayTier.values().length];
        if (families == null) return out;

        double costOfLivingAlone = costOfLivingAlone();
        if (costOfLivingAlone <= 0) return out;

        for (PayTier tier : PayTier.values()) {
            int t = tier.ordinal();

            double earners = 0;
            for (FamilyStructure s : FamilyStructure.values()) {
                if (s.isRetired()) continue;
                earners += families.get(s, tier) * s.earners();
            }
            if (earners <= 0) continue;

            double takeHome = (rowWages[t] - rowTax[t] - rowContributions[t]) / earners;
            double shortfall = costOfLivingAlone - takeHome;
            out[t] = Math.max(0, Math.min(1, shortfall / costOfLivingAlone));
        }
        return out;
    }

    /** Healthcare, tuition and the fares, per person over the whole city: the living-alone pressure's figure. The fares are charged by the rows that ride since 0.7.49 (rowFaresPerHead()); this keeps the city-wide average. Its parts are below (0.7.27). */
    public double feesPerHead() {
        double heads = 0;
        for (double n : rowPeople) heads += n;
        return heads > 0 ? (healthcare + tuition + fares) / heads : 0;
    }

    /*
     * ...AND ITS PARTS, for a statement that names them (0.7.27). The opened
     * cell on Household money printed feesPerHead() as "Healthcare and
     * school fees", which carried the fares too - $4.1M of fares beside
     * $1.0M of care in the 2,400-month city - and the rest of the fees line
     * as "Interest on what they owe", which carried the bank's account fee:
     * "interest" on households that owed nothing. These are the same
     * divisions statementFor() made, split where it adds; since 0.7.49 it
     * charges a row its own fares and fuel (rowFaresPerHead(),
     * rowFuelPerHead()) in place of faresPerHead().
     */

    /** The clinic's and the schools' fees, per person: feesPerHead() without the fares. */
    public double careAndSchoolPerHead() {
        double heads = 0;
        for (double n : rowPeople) heads += n;
        return heads > 0 ? (healthcare + tuition) / heads : 0;
    }

    /** The fares, per person over the whole city: the rest of feesPerHead(). A row's own is rowFaresPerHead() (0.7.49). */
    public double faresPerHead() {
        double heads = 0;
        for (double n : rowPeople) heads += n;
        return heads > 0 ? fares / heads : 0;
    }

    /** What one household of the tier pays in interest on what it owes: its row's interest per household. */
    public double interestPerHousehold(PayTier tier) {
        int t = tier.ordinal();
        return rowHouseholds[t] > 0 ? rowInterest[t] / rowHouseholds[t] : 0;
    }

    /** ...and in the bank's account fee: its row's fees per household. */
    public double accountFeePerHousehold(PayTier tier) {
        int t = tier.ordinal();
        return rowHouseholds[t] > 0 ? rowAccountFees[t] / rowHouseholds[t] : 0;
    }

    /**
     * What one earner of the tier is paid this month: the tier's wage bill
     * over its earners, every family shape's earners counted (0.7.27, out
     * of statementFor(), which calls it). The household money page heads
     * each tier's column with it and the People page's matrix prints it as
     * its pay row - the live wage, where the matrix printed the tier's
     * founding anchor (PayTier.getMonthlyWage()). 0 for a tier nobody earns in.
     */
    public double wagePerEarner(FamilyModel families, PayTier tier) {
        double earnersInTier = 0;
        for (FamilyStructure s : FamilyStructure.values()) {
            if (s.isRetired()) continue;
            // ...less the out of work at the tables (HF1): they are not earners at the tier.
            earnersInTier += families == null ? 0 : families.get(s, tier) * s.earners() * (1 - families.outOfWorkAtTable(s));
        }
        return earnersInTier > 0
                ? rowWages[tier.ordinal()] / earnersInTier : 0;
    }

    /** What one pensioner receives, as the policy currently sets it. */
    private double pensionPerSenior = SocialSecurity.pensionPerSenior();
    public void setPensionPerSenior(double value) { this.pensionPerSenior = value; }
    public double getPensionPerSenior()           { return pensionPerSenior; }

    /** The weekly shop, per person, which is how retail demand is counted. */
    public double shoppingPerHead() {
        double heads = 0;
        for (double n : rowPeople) heads += n;
        return heads > 0 ? shopping / heads : 0;
    }

    /**
     * How badly one of each group living outside the families cannot afford a
     * door of their own, 0-1 - livingAlonePressure()'s arithmetic on what they
     * live on: EI for the out of work (nothing past the twelfth month), the
     * grant for the students.
     *
     * @param households the group's households, in Seeker order
     */
    public double[] seekerPressure(double[] households) {
        FamilyModel.Seeker[] groups = FamilyModel.Seeker.values();
        double[] out = new double[groups.length];
        double costOfLivingAlone = rentPerHousehold() + shoppingPerHead() + feesPerHead();
        if (costOfLivingAlone <= 0 || households == null) return out;
        for (FamilyModel.Seeker g : groups) {
            int i = g.ordinal();
            if (i >= households.length || households[i] <= 0) continue;
            int row = g == FamilyModel.Seeker.UNEMPLOYED ? UNEMPLOYED : STUDENTS;
            double takeHome = getRowDisposable(row) / households[i];
            out[i] = Math.max(0, Math.min(1, (costOfLivingAlone - takeHome) / costOfLivingAlone));
        }
        return out;
    }

    /**
     * What one household of this shape and tier earns, pays and keeps.
     *
     * @param families the household mix, for how many of these there are and
     *                 how many earners the tier is splitting its wages between
     */
    public Statement statementFor(FamilyModel families, FamilyStructure shape, PayTier tier) {
        return statement(families, shape, tier, tier, null);
    }

    /** A stage or a household-weighted mean. Read the actual census at settlement, before families move again. */
    private Statement statement(FamilyModel families, FamilyStructure shape, PayTier tier, PayTier former, AdultStage stage) {
        LedgerTotals ledger = new LedgerTotals();
        if (ledgers != null) {
            HouseholdBalance.BoardStrike board = ledgers.settledBoard();
            for (Household c : ledgers.stagesOf(shape, former)) {
                if (stage != null && c instanceof WorkingHousehold w && w.stage() != stage) continue;
                ledger.add(c, board);
            }
            if (ledger.homes > 0) {
                ledger.perHousehold();
                return settledStatement(shape, shape.isRetired() ? RETIRED : tier.ordinal(), ledger);
            }
        }

        // A standalone row projection (no ledger), or a shape that nobody occupies.
        double homes = ledgers != null || families == null ? 0 : stage == null ? families.get(shape, tier)
                : stage.forms(shape) ? families.get(shape, tier, stage) : 0;
        int row = tier.ordinal();
        IncomeParts in = incomePartsFor(families, shape, tier);
        Deductions paid = deductions(row, rowWages[row] > 0 ? in.wages() / rowWages[row] : 0);
        FeeParts fees = feePartsFor(shape, tier);
        double rent = rentPerHousehold();
        return new Statement(homes, shape.size(), receipts(in, row, 0, ledger), paid, rent + fees.total(),
                rent, 0, fees, 0, 0, shape.size() * shoppingPerHead(), Basis.HOUSEHOLD);
    }

    /** Disposable already contains board. Fixed bills already include rent, loan payments and owners' costs.
     * Only shopping is an estimate. A save from before the itemisation still has both settled totals. */
    private Statement settledStatement(FamilyStructure shape, int row, LedgerTotals l) {
        boolean tier = shape == null;
        double people = tier ? getRowPeople(row) : shape.size();
        double cash = l.net - l.board;
        double shopping = tier ? getRowShopping(row) : people * shoppingPerHead();
        if (!l.itemised) {
            IncomeParts pension = new IncomeParts(0, 0, row == RETIRED ? cash : 0);
            return new Statement(l.homes, people, receipts(pension, row, row == RETIRED ? 0 : cash, l),
                    Deductions.NONE, l.fixed, l.fixed, 0, FeeParts.NONE, 0, 0, shopping, Basis.UNSPLIT);
        }
        Deductions paid = row < RETIRED ? deductions(row, l.payShare) : Deductions.NONE;
        IncomeParts in = row < RETIRED ? new IncomeParts(cash - l.ei + paid.total(), l.ei, 0)
                : new IncomeParts(0, row == UNEMPLOYED || row == STUDENTS ? cash : 0, row == RETIRED ? cash : 0);
        double other = row > RETIRED && row != UNEMPLOYED && row != STUDENTS ? cash : 0;
        // Game hands the sum of these five charges to advanceMonth. All five have the same head weight.
        FeeParts parts = charges(row);
        double shared = parts.careAndSchool() + parts.fares() + parts.fuel() + parts.homeFuel();
        double share = shared > 0 ? l.sharedFees / shared : 0;
        FeeParts fees = new FeeParts(parts.careAndSchool() * share, parts.fares() * share, parts.fuel() * share, l.interest,
                l.account, parts.homeFuel() * share, l.parking, l.power);
        return new Statement(l.homes, people, receipts(in, row, other, l), paid, l.fixed, l.rent, l.paid,
                fees, l.payments, l.ownership, shopping, tier ? Basis.TIER : Basis.HOUSEHOLD);
    }

    /** The same statement for every selectable ledger. Outside, cash already contains any board received,
     * and fixed bills include board paid. The comparison is with a full basket, separate from planned spending. */
    public Statement statementFor(FamilyModel families, Household c) {
        if (c instanceof WorkingHousehold w) return statementFor(families, c.shape(), c.tier(), w.stage());
        if (c instanceof RetiredHousehold r) return cellStatement(families, c.shape(), r.formerTier());
        LedgerTotals ledger = new LedgerTotals();
        ledger.add(c, ledgers == null ? HouseholdBalance.BoardStrike.NONE : ledgers.settledBoard());
        ledger.perHousehold();
        double cash = c.disposable() - ledger.board;
        boolean benefit = c instanceof StudentHousehold || c instanceof UnemployedHousehold u && u.status() == UnemployedHousehold.Status.ON_EI;
        IncomeParts pay = new IncomeParts(0, benefit ? cash : 0, 0);
        return new Statement(c.households(), c.size(), receipts(pay, c.row(), benefit ? 0 : cash, ledger),
                Deductions.NONE, c.bills(), c.bills(), 0, FeeParts.NONE, 0, 0, c.subsistence(), Basis.BASKET);
    }

    /** A whole row. Shopping is allocated by the tier's share of planned spending. */
    public Statement tierStatement(int row) {
        LedgerTotals ledger = new LedgerTotals();
        if (ledgers == null) ledger.food = getRowFoodAssistance(row);
        else {
            HouseholdBalance.BoardStrike board = ledgers.settledBoard();
            for (Household c : ledgers.cells()) if (c.row() == row) ledger.add(c, board);
            if (ledger.homes > 0) return settledStatement(null, row, ledger);
        }
        // Project only where there are no settled households, just as for an unoccupied shape.
        IncomeParts pay = new IncomeParts(getRowWages(row), getRowBenefits(row), getRowPensions(row));
        double rent = getRowRent(row) + ledger.paid;
        FeeParts fees = charges(row);
        return new Statement(getRowHouseholds(row), getRowPeople(row), receipts(pay, row, 0, ledger),
                deductions(row, 1), rent + fees.total(), rent, ledger.paid, fees, 0, 0, getRowShopping(row), Basis.TIER);
    }

    /**
     * What one household of a shape at a tier brings in, by kind (HF1): its earners' wages, the benefit of the
     * out-of-work adults at its table, and its pensions. statementFor()'s income is {@link #total()} and its tax is
     * the wages' share alone. All in the game's thousands.
     *
     * <p>WHY. Since HF1 an out-of-work adult at a family's table earns no wage and brings the tier's EI, and the
     * flow (HouseholdFlow.of) and the statement's lines worked the wages out as every earner's wage, the rest of
     * the income a pension: a family with an adult out of work drew a negative pension band, refused, and a flow
     * that missed its left over (SankeyCheck, HF1's dry run, 2026-12-05). They read the three here.
     */
    public record IncomeParts(double wages, double benefit, double pension) {
        /** The three together, in statementFor()'s order: its income to the bit. */
        public double total() { return wages + pension + benefit; }
    }

    /** Project income for a shape without a settled ledger. */
    public IncomeParts incomePartsFor(FamilyModel families, FamilyStructure shape, PayTier tier) {
        return incomeParts(families, shape, tier, wagePerEarner(families, tier));
    }

    private IncomeParts incomeParts(FamilyModel families, FamilyStructure shape, PayTier tier, double wagePerEarner) {
        double atTable = families == null ? 0 : families.outOfWorkAtTable(shape);
        double wages = shape.earners() * (1 - atTable) * wagePerEarner;
        double benefit = atTableByTier[tier.ordinal()] > 0
                ? shape.earners() * atTable * rowBenefits[tier.ordinal()] / atTableByTier[tier.ordinal()] : 0;
        double pension = (shape.membersOf(AgeBand.SENIOR)
                + shape.membersOf(AgeBand.ELDER)) * pensionPerSenior;
        return new IncomeParts(wages, benefit, pension);
    }

    /** One adult stage, with its own count and its own voucher. */
    public Statement statementFor(FamilyModel families, FamilyStructure shape, PayTier tier, AdultStage stage) {
        return statement(families, shape, tier, tier, stage);
    }

    /** Retired cells are identified by their former tier. Their payment is from the pension row. */
    public Statement cellStatement(FamilyModel families, FamilyStructure shape, PayTier tier) {
        return statement(families, shape, shape.isRetired() ? PayTier.values()[0] : tier, tier, null);
    }

    /**
     * What one household's fees are made of (UX20, docs/queue/UX20.md 7): the eight parts statementFor() adds
     * into {@link Statement#fees()}, each from the same per-unit rate it charges. All in the game's thousands.
     *
     * <p>WHY. The opened statement printed five of them (care and school, the fares, the fuel to work, the interest,
     * the bank's fee) and statementFor() charges seven: the homes' lamp oil and coal (R0c) and the bays the
     * households lease (RES4) were in the fees and on no line, so the big city's unskilled single adult's lines left
     * $142.4k over a printed $139k (UX19A's CHECK). The screen worked the five out itself; it reads the parts here.
     * PW8 made the eighth: the homes' power, one household's share of the row's bill to the utility.
     */
    public record FeeParts(double careAndSchool, double fares, double fuel, double interest, double bankFees,
                           double homeFuel, double parking, double power) {
        static final FeeParts NONE = new FeeParts(0, 0, 0, 0, 0, 0, 0, 0);
        /** The eight everyday charges. Loan instalments and ownership have separate lines. */
        public double total() { return careAndSchool + fares + fuel + interest + bankFees + homeFuel + parking + power; }
    }

    /** Project fees for a shape without a settled ledger. */
    public FeeParts feePartsFor(FamilyStructure shape, PayTier tier) {
        double people = shape.size();
        int t = tier.ordinal();
        double homes = rowHouseholds[t];
        double homeFuel = rowDoors[t] > 0 ? charges(t).homeFuel() / rowDoors[t] : 0;
        double parking = rowHouseholds[t] > 0 ? typedParking.applyAsDouble(t) / rowHouseholds[t] : 0;
        double power = rowHouseholds[t] > 0 ? getRowPower(t) / rowHouseholds[t] : 0;
        return new FeeParts(people * careAndSchoolPerHead(), people * rowFaresPerHead(t), people * rowFuelPerHead(t),
                homes > 0 ? rowInterest[t] / homes : 0, homes > 0 ? rowAccountFees[t] / homes : 0, homeFuel, parking > 0 ? parking : 0,
                power > 0 ? power : 0);
    }

    public double getRowWages(int row)      { return rowWages[row]; }
    public double getRowTax(int row)        { return rowTax[row]; }
    public double getRowRent(int row)       { return rowRent[row]; }
    public double getRowShopping(int row)   { return rowShopping[row]; }
    public double getRowFares(int row)      { return rowFares[row]; }
    public double getRowPeople(int row)     { return rowPeople[row]; }
    public double getRowHouseholds(int row) { return rowHouseholds[row]; }
    public int getRowCount()                { return ROWS; }

    /* =====================================================================
       THE MONTH'S STATEMENT, CARRIED

       Nineteen scalars and twenty row arrays since 0.7.49 (eighteen and nineteen
       since 0.7.7, twelve and eleven when this
       note was written) - saved and restored as one, in the order below: new
       fields go on the END and a wrong length is refused
       whole, the same rule CommercialHandler.getReportState() follows and for
       the same reason: a half-restored statement puts a figure on the wrong
       line of a player's screen.

       WHY IT IS CARRIED RATHER THAN REBUILT. It was rebuilt, by
       Game.refreshHouseholdAccounts(), and rebuilding it needs three things a
       reloaded city does not have: the month's retail revenue (which the
       recomputed commercial report reads as zero, because the city has not
       traded yet), the wage bill per tier as it stood when the month was
       struck, and HouseholdBalance's plan - which is a flow, is not saved, and
       decides how the shopping splits across the tiers. Two of those were
       eventually fixed in place; the plan cannot be, because re-striking it
       needs a disposable income that is itself part of what is being rebuilt.

       So the statement is carried, and the rebuild becomes the fallback for a
       save too old to have one. Same conclusion the sector reports reached
       after closing one input at a time: enumerating inputs is a losing game
       when the report has thirty of them.
       ===================================================================== */
    public double[] getStatementState() {
        double[] out = new double[STATE_SCALARS + ROWS * STATE_ROWS];
        int i = 0;
        out[i++] = wages;         out[i++] = wageTax;
        out[i++] = rent;          out[i++] = shopping;
        out[i++] = contributions; out[i++] = pensions;
        out[i++] = healthcare;    out[i++] = tuition;
        out[i++] = interest;
        out[i++] = population;    out[i++] = workforce;   out[i++] = jobsFilled;
        out[i++] = eiPremiums;    out[i++] = eiBenefits;  out[i++] = studentGrants;
        // ...and the fare, on the END, per the rule at the top of this note.
        out[i++] = fares;
        // ...and the health premium, on the end after it (2026-09-19). A save
        // from before it reads zero, which is what that city charged.
        out[i++] = healthPremiums;
        // ...and the bank's account fee, on the end (0.7.7).
        out[i++] = accountFees;
        // ...and the households' fuel, on the end (0.7.49).
        out[i++] = fuel;
        // ...and the health premium's row, and the two treatment bills the
        // next strike measures the households against, on the end (2026-09-19):
        // the rebuild cannot reproduce their split any more than the rest -
        // and the account fee's row after them (0.7.7), and the fuel's (0.7.49).
        for (double[] row : new double[][] {
                rowWages, rowTax, rowRent, rowShopping, rowPeople, rowHouseholds,
                rowContributions, rowPensions, rowHealthcare, rowTuition, rowInterest,
                rowEiPremiums, rowBenefits, rowDoors, rowFares, rowHealthPremiums,
                rowCareBilled, rowCareFull, rowAccountFees, rowFuel }) {
            System.arraycopy(row, 0, out, i, ROWS);
            i += ROWS;
        }
        return out;
    }

    /** Scalars and row arrays in the statement's state since 0.7.49. */
    private static final int STATE_SCALARS = 19, STATE_ROWS = 20;

    /** ...and the shape before the households' fuel was a line on it (0.7.7 to 0.7.48). */
    private static final int SCALARS_BEFORE_FUEL = 18, ROWS_BEFORE_FUEL = 19;

    /** ...and the shape before the bank's account fee was a line on it (0.7.7). */
    private static final int SCALARS_BEFORE_ACCOUNT_FEES = 17, ROWS_BEFORE_ACCOUNT_FEES = 18;

    /** ...and the shape before the health premium was a line on it (2026-09-19). */
    private static final int SCALARS_BEFORE_HEALTH = 16, ROWS_BEFORE_HEALTH = 15;

    /** ...and the shape before the transit fare was a line on it (2026-09-16). */
    private static final int SCALARS_BEFORE_FARES = 15, ROWS_BEFORE_FARES = 14;

    /**
     * True when a statement this long is one of the shapes from the fare's
     * onward with this many rows in each row array: today's rows, or a save's
     * from before the owner families had one (BO1).
     */
    private static boolean statementShape(int length, int rows) {
        return length == STATE_SCALARS + rows * STATE_ROWS
                || length == SCALARS_BEFORE_FUEL + rows * ROWS_BEFORE_FUEL
                || length == SCALARS_BEFORE_ACCOUNT_FEES + rows * ROWS_BEFORE_ACCOUNT_FEES
                || length == SCALARS_BEFORE_HEALTH + rows * ROWS_BEFORE_HEALTH
                || length == SCALARS_BEFORE_FARES + rows * ROWS_BEFORE_FARES;
    }

    /**
     * Puts a saved statement back, exactly as it was written.
     *
     * @return false if the array is not this build's shape, in which case
     *         nothing was changed and the caller keeps the rebuilt one
     */
    public boolean restoreStatement(double[] in) {
        /*
         * TODAY'S SHAPE, OR THE ONE FROM BEFORE THE PEOPLE OUTSIDE THE FAMILIES
         * (twelve scalars, eleven arrays of seven rows). The older one restores
         * what it carries; the EI, the grants and the three new rows are zero,
         * which is the month those saves were struck in.
         */
        // ...or the day's shape before the prisoners had a row: the same arrays, one row short.
        /*
         * ...OR THE SHAPE FROM BEFORE THE FARE WAS ON IT, which every save
         * written before 2026-09-16 is. It restores what it carries and the
         * fare reads zero - which is exactly true of a city whose fare was
         * being collected from nobody.
         */
        /*
         * ...OR THE SHAPE FROM BEFORE THE HEALTH PREMIUM WAS ON IT (2026-09-19),
         * which every save written before that day is: one scalar and one row
         * array fewer, and the premium reads zero, which is what that city
         * charged. The same tail-append the fare got, and the same reading.
         */
        /*
         * ...AND EACH OF THE SHAPES BELOW FROM BEFORE THE OWNER FAMILIES HAD A
         * ROW (BO1), which every save written before that batch is: each row
         * array one row short, and the owners' row reads empty - which is what
         * that city had. R is the rows the save's arrays carry.
         */
        final int R = in != null && !statementShape(in.length, ROWS)
                && statementShape(in.length, Household.ROWS_BEFORE_OWNER) ? Household.ROWS_BEFORE_OWNER : ROWS;
        boolean beforePrison = in != null
                && (in.length == SCALARS_BEFORE_HEALTH + Household.ROWS_BEFORE_PRISON * ROWS_BEFORE_HEALTH
                    || in.length == SCALARS_BEFORE_FARES + Household.ROWS_BEFORE_PRISON * ROWS_BEFORE_FARES);
        boolean beforeFares = in != null
                && (in.length == SCALARS_BEFORE_FARES + R * ROWS_BEFORE_FARES
                    || in.length == SCALARS_BEFORE_FARES + Household.ROWS_BEFORE_PRISON * ROWS_BEFORE_FARES);
        boolean beforeHealth = beforeFares || beforePrison
                || (in != null && in.length == SCALARS_BEFORE_HEALTH + R * ROWS_BEFORE_HEALTH);
        /*
         * ...OR THE SHAPE FROM BEFORE THE BANK'S ACCOUNT FEE WAS ON IT (0.7.7),
         * which every save written before that batch is: one scalar and one
         * row array fewer, and the fee reads zero - which is what that city's
         * bank charged.
         */
        boolean beforeAccountFees = beforeHealth
                || (in != null && in.length == SCALARS_BEFORE_ACCOUNT_FEES + R * ROWS_BEFORE_ACCOUNT_FEES);
        /*
         * ...OR THE SHAPE FROM BEFORE THE HOUSEHOLDS' FUEL WAS ON IT (0.7.49),
         * which every save written before that batch is: one scalar and one
         * row array fewer, and the fuel reads zero - which is what that
         * city's drivers paid. The same tail-append the fare had.
         */
        boolean beforeFuel = beforeAccountFees
                || (in != null && in.length == SCALARS_BEFORE_FUEL + R * ROWS_BEFORE_FUEL);
        boolean older = in != null && in.length == 12 + ROWS_BEFORE_OUTSIDE * 11;
        boolean current = in != null
                && (in.length == STATE_SCALARS + R * STATE_ROWS
                    || in.length == SCALARS_BEFORE_FUEL + R * ROWS_BEFORE_FUEL
                    || in.length == SCALARS_BEFORE_ACCOUNT_FEES + R * ROWS_BEFORE_ACCOUNT_FEES
                    || in.length == SCALARS_BEFORE_HEALTH + R * ROWS_BEFORE_HEALTH
                    || in.length == SCALARS_BEFORE_FARES + R * ROWS_BEFORE_FARES
                    || beforePrison);
        if (!current && !older) return false;
        int rows = beforePrison ? Household.ROWS_BEFORE_PRISON : current ? R : ROWS_BEFORE_OUTSIDE;
        int i = 0;
        wages = in[i++];         wageTax = in[i++];
        rent = in[i++];          shopping = in[i++];
        contributions = in[i++]; pensions = in[i++];
        healthcare = in[i++];    tuition = in[i++];
        interest = in[i++];
        population = Math.round(in[i++]);
        workforce  = Math.round(in[i++]);
        jobsFilled = Math.round(in[i++]);
        eiPremiums = 0; eiBenefits = 0; studentGrants = 0;
        fares = 0;
        healthPremiums = 0;
        accountFees = 0;
        fuel = 0;
        if (current) {
            eiPremiums = in[i++]; eiBenefits = in[i++]; studentGrants = in[i++];
            if (!beforeFares) fares = in[i++];
            if (!beforeHealth) healthPremiums = in[i++];
            if (!beforeAccountFees) accountFees = in[i++];
            if (!beforeFuel) fuel = in[i++];
        }
        // Imported, until the load re-tells the month (0.7.62): see fuelImports.
        fuelImports = fuel;
        // The working fields restart empty. HouseholdJournal keeps the closing split for the books.
        homeFuel = 0;
        homeFuelImports = 0;
        java.util.Arrays.fill(rowHomeFuel, 0);
        double[][] arrays = !current
                ? new double[][] { rowWages, rowTax, rowRent, rowShopping, rowPeople, rowHouseholds,
                        rowContributions, rowPensions, rowHealthcare, rowTuition, rowInterest }
                : beforeFares
                ? new double[][] { rowWages, rowTax, rowRent, rowShopping, rowPeople, rowHouseholds,
                        rowContributions, rowPensions, rowHealthcare, rowTuition, rowInterest,
                        rowEiPremiums, rowBenefits, rowDoors }
                : beforeHealth
                ? new double[][] { rowWages, rowTax, rowRent, rowShopping, rowPeople, rowHouseholds,
                        rowContributions, rowPensions, rowHealthcare, rowTuition, rowInterest,
                        rowEiPremiums, rowBenefits, rowDoors, rowFares }
                : beforeAccountFees
                ? new double[][] { rowWages, rowTax, rowRent, rowShopping, rowPeople, rowHouseholds,
                        rowContributions, rowPensions, rowHealthcare, rowTuition, rowInterest,
                        rowEiPremiums, rowBenefits, rowDoors, rowFares, rowHealthPremiums,
                        rowCareBilled, rowCareFull }
                : beforeFuel
                ? new double[][] { rowWages, rowTax, rowRent, rowShopping, rowPeople, rowHouseholds,
                        rowContributions, rowPensions, rowHealthcare, rowTuition, rowInterest,
                        rowEiPremiums, rowBenefits, rowDoors, rowFares, rowHealthPremiums,
                        rowCareBilled, rowCareFull, rowAccountFees }
                : new double[][] { rowWages, rowTax, rowRent, rowShopping, rowPeople, rowHouseholds,
                        rowContributions, rowPensions, rowHealthcare, rowTuition, rowInterest,
                        rowEiPremiums, rowBenefits, rowDoors, rowFares, rowHealthPremiums,
                        rowCareBilled, rowCareFull, rowAccountFees, rowFuel };
        java.util.Arrays.fill(rowEiPremiums, 0);
        java.util.Arrays.fill(rowBenefits, 0);
        java.util.Arrays.fill(rowDoors, 0);
        java.util.Arrays.fill(rowFares, 0);
        java.util.Arrays.fill(rowHealthPremiums, 0);
        java.util.Arrays.fill(rowCareBilled, 0);
        java.util.Arrays.fill(rowCareFull, 0);
        java.util.Arrays.fill(rowAccountFees, 0);
        java.util.Arrays.fill(rowFuel, 0);
        for (double[] row : arrays) {
            java.util.Arrays.fill(row, 0);
            System.arraycopy(in, i, row, 0, rows);
            i += rows;
        }
        return true;
    }

    /** A row array from an older caller, padded to today's rows; anything else as it came. */
    private static double[] padOlder(double[] rows) {
        if (rows == null) return null;
        if (rows.length == ROWS_BEFORE_OUTSIDE || rows.length == Household.ROWS_BEFORE_PRISON
                || rows.length == Household.ROWS_BEFORE_OWNER) {
            return java.util.Arrays.copyOf(rows, ROWS);
        }
        return rows;
    }

    public double getRowContributions(int row) { return rowContributions[row]; }
    public double getRowPensions(int row)      { return rowPensions[row]; }
    public double getRowHealthcare(int row)    { return rowHealthcare[row]; }
    public double getRowTuition(int row)       { return rowTuition[row]; }
    public double getRowInterest(int row)      { return rowInterest[row]; }
    public double getRowEiPremiums(int row)    { return rowEiPremiums[row]; }
    /** The health premium this row's wages carried (2026-09-19). */
    public double getRowHealthPremiums(int row){ return rowHealthPremiums[row]; }
    /** EI for the out of work (on a tier row, the EI of those at its families' tables, HF1), the grant for the students; zero for every other row. */
    public double getRowBenefits(int row)      { return rowBenefits[row]; }

    public double getRowDisposable(int row) {
        return rowWages[row] - rowTax[row] - rowContributions[row] - rowEiPremiums[row]
                - rowHealthPremiums[row] + rowPensions[row] + rowBenefits[row];
    }

    public double getRowSpending(int row) {
        return rowRent[row] + rowShopping[row] + rowHealthcare[row]
                + rowTuition[row] + rowInterest[row] + rowAccountFees[row];
    }

    public double getRowSaving(int row) {
        return getRowDisposable(row) + rowFoodAssistance[row] - getRowSpending(row);
    }

    /**
     * What a tier row has left after every charge a household's statement makes (statementFor()'s fees, UX20):
     * including the latest receipts and settled board. Only the display reads this balance.
     * Game.burialShare() reads getRowSaving(), the settled row.
     */
    public double getRowLeftOver(int row) {
        return tierStatement(row).left();
    }

    /** One household's share of getRowLeftOver(): the row's left over over its households, 0 for a row with none (UX20: the "every household" row's cell). Reads; changes nothing. */
    public double getRowLeftOverPerHousehold(int row) {
        Statement total = tierStatement(row);
        return total.households() > 0 ? total.left() / total.households() : 0;
    }

    /** Saving as a share of take-home. Zero income has no rate, only a deficit. */
    public double getRowSavingRate(int row) {
        double disposable = getRowDisposable(row);
        return disposable > 0 ? getRowSaving(row) / disposable : 0;
    }

    public String getRowLabel(int row) {
        if (row == RETIRED)    return "Retired (no earner)";
        if (row == UNEMPLOYED) return "Out of work";
        if (row == STUDENTS)   return "Full-time students";
        if (row == ORPHANS)    return "Orphans";
        if (row == PRISONERS)  return "In prison";
        if (row == OWNERS)     return "Owner families";
        return PayTier.values()[row].getLabel();
    }

    public void reset() {
        beginStatement();
        wages = 0;
        wageTax = 0;
        rent = 0;
        shopping = 0;
        contributions = 0;
        pensions = 0;
        eiPremiums = 0;
        eiBenefits = 0;
        studentGrants = 0;
        foodAssistance = 0;
        java.util.Arrays.fill(rowFoodAssistance, 0);
        healthcare = 0;
        population = 0;
        workforce = 0;
        jobsFilled = 0;
        cumulativeSaving = 0;
        java.util.Arrays.fill(rowWages, 0);
        java.util.Arrays.fill(rowTax, 0);
        java.util.Arrays.fill(rowRent, 0);
        java.util.Arrays.fill(rowShopping, 0);
        java.util.Arrays.fill(rowPeople, 0);
        java.util.Arrays.fill(rowHouseholds, 0);
        java.util.Arrays.fill(rowContributions, 0);
        java.util.Arrays.fill(rowPensions, 0);
        java.util.Arrays.fill(rowHealthcare, 0);
        java.util.Arrays.fill(rowTuition, 0);
        java.util.Arrays.fill(rowInterest, 0);
        java.util.Arrays.fill(rowEiPremiums, 0);
        java.util.Arrays.fill(rowBenefits, 0);
        java.util.Arrays.fill(rowDoors, 0);
        java.util.Arrays.fill(rowFares, 0);
        java.util.Arrays.fill(rowHealthPremiums, 0);
        java.util.Arrays.fill(rowCareBilled, 0);
        java.util.Arrays.fill(rowCareFull, 0);
        java.util.Arrays.fill(rowAccountFees, 0);
        java.util.Arrays.fill(rowFuel, 0);
        java.util.Arrays.fill(riderWeight, 0);
        java.util.Arrays.fill(driverWeight, 0);
        accountFees = 0;
        tuition = 0;
        fares = 0;
        fuel = 0;
        fuelImports = 0;
        homeFuel = 0;
        homeFuelImports = 0;
        java.util.Arrays.fill(rowHomeFuel, 0);
        interest = 0;
        healthPremiums = 0;
        careBilled = 0;
        careFull = 0;
        carePaid = null;
        onEiPayers = -1;
    }

    /** The households' income statement, in the new unit. Headcounts and the shares who paid do not move. */
    public void redenominate(double scale) {
        if (reopened != null) reopened = reopened.scaled(scale);
        wages *= scale;  wageTax *= scale;  rent *= scale;  shopping *= scale;
        contributions *= scale;  pensions *= scale;
        eiPremiums *= scale;  eiBenefits *= scale;  studentGrants *= scale;
        healthcare *= scale;  tuition *= scale;  interest *= scale;
        fares *= scale;
        fuel *= scale;
        fuelImports *= scale;
        homeFuel *= scale;
        homeFuelImports *= scale;
        healthPremiums *= scale;  careBilled *= scale;  careFull *= scale;
        accountFees *= scale;
        foodAssistance *= scale;
        for (int r = 0; r < rowFoodAssistance.length; r++) rowFoodAssistance[r] *= scale;
        cumulativeSaving *= scale;
        pensionPerSenior *= scale;
        for (int r = 0; r < ROWS; r++) {
            rowWages[r] *= scale;  rowTax[r] *= scale;  rowRent[r] *= scale;
            rowShopping[r] *= scale;  rowContributions[r] *= scale;
            rowPensions[r] *= scale;  rowHealthcare[r] *= scale;
            rowTuition[r] *= scale;  rowFares[r] *= scale;  rowFuel[r] *= scale;  rowHomeFuel[r] *= scale;  rowInterest[r] *= scale;
            rowEiPremiums[r] *= scale;  rowBenefits[r] *= scale;
            rowHealthPremiums[r] *= scale;  rowCareBilled[r] *= scale;  rowCareFull[r] *= scale;
            rowAccountFees[r] *= scale;
        }
    }

}
