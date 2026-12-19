package ham.citybuildersim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The run, one line a year - for READING rather than for drawing.
 *
 * WHY THIS EXISTS
 *
 * Jerus, 2026-09-14: "i want another txt or something which is different, it
 * basically summarizes not by month, but by year, all the stuff, so that you or
 * another ai, can be sent that, and doesnt die due to tokens... so that they can
 * analyze the economic situation of the run."
 *
 * The history is every month the city has ever lived across a hundred-odd series.
 * A 333-year run is forty thousand numbers a series and nobody - person or
 * model - can hold it. Twelve months folded into one row divides it by twelve
 * and loses almost nothing an economy is judged on, because an economy is
 * judged on years.
 *
 * WHY EVERY COLUMN CARRIES ITS OWN RULE
 *
 * A year is not one operation. Summing a population gives twelve times the city;
 * averaging GDP gives a month and calls it a year; summing an interest rate is
 * meaningless in any unit. So each series declares what it IS - a flow, a level
 * or a rate - and the fold follows from that. The rules are a table in this
 * file rather than a guess from the name, and YearBookCheck asserts the table
 * covers every series HistorySave keeps. A series added without a rule still
 * appears, marked, rather than silently vanishing from the analysis.
 *
 * WHY THE EXTREMES ARE HERE TOO
 *
 * A year's average hides the month the bank failed and the epidemic that ran in
 * March. That is the same lesson the skip report was built on: an episode
 * cannot be reconstructed from endpoints. So every rate column also reports its
 * worst and best single month inside the row, and the file ends with a plain
 * list of what actually happened and when.
 *
 * NOTHING HERE READS THE CITY. It is a pure function of a HistorySave, which is
 * what lets a harness build a history by hand and assert the arithmetic, and
 * what lets the export run on a loaded slot as happily as on the live game.
 *
 * PAST FIVE HUNDRED YEARS THE HISTORY IS A YEAR TO AN ENTRY (0.7.55;
 * HistorySave.foldOldYears()), folded by THE RULES below, so a folded year
 * is one entry that is already this book's row for it. Everything here that
 * counted entries as months counts HistorySave.monthsIn() instead - a row's
 * n, a rate's mean, a spell's months, an episode's length - and everything
 * that looked twelve entries back looks twelve MONTHS back
 * (HistorySave.back()); a flow reads a month at a time (aligned()), so it is
 * weighted by its months where it is added. A folded year has no single
 * months, so the WITHIN block leaves its cells blank.
 */
public final class YearBook {

    /** How a column's months become one number. */
    public enum Kind {
        /** A monthly flow - the row's months ADDED. GDP, births, tax, write-offs. */
        FLOW,
        /** A stock - the value in the row's LAST month. Population, cash, deposits. */
        LEVEL,
        /** A rate, a price or an index - the row's months AVERAGED. */
        RATE
    }

    public static final int MONTHS_A_YEAR   = 12;
    public static final int MONTHS_A_DECADE = 120;

    private YearBook() { }

    /* ==================================================================
       THE RULES

       One entry per series HistorySave keeps. The dynamic families - crime
       by cause, households by shape, the share registers, and each sector's
       net income and workers (0.7.4) - are matched by prefix, because their
       keys are made from enum names and company names at runtime and cannot
       be listed here.
       ================================================================== */

    /**
     * What a series IS, and one line saying what it means and in what unit.
     *
     * The note is not decoration. This file exists to be handed to something
     * that has never seen the game, and a column called "taxIndustrial" with no
     * gloss is a number nobody can use. The units especially: money here is in
     * thousands and rates are fractions, and a reader who assumes otherwise is
     * wrong by a factor of a thousand and confident.
     */
    private record Rule(Kind kind, String note) { }

    /**
     * Where a note names the city's money. Each city names its own since
     * 0.7.10 (Currency), so a rule cannot: the book writes the city's plural
     * in its place (write()), and noteOf() hands the rule back with this in
     * it.
     */
    public static final String MONEY = "{the city's money}";

    private static Map<String, Rule> rules() {
        Map<String, Rule> m = new LinkedHashMap<>();

        /* ---- flows: a figure FOR the month, so a row is the sum ---- */
        flow(m, "gdp", "GDP by expenditure, C+I+G+NX, in thousands");
        flow(m, "consumption", "C, the households' final purchases - the shops' sales and the rent - in thousands");
        flow(m, "investment", "I, construction work done plus the change in stock, in thousands");
        flow(m, "government", "G, government consumption - what the city's own services cost to provide, in thousands");
        flow(m, "netExports", "NX, exports less imports - negative when the city imports more, in thousands");
        flow(m, "revenue", "every government receipt, in thousands");
        flow(m, "surplus", "revenue less spending - negative is a deficit, in thousands");
        flow(m, "retiredGain", "the gain (loss) on debt retired, which the surplus carries and spending does not, in thousands");
        flow(m, "debtExchange", "the exchange gain (loss) on the city's foreign-currency debt, which the surplus carries and spending does not, in thousands");
        flow(m, "cityCapital", "the city's capital spending, buildings and works, which the surplus carries as spending, in thousands");
        flow(m, "births", "people born");
        flow(m, "deaths", "people who died, of all three causes together");
        flow(m, "arrivals", "people who moved in");
        flow(m, "departures", "people who left");
        flow(m, "totalWage", "the city's whole wage bill, in thousands");
        flow(m, "schoolBill", "what the schools cost the treasury net of tuition, in thousands");
        flow(m, "currentAccount", "exports less imports less interest paid abroad, in thousands");
        flow(m, "exportsAbroad", "sold abroad, in thousands");
        flow(m, "importsAbroad", "bought abroad, in thousands");
        flow(m, "bankWriteOffs", "loans the bank wrote off, in thousands");
        flow(m, "bankProfit", "the bank's net income - negative is a loss, in thousands");
        flow(m, "bankFees", "what the bank took in fees - accounts and new loans - in thousands");
        flow(m, "bankProvisions", "what the bank set aside for loan losses - the allowance's rise and what it wrote off beyond it - in thousands");
        flow(m, "bankDividends", "what the bank paid its owners, in thousands");
        flow(m, "capitalTaxAssessed", "capital gains tax assessed, cash and deferred, in thousands (HT1)");
        level(m, "capitalTaxOutstanding", "secured capital gains tax still unpaid, in thousands (HT1)");
        flow(m, "capitalTaxWrittenOff", "genuinely extinguished secured claims, noncash, in thousands (HT1)");
        flow(m, "capitalTaxConsolidated", "own-treasury claims consolidated without cash, in thousands (HT1)");
        flow(m, "unclaimedReceipts", "actual cash received as unclaimed property, in thousands (HT1)");
        flow(m, "custodyNoncash", "local acquisition book received in kind, no cash, in thousands (HT1)");
        flow(m, "custodyLoss", "custody asset cost extinguished, noncash, in thousands (HT1)");
        flow(m, "custodyDebtGain", "issuer carrying less received holder book on own-paper consolidation, noncash, in thousands (HT1)");
        flow(m, "custodyPaperRetired", "own-paper face actually consolidated after settlement, in thousands (HT1)");
        level(m, "custodyBook", "custody local security acquisition cost held, in thousands (HT1)");
        level(m, "custodyPaper", "custody city-paper face awaiting native retirement, in thousands (HT1)");
        level(m, "custodyPaperFinding", "explicit unmatched city-paper entitlement, a finding, in thousands (HT1)");
        level(m, "custodyUsd", "unclaimed US dollars held, not local cash or reserves (HT1)");
        level(m, "custodyCars", "unclaimed idle physical cars (HT1)");
        level(m, "custodyLossCarry", "inherited loss carry memo held, in thousands (HT1)");
        level(m, "custodyCouponDue", "record-date coupons awaiting actual payment, in thousands (HT1)");
        flow(m, "capitalGainsTax", "households' net capital gains tax paid to the treasury, in thousands (HT1)");
        flow(m, "dividendTax", "households' integrated dividend tax paid to the treasury, in thousands (HT1)");
        flow(m, "taxWage", "wage tax collected, in thousands");
        flow(m, "taxProperty", "property tax collected, in thousands");
        flow(m, "taxSales", "sales tax collected net of input credits, in thousands");
        flow(m, "taxBusiness", "profit tax from the bank and every sector except the food industry, in thousands");
        flow(m, "taxIndustrial", "the food industry's profit tax, kept on its own line, in thousands");
        flow(m, "contributions", "pension contributions collected, in thousands");
        flow(m, "pensionBill", "pensions paid, in thousands");
        flow(m, "healthBill", "healthcare's net cost to the treasury, in thousands");
        flow(m, "graduates", "people who gained a qualification this month, at every level");
        flow(m, "evicted", "out-of-work households that lost their home");
        flow(m, "eiPaid", "unemployment benefit paid, in thousands");
        flow(m, "eiPremiums", "unemployment premiums collected, in thousands");
        flow(m, "healthPremiums", "health premiums collected off wages, in thousands");
        flow(m, "studentGrants", "grants paid to students, in thousands");
        flow(m, "foodAssistance", "food assistance the treasury paid toward the households' groceries, in thousands (recorded since 0.7.43)");
        flow(m, "fedByAssistance", "baskets the food assistance paid for, at the price the shelf charged (recorded since 0.7.43)");
        flow(m, "studentLoanInterest", "interest the graduates paid on their student loans, in thousands");
        flow(m, "remittance", "the central bank's profit paid to the treasury, in thousands");
        flow(m, "diedOfIllness", "people the long sickness killed");
        flow(m, "deathsBabies", "deaths aged 0-5");
        flow(m, "deathsChildren", "deaths aged 6-12");
        flow(m, "deathsTeens", "deaths aged 13-17");
        flow(m, "deathsAdults", "deaths aged 18-69");
        flow(m, "deathsSeniors", "deaths aged 70 to 84");
        flow(m, "deathsElders", "deaths aged 85 and over");
        flow(m, "deathsOrphans", "deaths among children with no adult");
        flow(m, "deathsUnhoused", "deaths among people with no home");
        flow(m, "deathsKilled", "adults killed by violence");
        flow(m, "caughtNotHeld", "people arrested and released for want of a cell");
        flow(m, "stolen", "taken by theft, in thousands");
        flow(m, "safetyBill", "gross cost of police and prisons, in thousands");
        flow(m, "basketsAsked", "baskets the households asked for at the shelf price - a basket is a person-month of groceries (recorded since 0.7.45)");
        flow(m, "basketsHanded", "baskets the shops handed over (recorded since 0.7.45)");
        flow(m, HistorySave.RESEARCH_SPEND, "what research cost the month: the grants' posts and the labs' other costs, and the prizes the treasury paid the labs, in thousands (recorded since R5, in a city founded the 1900 way)");
        flow(m, "ipCharges", "patent service imports paid by private firms, already inside imports abroad, in thousands (recorded since R2c)");
        flow(m, "ipAccrued", "patent service imports accrued by production for the next strike, in thousands (recorded since R2c)");
        flow(m, "publicIpCharges", "patent licences the city's own works paid abroad at the strike, already inside imports abroad, in thousands (recorded since R2c-P)");
        flow(m, "publicIpAccrued", "patent licences the city's own works accrued for the next strike, in thousands (recorded since R2c-P)");

        /* ---- levels: a stock, so a row is where it STOOD at the end ---- */
        level(m, "cash", "the treasury's cash in hand - negative is an overdraft, in thousands");
        level(m, "debt", "the city's own borrowing outstanding, in thousands");
        level(m, "businessDebt", "what the private sector owes the bank, in thousands");
        level(m, "businessBonds", "the face of every business bond outstanding, in thousands (recorded since HD1)");
        level(m, "jobs", "posts the city offers");
        level(m, "workforce", "adults of working age - the students and the prisoners are still in it");
        level(m, "outOfWork", "people out of work - the labour force less the posts filled, the People screen's figure");
        level(m, "population", "people alive");
        level(m, "reservesUsd", "the treasury's foreign reserves, in thousands of US dollars");
        level(m, "foreignDebtUsd", "borrowing in someone else's money, in thousands of US dollars");
        level(m, "m0", "M0: what the central bank owes - every dollar it has made and not taken back, in thousands");
        level(m, "m2", "M2: what the public holds - the bank's deposits, households', sectors' and foreign, plus currency, in thousands");
        level(m, "advancesToTreasury", "what the treasury owes the central bank in advances - the printed overdraft, in thousands");
        level(m, "reserves", "the central bank's reserves liability - M0 less currency, in thousands");
        level(m, "bankDeposits", "deposits the bank has gathered, in thousands");
        level(m, "bankLent", "the bank's loan book, in thousands");
        level(m, "bankEquity", "the bank's capital - negative means it has failed, in thousands");
        level(m, "bankAllowance", "what the bank has set aside against the loans that will not come back, in thousands");
        level(m, "bankCapacity", "the most the bank may lend, in thousands");
        level(m, "bankBranches", "branches standing - zero is a city with no bank");
        level(m, "householdSavings", "households' savings all told, in thousands");
        level(m, "homes", "homes standing");
        level(m, "households", "households, the people outside the families included");
        level(m, "students", "people studying, and out of the labour supply while they are");
        level(m, "licences", "licence holders across every gated job");
        level(m, "unburied", "bodies with nowhere to go - they make the living ill");
        level(m, "outOfWorkOnEi", "people drawing unemployment benefit");
        level(m, "outOfWorkOffEi", "people whose claim has run out");
        level(m, "unhoused", "people with no home at all");
        level(m, "orphans", "children with no adult");
        level(m, "studentLoansOwed", "student debt outstanding, in thousands");
        level(m, "sickPastTwoMonths", "people sick longer than two months - the ring that kills");
        level(m, "prisoners", "people in a cell");
        level(m, "owners", "the owner families' adults, who take no job (recorded since BO1-S)");
        level(m, "constructionCapacity", "construction points the city can put out in a month");
        level(m, "fundValue", "the city's fund, everything it holds at the marks and its cash, in thousands (recorded since 0.7.39)");
        level(m, "fundPutIn", "what the city has put into its fund since it began - pay-ins, rescues, the bank's preferred - in thousands (recorded since 0.7.39)");
        level(m, "fundTakenOut", "what the city has taken out of its fund since it began - the monthly transfers and draw-outs - in thousands (recorded since 0.7.39)");
        level(m, "expectedLevel", "the price level the city expects against founding - what every money constant that prices something is struck at - 1.000 before the basket is based (recorded since 0.7.45)");
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) {
            String name = PriceIndex.COMPONENT_NAMES[k];
            level(m, HistorySave.indexKey(k), "the " + name + " component's own price level against founding, chained across every new basket (recorded since 0.7.45)");
            level(m, HistorySave.weightKey(k), "the " + name + " component's weight in the basket in force, a share - the year's last month, so a row is the basket that year ended on (recorded since 0.7.45)");
        }
        level(m, "basketLinkedAt", "the month the basket in force was struck - a change is a new basket, linked so the level runs on (recorded since 0.7.45)");
        level(m, "shelfPrice", "what a basket of groceries costs on the shelf, in thousands (recorded since 0.7.45)");
        level(m, "shelfFloor", "the floor under the shelf - the opening price at the expected level, or the stock's cost plus the mark-up if more - in thousands (recorded since 0.7.45)");
        level(m, "householdsAssisted", "households a food voucher was paid to (recorded since 0.7.45)");
        level(m, "mealMargin", "what the kitchens charge, a multiple of the food in a plate (recorded since 0.7.45)");
        level(m, "mealTargetMargin", "the multiple the kitchens aim at; what they charge moves a sixth of the way there a month (recorded since 0.7.45)");
        level(m, "luxuryMargin", "what the counters charge, a multiple of what a piece lands at (recorded since 0.7.45)");
        level(m, "luxuryTargetMargin", "the multiple the counters aim at (recorded since 0.7.45)");
        for (ResearchCatalog.Field field : ResearchCatalog.Field.values()) {
            level(m, HistorySave.researchersKey(field), "researchers at work in " + field.name().toLowerCase(java.util.Locale.ROOT)
                    + ", the city's own and the labs' - the year's last month (recorded since R5, in a city founded the 1900 way)");
        }

        /* ---- rates, prices and indices: a row is the AVERAGE ---- */
        rate(m, "interestRate", "what the city pays to borrow, a fraction a year");
        rate(m, "minimumWage", "the dial, in founding money: thousands a month at founding prices - the least any job may pay, before the cost of living lifts it");
        rate(m, "unskilledPremium", "what an unskilled post pays over its band's base, a multiple");
        rate(m, "skilledShare", "share of adults holding at least a diploma");
        rate(m, "schoolCoverage", "basic schooling coverage, at the narrowest of the three stages");
        rate(m, "energyRatio", "power delivered over power drawn, capped at 1 - under 1 is a shortage");
        rate(m, "waterRatio", "water delivered over water drawn, capped at 1");
        rate(m, "roadRatio", "road throughput, 1 is free flow and 0.35 is the floor");
        rate(m, "sickRate", "share of the workforce off sick");
        rate(m, "outbreak", "an outbreak's extra share of the workforce off sick, over what the city's care explains; 0 between outbreaks (recorded since 0.7.46)");
        rate(m, "careCoverage", "general-care coverage");
        rate(m, "sickRecovery", "share of the long sick who got better");
        rate(m, "landPrice", "what the world asks the city for ground, per square foot in thousands of US dollars since 0.7.6 (local money before)");
        rate(m, "foodPrice", "food, per unit in thousands");
        rate(m, "materialsPrice", "construction material, per unit in thousands");
        rate(m, "orePrice", "iron ore at the export floor, per tonne in thousands");
        rate(m, "rentPrice", "rent, per month in thousands");
        rate(m, "fxRate", MONEY + " per US dollar - 1.000 at founding, HIGHER is a fallen currency");
        rate(m, "fxParity", MONEY + " per US dollar where a basket costs the same here and abroad - where the rate is pulled back to (recorded since 0.7.35)");
        rate(m, "fxFair", MONEY + " per US dollar where parity's trend and the real rate gap, the balance and the vault's cover put the rate, before the market's swing and the interventions (recorded since XR1)");
        rate(m, "fxMarket", "how far the rate sat from that level, a fraction, positive weaker - the market's swing and the interventions (recorded since XR1)");
        rate(m, "fxShadow", MONEY + " per US dollar where the float's rule put the rate, whatever the regime held it at - the rate itself under Lean and Float (recorded since XR2)");
        rate(m, "fxCover", "the vault's cover in months of imports, at most 99 (recorded since XR2)");
        rate(m, "priceIndex", "the basket against its base month, 1.000 at the base - struck again every ten years since 0.7.43 and chained, so the level runs on unbroken");
        rate(m, "usPrices", "the game dollar's price level since founding, 1.000 at founding - the US prices, which a reform does not touch (recorded since LB3)");
        rate(m, "expectedInflation", "what the city expected inflation to be, a fraction a year - the target weighted by credibility, recent inflation by the rest (recorded since 0.7.42)");
        rate(m, "credibility", "how far the city believed the central bank, " + Expectations.KMIN + " to " + Expectations.KMAX
                + " - the weight expected inflation puts on the target (recorded since 0.7.42)");
        rate(m, "policyRate", "the central bank's policy rate - the dial, by hand or by the autopilot - a fraction a year");
        rate(m, "bankPrime", "what a sound business pays the bank - its four costs added up - a fraction a year");
        rate(m, "bankDepositRate", "what the bank paid its savers, a fraction a year");
        rate(m, "bankStrain", "the weighted book over capacity - the tighter of what its capital and its gathered deposits carry - clamped at 10; past 1 it is over one of them, which cost every borrower a premium until 0.7.7 and costs nobody one now");
        rate(m, "bankCapitalRatio", "the bank's equity over its risk-weighted book, clamped at 10; the minimum is the saved capital rule");
        rate(m, "bankCapitalTarget", "the capital ratio the bank chooses to hold: the saved minimum and a buffer for losses and prudential rules");
        rate(m, "bankReturnOnEquity", "the bank's month of net income over the equity it opened with, a year");
        rate(m, "bankLeverageRatio", "the bank's equity over everything on its sheet, clamped at 10; the floor is the saved leverage rule (recorded since 0.7.46)");
        rate(m, "bankLeverageTarget", "the leverage ratio the bank chooses to hold: the minimum scaled by its capital target's buffer (recorded since 0.7.46)");
        rate(m, "crimeRate", "crimes per 100,000 people a year - Canada is 5,585");
        rate(m, "policeCoverage", "staffed officers against full coverage, which is 360 per 100,000");
        rate(m, "landUse", "land allocated over land owned");
        rate(m, "hunger", "share of the city short of a basket a month, struck at the top of the month on the last sale (recorded since 0.7.45)");
        rate(m, HistorySave.EQUIPMENT_FITTED, "the share of the equipment standing that is fitted, 0 to 1 - from the first month with equipment to count, the months before it not recorded (recorded since R5, in a city founded the 1900 way)");
        rate(m, "hungerPricedOut", "of the hunger, the share who could not afford a basket at the price - the rest the shelves left short (recorded since 0.7.45)");
        // The world's moneys (WN4): kept only by a city with a world file, a rate and not money of the city's.
        for (String code : WorldMoneys.EIGHT) {
            if (!code.equals(Nations.DOLLAR)) rate(m, HistorySave.worldRateKey(code), "units of " + code + " to the US dollar, HIGHER is a weaker " + code + " (recorded since WN4, with a world file)");
        }
        // ...and the eight central banks' policy rates (XR4), the dollar's too: a rate, and not money of the city's.
        for (String code : WorldMoneys.EIGHT) {
            rate(m, HistorySave.policyRateKey(code), "the policy rate of the " + code + " central bank, a fraction a year (recorded since XR4, with a world file)");
        }
        rate(m, HistorySave.WORLD_CYCLE, "the dollar's cycle against the world's moneys, a log, positive when the dollar is strong (recorded since WN4, with a world file)");
        rate(m, HistorySave.WORLD_RISK_OFF, "the risk-off level, a log: 0 in calm, positive while money runs to safety, fading by half in three months (recorded since WN4, with a world file)");
        return m;
    }

    private static void flow(Map<String, Rule> m, String k, String note)  { m.put(k, new Rule(Kind.FLOW, note)); }
    private static void level(Map<String, Rule> m, String k, String note) { m.put(k, new Rule(Kind.LEVEL, note)); }
    private static void rate(Map<String, Rule> m, String k, String note)  { m.put(k, new Rule(Kind.RATE, note)); }
    /**
     * The runtime families, matched on the part before the colon.
     *
     * The two share prefixes are taken from HistorySave's own key builders
     * rather than typed again here - they were typed again in the first cut and
     * were wrong ("price:" against the real "sharePrice:"), which put every
     * company in the city under "no rule declared". A prefix that is READ from
     * the thing it has to match cannot drift from it.
     */
    private static Map<String, Rule> prefixRules() {
        Map<String, Rule> m = new LinkedHashMap<>();
        m.put("crime:", new Rule(Kind.FLOW, "crimes of that cause"));
        m.put("powerFlow:", new Rule(Kind.FLOW, "struck dispatch energy in kWh, or row fuel units; source month is powerLevel:dispatchMonth"));
        m.put("powerMoney:", new Rule(Kind.FLOW, "power clearing receipts or fuel/upkeep payments in thousands; payments name their own source month"));
        m.put("powerPrice:", new Rule(Kind.RATE, "power tariff or clearing/marginal price, thousands per kWh"));
        m.put("powerLevel:", new Rule(Kind.LEVEL, "power observation: source month, firm/peak/load/unserved kW at the strike"));
        m.put("households:", new Rule(Kind.LEVEL, "households of that shape standing"));
        m.put(HistorySave.priceKey(""), new Rule(Kind.RATE, "the dealer's quote per founding share, in thousands"));
        m.put(HistorySave.valueKey(""), new Rule(Kind.RATE, "fair value per founding share, in thousands"));
        m.put(HistorySave.netIncomeKey(""), new Rule(Kind.FLOW, "that sector's net income after tax - negative is a loss, in thousands"));
        m.put(HistorySave.workersKey(""), new Rule(Kind.LEVEL, "that sector's posts filled - the people it employs"));
        return m;
    }

    private static final Map<String, Rule> RULES = rules();
    private static final Map<String, Rule> PREFIXES = prefixRules();

    /**
     * The rule for a series, or null if nobody has declared one.
     *
     * Null rather than a guess or an exception: a player mid-run must still get
     * a file, and a wrong fold quoted as fact is worse than a named unknown.
     * The writer shows an unruled series as a December value AND says so;
     * YearBookCheck fails, which is where it should be caught.
     */
    public static Kind kindOf(String series) {
        Rule rule = ruleFor(series);
        return rule == null ? null : rule.kind();
    }

    /** What a series means, in one line, or null if nobody has said. */
    public static String noteOf(String series) {
        Rule rule = ruleFor(series);
        return rule == null ? null : rule.note();
    }

    private static Rule ruleFor(String series) {
        Rule exact = RULES.get(series);
        if (exact != null) return exact;
        for (Map.Entry<String, Rule> e : PREFIXES.entrySet()) {
            if (series.startsWith(e.getKey())) return e.getValue();
        }
        return null;
    }

    /** Every series in this history that nobody has declared a rule for. */
    public static List<String> unruled(HistorySave history) {
        List<String> out = new ArrayList<>();
        for (String name : history.seriesByName().keySet()) {
            if (kindOf(name) == null) out.add(name);
        }
        return out;
    }

    /* ==================================================================
       THE DERIVED COLUMNS

       Same argument as HistorySave's: nothing derived is stored, because a
       stored copy is a second number that can disagree with the two it came
       from. These are computed here, from the aligned series, so a month
       missing from an input is missing from the result.
       ================================================================== */

    private static final class Column {
        final String name;
        final Kind kind;
        final double[] monthly;
        final String note;
        Column(String name, Kind kind, double[] monthly, String note) {
            this.name = name; this.kind = kind; this.monthly = monthly; this.note = note;
        }
    }

    /* ==================================================================
       THE DERIVED SERIES THAT TWO SCREENS BOTH WANT

       These are public and they live here because they were struck TWICE:
       once for the book and once in HistoryScreen.historyValues() for the
       Reports chart, from the same wrong denominator. Both said 5.5%
       unemployment on a city with more posts than people to fill them, and
       fixing one left the other quietly wrong - the chart is the copy a
       player actually looks at.

       It is the same argument as PopulationManager.getUnemployed(), whose own
       comment says it lives in one place because "the wage bill was once
       computed in two places ... and the copies disagreed". One definition,
       and the graph and the file cannot disagree about the same city again.
       ================================================================== */

    /**
     * Who is actually available to work: the workforce less the people who
     * are not looking.
     *
     * `workforce` is NOT the labour force and never was - it still counts
     * every full-time student, every prisoner and (BO1-S) every owner-family
     * adult, who takes no job. PopulationManager takes
     * all three off in getLabourForce(), and its comment records that counting
     * students as job-seekers was already found and fixed once, on the People
     * screen, in September. This is that same subtraction, done off a saved
     * history instead of a live city.
     *
     * A history from before students, prisoners or owners were recorded contributes
     * nothing rather than a zero, which leaves the labour force reading as
     * the old `workforce` for those months - wrong in the same direction as
     * before, but only where the file has nothing better to offer.
     */
    public static double[] labourForce(HistorySave h) {
        return labourForce(h.aligned("workforce"), h.aligned("students"), h.aligned("prisoners"), h.aligned("owners"));
    }

    /** labourForce() off the four series, whole or a tail of them alike (UP2): one definition. */
    static double[] labourForce(double[] workforce, double[] students, double[] prisoners, double[] owners) {
        double[] out = new double[workforce.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = workforce[i]
                    - (Double.isNaN(students[i])  ? 0 : students[i])
                    - (Double.isNaN(prisoners[i]) ? 0 : prisoners[i])
                    - (Double.isNaN(owners[i])    ? 0 : owners[i]);
        }
        return out;
    }

    /**
     * Posts with somebody in them - the labour force less the pool.
     *
     * `jobs` is posts OFFERED. A city can hold more posts than workers, and
     * slot 3 held about eleven thousand it could not fill for seventy years,
     * so the number of people being paid is neither the posts nor the labour
     * force. Where the pool was not recorded the smaller of the two is the
     * closest a history can get, and it is right whenever the city is not
     * simultaneously short of workers AND carrying unemployment.
     */
    public static double[] filledPosts(HistorySave h) {
        return filledPosts(labourForce(h), h.aligned("jobs"), h.aligned("outOfWork"));
    }

    /** filledPosts() off the labour force, the posts and the pool, whole or a stretch of them alike (LB3, CityMeasures at a month): one definition. */
    static double[] filledPosts(double[] force, double[] jobs, double[] pool) {
        double[] out = new double[force.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = Double.isNaN(pool[i])
                    ? Math.min(force[i], jobs[i])
                    : Math.max(0, force[i] - pool[i]);
        }
        return out;
    }

    /** THE definition of the city's unemployment rate off a history. */
    public static double[] unemployment(HistorySave h) {
        return unemployment(labourForce(h), h.aligned("jobs"), h.aligned("outOfWork"));
    }

    /**
     * unemployment()'s last {@code n} entries and no more of it (UP2), value for value: every
     * input is read a month at a time, so the tail of the rate is the rate off the tails of
     * its inputs. The header's OUT OF WORK tile draws ten years of it.
     */
    public static double[] unemploymentTail(HistorySave h, int n) {
        return unemployment(labourForce(h.alignedTail("workforce", n), h.alignedTail("students", n),
                h.alignedTail("prisoners", n), h.alignedTail("owners", n)), h.alignedTail("jobs", n), h.alignedTail("outOfWork", n));
    }

    /** unemployment() off the labour force, the posts and the pool, whole or a tail of them alike (UP2): one definition. */
    static double[] unemployment(double[] force, double[] jobs, double[] pool) {
        double[] out = new double[force.length];
        for (int i = 0; i < out.length; i++) {
            double whoIsOut = Double.isNaN(pool[i]) ? Math.max(0, force[i] - jobs[i]) : pool[i];
            out[i] = force[i] > 0 ? Math.max(0, whoIsOut / force[i]) : Double.NaN;
        }
        return out;
    }

    /**
     * THE definition of the average wage off a history: the wage bill over
     * the posts that are FILLED.
     *
     * Not over the workforce. On slot 3 that denominator carried 96,000
     * students and 1,360 prisoners who are paid nothing, and the line a
     * player reads against rent came out 5% low in a quiet decade and further
     * out once the universities filled.
     */
    public static double[] averageWage(HistorySave h) {
        return averageWage(h.aligned("totalWage"), filledPosts(h));
    }

    /** averageWage() off the wage bill and the posts filled, whole or a stretch of them alike (LB3, CityMeasures at a month): one definition. */
    static double[] averageWage(double[] bill, double[] filled) {
        double[] out = new double[bill.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = filled[i] > 0 ? bill[i] / filled[i] : Double.NaN;
        }
        return out;
    }

    /**
     * Output in FOUNDING money, a month at a time: nominal GDP over the price
     * index.
     *
     * Jerus, 2026-09-14: "for the graphs, i want real gdp, aka a graph that
     * shows inflation adjusted gdp." Nominal GDP rises when the city makes
     * more AND when the same things cost more, and those are opposite news.
     * Divided by the INDEX rather than deflated month by month, because the
     * index is already a ratio to the founding basket (chained through every
     * new one since 0.7.43) - so this comes out in
     * the same money every other founding-money figure is quoted in, and is
     * comparable across a currency reform for the same reason the index is.
     *
     * Struck here once (0.7.5) for the book's column, the Reports chart's
     * line and the recession test, which had been two copies of one division.
     */
    public static double[] realGdp(HistorySave h) {
        return real(h, "gdp");
    }

    /**
     * ...and a rolling YEAR of it, which is what the Reports page draws and
     * what a recession is read off.
     *
     * Jerus, 2026-09-14: "make real gdp a rolling figure, not the monthly
     * snapshot." A single month of this city's output is mostly noise - one
     * mine opening, one mill shedding a shift - and twelve months summed is
     * what an economy's output actually means. Summed rather than averaged,
     * so the number IS a year of output.
     *
     * NaN until there are twelve months behind it, deliberately: a "year"
     * drawn from seven months is not a year, and a line that starts low and
     * climbs for its first year would look like growth that never happened.
     * A NaN inside the window poisons that window and nothing else.
     */
    public static double[] realGdpYear(HistorySave h) {
        return rollingYear(realGdp(h), h);
    }

    /**
     * NOMINAL GDP, a rolling year of it (GY1): what the graph's "GDP (yr)" line draws, so it sits on
     * the same axis as the public debt, a stock the size of a year or more of output.
     *
     * Jerus, 2026-11-20: "in the graph, gdp can be shown yearly not monthly, sure real is yearly, but
     * not normal, basically i want to be able to compare gdp with public debt". The month's GDP is
     * a flow of twelve months to the year and the debt is a level, so the two lines sat a factor of
     * twelve (and more) apart and said nothing to each other. This is realGdpYear() without the price
     * index - the same twelve months summed by the same rollingYear(), NaN until there are twelve
     * behind each month for the same reason (a "year" of seven months is not a year) - so the nominal
     * line and the real one are the same measure in two moneys. The monthly line is still there as
     * "GDP (month)".
     */
    public static double[] gdpYear(HistorySave h) {
        return rollingYear(h.aligned("gdp"), h);
    }

    /**
     * GDP per person, a month at a time (GDV2): the graph's "GDP per capita (yr)", gdpYear() over the
     * people on average across the same twelve months (the population summed the way rollingYear()
     * sums, over twelve); the figure Game.getGdpPerPerson() puts on the screens. NaN where there is no
     * year of output or of people behind the month. WHY: the graph multiplied one month's output by
     * twelve and divided by that month's people - "the cheap version", which jumped on every builders'
     * burst (GDV1) and read a growing city low. GDP per capita is a year's GDP over the year's average
     * (mid-year) population (World Bank, WDI NY.GDP.PCAP.CD).
     */
    public static double[] gdpPerPersonYear(HistorySave h) {
        double[] year = gdpYear(h), people = rollingYear(h.aligned("population"), h);
        double[] out = new double[year.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = people[i] > 0 && !Double.isNaN(year[i]) ? year[i] / (people[i] / MONTHS_A_YEAR) : Double.NaN;
        }
        return out;
    }

    /**
     * The city's public debt over a year of its output, a month at a time (GY1): the graph's "Debt to
     * GDP". A fraction - 1.5 is 150% - as every other "percent" line the graph draws is, so the screen
     * prints it the way it prints unemployment.
     *
     * Jerus, 2026-11-20: "perhaps a debt to gdp ratio on the graph options". The debt series (the
     * city's own borrowing outstanding, as that month ended) over gdpYear() at the same month: the
     * measure the debt limit reads (AutoBuilder.ratio(), 0.7.81: debt over a year of output) and the
     * rankings' "debt" share (CityMeasures), drawn as a line. NaN where there is no year of output
     * behind the month yet or the year's GDP is not positive - no figure, never a division by zero -
     * and where the debt itself was not recorded; owing nothing against a year of output is 0.
     * Before the first twelve months the debt limit scales the output up from fewer months and this
     * line draws nothing: the graph does not draw a year it has not lived (realGdpYear()).
     */
    public static double[] debtToGdp(HistorySave h) {
        double[] debt = h.aligned("debt"), year = gdpYear(h);
        double[] out = new double[debt.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = year[i] > 0 ? debt[i] / year[i] : Double.NaN;
        }
        return out;
    }

    /**
     * Twelve months summed, ending at each month; NaN before the twelfth, and wherever the window holds a NaN.
     *
     * Twelve MONTHS, not entries (0.7.55): a folded year is all twelve of
     * its own, and a window that reaches into one takes the months of it it
     * needs at its monthly average - the series is a month at a time
     * (HistorySave.aligned()) - so the line runs on across the fold. Summed
     * oldest first, as it always was.
     */
    private static double[] rollingYear(double[] monthly, HistorySave h) {
        return rollingYear(monthly, 0, 0, h);
    }

    /**
     * rollingYear() for the axis entries {@code outFirst} on, off a series that begins at entry
     * {@code base} (UP2): {@code monthly[x]} is axis entry base + x, and the result's [x] is entry
     * outFirst + x. The sums are the same sums in the same order, so a tail of the year is the
     * year's tail value for value, provided {@code base} is where the twelve months behind
     * entry outFirst begin (realGrowthTail() finds it).
     */
    private static double[] rollingYear(double[] monthly, int base, int outFirst, HistorySave h) {
        int end = base + monthly.length;
        double[] out = new double[end - outFirst];
        int from = outFirst < end ? h.firstInWindow(h.getMonth().get(outFirst), MONTHS_A_YEAR) : end;
        for (int i = outFirst; i < end; i++) {
            int through = h.getMonth().get(i), covered = 0;
            while (from < i && h.getMonth().get(from) < through - MONTHS_A_YEAR + 1) from++;
            double sum = 0;
            boolean clean = true;
            for (int k = from; k <= i; k++) {
                double value = monthly[k - base];
                if (Double.isNaN(value)) { clean = false; break; }
                int in = h.monthsInWindow(k, through, MONTHS_A_YEAR);
                covered += in;
                sum += in == 1 ? value : value * in;
            }
            out[i - outFirst] = clean && covered == MONTHS_A_YEAR ? sum : Double.NaN;
        }
        return out;
    }

    /**
     * Any money series in FOUNDING money, a month at a time: divided by the
     * price index the way realGdp() is, so GDP's four parts and GDP itself
     * are the same money and the layers under the line add up to it. NaN
     * where either is not recorded, or the index is not positive.
     *
     * GDP IN LAYERS (0.7.6). Jerus: "breaking it down" - the Reports page's
     * real GDP drawn as what it is made of. The four parts are history
     * series of their own now (HistorySave, GDP in layers), and this and
     * realYear() put them in the same money as the line: deflated as
     * realGdp() is, summed as realGdpYear() is.
     */
    public static double[] real(HistorySave h, String key) {
        return real(h.aligned(key), h.aligned("priceIndex"));
    }

    /** real() off the two series, whole or a tail of them alike (UP2): one definition. */
    private static double[] real(double[] nominal, double[] index) {
        double[] out = new double[nominal.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = index[i] > 0 ? nominal[i] / index[i] : Double.NaN;
        }
        return out;
    }

    /**
     * GDP's four parts, as HistorySave names them (0.7.6): C, I, G and NX, in
     * the order they stack. Their sum is "gdp" for the month, to the cent.
     */
    public static final String[] GDP_PARTS = { "consumption", "investment", "government", "netExports" };

    /**
     * ...and a rolling YEAR of one of them in founding money (0.7.6), summed
     * as realGdpYear() is - so a year of consumption, investment, government
     * and net exports adds up to the year of real GDP it is part of. NaN
     * until twelve months of it are behind the month, which on a save from
     * before the parts were kept is twelve months after it first played one.
     */
    public static double[] realYear(HistorySave h, String key) {
        return rollingYear(real(h, key), h);
    }

    /**
     * Inflation YEAR ON YEAR - the price index against its own reading twelve
     * months earlier, the window PriceIndex uses. A month of this game holds a
     * harvest and a shipping bill, and the month-on-month rate is mostly
     * those. The first twelve months have no reading rather than a made-up
     * zero. The book's column and the chart's line, struck once (0.7.5).
     */
    public static double[] inflation(HistorySave h) {
        double[] index = h.aligned("priceIndex");
        double[] out = new double[index.length];
        for (int i = 0; i < out.length; i++) {
            int back = h.back(i, MONTHS_A_YEAR);    // twelve months back, a folded year's year before (0.7.55)
            double then = back >= 0 ? index[back] : Double.NaN;
            out[i] = then > 0 ? index[i] / then - 1 : Double.NaN;
        }
        return out;
    }

    /**
     * One component's inflation over the last year (0.7.45; PriceIndex
     * COMPONENTS order): its chained level now against twelve months before,
     * off the history's line for it - NaN until a year of the line is
     * recorded, which on a city older than 0.7.45 is its first year on this
     * build. Policy's basket bar labels each part with it.
     */
    public static double componentInflation(HistorySave h, int component) {
        return h.changeOver(HistorySave.indexKey(component), MONTHS_A_YEAR);
    }

    /**
     * A foreign series, as the graphs draw it since the moneys reform themselves (CUR1; HistoryScreen.historyValues()): HistorySave keeps the
     * in-game dollar's figures and every rate to it in the founding's units, so the dollar's amounts and price level are divided by the dollar's
     * unit, the city's money to the dollar is multiplied by it, and a nation's money to the dollar by the dollar's over its own, whichever of
     * the two dropped zeros (REV-CUR1 15: a nation's rate was left as it was when the dollar alone had). Any other series, and every series
     * with no reform to read the units from (null), as it was; and the US price level (usPrices) always, a ratio of two prices in one money.
     */
    static double[] inTodaysUnits(String name, double[] series, MoneyReform reform) {
        if (reform == null) return series;
        double factor;
        switch (name) {
            case "reservesUsd": case "foreignDebtUsd": case "custodyUsd": case "landPrice":
                factor = 1 / reform.usdUnit();
                break;
            case "fxRate": case "fxParity": case "fxFair": case "fxShadow":
                factor = reform.usdUnit();
                break;
            default: {
                String code = name.startsWith("fx") ? name.substring(2) : "";
                // A money is three capitals (fxMarket and fxCover are not one); the rate of one that dropped none still moves with the dollar.
                if (code.length() != 3 || !code.equals(code.toUpperCase(java.util.Locale.ROOT)) || !HistorySave.worldRateKey(code).equals(name)) return series;
                factor = reform.usdUnit() / reform.unit(code);
            }
        }
        if (factor == 1) return series;
        double[] out = new double[series.length];
        for (int i = 0; i < out.length; i++) out[i] = series[i] * factor;
        return out;
    }

    private static List<Column> columns(HistorySave h, MoneyReform reform) {
        List<Column> out = new ArrayList<>();

        double[] arrivals  = h.aligned("arrivals");
        double[] leavers   = h.aligned("departures");
        double[] exports   = h.aligned("exportsAbroad");
        double[] imports   = h.aligned("importsAbroad");

        int n = h.months();

        out.add(new Column("unemployment", Kind.RATE, unemployment(h),
                "people out of work over the labour force (workforce less students and prisoners);"
                + " before the pool was recorded, the labour force less the posts offered"));

        out.add(new Column("averageWage", Kind.RATE, averageWage(h),
                "the wage bill over the posts that are FILLED, in thousands a month"));

        out.add(new Column("labourForce", Kind.LEVEL, labourForce(h),
                "people available to work - the workforce less the students and the prisoners"));

        out.add(new Column("realGdp", Kind.FLOW, realGdp(h),
                "output in FOUNDING money - nominal GDP divided by the price index"));

        out.add(new Column("inflation", Kind.RATE, inflation(h),
                "the price index against its own reading twelve months earlier"));

        double[] netMigration = new double[n];
        double[] tradeBalance = new double[n];
        for (int i = 0; i < n; i++) {
            netMigration[i] = arrivals[i] - leavers[i];
            tradeBalance[i] = exports[i] - imports[i];
        }
        out.add(new Column("netMigration", Kind.FLOW, netMigration, "arrivals less departures"));
        out.add(new Column("tradeBalance", Kind.FLOW, tradeBalance, "exports less imports"));

        for (String name : h.seriesByName().keySet()) {
            Kind kind = kindOf(name);
            out.add(new Column(name, kind == null ? Kind.LEVEL : kind, inTodaysUnits(name, h.aligned(name), reform),
                    kind == null ? "NO RULE DECLARED - folded as an end-of-row value, which is WRONG if it is a flow"
                                 : noteOf(name)));
        }
        return out;
    }

    /* ==================================================================
       THE FOLD
       ================================================================== */

    /**
     * A row's value for a column, by that column's own rule.
     *
     * Each entry weighs its months (0.7.55): a folded year's flow, read a
     * month at a time, adds its twelve, and its rate counts twelve times in
     * a mean - so a decade that is half folded years and half months is a
     * decade of months either way. For a history that has never folded,
     * every weight is one and the arithmetic is what it was.
     */
    private static double fold(Column c, int from, int to, HistorySave h) {
        switch (c.kind) {
            case FLOW: {
                double sum = 0;
                for (int i = from; i <= to; i++) {
                    if (Double.isNaN(c.monthly[i])) return Double.NaN;
                    int w = h.monthsIn(i);
                    sum += w == 1 ? c.monthly[i] : c.monthly[i] * w;
                }
                return sum;
            }
            case LEVEL:
                return c.monthly[to];
            default: {
                double sum = 0; int seen = 0;
                for (int i = from; i <= to; i++) {
                    if (Double.isNaN(c.monthly[i])) continue;
                    int w = h.monthsIn(i);
                    sum += w == 1 ? c.monthly[i] : c.monthly[i] * w;
                    seen += w;
                }
                return seen == 0 ? Double.NaN : sum / seen;
            }
        }
    }

    /** The months axis entries from..to hold (0.7.55): a row's n. */
    private static int monthsIn(HistorySave h, int from, int to) {
        int n = 0;
        for (int i = from; i <= to; i++) n += h.monthsIn(i);
        return n;
    }

    /** A row's worst or best SINGLE month: a folded year has none, so it is passed over (0.7.55). */
    private static double worst(Column c, int from, int to, boolean high, HistorySave h) {
        double best = Double.NaN;
        for (int i = Math.max(from, h.yearlyPoints()); i <= to; i++) {
            double v = c.monthly[i];
            if (Double.isNaN(v)) continue;
            if (Double.isNaN(best) || (high ? v > best : v < best)) best = v;
        }
        return best;
    }

    /* ==================================================================
       THE TABLES, ONCE, FOR THE TEXT AND THE CSV (0.7.16)

       Jerus, 2026-09-28, asked whether the book should print "to an excel
       file? with columns and rows?", and chose: "csv if its cheaper token
       wise to read than xlsx, also keep the txt". So the export writes each
       book's two tables again as CSV beside its text (Game.writeBooks()).

       ONE TABLE, TWO SPELLINGS. Each table is built once, every cell already
       the string the text prints (compact(), Locale.ROOT), and the text's
       tab-separated block and the CSV file are both joins of that one
       object. A CSV struck by a second pass over the history would be a
       second number that could disagree with the first - the argument the
       derived columns above are built on - and a reader holding both files
       would have no way to tell which was right.

       THE CSV IS THE TABLES AND NOTHING ELSE. The preamble, the column guide
       and WHAT HAPPENED stay in the text: a spreadsheet wants rows under one
       header. RFC 4180 - a comma between fields, one header row, CRLF after
       every record, a field quoted only when it holds a comma, a quote or a
       line break - and no byte-order mark, because every header and every
       cell is plain ASCII and Excel reads an ASCII file without one.
       ================================================================== */

    /**
     * One of the book's tables: its column names and its rows, each cell the
     * string the text prints - an empty string where the text is blank.
     */
    public record Table(List<String> header, List<List<String>> rows) {

        public Table {
            header = List.copyOf(header);
            List<List<String>> copied = new ArrayList<>(rows.size());
            for (List<String> row : rows) copied.add(List.copyOf(row));
            rows = List.copyOf(copied);
        }

        /** As the text prints it: a tab between cells and a newline after every line, the header first. */
        String tabbed() {
            StringBuilder out = new StringBuilder();
            out.append(String.join("\t", header)).append('\n');
            for (List<String> row : rows) out.append(String.join("\t", row)).append('\n');
            return out.toString();
        }

        /** As RFC 4180 writes it: a comma between fields and CRLF after every record, the header first. */
        public String csv() {
            StringBuilder out = new StringBuilder();
            csvRecord(out, header);
            for (List<String> row : rows) csvRecord(out, row);
            return out.toString();
        }
    }

    private static void csvRecord(StringBuilder out, List<String> fields) {
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) out.append(',');
            out.append(csvField(fields.get(i)));
        }
        out.append("\r\n");
    }

    /**
     * One CSV field, quoted only when it has to be: a comma, a double quote or
     * a line break inside it, and a quote inside is doubled. A space or a
     * colon is no reason - "sharePrice:Real Estate" goes out as it is.
     */
    static String csvField(String s) {
        boolean quote = s.indexOf(',') >= 0 || s.indexOf('"') >= 0
                     || s.indexOf('\n') >= 0 || s.indexOf('\r') >= 0;
        return quote ? '"' + s.replace("\"", "\"\"") + '"' : s;
    }

    /**
     * A book, built once: the text the reader gets and the two tables in it.
     *
     * The tables are here even when the text prints none - a city that has
     * lived no months, or a book with no [~] column and so no WITHIN block -
     * as the header the text's table would have opened with and no rows. The
     * export writes every file every time, so a CSV from an older export is
     * not left beside a text that has moved on - unless its own write failed,
     * which the export's message says.
     */
    public static final class Book {
        private final String text;
        private final Table table;
        private final Table within;

        private Book(String text, Table table, Table within) {
            this.text = text;
            this.table = table;
            this.within = within;
        }

        /** The whole text file, exactly what years() and decades() return. */
        public String text()  { return text; }
        /** The YEARS (or DECADES) table: the row, mo, n and every column shown. */
        public Table table()  { return table; }
        /** The WITHIN table: the row, then each [~] column's worst and best month, .lo and .hi. */
        public Table within() { return within; }
    }

    /* ==================================================================
       THE FILE
       ================================================================== */

    /** The book a year to the row, in the city's own money's name (0.7.10). */
    public static String years(HistorySave h, Currency money)   { return yearBook(h, money).text(); }
    /** ...and a decade to the row. */
    public static String decades(HistorySave h, Currency money) { return decadeBook(h, money).text(); }

    /** The year book whole - its text and its tables - for an export that writes both (0.7.16). */
    public static Book yearBook(HistorySave h, Currency money)   { return write(h, MONTHS_A_YEAR, money, null); }
    /** ...with the foreign figures in today's units (CUR1: HistorySave keeps the founding's; `reform` null keeps them as they were). */
    public static Book yearBook(HistorySave h, Currency money, MoneyReform reform)   { return write(h, MONTHS_A_YEAR, money, reform); }
    /** ...and the decade book. */
    public static Book decadeBook(HistorySave h, Currency money) { return write(h, MONTHS_A_DECADE, money, null); }
    /** ...with the foreign figures in today's units, as yearBook() with a reform. */
    public static Book decadeBook(HistorySave h, Currency money, MoneyReform reform) { return write(h, MONTHS_A_DECADE, money, reform); }

    private static Book write(HistorySave history, int span, Currency money, MoneyReform reform) {
        StringBuilder out = new StringBuilder(1 << 16);
        int months = history.months();
        String unit = span == MONTHS_A_YEAR ? "year" : "decade";
        String tag  = span == MONTHS_A_YEAR ? "yr" : "dec";

        if (months < 1) {
            return new Book(GameVersion.title() + " - " + unit + " book\nThe city has lived no months yet.\n",
                    new Table(List.of(tag, "mo", "n"), List.of()),
                    new Table(List.of(tag), List.of()));
        }

        List<Column> cols = columns(history, reform);
        List<Integer> axis = history.getMonth();
        int first = axis.get(0), last = axis.get(months - 1);

        /* --------- the rows, as index ranges into the month axis --------- */
        List<int[]> rows = new ArrayList<>();   // {fromIndex, toIndex}
        int startIndex = 0;
        for (int i = 1; i <= months; i++) {
            boolean end = (i == months)
                    || bucket(axis.get(i), span) != bucket(axis.get(startIndex), span);
            if (end) { rows.add(new int[]{startIndex, i - 1}); startIndex = i; }
        }

        /* --------- fold everything, then drop what never moved --------- */
        Map<String, double[]> folded = new LinkedHashMap<>();
        List<Column> shown = new ArrayList<>();
        List<String> silent = new ArrayList<>();
        for (Column c : cols) {
            double[] values = new double[rows.size()];
            boolean anything = false;
            for (int r = 0; r < rows.size(); r++) {
                values[r] = fold(c, rows.get(r)[0], rows.get(r)[1], history);
                if (!Double.isNaN(values[r]) && values[r] != 0) anything = true;
            }
            if (anything) { shown.add(c); folded.put(c.name, values); }
            else silent.add(c.name);
        }

        /* ------- the two tables, every cell as the text prints it ------- */
        List<String> header = new ArrayList<>(List.of(tag, "mo", "n"));
        for (Column c : shown) header.add(c.name);
        List<List<String>> body = new ArrayList<>(rows.size());
        for (int r = 0; r < rows.size(); r++) {
            int from = rows.get(r)[0], to = rows.get(r)[1];
            List<String> row = new ArrayList<>(header.size());
            row.add(String.valueOf(bucket(axis.get(from), span) + 1));
            row.add(String.valueOf(axis.get(to)));
            row.add(String.valueOf(monthsIn(history, from, to)));
            for (Column c : shown) row.add(compact(folded.get(c.name)[r]));
            body.add(row);
        }
        Table table = new Table(header, body);

        List<Column> rates = new ArrayList<>();
        for (Column c : shown) if (c.kind == Kind.RATE) rates.add(c);
        List<String> withinHeader = new ArrayList<>(List.of(tag));
        for (Column c : rates) { withinHeader.add(c.name + ".lo"); withinHeader.add(c.name + ".hi"); }
        List<List<String>> withinBody = new ArrayList<>();
        if (!rates.isEmpty()) {
            for (int r = 0; r < rows.size(); r++) {
                int from = rows.get(r)[0], to = rows.get(r)[1];
                List<String> row = new ArrayList<>(withinHeader.size());
                row.add(String.valueOf(bucket(axis.get(from), span) + 1));
                for (Column c : rates) {
                    row.add(compact(worst(c, from, to, false, history)));
                    row.add(compact(worst(c, from, to, true, history)));
                }
                withinBody.add(row);
            }
        }
        Table within = new Table(withinHeader, withinBody);

        /* ------------------------ the preamble ------------------------ */
        out.append(GameVersion.title()).append(" - the ").append(unit).append(" book\n");
        out.append("Months ").append(first).append('-').append(last)
           .append(" (").append(CityCalendar.formatShort(first)).append(" to ")
           .append(CityCalendar.formatShort(last)).append("), ")
           .append(rows.size()).append(' ').append(unit).append(rows.size() == 1 ? "" : "s")
           .append(", ").append(shown.size()).append(" columns.\n");
        out.append("Written from the city's own history. Nothing here is recomputed from the city,")
           .append(" so this file and the graphs cannot disagree.\n\n");

        out.append("MONEY IS IN THOUSANDS throughout, as everywhere in this game: a gdp of 693 is " + money.write("693,000") + ".\n");
        out.append("RATES ARE FRACTIONS: 0.124 is 12.4%. The exceptions are crimeRate, which is crimes per 100,000 people a year,\n");
        out.append("and fxRate, which is ").append(money.plural())
           .append(" per US dollar - 1.000 at founding, HIGHER means the currency has fallen.\n\n");

        out.append("HOW A ROW WAS MADE\n");
        out.append("One row is one ").append(unit).append(". How its months became one number depends on what the number IS,\n");
        out.append("and every column below is marked with which:\n");
        out.append("  [+] a FLOW  - a figure for that month, so the row is the months ADDED (gdp, births, tax, write-offs)\n");
        out.append("  [=] a LEVEL - a stock, so the row is the value in its LAST month (population, cash, deposits, debt)\n");
        out.append("  [~] a RATE  - a rate, a price or an index, so the row is the months AVERAGED, and the WITHIN block\n");
        out.append("                further down carries that row's worst and best single month\n");
        out.append("A BLANK cell means the city was alive but was not recording that number yet - it is not a zero.\n");
        out.append("A [+] cell is blank if ANY month of the row is missing, because a sum of eight months is not a ")
           .append(unit).append(".\n");
        out.append("A [~] cell is the mean of the months that WERE recorded, because a mean of eight months is still a mean.\n");
        out.append("The n column is how many months the row actually covers; the last row of a run can be short.\n");
        if (history.yearlyPoints() > 0) {
            out.append("PAST FIVE HUNDRED YEARS THE CITY KEEPS A YEAR TO A POINT: months ").append(first).append('-')
               .append(history.getMonth().get(history.yearlyPoints() - 1))
               .append(" were folded a year at a time by the same three rules, so their rows are\n")
               .append("exact, their WITHIN cells are blank (no single month is left), and their spells count whole years.\n");
        }
        out.append('\n');

        /* ------------------------- the columns ------------------------- */
        out.append("COLUMNS\n");
        out.append("  ").append(pad(tag, 22)).append("    the ").append(unit)
           .append(", 1 is the founding ").append(unit).append('\n');
        out.append("  ").append(pad("mo", 22)).append("    the last month of the row\n");
        out.append("  ").append(pad("n", 22)).append("    months in the row\n");
        for (Column c : shown) {
            out.append("  ").append(pad(c.name, 22)).append(mark(c.kind)).append(' ')
               .append(c.note == null ? "" : c.note.replace(MONEY, money.plural())).append('\n');
        }
        if (!silent.isEmpty()) {
            out.append("\nNOT SHOWN - every row came out blank or zero, so the column is left out rather than padding the file:\n  ");
            out.append(String.join(", ", silent)).append('\n');
        }
        List<String> unruled = unruled(history);
        if (!unruled.isEmpty()) {
            out.append("\nNO AGGREGATION RULE - folded as a December value, which is WRONG if any of these is a monthly flow:\n  ");
            out.append(String.join(", ", unruled)).append('\n');
        }

        /* --------------------------- the table --------------------------- */
        out.append('\n').append(unit.toUpperCase(Locale.ROOT)).append("S (tab separated)\n");
        out.append(table.tabbed());

        /* ------------------------- the extremes ------------------------- */
        if (!rates.isEmpty()) {
            out.append("\nWITHIN THE ").append(unit.toUpperCase(Locale.ROOT))
               .append(" - the worst and best SINGLE MONTH inside each row, for the [~] columns only (tab separated)\n");
            out.append(within.tabbed());
        }

        out.append('\n').append(whatHappened(history, cols, reform == null ? 1.0 : reform.usdUnit()));
        return new Book(out.toString(), table, within);
    }

    private static int bucket(int month, int span) { return (month - 1) / span; }

    private static String mark(Kind k) {
        return k == Kind.FLOW ? "[+]" : k == Kind.LEVEL ? "[=]" : "[~]";
    }

    /* ==================================================================
       WHAT HAPPENED

       Everything here is read off the same monthly series the table folded,
       so nothing in this section can contradict the rows above it. A year's
       average is exactly where an episode goes to hide, and this is the part
       an analyst reads first.
       ================================================================== */

    private static String whatHappened(HistorySave h, List<Column> cols, double parity) {
        StringBuilder out = new StringBuilder();
        Map<String, double[]> by = new LinkedHashMap<>();
        for (Column c : cols) by.put(c.name, c.monthly);
        List<Integer> axis = h.getMonth();

        out.append("WHAT HAPPENED - episodes a yearly average hides, read off the same monthly series\n");

        double[] pop = by.get("population");
        int peakAt = argBest(pop, true), troughAfter = -1;
        if (peakAt >= 0) {
            double deepest = 0;
            int fellFrom = -1, fellTo = -1;
            double running = Double.NaN; int runningAt = -1;
            for (int i = 0; i < pop.length; i++) {
                if (Double.isNaN(pop[i])) continue;
                if (Double.isNaN(running) || pop[i] > running) { running = pop[i]; runningAt = i; }
                double fall = running > 0 ? 1 - pop[i] / running : 0;
                if (fall > deepest) { deepest = fall; fellFrom = runningAt; fellTo = i; }
            }
            troughAfter = fellTo;
            out.append("  People       founded at ").append(compact(firstReal(pop)))
               .append(", peak ").append(compact(pop[peakAt])).append(" in ").append(at(axis, peakAt))
               .append(", ended at ").append(compact(lastReal(pop))).append('\n');
            if (deepest > 0.02 && fellFrom >= 0) {
                out.append("               deepest fall ").append(pct(deepest)).append(" - from ")
                   .append(compact(pop[fellFrom])).append(" in ").append(at(axis, fellFrom))
                   .append(" down to ").append(compact(pop[fellTo])).append(" by ").append(at(axis, fellTo)).append('\n');
            }
        }

        double[] px = by.get("priceIndex");
        if (hasAny(px)) {
            int hi = argBest(px, true), lo = argBest(px, false);
            out.append("  Prices       index high ").append(compact(px[hi])).append(" in ").append(at(axis, hi))
               .append(", low ").append(compact(px[lo])).append(" in ").append(at(axis, lo))
               .append(", ended ").append(compact(lastReal(px))).append('\n');
            double[] infl = by.get("inflation");
            double mean = meanOf(infl, h);
            if (!Double.isNaN(mean)) {
                out.append("               average inflation over the run ").append(pct(mean)).append(" a year\n");
            }
        }

        double[] fx = by.get("fxRate");
        if (hasAny(fx)) {
            int far = argFurthestFrom(fx, parity);
            out.append("  The currency furthest from parity ").append(compact(fx[far])).append(" in ")
               .append(at(axis, far)).append(", ended ").append(compact(lastReal(fx))).append('\n');
        }

        spell(out, "  The bank     ", by.get("bankEquity"), h, v -> v < 0,
                "equity under water", true, false);
        spell(out, "               ", by.get("bankBranches"), h, v -> v < 1,
                "no branch standing", false, false);
        double[] offs = by.get("bankWriteOffs");
        if (hasAny(offs)) {
            int worstOff = argBest(offs, true);
            out.append("               written off ").append(compact(sumOf(offs, h)))
               .append(" all told, worst month ").append(compact(offs[worstOff]))
               .append(" in ").append(at(axis, worstOff)).append('\n');
        }

        spell(out, "  Shortages    ", by.get("energyRatio"), h, v -> v < 0.999, "power short", false, true);
        spell(out, "               ", by.get("waterRatio"),  h, v -> v < 0.999, "water short", false, true);
        spell(out, "               ", by.get("roadRatio"),   h, v -> v < 0.999, "roads congested", false, true);

        spell(out, "  Land         ", by.get("landUse"), h, v -> v >= 0.99, "at or past 99% used", true, false);
        spell(out, "  Housing      ", by.get("unhoused"), h, v -> v > 0, "somebody with no home", true, false);
        spell(out, "               ", by.get("unburied"), h, v -> v > 0, "somebody unburied", true, false);
        spell(out, "  Work         ", by.get("unemployment"), h, v -> v > 0.20, "unemployment past 20%", true, false);
        spell(out, "  Health       ", by.get("sickRate"), h, v -> v > 0.10, "sick rate past 10%", true, false);
        spell(out, "  The treasury ", by.get("cash"), h, v -> v < 0, "overdrawn", false, true);
        spell(out, "  Crime        ", by.get("caughtNotHeld"), h, v -> v > 0, "caught and let go for want of a cell", true, false);

        // The named episodes - the same list the Reports page marks under its
        // chart, so the file and the chart agree about what to call a year.
        String label = "  Named        ";
        for (Episode e : episodes(h)) {
            out.append(label).append(e.name()).append(" - months ")
               .append(e.fromMonth()).append('-').append(e.toMonth()).append('\n');
            label = "               ";
        }

        return out.toString();
    }

    /** A condition, how many months met it, where they were, and its worst reading. */
    private interface Test { boolean holds(double v); }

    /** Index ranges {first, last} of every unbroken run of months where the test held. */
    private static List<int[]> runsOf(double[] series, Test test) {
        List<int[]> runs = new ArrayList<>();
        int startIndex = -1;
        for (int i = 0; i < series.length; i++) {
            boolean in = !Double.isNaN(series[i]) && test.holds(series[i]);
            if (in) {
                if (startIndex < 0) startIndex = i;
            } else if (startIndex >= 0) {
                runs.add(new int[]{startIndex, i - 1}); startIndex = -1;
            }
        }
        if (startIndex >= 0) runs.add(new int[]{startIndex, series.length - 1});
        return runs;
    }

    private static void spell(StringBuilder out, String label, double[] series, HistorySave h,
                              Test test, String what, boolean worstIsHigh, boolean worstIsLow) {
        if (series == null || !hasAny(series)) return;
        List<Integer> axis = h.getMonth();
        List<int[]> runs = runsOf(series, test);
        int count = 0;
        double extreme = Double.NaN; int extremeAt = -1;
        for (int[] r : runs) {
            for (int i = r[0]; i <= r[1]; i++) {
                count += h.monthsIn(i);     // a folded year's months (0.7.55)
                boolean better = Double.isNaN(extreme)
                        || (worstIsLow ? series[i] < extreme : series[i] > extreme);
                if (better) { extreme = series[i]; extremeAt = i; }
            }
        }
        if (count == 0) return;

        out.append(label).append(what).append(" in ").append(count)
           .append(count == 1 ? " month" : " months");
        if (worstIsHigh || worstIsLow) {
            out.append(", worst ").append(compact(extreme)).append(" in ").append(at(axis, extremeAt));
        }
        out.append(": ").append(spans(runs, axis)).append('\n');
    }

    /** Consecutive months collapsed into ranges, and a long list cut off honestly. */
    private static String spans(List<int[]> runs, List<Integer> axis) {
        StringBuilder s = new StringBuilder();
        int shown = 0;
        for (int[] r : runs) {
            if (shown == 8) { s.append(", and ").append(runs.size() - 8).append(" more"); break; }
            if (shown > 0) s.append(", ");
            int a = axis.get(r[0]), b = axis.get(r[1]);
            s.append(a == b ? String.valueOf(a) : (a + "-" + b));
            shown++;
        }
        return s.toString();
    }

    /* ==================================================================
       THE NAMED EPISODES (0.7.5)

       Jerus, 2026-09-23, on the Reports page: "event marks, if you think
       that's doable and accurate go for it, perhaps a little name generator
       if that isn't too hard, for example, if banks failed then 'financial
       crisis of 2045', or whatever you think is appropriate".

       ACCURATE decides where this lives. An episode is a run of months in
       which a condition held, read off the saved series - nothing else the
       game keeps can say when a crisis began and ended, and the notices of
       2045 were never kept. So it is a pure function of the history, here
       beside the spells the book already lists, and the Reports page's marks
       and the book's "Named" lines are one list rather than two that could
       disagree.

       THE RUNS ARE DROPPED BEFORE THEY ARE JOINED. A run under
       EPISODE_MIN_MONTHS is noise and goes first; what survives is joined
       across any relief shorter than EPISODE_JOIN_MONTHS. The other order
       would let two one-month blips five months apart become an episode that
       starts at a month the chart does not shade, and the point of the marks
       is that each one sits at the start of something visible.
       ================================================================== */

    /** A run shorter than this many months is noise, and is not named - or shaded on the chart. */
    public static final int EPISODE_MIN_MONTHS = 3;

    /** Two runs with fewer months of relief than this between them are one episode. */
    public static final int EPISODE_JOIN_MONTHS = 6;

    /** A recession this many months long, or longer, is called a depression. */
    public static final int DEPRESSION_MONTHS = 24;

    /*
     * THE TABLE'S THRESHOLDS, NAMED (0.7.23). They were literals in the
     * table below, and the chart now says each one in words when a band or
     * an episode is pointed at (trigger()) - so the rule and its sentence
     * read one number. The values are the table's, unchanged - but the
     * epidemic's, which reads Health's outbreaks since 0.7.46 (A8), not a
     * sick rate over a tenth.
     */

    /** The bank's equity under this, in thousands, is a financial crisis: the bank has failed. */
    public static final double FINANCIAL_EQUITY = 0;

    /** Real output over a rolling year against the year before, as a fraction, under this is a recession: under zero, a fall. */
    public static final double RECESSION_GROWTH = 0;

    /** The exchange rate past this multiple of itself a year before is a currency crisis: the currency halved. */
    public static final double CURRENCY_MOVE = 2;

    /** Prices rising faster than this a year is an inflation. */
    public static final double INFLATION_EPISODE = .25;

    /** Prices falling faster than this a year (a negative rate) is a deflation. */
    public static final double DEFLATION_EPISODE = -.10;

    /** An epidemic is named while an outbreak runs - more of the workforce off sick than its care explains - not while a city short of care is as sick as it always is (A8). */
    public static final double EPIDEMIC_OUTBREAK = Health.OUTBREAK_FLOOR;

    /** The treasury's cash under this, in thousands, is a treasury crisis: it is overdrawn. */
    public static final double TREASURY_CASH = 0;

    /** More of the labour force out of work than this is a slump. */
    public static final double SLUMP_UNEMPLOYMENT = .20;

    /**
     * One named stretch of the city's life.
     *
     * @param kind      which condition held: financial, recession, depression,
     *                  currency, inflation, deflation, epidemic, treasury, slump
     * @param name      what a reader calls it - "Financial crisis of 2045"
     * @param fromMonth the first month it held, on the history's own axis
     * @param toMonth   the last month of the episode, relief inside it included
     * @param worst     the tested series at its worst inside the episode, in
     *                  that series' own terms (bank equity in thousands, a
     *                  year-on-year fall as a fraction, an exchange rate's
     *                  multiple of a year before, a rate as a fraction)
     * @param worstMonth the month that worst reading was taken in, on the
     *                  history's axis (0.7.23, for the chart's card)
     */
    public record Episode(String kind, String name, int fromMonth, int toMonth, double worst, int worstMonth) {
        /** How many months it ran, relief inside it included. */
        public int months() { return toMonth - fromMonth + 1; }
    }

    /**
     * Every named episode in a history, oldest first.
     *
     * THE TABLE IS THE GENERATOR. Jerus asked for the names; each row is a
     * condition, the series it is read off, which way is worse, and what a
     * reader would call a run of it, with the year the run began. Two of a
     * name are told apart by ", again" rather than by a number nobody reads.
     */
    public static List<Episode> episodes(HistorySave h) {
        List<Episode> found = new ArrayList<>();
        if (h.months() < 1) return found;
        List<Integer> axis = h.getMonth();
        double[] inflation = inflation(h);

        //    kind          the series                       the condition                   worst is  the name
        named(found, h, "financial", h.aligned("bankEquity"), v -> v < FINANCIAL_EQUITY,    false, "Financial crisis of %d");
        named(found, h, "recession", realGrowth(h),           v -> v < RECESSION_GROWTH,    false, "Recession of %d");
        named(found, h, "currency",  currencyMove(h),         v -> v > CURRENCY_MOVE,       true,  "Currency crisis of %d");
        named(found, h, "inflation", inflation,               v -> v > INFLATION_EPISODE,   true,  "The %d inflation");
        named(found, h, "deflation", inflation,               v -> v < DEFLATION_EPISODE,   false, "The %d deflation");
        named(found, h, "epidemic",  h.aligned("outbreak"),   v -> v >= EPIDEMIC_OUTBREAK,  true,  "Epidemic of %d");
        named(found, h, "treasury",  h.aligned("cash"),       v -> v < TREASURY_CASH,       false, "Treasury crisis of %d");
        named(found, h, "slump",     unemployment(h),         v -> v > SLUMP_UNEMPLOYMENT,  true,  "The %d slump");

        // A recession that ran two years is a depression, and is called one.
        for (int i = 0; i < found.size(); i++) {
            Episode e = found.get(i);
            if (e.kind().equals("recession") && e.toMonth() - e.fromMonth() + 1 >= DEPRESSION_MONTHS) {
                found.set(i, new Episode("depression",
                        String.format(Locale.ROOT, "Depression of %d", CityCalendar.yearOf(e.fromMonth())),
                        e.fromMonth(), e.toMonth(), e.worst(), e.worstMonth()));
            }
        }

        // Oldest first - a stable sort, so two that began the same month keep the table's order.
        found.sort((a, b) -> Integer.compare(a.fromMonth(), b.fromMonth()));

        // The second of a name in one year is "..., again".
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int i = 0; i < found.size(); i++) {
            Episode e = found.get(i);
            if (!seen.add(e.name())) {
                found.set(i, new Episode(e.kind(), e.name() + ", again",
                        e.fromMonth(), e.toMonth(), e.worst(), e.worstMonth()));
            }
        }
        return found;
    }

    /**
     * The months to shade on a chart as recession, as {firstMonth, lastMonth}
     * on the history's axis: every run where the rolling year of real output
     * was below the year before it, of at least EPISODE_MIN_MONTHS - NOT
     * joined, because a band is the months themselves and the relief between
     * two is worth seeing. Each recession episode starts where one of these
     * does.
     */
    public static List<int[]> recessions(HistorySave h) {
        List<int[]> out = new ArrayList<>();
        List<Integer> axis = h.getMonth();
        for (int[] r : runsOf(realGrowth(h), v -> v < RECESSION_GROWTH)) {
            // In months, a folded year twelve of them (0.7.55), from the first month of its first entry.
            if (monthsIn(h, r[0], r[1]) >= EPISODE_MIN_MONTHS) out.add(new int[]{h.firstMonthOf(r[0]), axis.get(r[1])});
        }
        return out;
    }

    /**
     * One recession band as the chart labels it (0.7.23): its months - one
     * of recessions(), exactly - how deep real output fell inside it and in
     * which month, and the recession or depression it belongs to, whose
     * name it carries. Two bands with fewer than EPISODE_JOIN_MONTHS of
     * relief between them are one episode, so both carry its name.
     *
     * @param depth      real output's worst year-on-year fall inside the
     *                   band, as a fraction (negative)
     * @param depthMonth the month of it, on the history's axis
     * @param episode    the episode that holds the band; null only if none
     *                   does, which the table's order makes impossible
     */
    public record Band(int fromMonth, int toMonth, double depth, int depthMonth, Episode episode) {
        /** How many months the band covers. */
        public int months() { return toMonth - fromMonth + 1; }
        /** The name it carries on the chart: its episode's. */
        public String name() { return episode == null ? "Recession" : episode.name(); }
    }

    /** Every recession band, oldest first, with its depth and its episode: recessions(), told about (0.7.23). Reads. */
    public static List<Band> recessionBands(HistorySave h) {
        List<Band> out = new ArrayList<>();
        if (h.months() < 1) return out;
        List<Integer> axis = h.getMonth();
        double[] growth = realGrowth(h);
        List<Episode> episodes = episodes(h);
        for (int[] run : recessions(h)) {
            double depth = Double.NaN;
            int depthMonth = run[0];
            for (int i = 0; i < axis.size(); i++) {
                int m = axis.get(i);
                if (m < run[0] || m > run[1] || Double.isNaN(growth[i])) continue;
                if (Double.isNaN(depth) || growth[i] < depth) { depth = growth[i]; depthMonth = m; }
            }
            Episode holds = null;
            for (Episode e : episodes) {
                boolean recession = e.kind().equals("recession") || e.kind().equals("depression");
                if (recession && e.fromMonth() <= run[0] && run[1] <= e.toMonth()) { holds = e; break; }
            }
            out.add(new Band(run[0], run[1], depth, depthMonth, holds));
        }
        return out;
    }

    /**
     * The rule that names an episode of this kind, in words (0.7.23) - what
     * the chart says a band or a span is, from the table's own thresholds.
     * Every kind also needs EPISODE_MIN_MONTHS in a row, and runs fewer
     * than EPISODE_JOIN_MONTHS apart are one: see triggerFooter().
     */
    public static String trigger(String kind) {
        return switch (kind == null ? "" : kind) {
            case "financial"  -> "the bank's equity went below zero: it had failed";
            case "recession"  -> "real output over a rolling year fell below the year before";
            case "depression" -> String.format(Locale.ROOT, "a recession that ran %d months or more", DEPRESSION_MONTHS);
            case "currency"   -> String.format(Locale.ROOT,
                    "the exchange rate passed %s times its level a year before: the currency lost half its value",
                    compact(CURRENCY_MOVE));
            case "inflation"  -> "prices rose faster than " + DecisionLog.pct(INFLATION_EPISODE) + " a year";
            case "deflation"  -> "prices fell faster than " + DecisionLog.pct(-DEFLATION_EPISODE) + " a year";
            case "epidemic"   -> "an outbreak kept " + DecisionLog.pct(EPIDEMIC_OUTBREAK) + " or more of the workforce off sick, over what its care explains";
            case "treasury"   -> "the treasury's cash went below zero: it was overdrawn";
            case "slump"      -> "more than " + DecisionLog.pct(SLUMP_UNEMPLOYMENT) + " of the labour force was out of work";
            default           -> "";
        };
    }

    /** The two rules every kind shares, in words: how long it must last, and what joins two into one. */
    public static String triggerFooter() {
        return String.format(Locale.ROOT, "for %d months or more; spells under %d months apart count as one",
                EPISODE_MIN_MONTHS, EPISODE_JOIN_MONTHS);
    }

    /* ------------------------------------------------------------------
       WHAT IS RUNNING NOW (0.7.37). City History's strip names the trouble
       the city is in this month, and leads with the worst of it: a crisis
       before a watch, the newest start first. One kind of episode would
       always be in it, being so old - an epidemic that had held for most of
       the city's life while one was any month over a tenth of the workforce
       off sick (the research's 2,400-month city: 2,213 months; since 0.7.46
       an epidemic is an outbreak, months long - A8) - so an episode that has
       run CHRONIC_MONTHS is listed after the others and leads only when it
       runs alone. The order is the screen's; the thresholds that name an
       episode are the table's, untouched.
       ------------------------------------------------------------------ */

    /** An episode still running after this many months is chronic: City History lists it after the others that are running, and leads with it only when it runs alone (0.7.37). */
    public static final int CHRONIC_MONTHS = 120;

    /**
     * Whether an episode of this kind is a crisis rather than a watch
     * (0.7.37): the bank failed, the currency halved, the treasury
     * overdrawn, or a recession long enough to be a depression. The chart
     * draws these red and the rest amber (TimeChart.episodeColour() reads
     * this), and City History's RUNNING NOW leads with one.
     */
    public static boolean isSevere(String kind) {
        return switch (kind == null ? "" : kind) {
            case "financial", "currency", "treasury", "depression" -> true;
            default -> false;
        };
    }

    /** How many months the episodes of one kind ran, all told - City History's hard times by kind (0.7.37). Two of one kind never overlap: the table joins its runs. */
    public static int monthsIn(List<Episode> episodes, String kind) {
        int months = 0;
        if (episodes == null || kind == null) return months;
        for (Episode e : episodes) if (kind.equals(e.kind())) months += e.months();
        return months;
    }

    /** Whether an episode has run CHRONIC_MONTHS or more, relief inside it included (0.7.37). */
    public static boolean isChronic(Episode e) {
        return e != null && e.months() >= CHRONIC_MONTHS;
    }

    /**
     * The episodes still running - those whose last month is the history's
     * last, which the history has not closed - in the order City History
     * names them (0.7.37): a chronic one after every other; then a crisis
     * before a watch (isSevere()); then the newest start first. Reads;
     * changes nothing.
     */
    public static List<Episode> running(HistorySave h) {
        if (h.months() < 1) return new ArrayList<>();
        List<Integer> axis = h.getMonth();
        return running(episodes(h), axis.get(axis.size() - 1));
    }

    /** ...from a list already read, for a screen that has episodes() in hand: those ending at `lastMonth`, in that order. */
    public static List<Episode> running(List<Episode> episodes, int lastMonth) {
        List<Episode> out = new ArrayList<>();
        if (episodes == null) return out;
        for (Episode e : episodes) if (e.toMonth() == lastMonth) out.add(e);
        out.sort((a, b) -> {
            boolean ca = isChronic(a), cb = isChronic(b);
            if (ca != cb) return ca ? 1 : -1;
            boolean sa = isSevere(a.kind()), sb = isSevere(b.kind());
            if (sa != sb) return sa ? -1 : 1;
            return Integer.compare(b.fromMonth(), a.fromMonth());
        });
        return out;
    }

    /** Whether an episode of this kind is at its worst when its figure is HIGHEST - a peak - rather than lowest - a depth. */
    public static boolean worstIsHigh(String kind) {
        return switch (kind == null ? "" : kind) {
            case "currency", "inflation", "epidemic", "slump" -> true;
            default -> false;
        };
    }

    /**
     * An episode's worst reading, in words, from the episode's own record
     * (0.7.23): "real output 3.1% below the year before", "inflation at 31%
     * a year". Money in the model's thousands, as the screens print it.
     */
    public static String worstWords(String kind, double worst) {
        if (Double.isNaN(worst)) return "not recorded";
        return switch (kind == null ? "" : kind) {
            case "financial"               -> "the bank's equity at " + Formats.INSTANCE.sum(worst);
            case "recession", "depression" -> "real output " + DecisionLog.pct(-worst) + " below the year before";
            case "currency"                -> "the rate at " + compact(worst) + " times its level a year before";
            case "inflation"               -> "inflation at " + DecisionLog.pct(worst) + " a year";
            case "deflation"               -> "prices falling " + DecisionLog.pct(-worst) + " a year";
            case "epidemic"                -> "an outbreak kept " + DecisionLog.pct(worst) + " more of the workforce off sick";
            case "treasury"                -> "the treasury's cash at " + Formats.INSTANCE.sum(worst);
            case "slump"                   -> DecisionLog.pct(worst) + " out of work";
            default                        -> compact(worst);
        };
    }

    /**
     * The rolling year of real output against the year before it, as a
     * fraction; NaN until two years are recorded. Public since 0.7.21: the
     * header's GDP tile reads its last month. Reads; changes nothing.
     */
    public static double[] realGrowth(HistorySave h) {
        double[] year = realGdpYear(h);
        double[] out = new double[year.length];
        for (int i = 0; i < out.length; i++) {
            int back = h.back(i, MONTHS_A_YEAR);
            double then = back >= 0 ? year[back] : Double.NaN;
            out[i] = then > 0 ? year[i] / then - 1 : Double.NaN;
        }
        return out;
    }

    /**
     * realGrowth()'s last {@code n} entries and no more of it (UP2), value for value: the header's
     * GDP tile reads only the last (n = 1), and this reads the months that figure leans on - the
     * twelve behind the entry and the entry a year back with the twelve behind it - not the whole
     * history. n is cut to months(), so the result is min(n, months()) entries long.
     */
    public static double[] realGrowthTail(HistorySave h, int n) {
        int axis = h.months();
        int length = Math.max(0, Math.min(n, axis));
        double[] out = new double[length];
        if (length == 0) return out;
        int first = axis - length;
        // The entry a year back of each, and the lowest of them: the year there is the first the tail needs.
        int[] back = new int[length];
        int low = first;
        for (int k = 0; k < length; k++) {
            back[k] = h.back(first + k, MONTHS_A_YEAR);
            if (back[k] >= 0) low = Math.min(low, back[k]);
        }
        // Where the twelve months behind `low` begin: rollingYear()'s own scan. A later entry's year
        // begins no earlier, so one series from here serves every year the tail needs.
        int base = h.firstInWindow(h.getMonth().get(low), MONTHS_A_YEAR);
        double[] year = rollingYear(real(h.alignedTail("gdp", axis - base), h.alignedTail("priceIndex", axis - base)),
                base, low, h);
        for (int k = 0; k < length; k++) {
            double then = back[k] >= 0 ? year[back[k] - low] : Double.NaN;
            out[k] = then > 0 ? year[first + k - low] / then - 1 : Double.NaN;
        }
        return out;
    }

    /** The exchange rate as a multiple of itself a year before - above 2 is a currency that halved. */
    private static double[] currencyMove(HistorySave h) {
        double[] fx = h.aligned("fxRate");
        double[] out = new double[fx.length];
        for (int i = 0; i < out.length; i++) {
            int back = h.back(i, MONTHS_A_YEAR);
            double then = back >= 0 ? fx[back] : Double.NaN;
            out[i] = then > 0 ? fx[i] / then : Double.NaN;
        }
        return out;
    }

    /** One row of the table: the runs of a condition, dropped, joined and named. */
    private static void named(List<Episode> found, HistorySave h, String kind, double[] series,
                              Test test, boolean worstIsHigh, String name) {
        List<Integer> axis = h.getMonth();
        List<int[]> joined = new ArrayList<>();
        for (int[] r : runsOf(series, test)) {
            // Months, not entries (0.7.55): a folded year is twelve, a run's
            // length and the relief between two alike.
            if (monthsIn(h, r[0], r[1]) < EPISODE_MIN_MONTHS) continue;
            int[] last = joined.isEmpty() ? null : joined.get(joined.size() - 1);
            int relief = r[0] - last1(last) - 1 <= 0 ? 0 : monthsIn(h, last1(last) + 1, r[0] - 1);
            if (last != null && relief < EPISODE_JOIN_MONTHS) last[1] = r[1];
            else joined.add(new int[]{r[0], r[1]});
        }
        for (int[] r : joined) {
            double worst = Double.NaN;
            int worstAt = r[0];
            for (int i = r[0]; i <= r[1]; i++) {
                double v = series[i];
                if (Double.isNaN(v) || !test.holds(v)) continue;
                if (Double.isNaN(worst) || (worstIsHigh ? v > worst : v < worst)) { worst = v; worstAt = i; }
            }
            int from = h.firstMonthOf(r[0]);
            found.add(new Episode(kind, String.format(Locale.ROOT, name, CityCalendar.yearOf(from)),
                    from, axis.get(r[1]), worst, axis.get(worstAt)));
        }
    }

    /* ---------------------------- small helpers ---------------------------- */

    private static String at(List<Integer> axis, int i) {
        return "month " + axis.get(i) + " (" + CityCalendar.formatShort(axis.get(i)) + ")";
    }

    private static boolean hasAny(double[] v) {
        if (v == null) return false;
        for (double d : v) if (!Double.isNaN(d)) return true;
        return false;
    }

    private static double firstReal(double[] v) {
        for (double d : v) if (!Double.isNaN(d)) return d;
        return Double.NaN;
    }

    private static double lastReal(double[] v) {
        for (int i = v.length - 1; i >= 0; i--) if (!Double.isNaN(v[i])) return v[i];
        return Double.NaN;
    }

    /** A flow's months added, a folded year's twelve at its monthly average (0.7.55). */
    private static double sumOf(double[] v, HistorySave h) {
        double sum = 0; boolean any = false;
        for (int i = 0; i < v.length; i++) {
            if (Double.isNaN(v[i])) continue;
            int w = h.monthsIn(i);
            sum += w == 1 ? v[i] : v[i] * w;
            any = true;
        }
        return any ? sum : Double.NaN;
    }

    /** A rate's months averaged, a folded year counting its twelve (0.7.55). */
    private static double meanOf(double[] v, HistorySave h) {
        double sum = 0; int n = 0;
        for (int i = 0; i < v.length; i++) {
            if (Double.isNaN(v[i])) continue;
            int w = h.monthsIn(i);
            sum += w == 1 ? v[i] : v[i] * w;
            n += w;
        }
        return n == 0 ? Double.NaN : sum / n;
    }

    /** The last entry of a joined run, or -2 with none - so the relief before the first run is never read. */
    private static int last1(int[] run) { return run == null ? -2 : run[1]; }

    private static int argBest(double[] v, boolean high) {
        int best = -1;
        for (int i = 0; i < v.length; i++) {
            if (Double.isNaN(v[i])) continue;
            if (best < 0 || (high ? v[i] > v[best] : v[i] < v[best])) best = i;
        }
        return best;
    }

    private static int argFurthestFrom(double[] v, double anchor) {
        int best = -1;
        for (int i = 0; i < v.length; i++) {
            if (Double.isNaN(v[i])) continue;
            if (best < 0 || Math.abs(v[i] - anchor) > Math.abs(v[best] - anchor)) best = i;
        }
        return best;
    }

    private static String pad(String s, int width) {
        return s.length() >= width ? s : s + " ".repeat(width - s.length());
    }

    private static String pct(double fraction) {
        return String.format(Locale.ROOT, "%.2f%%", fraction * 100);
    }

    /**
     * Three significant figures, and never a thousands separator.
     *
     * Wide numbers are the whole cost of this file - ninety columns times three
     * hundred rows - and a run holds figures from 0.0001 to 1e14 in the same
     * table. Locale.ROOT throughout, or a machine set to French writes decimal
     * commas into a tab-separated file and every column after the first is a
     * lie.
     */
    static String compact(double v) {
        if (Double.isNaN(v)) return "";
        if (v == 0) return "0";
        if (Double.isInfinite(v)) return v > 0 ? "inf" : "-inf";
        double a = Math.abs(v);
        if (a >= 1e7 || a < 1e-4) {
            int exp = (int) Math.floor(Math.log10(a));
            double mantissa = v / Math.pow(10, exp);
            if (Math.abs(mantissa) >= 9.995) { mantissa /= 10; exp++; }
            return trim(String.format(Locale.ROOT, "%.2f", mantissa)) + "e" + exp;
        }
        if (a >= 1000) return String.format(Locale.ROOT, "%.0f", v);
        if (a >= 100)  return trim(String.format(Locale.ROOT, "%.1f", v));
        if (a >= 10)   return trim(String.format(Locale.ROOT, "%.2f", v));
        if (a >= 1)    return trim(String.format(Locale.ROOT, "%.3f", v));
        return trim(String.format(Locale.ROOT, "%.4f", v));
    }

    private static String trim(String s) {
        if (s.indexOf('.') < 0) return s;
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '0') end--;
        if (end > 0 && s.charAt(end - 1) == '.') end--;
        return s.substring(0, end);
    }
}
