package ham.citybuildersim;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.Set;

/**
 * Every month the city has ever lived, one number at a time.
 *
 * WHY THE SERIES ARE NAMED FIELDS AND NOT A MAP
 *
 * A Map<String, List<Double>> would be shorter and would let a series be added
 * without touching anything. It is not used, and the reason is on disk: this
 * class IS the file format. Gson matches JSON to fields BY NAME, so a history
 * written before a series existed still loads into this build - the missing
 * list simply stays empty - and a history written by this build still loads
 * into an older one, which ignores what it does not recognise. Moving to a map
 * would change the shape of every history file ever written and break both
 * directions at once, to save a few lines.
 *
 * WHAT A SHORT SERIES MEANS
 *
 * It means the city was ALIVE before that number was being kept, so the series
 * lines up with the END of the month axis and not the start. A save from before
 * sickness was recorded has 400 months and no sick rate; play ten more and it
 * has 410 months and ten sick rates, describing months 401-410. aligned() is
 * the only correct way to read one, and the graph goes through it - drawing a
 * short series from the left would silently place the last decade's data in the
 * founding years.
 *
 * WHAT IS NOT HERE
 *
 * Anything derivable. Unemployment is workforce and jobs, GDP per capita is GDP
 * and population, the average wage is the wage bill and the workforce. Storing
 * a derived series would double the file to hold numbers that can disagree with
 * the ones they came from, and the first time they did, nothing would say which
 * was right. Derived() computes them on the way to the screen.
 *
 * PAST FIVE HUNDRED YEARS, A YEAR TO A POINT (0.7.55)
 *
 * Jerus: "at the 500y mark, past data starts converting to yearly figures,
 * but always keep 500 recent years in monthly". The newest MONTHLY_KEPT
 * months stay a month to an entry; a calendar year all of whose months are
 * older than those folds into one entry (foldOldYears(), at the end of every
 * recordMonth()), each series by the rule the year book reads it by
 * (YearBook.kindOf()): a flow's months ADDED, a level's LAST month, a rate's
 * months AVERAGED. The fold's entry sits on the axis at its year's last
 * month, and foldedMonths says how many months each folded entry holds - the
 * first yearlyPoints() entries are years, every one after is a month. A
 * history from before 0.7.55 has no foldedMonths and is all months, as it
 * always was.
 *
 * READ A MONTH AT A TIME. aligned() hands a folded year's flow back as its
 * monthly average - the year's sum over its months - so a chart's line, a
 * per-head figure and a rolling year all read one unit across the boundary;
 * a level is its year's end and a rate its year's average, as stored. What
 * needs the sum itself (total(), runningTotal(), recentTotal(), worstYear())
 * reads the stored figures, and monthsIn() says what each entry weighs.
 */
public class HistorySave {

    /* ------------------------------------------------------------------
       THE AXIS

       Every other list is measured against this one, and its length is the
       length of the city's life. A series shorter than this started later;
       a series LONGER than this is a bug and HistoryCheck says so.
       ------------------------------------------------------------------ */
    private List<Integer> month = new ArrayList<>();

    /** The city/history write this snapshot belongs to (SAVE1); absent in legacy files. */
    private String savePairToken;
    /** The founded city whose observations these are; absent in legacy files. */
    private String cityId;
    private String timelineId;
    private Map<String, Integer> timelineAncestors;

    /** A restored history whose ownership or ordering failed validation; catching up cannot repair it. */
    private transient boolean untrusted;

    /**
     * How many months each folded year holds, oldest first (0.7.55): the
     * first foldedMonths.size() entries of the axis, and of every series
     * lined up with it, are years - see PAST FIVE HUNDRED YEARS above. Twelve
     * for a whole year; fewer for a founding year the city did not live all
     * of. Empty in a history that has never folded, which is every history
     * written before 0.7.55: Gson leaves the field's empty list alone, so an
     * older file reads as all months, which it is.
     */
    private List<Integer> foldedMonths = new ArrayList<>();

    /** Months kept a month to an entry, the newest: five hundred years (0.7.55). Older years fold, a year to an entry. */
    public static final int MONTHLY_KEPT = 6_000;

    /* --------------------------- money --------------------------- */
    private List<Double> cash = new ArrayList<>();
    private List<Double> gdp = new ArrayList<>();
    private List<Double> debt = new ArrayList<>();
    private List<Double> interestRate = new ArrayList<>();

    /** Government revenue and what it kept, both monthly. */
    private List<Double> revenue = new ArrayList<>();
    private List<Double> surplus = new ArrayList<>();
    /** The gain (loss) on debt retired, monthly (CD4, CD3's ★5): the surplus carries it and spending does not, so a year's
     *  spending is revenue less the surplus PLUS this - without it the year netted a buyback's gain into spending. */
    private List<Double> retiredGain = new ArrayList<>();
    /** The exchange gain (loss) on the city's foreign-currency debt, monthly (CD7): the surplus carries it and spending does not,
     *  and no cash moved on it, so the rollover's netting and the fund's pay-in read the surplus LESS this (Game.surplusOverLastYear()). */
    private List<Double> debtExchange = new ArrayList<>();
    /** The city's capital spending, monthly (ASH3, Ashbourne finding 10): what it paid for buildings and works
     *  (NationalAccounts.getCapitalSpending()). The surplus carries it as spending; the rollover nets a maturity against the
     *  OPERATING balance, the surplus with this added back (Game.operatingSurplusOverLastYear()), as governments do. */
    private List<Double> cityCapital = new ArrayList<>();

    /* --------------------------- people --------------------------- */
    private List<Long> jobs = new ArrayList<>();
    private List<Long> workforce = new ArrayList<>();
    /**
     * The people out of work - the labour force less the posts FILLED, the
     * People screen's figure (PopulationManager.getUnemployed()). Recorded
     * since 2026-09-15 because nothing else here could reproduce it: the
     * workforce above still counts the students and the prisoners, and the
     * jobs are posts offered rather than posts filled, so "workforce less
     * jobs" read 14% on a city whose pool was empty.
     */
    private List<Long> outOfWork = new ArrayList<>();
    private List<Long> population = new ArrayList<>();

    /** The four flows that move the population, and only these four move it. */
    private List<Long> births = new ArrayList<>();
    private List<Long> deaths = new ArrayList<>();
    private List<Long> arrivals = new ArrayList<>();
    private List<Long> departures = new ArrayList<>();

    /** The wage BILL, not the average - the average needs the workforce too. */
    private List<Double> totalWage = new ArrayList<>();

    /** The dial the player sets, and what the labour market did with it. */
    @JsonAdapter(TodaysSeries.class) private List<Double> minimumWage = new ArrayList<>();

    /**
     * What an unskilled hour costs relative to its base, and how much of the
     * workforce has any training at all.
     *
     * The second is the one to watch: with no schools in the game it can only
     * rise by attracting people, so it is a direct read on whether the city is
     * pulling its weight in the wider labour market.
     */
    private List<Double> unskilledPremium = new ArrayList<>();
    private List<Double> skilledShare = new ArrayList<>();

    /** The schools: how much of the basic ladder is covered, and what it costs. */
    private List<Double> schoolCoverage = new ArrayList<>();
    private List<Double> schoolBill = new ArrayList<>();

    /* ------------------------- what throttles ------------------------- */
    private List<Double> energyRatio = new ArrayList<>();
    private List<Double> waterRatio = new ArrayList<>();
    private List<Double> roadRatio = new ArrayList<>();
    private List<Double> sickRate = new ArrayList<>();
    private List<Double> careCoverage = new ArrayList<>();

    /**
     * The outbreak running, as extra absence on top of what the city's care
     * explains (Health.getOutbreakSeverity()); 0 between outbreaks. What the
     * year book names an epidemic on (A8, 0.7.46) - the sick rate itself sits
     * near Health.UNTREATED_RATE for the whole life of a city short of care.
     * A share, so a reform leaves it alone; from 0.7.46 on, so an older
     * history names no epidemic before it.
     */
    private List<Double> outbreak = new ArrayList<>();

    /* --------------------------- prices --------------------------- */
    /**
     * What the world asks the city for a square foot of ground, in thousands
     * of US DOLLARS since 0.7.6 (LandManager.getGroundUsdPerSqFt()); the
     * months an older save recorded are local money, and stay as recorded.
     */
    @JsonAdapter(TodaysSeries.class) private List<Double> landPrice = new ArrayList<>();
    @JsonAdapter(TodaysSeries.class) private List<Double> foodPrice = new ArrayList<>();
    @JsonAdapter(TodaysSeries.class) private List<Double> materialsPrice = new ArrayList<>();
    @JsonAdapter(TodaysSeries.class) private List<Double> orePrice = new ArrayList<>();

    /* --------------------------- the edge ---------------------------

       None of this existed when the first twenty-eight series were written,
       which is the whole reason this block is here: a city can now run a
       deficit abroad, hold somebody else's money and owe it, and none of that
       left a mark on the graph.

       THE UNITS ARE NOT ALL THE SAME, and the redenominate() at the bottom is
       where that is stated. The rate and the current account are quoted in the
       city's own money and move with a reform; the reserves and the foreign
       debt are quoted in USD and cannot, because no domestic reform reaches
       into somebody else's currency.
       ------------------------------------------------------------------ */
    private List<Double> fxRate = new ArrayList<>();
    /**
     * Parity beside the rate (0.7.35): where a basket costs the same here
     * and abroad, in the rate's own units (ForeignAccounts.getParity()), so
     * the Trade tab can draw the two on one chart. A history file older than
     * 0.7.35 has none, and its months read as not recorded.
     */
    private List<Double> fxParity = new ArrayList<>();
    /**
     * The fundamentals' level beside the rate (XR1, 2026-10-21): where parity's
     * trend and the real gap, the balance and the cover put the D$ before the
     * market and the interventions (ForeignAccounts.getFairLevel()), in the
     * rate's own units - so the Trade tab can draw the rate's swing about it.
     * A history file older than this has none, and its months read as not recorded.
     */
    private List<Double> fxFair = new ArrayList<>();
    /**
     * ...and how far the rate sat from that level, a fraction, positive weaker
     * (ForeignAccounts.deviationFromFair()): the market's swing and the
     * interventions, a ratio and not money.
     */
    private List<Double> fxMarket = new ArrayList<>();
    /**
     * The shadow rate (XR2, 2026-10-22): where the float's rule put the D$ at
     * the month's reprice, in the rate's own units (ForeignAccounts
     * .getShadowRate()) - the rate itself under Lean and Float, the rate the
     * hold is set against under a band or a peg - so the Trade tab can draw
     * the hold's gap. A history file older than this has none.
     */
    private List<Double> fxShadow = new ArrayList<>();
    /**
     * ...and the vault's cover, in months of imports (ForeignAccounts
     * .importCover(), at most 99): the hold's reserve, beside the shadow. A
     * ratio and not money.
     */
    private List<Double> fxCover = new ArrayList<>();
    private List<Double> reservesUsd = new ArrayList<>();
    private List<Double> foreignDebtUsd = new ArrayList<>();
    private List<Double> currentAccount = new ArrayList<>();
    private List<Double> exportsAbroad = new ArrayList<>();
    private List<Double> importsAbroad = new ArrayList<>();
    /** Imported patent services, local money, already inside importsAbroad (R2c). */
    private List<Double> ipCharges = new ArrayList<>();
    /** Production's accrued IP bill, paid at the following strike (R2c). */
    private List<Double> ipAccrued = new ArrayList<>();
    /** The licence the city's own patented works paid abroad at the strike, local money, inside importsAbroad (R2c-P). */
    private List<Double> publicIpCharges = new ArrayList<>();
    /** The public works' bill the month accrued, paid at the following strike (R2c-P). */
    private List<Double> publicIpAccrued = new ArrayList<>();

    /* ------------------------ money and credit ------------------------

       The price level is the one to watch here, and it is deliberately NOT
       scaled by a reform: an index is a ratio of today's basket to the base
       year's, and dividing both by a hundred leaves it exactly where it was.
       ------------------------------------------------------------------ */
    private List<Double> priceIndex = new ArrayList<>();
    /**
     * The game dollar's price level since founding (LB3, 2026-10-31): the US prices
     * (WorldEconomy.getPriceLevel()), 1 at founding, the "P" the Rankings board divides
     * a city's money by to reach a dollar of 2015. Like priceIndex a ratio of two
     * baskets, so a reform leaves it alone: it is US prices, not the city's money, and
     * it is not in redenominate(). At FULL precision, no round4: a level wants its
     * digits. WorldEconomy's ring keeps only the last 13 months, so an earlier P
     * cannot be rebuilt from a save, and this is where it is kept. A history older
     * than this has none, and its months read as not recorded.
     */
    private List<Double> usPrices = new ArrayList<>();
    /*
     * THE ANCHOR (0.7.42): what the city expected inflation to be, a fraction
     * a year, and how far it believed the bank (Expectations) - both ratios,
     * so a reform leaves them alone. An older save has none until it plays a
     * month, which aligned() pads as "not counting".
     */
    private List<Double> expectedInflation = new ArrayList<>();
    private List<Double> credibility = new ArrayList<>();
    private List<Double> businessDebt = new ArrayList<>();
    /**
     * The face of every business bond outstanding, in money (HD1, 2026-10-29):
     * businessDebt is the loans and mortgages only, so the fade of the bonds
     * (the companies that borrow in the bond market, the funds that hold them)
     * had no series to chart. An older save has none until it plays a month.
     */
    private List<Double> businessBonds = new ArrayList<>();
    /*
     * bankPremium WAS HERE until 0.7.7: the points the strained bank added to
     * every rate in the city. The premium is gone, so the series is: a save's
     * history that still carries the key loads as it always did - Gson skips
     * a key no field is named for - and the series is not written again.
     */
    private List<Double> bankDeposits = new ArrayList<>();
    private List<Double> bankLent = new ArrayList<>();
    private List<Double> bankEquity = new ArrayList<>();
    private List<Double> bankWriteOffs = new ArrayList<>();

    /* ------------------- what the bank could carry, and how hard -------------------

       Added for the Bank tab. The four above (five, with bankPremium, until
       0.7.7) say what the bank IS; these four say whether it is in trouble,
       which is a different question - and until 0.7.7 the one every rate in
       the city turned on.

       STRAIN IS A RATIO and BRANCHES ARE A COUNT, so neither is scaled by a
       currency reform - see redenominate(). Capacity and profit are money and
       are.

       These start empty on a save written before they existed, which is exactly
       what aligned() pads with NaN: "we were not counting" rather than "it was
       zero". The chart draws nothing for those months, which is the truth.
       ------------------------------------------------------------------------ */
    private List<Double> bankCapacity = new ArrayList<>();
    private List<Double> bankStrain = new ArrayList<>();
    private List<Double> bankProfit = new ArrayList<>();
    private List<Double> bankBranches = new ArrayList<>();
    private List<Double> householdSavings = new ArrayList<>();
    private List<Double> capitalGainsTax = new ArrayList<>();
    private List<Double> unclaimedReceipts = new ArrayList<>();
    private List<Double> custodyNoncash = new ArrayList<>();
    private List<Double> custodyLoss = new ArrayList<>();
    private List<Double> custodyDebtGain = new ArrayList<>();
    private List<Double> custodyPaperRetired = new ArrayList<>();
    private List<Double> custodyBook = new ArrayList<>();
    private List<Double> custodyPaper = new ArrayList<>();
    private List<Double> custodyPaperFinding = new ArrayList<>();
    private List<Double> custodyUsd = new ArrayList<>();
    private List<Double> custodyCars = new ArrayList<>();
    private List<Double> custodyLossCarry = new ArrayList<>();
    private List<Double> custodyCouponDue = new ArrayList<>();
    private List<Double> dividendTax = new ArrayList<>();
    private List<Double> capitalTaxConsolidated = new ArrayList<>();
    private List<Double> capitalTaxWrittenOff = new ArrayList<>();
    private List<Double> capitalTaxOutstanding = new ArrayList<>();
    private List<Double> capitalTaxAssessed = new ArrayList<>();

    /* ------------------------ the price of money (0.7.7) ------------------------

       The dial and the bank's three prices, a month each. policyRate is the
       one that was missing longest: a player whose autopilot moved the dial
       could see every rate it moved and never the dial itself. bankPrime is
       what a sound business pays (Bank.prime()), bankDepositRate what savers
       were paid, and bankFees the month's fee income, which is money and moves
       with a reform; the other three are rates and do not. An older history
       starts them empty, padded with NaN like every late series.
       ------------------------------------------------------------------------------ */
    private List<Double> policyRate = new ArrayList<>();
    private List<Double> bankPrime = new ArrayList<>();
    private List<Double> bankDepositRate = new ArrayList<>();
    private List<Double> bankFees = new ArrayList<>();

    /* ------------------------ the bank's capital (0.7.8) ------------------------

       What it holds and what it does with it, a month each: its capital
       ratio (equity over the weighted book, clamped at ten like the strain,
       and ten with nothing lent), the target it chose, the allowance it has
       set aside against its loans, the month's provision, the dividend it
       paid, and its return on the equity it opened the month with, a year.
       The allowance, the provision and the dividend are money and move with
       a reform; the three rates do not. An older history starts them empty.
       ------------------------------------------------------------------------------ */
    private List<Double> bankCapitalRatio = new ArrayList<>();
    private List<Double> bankCapitalTarget = new ArrayList<>();
    private List<Double> bankAllowance = new ArrayList<>();
    private List<Double> bankProvisions = new ArrayList<>();
    private List<Double> bankDividends = new ArrayList<>();
    private List<Double> bankReturnOnEquity = new ArrayList<>();

    /*
     * ...AND THE OTHER MEASURE (A7, 0.7.46; the Bank spec's D11): its equity
     * over everything on its sheet (Bank.leverageRatio()) and the target it
     * holds on that measure (leverageTarget()). The capital ratio above is
     * clamped at ten and a city's bank is often held by this one instead
     * (leverageBinds()), which was never recorded. Rates, clamped at ten like
     * the capital ratio - nothing on the sheet reads as the ceiling - and
     * from 0.7.46 on: an older history starts them empty.
     */
    private List<Double> bankLeverageRatio = new ArrayList<>();
    private List<Double> bankLeverageTarget = new ArrayList<>();

    /* --------------------------- the budget ---------------------------

       Revenue is already kept as one figure. These are its parts, kept
       separately because the interesting question about a tax take is never
       how big it is - it is which tax it came from, and a single total cannot
       answer that.
       ------------------------------------------------------------------ */
    private List<Double> taxWage = new ArrayList<>();
    private List<Double> taxProperty = new ArrayList<>();
    private List<Double> taxSales = new ArrayList<>();
    private List<Double> taxBusiness = new ArrayList<>();
    private List<Double> taxIndustrial = new ArrayList<>();
    private List<Double> contributions = new ArrayList<>();
    private List<Double> pensionBill = new ArrayList<>();
    private List<Double> healthBill = new ArrayList<>();

    /* ---------------------------- housing ----------------------------

       The price, and the two stocks it sits between. Vacancy is not kept - it
       is homes and households, and a stored third copy could disagree with
       both.
       ------------------------------------------------------------------ */
    @JsonAdapter(TodaysSeries.class) private List<Double> rentPrice = new ArrayList<>();
    private List<Long> homes = new ArrayList<>();
    private List<Double> households = new ArrayList<>();

    /* ------------------------- school and care ------------------------- */
    private List<Double> students = new ArrayList<>();
    private List<Double> graduates = new ArrayList<>();
    private List<Double> licences = new ArrayList<>();
    private List<Double> unburied = new ArrayList<>();

    /* ---------------------- outside the families ----------------------

       2026-09-11. The out of work on EI and past it, everybody with no home,
       the orphans, the month's evictions, and what EI, the premium, the
       grants and the student loans came to. Jerus: "the more graphs the
       juicier".
       ------------------------------------------------------------------ */
    private List<Double> outOfWorkOnEi = new ArrayList<>();
    private List<Double> outOfWorkOffEi = new ArrayList<>();
    private List<Double> unhoused = new ArrayList<>();
    private List<Double> orphans = new ArrayList<>();
    private List<Double> evicted = new ArrayList<>();
    private List<Double> eiPaid = new ArrayList<>();
    private List<Double> eiPremiums = new ArrayList<>();
    /** The health premium collected, a month at a time - the EI premium's shape (2026-09-19). */
    private List<Double> healthPremiums = new ArrayList<>();
    private List<Double> studentGrants = new ArrayList<>();
    /*
     * FOOD ASSISTANCE (0.7.43): what the treasury paid toward the households'
     * groceries a month, and the baskets that bought at the price charged.
     * An older save has none until it plays a month, which aligned() pads as
     * "not counting".
     */
    private List<Double> foodAssistance = new ArrayList<>();
    private List<Double> fedByAssistance = new ArrayList<>();
    private List<Double> studentLoansOwed = new ArrayList<>();
    /** Interest the graduates paid on their student loans, a month at a time - the premiums' shape (2026-09-21). */
    private List<Double> studentLoanInterest = new ArrayList<>();

    /* ------------------------------------------------------------------
       THE CENTRAL BANK, 0.7.0. The Money page's year and the year book's:
       M0 (what the central bank owes - every dollar it has made and not
       taken back), M2 (what the public holds - the bank's deposits plus
       currency), what the treasury owes it in advances, its reserves
       liability (M0 less currency, which is none yet, so the two lines lie
       on each other until somebody holds cash), and the month's remittance.
       ------------------------------------------------------------------ */
    private List<Double> m0 = new ArrayList<>();
    private List<Double> m2 = new ArrayList<>();
    private List<Double> advancesToTreasury = new ArrayList<>();
    private List<Double> reserves = new ArrayList<>();
    private List<Double> remittance = new ArrayList<>();

    /* ------------------------------------------------------------------
       THE LONG SICK, 2026-09-11. How many have been sick more than two
       months, how many died of it, and what share of the sick got better.
       ------------------------------------------------------------------ */
    private List<Double> sickPastTwoMonths = new ArrayList<>();
    private List<Double> diedOfIllness = new ArrayList<>();
    private List<Double> sickRecovery = new ArrayList<>();

    /* ------------------------------------------------------------------
       THE HOUSEHOLDS, BY SHAPE, 2026-09-11. Jerus: a record of how many
       households of each type the city has, now that the builder keeps what
       still fits from month to month. One series per shape, keyed by the
       shape's name so a shape added later starts its own series rather than
       reading another's - the same reason the market's series are a map.
       Counted after the housing valves: what the landlords see.
       ------------------------------------------------------------------ */
    private Map<String, List<Double>> householdsByShape = new LinkedHashMap<>();

    /* ------------------------------------------------------------------
       WHO DIED, 2026-09-11. The month's dead by age band, and how many of
       them were orphans or had no home (Unemployment.attributeDeaths()).
       Monthly, like every flow here: the running totals Jerus asked for are
       derived on the way to the screen, so they cannot drift from these.
       ------------------------------------------------------------------ */
    private List<Double> deathsBabies = new ArrayList<>();
    private List<Double> deathsChildren = new ArrayList<>();
    private List<Double> deathsTeens = new ArrayList<>();
    private List<Double> deathsAdults = new ArrayList<>();
    private List<Double> deathsSeniors = new ArrayList<>();
    /** The over-85s, since the band was split on 2026-09-15. */
    private List<Double> deathsElders = new ArrayList<>();
    private List<Double> deathsOrphans = new ArrayList<>();
    private List<Double> deathsUnhoused = new ArrayList<>();

    /* ------------------------------------------------------------------
       CRIME, THE POLICE AND THE PRISONS, 2026-09-11 (night). The rate a
       year per 100,000, the police coverage, who is inside and who was
       caught with nowhere to put them, what was stolen, who was killed -
       killed also counted with the dead - the bill, and each reason's share
       of the crime, by the reason's saved name.
       ------------------------------------------------------------------ */
    private List<Double> crimeRate = new ArrayList<>();
    private List<Double> policeCoverage = new ArrayList<>();
    private List<Double> prisoners = new ArrayList<>();
    /** The owner families' adults, off the labour force (PopulationManager.getOwners()): YearBook.labourForce() takes them off as the model does (BO1-S). */
    private List<Double> owners = new ArrayList<>();
    private List<Double> caughtNotHeld = new ArrayList<>();
    private List<Double> stolen = new ArrayList<>();
    private List<Double> deathsKilled = new ArrayList<>();
    private List<Double> safetyBill = new ArrayList<>();
    private Map<String, List<Double>> crimeByCause = new LinkedHashMap<>();

    /** The series name the screens ask for, per reason for crime. */
    public static String crimeKey(Crime.Cause cause) { return "crime:" + cause.name(); }

    /** The series name the screens ask for, per household shape. */
    public static String householdKey(FamilyStructure shape) { return "households:" + shape.name(); }

    /* ------------------------- what runs out ------------------------- */
    private List<Long> constructionCapacity = new ArrayList<>();
    private List<Double> landUse = new ArrayList<>();

    /* --------------------------- the market ---------------------------

       Jerus, 2026-09-11: "add a history of the stock price for each company,
       both in each industry, and in the reports rail." One series per
       company, by the register's name, from the month it lists - so a
       company listed in month 40 has a series 40 shorter than the axis, and
       aligned() pads the front with "we were not counting", which is the
       truth. Two of them: what the desk quoted, and what the register said
       a share was worth, because the distance between the two is the thing
       a shareholder watches.

       PER FOUNDING SHARE, not per share. A share splits a hundred for one
       when it gets dear, and a chart of the raw quote would fall a
       hundredfold in the month nothing happened to anybody's wealth. See
       Exchange.pricePerFoundingShare() - the last trade since 0.7.12 round 2,
       the dealer's quote before. Money, so a reform scales it.
       ------------------------------------------------------------------ */
    @JsonAdapter(TodaysSeriesByCompany.class) private Map<String, List<Double>> sharePrice = new LinkedHashMap<>();
    @JsonAdapter(TodaysSeriesByCompany.class) private Map<String, List<Double>> shareValue = new LinkedHashMap<>();

    /** The series name the screens ask for, per company. */
    public static String priceKey(String company) { return "sharePrice:" + company; }
    public static String valueKey(String company) { return "shareValue:" + company; }

    /* ------------------------- the sectors (0.7.4) -------------------------

       Jerus, on the sector list: "i think it would be pretty for beside each
       sector to show some quick info, not only net income and change but
       also a little graph of its net income, perhaps how much workers it
       employs total". SectorBooks keeps two months and a sparkline wants
       two years, so the list gets two series per sector the way the share
       registers have theirs: keyed by the sector's name (Sector.key(), which
       is its label and the register's company name), from the month it is
       first recorded - so an older save has none until it plays a month, and
       aligned() pads the front with "we were not counting".

       The month's net income after tax off the sector's own statement - the
       figure the list's card shows, SectorBooks' netIncome() - a FLOW, money,
       so a reform scales it; and its posts filled, Sector.getWorkers(), a
       LEVEL and a headcount.
       ------------------------------------------------------------------ */
    private Map<String, List<Double>> sectorNetIncome = new LinkedHashMap<>();
    private Map<String, List<Double>> sectorWorkers = new LinkedHashMap<>();

    /* ------------------- the world's moneys (WN4, 2026-10-30) -------------------

       The seven majors that are not the US dollar - the euro, the yen, the pound,
       the yuan, the Canadian and Australian dollars and the Swiss franc, the
       vault's eight but one (WorldMoneys.EIGHT) - each money's units to the US
       dollar (fx + the code: fxEUR), and the dollar cycle and the risk-off level
       (worldCycle, worldRiskOff; logs, positive: the dollar strong, money run to
       safety), a point a month, so the dollar's chart (WN6) has them. And the eight
       central banks' policy rates, the dollar's too (policy + the code: policyUSD,
       XR4; fractions a year, PolicyRates). A city with no world file keeps none of them, and one whose moneys came late has them
       from that month: aligned() pads the front with "we were not counting". They
       are the world's rates and not money of the city's, so a reform leaves them.
       ------------------------------------------------------------------ */
    private Map<String, List<Double>> worldMoney = new LinkedHashMap<>();

    /** The series of a major's units to the US dollar: "fxEUR". */
    public static String worldRateKey(String code) { return "fx" + code; }

    /** The series of a central bank's policy rate, a fraction a year (XR4): "policyUSD", for each of the eight, the dollar's too. */
    public static String policyRateKey(String code) { return "policy" + code; }

    /** The dollar cycle's series and the risk-off's. */
    public static final String WORLD_CYCLE = "worldCycle", WORLD_RISK_OFF = "worldRiskOff";

    /* ------------------- the research (R5, 2026-11-06) -------------------

       The Found page's graphs (Policy > Research): the researchers over time, the money over time and the share of the equipment fitted. None can be
       rebuilt from a save (a flow cannot be reconstructed from the state a month ended in; the discoveries themselves can, and are not here:
       ResearchView derives them). Three series, kept only by a city founded the 1900 way - research runs in no other, so a city founded the
       default way has no such series and its history file, its year book and its charts stay as they were - and in a map by name, as the world's
       moneys are, so that a city without them has none and aligned() reads them as "not recorded":

         researchersEngineering, researchersMedicine, researchersBusiness, researchersLaw (researchersKey()):
             a field's researchers in the month, the city's own and the labs' (Research.researchers() + labResearchers()); a LEVEL, a head count.
         researchSpend: the month's research bill (EconomyManager.getResearchBill(): the posts' pay and the labs' other costs) and the prizes the
             treasury paid the labs (Game.getPrizePaid()), the city's money; a FLOW, so a reform scales it.
         equipmentFitted: the share of the equipment standing that is fitted, 0 to 1 (ResearchView.fittedShare()); a RATE. It begins in the first
             month with a stack that carries a known piece, so the months before it read as "not counting" (NaN: JSON holds no NaN, which is why it is
             not stored as one). A month after that with no such stack at all (every one pulled down) records 0.

       All three are struck at the month's close, where recordMonth() runs, after the bill is struck, the researchers have worked the problems, the
       prizes are paid and the fittings done, so each is the month's own figure and not the last month's.
       ------------------------------------------------------------------ */
    private Map<String, List<Double>> researchSeries = new LinkedHashMap<>();

    /** Struck power observations, at the strike month; source dispatch and paid dispatch months are separate series. */
    private Map<String, List<Double>> powerSeries = new LinkedHashMap<>();
    /** Annual household debt surveys (HC2), on their own year axis. */
    private List<DebtStatistics.Survey> debtSurveys = new ArrayList<>();

    public List<DebtStatistics.Survey> getDebtSurveys() { return List.copyOf(debtSurveys); }

    private void recordPower(Game game) {
        Map<String, Double> values = PowerView.series(PowerView.of(game));
        if (values.isEmpty()) return; // An older save carries no row observations: no reconstruction.
        for (String key : values.keySet()) powerSeries.computeIfAbsent(key, k -> new ArrayList<>());
        // A row that leaves the fleet ran zero, including a gap before it returns. Sparse tail alignment must not erase that gap.
        for (Map.Entry<String, List<Double>> e : powerSeries.entrySet()) e.getValue().add(values.getOrDefault(e.getKey(), 0.0));
    }

    /** The series of a field's researchers (the city's and the labs'): "researchersEngineering", "researchersMedicine", "researchersBusiness", "researchersLaw". */
    public static String researchersKey(ResearchCatalog.Field field) {
        return "researchers" + capitalised(field.name().toLowerCase(java.util.Locale.ROOT));
    }

    /** The month's research bill and prizes paid, the city's money. */
    public static final String RESEARCH_SPEND = "researchSpend";

    /** The share of the equipment standing that is fitted, 0 to 1; begins when there is equipment to count. */
    public static final String EQUIPMENT_FITTED = "equipmentFitted";

    /* ------------------- the trade by partner (WN3, 2026-10-28) -------------------

       Each finished calendar year's table of the city's trade with the world's
       nations (PartnerTrade.Table): per (good, nation) the units and the
       thousands of the city's money, sold and bought, sparse. A list a YEAR and
       not a series on the month axis, so it is not in seriesByName(): appendMonth()
       adds nothing to it and foldOldYears() leaves it alone - a year is already
       the fold. Game's tallyThePartners() sets it when a year finishes; a city
       with no world file keeps none. A flow cannot be reconstructed, so there is
       no back-fill: an older city's list starts at its first year on this build.
       The tables are immutable (records of numbers), so a snapshot shares them.
       ------------------------------------------------------------------ */
    private List<PartnerTrade.Table> tradeByPartner = new ArrayList<>();

    /** The series name the screens ask for, per sector: the month's net income after tax. */
    public static String netIncomeKey(String sector) { return "netIncome:" + sector; }
    /** ...and its posts filled. */
    public static String workersKey(String sector)   { return "workers:" + sector; }

    /* ------------------------ GDP in layers (0.7.6) ------------------------

       Jerus: "have it so the gdp graph can be a toggle, and if toggled it
       switches from line to mountain graph ... showing how much is made up
       of investments, net exports, government spending, aka breaking it
       down." gdp is C+I+G+NX and only the sum was kept, so the four parts
       are kept beside it, off NationalAccounts' own getters - consumption,
       investment, government and net exports - each a FLOW and money, so a
       reform scales them. They add up to gdp for the month to the cent
       (each is rounded on its own), and an older save has none of them
       until it plays a month, which aligned() pads as "not counting".
       ------------------------------------------------------------------ */
    private List<Double> consumption = new ArrayList<>();
    private List<Double> investment = new ArrayList<>();
    private List<Double> government = new ArrayList<>();
    private List<Double> netExports = new ArrayList<>();

    /* --------------------- the city's fund (0.7.39) ---------------------

       Jerus, 2026-10-02: "the city fund should show pnl and acb and all
       that". The fund's worth each month (Game.fundValue(), what its transfer
       is struck on), and what the city has put into it and taken out of it,
       CUMULATIVE (TreasuryFund.getPutIn(), getTakenOut()) - so a month's flow
       is a difference and nothing new is kept on the fund. The fund's
       Portfolio chart and its return over the chart's window (FundView.rangeReturn(),
       Modified Dietz) read the three. Money, so a reform scales them; an
       older save has none until it plays a month, which aligned() pads as
       "not counting".
       ------------------------------------------------------------------ */
    private List<Double> fundValue = new ArrayList<>();
    private List<Double> fundPutIn = new ArrayList<>();
    private List<Double> fundTakenOut = new ArrayList<>();

    /* ------------------ the new price model, read (0.7.45) ------------------

       The UI pass over 0.7.42-0.7.44's prices: what City History draws of
       the anchor, the basket, the shelf and who goes without. The expected
       price level every Pe-struck constant is struck at; each component's
       own level, chained across every link (PriceIndex.getComponentLevel()),
       and its weight in the basket in force, with the month that basket was
       linked - a change in it is a link, which the chart marks; the shelf
       price and its floor (money, so a reform scales them); the baskets
       asked for at the price and handed over; the hunger and its priced-out
       half, and the households on food assistance; and the margin the
       kitchens and the counters charge against the one they aim at. Recorded
       from 0.7.45 with no back-fill - a flow cannot be reconstructed - so an
       older city's lines start at its first month on this build, which
       aligned() pads as "not counting".
       ------------------------------------------------------------------------ */
    private List<Double> expectedLevel = new ArrayList<>();
    private List<Double> indexGroceries = new ArrayList<>();
    private List<Double> indexRent = new ArrayList<>();
    private List<Double> indexMeals = new ArrayList<>();
    private List<Double> indexLuxury = new ArrayList<>();
    private List<Double> indexServices = new ArrayList<>();
    private List<Double> indexNewCars = new ArrayList<>();
    private List<Double> indexPetrol = new ArrayList<>();
    private List<Double> indexLampOil = new ArrayList<>();
    private List<Double> indexHomeCoal = new ArrayList<>();
    private List<Double> weightGroceries = new ArrayList<>();
    private List<Double> weightRent = new ArrayList<>();
    private List<Double> weightMeals = new ArrayList<>();
    private List<Double> weightLuxury = new ArrayList<>();
    private List<Double> weightServices = new ArrayList<>();
    private List<Double> weightNewCars = new ArrayList<>();
    private List<Double> weightPetrol = new ArrayList<>();
    private List<Double> weightLampOil = new ArrayList<>();
    private List<Double> weightHomeCoal = new ArrayList<>();
    private List<Double> basketLinkedAt = new ArrayList<>();
    private List<Double> shelfPrice = new ArrayList<>();
    private List<Double> shelfFloor = new ArrayList<>();
    private List<Double> basketsAsked = new ArrayList<>();
    private List<Double> basketsHanded = new ArrayList<>();
    private List<Double> hunger = new ArrayList<>();
    private List<Double> hungerPricedOut = new ArrayList<>();
    private List<Double> householdsAssisted = new ArrayList<>();
    private List<Double> mealMargin = new ArrayList<>();
    private List<Double> mealTargetMargin = new ArrayList<>();
    private List<Double> luxuryMargin = new ArrayList<>();
    private List<Double> luxuryTargetMargin = new ArrayList<>();

    /** The name each component's chained level is kept under (PriceIndex.COMPONENTS order): "indexGroceries" and so on. */
    public static String indexKey(int component) { return "index" + capitalised(PriceIndex.COMPONENT_NAMES[component]); }

    /** ...and its weight in the basket in force: "weightGroceries" and so on. */
    public static String weightKey(int component) { return "weight" + capitalised(PriceIndex.COMPONENT_NAMES[component]); }

    private static String capitalised(String s) {
        StringBuilder key = new StringBuilder();
        for (String word : s.split(" ")) {
            if (!word.isEmpty()) key.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return key.toString();
    }

    /** The component lists in COMPONENTS order, for the recording and the reform. */
    private List<List<Double>> indexLists()  { return java.util.List.of(indexGroceries, indexRent, indexMeals, indexLuxury, indexServices, indexNewCars, indexPetrol, indexLampOil, indexHomeCoal); }
    private List<List<Double>> weightLists() { return java.util.List.of(weightGroceries, weightRent, weightMeals, weightLuxury, weightServices, weightNewCars, weightPetrol, weightLampOil, weightHomeCoal); }

    /* ==================================================================
       RECORDING
       ================================================================== */

    /**
     * One month, read off the city itself.
     *
     * TAKES THE GAME rather than twenty-one arguments. The old signature was
     * eight positional numbers, which was survivable; twenty-one would be a
     * machine for transposing two of them silently, and nothing in a list of
     * doubles complains when the debt goes in the interest-rate slot.
     *
     * Every read here is a getter the screens already use, so the graph cannot
     * drift from what the rest of the game says it is showing.
     */
    public void recordMonth(Game game) {

        settle();
        if (untrusted) return;
        int incoming = game.getMonth();
        if (month == null || (!month.isEmpty() && month.get(month.size() - 1) == null)) {
            untrusted = true;
            return;
        }
        if (!month.isEmpty()) {
            int last = month.get(month.size() - 1);
            if (last > incoming) return;
            if (last == incoming) {
                // Refresh this month's figures without duplicating its axis point or dropping finished partner years.
                List<PartnerTrade.Table> years = tradeByPartner;
                restoreFrom(cutAt(incoming - 1));
                tradeByPartner = years;
            }
        }
        unit = game.getDenomination().getUnit();
        EconomyManager economy = game.getEconomyManager();
        NationalAccounts accounts = economy.getNationalAccounts();
        PopulationManager people = game.getPopulationManager();

        month.add(game.getMonth());

        cash.add(money2(game.getCash()));
        gdp.add(money2(economy.getMonthGdp()));
        // ...and the four parts it is the sum of (0.7.6), off the same accounts.
        consumption.add(money2(accounts.getConsumption()));
        investment.add(money2(accounts.getInvestment()));
        government.add(money2(accounts.getGovernment()));
        netExports.add(money2(accounts.getNetExports()));
        debt.add(money2(game.getDebtManager().getAllPrincipal()));
        // Four decimals: a rate is a fraction and rounding it to cents would
        // record every rate under 0.5% as zero.
        interestRate.add(Math.round(game.getDebtManager().getRate() * 10000.0) / 10000.0);
        revenue.add(money2(accounts.getTotalRevenue()));
        surplus.add(money2(accounts.getBalance()));
        retiredGain.add(money2(accounts.getRetiredGain()));
        debtExchange.add(money2(accounts.getDebtExchangeGain()));
        cityCapital.add(money2(accounts.getCapitalSpending()));

        jobs.add(people.getTotalJobs());
        workforce.add(people.getWorkforce());
        outOfWork.add(people.getUnemployed());
        population.add(people.getPopulation());

        PopulationCohorts pyramid = game.getCohorts();
        Migration flows = game.getMigration();
        births.add(Math.round(pyramid.getLastBirths()));
        deaths.add(Math.round(pyramid.getLastDeaths()));
        arrivals.add(Math.round(flows.getLastArrivals()));
        departures.add(Math.round(flows.getLastDepartures()));
        totalWage.add(money2(people.getTotalWage()));

        LabourMarket labour = game.getLabourMarket();
        // The prices a household pays or is paid are recorded to six significant figures (EP1): fixed places (cents of thousands, four places, six)
        // kept three digits of a wage and one of a rent once the opening prices were 1900's, a thirty-eighth of today's.
        minimumWage.add(moneySig(labour.getMinimumWage()));
        unskilledPremium.add(round4(labour.premium(JobType.NO_DIPLOMA)));

        double[] mix = people.getBandShare();
        skilledShare.add(round4(1 - mix[WageBand.NONE.ordinal()]));

        Education schools = game.getEducation();
        schoolCoverage.add(round4(schools.basicCoverage()));
        schoolBill.add(money2(schools.getNetCost()));

        energyRatio.add(round4(game.getEnergyRatio()));
        recordPower(game);
        waterRatio.add(round4(game.getWaterRatio()));
        roadRatio.add(round4(game.getRoadRatio()));
        sickRate.add(round4(game.getHealth().getSickRate()));
        careCoverage.add(round4(game.getHealth().getCoverage()));
        outbreak.add(round4(game.getHealth().getOutbreakSeverity()));

        landPrice.add(roundSig(game.getLandManager().getGroundUsdPerSqFt()));
        foodPrice.add(moneySig(game.getSectors().retail().getFoodPrice()));
        materialsPrice.add(moneySig(game.getBuildingManager().getConstructionMaterialPrice()));
        orePrice.add(moneySig(game.getMarkets().get(Good.IRON).exportPrice()));

        /* ------------------------- the edge ------------------------- */
        ForeignAccounts abroad = game.getForeignAccounts();
        fxRate.add(money4(abroad.getRate()));
        fxParity.add(money4(abroad.getParity()));
        fxFair.add(money4(abroad.getFairLevel()));
        fxMarket.add(round4(abroad.deviationFromFair()));
        fxShadow.add(money4(abroad.getShadowRate()));
        fxCover.add(round2(Math.min(99, abroad.importCover())));
        reservesUsd.add(round2(abroad.getReservesUsd()));
        foreignDebtUsd.add(round2(abroad.getForeignDebtUsd()));
        currentAccount.add(money2(abroad.currentAccount()));
        exportsAbroad.add(money2(abroad.getExports()));
        importsAbroad.add(money2(abroad.tradeImports()));
        ipCharges.add(money2(LicenceFees.paid(game)));
        ipAccrued.add(money2(LicenceFees.accrued(game)));
        publicIpCharges.add(money2(game.getPublicIpPaid()));
        publicIpAccrued.add(money2(game.getPublicIpPending()));
        // ...and the world's moneys, where the city has them (WN4): the seven majors against the US dollar, the cycle and the risk-off.
        WorldMoneys moneys = game.getWorldMoneys();
        if (moneys != null) {
            for (String code : WorldMoneys.EIGHT) {
                if (!code.equals(Nations.DOLLAR)) worldMoney.computeIfAbsent(worldRateKey(code), k -> new ArrayList<>()).add(rate4(moneys.rate(code)));
            }
            worldMoney.computeIfAbsent(WORLD_CYCLE, k -> new ArrayList<>()).add(round6(moneys.cycle()));
            worldMoney.computeIfAbsent(WORLD_RISK_OFF, k -> new ArrayList<>()).add(round6(moneys.riskOff()));
            // ...and the eight central banks' policy rates (XR4), fractions a year, the dollar's too.
            PolicyRates rates = game.getPolicyRates();
            if (rates != null) {
                for (String code : WorldMoneys.EIGHT) worldMoney.computeIfAbsent(policyRateKey(code), k -> new ArrayList<>()).add(round6(rates.rate(code)));
            }
        }

        /* --------------------- money and credit --------------------- */
        priceIndex.add(round4(game.getPriceIndex().getIndex()));
        usPrices.add(game.getWorldEconomy().getPriceLevel());
        expectedInflation.add(round4(game.getExpectations().getExpectedInflation()));
        credibility.add(round4(game.getExpectations().getCredibility()));
        businessDebt.add(money2(economy.getBusinessDebtManager().getTotalPrincipal()));
        businessBonds.add(money2(game.getBondMarket().totalFace()));

        Bank lender = game.getBank();
        bankDeposits.add(money2(lender.depositsGathered()));
        bankLent.add(money2(lender.getBook()));
        bankEquity.add(money2(lender.equity()));
        bankWriteOffs.add(money2(lender.getWriteOffs()));
        bankCapacity.add(money2(lender.capacity()));
        // CLAMPED AT TEN. strain() is Double.MAX_VALUE in a city with no bank,
        // which is correct and unplottable - it would flatten every other point
        // on the chart into the axis. Ten times capacity is already off any
        // scale a player cares about.
        bankStrain.add(round4(Math.min(10, lender.strain())));
        bankProfit.add(money2(lender.getNetIncome()));
        bankBranches.add(round2(lender.getBranches()));
        householdSavings.add(money2(game.getHouseholds().getCumulativeSaving()));
        capitalGainsTax.add(money2(game.getHouseholdBalance().getCapitalGainsTax()));
        unclaimedReceipts.add(money2(game.getEstateCustody().cashReceived()));
        custodyNoncash.add(money2(game.getEstateCustody().noncashReceived()));
        custodyLoss.add(money2(game.getEstateCustody().assetLoss()));
        custodyDebtGain.add(money2(game.getEstateCustody().debtGain()));
        custodyPaperRetired.add(money2(game.getEstateCustody().paperConsolidated()));
        custodyBook.add(money2(game.getEstateCustody().getLedger().acbHeld()));
        custodyPaper.add(money2(game.getEstateCustody().pendingPaper()));
        custodyPaperFinding.add(money2(game.getEstateCustody().paperFinding()));
        custodyUsd.add(round2(game.getEstateCustody().usd()));
        custodyCars.add(round2(game.getEstateCustody().cars()));
        custodyLossCarry.add(money2(game.getEstateCustody().lossCarried()));
        custodyCouponDue.add(money2(game.getEstateCustody().pendingCoupons()));
        dividendTax.add(money2(game.getHouseholdBalance().getDividendTax()));
        capitalTaxConsolidated.add(money2(game.getHouseholdBalance().getCapitalTaxConsolidated()));
        capitalTaxWrittenOff.add(money2(game.getHouseholdBalance().getCapitalTaxWrittenOff()));
        capitalTaxOutstanding.add(money2(game.getHouseholdBalance().getCapitalTaxOutstanding()));
        capitalTaxAssessed.add(money2(game.getHouseholdBalance().getCapitalTaxAssessed()));

        double policy = game.getDebtManager().getPolicyRate();
        policyRate.add(round4(policy));
        bankPrime.add(round4(lender.prime(policy)));
        bankDepositRate.add(round4(lender.depositRate()));
        bankFees.add(money2(lender.feeIncome()));
        bankCapitalRatio.add(round4(lender.getWeightedBook() > 0 ? Math.min(10, lender.capitalRatio()) : 10));
        bankCapitalTarget.add(round4(lender.capitalTarget()));
        bankAllowance.add(money2(lender.getAllowance()));
        bankProvisions.add(money2(lender.provisions()));
        bankDividends.add(money2(lender.getDividendsPaid()));
        // Clamped at ten times, like the ratio: a month's income over a
        // sliver of equity is not a return anybody earns.
        bankReturnOnEquity.add(round4(Math.max(-10, Math.min(10, lender.returnOnEquity()))));
        // ...and the leverage ratio and its target (A7, 0.7.46), the ratio at the same ceiling.
        bankLeverageRatio.add(round4(Math.min(10, lender.leverageRatio())));
        bankLeverageTarget.add(round4(lender.leverageTarget()));

        CentralBank cb = game.getCentralBank();
        m0.add(money2(cb.m0()));
        m2.add(money2(game.getM2()));
        advancesToTreasury.add(money2(cb.getAdvancesToTreasury()));
        reserves.add(money2(cb.getReserves()));
        remittance.add(money2(cb.getRemitted()));

        /* ------------------------ the budget ------------------------ */
        taxWage.add(money2(accounts.getTaxWage()));
        taxProperty.add(money2(accounts.getPropertyTax()));
        taxSales.add(money2(accounts.getTaxSales()));
        taxBusiness.add(money2(accounts.getTaxBusiness()));
        taxIndustrial.add(money2(accounts.getTaxIndustrial()));
        contributions.add(money2(accounts.getContributions()));
        pensionBill.add(money2(accounts.getPensions()));
        healthBill.add(money2(game.getHealthcare().getNetCost()));

        /* ------------------------- housing ------------------------- */
        rentPrice.add(moneySig(game.getSectors().realEstate().getRentPrice()));
        homes.add(game.getBuildingManager().getTotalHomes());
        // The alone out of work keep their door, so a layoff takes no household from the series (HF1).
        households.add(round2(game.getFamilies().countedHouseholds()));

        /* --------------------- school and care --------------------- */
        students.add(round2(sum(schools.getStudying())));
        // The month's gains, not the movement, which nets to nothing (A6, 0.7.46).
        graduates.add(round2(schools.gainedThisMonth()));
        licences.add(round2(sum(schools.getLicences())));
        unburied.add(round2(game.getHealthcare().getUnburied()));

        /* ------------------- outside the families ------------------- */
        Unemployment pool = game.getUnemployment();
        FamilyModel families = game.getFamilies();
        outOfWorkOnEi.add(round2(pool.onEi()));
        outOfWorkOffEi.add(round2(pool.getOffEi()));
        double noDoor = pool.getUnhoused();
        for (double v : families.unhousedPeopleByBand()) noDoor += v;
        unhoused.add(round2(noDoor));
        orphans.add(round2(families.getOrphansTotal()));
        evicted.add(round2(game.getHouseholdBalance().getEvicted()));
        eiPaid.add(money2(accounts.getEiBenefits()));
        eiPremiums.add(money2(accounts.getEiPremiums()));
        healthPremiums.add(money2(accounts.getHealthPremiums()));
        studentGrants.add(money2(accounts.getStudentGrants()));
        foodAssistance.add(money2(game.getEconomyManager().getFoodAssistance()));
        fedByAssistance.add(round2(game.getHouseholdBalance().getFedByAssistance()));
        studentLoansOwed.add(money2(game.getHouseholdBalance().totalStudentDebt()));
        studentLoanInterest.add(money2(accounts.getStudentLoanInterest()));
        Sickness sickness = game.getSickness();
        sickPastTwoMonths.add(round2(sickness.peoplePastTwoMonths(pyramid)));
        diedOfIllness.add(round2(sickness.getLastDeaths()));
        sickRecovery.add(round4(sickness.getLastRecovery()));
        for (FamilyStructure shape : FamilyStructure.values()) {
            householdsByShape.computeIfAbsent(shape.name(), k -> new ArrayList<>())
                    .add(round2(families.totalOf(shape)));
        }
        deathsBabies.add(round2(pyramid.getDeaths(AgeBand.BABY)));
        deathsChildren.add(round2(pyramid.getDeaths(AgeBand.CHILD)));
        deathsTeens.add(round2(pyramid.getDeaths(AgeBand.TEEN)));
        deathsAdults.add(round2(pyramid.getDeaths(AgeBand.ADULT)));
        deathsSeniors.add(round2(pyramid.getDeaths(AgeBand.SENIOR)));
        deathsElders.add(round2(pyramid.getDeaths(AgeBand.ELDER)));
        deathsOrphans.add(round2(game.getLastOrphanDeaths()));
        deathsUnhoused.add(round2(game.getLastUnhousedDeaths()));
        Crime crime = game.getCrime();
        crimeRate.add(round2(crime.getRatePer100k()));
        policeCoverage.add(round4(crime.getCoverage()));
        prisoners.add(round2(crime.prisoners()));
        owners.add(round2(people.getOwners()));
        caughtNotHeld.add(round2(crime.getNotHeld()));
        stolen.add(money2(crime.getStolen()));
        deathsKilled.add(round2(pyramid.getKilled(AgeBand.ADULT)));
        safetyBill.add(money2(crime.getGrossCost()));
        for (Crime.Cause cause : Crime.Cause.values()) {
            crimeByCause.computeIfAbsent(cause.name(), k -> new ArrayList<>())
                    .add(round2(crime.getCrimes(cause)));
        }

        /* ----------------------- what runs out ----------------------- */
        constructionCapacity.add(game.getBuildingManager().getTotalConstructionCapacity());
        landUse.add(round4(game.getLandManager().getUtilisation()));

        /* ------------------------- the market ------------------------- */
        Equity register = game.getEquity();
        Exchange exchange = game.getExchange();
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            if (register.getShares(c) <= 0) continue;   // not listed: not counting
            String company = Equity.COMPANIES[c];
            // ...to six significant figures (C5, 0.7.48): four places rounded a consolidated company to nothing.
            sharePrice.computeIfAbsent(company, k -> new ArrayList<>())
                    .add(moneySig(exchange.pricePerFoundingShare(c)));
            shareValue.computeIfAbsent(company, k -> new ArrayList<>())
                    .add(moneySig(exchange.fairPerFoundingShare(c)));
        }

        /* ------------------------- the sectors ------------------------- */
        for (Sector sector : game.getSectors().all()) {
            sectorNetIncome.computeIfAbsent(sector.key(), k -> new ArrayList<>())
                    .add(money2(sector.statement().netIncome));
            sectorWorkers.computeIfAbsent(sector.key(), k -> new ArrayList<>())
                    .add(round2(sector.getWorkers()));
        }

        /* ------------------ the new price model, read (0.7.45) ------------------ */
        PriceIndex basket = game.getPriceIndex();
        expectedLevel.add(round4(finite(game.getExpectations().getExpectedLevel())));
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) {
            indexLists().get(k).add(round4(finite(basket.getComponentLevel(k))));
            weightLists().get(k).add(round4(finite(basket.getWeight(k))));
        }
        basketLinkedAt.add((double) basket.getLinkedMonth());
        ham.citybuildersim.sectors.Retail shops = game.getSectors().retail();
        shelfPrice.add(money6(finite(shops.getStoreSellPrice())));
        shelfFloor.add(money6(finite(shops.getFloorPrice())));
        basketsAsked.add(round2(finite(shops.getDemandAtPrice())));
        basketsHanded.add((double) shops.getProductsSold());
        HouseholdBalance fed = game.getHouseholdBalance();
        if (game.getMonth() % 12 == 0) debtSurveys.add(DebtStatistics.survey(fed, game.getMonth()));
        hunger.add(round4(finite(fed.getHungerRate())));   // a month nobody was measured in is drawn at nought, as a founding month was
        hungerPricedOut.add(round4(finite(fed.getHungerPricedOut())));
        householdsAssisted.add(round2(finite(fed.getHouseholdsAssisted())));
        mealMargin.add(round4(finite(game.getSectors().restaurants().getMargin())));
        mealTargetMargin.add(round4(finite(game.getSectors().restaurants().getTargetMargin())));
        luxuryMargin.add(round4(finite(game.getSectors().luxuryRetail().getMargin())));
        luxuryTargetMargin.add(round4(finite(game.getSectors().luxuryRetail().getTargetMargin())));

        /* ------------------------- the research (R5) -------------------------
           A city founded the 1900 way only (see the field's note). */
        if (game.foundedUnfitted()) {
            Research research = game.getResearch();
            for (ResearchCatalog.Field field : ResearchCatalog.Field.values()) {
                researchSeries.computeIfAbsent(researchersKey(field), k -> new ArrayList<>())
                        .add(round2(finite(research.researchers(field) + research.labResearchers(field))));
            }
            researchSeries.computeIfAbsent(RESEARCH_SPEND, k -> new ArrayList<>())
                    .add(money2(finite(economy.getResearchBill() + game.getPrizePaid())));
            double fitted = ResearchView.fittedShare(game);
            if (!Double.isNaN(fitted) || researchSeries.containsKey(EQUIPMENT_FITTED)) {
                researchSeries.computeIfAbsent(EQUIPMENT_FITTED, k -> new ArrayList<>()).add(round4(finite(fitted)));
            }
        }

        /* --------------------- the city's fund (0.7.39) ---------------------
           Last, after the share prices: the warrants' value in fundValue()
           reads the bank's price history (Game.bankVolatility()), which has
           this month in it only from here. */
        if (game.historyRecordProbeForTest != null) game.historyRecordProbeForTest.accept(1);
        fundValue.add(money2(game.fundValue()));
        fundPutIn.add(money2(game.getFund().getPutIn()));
        fundTakenOut.add(money2(game.getFund().getTakenOut()));

        // ...and a year past the newest MONTHLY_KEPT months folds (0.7.55).
        foldOldYears();
    }

    /* ==================================================================
       THE FOLD (0.7.55)

       A year folds once every month of it is older than the newest
       MONTHLY_KEPT, so the months kept never fall under MONTHLY_KEPT: the
       year a month of 6,001 starts to leave folds the month its last month
       leaves, and from then on one year a year. Incremental - recordMonth()
       asks after every month - and so a history is never folded twice and
       never refolded: an entry once a year stays that year.
       ================================================================== */

    /**
     * Folds every calendar year whose months are all older than the newest
     * MONTHLY_KEPT, oldest first; nothing in a history of MONTHLY_KEPT
     * months or fewer. Called at the end of recordMonth(); public for a
     * harness that builds a history by hand.
     */
    public void foldOldYears() {
        settle();
        if (untrusted) return;
        while (true) {
            int first = yearlyPoints();
            int monthly = month.size() - first;
            if (monthly <= MONTHLY_KEPT) return;
            int year = CityCalendar.yearOf(month.get(first));
            int end = first;
            while (end < month.size() && CityCalendar.yearOf(month.get(end)) == year) end++;
            if (monthly - (end - first) < MONTHLY_KEPT) return;
            foldYear(first, end);
        }
    }

    /** Axis entries [from, to) - one calendar year's months - into one entry at the year's last month, every series by its rule. */
    private void foldYear(int from, int to) {
        int axis = month.size();
        for (Map.Entry<String, List<? extends Number>> e : seriesByName().entrySet()) {
            foldSeries(e.getKey(), e.getValue(), axis, from, to);
        }
        int last = month.get(to - 1);
        month.subList(from, to).clear();
        month.add(from, last);
        foldedMonths.add(to - from);
    }

    /**
     * One series' months for axis entries [from, to), folded in place by its
     * rule (YearBook.kindOf()): FLOW added, RATE averaged, LEVEL - and a
     * series nobody has given a rule, as the year book folds it - the last.
     * A series that began inside the year folds the months it has; one that
     * began after it is not touched, and still lines up with the axis's end.
     * A count stays a whole number: a Long series' months are added as longs.
     */
    @SuppressWarnings("unchecked")
    private static void foldSeries(String name, List<? extends Number> raw, int axis, int from, int to) {
        if (raw == null) return;
        int offset = axis - raw.size();
        int s = Math.max(0, from - offset), e = Math.min(raw.size(), to - offset);
        if (e <= s) return;
        Number folded = foldedValue(name, raw, s, e);
        List<Number> list = (List<Number>) raw;
        list.subList(s, e).clear();
        list.add(s, folded);
    }

    private static Number foldedValue(String name, List<? extends Number> raw, int s, int e) {
        YearBook.Kind kind = YearBook.kindOf(name);
        boolean whole = raw.get(s) instanceof Long;
        Number folded;
        if (kind == YearBook.Kind.FLOW) {
            if (whole) {
                long sum = 0;
                for (int i = s; i < e; i++) sum += raw.get(i).longValue();
                folded = sum;
            } else {
                double sum = 0;
                for (int i = s; i < e; i++) sum += raw.get(i).doubleValue();
                folded = sum;
            }
        } else if (kind == YearBook.Kind.RATE) {
            double sum = 0;
            int seen = 0;
            for (int i = s; i < e; i++) {
                double v = raw.get(i).doubleValue();
                if (Double.isNaN(v)) continue;
                sum += v;
                seen++;
            }
            double mean = seen > 0 ? sum / seen : raw.get(e - 1).doubleValue();
            folded = whole ? (Number) Math.round(mean) : (Number) mean;
        } else {
            folded = raw.get(e - 1);
        }
        return folded;
    }

    /** Exact stored observations, allowing only the same complete-year folding the model performs. */
    boolean containsRecordedPrefix(HistorySave prior, int cutoff) {
        if (untrusted || prior.untrusted || !orderedAxis() || !prior.orderedAxis()) return false;
        Map<String, List<? extends Number>> into = seriesByName(), from = prior.seriesByName();
        int at = 0;
        for (int p = 0; p < prior.months();) {
            int start = prior.firstMonthOf(p), end = prior.month.get(p);
            if (end > cutoff) return false;
            while (at < months() && month.get(at) < start) at++;
            if (at >= months() || firstMonthOf(at) != start) return false;
            int pe = p, ne = at;
            end = Math.max(end, month.get(ne));
            boolean grew;
            do {
                grew = false;
                while (pe + 1 < prior.months() && prior.firstMonthOf(pe + 1) <= end) {
                    if (prior.firstMonthOf(pe + 1) != prior.month.get(pe) + 1) return false;
                    pe++; if (prior.month.get(pe) > end) { end = prior.month.get(pe); grew = true; }
                }
                while (ne + 1 < months() && firstMonthOf(ne + 1) <= end) {
                    if (firstMonthOf(ne + 1) != month.get(ne) + 1) return false;
                    ne++; if (month.get(ne) > end) { end = month.get(ne); grew = true; }
                }
            } while (grew);
            if (end > cutoff || prior.month.get(pe) != end || month.get(ne) != end) return false;
            for (var entry : from.entrySet()) {
                List<? extends Number> old = entry.getValue();
                if (old == null || old.isEmpty()) continue;
                if (old.size() > prior.months()) return false;
                int oldOffset = prior.months() - old.size();
                int os = Math.max(p, oldOffset), oe = pe + 1;
                if (os >= oe) continue;
                List<? extends Number> next = into.get(entry.getKey());
                if (next == null || next.size() > months()) return false;
                int nextOffset = months() - next.size(), ns = Math.max(at, nextOffset), last = ne + 1;
                if (ns >= last || prior.firstMonthOf(os) != firstMonthOf(ns)) return false;
                if (oe - os > 1 && hasNull(old, os - oldOffset, oe - oldOffset)
                        || last - ns > 1 && hasNull(next, ns - nextOffset, last - nextOffset)) return false;
                Number a = prefixValue(entry.getKey(), old, os - oldOffset, oe - oldOffset);
                Number b = prefixValue(entry.getKey(), next, ns - nextOffset, last - nextOffset);
                if (!sameStoredNumber(a, b)) return false;
            }
            p = pe + 1; at = ne + 1;
        }
        Map<Integer, PartnerTrade.Table> tables = new java.util.HashMap<>();
        if (tradeByPartner != null) for (PartnerTrade.Table table : tradeByPartner)
            if (table == null || tables.put(table.year(), table) != null) return false;
        if (prior.tradeByPartner != null) for (PartnerTrade.Table table : prior.tradeByPartner) {
            if (table == null || table.year() >= CityCalendar.yearOf(cutoff)
                    || !table.equals(tables.remove(table.year()))) return false;
        }
        Map<Integer, DebtStatistics.Survey> surveys = new java.util.HashMap<>();
        if (debtSurveys != null) for (DebtStatistics.Survey survey : debtSurveys)
            if (survey == null || surveys.put(survey.month(), survey) != null) return false;
        if (prior.debtSurveys != null) for (DebtStatistics.Survey survey : prior.debtSurveys) {
            if (survey == null || survey.month() > cutoff || !survey.equals(surveys.remove(survey.month()))) return false;
        }
        return true;
    }

    private static Number prefixValue(String name, List<? extends Number> values, int from, int to) {
        if (to - from == 1) return values.get(from);
        return foldedValue(name, values, from, to);
    }

    private static boolean hasNull(List<? extends Number> values, int from, int to) {
        for (int i = from; i < to; i++) if (values.get(i) == null) return true;
        return false;
    }

    private static boolean sameStoredNumber(Number first, Number second) {
        if (first == null || second == null) return first == second;
        if (first instanceof Long || second instanceof Long)
            return first instanceof Long && second instanceof Long && first.longValue() == second.longValue();
        return Double.doubleToLongBits(first.doubleValue()) == Double.doubleToLongBits(second.doubleValue());
    }

    /**
     * Harnesses only (0.7.55): one more month on every series this history
     * has, each value asked of `value` by the series' name, then the fold
     * recordMonth() ends with - so a history can be grown past MONTHLY_KEPT
     * without a city behind it. A Long series takes the value rounded. A
     * year's debt survey repeats its last groups on the added year axis,
     * just as each monthly series repeats its last value in a padded history.
     */
    @SuppressWarnings("unchecked")
    void appendMonth(int m, java.util.function.ToDoubleFunction<String> value) {
        settle();
        month.add(m);
        for (Map.Entry<String, List<? extends Number>> e : seriesByName().entrySet()) {
            List<Number> list = (List<Number>) e.getValue();
            double v = value.applyAsDouble(e.getKey());
            boolean whole = !list.isEmpty() ? list.get(0) instanceof Long : LONG_SERIES.contains(e.getKey());
            list.add(whole ? (Number) Math.round(v) : (Number) v);
        }
        if (m % 12 == 0 && !debtSurveys.isEmpty()) {
            DebtStatistics.Survey last = debtSurveys.get(debtSurveys.size() - 1);
            debtSurveys.add(new DebtStatistics.Survey(m, last.groups()));
        }
        foldOldYears();
    }

    /** The series kept as whole numbers, a List<Long> each: what appendMonth() adds as longs to an empty one. */
    static final java.util.Set<String> LONG_SERIES = java.util.Set.of("jobs", "workforce", "outOfWork", "population",
            "births", "deaths", "arrivals", "departures", "homes", "constructionCapacity");

    /**
     * A whole array in one figure.
     *
     * The education and licence series are per-type arrays, and the graph wants
     * the city's total - one line saying "this many people are studying", not
     * six saying which rung each is on. The screens that care about the split
     * already have it.
     */
    private static double sum(double[] values) {
        if (values == null) return 0;
        double total = 0;
        for (double v : values) total += v;
        return total;
    }

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
    private static double round4(double v) { return Math.round(v * 10000.0) / 10000.0; }

    /**
     * The city's money is rounded in the founding money's cents (REV-CUR1 3): the grid redenominate() leaves the months
     * before a reform on, so one rule holds for both. WHY: the fresh months were rounded to today's cents and the old ones
     * rebased exactly, so a reform by a hundred recorded every month after it to a founding dollar, and the rollover and
     * the fund (Game.monthOfSpending(), surplusOverLastYear()) read those months: even a reform by two moved their
     * inputs. Rates are kept to four founding places for the same reason (rateOnGrid()), and a rate a reform divided past
     * them no longer records as nought. At a unit of one each is the rounding it replaced, to the bit, for any rate from a tenth up.
     */
    private double money2(double v) { return round2(v * unit) / unit; }
    private double money4(double v) { return rateOnGrid(v, unit); }

    /** The fewest significant figures a rate keeps below a tenth, where four places would keep fewer (REV-CUR1 3; EP1b's century file). */
    static final int RATE_DIGITS = 4;

    /**
     * A rate to four places, or below a tenth to RATE_DIGITS significant figures: a positive rate never records as nought, at any size.
     * WHY: four places alone recorded a rate under half a ten-thousandth as 0, and the century file's early euro and yuan, in today's
     * money, are such rates. From a tenth up it is round4, to the bit.
     */
    static double rate4(double v) {
        if (v == 0 || !Double.isFinite(v) || Math.abs(v) >= 0.1) return round4(v);
        return new BigDecimal(v).round(new MathContext(RATE_DIGITS)).doubleValue();
    }

    /** ...a rate in the city's money, on the founding money's grid at a unit (founding money per one): rate4 of its founding figure, back in the unit. */
    static double rateOnGrid(double v, double unit) { return rate4(v * unit) / unit; }
    private double money6(double v) { return round6(v * unit) / unit; }
    private double moneySig(double v) { return roundSig(v * unit) / unit; }

    /**
     * The city's unit its money series are in (Denomination.getUnit(): founding money per one of them), saved with them: set as each
     * month is recorded and moved with every rebase (redenominate()), so a copy cut at an earlier month can be put back in the unit
     * that month was in (inUnit(); REV-CUR1 14, ReplayCity). 0 in a history from before it: not known.
     */
    private double unit;

    /** The unit the money series are in, 0 where a history from before CUR1's review does not say. */
    public double getUnit() { return unit; }

    /**
     * This history's money in another unit (founding money per one), in place: what a month loaded from a recording shows beside the
     * recording's history, rebased by every reform since (ReplayCity). Nothing where this history does not know its own unit.
     */
    public HistorySave inUnit(double target) {
        if (unit > 0 && target > 0 && target != unit) redenominate(unit / target);
        return this;
    }

    /** Share prices are recorded to six significant figures: a consolidated company's price per founding share is far under a ten-thousandth (C5); and, since EP1, so are the wage, the rent and the prices of food, materials, ore and ground, which 1900's thirty-eighth of today's prices left two or three digits at four places. */
    static final int SHARE_PRICE_DIGITS = 6;

    /** A price per founding share to SHARE_PRICE_DIGITS significant figures; 0 stays 0, and a figure that is not a number is kept as 0, as finite() keeps the rest (JSON holds no NaN). */
    static double roundSig(double v) {
        if (v == 0 || !Double.isFinite(v)) return finite(v);
        // CU2: six figures of the value at today's prices, scaled back: the grid is the same real size at every price level, so the bank's volatility (Game.bankVolatility) and the warrants it prices read one history.
        return atTodaysPrices(v) * PriceLevel.FACTOR;
    }

    /** The value at today's prices to SHARE_PRICE_DIGITS significant figures, before roundSig scales it back by FACTOR; a zero (and a negative one) stays itself. */
    static double atTodaysPrices(double d) {
        if (d == 0) return d;
        return new BigDecimal(d / PriceLevel.FACTOR).round(new MathContext(SHARE_PRICE_DIGITS)).doubleValue();
    }

    /** True if d is a figure roundSig could have recorded: its six figures at today's prices, times FACTOR, give these very bits back; a figure that is not finite, or that a reform or a fold moved off the grid, is not. */
    static boolean onTodaysGrid(double d) {
        return Double.isFinite(d) && Double.doubleToLongBits(atTodaysPrices(d) * PriceLevel.FACTOR) == Double.doubleToLongBits(d);
    }
    /** Six places, for a price in thousands that four would round to a dime - and to nothing after a reform (0.7.45: the shelf). */
    private static double round6(double v) { return Math.round(v * 1_000_000.0) / 1_000_000.0; }
    /** A reading the file can hold: JSON has no NaN, so a figure not struck yet is kept as 0 (0.7.45's series). */
    private static double finite(double v) { return Double.isFinite(v) ? v : 0; }

    /**
     * Takes over another history wholesale - the load path.
     *
     * ONE PLACE. The load used to copy eight lists by hand in Game, so every
     * series added had to be remembered in two files, and a series forgotten
     * here would simply vanish on reload while looking perfectly fine in a live
     * game. Reflection is not used: an explicit list that lives next to the
     * fields it copies is checkable by eye, and HistoryCheck saves and reloads a
     * played city and compares every series, so a line missing from here fails
     * out loud.
     */
    public void restoreFrom(HistorySave loaded) {
        if (loaded == null) return;
        settle();

        savePairToken = loaded.savePairToken;
        cityId = loaded.cityId;
        timelineId = loaded.timelineId;
        timelineAncestors = loaded.timelineAncestors == null ? null : new java.util.TreeMap<>(loaded.timelineAncestors);
        untrusted = loaded.untrusted;
        // The unit its money is in (REV-CUR1 14): 0 from a file from before it.
        unit = loaded.unit;
        month = copy(loaded.month);
        // ...and how many months each folded year holds (0.7.55); none in an
        // older file, and never more than the axis has entries.
        foldedMonths = copy(loaded.foldedMonths);
        while (foldedMonths.size() > month.size()) foldedMonths.remove(foldedMonths.size() - 1);

        cash = copy(loaded.cash);
        gdp = copy(loaded.gdp);
        consumption = copy(loaded.consumption);
        investment = copy(loaded.investment);
        government = copy(loaded.government);
        netExports = copy(loaded.netExports);
        fundValue = copy(loaded.fundValue);
        fundPutIn = copy(loaded.fundPutIn);
        fundTakenOut = copy(loaded.fundTakenOut);
        expectedLevel = copy(loaded.expectedLevel);
        indexGroceries = copy(loaded.indexGroceries);
        indexRent = copy(loaded.indexRent);
        indexMeals = copy(loaded.indexMeals);
        indexLuxury = copy(loaded.indexLuxury);
        indexServices = copy(loaded.indexServices);
        indexNewCars = copy(loaded.indexNewCars);
        indexPetrol = copy(loaded.indexPetrol);
        indexLampOil = copy(loaded.indexLampOil);
        indexHomeCoal = copy(loaded.indexHomeCoal);
        weightGroceries = copy(loaded.weightGroceries);
        weightRent = copy(loaded.weightRent);
        weightMeals = copy(loaded.weightMeals);
        weightLuxury = copy(loaded.weightLuxury);
        weightServices = copy(loaded.weightServices);
        weightNewCars = copy(loaded.weightNewCars);
        weightPetrol = copy(loaded.weightPetrol);
        weightLampOil = copy(loaded.weightLampOil);
        weightHomeCoal = copy(loaded.weightHomeCoal);
        basketLinkedAt = copy(loaded.basketLinkedAt);
        shelfPrice = copy(loaded.shelfPrice);
        shelfFloor = copy(loaded.shelfFloor);
        basketsAsked = copy(loaded.basketsAsked);
        basketsHanded = copy(loaded.basketsHanded);
        hunger = copy(loaded.hunger);
        hungerPricedOut = copy(loaded.hungerPricedOut);
        householdsAssisted = copy(loaded.householdsAssisted);
        debtSurveys = loaded.debtSurveys == null ? new ArrayList<>() : new ArrayList<>(loaded.debtSurveys);
        mealMargin = copy(loaded.mealMargin);
        mealTargetMargin = copy(loaded.mealTargetMargin);
        luxuryMargin = copy(loaded.luxuryMargin);
        luxuryTargetMargin = copy(loaded.luxuryTargetMargin);
        debt = copy(loaded.debt);
        interestRate = copy(loaded.interestRate);
        revenue = copy(loaded.revenue);
        surplus = copy(loaded.surplus);
        retiredGain = copy(loaded.retiredGain);
        debtExchange = copy(loaded.debtExchange);
        cityCapital = copy(loaded.cityCapital);

        jobs = copy(loaded.jobs);
        workforce = copy(loaded.workforce);
        outOfWork = copy(loaded.outOfWork);
        population = copy(loaded.population);
        births = copy(loaded.births);
        deaths = copy(loaded.deaths);
        arrivals = copy(loaded.arrivals);
        departures = copy(loaded.departures);
        totalWage = copy(loaded.totalWage);
        minimumWage = copy(loaded.minimumWage);
        unskilledPremium = copy(loaded.unskilledPremium);
        skilledShare = copy(loaded.skilledShare);
        schoolCoverage = copy(loaded.schoolCoverage);
        schoolBill = copy(loaded.schoolBill);

        energyRatio = copy(loaded.energyRatio);
        waterRatio = copy(loaded.waterRatio);
        roadRatio = copy(loaded.roadRatio);
        sickRate = copy(loaded.sickRate);
        outbreak = copy(loaded.outbreak);
        careCoverage = copy(loaded.careCoverage);

        landPrice = copy(loaded.landPrice);
        foodPrice = copy(loaded.foodPrice);
        materialsPrice = copy(loaded.materialsPrice);
        orePrice = copy(loaded.orePrice);

        fxRate = copy(loaded.fxRate);
        fxParity = copy(loaded.fxParity);
        fxFair = copy(loaded.fxFair);
        fxMarket = copy(loaded.fxMarket);
        fxShadow = copy(loaded.fxShadow);
        fxCover = copy(loaded.fxCover);
        reservesUsd = copy(loaded.reservesUsd);
        foreignDebtUsd = copy(loaded.foreignDebtUsd);
        currentAccount = copy(loaded.currentAccount);
        exportsAbroad = copy(loaded.exportsAbroad);
        importsAbroad = copy(loaded.importsAbroad);
        ipCharges = copy(loaded.ipCharges);
        ipAccrued = copy(loaded.ipAccrued);
        publicIpCharges = copy(loaded.publicIpCharges);
        publicIpAccrued = copy(loaded.publicIpAccrued);

        priceIndex = copy(loaded.priceIndex);
        usPrices = copy(loaded.usPrices);
        expectedInflation = copy(loaded.expectedInflation);
        credibility = copy(loaded.credibility);
        businessDebt = copy(loaded.businessDebt);
        businessBonds = copy(loaded.businessBonds);
        bankDeposits = copy(loaded.bankDeposits);
        bankLent = copy(loaded.bankLent);
        bankEquity = copy(loaded.bankEquity);
        bankWriteOffs = copy(loaded.bankWriteOffs);
        bankCapacity = copy(loaded.bankCapacity);
        bankStrain = copy(loaded.bankStrain);
        bankProfit = copy(loaded.bankProfit);
        bankBranches = copy(loaded.bankBranches);
        householdSavings = copy(loaded.householdSavings);
        capitalGainsTax = copy(loaded.capitalGainsTax);
        unclaimedReceipts = copy(loaded.unclaimedReceipts);
        custodyNoncash = copy(loaded.custodyNoncash);
        custodyLoss = copy(loaded.custodyLoss);
        custodyDebtGain = copy(loaded.custodyDebtGain);
        custodyPaperRetired = copy(loaded.custodyPaperRetired);
        custodyBook = copy(loaded.custodyBook);
        custodyPaper = copy(loaded.custodyPaper);
        custodyPaperFinding = copy(loaded.custodyPaperFinding);
        custodyUsd = copy(loaded.custodyUsd);
        custodyCars = copy(loaded.custodyCars);
        custodyLossCarry = copy(loaded.custodyLossCarry);
        custodyCouponDue = copy(loaded.custodyCouponDue);
        dividendTax = copy(loaded.dividendTax);
        capitalTaxConsolidated = copy(loaded.capitalTaxConsolidated);
        capitalTaxWrittenOff = copy(loaded.capitalTaxWrittenOff);
        capitalTaxOutstanding = copy(loaded.capitalTaxOutstanding);
        capitalTaxAssessed = copy(loaded.capitalTaxAssessed);
        policyRate = copy(loaded.policyRate);
        bankPrime = copy(loaded.bankPrime);
        bankDepositRate = copy(loaded.bankDepositRate);
        bankFees = copy(loaded.bankFees);
        bankCapitalRatio = copy(loaded.bankCapitalRatio);
        bankCapitalTarget = copy(loaded.bankCapitalTarget);
        bankAllowance = copy(loaded.bankAllowance);
        bankProvisions = copy(loaded.bankProvisions);
        bankDividends = copy(loaded.bankDividends);
        bankReturnOnEquity = copy(loaded.bankReturnOnEquity);
        bankLeverageRatio = copy(loaded.bankLeverageRatio);
        bankLeverageTarget = copy(loaded.bankLeverageTarget);

        taxWage = copy(loaded.taxWage);
        taxProperty = copy(loaded.taxProperty);
        taxSales = copy(loaded.taxSales);
        taxBusiness = copy(loaded.taxBusiness);
        taxIndustrial = copy(loaded.taxIndustrial);
        contributions = copy(loaded.contributions);
        pensionBill = copy(loaded.pensionBill);
        healthBill = copy(loaded.healthBill);

        rentPrice = copy(loaded.rentPrice);
        homes = copy(loaded.homes);
        households = copy(loaded.households);

        students = copy(loaded.students);
        graduates = copy(loaded.graduates);
        licences = copy(loaded.licences);
        unburied = copy(loaded.unburied);

        outOfWorkOnEi = copy(loaded.outOfWorkOnEi);
        outOfWorkOffEi = copy(loaded.outOfWorkOffEi);
        unhoused = copy(loaded.unhoused);
        orphans = copy(loaded.orphans);
        evicted = copy(loaded.evicted);
        eiPaid = copy(loaded.eiPaid);
        eiPremiums = copy(loaded.eiPremiums);
        healthPremiums = copy(loaded.healthPremiums);
        studentGrants = copy(loaded.studentGrants);
        foodAssistance = copy(loaded.foodAssistance);
        fedByAssistance = copy(loaded.fedByAssistance);
        studentLoansOwed = copy(loaded.studentLoansOwed);
        studentLoanInterest = copy(loaded.studentLoanInterest);
        m0 = copy(loaded.m0);
        m2 = copy(loaded.m2);
        advancesToTreasury = copy(loaded.advancesToTreasury);
        reserves = copy(loaded.reserves);
        remittance = copy(loaded.remittance);
        sickPastTwoMonths = copy(loaded.sickPastTwoMonths);
        diedOfIllness = copy(loaded.diedOfIllness);
        sickRecovery = copy(loaded.sickRecovery);
        householdsByShape = copyMap(loaded.householdsByShape);
        deathsBabies = copy(loaded.deathsBabies);
        deathsChildren = copy(loaded.deathsChildren);
        deathsTeens = copy(loaded.deathsTeens);
        deathsAdults = copy(loaded.deathsAdults);
        deathsSeniors = copy(loaded.deathsSeniors);
        deathsElders  = copy(loaded.deathsElders);
        deathsOrphans = copy(loaded.deathsOrphans);
        deathsUnhoused = copy(loaded.deathsUnhoused);
        crimeRate = copy(loaded.crimeRate);
        policeCoverage = copy(loaded.policeCoverage);
        prisoners = copy(loaded.prisoners);
        owners = copy(loaded.owners);
        caughtNotHeld = copy(loaded.caughtNotHeld);
        stolen = copy(loaded.stolen);
        deathsKilled = copy(loaded.deathsKilled);
        safetyBill = copy(loaded.safetyBill);
        crimeByCause = copyMap(loaded.crimeByCause);

        constructionCapacity = copy(loaded.constructionCapacity);
        landUse = copy(loaded.landUse);

        sharePrice = copyMap(loaded.sharePrice);
        shareValue = copyMap(loaded.shareValue);

        sectorNetIncome = copyMap(loaded.sectorNetIncome);
        sectorWorkers = copyMap(loaded.sectorWorkers);

        worldMoney = copyMap(loaded.worldMoney);
        researchSeries = copyMap(loaded.researchSeries);
        powerSeries = copyMap(loaded.powerSeries);

        // The trade by partner (WN3): each year's table rebuilt, so a table read by Gson (a list it made) is the immutable one the model keeps.
        tradeByPartner = new ArrayList<>();
        if (loaded.tradeByPartner != null) {
            for (PartnerTrade.Table t : loaded.tradeByPartner) if (t != null) tradeByPartner.add(new PartnerTrade.Table(t.year(), t.cells()));
        }
    }

    /** The finished years of the city's trade by partner (WN3), oldest first; empty on a city with no world market or a history from before it. */
    public List<PartnerTrade.Table> getTradeByPartner() { return tradeByPartner == null ? List.of() : List.copyOf(tradeByPartner); }

    /** How many finished years of trade by partner the history holds. */
    public int tradeYears() { return tradeByPartner == null ? 0 : tradeByPartner.size(); }

    boolean hasTradeAtOrAfter(int year) {
        return tradeByPartner != null && tradeByPartner.stream().anyMatch(t -> t != null && t.year() >= year);
    }

    /** Sets the finished years (Game, when a year finishes): a copy of the list; the tables are immutable. */
    public void setTradeByPartner(List<PartnerTrade.Table> years) {
        settle();
        tradeByPartner = years == null ? new ArrayList<>() : new ArrayList<>(years);
    }

    /** A map of series, copied list by list, and never null - see copy(). */
    private static Map<String, List<Double>> copyMap(Map<String, List<Double>> from) {
        Map<String, List<Double>> out = new LinkedHashMap<>();
        if (from == null) return out;
        for (Map.Entry<String, List<Double>> e : from.entrySet()) out.put(e.getKey(), copy(e.getValue()));
        return out;
    }

    /**
     * A copy, and never null.
     *
     * Gson leaves a field alone when the JSON has no key for it, so a history
     * written before a series existed arrives with that field still holding the
     * empty list from the field initialiser. It arrives as null only if the
     * file explicitly says null. Both mean the same thing here - nothing was
     * recorded - and both have to come out as a list the screen can ask the
     * size of.
     */
    private static <T> List<T> copy(List<T> from) {
        return from == null ? new ArrayList<>() : new ArrayList<>(from);
    }

    /**
     * The graph history. Written the same guarded way as the save itself: this
     * file is every month the city has ever lived, so losing it to a half-write
     * costs more than the save does.
     *
     * Streamed and compact since UP1 (2026-10-22): nobody reads 13 MB of
     * numbers by eye, and pretty printing was a third of its cost. Gson and
     * tools.SaveDump read it either way, so a pretty file from an older build
     * still loads.
     */
    public GameFiles.Result saveHistory(GameFiles files, int slot) {
        Gson gson = new Gson();
        return files.write(files.historyFile(slot), out -> {
            try {
                gson.toJson(this, out);
            } catch (com.google.gson.JsonIOException e) {
                // Gson wraps the Writer's IOException; GameFiles reports that one.
                if (e.getCause() instanceof java.io.IOException io) throw io;
                throw e;
            }
        });
    }

    /**
     * A copy of this history for the writer thread (UP1, 2026-10-22): every
     * series copied into new lists, whose entries are immutable numbers, by
     * restoreFrom() - the one place every series is listed, so a series added
     * later is in the snapshot the moment it is in the load.
     */
    public HistorySave snapshot() {
        HistorySave copy = new HistorySave();
        copy.restoreFrom(this);
        return copy;
    }

    /*
     * A SNAPSHOT THAT COPIES LATER (GT1, 2026-11-02). Copying every series (some 500 lists of MONTHLY_KEPT
     * entries, 12 MB at the longest) was about a quarter of what the month that autosaves held the clock,
     * all of it new objects on the clock's thread. The copy only has to be made before the series next
     * change, and the series change in a few places, each of which settle()s first: so the autosave takes a
     * Later, SaveWriter.Job.write() makes the copy on the writer's thread as its first act, and the clock
     * waits for it only when a month is recorded before the writer has got there (a writer held by a check,
     * a city run at 50x on a busy machine) - then it makes the copy itself, as snapshot() always did. The
     * copy is the same either way: the series cannot change in between.
     */

    /** The snapshots taken with snapshotLater() and not yet copied; guarded by this object's monitor. */
    private transient List<Later> owed;

    /** True while {@link #owed} holds a snapshot: read by every mutator without the lock, so a city that is not being saved pays a field read. */
    private transient volatile boolean anyOwed;

    /** A snapshot of this history that is copied by whoever asks for it first (the save writer), or by the next change of the history. */
    public Later snapshotLater() {
        Later later = new Later();
        synchronized (this) {
            if (owed == null) owed = new ArrayList<>();
            owed.add(later);
            anyOwed = true;
        }
        return later;
    }

    /** Makes every copy still owed, before the series change. Called first by each method that changes them. */
    private void settle() {
        if (!anyOwed) return;
        synchronized (this) {
            while (!owed.isEmpty()) owed.get(0).get();
        }
    }

    /** One snapshotLater(): the copy, made once, on the first get(). */
    public final class Later {

        private HistorySave copy;

        private Later() { }

        /** The snapshot: this history as it stood when it was asked for, copied now if nobody has yet. */
        public HistorySave get() {
            synchronized (HistorySave.this) {
                if (copy == null) {
                    HistorySave made = new HistorySave();
                    made.restoreFrom(HistorySave.this);
                    copy = made;
                    owed.remove(this);
                    anyOwed = !owed.isEmpty();
                }
                return copy;
            }
        }
    }

    /**
     * A copy of this history as it stood at {@code lastMonth} (TR1, 2026-10-31): only the axis entries whose month is at most it,
     * and what every series held for them. WHY: a replay shows the month on screen from a recording's one history, written at
     * the autosave's pace and so ahead of the month shown, and every chart draws "up to the month on screen". A series shorter
     * than the axis lines up with its END (see WHAT A SHORT SERIES MEANS), so the same number of entries comes off the tail of
     * each - the whole series when it is shorter than that. A folded year sits on the axis at its last month and is kept or
     * dropped whole. The finished years of trade by partner are those that ended by lastMonth: a year finishes at the first month
     * of the next (PartnerTrade). A cut at or after the last month is a whole snapshot().
     */
    public HistorySave cutAt(int lastMonth) {
        HistorySave copy = snapshot();
        int axis = copy.month.size();
        int keep = axis;
        while (keep > 0 && copy.month.get(keep - 1) > lastMonth) keep--;
        int dropped = axis - keep;
        if (dropped > 0) {
            copy.month.subList(keep, axis).clear();
            while (copy.foldedMonths.size() > keep) copy.foldedMonths.remove(copy.foldedMonths.size() - 1);
            // seriesByName() hands back the live lists (slim() and foldYear() rely on it), each once; the identity set keeps a list that two names reach from being cut twice.
            java.util.Set<List<?>> cut = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
            for (List<? extends Number> list : copy.seriesByName().values()) {
                if (list == null || !cut.add(list)) continue;
                int drop = Math.min(dropped, list.size());
                if (drop > 0) list.subList(list.size() - drop, list.size()).clear();
            }
            // A company's, a sector's or a world money's series begins at its first point (computeIfAbsent), so one that
            // began after lastMonth had no name then, and the cut leaves it none. LD2: ReplayCheck's cut at m0+12 kept,
            // as two empty series, the share price and value of a company first listed at m0+13, which the city then had not.
            dropEmpty(copy.sharePrice);
            dropEmpty(copy.shareValue);
            dropEmpty(copy.sectorNetIncome);
            dropEmpty(copy.sectorWorkers);
            dropEmpty(copy.worldMoney);
            dropEmpty(copy.researchSeries);
            dropEmpty(copy.powerSeries);
        }
        if (copy.tradeByPartner != null) {
            int thisYear = CityCalendar.yearOf(lastMonth);
            copy.tradeByPartner.removeIf(t -> t.year() >= thisYear);
        }
        if (copy.debtSurveys != null) copy.debtSurveys.removeIf(s -> s.month() > lastMonth);
        return copy;
    }

    /** The series of a keyed map that a cut left with no point, gone with their names (cutAt()). */
    private static void dropEmpty(Map<String, List<Double>> series) {
        if (series != null) series.values().removeIf(s -> s == null || s.isEmpty());
    }

    /* ==================================================================
       READING
       ================================================================== */

    /**
     * How many entries the axis has - a month each, and since 0.7.55 a year
     * each for the oldest yearlyPoints() of a history past MONTHLY_KEPT.
     * Every series is measured against it; monthsLived() is the months.
     */
    public int months() { return month.size(); }

    /** The axis: each entry's month, and a folded year's last month (0.7.55). */
    public List<Integer> getMonth() { return month; }

    String getSavePairToken() { return savePairToken; }
    String getCityId() { return cityId; }
    String getTimelineId() { return timelineId; }
    Map<String, Integer> getTimelineAncestors() { return timelineAncestors == null ? Map.of() : timelineAncestors; }
    void setTimeline(String id, Map<String, Integer> ancestors) {
        settle();
        timelineId = id;
        timelineAncestors = ancestors == null || ancestors.isEmpty() ? null : new java.util.TreeMap<>(ancestors);
    }

    void setCityId(String id) {
        settle();
        cityId = id;
    }

    /** Metadata changes settle older lazy snapshots before touching their source. */
    void setSavePairToken(String token) {
        settle();
        savePairToken = token;
    }

    /** Only a newly accepted load may restore trust; a later city month or successful city write proves nothing. */
    void trustLoadedPair(boolean trusted) {
        settle();
        untrusted = !trusted;
    }

    boolean isUntrusted() { return untrusted; }

    /** Folded years still occupy strictly increasing positions on the same axis. */
    boolean orderedAxis() {
        if (month == null || yearlyPoints() > month.size()) return false;
        long previous = Long.MIN_VALUE;
        for (int i = 0; i < month.size(); i++) {
            Integer entry = month.get(i);
            Integer width = i < yearlyPoints() ? foldedMonths.get(i) : 1;
            if (entry == null || width == null || width < 1 || width > 12
                    || (long) entry - width + 1 <= previous) return false;
            previous = entry;
        }
        return true;
    }

    boolean endsAt(int cityMonth) {
        return orderedAxis() && (month.isEmpty() ? cityMonth == Game.FOUNDING_MONTH
                : month.get(month.size() - 1) == cityMonth);
    }

    /** A refused history write remains a partial result even when the city itself lands. */
    String writeProblem(int cityMonth) {
        if (untrusted) return "The loaded history could not be confirmed as this city's history; its existing entries were left unchanged.";
        if (!orderedAxis()) return "The history's recorded months are not in increasing order.";
        if (month.isEmpty() && cityMonth != Game.FOUNDING_MONTH)
            return "The history has no recorded months for the saved city's month " + cityMonth + ".";
        return null;
    }

    /** How many of the axis's entries, from the first, are folded years (0.7.55); 0 in a history of MONTHLY_KEPT months or fewer. */
    public int yearlyPoints() { return foldedMonths == null ? 0 : foldedMonths.size(); }

    /** The months axis entry i holds: 1 for a month, and a folded year's months (0.7.55). */
    public int monthsIn(int i) {
        return i >= 0 && i < yearlyPoints() ? foldedMonths.get(i) : 1;
    }

    /** The first month axis entry i holds: its own month for a month, a folded year's first (0.7.55). */
    public int firstMonthOf(int i) {
        return month.get(i) - monthsIn(i) + 1;
    }

    /** How many months the city has lived: every entry's months together (0.7.55) - months() until a year folds. */
    public int monthsLived() {
        int n = month.size() - yearlyPoints();
        for (int i = 0; i < yearlyPoints(); i++) n += foldedMonths.get(i);
        return n;
    }

    /**
     * The entry `months` months before entry i (0.7.55): the month that far
     * back, or the folded year that holds it - so "a year before" a folded
     * year is the year before it, and before a month in the first year after
     * the fold, the folded year that month falls in. -1 when the history
     * does not reach that far. For a history that has never folded, exactly
     * i - months.
     */
    public int back(int i, int months) {
        if (i < 0 || i >= month.size() || months < 0) return -1;
        int want = month.get(i) - months;
        for (int j = i; j >= 0; j--) {
            if (firstMonthOf(j) <= want && want <= month.get(j)) return j;
            if (month.get(j) < want) return -1;
        }
        return -1;
    }

    /**
     * A series as doubles, padded at the FRONT to the full month axis.
     *
     * The padding is the whole point. A series shorter than the axis was not
     * being recorded yet, which puts its data at the END of the city's life -
     * so it is pushed right and the months before it are NaN. NaN rather than
     * zero, because zero is a value: a sick rate of 0% is a healthy city and
     * "we were not counting" is not the same claim.
     *
     * A series LONGER than the axis cannot be padded into anything meaningful
     * and is returned trimmed to the last months(), which is the only reading
     * of it that is not a guess. HistoryCheck asserts this never happens.
     *
     * A MONTH AT A TIME (0.7.55): a folded year's FLOW comes back as its
     * monthly average - the year's sum over monthsIn() - so every reader
     * that takes an entry for a month (a chart's line, a per-head figure, a
     * rolling year weighted by monthsIn()) reads one unit across the fold.
     * A level and a rate come back as stored. raw() is the stored figures.
     */
    public double[] aligned(String name) {
        double[] out = raw(name);
        int years = Math.min(yearlyPoints(), out.length);
        if (years > 0 && YearBook.kindOf(name) == YearBook.Kind.FLOW) {
            for (int i = 0; i < years; i++) out[i] /= monthsIn(i);
        }
        return out;
    }

    /**
     * The last {@code n} entries of aligned(name), and no more of it (UP2): the same figures
     * as aligned(name)'s tail, value for value - the front padding as NaN, a folded year's flow
     * as its monthly average where the tail reaches the fold - read without making the whole
     * axis. n is cut to months(), so the result is min(n, months()) entries long.
     *
     * WHY. The header redraws every few frames and reads the last ten years of five series; at
     * month 4,000 aligned() rebuilt four thousand entries of each to hand five of them over.
     * Linear in the months played, and paid again at every redraw.
     */
    public double[] alignedTail(String name, int n) {
        int axis = month.size();
        int length = Math.max(0, Math.min(n, axis));
        int first = axis - length;
        double[] out = new double[length];
        List<? extends Number> raw = seriesByName().get(name);
        if (raw == null) {
            java.util.Arrays.fill(out, Double.NaN);
            return out;
        }
        int offset = axis - raw.size();
        for (int k = 0; k < length; k++) {
            int j = first + k - offset;
            out[k] = (j >= 0 && j < raw.size()) ? raw.get(j).doubleValue() : Double.NaN;
        }
        int years = yearlyPoints();
        if (first < years && YearBook.kindOf(name) == YearBook.Kind.FLOW) {
            for (int i = first; i < Math.min(years, axis); i++) out[i - first] /= monthsIn(i);
        }
        return out;
    }

    /**
     * Exactly {@code count} calendar months ending at {@code throughMonth}, oldest first.
     * Missing dates and unrecorded values stay NaN. A folded FLOW supplies its existing
     * monthly average only to the dates its interval represents; levels and rates stay as stored.
     */
    public double[] monthlyWindow(String name, int throughMonth, int count) {
        double[] out = new double[Math.max(0, count)];
        java.util.Arrays.fill(out, Double.NaN);
        List<? extends Number> values = seriesByName().get(name);
        if (count <= 0 || values == null) return out;
        int offset = month.size() - values.size(), start = throughMonth - count + 1;
        boolean flow = YearBook.kindOf(name) == YearBook.Kind.FLOW;
        for (int i = firstInWindow(throughMonth, count); i < month.size() && firstMonthOf(i) <= throughMonth; i++) {
            int j = i - offset;
            if (j < 0 || j >= values.size()) continue;
            double value = values.get(j).doubleValue();
            if (flow) value /= monthsIn(i);
            int from = Math.max(start, firstMonthOf(i)), in = monthsInWindow(i, throughMonth, count);
            java.util.Arrays.fill(out, from - start, from - start + in, value);
        }
        return out;
    }

    /** First interval that could overlap the calendar window; no whole-history scan for a recent window. */
    int firstInWindow(int throughMonth, int count) {
        if (count <= 0) return month.size();
        int start = throughMonth - count + 1, lo = 0, hi = month.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (month.get(mid) < start) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    /** The represented dates of one entry inside a calendar window, including a clipped folded interval. */
    int monthsInWindow(int i, int throughMonth, int count) {
        return count <= 0 ? 0 : Math.max(0, Math.min(month.get(i), throughMonth)
                - Math.max(firstMonthOf(i), throughMonth - count + 1) + 1);
    }

    /** A series as it is stored, padded at the front as aligned() is: a folded year's flow is the year's sum (0.7.55). */
    public double[] raw(String name) {
        List<? extends Number> raw = seriesByName().get(name);
        double[] out = new double[month.size()];
        if (raw == null) {
            java.util.Arrays.fill(out, Double.NaN);
            return out;
        }
        int offset = month.size() - raw.size();
        for (int i = 0; i < out.length; i++) {
            int j = i - offset;
            out[i] = (j >= 0 && j < raw.size()) ? raw.get(j).doubleValue() : Double.NaN;
        }
        return out;
    }

    /* ------------------- a series' record, counted (0.7.9) -------------------
     *
     * What the Bank tab's history page states under its charts - the months
     * the bank's capital stood under its target and under the minimum, and
     * its worst year of provisions - asked of the record rather than worked
     * out on the screen. Months a series was not recorded in count for
     * nothing, for aligned()'s reason.
     * --------------------------------------------------------------------- */

    /**
     * Months in which both series were recorded and the first stood under the second: the bank's months under its capital target (bankCapitalRatio against bankCapitalTarget).
     * A folded year counts its months when its figures stood under (0.7.55).
     */
    public int monthsUnder(String series, String line) {
        double[] a = aligned(series), b = aligned(line);
        int n = 0;
        for (int i = 0; i < a.length; i++) {
            if (!Double.isNaN(a[i]) && !Double.isNaN(b[i]) && a[i] < b[i]) n += monthsIn(i);
        }
        return n;
    }

    /** ...and under a fixed level: its months under the city's minimum. */
    public int monthsUnder(String series, double level) {
        double[] a = aligned(series);
        int n = 0;
        for (int i = 0; i < a.length; i++) if (!Double.isNaN(a[i]) && a[i] < level) n += monthsIn(i);
        return n;
    }

    /** Months a series was recorded in - a folded year's months each (0.7.55). */
    public int monthsRecorded(String series) {
        double[] a = aligned(series);
        int n = 0;
        for (int i = 0; i < a.length; i++) if (!Double.isNaN(a[i])) n += monthsIn(i);
        return n;
    }

    /** A flow added up over the months it was recorded: the stored figures, so a folded year adds its sum (0.7.55). */
    public double total(String series) {
        double sum = 0;
        for (double v : raw(series)) if (!Double.isNaN(v)) sum += v;
        return sum;
    }

    /**
     * How far a series has moved over the last `months` months, as a share of
     * where it stood then: the last recorded value over the one `months`
     * entries before it, less one (0.7.35: the Trade tab's rate this month and
     * over a year). NaN when either was not recorded or the old one is not
     * above nothing.
     */
    public double changeOver(String series, int months) {
        double[] a = aligned(series);
        int last = a.length - 1, then = back(last, months);
        if (months <= 0 || then < 0) return Double.NaN;
        if (Double.isNaN(a[last]) || Double.isNaN(a[then]) || !(a[then] > 0)) return Double.NaN;
        return a[last] / a[then] - 1;
    }

    /**
     * A flow added up over the last `months` months only, those recorded among them (0.7.35: the Trade tab's year of exports and imports).
     * A folded year inside the window adds its sum; one the window cuts, the
     * months of it inside, at its monthly average (0.7.55).
     */
    public double recentTotal(String series, int months) {
        return recentTotal(series, months, month.isEmpty() ? 0 : month.get(month.size() - 1));
    }

    /** The same available-flow sum, anchored to a caller's actual calendar month rather than the graph's endpoint. */
    public double recentTotal(String series, int months, int throughMonth) {
        List<? extends Number> values = seriesByName().get(series);
        if (values == null || months <= 0) return 0;
        int offset = month.size() - values.size();
        boolean flow = YearBook.kindOf(series) == YearBook.Kind.FLOW;
        double sum = 0;
        for (int i = firstInWindow(throughMonth, months); i < month.size() && firstMonthOf(i) <= throughMonth; i++) {
            int j = i - offset;
            if (j < 0 || j >= values.size()) continue;
            double value = values.get(j).doubleValue();
            if (Double.isNaN(value)) continue;
            if (flow) value /= monthsIn(i);
            int in = monthsInWindow(i, throughMonth, months);
            sum += in == 1 ? value : value * in;
        }
        return sum;
    }

    /**
     * A flow's worst year: the largest sum of any twelve months in a row since
     * it was first recorded - over fewer than twelve, what there is. Nothing
     * with nothing recorded.
     */
    public double worstYear(String series) {
        double[] a = raw(series);
        int from = yearlyPoints();
        // A folded year is a year already (0.7.55): the worst of them, then
        // the worst twelve months in a row among the months.
        if (from == 0) return worstYear(a, 0);
        double[] tail = java.util.Arrays.copyOfRange(a, Math.min(from, a.length), a.length);
        boolean years = false, months = false;
        double folded = -Double.MAX_VALUE;
        for (int i = 0; i < Math.min(from, a.length); i++) {
            if (!Double.isNaN(a[i])) { folded = Math.max(folded, a[i]); years = true; }
        }
        for (double v : tail) if (!Double.isNaN(v)) { months = true; break; }
        if (!years) return worstYear(tail, from);
        return months ? Math.max(folded, worstYear(tail, from)) : folded;
    }

    /** worstYear()'s twelve months in a row, over a run of months. */
    private double worstYear(double[] a, int base) {
        int from = 0;
        while (from < a.length && Double.isNaN(a[from])) from++;
        if (from >= a.length) return 0;
        int left = from, window = YearBook.MONTHS_A_YEAR;
        double sum = 0, worst = -Double.MAX_VALUE;
        for (int i = from; i < a.length; i++) {
            sum += Double.isNaN(a[i]) ? 0 : a[i];
            while (month.get(base + left) < month.get(base + i) - window + 1) {
                sum -= Double.isNaN(a[left]) ? 0 : a[left];
                left++;
            }
            if (month.get(base + i) - month.get(base + from) + 1 >= window || i == a.length - 1)
                worst = Math.max(worst, sum);
        }
        return worst;
    }

    /**
     * A monthly series summed from its first recorded month, for the running
     * totals of the dead. The months before a series was recorded stay NaN -
     * not zero, for aligned()'s reason - and a NaN gap after it began carries
     * the total forward rather than breaking the line.
     */
    public static double[] runningTotal(double[] monthly) {
        double[] out = new double[monthly.length];
        double sum = 0;
        boolean started = false;
        for (int i = 0; i < monthly.length; i++) {
            if (Double.isNaN(monthly[i])) {
                out[i] = started ? sum : Double.NaN;
                continue;
            }
            started = true;
            sum += monthly[i];
            out[i] = sum;
        }
        return out;
    }

    /**
     * ...and a series of this history summed from its first recorded entry
     * (0.7.55): off the stored figures, so a folded year adds its sum - what
     * City History's running totals read.
     */
    public double[] runningTotal(String series) {
        return runningTotal(raw(series));
    }

    /** Every stored series, by the name the screen asks for. */
    public Map<String, List<? extends Number>> seriesByName() {
        Map<String, List<? extends Number>> map = new LinkedHashMap<>();
        map.put("cash", cash);
        map.put("gdp", gdp);
        map.put("consumption", consumption);
        map.put("investment", investment);
        map.put("government", government);
        map.put("netExports", netExports);
        map.put("fundValue", fundValue);
        map.put("fundPutIn", fundPutIn);
        map.put("fundTakenOut", fundTakenOut);
        map.put("debt", debt);
        map.put("interestRate", interestRate);
        map.put("revenue", revenue);
        map.put("surplus", surplus);
        map.put("retiredGain", retiredGain);
        map.put("debtExchange", debtExchange);
        map.put("cityCapital", cityCapital);
        map.put("jobs", jobs);
        map.put("workforce", workforce);
        map.put("outOfWork", outOfWork);
        map.put("population", population);
        map.put("births", births);
        map.put("deaths", deaths);
        map.put("arrivals", arrivals);
        map.put("departures", departures);
        map.put("totalWage", totalWage);
        map.put("minimumWage", minimumWage);
        map.put("unskilledPremium", unskilledPremium);
        map.put("skilledShare", skilledShare);
        map.put("schoolCoverage", schoolCoverage);
        map.put("schoolBill", schoolBill);
        map.put("energyRatio", energyRatio);
        map.put("waterRatio", waterRatio);
        map.put("roadRatio", roadRatio);
        map.put("sickRate", sickRate);
        map.put("careCoverage", careCoverage);
        map.put("outbreak", outbreak);
        map.put("landPrice", landPrice);
        map.put("foodPrice", foodPrice);
        map.put("materialsPrice", materialsPrice);
        map.put("orePrice", orePrice);

        map.put("fxRate", fxRate);
        map.put("fxParity", fxParity);
        map.put("fxFair", fxFair);
        map.put("fxMarket", fxMarket);
        map.put("fxShadow", fxShadow);
        map.put("fxCover", fxCover);
        map.put("reservesUsd", reservesUsd);
        map.put("foreignDebtUsd", foreignDebtUsd);
        map.put("currentAccount", currentAccount);
        map.put("exportsAbroad", exportsAbroad);
        map.put("importsAbroad", importsAbroad);
        map.put("ipCharges", ipCharges);
        map.put("ipAccrued", ipAccrued);
        map.put("publicIpCharges", publicIpCharges);
        map.put("publicIpAccrued", publicIpAccrued);

        map.put("priceIndex", priceIndex);
        map.put("usPrices", usPrices);
        map.put("expectedInflation", expectedInflation);
        map.put("credibility", credibility);
        // The new price model, read (0.7.45).
        map.put("expectedLevel", expectedLevel);
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) map.put(indexKey(k), indexLists().get(k));
        for (int k = 0; k < PriceIndex.COMPONENTS; k++) map.put(weightKey(k), weightLists().get(k));
        map.put("basketLinkedAt", basketLinkedAt);
        map.put("shelfPrice", shelfPrice);
        map.put("shelfFloor", shelfFloor);
        map.put("basketsAsked", basketsAsked);
        map.put("basketsHanded", basketsHanded);
        map.put("hunger", hunger);
        map.put("hungerPricedOut", hungerPricedOut);
        map.put("householdsAssisted", householdsAssisted);
        map.put("mealMargin", mealMargin);
        map.put("mealTargetMargin", mealTargetMargin);
        map.put("luxuryMargin", luxuryMargin);
        map.put("luxuryTargetMargin", luxuryTargetMargin);
        map.put("businessDebt", businessDebt);
        map.put("businessBonds", businessBonds);
        map.put("bankDeposits", bankDeposits);
        map.put("bankLent", bankLent);
        map.put("bankEquity", bankEquity);
        map.put("bankWriteOffs", bankWriteOffs);
        map.put("bankCapacity", bankCapacity);
        map.put("bankStrain", bankStrain);
        map.put("bankProfit", bankProfit);
        map.put("bankBranches", bankBranches);
        map.put("householdSavings", householdSavings);
        map.put("capitalGainsTax", capitalGainsTax);
        map.put("unclaimedReceipts", unclaimedReceipts);
        map.put("custodyNoncash", custodyNoncash);
        map.put("custodyLoss", custodyLoss);
        map.put("custodyDebtGain", custodyDebtGain);
        map.put("custodyPaperRetired", custodyPaperRetired);
        map.put("custodyBook", custodyBook);
        map.put("custodyPaper", custodyPaper);
        map.put("custodyPaperFinding", custodyPaperFinding);
        map.put("custodyUsd", custodyUsd);
        map.put("custodyCars", custodyCars);
        map.put("custodyLossCarry", custodyLossCarry);
        map.put("custodyCouponDue", custodyCouponDue);
        map.put("dividendTax", dividendTax);
        map.put("capitalTaxConsolidated", capitalTaxConsolidated);
        map.put("capitalTaxWrittenOff", capitalTaxWrittenOff);
        map.put("capitalTaxOutstanding", capitalTaxOutstanding);
        map.put("capitalTaxAssessed", capitalTaxAssessed);
        map.put("policyRate", policyRate);
        map.put("bankPrime", bankPrime);
        map.put("bankDepositRate", bankDepositRate);
        map.put("bankFees", bankFees);
        map.put("bankCapitalRatio", bankCapitalRatio);
        map.put("bankCapitalTarget", bankCapitalTarget);
        map.put("bankAllowance", bankAllowance);
        map.put("bankProvisions", bankProvisions);
        map.put("bankDividends", bankDividends);
        map.put("bankReturnOnEquity", bankReturnOnEquity);
        map.put("bankLeverageRatio", bankLeverageRatio);
        map.put("bankLeverageTarget", bankLeverageTarget);

        map.put("taxWage", taxWage);
        map.put("taxProperty", taxProperty);
        map.put("taxSales", taxSales);
        map.put("taxBusiness", taxBusiness);
        map.put("taxIndustrial", taxIndustrial);
        map.put("contributions", contributions);
        map.put("pensionBill", pensionBill);
        map.put("healthBill", healthBill);

        map.put("rentPrice", rentPrice);
        map.put("homes", homes);
        map.put("households", households);

        map.put("students", students);
        map.put("graduates", graduates);
        map.put("licences", licences);
        map.put("unburied", unburied);

        map.put("outOfWorkOnEi", outOfWorkOnEi);
        map.put("outOfWorkOffEi", outOfWorkOffEi);
        map.put("unhoused", unhoused);
        map.put("orphans", orphans);
        map.put("evicted", evicted);
        map.put("eiPaid", eiPaid);
        map.put("eiPremiums", eiPremiums);
        map.put("healthPremiums", healthPremiums);
        map.put("studentGrants", studentGrants);
        map.put("foodAssistance", foodAssistance);
        map.put("fedByAssistance", fedByAssistance);
        map.put("studentLoansOwed", studentLoansOwed);
        map.put("studentLoanInterest", studentLoanInterest);
        map.put("m0", m0);
        map.put("m2", m2);
        map.put("advancesToTreasury", advancesToTreasury);
        map.put("reserves", reserves);
        map.put("remittance", remittance);
        map.put("sickPastTwoMonths", sickPastTwoMonths);
        map.put("diedOfIllness", diedOfIllness);
        map.put("sickRecovery", sickRecovery);
        map.put("deathsBabies", deathsBabies);
        map.put("deathsChildren", deathsChildren);
        map.put("deathsTeens", deathsTeens);
        map.put("deathsAdults", deathsAdults);
        map.put("deathsSeniors", deathsSeniors);
        map.put("deathsElders", deathsElders);
        map.put("deathsOrphans", deathsOrphans);
        map.put("deathsUnhoused", deathsUnhoused);
        map.put("crimeRate", crimeRate);
        map.put("policeCoverage", policeCoverage);
        map.put("prisoners", prisoners);
        map.put("owners", owners);
        map.put("caughtNotHeld", caughtNotHeld);
        map.put("stolen", stolen);
        map.put("deathsKilled", deathsKilled);
        map.put("safetyBill", safetyBill);
        if (crimeByCause != null) {
            for (Map.Entry<String, List<Double>> e : crimeByCause.entrySet()) {
                map.put("crime:" + e.getKey(), e.getValue());
            }
        }
        if (householdsByShape != null) {
            for (Map.Entry<String, List<Double>> e : householdsByShape.entrySet()) {
                map.put("households:" + e.getKey(), e.getValue());
            }
        }

        map.put("constructionCapacity", constructionCapacity);
        map.put("landUse", landUse);

        // Every company that has ever been listed, by the register's name.
        if (sharePrice != null) {
            for (Map.Entry<String, List<Double>> e : sharePrice.entrySet()) map.put(priceKey(e.getKey()), e.getValue());
        }
        if (shareValue != null) {
            for (Map.Entry<String, List<Double>> e : shareValue.entrySet()) map.put(valueKey(e.getKey()), e.getValue());
        }
        // ...and every sector, by its name (0.7.4).
        if (sectorNetIncome != null) {
            for (Map.Entry<String, List<Double>> e : sectorNetIncome.entrySet()) map.put(netIncomeKey(e.getKey()), e.getValue());
        }
        if (sectorWorkers != null) {
            for (Map.Entry<String, List<Double>> e : sectorWorkers.entrySet()) map.put(workersKey(e.getKey()), e.getValue());
        }
        // ...and the world's moneys, where the city has had them (WN4).
        if (worldMoney != null) map.putAll(worldMoney);
        // ...and the research's, where the city is founded the 1900 way (R5).
        if (researchSeries != null) map.putAll(researchSeries);
        if (powerSeries != null) map.putAll(powerSeries);
        return map;
    }

    /* The originals, still here because other code and the harnesses read them. */
    public List<Double> getCash()          { return cash; }
    public List<Double> getGdp()           { return gdp; }
    public List<Double> getDebt()          { return debt; }
    public List<Double> getInterestRate()  { return interestRate; }
    public List<Long> getJobs()        { return jobs; }
    public List<Long> getWorkforce()   { return workforce; }
    public List<Long> getOutOfWork()   { return outOfWork; }
    public List<Long> getPopulation()  { return population; }

    /**
     * Redraws the city's whole history in the new unit.
     *
     * WITHOUT THIS THE GRAPHS GET A CLIFF. A reform is a change of units, not
     * an event in the economy, so a chart of three centuries of GDP must not
     * have a hundredfold step in it on the month the player pressed the button.
     * Every real country's long-run price series is spliced exactly this way.
     *
     * Rates and ratios are left alone - an interest rate, a fill ratio and a
     * sick rate are the same numbers in any currency - and so are headcounts.
     */
    public void redenominate(double scale) {
        settle();
        if (unit > 0) unit /= scale;
        scaleAll(scale, cash, gdp, debt, revenue, surplus, retiredGain, debtExchange, cityCapital,
                totalWage, minimumWage, schoolBill,
                foodPrice, materialsPrice, orePrice);
        // NOT landPrice, since 0.7.6: it is the world's dollar price of ground,
        // which no reform reaches (LandMarket.redenominate()). The months an
        // older save recorded in local money stay as recorded, in the unit
        // they were recorded in - the year book's note says so.
        // GDP's four parts (0.7.6), money like the sum they make.
        scaleAll(scale, consumption, investment, government, netExports);
        // The city's fund (0.7.39): its worth and what went in and out, money.
        scaleAll(scale, fundValue, fundPutIn, fundTakenOut);
        // The shelf and its floor (0.7.45), money; the levels, weights, margins, shares and counts beside them are not.
        scaleAll(scale, shelfPrice, shelfFloor);

        /*
         * The same reform, applied to everything added since - and the list of
         * what is NOT here is the interesting half.
         *
         * reservesUsd and foreignDebtUsd are owed and held in somebody else's
         * money, which a domestic reform cannot reach. priceIndex is a ratio of
         * two baskets and a reform divides both; fxMarket (XR1) is a ratio of
         * the rate to its fair level, which a reform divides both of, and
         * fxFair is a rate and scales like fxRate; so is fxShadow (XR2), and
         * fxCover is months of imports, a ratio. policyRate, bankPrime and
         * bankDepositRate are rates (bankPremium was, until 0.7.7), and so
         * are the bank's capital ratio, its target and its return on equity
         * (0.7.8), and its leverage ratio and that target (0.7.46); its
         * allowance, provisions and dividends are money. homes,
         * households, students, graduates, licences, unburied,
         * constructionCapacity and fedByAssistance (baskets, 0.7.43) are counts
         * of things, and landUse is a share -
         * none of them is money at all.
         */
        scaleAll(scale, fxRate, fxParity, fxFair, fxShadow, currentAccount, exportsAbroad, importsAbroad, ipCharges, ipAccrued, publicIpCharges, publicIpAccrued,
                businessDebt, businessBonds, bankDeposits, bankLent, bankEquity, bankWriteOffs,
                bankCapacity, bankProfit,
                householdSavings, unclaimedReceipts, custodyNoncash, custodyLoss, custodyDebtGain, custodyPaperRetired, custodyBook, custodyPaper, custodyPaperFinding, custodyLossCarry, custodyCouponDue, capitalGainsTax, dividendTax, capitalTaxAssessed, capitalTaxOutstanding, capitalTaxWrittenOff, capitalTaxConsolidated, bankFees,
                bankAllowance, bankProvisions, bankDividends,
                taxWage, taxProperty, taxSales, taxBusiness, taxIndustrial,
                contributions, pensionBill, healthBill,
                rentPrice,
                eiPaid, eiPremiums, studentGrants, studentLoansOwed, foodAssistance,
                stolen, safetyBill, healthPremiums, studentLoanInterest,
                m0, m2, advancesToTreasury, reserves, remittance);

        // A share's price is money; how many shares there are is not.
        if (sharePrice != null) for (List<Double> s : sharePrice.values()) scaleAll(scale, s);
        if (shareValue != null) for (List<Double> s : shareValue.values()) scaleAll(scale, s);
        // A sector's net income is money; its workers are people (0.7.4).
        if (sectorNetIncome != null) for (List<Double> s : sectorNetIncome.values()) scaleAll(scale, s);
        // The research's spend (R5) is money; its researchers and the share of the equipment fitted are not.
        if (researchSeries != null && researchSeries.get(RESEARCH_SPEND) != null) scaleAll(scale, researchSeries.get(RESEARCH_SPEND));
        if (powerSeries != null) for (Map.Entry<String, List<Double>> e : powerSeries.entrySet()) {
            if (e.getKey().startsWith("powerMoney:") || e.getKey().startsWith("powerPrice:")) scaleAll(scale, e.getValue());
        }
        // The trade by partner's finished years (DZ1): each cell's value out and in is money; the tables are immutable, so the list takes the scaled ones.
        if (tradeByPartner != null) tradeByPartner.replaceAll(t -> t.scaled(scale));
        if (debtSurveys != null) debtSurveys.replaceAll(s -> s.scaled(scale));
    }

    @SafeVarargs
    private static void scaleAll(double scale, List<Double>... series) {
        for (List<Double> s : series) {
            if (s == null) continue;
            for (int i = 0; i < s.size(); i++) {
                Double v = s.get(i);
                if (v != null) s.set(i, v * scale);
            }
        }
    }

    /**
     * A history with this one's axis and only the named series (LB3): every other series empty, so it reads as not
     * recorded, a name this history has no series of ignored. The Rankings board keeps a saved city's history this way
     * (SavedCities): the file can be 26 MB, and the measures read a few dozen of its series.
     */
    @SuppressWarnings("unchecked")
    public HistorySave slim(java.util.Set<String> keep) {
        HistorySave out = new HistorySave();
        out.savePairToken = savePairToken;
        out.cityId = cityId;
        out.timelineId = timelineId;
        out.timelineAncestors = timelineAncestors == null ? null : new java.util.TreeMap<>(timelineAncestors);
        out.untrusted = untrusted;
        out.month = copy(month);
        out.foldedMonths = copy(foldedMonths);
        out.trimFoldedMonths();
        Map<String, List<? extends Number>> from = seriesByName(), into = out.seriesByName();
        for (String name : keep) {
            List<? extends Number> source = from.get(name), target = into.get(name);
            if (source != null && target != null) ((List<Number>) target).addAll(source);
        }
        return out;
    }

    /** foldedMonths cut to the axis's length: a history can never hold more folded years than it has months (slim and readKept). */
    private void trimFoldedMonths() {
        while (foldedMonths.size() > month.size()) foldedMonths.remove(foldedMonths.size() - 1);
    }

    /**
     * What slim(keep) gives on the history in `in`, without the whole parse (LB4): every series but the kept ones is skipped as the JSON is read
     * (Gson skips the key of a field the exclusion strategy drops, building nothing for it) and the kept ones are read into primitive arrays
     * (PackedDoubles, PackedLongs), not boxed lists. The result equals slim(keep) of the whole parse, series by series and field for field: month and
     * foldedMonths read as they are and are trimmed alike, a name this history has no series of is ignored, and every series not kept is empty. Null for
     * an empty document, as Gson.fromJson gives.
     */
    static HistorySave readKept(Reader in, Set<String> keep) {
        Set<String> fields = keptFields(keep);
        Gson gson = new GsonBuilder()
                .setExclusionStrategies(new ExclusionStrategy() {
                    @Override
                    public boolean shouldSkipField(FieldAttributes f) {
                        return f.getDeclaringClass() == HistorySave.class && !fields.contains(f.getName());
                    }

                    @Override
                    public boolean shouldSkipClass(Class<?> clazz) {
                        return false;
                    }
                })
                .registerTypeAdapter(new TypeToken<List<Double>>() { }.getType(), new PackedDoublesAdapter())
                .registerTypeAdapter(new TypeToken<List<Long>>() { }.getType(), new PackedLongsAdapter())
                .create();
        HistorySave read = gson.fromJson(in, HistorySave.class);
        if (read == null) return null;
        // CU2 (REV-CU2-1): the six prices of TodaysSeries come off the file as ArrayLists (a field's adapter outranks the registered one); a kept one is held as primitives, and a null one as an empty one.
        if (fields.contains("minimumWage")) read.minimumWage = packed(read.minimumWage);
        if (fields.contains("landPrice")) read.landPrice = packed(read.landPrice);
        if (fields.contains("foodPrice")) read.foodPrice = packed(read.foodPrice);
        if (fields.contains("materialsPrice")) read.materialsPrice = packed(read.materialsPrice);
        if (fields.contains("orePrice")) read.orePrice = packed(read.orePrice);
        if (fields.contains("rentPrice")) read.rentPrice = packed(read.rentPrice);
        read.month = copy(read.month);
        read.foldedMonths = copy(read.foldedMonths);
        read.trimFoldedMonths();
        return read;
    }

    /** A series as a PackedDoubles, null entries kept; a null series is an empty one. */
    private static List<Double> packed(List<Double> list) {
        if (list == null) return new PackedDoubles(new double[0], null);
        if (list instanceof PackedDoubles) return list;
        double[] values = new double[list.size()];
        BitSet nulls = null;
        for (int i = 0; i < values.length; i++) {
            Double d = list.get(i);
            if (d == null) {
                if (nulls == null) nulls = new BitSet();
                nulls.set(i);
            } else {
                values[i] = d;
            }
        }
        return new PackedDoubles(values, nulls);
    }

    /** The names of the fields readKept reads: the axis and foldedMonths (all slim copies besides the series) and the field behind each kept series, found as slim finds it, through seriesByName(). */
    private static Set<String> keptFields(Set<String> keep) {
        HistorySave probe = new HistorySave();
        Set<List<? extends Number>> wanted = Collections.newSetFromMap(new IdentityHashMap<>());
        Map<String, List<? extends Number>> series = probe.seriesByName();
        for (String name : keep) {
            List<? extends Number> list = series.get(name);
            if (list != null) wanted.add(list);
        }
        Set<String> fields = new HashSet<>(List.of("month", "foldedMonths", "savePairToken", "cityId", "timelineId", "timelineAncestors"));
        for (Field f : HistorySave.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object value = f.get(probe);
                if (value != null && wanted.contains(value)) fields.add(f.getName());
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("HistorySave." + f.getName() + " cannot be read: " + e);
            }
        }
        return fields;
    }

    /** The Gson adapter of a kept List<Double> series: a PackedDoubles, null entries kept, a null list read as an empty one. */
    private static final class PackedDoublesAdapter extends TypeAdapter<List<Double>> {
        @Override
        public List<Double> read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return new PackedDoubles(new double[0], null);
            }
            double[] values = new double[16];
            BitSet nulls = null;
            int n = 0;
            in.beginArray();
            while (in.hasNext()) {
                if (n == values.length) values = Arrays.copyOf(values, n * 2);
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    if (nulls == null) nulls = new BitSet();
                    nulls.set(n);
                } else {
                    values[n] = in.nextDouble();
                }
                n++;
            }
            in.endArray();
            return new PackedDoubles(Arrays.copyOf(values, n), nulls);
        }

        @Override
        public void write(JsonWriter out, List<Double> list) throws IOException {
            if (list == null) {
                out.nullValue();
                return;
            }
            out.beginArray();
            for (Double d : list) {
                if (d == null) out.nullValue();
                else out.value(d);
            }
            out.endArray();
        }
    }

    /**
     * CU2 (REV-CU2-1): the file's form of the eight prices roundSig records (the wage, the rent, food, materials, ore, ground and each company's
     * two share prices): six figures at today's prices write short, {"todays":[1.23456,...]}, and read back times FACTOR, bit for bit, which the
     * value itself never can - FACTOR is a long decimal, and the product's shortest text is seventeen digits. A series a reform (redenominate) or a
     * fold (foldOldYears) moved off that grid is written as the plain array it always was, so its reload is exact too. Memory is not touched:
     * a running game never reads the file, and the list read back is a mutable ArrayList whatever form the file had.
     */
    private static final class TodaysSeries extends TypeAdapter<List<Double>> {
        @Override
        public List<Double> read(JsonReader in) throws IOException {
            return readTodaysSeries(in);
        }

        @Override
        public void write(JsonWriter out, List<Double> list) throws IOException {
            writeTodaysSeries(out, list);
        }
    }

    /** CU2 (REV-CU2-1): the same form for a company's series, an object of company to series, in the map's order, each series by the rule of TodaysSeries. */
    private static final class TodaysSeriesByCompany extends TypeAdapter<Map<String, List<Double>>> {
        @Override
        public Map<String, List<Double>> read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            Map<String, List<Double>> byCompany = new LinkedHashMap<>();
            in.beginObject();
            while (in.hasNext()) {
                String company = in.nextName();
                byCompany.put(company, readTodaysSeries(in));
            }
            in.endObject();
            return byCompany;
        }

        @Override
        public void write(JsonWriter out, Map<String, List<Double>> byCompany) throws IOException {
            if (byCompany == null) {
                out.nullValue();
                return;
            }
            out.beginObject();
            for (Map.Entry<String, List<Double>> e : byCompany.entrySet()) {
                out.name(e.getKey());
                writeTodaysSeries(out, e.getValue());
            }
            out.endObject();
        }
    }

    /** A series as {"todays":[...]} if it has a value and every value is on roundSig's grid, else as the plain array Gson writes a List<Double>; null stays null. */
    private static void writeTodaysSeries(JsonWriter out, List<Double> list) throws IOException {
        if (list == null) {
            out.nullValue();
            return;
        }
        boolean valued = false, onGrid = true;
        for (Double d : list) {
            if (d == null) continue;
            valued = true;
            if (!onTodaysGrid(d)) {
                onGrid = false;
                break;
            }
        }
        boolean todays = valued && onGrid;
        if (todays) {
            out.beginObject();
            out.name("todays");
        }
        out.beginArray();
        for (Double d : list) {
            if (d == null) out.nullValue();
            else out.value(todays ? atTodaysPrices(d) : d);
        }
        out.endArray();
        if (todays) out.endObject();
    }

    /** A series from either form: the plain array as written, or "todays" times FACTOR (the product roundSig makes); null entries stay where they were, a null series is null. */
    private static List<Double> readTodaysSeries(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        List<Double> series = new ArrayList<>();
        if (in.peek() == JsonToken.BEGIN_OBJECT) {
            in.beginObject();
            while (in.hasNext()) {
                if (in.nextName().equals("todays")) readDoublesInto(in, series, true);
                else in.skipValue();
            }
            in.endObject();
        } else {
            readDoublesInto(in, series, false);
        }
        return series;
    }

    /** The array at the reader as boxed doubles, nulls kept; the entries of a "todays" array are multiplied by FACTOR, as roundSig multiplies, the others are the file's own doubles. */
    private static void readDoublesInto(JsonReader in, List<Double> into, boolean todays) throws IOException {
        in.beginArray();
        while (in.hasNext()) {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                into.add(null);
            } else {
                double v = in.nextDouble();
                into.add(todays ? v * PriceLevel.FACTOR : v);
            }
        }
        in.endArray();
    }

    /** The Gson adapter of a kept List<Long> series: a PackedLongs, null entries kept, a null list read as an empty one. */
    private static final class PackedLongsAdapter extends TypeAdapter<List<Long>> {
        @Override
        public List<Long> read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return new PackedLongs(new long[0], null);
            }
            long[] values = new long[16];
            BitSet nulls = null;
            int n = 0;
            in.beginArray();
            while (in.hasNext()) {
                if (n == values.length) values = Arrays.copyOf(values, n * 2);
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    if (nulls == null) nulls = new BitSet();
                    nulls.set(n);
                } else {
                    try {
                        values[n] = in.nextLong();
                    } catch (NumberFormatException e) {
                        throw new JsonSyntaxException(e);
                    }
                }
                n++;
            }
            in.endArray();
            return new PackedLongs(Arrays.copyOf(values, n), nulls);
        }

        @Override
        public void write(JsonWriter out, List<Long> list) throws IOException {
            if (list == null) {
                out.nullValue();
                return;
            }
            out.beginArray();
            for (Long v : list) {
                if (v == null) out.nullValue();
                else out.value(v);
            }
            out.endArray();
        }
    }

    /** A kept List<Double> series as a double[] (LB4): read only, a null entry (a BitSet, allocated only when one is met) reads back as null, so equals and hashCode are the boxed list's. */
    static final class PackedDoubles extends AbstractList<Double> implements RandomAccess {
        private final double[] values;
        private final BitSet nulls;

        PackedDoubles(double[] values, BitSet nulls) {
            this.values = values;
            this.nulls = nulls;
        }

        @Override
        public int size() {
            return values.length;
        }

        @Override
        public Double get(int index) {
            Objects.checkIndex(index, values.length);
            if (nulls != null && nulls.get(index)) return null;
            return values[index];
        }
    }

    /** A kept List<Long> series as a long[] (LB4): read only, a null entry reads back as null, as PackedDoubles. */
    static final class PackedLongs extends AbstractList<Long> implements RandomAccess {
        private final long[] values;
        private final BitSet nulls;

        PackedLongs(long[] values, BitSet nulls) {
            this.values = values;
            this.nulls = nulls;
        }

        @Override
        public int size() {
            return values.length;
        }

        @Override
        public Long get(int index) {
            Objects.checkIndex(index, values.length);
            if (nulls != null && nulls.get(index)) return null;
            return values[index];
        }
    }

}
