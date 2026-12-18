package ham.citybuildersim.sectors;

import ham.citybuildersim.BuildingManager;
import ham.citybuildersim.BuildersShort;
import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.BusinessInvestment;
import ham.citybuildersim.Formats;
import ham.citybuildersim.Game;
import ham.citybuildersim.Good;
import ham.citybuildersim.NewUnit;
import ham.citybuildersim.Sector;

import java.util.List;
import java.util.Map;

/**
 * The builders. Every build order in the city is theirs, and they bill it.
 *
 * WHAT MAKES IT UNLIKE A FACTORY, and therefore what it overrides:
 *
 *   revenue     an order pays the whole price up front, but the work happens
 *               over months. Booking it all on the order month made the
 *               builders look enormously profitable in a boom and ruinous
 *               for the year after, doing work they had been paid for. So
 *               the price goes into an ORDER BOOK and is earned as the points
 *               are delivered, its material with them (see bill(); until
 *               2026-09-11 the material bought in was earned at the next
 *               strike). Since 0.7.19 the price carries the sales tax they
 *               remit, and the owners' material escalation is earned beside
 *               the work (recogniseEscalation()).
 *   inputs      building material, DRAWN as the work is done (since
 *               2026-09-11; when an order was placed until then) rather than
 *               bid for monthly: the city's yard, delivered to the sites the
 *               day the order is placed, then the builders' own stock of
 *               scrapped plant's material (0.7.8), the materials plant next,
 *               the world last. See Markets.draw().
 *   payroll     a firm with less work than crews lays the rest off and keeps
 *               a core crew - a quarter of its posts - and its yard; the
 *               posts it keeps it pays in full (THE CREWS THE WORK NEEDS).
 *   planning    off the order book, not off population: it expands when the
 *               queue is deeper than BACKLOG_MONTHS_BEFORE_EXPANDING.
 *
 * Everything else - the books, the credit, the listing, the property tax on
 * its depots and the repairs it pays itself for - is the template's. Every
 * point of building work is a yard's or a depot's, worked by its crews: the
 * municipal works department's free points were retired at PT1-M4, and the
 * city founds with a Builders' Yard standing instead (Game.foundingYard()).
 */
public final class Construction extends Sector {

    /**
     * The core crew: the smallest share of its posts construction keeps on
     * when it has no work, and lays the rest off. Not zero: a firm keeps a
     * core crew and its yard. But paying four depots' worth of full wages
     * with nothing on site is what turned an idle construction sector into a
     * $500,000 debt spiral. Until 0.7.17 it was the share of its WAGES an
     * idle builder paid, with every post still filled - see THE CREWS THE
     * WORK NEEDS for why that became posts.
     */
    public static final double IDLE_PAYROLL_FLOOR = .25;

    /**
     * Billed but not yet earned, and the work it is owed against.
     *
     * The order's material is in here too, since 2026-09-11 - it used to be
     * earned whole at the strike after the order because the builders had
     * bought it the day the order was placed. They buy it as they build now
     * (see BuildingsStacks.materialsOwed), so the purchase and the slice of
     * the invoice that pays for it land in the same months, work by work.
     */
    private double unearnedRevenue;
    private double backlogPoints;

    /** The construction points ever billed (ET2: what the foothill's preparation is a share of, in SlopeCheck 9 and LongPlaytest's summary): every order's, restarts and pavings too. Not saved - a reading of a run, so a game loaded from a save counts from nothing. */
    private double billedPoints;

    /** How much of the crew had something to do this month. */
    private double utilisation = 1;

    /*
     * THE CREWS THE WORK NEEDS (0.7.17, revised to Jerus's answer: "Builders
     * keep a core crew (a quarter) and lay the rest off; those workers become
     * unemployed, draw EI and can take other jobs, and are hired back when
     * work returns").
     *
     * WHAT IT REPLACED. An idle builder kept every post filled and paid a
     * quarter of the wages (the idle floor on the payroll). Once the round
     * made every employer's bill what its workers receive, that quarter was
     * what the crews were paid - a cut of a fifth to a quarter of the wage
     * income of a small city whose builders stand idle, which turned
     * MonetaryCheck's reading of the rate over and tripled the held-25%
     * bank failures (the round's notes). Now the posts follow the work.
     *
     * THE RULE. Before the labour market allocates the month's workers
     * (Game.strikeBuildersCrews(), from SimulationEngine.updatePopulation()),
     * the builders strike the share of their depots' posts the work ahead
     * needs: the repairs the standing city takes plus every point still owed
     * on site, over what the depots would do at full staffing - the road
     * and health ratios in, every post filled. They offer that need over
     * their fill, never less than the core crew (IDLE_PAYROLL_FLOOR) and
     * never more than all of them
     * (strikeCrews()).
     *
     * OVER THE FILL, so the crews that come are the crews the work needs.
     * Offering the need alone brought need x fill of them: a builder that
     * fills nine posts in ten and needs a quarter of its crews for the work
     * got nine fortieths, the repairs took what they took first, and the
     * sites got the difference. In Jerus's city the last of forty-seven care
     * complexes crept in at 480 points a month for a year under the core
     * crew (the round's notes). The fill is the sector's own (getAverageFill()):
     * the share of the posts it kept on last month that were filled, set
     * when last month's wages were struck - the latest figure there is when
     * this month's crews are struck, before the labour market has filled
     * them. The posts not offered are not filled: the city counts
     * fewer jobs (BuildingManager.getTotalJobs(), THE POSTS A SECTOR OFFERS),
     * the workers who held them are unemployed through the ordinary path
     * and draw EI, and the allocator gives them any other post it has. The
     * staffing gate counts those posts spare while the builders stand idle
     * at the core crew, and spoken for while they work (IC1; Sector.staffing()).
     * The posts kept on are paid in full, sick or not, like every other
     * employer's; the output is the crews kept on at the sector's fill
     * (Game.getConstructionOutput()).
     *
     * THE REPAIRS COUNT. A builder whose crews spend the month repointing
     * the standing city is not idle, whatever the sites owe - so the work is
     * the repairs plus the site points, where utilisation (below) counts the
     * sites alone.
     *
     * WHEN, AND WHY THEN. Struck once a month, just before the allocator,
     * after the month's sites have advanced: the repairs are those of the
     * city standing now, finished buildings included, and the site points
     * are what the next advance will face. The crews hired now are the ones
     * next month's sites are built by (the fill set this month is the fill
     * getConstructionOutput() reads at the next advance) and the ones next
     * month's statement pays. Orders placed at the top of next month join
     * the month after - they are hired for then.
     *
     * ON A RELOAD. The share is saved with the sector (the extras) and put
     * back before the load path recounts the jobs, so a reloaded city offers
     * the posts the live one did. A save from before this has none and
     * offers every post until its first month strikes one, which is what
     * that city was doing when it was saved.
     */

    /** The share of the depots' posts offered this month: the work's need over the fill, floored at the core crew. */
    private double postsOfferedShare = 1;

    /** ...and the need it was struck from, unfloored: the work over the depots' output at full staffing. */
    private double crewsNeeded = 1;

    /**
     * Strikes the month's crews.
     *
     * @param work       points the crews face: the repairs plus everything owed on site
     * @param depots     what the depots would do with every post filled
     */
    public void strikeCrews(double work, double depots) {
        if (!(depots > 0)) {
            crewsNeeded = 0;
            postsOfferedShare = 1;
            return;
        }
        crewsNeeded = Math.max(0, work) / depots;
        // ...over last month's fill, so the crews that come are the crews the work needs.
        double fill = getAverageFill();
        fillStruckOn = fill;
        double offered = crewsNeeded <= 0 ? 0 : fill > 0 ? crewsNeeded / fill : 1;
        postsOfferedShare = Math.min(1, Math.max(IDLE_PAYROLL_FLOOR, offered));
    }

    /** The share of the depots' posts on offer this month. */
    public double getPostsOfferedShare() { return postsOfferedShare; }

    /**
     * Whether the builders stand idle at the core crew: the work this month's
     * strike saw needs no more than the core crew, so they offer
     * IDLE_PAYROLL_FLOOR of their posts and lay the rest off (strikeCrews()).
     */
    public boolean isIdleAtCoreCrew() { return postsOfferedShare <= IDLE_PAYROLL_FLOOR + 1e-9; }

    /** The work over the depots' full-staffing output, as struck - above 1 when the work is more than they can do. */
    public double getCrewsNeeded() { return crewsNeeded; }

    /** The fill the share was struck on: the sector's own, as last month's wages left it (0.7.17). */
    private double fillStruckOn = 1;

    /** The fill the month's share was struck on - see strikeCrews(). */
    public double getFillStruckOn() { return fillStruckOn; }

    /** The posts its depots have, offered or not. */
    public long getPostsStanding() {
        long total = 0;
        for (long p : postsPerTier()) total += p;
        return total;
    }

    /** The wage bill on the posts it offers: its depots' posts at the struck share, rounded as the city counts them. */
    @Override
    public void updateWages(double[] wagePerType, long[] posts) {
        if (posts == null) { super.updateWages(wagePerType, null); return; }
        long[] offered = new long[posts.length];
        for (int i = 0; i < posts.length; i++) offered[i] = BuildingManager.postsOffered(posts[i], postsOfferedShare);
        super.updateWages(wagePerType, offered);
    }

    /** What the month last struck recognised, for the national accounts' investment line. */
    private double recognisedThisMonth;

    /**
     * ...of which the owners' material escalation (0.7.19): what they paid
     * for the material the month's work drew, at the price it was drawn at,
     * less what their quotes allowed for it - negative for a refund. See
     * Game, MATERIAL AT THE PRICE WHEN IT IS USED. Saved with the rest.
     */
    private double escalationThisMonth;

    /**
     * Repairs billed in the month last struck, apart from the building work
     * - not investment. Both of these are written once at the top of the
     * month, just before the strike, and then READ for the rest of it, by
     * the accounts and the screens; so they are not cleared with the ledger.
     */
    private double repairsThisMonth;

    /*
     * THE MATERIALS OF THE MONTH STRUCK (A5, 0.7.46). The materials row is
     * cleared at the strike and filled again as the crews draw, so between two
     * presses it holds the draws since the strike - a different month from the
     * statement beside it, which is the month the strike banked (the triage's
     * M9: the 2,400-month research city's row read 791 units imported beside
     * a statement that had booked D$6.20M for 539). Kept at the strike
     * (beforeBank()) so the page can show the statement's month, and the row
     * as "since then".
     */

    /** Materials bought from the plant in the month last struck, in units: the row as it stood at the strike. */
    private double rDrawnLocal;

    /** ...and imported. */
    private double rDrawnImported;

    /**
     * Whether the two above are this builder's own figures: FALSE AFTER
     * LOADING A SAVE FROM BEFORE THEY WERE KEPT, until its first strike - the
     * row they come from was never saved. The getters read NaN meanwhile and
     * the page says "not counted yet"; the save leaves the keys out rather
     * than writing a guess (Freight's allowedKnown, the same pattern).
     */
    private boolean drawnKnown = true;

    public Construction() {
        super("Construction", "Construction", BuildingType.CONSTRUCTION);
        makes(Good.BUILDING_WORK);
        uses(Good.MATERIALS);
        blurb("Builds everything anybody orders, the city's own works included, and "
                + "is paid as the work is delivered. The bottleneck on every other "
                + "sector, and the one whose shrinking is worth a warning.");
    }

    /* ===================================================================
       THE ORDER BOOK
       =================================================================== */

    /**
     * Takes an order: the whole price into the order book, to be earned as
     * the work is delivered, material and all.
     *
     * @param amount the price, land excluded - the builders were not paid for the plot
     * @param points construction points the job represents - the work owed
     */
    public void bill(double amount, double points) {
        unearnedRevenue += amount;
        backlogPoints += points;
        if (points > 0) billedPoints += points;
        // (Since REV-FC2 an order's buildings past the threshold go on the foreign crews' book as it is billed, at what
        // its payer was quoted for them - Game.processBuildOrder(), buildFor(), handAbroad().)
    }

    /* ===================================================================
       THE FOREIGN CONTRACTOR'S BOOK (FC1; always on offer since FC2)

       The queue at home past the threshold is the foreign crews'
       (BuildersShort, THE FOREIGN CREWS, ALWAYS ON OFFER): each month's
       offer hands it to them (handAbroad()), and the builders act as
       general contractor - the order's money is in their book as any
       order's, they earn it as the work is delivered, and they pay the
       contractor for the points it built at its price, an import of
       services, the current account's line (bookImportedService()). The
       points their own crews had and no site took, while the queue at home
       is under the knee, they sell abroad (sellPointsAbroad()), an export
       of services. Game settles both (Game.settleForeignCrews()).
       =================================================================== */

    /** What the contractor's price is booked under, on the builders' input line and the money audit's "- construction Imports". */
    public static final String FOREIGN_CREWS = "Foreign crews";

    /** The name of the builders' spare points sold abroad on their revenue line (FC2; Sector.Statement.servicesSold). */
    public static final String WORK_SOLD_ABROAD = "Work sold abroad";

    /** Points the foreign contractor has taken and not yet built (FC1; handed to him by the month's offer since FC2). Saved when there are some. */
    private double foreignBook;

    /**
     * The excess share the points on his book were handed to him at, their mean by the point (REV-FC2's P1): each
     * month's handover struck at the supply curve's share for the month it makes him run (Game.foreignCrewsOffer(),
     * the share the payer was quoted, BuildingManager.foreignTermsWith()), so a point is billed at the share its order
     * paid and not at whatever his month is when he builds it. NaN for a book an older save carries with no share: the
     * first offer after the load strikes it at the curve's share then (priceUnpricedBook()). Saved with the book.
     */
    private double foreignBookShare;

    /**
     * ...and the price a point they were handed at, in the city's money, their mean by the point (REV-FC2): the base and
     * that share as the handover struck them - a fixed price for the work, as the payer's order with the builders is, so
     * the bill is what the quote charged and not the base of the month he builds it in. NaN with the share, the same way.
     */
    private double foreignBookPrice;

    /** Points the orders billed before the month last offered handed him (REV-FC2: each order's buildings past the threshold, when it was billed). Saved when there were some. */
    private double handedAbroadThisMonth;

    /** ...and the points handed him since that offer, the next month's figure (closeHandovers()). Saved when there were some. */
    private double handedSinceOffer;

    /** Points the builders' own crews had and no site took, sold abroad in the month last settled (FC2). Saved when there were some. */
    private double exportPointsThisMonth;

    /** What the world paid for them: the builders' export of services in that month (FC2). Saved when there was some. */
    private double exportReceiptsThisMonth;

    /**
     * The points a month the crews are bound abroad on contracts (GDV2; BuildersShort, THE CREWS' CONTRACTS ABROAD): what
     * the month last settled delivered and signed, less the contracts that ended with it - what leaves the city's next
     * month before its sites take theirs (Game.crewsBoundAbroad()). Saved when there are some.
     */
    private double contractPointsAbroad;

    /**
     * ...and their price a point, in founding dollars: their mean by the point, each signed at
     * BuildingManager.exportPriceAtFounding() - the world's money, so a currency reform leaves it, and each month's
     * delivery is paid at that month's rate (workAbroad()). Saved with the points.
     */
    private double contractPriceAbroad;

    /** Points the contractor built in the month last settled (FC1). Saved when there were some. */
    private double foreignPointsThisMonth;

    /** What it was paid for them, the builders' import of services in that month (FC1). Saved when there was some. */
    private double foreignBillThisMonth;

    /**
     * The contractor's month settled: the points it built and what the builders pay it for them, at its price. Called
     * every month, so a month with none sets both to nothing; the bill is an import of services (FC1).
     */
    public void payForeignCrews(double points, double bill) {
        foreignPointsThisMonth = Math.max(0, points);
        foreignBillThisMonth = Math.max(0, bill);
        if (bill > 0) bookImportedService(FOREIGN_CREWS, bill);
    }

    /** Points the foreign crews built on the sites handed them in the month last settled (FC2b; BuildingManager.getAbroadPointsBuilt()). Saved when there were some. */
    private double sitesAbroadPointsThisMonth;

    /** What the builders owe them for it, the builders' import of services in that month (FC2b). Saved when there was some. */
    private double sitesAbroadBillThisMonth;

    /**
     * The month's work of the foreign crews on the sites handed them settled (FC2b; ConstructionControl, G. ABROAD): the
     * points they built there and what the builders pay them for them, at the price struck at each handover. Called every
     * month, so a month with none sets both to nothing; the bill is an import of services, as payForeignCrews()'s. The
     * points come off the order book - the work was billed with the orders and is built by the crews on site, not by the
     * builders' own (never under nothing).
     */
    public void payCrewsOnSites(double points, double bill) {
        sitesAbroadPointsThisMonth = Math.max(0, points);
        sitesAbroadBillThisMonth = Math.max(0, bill);
        if (bill > 0) bookImportedService(FOREIGN_CREWS, bill);
        backlogPoints = Math.max(0, backlogPoints - sitesAbroadPointsThisMonth);
    }

    /**
     * An order's buildings past the threshold, handed to the contractor when it is billed (REV-FC2's P1; Game.
     * processBuildOrder(), buildFor(), BuildingManager.abroadOfOrder()): onto his book at {@code share}, the supply
     * curve's excess for the month the order makes him run, and at {@code pricePerPoint}, what its payer was quoted a
     * point for that work - its own base and that share - the book's share and price their means by the point, so the
     * builders bill on to him what the payers paid for it, no more and no less. Counted in the month's figure from the
     * next offer (closeHandovers()). Never negative.
     */
    public void handAbroad(double points, double share, double pricePerPoint) {
        double p = Double.isFinite(points) ? Math.max(0, points) : 0;
        double s = Double.isFinite(share) ? Math.max(0, share) : 0;
        double c = Double.isFinite(pricePerPoint) ? Math.max(0, pricePerPoint) : 0;
        if (p > 0) {
            boolean priced = foreignBook > 0 && !foreignBookUnpriced();
            double keptShare = priced ? foreignBookShare : s, keptPrice = priced ? foreignBookPrice : c;
            foreignBookShare = (foreignBook * keptShare + p * s) / (foreignBook + p);
            foreignBookPrice = (foreignBook * keptPrice + p * c) / (foreignBook + p);
        }
        foreignBook += p;
        if (!(foreignBook > 0)) foreignBookShare = foreignBookPrice = 0;
        handedSinceOffer += p;
    }

    /** The points handed him since the last offer (REV-FC2): the orders billed since, which the next offer counts as its month's. */
    public double getHandedSinceOffer() { return handedSinceOffer; }

    /** The month's offer (Game.foreignCrewsOffer()): the points handed him since the last one become the month's figure, and the count starts again. */
    public void closeHandovers() {
        handedAbroadThisMonth = handedSinceOffer;
        handedSinceOffer = 0;
    }

    /** The excess share the points on his book were handed at, their mean by the point (REV-FC2); nothing with no book. */
    public double getForeignBookShare() {
        return foreignBook > 0 && Double.isFinite(foreignBookShare) ? foreignBookShare : 0;
    }

    /** The price a point the points on his book were handed at, in the city's money, their mean by the point (REV-FC2): what each is billed at; nothing with no book. */
    public double getForeignBookPrice() {
        return foreignBook > 0 && Double.isFinite(foreignBookPrice) ? foreignBookPrice : 0;
    }

    /** Whether the book has points and no price - an older save's (REV-FC2), struck by the next offer. */
    public boolean foreignBookUnpriced() {
        return foreignBook > 0 && !(Double.isFinite(foreignBookShare) && Double.isFinite(foreignBookPrice));
    }

    /** ...struck at {@code share} and {@code pricePerPoint}, the curve's the offer reads: what that book's points were billed at before the price was carried. */
    public void priceUnpricedBook(double share, double pricePerPoint) {
        if (!foreignBookUnpriced()) return;
        foreignBookShare = Double.isFinite(share) ? Math.max(0, share) : 0;
        foreignBookPrice = Double.isFinite(pricePerPoint) ? Math.max(0, pricePerPoint) : 0;
    }

    /** The points the month last offered handed the contractor (FC2). */
    public double getHandedAbroadThisMonth() { return handedAbroadThisMonth; }

    /**
     * The builders' spare points sold abroad, settled after the sites advanced (FC2; Game.settleForeignCrews()): the
     * points and what the world paid for them, an export of services (bookExportedService()). Called every month, so a
     * month with none sets both to nothing.
     */
    public void sellPointsAbroad(double points, double receipts) {
        boolean any = points > 0 && receipts > 0 && Double.isFinite(receipts);
        exportPointsThisMonth = any ? points : 0;
        exportReceiptsThisMonth = any ? receipts : 0;
        if (any) bookExportedService(WORK_SOLD_ABROAD, receipts);
    }

    /**
     * The crews' month abroad settled (GDV2), after the sites advanced: {@code delivered} points on the contracts held,
     * at their price, and {@code signed} new ones, delivered this month too, at {@code signedPrice} (both in founding
     * dollars), the month's receipts converted at {@code rate} (BuildingManager.getExchangeRate()) and booked as the
     * builders' export of services (sellPointsAbroad()). The share {@code runOff} of the contracts ends with the month
     * (BuildersShort.contractRunOff(), one in CONTRACT_MONTHS with nothing queued at home): what the book keeps is what the
     * month worked less that share, at the month's mean price, so a book cut to what the month could deliver comes down
     * with it. Called every month; a month with neither empties the book, and so does a run-off of all of it.
     */
    public void workAbroad(double delivered, double signed, double signedPrice, double rate, double runOff) {
        double d = Double.isFinite(delivered) ? Math.max(0, delivered) : 0;
        double s = Double.isFinite(signed) && Double.isFinite(signedPrice) && signedPrice > 0 ? Math.max(0, signed) : 0;
        double held = Double.isFinite(contractPriceAbroad) ? Math.max(0, contractPriceAbroad) : 0;
        double points = d + s, value = d * held + (s > 0 ? s * signedPrice : 0);
        double paid = value * (Double.isFinite(rate) ? Math.max(0, rate) : 0);
        sellPointsAbroad(points, paid);
        boolean kept = exportPointsThisMonth > 0;
        double ends = Double.isNaN(runOff) ? 1 : Math.max(0, Math.min(1, runOff));
        contractPointsAbroad = kept && ends < 1 ? points * (1 - ends) : 0;
        contractPriceAbroad = contractPointsAbroad > 0 ? value / points : 0;
    }

    /** The points a month the crews are bound abroad on contracts, as the month last settled left them (GDV2). */
    public double getContractPointsAbroad() { return contractPointsAbroad; }

    /** ...their mean price a point, in founding dollars (GDV2). */
    public double getContractPriceAbroad() { return contractPriceAbroad; }

    /** The points the builders sold abroad in the month last settled (FC2). */
    public double getExportPointsThisMonth() { return exportPointsThisMonth; }

    /** What the world paid for them: the export of services in the month last settled (FC2). */
    public double getExportReceiptsThisMonth() { return exportReceiptsThisMonth; }

    /**
     * These points off the contractor's book, never below nothing: points he built, or an order cancelled
     * (cancelOrder(), FC1b).
     */
    public void takeFromForeignBook(double points) {
        foreignBook = Math.max(0, foreignBook - Math.max(0, points));
        if (!(foreignBook > 0)) foreignBookShare = foreignBookPrice = 0;
    }

    /**
     * The book at most what is owed on site, before each month's offer (Game.foreignCrewsOffer()). A cancelled order
     * is cut from the book when it stops (cancelOrder(), FC1b); this covers what nothing cuts by name - the book's
     * points built by the city's own crews instead, which leave it more than the sites owe only once the whole queue
     * is smaller than it - so he never builds points nobody owes.
     */
    public void capForeignBook(double owedOnSite) {
        foreignBook = Math.max(0, Math.min(foreignBook, Math.max(0, owedOnSite)));
        if (!(foreignBook > 0)) foreignBookShare = foreignBookPrice = 0;
    }

    /** Points the foreign contractor has taken and not yet built. */
    public double getForeignBook() { return foreignBook; }

    /** Points the foreign contractor built in the month last settled. */
    public double getForeignPointsThisMonth() { return foreignPointsThisMonth; }

    /** What the builders paid it for them: the import of services in the month last settled. */
    public double getForeignBillThisMonth() { return foreignBillThisMonth; }

    /** Points the foreign crews built on the sites handed them in the month last settled (FC2b). */
    public double getSitesAbroadPointsThisMonth() { return sitesAbroadPointsThisMonth; }

    /** What the builders owe them for it: the import of services in the month last settled (FC2b). */
    public double getSitesAbroadBillThisMonth() { return sitesAbroadBillThisMonth; }

    /** The construction points ever billed, from this game's start (ET2): not saved. */
    public double getBilledPoints() { return billedPoints; }

    /**
     * Recognise the month's work.
     *
     * @param earned          what the month's work earned of the contracts on
     *                        site - each stack's share of its own, summed by
     *                        BuildingManager.advanceConstruction(); see
     *                        BuildingsStacks.contractValue for why not a share
     *                        of the whole book by the point
     * @param pointsDelivered construction points delivered this month, the
     *                        order book's own points taken as the work done
     */
    public void recogniseWork(double earned, double pointsDelivered) {
        recogniseWork(earned, Math.min(Math.max(0, pointsDelivered), Math.max(0, backlogPoints)),
                pointsDelivered);
    }

    /**
     * The same, with the points the sites actually took beside the points
     * they were offered (0.7.17). No site takes more than it owes
     * (BuildingManager, EVERY BUILDING GETS THE CREW IT CAN USE),
     * so what the sites could not use was the crews standing idle - and
     * that is what utilisation is, the work done over the site output, not
     * the order book's own points. The order book comes down by the points
     * built; it used to come down by the whole output, the parked points
     * with it, and drift below what the sites still owed.
     *
     * @param pointsBuilt     points the sites took
     * @param pointsAvailable the month's site output, after repairs
     */
    public void recogniseWork(double earned, double pointsBuilt, double pointsAvailable) {

        recognisedThisMonth = 0;
        escalationThisMonth = 0;
        overtimeThisMonth = 0;
        salvageCutThisMonth = 0;

        double take = Math.max(0, Math.min(earned, unearnedRevenue));
        if (take > 0) {
            bookOtherRevenue(take);
            recognisedThisMonth += take;
            unearnedRevenue -= take;
        }

        if (pointsAvailable <= 0) {
            utilisation = 0;
            return;
        }

        double done = Math.max(0, Math.min(pointsBuilt, pointsAvailable));
        backlogPoints = Math.max(0, backlogPoints - done);

        // Full crews only when there was a full month's work to do.
        utilisation = Math.min(1, done / pointsAvailable);
    }

    /**
     * The owners' material escalation on the month's work (0.7.19): earned
     * beside it, in the same month and on the same line of the accounts -
     * it is the price of the material the work was built with - or, for a
     * refund, given back out of it. Called after recogniseWork(), once for
     * each owner the work was for (Game.settleSiteContracts()).
     */
    public void recogniseEscalation(double amount) {
        if (!Double.isFinite(amount) || amount == 0) return;
        if (amount > 0) bookOtherRevenue(amount);
        else bookRevenueRefund(-amount);
        recognisedThisMonth += amount;
        escalationThisMonth += amount;
    }

    /** ...this month's, for the screens. */
    public double getEscalationThisMonth() { return escalationThisMonth; }

    /* -------------------------------------------------------------------
       THE OVERTIME AND THE CANCELS (0.7.22; ConstructionControl, B and C)
       ------------------------------------------------------------------- */

    /**
     * What the city paid this month for overtime on its rushed sites, with
     * the builders' tax in it (Game.settleConstructionControl()): earned
     * beside the work, as the escalation is - the price of the hours the
     * work was done in - and in the month's building work for the accounts.
     */
    private double overtimeThisMonth;

    /** ...earned now. Called after recogniseWork(). */
    public void recogniseOvertime(double amount) {
        if (!(amount > 0)) return;
        bookOtherRevenue(amount);
        recognisedThisMonth += amount;
        overtimeThisMonth += amount;
    }

    public double getOvertimeThisMonth() { return overtimeThisMonth; }

    /**
     * The overtime's wages, by job type, that the crews on the rushed sites
     * were paid this month on top of their posts' (0.7.22): the premium, the
     * whole of it, in a depot's mix of posts at today's wages. Set at the
     * advance, every month - null in a month with none - and read until the
     * next: by the payroll the statement at the top of the next month
     * charges (getStaffedPayrollPerType()), and by the labour market's wage
     * bill the households are paid off (PopulationManager
     * .getStaffedWagePerType()), so the households receive what the builders
     * pay. Saved in the extras, for a city saved between the two.
     */
    private double[] overtimeWages;

    public void setOvertimeWages(double[] byType) {
        overtimeWages = byType == null ? null : byType.clone();
    }

    /** The month's overtime wages by job type, or null. */
    public double[] getOvertimeWages() { return overtimeWages == null ? null : overtimeWages.clone(); }

    /** The posts' staffed payroll by tier, and the month's overtime on it. */
    @Override
    public double[] getStaffedPayrollPerType() {
        double[] out = super.getStaffedPayrollPerType();
        if (overtimeWages != null) {
            for (int i = 0; i < out.length && i < overtimeWages.length; i++) out[i] += overtimeWages[i];
        }
        return out;
    }

    /**
     * A cancelled order, stopped (0.7.22; ConstructionControl, C. CANCEL):
     * what the city prepaid and the builders have not earned goes back out
     * of the book, and the work it was for off the order book's points.
     * Never below nothing. And (FC1b) `offTheBook` of it off the foreign
     * contractor's book: since REV-FC2's second review the site's own work
     * on his book, his book in proportion to its claim (BuildingManager.
     * abroadOwedOf(), stopCancelled()) - none for an order quoted at home.
     * FC2 first cut the order's whole points, whoever had them, and took a
     * home order's work off his book.
     */
    public void cancelOrder(double refund, double points, double offTheBook) {
        unearnedRevenue = Math.max(0, unearnedRevenue - Math.max(0, refund));
        backlogPoints = Math.max(0, backlogPoints - Math.max(0, points));
        takeFromForeignBook(offTheBook);
    }

    /**
     * The repair order for the month, from every owner of a standing
     * building. Revenue, but not investment: repointing a house is
     * intermediate consumption, not a new building, and it is kept apart so
     * the national accounts' investment line reads the building work alone.
     *
     * @param amount the bill, in thousands. See Game.chargeBuildingMaintenance().
     */
    public void receiveMaintenance(double amount) {
        repairsThisMonth = 0;
        if (amount > 0) {
            bookOtherRevenue(amount);
            repairsThisMonth = amount;
        }
    }

    /**
     * THE SALVAGE CUT'S CLEARING (0.7.138, batch I9; docs/studies/spec-materials.md
     * 2.11, ★): the builders who cleared standing forest under a building are
     * paid by Forestry, whose wood it is to sell, for felling and hauling it -
     * at its crews' running cost a cubic metre (sectors.Forestry.salvage()).
     * Forestry's input (Sector.billForService(), so the sales tax nets across
     * the pair) and the builders' revenue here, in the same strike. Not
     * building work: kept off the investment line, as the repairs are.
     */
    public void earnSalvageCut(double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        bookOtherRevenue(amount);
        salvageCutThisMonth += amount;
    }

    /** ...this month's: booked at the month's market after recogniseWork() cleared it, named at the next strike (nameOtherRevenue()). */
    private double salvageCutThisMonth;

    /** ...this month's, for the screens and the strike. */
    public double getSalvageCutThisMonth() { return salvageCutThisMonth; }

    /**
     * THE FITTINGS (R1b, 2026-11-05; Game.fit(), Fittings): the builders are paid for the goods they bought and the work they will do to fit a
     * piece of equipment to a standing building, at the order. Other revenue, named apart, and CAPITAL: Game reads getFittingThisMonth() beside
     * getRecognisedThisMonth() for the national accounts' investment line, so a fitting is investment once, on the builders' side (the payer's
     * spend() is its own cash flow and is not read there). R1d includes sales tax in the price and records the owner's capital credit.
     *
     * WHY a figure of its own, and not recognisedThisMonth: that one is cleared by recogniseWork() in the middle of the tick, and a fitting is
     * ordered before it (the investment round at the top of the month, the player's hand between two presses), so it would be cleared
     * before the strike that banks it. This one is cleared where the ledger it names is (beforeBank()), so it spans the window the revenue is
     * booked in; it is also in the order book the money audit counts, as recognised work is, for the same reason.
     */
    public void earnFitting(double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        bookOtherRevenue(amount);
        fittingThisMonth += amount;
    }

    /** ...booked since the last strike banked its ledger, named at the next strike (nameOtherRevenue()) and read once for the national accounts. */
    private double fittingThisMonth;

    /** ...for the accounts' investment line and the screens. */
    public double getFittingThisMonth() { return fittingThisMonth; }

    /** Building work recognised this month - the national accounts' investment. */
    public double getRecognisedThisMonth() { return recognisedThisMonth; }

    /** Repairs billed this month. */
    public double getRepairsThisMonth() { return repairsThisMonth; }

    public double getUnearnedRevenue()  { return unearnedRevenue; }
    public double getBacklogPoints()    { return backlogPoints; }

    /**
     * The order book as the money audit counts it: what is still owed to
     * the sites AND what this month's work has earned but not yet banked.
     * The work is recognised in the middle of the tick, where the sites
     * advance (Game.recogniseSiteWork), and the cash arrives at the next
     * strike; between the two the money is a cheque in the post, and the
     * audit reads its pools at the top and bottom of a tick. Counted here
     * so it is never in flight when the audit looks. And (R1b) the equipment
     * the builders were paid to fit since the last strike banked their ledger
     * (earnFitting()): the payer's cash left at the order and theirs arrives at
     * the strike, so it is in the order book between the two, as the work is.
     */
    public double getOrderBookForAudit() { return fittingThisMonth != 0 ? unearnedRevenue + recognisedThisMonth + fittingThisMonth : unearnedRevenue + recognisedThisMonth; }
    public double getUtilisation()      { return utilisation; }

    /** Materials bought from the plant in the month last struck, in units - the statement's month; NaN until a loaded older save's first strike. */
    public double getDrawnLocal()       { return drawnKnown ? rDrawnLocal : Double.NaN; }

    /** ...and imported in it. */
    public double getDrawnImported()    { return drawnKnown ? rDrawnImported : Double.NaN; }

    /** Whether the month last struck's materials are known: false after loading a save from before 0.7.46, until its first strike. */
    public boolean isDrawnKnown()       { return drawnKnown; }

    /**
     * The materials as they stand at the strike, kept before bank() clears them (A5). Read through the sector's month, not
     * the raw row (FW6, 2026-10-25): in a city just loaded the row holds only the draws since the load, and the month the
     * save closed in is carried beside it (Sector, THE MONTH'S TRADE ACROSS A SAVE), so the first strike after a load
     * read 113 units where the city that kept running read 420. In a city never loaded the two are the row, to the bit.
     */
    @Override
    protected void beforeBank() {
        rDrawnLocal = unitsBoughtLocal(Good.MATERIALS);
        rDrawnImported = unitsImported(Good.MATERIALS);
        drawnKnown = true;
        // ...and the fittings booked since the last bank are banked with it (R1b): named at the strike just before this, read by the accounts before that.
        fittingThisMonth = 0;
    }

    /** The order book, put back on load. See the old ConstructionHandler.restoreOrderBook. */
    public void restoreOrderBook(double cash, double unearned, double backlog) {
        setCash(cash);
        this.unearnedRevenue = unearned;
        this.backlogPoints = backlog;
    }

    /* ===================================================================
       WHAT IT COSTS TO STAND
       =================================================================== */

    /**
     * What it costs to keep one point of capacity standing for a month.
     * Payroll only. It was the UNDISCOUNTED payroll on purpose - every post
     * at the average fill, not the idle floor - because the crews were there
     * whether or not anyone ordered anything, which is exactly the cost a
     * subsidy offsets. Since 0.7.17 an idle builder lays its crews off to
     * the core crew (THE CREWS THE WORK NEEDS) and the wage bill is struck on
     * the posts it keeps, so this is the payroll on those posts, each tier at
     * its own fill: getPayroll() over the capacity. TODO(docs): nothing in
     * the tree calls this; whether a subsidy should offset the crews kept on
     * or every post the depots have is not said.
     */
    public double getStandingCostPerCapacity(double capacity) {
        if (capacity <= 0) return 0;
        // Each tier at its own fill, as the payroll is struck (0.7.17).
        double staffed = 0;
        for (int i = 0; i < wages.length; i++) staffed += wages[i] * fill[i];
        return staffed / capacity;
    }

    /** Points a month the depots could deliver, before staffing and roads. */
    public double getConstructionCapacity() {
        return buildings == null ? 0 : buildings.getTotalConstructionCapacity();
    }

    /* ===================================================================
       MATERIALS ARE DRAWN, NOT BID FOR
       =================================================================== */

    /** Nothing bid: the crews draw what the month's work needs, as they build. See Game.drawSiteMaterials(). */
    @Override
    public double bid(Good g) { return 0; }

    /*
     * SALVAGE (0.7.8). The one stock the builders hold: material bought from
     * plant being scrapped (Game, THE PLANT'S MATERIAL, TO THE BUILDERS), at
     * the market's price the day it was sold, drawn before anything is bought
     * (Game.drawMaterials()). Kept in the sector's pantry map, so the save and
     * the reset carry it; MATERIALS is not declared a pantry good, so nothing
     * bids for it and a draw is never put into it. On the balance sheet at
     * the day's price, as every sector's stock is.
     *
     * AND A COST WHEN IT IS BUILT WITH (0.7.8, round 3). The purchase is cash
     * out the day of the sale (on the cash-flow statement with the premises)
     * and was booked nowhere else, so the builders built with material that
     * never reached their income statement - their profit was overstated by
     * it, about $10.2bn over round 2's eight default seeds. Now the stock
     * carries what they paid for it (salvageCost) and a draw books its share
     * of that as an input, at average cost, the way a bought-in stock is
     * expensed as it is used - a cost and no cash, since the cash left at the
     * sale (Sector.drawPaidStock()). Their own depot's material cost nothing
     * and draws at nothing; so does stock carried in a save from before this,
     * which has no cost behind it.
     */

    /** What the builders paid for the salvage on hand, in money: its cost basis. Saved in the extras. */
    private double salvageCost;

    /** Units of scrapped plant's material on hand. */
    public double getSalvage() { return getPantry(Good.MATERIALS); }

    /** ...and what they paid for it. */
    public double getSalvageCost() { return salvageCost; }

    /** Takes material bought from plant being scrapped into the stock, at what was paid for it (nothing for the builders' own). */
    public void addSalvage(double units, double paid) {
        if (!(units > 0)) return;
        setPantry(Good.MATERIALS, getSalvage() + units);
        if (paid > 0) salvageCost += paid;
    }

    /**
     * Draws from the stock, up to what it holds, and books what the units
     * drawn cost - their share of the cost basis - as this month's input.
     *
     * @return the units drawn
     */
    public double takeSalvage(double units) {
        double have = getSalvage();
        double taken = Math.max(0, Math.min(units, have));
        if (taken > 0) {
            double cost = have > 0 ? salvageCost * (taken / have) : 0;
            setPantry(Good.MATERIALS, have - taken);
            salvageCost = getSalvage() > 0 ? Math.max(0, salvageCost - cost) : 0;
            drawPaidStock("Material from scrapped plant", cost);
        }
        return taken;
    }

    /** Its stock of scrapped plant's material at today's price; the yard is the city's and the plant is the plant's. */
    @Override
    public double getInventoryValue() { return getSalvage() * priceOf(Good.MATERIALS); }

    /* ===================================================================
       PLANNING - off the order book
       =================================================================== */

    /** The builders' word while a depot of theirs is on site (ONE DEPOT AT A TIME, below); "already building" until BA1. */
    public static final String ONE_DEPOT_ON_SITE = "a depot on site already";

    /**
     * Everyone else's lead times are its output, so when the queue gets long
     * it is the constraint on the whole city. Measured as months of backlog
     * rather than demand, because construction's demand IS the backlog.
     *
     * THE MONTHS AT THE PACE THE SITES ACTUALLY GET, AND A DEPOT IT CAN STAFF
     * (0.7.17; Jerus: "Construction's own planner counts repairs and how well
     * it can staff a depot, both when it adds depots and when it sells them
     * off"). The queue was read against the builders' whole output, repairs
     * and all - forty percent of a mature city's - so a queue read shorter
     * than it was; and a depot was ordered on the queue alone, so a city
     * whose depots stood at 36% staffed because they are 70% unskilled posts
     * and the unskilled rung was 8.5% filled ordered one a month, each adding
     * about a hundred and forty points. Now the months are the points owed
     * over what is left for the sites after the repairs, at the builders'
     * staffed output with every post offered (Game.getBuildingOutputAtEveryPost()
     * - crews laid off for want of work would be hired back for a queue), and a depot is ordered only
     * if the city could staff it: its staffable share at
     * MIN_STAFFABLE_TO_ORDER, floored and weighted exactly as Manufacturing,
     * Automotive, Freight and Business Services use it - since 0.7.18 through
     * Sector.staffing(), the one test every planner that builds posts asks.
     *
     * ONE DEPOT AT A TIME, BUILT FIRST (0.7.130; the builders' own rule
     * since BA1). The plan orders one depot and waits while it is on site,
     * but a depot the crews' rule would keep on site past
     * BACKLOG_MONTHS_BEFORE_EXPANDING no longer waits at its crew's weight:
     * it is built off the top of the month (BuildingManager, THE BUILDERS'
     * OWN DEPOTS FIRST), so the plan is held only while such a depot owes
     * more than a month, and the next is ordered the month after it opens -
     * at most a depot a month. Ordering more at once, sized to the queue, was
     * measured and not built (the 0.7.130 batch's notes): alone the depots
     * sat in the queue and the city collapsed; with the depots first the
     * builders ran away to ten times the depots.
     *
     * WHY IT OUTLIVED THE CAP ON ORDERS (BA1, 2026-11-02). BA1 took the one
     * order on site off every sector (BusinessInvestment, EVERY BUSINESS MAY
     * BUILD AHEAD); the builders keep it as a physical rule of theirs, as
     * Oil keeps one pipe and Haulage one truck depot. Tried without it - a
     * depot a month, the depots on site counted at their nameplate as output
     * to come - a stalled city whose sites got 76 points of 458 ordered a
     * depot every month until seven were on site, all sharing the 76 points
     * off the top: its first depot opened in month 22 where one at a time
     * opens it inside BuildersFirstCheck's bound of 7 (sections 4 and 5),
     * and a copy of a city K times larger stopped tracking it (ScaleCheck: K
     * depots on site there against one here, and each ordered one more).
     * The depots' price is not the queue's to ration either: theirs go first.
     *
     * ONE ORDER AT A TIME, SIZED TO THE QUEUE (OG1, 2026-11-22). Jerus: "quite
     * often construction has a huge backlog yet it doesnt expand its building
     * capacity to tackle it", and "in big cities, even if building on depot
     * every month its not enough". Measured on main's playtest: past the knee
     * the plan ordered one 400-point depot in 205 months and held on its one on
     * site in 203, while the sites did 15,000 to 28,000 points a month against
     * queues of 20 to 31 months (89 months running from m1775). So the plan
     * still holds while any depot of theirs is on site, but the order it then
     * places is the gap (depotsForTheQueue()) between the sites' month and a
     * target: the work a typical month orders of the builders
     * (BusinessInvestment, THE WORK THE CITY SENDS THE BUILDERS) and the
     * queue past the knee worked off over QUEUE_WORKED_OFF_MONTHS, never more
     * than 1 + BuildersShort.CEILING of that typical month. What 0.7.130
     * measured does not come back. The collapse was depots waiting months in
     * the queue; a batch here takes at most the premium's share of one month
     * of the sites (BuildersShort.premium(): the queue's own price for its
     * wait), served first, so it opens inside the month. The runaway was
     * builders growing to the queue; here they grow to the work coming in,
     * and a spike is worked off by the margin, not built for: the first cut,
     * sized to the queue, ran the playtest to 7,771 depots to main's 299.
     */
    @Override
    public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game) {

        String sector = key();
        // One order of depots on site at a time (ONE DEPOT AT A TIME, above): the builders' own rule, not the cap on orders BA1 removed.
        if (buildings.getUnderConstructionBySector(sector) > 0) {
            return BusinessInvestment.Decision.no(sector, ONE_DEPOT_ON_SITE);
        }

        // ...at every post (0.7.17): a builder that has laid crews off for
        // want of work is not short of crews for the queue it is weighing.
        double forSites = game.getBuildingOutputAtEveryPost();
        double remaining = buildings.getRemainingConstructionPoints();
        double backlogMonths = forSites > 0 ? remaining / forSites
                : remaining > 0 ? Double.MAX_VALUE : 0;

        if (backlogMonths < BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING) {
            return BusinessInvestment.Decision.no(sector,
                    String.format("%.1f months of work queued", backlogMonths));
        }

        BuildingsTemplate best = null;
        double bestScore = 0;
        long bestQuantity = 0;
        Staffing staffingHold = null;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(sector)) {
            // One new yard or depot as it would open (QN1, NewUnit): its points are its own recipe's, not the fleet's mix.
            double points = plans.newUnit(t, 1).makes(Good.BUILDING_WORK);
            if (points <= 0) continue;

            // Every post fillable at MIN_STAFFABLE_TO_ORDER, and none in a band
            // nobody could fill (0.7.18; see Sector.staffing()).
            Staffing staffing = staffing(t, 1);
            long n = depotsForTheQueue(t, plans, forSites, remaining, staffing);
            if (n <= 0 && (!staffing.passes() || plans.plotsAvailableFor(t) > 0)) {
                staffingHold = Staffing.held(staffingHold, staffing);
                continue;
            }

            BusinessInvestment.OpeningOrder order = plans.order(this, t, Math.max(1, n));
            double cost = order.cashCost();
            if (cost <= 0) continue;
            double score = order.profit() / cost;
            if (score > bestScore) {
                bestScore = score;
                best = t;
                bestQuantity = n;
            }
        }

        if (best == null) {
            if (staffingHold != null) {
                return BusinessInvestment.Decision.unstaffed(sector, staffingHold, String.format(
                        "%s months of work queued, but %s",
                        backlogMonths == Double.MAX_VALUE ? "endless" : String.format("%.1f", backlogMonths),
                        staffingHold.why()));
            }
            return BusinessInvestment.Decision.no(sector, "nothing that adds capacity");
        }

        // Construction is not exempt from land. The way out of a construction
        // bottleneck runs through the land the player has not bought.
        if (plans.plotsAvailableFor(best) < 1) {
            return BusinessInvestment.Decision.noLand(sector, plans.landReason(best));
        }

        return staffedOrder(new BusinessInvestment.Decision(sector, best, bestQuantity,
                backlogMonths == Double.MAX_VALUE ? "the repairs take every crew it has"
                        : String.format("%.1f months of work queued", backlogMonths), true));
    }

    /**
     * The months over which the depots an order adds work the queue past the knee off, beside keeping up with the work
     * a typical month orders (OG1): two years, so a queue of 21 months at a pace the work coming in keeps up with is
     * met by builders half again as large, and a longer one by at most 1 + BuildersShort.CEILING times.
     */
    public static final double QUEUE_WORKED_OFF_MONTHS = 24;

    /**
     * The sites' month the builders order towards (OG1; ONE ORDER AT A TIME, SIZED TO THE QUEUE, above), with
     * {@code typical} points ordered of them in a typical month (BusinessInvestment.typicalMonthOfSiteWork()),
     * {@code remaining} queued and {@code forSites} a month for the sites at every post: the typical month and the queue
     * past the knee over QUEUE_WORKED_OFF_MONTHS, at most 1 + BuildersShort.CEILING of the typical month.
     */
    public static double sitesMonthWanted(double typical, double remaining, double forSites) {
        double pastTheKnee = Math.max(0, remaining - BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING * forSites);
        return Math.min(typical * (1 + BuildersShort.CEILING), typical + pastTheKnee / QUEUE_WORKED_OFF_MONTHS);
    }

    /**
     * How many of {@code t} the plan orders with {@code remaining} points queued and {@code forSites} a month for the
     * sites at every post (OG1). The gap between the sites' month and sitesMonthWanted(), in depots of t's nameplate
     * points at the share of their posts the city could staff (under the roads' and the health's ratios a depot adds
     * less, and the next order sees what it added: a target met in nameplate, so mended roads never turn the order
     * into depots standing idle), at least one; and no more than take the premium's share of the sites' month
     * (BuildersShort.premium(): what the queue already charges for its wait, a share of the month the depots, served
     * first, take from everyone else's sites), the city could staff together (staffableCount()) or has plots for.
     * One, as before OG1, while the city has not kept the months the typical one is read from, with no month for the
     * sites at all (the repairs take every crew), or with the sites short of a depot's points on the premium's share
     * of a month (BuildersFirstCheck's trap).
     */
    public long depotsForTheQueue(BuildingsTemplate t, BusinessInvestment plans, double forSites, double remaining) {
        return depotsForTheQueue(t, plans, forSites, remaining, staffing(t, 1));
    }

    private long depotsForTheQueue(BuildingsTemplate t, BusinessInvestment plans, double forSites, double remaining,
                                    Staffing one) {
        double typical = plans.typicalMonthOfSiteWork();
        if (!(forSites > 0) || !(typical > 0)) return one.passes() ? 1 : 0;
        double gap = sitesMonthWanted(typical, remaining, forSites) - forSites;
        double each = plans.newUnit(t, 1).makes(Good.BUILDING_WORK) * Math.max(0, Math.min(1, one.share));
        double wanted = each > 0 ? Math.ceil(gap / each) : gap > 0 ? Double.POSITIVE_INFINITY : 1;
        double share = BuildersShort.premium(remaining / forSites) * forSites;
        double batch = Math.floor(share / Math.max(1, t.getConstructionPoints()));
        long n = (long) Math.max(1, Math.min(Math.min(wanted, batch), plans.plotsAvailableFor(t)));
        return staffableCount(t, n);
    }

    /**
     * WHAT A DEPOT WOULD EARN, LESS WHAT IT WOULD COST (0.7.19). Its points,
     * at the share of its posts the city could staff (Sector.staffing()), at
     * what the builders are paid for a point of work beyond its material and
     * tax - the work on site's non-material price
     * (BuildingManager.nonMaterialPricePerPoint()), which is what they keep
     * of a price once the material is bought and the tax remitted (Game,
     * THE BUILDERS' PRICE) - less the posts it would fill at today's wages,
     * its power and water, and its repairs and property tax
     * (BusinessInvestment.standingCostOf()). Planned only with months of
     * work queued (plan()), so at full work.
     *
     * It was the depot's points at the price of a unit of material: no
     * wages, and a price for a point that no point was ever paid - in
     * Jerus's city 400 x 93.7 = $37.5M a month for one depot, against work
     * billed at 4.25 a point (the trace's Q5).
     *
     * ...for one new building already resolved (QN1; NewUnit): its own points, posts and draw; its repairs and tax are the template's.
     */
    @Override
    protected double openingProfit(NewUnit u, BusinessInvestment plans, BusinessInvestment.OpeningOrder order) {
        long n = order.count();
        BuildingsTemplate t = u.template();
        double points = u.makes(Good.BUILDING_WORK);
        if (!(points > 0)) return 0;
        double share = Math.max(0, Math.min(1, order.staffing().share));
        double wages = order.payroll();
        double utilities = Math.max(0, order.runningCosts() - wages);
        return n * points * share * buildings.nonMaterialPricePerPoint()
                - wages * share - utilities - n * plans.standingCostOf(this, t);
    }

    @Override
    public BusinessInvestment.OperatingCeiling openingEarningsCeiling(NewUnit u, BusinessInvestment plans) {
        double points = u.makes(Good.BUILDING_WORK);
        if (!(points > 0)) return null;
        // The depot's estimate tests the staffing of one depot at every quantity. Its other running costs are floored at zero.
        double share = Math.max(0, Math.min(1, staffing(u, 1).share));
        return BusinessInvestment.OperatingCeiling.payrollOnly(points * share * buildings.nonMaterialPricePerPoint(),
                plans.standingCostOf(this, u.template()), share);
    }

    /**
     * Its demand is the repairs and the queue: the city's repair order and
     * the work ordered and not yet done, the queue capped at what the sites
     * could take this month, and never less than what the city has
     * undertaken to keep alive - a subsidised depot has a customer.
     *
     * IN STAFFED OUTPUT, AND THE REPAIRS COUNTED (0.7.17). It compared the
     * depots' NAMEPLATE with the queue alone: a builder whose repairs took
     * forty percent of its month and whose depots were a third staffed read
     * its whole nameplate as spare whenever the queue was short, and sold it
     * a quarter at a time while it lost money - 232,000 points a month to
     * 56,800 in Jerus's city between months 912 and 1020, after which its
     * homes sat flat for nine years. Now the need is the repairs plus the
     * month's site work, at most what the sites are left, against what the
     * depots actually deliver staffed, with every post offered
     * (Game.getConstructionOutputAtEveryPost()): crews laid off for want of
     * work are exactly what is spare, so the need is judged against what the
     * depots would do hiring every post, not against the crews kept on. The
     * rule's own margin (BusinessInvestment.RETIREMENT_SLACK) applies to
     * those. Both figures are handed back in nameplate - the need scaled by
     * nameplate over staffed output - because planRetirement() sheds whole
     * depots, counted in nameplate (unitsOf()); the comparison is the same
     * comparison either way up. With nobody on the crews there is no
     * staffed output to judge and nothing is spare.
     */
    @Override
    public double[] retirementDemandAndCapacity(Game game) {
        double capacity = buildings.getTotalConstructionCapacity();
        if (game == null) {
            return new double[] { Math.min(buildings.getRemainingConstructionPoints(), capacity), capacity };
        }
        double staffed = game.getConstructionOutputAtEveryPost();
        double repairs = game.getMaintenancePoints();
        double siteWork = Math.min(buildings.getRemainingConstructionPoints(), Math.max(0, staffed - repairs));
        double need = repairs + siteWork;
        double demand = staffed > 0 ? need * capacity / staffed : capacity;
        demand = Math.max(demand, game.protectedConstructionCapacity());
        return new double[] { demand, capacity };
    }

    /**
     * THE LAST DEPOT IS NOT FOR SALE (PT1-M4). The municipal works department
     * used to be what built a depot when the builders had none; with it
     * retired, the last depot is what builds the next one, so neither the
     * spare-capacity rule nor the distress rule (BusinessInvestment.
     * planRetirement(), planDistressRetirement(), both ask mayRetire()) may
     * sell it. With two or more standing, MAX_RETIREMENT_FRACTION (.25) never
     * takes them all.
     */
    @Override
    public boolean mayRetire(BuildingsTemplate t) {
        if (t == null || !(t.makes(Good.BUILDING_WORK) > 0) || buildings == null) return true;
        // ...standing and not closing: a yard or depot the city has bought out to demolish is gone at the
        // month's start (Game.closeDemolished()), so it is not the one that would be left.
        long depots = 0;
        for (BuildingsTemplate d : buildings.getTemplatesBySector(key())) {
            if (d.makes(Good.BUILDING_WORK) > 0) {
                depots += Math.max(0, buildings.getQuantity(d.getId()) - buildings.getControl().closingOf(d.getId()));
            }
        }
        return depots > 1;
    }

    /** Why nothing could be sold, when mayRetire() refused everything: the builders have the one depot. */
    @Override
    public String noRetirementReason(boolean distress) {
        return (distress ? "overdrawn, but " : "")
                + "its last yard or depot: without it nothing in the city can be built";
    }

    /* ===================================================================
       THE SCREEN
       =================================================================== */

    /** Its formal statements' format (0.7.74, spec-sector-statements 4.6): a builder, whose middle line is its gross profit on contracts. */
    @Override
    public ham.citybuildersim.SectorStatements.Format statementFormat() { return ham.citybuildersim.SectorStatements.Format.BUILDERS; }

    @Override
    public String inputLabel() { return "Materials bought"; }

    /**
     * THE BUILDERS' REVENUE IS TWO BUSINESSES and the statement showed one
     * figure. Work recognised is a share of a contract signed months ago and
     * delivered this month; repairs are this month's bill to every owner of a
     * standing building, and the two move for completely different reasons -
     * the first with the order book, the second with how much of the city is
     * already built. A city whose building work has stopped and whose repair
     * income is still growing is a city that has finished growing, and that is
     * worth being able to see.
     *
     * Both are saved (extras) and both scale in a reform, so this splits the
     * same way after a reload and after a currency reform.
     */
    @Override
    protected java.util.Map<String, Double> nameOtherRevenue() {
        java.util.Map<String, Double> parts = new java.util.LinkedHashMap<>();
        double work = recognisedThisMonth - escalationThisMonth - overtimeThisMonth;
        if (Math.abs(work) > 0) parts.put("Building work recognised", work);
        if (Math.abs(escalationThisMonth) > 0) parts.put("Material escalation", escalationThisMonth);
        if (Math.abs(overtimeThisMonth) > 0) parts.put("Overtime on rushed sites", overtimeThisMonth);
        if (Math.abs(repairsThisMonth) > 0) parts.put("Repairs billed", repairsThisMonth);
        // ...and the forest it cleared, billed to Forestry (0.7.138, earnSalvageCut()).
        if (Math.abs(salvageCutThisMonth) > 0) parts.put("Salvage cut cleared", salvageCutThisMonth);
        // ...and the equipment it fitted to standing buildings (R1b, earnFitting()).
        if (Math.abs(fittingThisMonth) > 0) parts.put("Equipment fitted", fittingThisMonth);
        return parts.isEmpty() ? super.nameOtherRevenue() : parts;
    }

    @Override
    public boolean hasPlantBlock() { return false; }

    @Override
    public List<Line> ownLines(Game game) {
        Formats f = Formats.INSTANCE;
        List<Line> lines = new java.util.ArrayList<>();
        double output = game == null ? 0 : game.getConstructionOutput();
        lines.add(Line.head("The crews"));
        lines.add(Line.of("Output", f.count(output) + " pts a month"));
        lines.add(Line.of("Busy", f.pct(utilisation),
                utilisation > .95 ? Line.Tone.WARN : utilisation < .3 ? Line.Tone.WARN : Line.Tone.GOOD));
        long standing = getPostsStanding(), offered = getPostsOffered();
        if (standing > 0 && offered < standing) {
            lines.add(Line.of("Crews kept on", f.count(offered) + " of " + f.count(standing) + " posts",
                    isIdleAtCoreCrew() ? Line.Tone.WARN : Line.Tone.NONE));
        }
        // With no depot there are no posts to fill, and averageFill's 100% is its
        // empty-city default rather than a reading (0.7.20).
        lines.add(standing <= 0
                ? Line.of("Staffed", "no depot - nothing can be built", Line.Tone.MUTED)
                : Line.of("Staffed", f.pct(averageFill), averageFill < .9 ? Line.Tone.WARN : Line.Tone.NONE));
        if (standing > 0 && offered < standing) {
            lines.add(Line.note(String.format("The work ahead - the repairs and what the sites still owe - "
                    + "needs %.0f%% of the depots' crews at full staffing. They keep that over how well their posts "
                    + "fill, so the crews that come are the crews the work needs, and lay the rest off: unemployed, "
                    + "drawing EI and free to take other work, and hired back when the work returns. The core crew, "
                    + "%.0f%% of the posts, is never laid off. Staffed is the share of the posts kept on that are filled.",
                    Math.min(100, crewsNeeded * 100), IDLE_PAYROLL_FLOOR * 100)));
        }
        lines.add(Line.of("Order book", f.count(backlogPoints) + " pts",
                backlogPoints > 0 ? Line.Tone.HEAD : Line.Tone.MUTED));

        Input in = input(Good.MATERIALS);
        lines.add(Line.head("Materials"));
        lines.add(Line.of("From the city's yard", f.count(buildings == null ? 0 : buildings.getConstructionMaterials()) + " on hand"));
        if (getSalvage() > 0 || (game != null && game.getSalvageUsedThisMonth() > 0)) {
            lines.add(Line.of("From scrapped plant, its own", f.count(getSalvage()) + " on hand"
                    + (game != null && game.getSalvageUsedThisMonth() > 0
                            ? ", " + f.count(game.getSalvageUsedThisMonth()) + " built with this month" : "")));
        }
        // The month struck, as on its statement (A5, 0.7.46); the row is the
        // draws since the strike, so it is the muted line under them.
        lines.add(Line.of("Last month, as on its statement", "", Line.Tone.MUTED));
        lines.add(Line.of("Bought from the plant", drawnKnown ? f.units(rDrawnLocal, Good.MATERIALS) : "not counted yet",
                !drawnKnown ? Line.Tone.MUTED : rDrawnLocal > 0 ? Line.Tone.GOOD : Line.Tone.NONE));
        lines.add(Line.of("Imported", drawnKnown ? f.units(rDrawnImported, Good.MATERIALS) : "not counted yet",
                !drawnKnown ? Line.Tone.MUTED : rDrawnImported > 0 ? Line.Tone.WARN : Line.Tone.NONE));
        lines.add(Line.of("Since then, so far", f.units(in.boughtLocal, Good.MATERIALS) + " from the plant, "
                + f.units(in.imported, Good.MATERIALS) + " imported", Line.Tone.MUTED));
        // The screens' money form, not cash()'s digits and cents (0.7.20; Formats.amount()).
        lines.add(Line.of("Price each", f.amount(buildings == null ? 0 : buildings.getConstructionMaterialPrice())));
        lines.add(Line.of("Owed to the sites", f.units(buildings == null ? 0 : buildings.getMaterialsOwed(), Good.MATERIALS),
                Line.Tone.MUTED));
        lines.add(Line.note("The public works yard turns out " + BuildingManager.BASE_MATERIALS
                + " units a month for free and every order takes what it holds the day it is placed; "
                + "the crews buy the rest as they build, in step with the work - first out of the "
                + "material they bought from buildings being scrapped, then from the plant at "
                + "the market price, and from the world for what the plant has not got."));

        lines.add(Line.head("How it bills"));
        lines.add(Line.of("Billed but not yet earned", f.sum(unearnedRevenue)));
        if (escalationThisMonth != 0) {
            lines.add(Line.of("Material escalation", f.sum(escalationThisMonth),
                    escalationThisMonth > 0 ? Line.Tone.NONE : Line.Tone.MUTED));
        }
        lines.add(Line.of("Paid a point of work", f.amount(buildings == null ? 0 : buildings.nonMaterialPricePerPoint())
                + " beyond the material and the tax"));
        // In two layers since 0.7.21, in the mockups' words (TextLayers.dc.html):
        // the short line on the page, the rest behind its (i).
        lines.add(Line.note("Paid up front. Material is settled as the crews use it.",
                "The owner pays the whole quote when ordering: labour at today's builders' wages, "
                + "material at today's price, sales tax included. As the crews use the material, "
                + "the owner pays any rise or gets the difference back."));
        if (game != null && game.getSubsidyPaid(this) > 0) {
            lines.add(Line.of("Subsidy this month", f.sum(game.getSubsidyPaid(this)), Line.Tone.GOOD));
            lines.add(Line.note("You are keeping crews alive that the order book would not. Set on the policy screen."));
        }
        return lines;
    }

    /* ===================================================================
       SAVE
       =================================================================== */

    private double loadedWorkFill = Double.NaN;

    /** The previous period's work input, restored after the load rebuild's current wage count (RES2). */
    public void restoreLoadedWorkFill() {
        if (!Double.isNaN(loadedWorkFill)) averageFill = loadedWorkFill;
        loadedWorkFill = Double.NaN;
    }

    @Override
    protected void saveExtras(Map<String, Double> extras) {
        extras.put("unearnedRevenue", unearnedRevenue);
        extras.put("backlogPoints", backlogPoints);
        extras.put("utilisation", utilisation);
        extras.put("recognisedThisMonth", recognisedThisMonth);
        extras.put("escalationThisMonth", escalationThisMonth);
        extras.put("repairsThisMonth", repairsThisMonth);
        extras.put("salvageCost", salvageCost);
        extras.put("postsOfferedShare", postsOfferedShare);
        extras.put("crewsNeeded", crewsNeeded);
        extras.put("fillStruckOn", fillStruckOn);
        // Site work precedes the next wage count: rebuilding that count cannot replace this input.
        extras.put("workFill", averageFill);
        // ...and the overtime (0.7.22), only when there is some, so a city
        // that has rushed nothing saves what it always saved.
        if (overtimeThisMonth != 0) extras.put("overtimeThisMonth", overtimeThisMonth);
        // ...and the salvage cut's clearing (0.7.138), the same way, so its strike names it after a load.
        if (salvageCutThisMonth != 0) extras.put("salvageCutThisMonth", salvageCutThisMonth);
        // ...and the fittings' (R1b), the same way.
        if (fittingThisMonth != 0) extras.put("fittingThisMonth", fittingThisMonth);
        // ...and the foreign contractor's (FC1), the same way: a city that never met the trap saves what it always saved.
        if (foreignBook != 0) extras.put("foreignBook", foreignBook);
        // ...and the share its points were handed at (REV-FC2), with it; an older save has none and the next offer strikes one.
        if (foreignBook != 0 && !foreignBookUnpriced()) {
            extras.put("foreignBookShare", foreignBookShare);
            extras.put("foreignBookPrice", foreignBookPrice);
        }
        if (foreignPointsThisMonth != 0) extras.put("foreignPointsThisMonth", foreignPointsThisMonth);
        if (foreignBillThisMonth != 0) extras.put("foreignBillThisMonth", foreignBillThisMonth);
        // ...and FC2b's: the crews' month on the sites handed them.
        if (sitesAbroadPointsThisMonth != 0) extras.put("sitesAbroadPointsThisMonth", sitesAbroadPointsThisMonth);
        if (sitesAbroadBillThisMonth != 0) extras.put("sitesAbroadBillThisMonth", sitesAbroadBillThisMonth);
        // ...and FC2's: what the month handed him and what the builders sold abroad - flows a screen reads next month.
        if (handedAbroadThisMonth != 0) extras.put("handedAbroadThisMonth", handedAbroadThisMonth);
        if (handedSinceOffer != 0) extras.put("handedSinceOffer", handedSinceOffer);
        if (exportPointsThisMonth != 0) extras.put("exportPointsThisMonth", exportPointsThisMonth);
        if (exportReceiptsThisMonth != 0) extras.put("exportReceiptsThisMonth", exportReceiptsThisMonth);
        // ...and GDV2's: the crews' contracts abroad, which the next month delivers - a city with none saves what it always saved.
        if (contractPointsAbroad != 0) {
            extras.put("contractPointsAbroad", contractPointsAbroad);
            extras.put("contractPriceAbroad", contractPriceAbroad);
        }
        if (overtimeWages != null) {
            for (int i = 0; i < overtimeWages.length; i++) {
                if (overtimeWages[i] != 0) extras.put("overtimeWages." + i, overtimeWages[i]);
            }
        }
        // ...and the materials of the month struck (A5, 0.7.46), only when they
        // are figures (see drawnKnown): an older save has neither.
        if (drawnKnown) {
            extras.put("drawnLocal", rDrawnLocal);
            extras.put("drawnImported", rDrawnImported);
        }
    }

    @Override
    protected void restoreExtras(Map<String, Double> extras) {
        unearnedRevenue = extras.getOrDefault("unearnedRevenue", 0.0);
        backlogPoints = extras.getOrDefault("backlogPoints", 0.0);
        utilisation = extras.getOrDefault("utilisation", 1.0);
        recognisedThisMonth = extras.getOrDefault("recognisedThisMonth", 0.0);
        escalationThisMonth = extras.getOrDefault("escalationThisMonth", 0.0);
        repairsThisMonth = extras.getOrDefault("repairsThisMonth", 0.0);
        salvageCost = extras.getOrDefault("salvageCost", 0.0);
        postsOfferedShare = extras.getOrDefault("postsOfferedShare", 1.0);
        crewsNeeded = extras.getOrDefault("crewsNeeded", 1.0);
        fillStruckOn = extras.getOrDefault("fillStruckOn", 1.0);
        loadedWorkFill = extras.getOrDefault("workFill", Double.NaN);
        overtimeThisMonth = extras.getOrDefault("overtimeThisMonth", 0.0);
        salvageCutThisMonth = extras.getOrDefault("salvageCutThisMonth", 0.0);
        fittingThisMonth = extras.getOrDefault("fittingThisMonth", 0.0);
        foreignBook = extras.getOrDefault("foreignBook", 0.0);
        foreignBookShare = foreignBook > 0 ? extras.getOrDefault("foreignBookShare", Double.NaN) : 0;
        foreignBookPrice = foreignBook > 0 ? extras.getOrDefault("foreignBookPrice", Double.NaN) : 0;
        foreignPointsThisMonth = extras.getOrDefault("foreignPointsThisMonth", 0.0);
        foreignBillThisMonth = extras.getOrDefault("foreignBillThisMonth", 0.0);
        sitesAbroadPointsThisMonth = extras.getOrDefault("sitesAbroadPointsThisMonth", 0.0);
        sitesAbroadBillThisMonth = extras.getOrDefault("sitesAbroadBillThisMonth", 0.0);
        handedAbroadThisMonth = extras.getOrDefault("handedAbroadThisMonth", 0.0);
        handedSinceOffer = extras.getOrDefault("handedSinceOffer", 0.0);
        exportPointsThisMonth = extras.getOrDefault("exportPointsThisMonth", 0.0);
        exportReceiptsThisMonth = extras.getOrDefault("exportReceiptsThisMonth", 0.0);
        contractPointsAbroad = extras.getOrDefault("contractPointsAbroad", 0.0);
        contractPriceAbroad = contractPointsAbroad != 0 ? extras.getOrDefault("contractPriceAbroad", 0.0) : 0;
        overtimeWages = null;
        for (java.util.Map.Entry<String, Double> e : extras.entrySet()) {
            if (!e.getKey().startsWith("overtimeWages.")) continue;
            try {
                int i = Integer.parseInt(e.getKey().substring("overtimeWages.".length()));
                if (i < 0 || i >= 64) continue;
                if (overtimeWages == null) overtimeWages = new double[ham.citybuildersim.JobType.values().length];
                if (i < overtimeWages.length) overtimeWages[i] = e.getValue();
            } catch (NumberFormatException ignored) { }
        }
        rDrawnLocal = extras.getOrDefault("drawnLocal", 0.0);
        rDrawnImported = extras.getOrDefault("drawnImported", 0.0);
        drawnKnown = extras.containsKey("drawnLocal");
    }

    @Override
    protected void resetExtras() {
        unearnedRevenue = backlogPoints = 0;
        utilisation = 1;
        recognisedThisMonth = repairsThisMonth = salvageCost = escalationThisMonth = 0;
        fittingThisMonth = 0;
        postsOfferedShare = crewsNeeded = fillStruckOn = 1;
        loadedWorkFill = Double.NaN;
        overtimeThisMonth = 0;
        overtimeWages = null;
        foreignBook = foreignBookShare = foreignBookPrice = foreignPointsThisMonth = foreignBillThisMonth = 0;
        sitesAbroadPointsThisMonth = sitesAbroadBillThisMonth = 0;
        handedAbroadThisMonth = handedSinceOffer = exportPointsThisMonth = exportReceiptsThisMonth = 0;
        contractPointsAbroad = contractPriceAbroad = 0;
        rDrawnLocal = rDrawnImported = 0;
        drawnKnown = true;
    }

    /** Points, the utilisation and the materials struck are work, not money; the book is money. */
    @Override
    protected void redenominateExtras(double scale) {
        unearnedRevenue *= scale;
        recognisedThisMonth *= scale;
        escalationThisMonth *= scale;
        repairsThisMonth *= scale;
        fittingThisMonth *= scale;
        salvageCost *= scale;
        overtimeThisMonth *= scale;
        foreignBillThisMonth *= scale;
        sitesAbroadBillThisMonth *= scale;
        exportReceiptsThisMonth *= scale;
        // The book's price a point is money (REV-FC2, the second review): a reform that left it would bill his points
        // at the old unit's price, a thousandfold abroad from a divide by 1,000. Its share is a ratio and stays.
        foreignBookPrice *= scale;
        // The crews' contracts abroad are priced in founding dollars (GDV2), the world's money: a reform leaves them, and the rate converts them.
        if (overtimeWages != null) for (int i = 0; i < overtimeWages.length; i++) overtimeWages[i] *= scale;
    }
}
