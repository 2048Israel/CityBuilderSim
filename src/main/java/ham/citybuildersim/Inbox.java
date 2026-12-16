package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Everything the city has had to say for itself, newest first.
 *
 * WHAT THIS REPLACED
 *
 * Four red boxes that appeared in the middle of the main screen and had to be
 * dismissed before you could get on with anything. They worked - the shedding
 * banner is the reason a 4,000-month playtest stopped freezing at 660 people -
 * but they had two faults a banner cannot fix. A dismissed banner was gone: no
 * record it had ever appeared, and nothing to go back to when the player
 * changed their mind three months later. And a banner only exists on the screen
 * it was written for, so a warning raised during a fifty-month skip was
 * announced to an empty room.
 *
 * A notice does neither. It is raised by the CITY, once a month, whether
 * anybody is watching; it stays in the list after it is read; and it stays
 * after it is resolved, greyed, for two years, so "what went wrong in the
 * forties" has an answer.
 *
 * WHY THE TEXT IS BUILT HERE AND NOT ON THE SCREEN
 *
 * Because the screen is not always there. These sentences used to be built
 * inside UserInterface, which meant they could only be built while somebody was
 * looking at the main menu - so a condition that arose and passed inside a skip
 * produced no words at all. Built here, they are written the month the
 * condition is true, and the screen's only job is to draw them.
 *
 * @author Jerus
 */
public class Inbox {

    /** How long a resolved notice stays readable. Jerus asked for two years. */
    public static final int KEEP_MONTHS = 24;

    /** How long the "nowhere to build" notice stands before the wait is told again in a new one (PT1-M2): a year. */
    public static final int LANDLOCK_REPEAT_MONTHS = 12;

    /** The standing wealth band's saved key (GV1): the suffix is GovernmentView.Band's name. */
    public static final String WEALTH_BAND_PREFIX = "wealth-band:";

    /** The share of the city that can see a doctor under which the healthcare notice says so; the general care alert opens at the same line (UX3). */
    public static final double GENERAL_SAID = .9;

    /*
     * Newest LAST, because that is the order they happened in and appending is
     * the honest way to record a sequence. The screen reverses it.
     */
    private List<Notice> notices = new ArrayList<>();

    /** Every alert's story, oldest first (UX3): told by Alerts, kept KEEP_MONTHS after it settles as a notice is. */
    private List<AlertStory> stories = new ArrayList<>();

    /* ==================================================================
       THE MONTH
       ================================================================== */

    /**
     * Raise what is newly true, refresh what still is, resolve what is not.
     *
     * Called from Game.recordMonth, beside the graph history, and for the same
     * reason: both are records of a month that has finished, and both have to
     * happen whether or not a window is open.
     */
    public void takeMonth(Game game) {

        int month = game.getMonth();

        // An action refused under a reform (moneyRefused()) is told for the month it was pressed in.
        take(game, month, MONEY_REFUSED, false, "", List.of());

        take(game, month, "shedding",
                game.isConstructionShedding(),
                "Your builders are being laid off",
                sheddingBody(game));

        // The wait on ground says so again each year it lasts (PT1-M2, Jerus
        // 2026-10-12: "a notice repeated"): a year after the standing notice
        // was raised it is settled and a new one raised, dated this month,
        // with this month's sectors and ground. A month with nobody asking
        // settles it, and a wait back within that year reopens it, as dated
        // and not toasted again, so a lapse does not restart the year. The
        // rhythm is the notice's own raised month, which the save keeps with
        // the inbox.
        boolean landLocked = game.isPrivateInvestmentLandLocked();
        Notice waiting = latest("landlock");
        if (landLocked && waiting != null) {
            if (month - waiting.getRaised() >= LANDLOCK_REPEAT_MONTHS) waiting.markResolved(month);
            else if (waiting.isResolved()) waiting.reopen();
        }
        take(game, month, "landlock",
                landLocked,
                "Your businesses have nowhere to build",
                landLockBody(game));

        takeWords(game, month, "bank",
                game.getBank().isInsolvent(),
                "The bank has failed",
                bankBody(game), false);

        // The city resolved it this month (0.7.14): what happened, in the
        // log's words, read once and kept two years like any settled notice.
        TreasuryFund.Resolution resolved = game.getLastResolution();
        takeWords(game, month, "resolved",
                resolved != null && resolved.month() == month,
                "The bank failed, and the city took it over",
                resolvedBody(game, resolved), false);

        // The moneys reformed themselves at the shared date (CUR1): what
        // dropped, read once and kept like any settled notice; no choice.
        MoneyReform.Reform reformed = game.getMoneyReform().getLast();
        take(game, month, "moneys-reformed",
                reformed != null && reformed.date() && reformed.month() == month,
                "Every money was reformed",
                reformBody(game, reformed));

        // ...and a standing bank on its capital plan asks for preferred: the
        // popup Jerus asked for, answered on the Bank tab.
        takePreferred(game, month);

        // The rollover's sale that came up short at its cap (CD2): the maturity is
        // paid in full all the same, from the cash and the central bank's advances.
        List<MoneyText> rolloverShort = game.rolloverShortWords();
        takeWords(game, month, "rolloverShort",
                !rolloverShort.isEmpty(),
                "The rollover could not sell all it needed",
                rolloverShort, false);

        // ...and a sale it filled, whose tail passed the point the default cap takes (D29).
        List<MoneyText> rolloverTail = game.rolloverTailWords();
        takeWords(game, month, "rolloverTail",
                !rolloverTail.isEmpty(),
                "The rollover paid a tail to sell",
                rolloverTail, false);

        List<MoneyText> defaults = defaultsBody(game);
        takeWords(game, month, "defaults",
                !defaults.isEmpty(),
                "Businesses are going bust",
                defaults, false);

        List<String> health = healthcareBody(game);
        take(game, month, "healthcare",
                !health.isEmpty(),
                "The city is not looking after its people",
                health);

        List<MoneyText> crime = crimeBody(game);
        takeWords(game, month, "crime",
                !crime.isEmpty(),
                "Crime is running above Canada's",
                crime, false);

        // The 1918 influenza (R0b): standing for as long as it is killing, October 1918 to March 1920 in the three waves
        // CausesOfDeath gives it, and settled the month the deaths stop, like any condition.
        boolean fluKilling = game.getCausesOfDeath().getLastDeaths(CausesOfDeath.Cause.INFLUENZA) > 0;
        take(game, month, "influenza",
                fluKilling,
                "Influenza is in the city",
                fluKilling ? influenzaBody(game) : new ArrayList<>());

        // The player's hand on the queue (0.7.22): a rushed site going into
        // its third month on overtime, when a month on it starts to do LESS
        // than a normal month for more pay - said the month before, while it
        // can still be stopped - and a demolition done.
        List<String> overtime = overtimeBody(game);
        take(game, month, "overtime",
                !overtime.isEmpty(),
                "Overtime now costs more than it gains",
                overtime);

        List<MoneyText> demolished = demolishedBody(game);
        takeWords(game, month, "demolished",
                !demolished.isEmpty(),
                "A demolition is done",
                demolished, false);

        // Automatic building (0.7.73): a service below its spare margin that
        // this month's pass could not order for - the builders, the ground,
        // the budget or the player's debt limit, or nothing it could build -
        // a paragraph each, in its own words.
        List<MoneyText> autoBuild = game.getAutoBuilder().heldWords();
        takeWords(game, month, "autobuild",
                game.getAutoBuilder().isOn() && !autoBuild.isEmpty(),
                "Automatic building is held back",
                paragraphs(autoBuild), true);

        // ...and the ground it bought for its orders this month (0.7.77): which
        // offers, for what, and why those - a paragraph a purchase.
        List<MoneyText> autoLand = game.getAutoBuilder().boughtWords();
        takeWords(game, month, "autobuild-land",
                game.getAutoBuilder().isOn() && !autoLand.isEmpty(),
                "Automatic building bought land",
                paragraphs(autoLand), true);

        // ...and its asks (CD2, D30): one opened, placed or withdrawn this month, a paragraph each - what was
        // raised stays in the treasury when one is withdrawn, because the paper is sold and cannot be unsold.
        List<MoneyText> autoAsks = game.getAutoBuilder().askedWords();
        takeWords(game, month, "autobuild-ask",
                game.getAutoBuilder().isOn() && !autoAsks.isEmpty(),
                "Automatic building is raising money for an order",
                paragraphs(autoAsks), true);

        takeIslands(game, month);

        takeGold(game, month);

        takeResearch(game, month);

        takeWealth(game, month);

        // ...a load's letter on cancelled warrants (REV-FWR1 6) stands its month, then joins the settled ones.
        take(game, month, REPAIRED_AT_LOAD, false, "", List.of());

        cull(month);
    }

    /** The key of the letter a load writes when it puts right what an older version's save carried (repairedAtLoad()). */
    public static final String REPAIRED_AT_LOAD = "repaired-at-load";

    /**
     * WHAT THE LOAD PUT RIGHT (REV-FWR1 6; delta 3 6; delta 5 1): a city
     * saved by an older version held warrants on the bank past
     * Bank.WARRANT_MAX_SHARE of its shares, which the load cut back
     * (Bank.repairWarrants()), or a transfer from the fund the load reduced
     * because the save did not record the fund's value when it was calculated
     * (TreasuryFund.capPendingTransfer()), or both. The player hears it here,
     * in plain words, not only in the log, and only what happened: what was
     * reduced, from what to what, and on what figures - never that the new
     * amount is the most the fund could have owed, which an older save cannot
     * tell. The letter stands the month it was loaded in and then settles
     * (takeMonth()).
     *
     * @param cancelled the warrant shares cut, `left` those still out, `shares` the bank's in issue, `worth` what those left are worth to the city
     * @param transfer  {due, due', toRaise, toRaise', the line, the base it was worked on, what the month paid} as the load cut them, or null
     */
    public void repairedAtLoad(int month, double cancelled, double left, double shares, double worth, double[] transfer,
                               Currency currency) {
        boolean warrants = cancelled > 0;
        if (!warrants && transfer == null) return;
        MoneyText.Writer w = new MoneyText.Writer();
        StringBuilder text = new StringBuilder("This city was saved by an older version of the game");
        if (warrants) {
            text.append(String.format(", which gave the city warrants on more of the bank's shares than the rules allow. Warrants may"
                    + " cover at most %.0f%% of the bank's shares, and it has %s. So %s warrant shares were cancelled. ",
                    Bank.WARRANT_MAX_SHARE * 100, shareCount(shares), shareCount(cancelled)));
            text.append(left > 0 ? String.format("The city keeps warrants on %s shares, worth %s.", shareCount(left), w.sum(worth))
                    : "The city has no warrants left.");
        }
        if (transfer != null) {
            if (!warrants) text.append(", which could strike the fund's transfer to the treasury on warrants valued at more than the bank was worth.");
            text.append(" The old save did not record the fund's value when the transfer was calculated.");
            // ...what was reduced, from what to what, and the figures the new amount was worked on (REV-FWR1 delta 5 1).
            double share = Math.max(TreasuryFund.MAX_WITHDRAWAL_STEPS * TreasuryFund.WITHDRAWAL_STEP, TreasuryFund.IDLE_TRANSFER_SHARE);
            double base = transfer[5], paid = transfer[6];
            if (transfer[0] > transfer[1]) {
                if (transfer[1] > transfer[4]) {
                    text.append(String.format(" We reduced the amount due from %s to %s, what the fund had already paid.",
                            w.sum(transfer[0]), w.sum(transfer[1])));
                } else {
                    text.append(String.format(" We reduced the amount due from %s to %s, %.0f%% of %s, the withdrawal dial's highest"
                            + " setting.", w.sum(transfer[0]), w.sum(transfer[1]), share * 100, w.sum(base)));
                    text.append(paid > 0
                            ? String.format(" We used the %s held at load plus the %s already paid.", w.sum(Math.max(0, base - paid)), w.sum(paid))
                            : String.format(" We used the %s held at load.", w.sum(base)));
                }
            }
            // ...and the unpaid amount the month carries (toRaise), as the next month treats it (REV-FWR1 delta 6): the fund offered its
            // shares and bonds for it in the month saved, so their proceeds are in its cash; the next month pays as much of the carry
            // as that cash allows, first, and clears what is left (TreasuryFund.payTransfer()).
            if (transfer[2] > transfer[3]) {
                text.append(transfer[3] > 0
                        ? String.format(" We reduced the unpaid amount carried into next month from %s to %s. The fund will pay as much of"
                        + " that amount as its available cash allows.", w.sum(transfer[2]), w.sum(transfer[3]))
                        : " No unpaid amount carries over.");
            }
            text.append(" What the fund already paid this month stands.");
        }
        String title = warrants ? "Warrants on the bank cancelled" : "The fund's transfer reduced";
        List<MoneyText> body = List.of(w.keep(text.toString()));
        Notice live = live(REPAIRED_AT_LOAD);
        if (live != null) live.refreshWords(title, body, true, currency);
        else notices.add(new Notice(REPAIRED_AT_LOAD, title, body, month, true, currency));
    }

    /**
     * A count of shares as a letter prints it (REV-FWR1 delta 5 3): whole, with separators, from a thousand up or when it is
     * whole; under that with two decimals, so a quarter of a share cancelled reads 0.25 and not 0; under a hundredth to two
     * significant figures.
     */
    static String shareCount(double n) {
        double a = Math.abs(n);
        if (a >= 1_000 || n == Math.rint(n)) return String.format("%,.0f", n);
        if (a >= .01) return String.format("%,.2f", n);
        return String.format("%.2g", n);
    }

    /** The bank's offer of preferred, its letter taken on the offer as it stands: raised, restated, or settled once it no longer waits. */
    private void takePreferred(Game game, int month) {
        takeWords(game, month, "preferred",
                game.isPreferredOfferPending(),
                "The bank asks the city to buy its preferred shares",
                preferredBody(game), false);
    }

    /**
     * ...again at an older save's load (REV-FWR1 delta 3 6, delta 4 2): the letter the save carried was written on main's count
     * and price, and may promise warrants the room no longer has, below the cap as well as past it. Restated on the offer as it
     * now stands, or settled if none waits.
     */
    void retakePreferred(Game game, int month) { takePreferred(game, month); }

    /**
     * The government's wealth letter struck again on mended wealth (REV-FWR1 9, delta 4 2, delta 5 2): an older save's standing
     * letter was struck on main's undiluted warrants ("idle cash" on a government in debt). It is taken again as a month takes
     * it, through GovernmentView.bandFrom() with the band the letter holds: a band near its bound is kept (a SOUND letter at
     * 0.475 years stays SOUND, refreshed), one far from it, as main's idle cash on a government in debt, gives way. A new band's
     * letter is marked read: the load's own letter is the news. No standing letter, nothing: the next month sets the first.
     */
    void rebandWealth(Game game, int month) {
        Notice previous = standingWealth();
        if (previous == null) return;
        takeWealth(game, month);
        Notice current = standingWealth();
        if (current != null && current != previous) current.markRead(month);
    }

    /** The government's standing wealth letter, or null. */
    private Notice standingWealth() {
        for (int i = notices.size() - 1; i >= 0; i--) {
            Notice notice = notices.get(i);
            if (!notice.isResolved() && notice.getKey().startsWith(WEALTH_BAND_PREFIX)) return notice;
        }
        return null;
    }

    /**
     * The government's wealth band (GV1), remembered by its standing notice's
     * key. The first measured year establishes a read baseline, not a change
     * to announce. Later changes settle that notice and raise an unread one.
     * Keeping the current notice live preserves the baseline beyond the
     * resolved notices' two-year cull, including across a save and a load.
     * The notice leaves its band only once the wealth is GovernmentView.BAND_MARGIN
     * past the band's bound (GV1-R), so wealth sitting on a bound posts one
     * notice, not one a month; the held band is the standing notice's own.
     */
    private void takeWealth(Game game, int month) {
        GovernmentView view = GovernmentView.of(game);
        if (!Double.isFinite(view.wealthYears()) || view.band() == null) return;

        Notice previous = null;
        for (int i = notices.size() - 1; i >= 0; i--) {
            Notice notice = notices.get(i);
            if (!notice.isResolved() && notice.getKey().startsWith(WEALTH_BAND_PREFIX)) {
                previous = notice;
                break;
            }
        }
        GovernmentView.Band held = null;
        if (previous != null) {
            try {
                held = GovernmentView.Band.valueOf(previous.getKey().substring(WEALTH_BAND_PREFIX.length()));
            } catch (IllegalArgumentException unknown) {
                held = null;
            }
        }
        GovernmentView.Band band = GovernmentView.bandFrom(held, view.wealthYears());
        String key = WEALTH_BAND_PREFIX + band.name();
        String title = "Government wealth: " + band.label();
        List<String> body = wrapped(band == view.band()
                ? String.format("The government %s. Its wealth band is %s.",
                        GovernmentView.yearsWords(view.wealthYears()), band.label())
                : String.format("The government %s, %s by the bands. Its notice stays at %s until the wealth is %.0f%% past that band's bound.",
                        GovernmentView.yearsWords(view.wealthYears()), view.band().label(), band.label(), GovernmentView.BAND_MARGIN * 100),
                BODY_COLUMNS);
        if (previous != null && previous.getKey().equals(key)) {
            previous.refresh(title, body);
            return;
        }
        if (previous != null) previous.markResolved(month);
        Notice current = new Notice(key, title, body, month);
        if (previous == null) current.markRead(month);
        notices.add(current);
    }

    /** The influenza's notice (R0b): its dead last month and in the last twelve, and the share of the workforce off sick with it. */
    private static List<String> influenzaBody(Game game) {
        CausesOfDeath book = game.getCausesOfDeath();
        double last = book.getLastDeaths(CausesOfDeath.Cause.INFLUENZA);
        String month = last > 0 && last < .5 ? "Fewer than one modeled death this month."
                : "The 1918 influenza killed " + people(last) + " this month.";
        return wrapped(String.format("%s The 1918 influenza killed %s in the last twelve months. %.1f%% of the workforce is off sick with it."
                        + " The wave follows the historical calendar.", month,
                people(book.getYearDeaths(CausesOfDeath.Cause.INFLUENZA)),
                game.getHealth().getInfluenzaRate() * 100), BODY_COLUMNS);
    }

    /** "1 person", "41 people": a count of the dead, rounded to a whole one. */
    private static String people(double count) {
        if (count > 0 && count < .5) return "fewer than one person";
        long n = Math.round(count);
        return n == 1 ? "1 person" : String.format("%,d people", n);
    }

    /**
     * The US$'s gold dates (GD3), one condition each, keyed "gold:" and the date's name (gold:LEFT_1933, gold:PAR_1934, gold:WINDOW_1971): a city on
     * Gold has a decision to make in the month the dollar left gold, came back at its par or closed its window (Game.takeTheDollarsGoldDates() opens
     * it), and the notice stands for as long as the date is open - it is refreshed each month with where the D$ stands - and is settled the month after
     * the city answers it (or comes off gold, which closes it), like any one-off, and kept two years. A city not on Gold has none: its date never opens.
     */
    private void takeGold(Game game, int month) {
        for (ForeignAccounts.GoldEvent e : ForeignAccounts.GoldEvent.values()) {
            if (e == ForeignAccounts.GoldEvent.NONE) continue;
            boolean open = game.getGoldEvent() == e;
            takeWords(game, month, "gold:" + e.name(), open, e.words, open ? goldBody(game, e) : List.of(), true);
        }
    }

    /**
     * What a gold date's notice says, wrapped to the list's width: what the US$ did, where the D$ stands (the mint price, the centre it holds the rate
     * around and the rate itself), and the three answers by their words, answered on Policy › The currency - until the city does, it stays at its mint price.
     */
    private static List<MoneyText> goldBody(Game game, ForeignAccounts.GoldEvent e) {
        ForeignAccounts fx = game.getForeignAccounts();
        String did = switch (e) {
            case LEFT_1933 -> String.format("The US$ has left gold, and its price of gold will climb from US$%.2f to US$%.2f an ounce over the next %d months.",
                    GoldPrice.PAR_1900, GoldPrice.PAR_1934, GoldPrice.FLOAT_STEPS);
            case PAR_1934 -> String.format("The US$ is back on gold, at US$%.2f an ounce: its price of gold stays there until the window closes in 1971.", GoldPrice.PAR_1934);
            default -> "The US$'s gold window has closed: gold is no longer a fixed number of US$, and its price floats.";
        };
        Currency c = game.getCurrency();
        MoneyText.Writer w = new MoneyText.Writer();
        return List.of(MoneyText.text(did),
                w.keep(String.format("The %s stands on gold at %s an ounce, so its centre is %s to the US$ and the rate %s.",
                        c.symbol(), w.fourPlaces(fx.getMintPrice()),
                        w.fourPlaces(fx.goldCentre()), w.fourPlaces(fx.getRate()))),
                MoneyText.text(String.format("Answer on Policy › The currency: \"%s\", \"%s\" or \"%s\". Until you do, the %s stays at its mint price.",
                        ForeignAccounts.GoldChoice.STAY.words, ForeignAccounts.GoldChoice.FOLLOW.words,
                        ForeignAccounts.GoldChoice.LEAVE.words, c.symbol())));
    }

    /**
     * What the city's research found and what reached it from abroad (R3), each a one-off: raised in the month it happened, keyed
     * "found:" or "abroad:" and the discovery's code so that it is raised once, settled the month after and kept two years. "Found here" names the
     * school that researched it, how far ahead of the world the city was and what the discovery touches; "From abroad" what the world did and what
     * it touches. None in the month of a city's first day, which reports nothing that predates it, and none in a city founded the default way,
     * whose research never runs (Research.month() is not called there, and Research.idleMonth() leaves both lists empty).
     */
    private void takeResearch(Game game, int month) {
        Research research = game.getResearch();
        ResearchCatalog catalogue = ResearchCatalog.get();
        List<String> found = month > 1 ? research.foundThisMonth() : List.of();
        List<String> arrived = month > 1 ? research.arrivedThisMonth() : List.of();
        for (String code : found) {
            ResearchCatalog.Entry entry = catalogue.entry(code);
            if (entry == null) continue;
            double years = (entry.worldMonth() - month) / 12.0;
            // ...and where the field's prize went, when it has one (R4): the part to the labs that did the work and the part to the schools' grants.
            Research.Purse purse = research.purses().get(code);
            MoneyText.Writer w = new MoneyText.Writer();
            MoneyText words = w.keep(ResearchView.marked(entry, String.format("%s found it, %.1f years ahead of the world", capital(entry.field().school()), years))
                    + String.format(". It touches: %s.", entry.touches())
                    + (purse == null ? "" : " " + prizeSentence(purse, w)));
            takeWords(game, month, "found:" + code, true, "Found here: " + entry.name(), List.of(words), true);
        }
        for (String code : arrived) {
            ResearchCatalog.Entry entry = catalogue.entry(code);
            if (entry == null) continue;
            take(game, month, "abroad:" + code, true, "From abroad: " + entry.name(),
                    wrapped(String.format("The world has it now (%s). It touches: %s.", entry.dateWords(), entry.touches()), BODY_COLUMNS));
        }
        // ...and the ones raised in an earlier month are settled: they were told once.
        for (Notice notice : new ArrayList<>(notices)) {
            String key = notice.getKey();
            boolean here = key.startsWith("found:"), abroad = key.startsWith("abroad:");
            if ((!here && !abroad) || notice.isResolved()) continue;
            String code = key.substring(key.indexOf(':') + 1);
            if (!(here ? found : arrived).contains(code)) notice.markResolved(month);
        }
    }

    /**
     * Where a find's prize went (R4): "The $12.0M prize: $9.1M to the Research Labs, $2.9M to the schools' grants." A part of nothing is left out
     * ("The $12.0M prize: $12.0M to the schools' grants."). The prize is the two parts, which Research.month() splits it into.
     */
    static String prizeSentence(Research.Purse purse) {
        MoneyText.Writer w = new MoneyText.Writer();
        return w.keep(prizeSentence(purse, w)).render();
    }

    private static String prizeSentence(Research.Purse purse, MoneyText.Writer w) {
        List<String> parts = new ArrayList<>();
        if (purse.toLabs() > 0) parts.add(w.sum(purse.toLabs()) + " to the Research Labs");
        if (purse.toSchools() > 0) parts.add(w.sum(purse.toSchools()) + " to the schools' grants");
        return "The " + w.sum(purse.toLabs() + purse.toSchools()) + " prize: " + String.join(", ", parts) + ".";
    }

    /** "the Medical school" as a sentence starts it: "The Medical school". */
    private static String capital(String phrase) {
        return phrase.isEmpty() ? phrase : Character.toUpperCase(phrase.charAt(0)) + phrase.substring(1);
    }

    /**
     * The ground the city owns on landmasses no port links (ET5), a standing notice for each, key "island:" and its id: it stays
     * while the landmass is unlinked and the words in it follow what the city owns there, and it is settled the month a port links
     * the landmass. Nothing for a city that owns ground on one landmass (every generated world among them): no key is ever made.
     */
    private void takeIslands(Game game, int month) {
        Landmasses lms = game.getLandManager().getLandmasses();
        List<Integer> unlinked = lms.unlinkedIds();
        for (int id : unlinked) {
            take(game, month, LandmassView.noticeKey(id), true, LandmassView.noticeTitle(lms, id),
                    LandmassView.noticeBody(lms, id, BuildAdvice.islandLink(game, id)));
        }
        for (Notice notice : new ArrayList<>(notices)) {
            int id = LandmassView.noticeId(notice.getKey());
            if (id >= 0 && !notice.isResolved() && !unlinked.contains(id)) take(game, month, notice.getKey(), false, notice.getTitle(), notice.getBody());
        }
    }

    /* ----- a reform under an action (REV-CUR1 delta 3, A) ----- */

    /**
     * An action drawn before a reform and finished after it, refused (Game.inMoneyOf()), or input in flight when one landed, reset (REV-CUR1
     * delta 6, A): one notice, settled by the next month.
     */
    public void moneyRefused(int month) {
        take(null, month, MONEY_REFUSED, true, REFORMED_TITLE, wrapped("Nothing in the old money was sent.", BODY_COLUMNS));
    }

    /** The notice's title: what the player does next is enter the amount again, in the new money. */
    public static final String REFORMED_TITLE = "The money was reformed: amounts were reset in the new money";

    /** The refused action's notice's key. */
    static final String MONEY_REFUSED = "money-refused";

    /* ----- the autosave (UP6) ----- */

    /** The broken-skip warning (UP6b): it stands through hand saves and is settled when that city is loaded again. */
    public void autosavesPaused(int month, boolean paused, String advice) {
        take(null, month, "autosave-paused", paused, "Autosaves are off", wrapped(advice, BODY_COLUMNS));
    }

    /**
     * An autosave that could not be written whole (UP6, LB3-S), a condition notice keyed "autosave": the save failed, or it landed
     * beside a history that could not be written (an older history may remain, or there may be none). A refused attempt which
     * changed no files is a separate condition, so it cannot erase an older partial
     * warning. Only a verified full disk pair settles a warning. Told on the writer's report, not in takeMonth().
     */
    public void autosaveWritten(int month, GameFiles.Result result) {
        autosaveWritten(month, result, false);
    }

    public void autosaveWritten(int month, GameFiles.Result result, boolean verifiedPair) {
        autosaveWritten(month, result, verifiedPair, null);
    }

    /** A writer report refreshes or settles only warnings about its own actual target and founding city. */
    void autosaveWritten(int month, GameFiles.Result result, boolean verifiedPair, Notice.SaveContext context) {
        if (result.whole()) {
            if (verifiedPair) settleSaveWarnings(month, context, GameFiles.AUTOSAVE_SLOT);
            return;
        }
        String title;
        List<String> body;
        if (!result.ok && result.unchanged) {
            title = "The autosave could not be written";
            body = wrapped("Month " + month + "'s autosave could not be written: " + result.error
                    + ". This attempt changed no files. The next autosave tries again.", BODY_COLUMNS);
            takeSaveWarning(month, "autosave-attempt", title, body, context);
            return;
        }
        if (!result.ok) {
            title = "The autosave could not be written";
            body = wrapped("Month " + month + "'s autosave could not be written: " + result.error
                    + ". The save and its history may be from different months: the history is written even if the save fails. "
                    + "Check there is free disk space; the next autosave tries again.",
                    BODY_COLUMNS);
        } else {
            title = "The autosave's history could not be written";
            body = wrapped("Month " + month + "'s autosave was written, but its history could not be: " + result.historyError
                    + ". The saved city and history may be from different months. The next autosave tries again.",
                    BODY_COLUMNS);
        }
        takeSaveWarning(month, "autosave", title, body, context);
    }

    /** Avoid a full locked disk read when the completed job cannot settle any standing subject. */
    boolean needsSaveProof(Notice.SaveContext context, int slot) {
        for (Notice notice : notices) if (!notice.isResolved() && saveWarning(notice)
                && notice.repairedBy(context, slot)) return true;
        return false;
    }

    private static boolean saveWarning(Notice notice) {
        return java.util.Set.of("autosave", "autosave-attempt", "saved-history").contains(notice.getKey());
    }

    /** Multiple destinations retain separate live stories even though Alerts asks for one representative key. */
    private void takeSaveWarning(int month, String key, String title, List<String> body, Notice.SaveContext context) {
        for (int i = notices.size() - 1; i >= 0; i--) {
            Notice notice = notices.get(i);
            if (!notice.isResolved() && notice.getKey().equals(key) && java.util.Objects.equals(context, notice.saveContext())) {
                notice.refresh(title, body);
                return;
            }
        }
        notices.add(new Notice(key, title, body, month, context));
    }

    /** Optional graph availability belongs to one source pair and cannot settle a failed city write. */
    void historyAvailability(GameFiles files, int slot, DataSave city, boolean unavailable, String detail) {
        Notice.SaveContext context = Notice.SaveContext.of(files.saveFile(slot), city.getCityId());
        String key = "saved-history-unavailable";
        if (unavailable) takeSaveWarning(city.getMonth(), key, "History is not available", List.of(detail), context);
        else for (Notice notice : notices)
            if (!notice.isResolved() && notice.getKey().equals(key) && context.equals(notice.saveContext()))
                notice.markResolved(city.getMonth());
    }

    /** Availability is independent of successful current publication and never invents a history write failure. */
    void optionalAvailability(int month, List<OptionalReads.Issue> issues, Notice.SaveContext context) {
        if (issues.isEmpty()) return;
        boolean backup = issues.stream().anyMatch(issue -> issue.purpose().contains("backup"));
        boolean map = !backup && issues.stream().anyMatch(issue -> issue.purpose().equals("saved map"));
        String key = backup ? "saved-backup-unavailable" : map ? "saved-map-unavailable" : "saved-optional-graphs-unavailable";
        String subject = backup ? "The backup" : map ? "The saved map" : "Some saved graphs";
        int count = 0, first = -1;
        boolean existing = false;
        for (int i = 0; i < notices.size(); i++) {
            Notice notice = notices.get(i);
            if (!java.util.Set.of("saved-backup-unavailable", "saved-optional-graphs-unavailable", "saved-map-unavailable").contains(notice.getKey())) continue;
            if (first < 0) first = i;
            count++;
            existing |= notice.getKey().equals(key) && !notice.isResolved() && java.util.Objects.equals(context, notice.saveContext());
        }
        if (!existing && count >= 16) notices.remove(first);
        takeSaveWarning(month, key, backup ? "Backup is not available" : map ? "Saved map is not available" : "History is not available",
                wrapped(subject + " could not be read and was left unchanged.", BODY_COLUMNS), context);
    }

    /** A verified complete source pair settles every matching failure, leaving every other story unchanged. */
    private void settleSaveWarnings(int month, Notice.SaveContext context, int slot) {
        for (Notice notice : notices) if (!notice.isResolved() && saveWarning(notice)
                && notice.repairedBy(context, slot)) notice.markResolved(month);
    }

    /** Only a full source-pair read can clear a failed save; a graph reload can only raise a warning. */
    boolean savedPairLoaded(int slot, int cityMonth, String cityId, String cityToken, HistorySave history,
                            boolean historyAvailable, boolean fullPair) {
        return savedPairLoaded(slot, cityMonth, cityId, cityToken, history == null ? null : SavedHistory.of(history),
                historyAvailable && history != null && !history.isUntrusted(), fullPair, false);
    }

    boolean savedPairLoaded(int slot, int cityMonth, String cityId, String cityToken, SavedHistory.Metadata history,
                            boolean historyAvailable, boolean fullPair, boolean legacyAdopted) {
        return savedPairLoaded(slot, cityMonth, cityId, null, cityToken, history,
                historyAvailable, fullPair, legacyAdopted, null);
    }

    /** Original source metadata survives an active fork; its timeline alone decides whether the disk pair matches. */
    boolean savedPairLoaded(GameFiles files, int slot, DataSave sourceCity, SavedHistory.Metadata history,
                            boolean historyAvailable, boolean fullPair, boolean legacyAdopted) {
        String owner = sourceCity.getCityId() == null ? sourceCity.legacyCityId() : sourceCity.getCityId();
        return savedPairLoaded(slot, sourceCity.getMonth(), sourceCity.getCityId(), sourceCity.getTimelineId(),
                sourceCity.getSavePairToken(), history, historyAvailable, fullPair, legacyAdopted,
                Notice.SaveContext.of(files.saveFile(slot), owner));
    }

    private boolean savedPairLoaded(int slot, int cityMonth, String cityId, String timelineId, String cityToken,
                            SavedHistory.Metadata history, boolean historyAvailable, boolean fullPair,
                            boolean legacyAdopted, Notice.SaveContext context) {
        // A graph-only read cannot replace facts reported by an unresolved write of this pair.
        if (!fullPair && needsSaveProof(context, slot)) return false;
        Integer historyMonth = null;
        if (historyAvailable && history != null) {
            // A readable founding history has no recorded months yet; missing or damaged history proves nothing.
            historyMonth = history.lastMonth;
            if (history.axis && historyMonth == null && cityMonth == Game.FOUNDING_MONTH) historyMonth = Game.FOUNDING_MONTH;
        }
        boolean validAxis = historyAvailable && history != null && history.endsAt(cityMonth) && !history.aheadOf(cityMonth);
        boolean owned = history != null && SavedTimeline.same(cityId, timelineId, cityToken,
                history.cityId, history.timelineId, history.pairToken);
        boolean proven = validAxis && cityToken != null && cityToken.equals(history.pairToken) && owned;
        if (fullPair && legacyAdopted && validAxis && cityToken == null && history.pairToken == null) return true;
        if (!fullPair && validAxis && owned) return true;
        boolean trusted = fullPair && proven;
        String label = GameFiles.slotLabel(slot);
        String title = historyMonth == null ? label + " has no history available" : label + "'s city and history differ";
        String detail;
        if (historyAvailable && history != null && !history.ordered)
            detail = ". The history's recorded months are not in increasing order."
                    + " The original is kept before any overwrite.";
        else if (historyMonth == null)
            detail = "; no history available. The saved history is missing, unreadable, or has no recorded months.";
        else if (!owned)
            detail = ". This history could not be confirmed as this city's."
                    + " The original is kept before any overwrite.";
        else if (history.aheadOf(cityMonth))
            detail = ". The history extends past the saved city; only observations through the city's month are used."
                    + " The original is kept before any overwrite.";
        else if (historyMonth != cityMonth)
            detail = ". The saved city and history are from different months.";
        else if (cityToken != null || history.pairToken != null)
            detail = ". The saved city and history could not be confirmed as the same written pair.";
        else
            detail = ". A recorded save failure cannot be cleared from matching month numbers alone.";
        List<String> body = wrapped(label + ": city month " + cityMonth
                + (historyMonth == null ? "" : ", history month " + historyMonth) + detail, BODY_COLUMNS);
        if (trusted) settleSaveWarnings(cityMonth, context, slot);
        else takeSaveWarning(cityMonth, slot == GameFiles.AUTOSAVE_SLOT ? "autosave" : "saved-history", title, body, context);
        return trusted;
    }

    /**
     * Every city's site on overtime whose next month is its third or later
     * (ConstructionControl, B. RUSH): from the third month on a 50-hour week
     * does less than a 40-hour one and still costs 1.375 times the wages.
     */
    private static List<String> overtimeBody(Game game) {
        List<String> lines = new ArrayList<>();
        BuildingManager b = game.getBuildingManager();
        for (ConstructionControl.Rush r : b.getControl().rushes()) {
            if (!r.on || r.months < 2) continue;
            int next = r.months + 1;
            lines.add(String.format("%s: month %d on overtime next - %.2fx a normal month's work for %.3fx the wages.",
                    b.nameOfSite(r.key), next, ConstructionControl.overtimeOutput(next),
                    ConstructionControl.OVERTIME_WAGE_BILL));
        }
        if (!lines.isEmpty()) {
            lines.add("");
            lines.add("Stop the rush on the construction page to go back to a normal week.");
        }
        return lines;
    }

    /** The demolitions that finished this month: the material sold to the builders, the ground freed. */
    private static List<MoneyText> demolishedBody(Game game) {
        List<ConstructionControl.Completed> completed = game.getControlThisMonth().completed;
        if (completed.isEmpty()) return List.of();
        List<String> lines = new ArrayList<>();
        MoneyText.Writer w = new MoneyText.Writer();
        // Each site's own sale, off its event (Game.settleConstructionControl()),
        // not looked up by its building and count: two demolitions of one
        // building and count finishing in one month are two sales.
        for (ConstructionControl.Completed c : completed) {
            ConstructionControl.Demolition d = c.site();
            lines.add(String.format("%,d %s gone: %,.0f units of material to the builders for %s, %s back to the city.",
                    d.buildings, d.building, c.unitsSold(), w.sum(c.paid()), LandManager.areaWords(d.landSqFt)));
        }
        return lines.stream().map(w::keep).toList();
    }

    /**
     * One condition, this month.
     *
     * The live/not-live distinction is the whole method. A condition that is
     * true and has no live notice raises one; a condition that is true and
     * already has one refreshes its wording, because the numbers in it have
     * moved; a condition that has gone away resolves whatever was standing.
     */
    private void take(Game game, int month, String key, boolean nowTrue,
                      String title, List<String> body) {
        List<MoneyText> words = nowTrue ? body.stream().map(MoneyText::text).toList() : List.of();
        takeWords(game, month, key, nowTrue, title, words, false);
    }

    private void takeWords(Game game, int month, String key, boolean nowTrue,
                           String title, List<MoneyText> body, boolean wrapped) {
        Notice live = live(key);
        if (nowTrue) {
            Currency currency = game == null ? null : game.getCurrency();
            if (live == null) {
                notices.add(new Notice(key, title, body, month, wrapped, currency));
            } else {
                live.refreshWords(title, body, wrapped, currency);
            }
        } else if (live != null) {
            live.markResolved(month);
        }
    }

    /** Blank lines between paragraphs, kept until their amounts can be rendered and wrapped. */
    private static List<MoneyText> paragraphs(List<MoneyText> words) {
        if (words.size() < 2) return words;
        List<MoneyText> paragraphs = new ArrayList<>();
        for (MoneyText line : words) {
            if (!paragraphs.isEmpty()) paragraphs.add(MoneyText.text(""));
            paragraphs.add(line);
        }
        return paragraphs;
    }

    /** A body line's most characters (0.7.73): the measure the bodies written by hand keep, inside the list's width in its mono face. */
    static final int BODY_COLUMNS = 62;

    /** A sentence broken at spaces into lines of at most `columns` characters (a longer word on a line of its own). */
    static List<String> wrapped(String text, int columns) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > columns) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    /** Drop what has been settled longer than anybody needs to remember. */
    private void cull(int month) {
        notices.removeIf(n -> n.isResolved()
                && n.monthsSinceResolved(month) > KEEP_MONTHS);
    }

    /* ==================================================================
       READING
       ================================================================== */

    /** Newest first, which is the order the screen wants and nothing else does. */
    public List<Notice> newestFirst() {
        List<Notice> out = new ArrayList<>(notices);
        Collections.reverse(out);
        return out;
    }

    /** In the order they happened. The harnesses read this one. */
    public List<Notice> all() { return notices; }

    public int size() { return notices.size(); }

    /**
     * The one that interrupts: newest unread notice whose condition still holds.
     * Until 0.7.20 its title was the line under the envelope; since then the
     * window toasts every urgent notice once (Notice.isUrgent(); the
     * interface's TOASTS), and this one turns the envelope red and is what
     * the clock stops for when the player has asked it to.
     *
     * Null most of the time, which is the point - an inbox that always has
     * something shouting in it is an inbox nobody opens.
     */
    public Notice urgent() {
        for (int i = notices.size() - 1; i >= 0; i--) {
            if (notices.get(i).isUrgent()) return notices.get(i);
        }
        return null;
    }

    /** What goes on the envelope. Counts unread, resolved or not. */
    public int unread() {
        int n = 0;
        for (Notice notice : notices) if (!notice.isRead()) n++;
        return n;
    }

    /** What the window's toasts remember a notice by: its key and the month it was raised (PT1: here, where a harness can hold it). */
    public static String toastKey(Notice n) {
        return n.getKey() + "@" + n.getRaised() + (n.saveContext() == null ? "" : "@" + n.saveContext());
    }

    /**
     * The urgent notices not yet toasted, oldest first, each added to
     * `toasted` as it is returned: the window shows these and nothing else, so
     * a notice is toasted once. Read or settled ones are never toasted.
     */
    public List<Notice> toToast(java.util.Set<String> toasted) {
        List<Notice> out = new ArrayList<>();
        for (Notice notice : notices) {
            if (notice.isUrgent() && toasted.add(toastKey(notice))) out.add(notice);
        }
        return out;
    }

    /**
     * Every notice now in the inbox counts as toasted (PT1): what a load calls,
     * so a notice raised before the save is not toasted again at once. It stays
     * unread, and the envelope stays red.
     */
    public void markAllToasted(java.util.Set<String> toasted) {
        for (Notice notice : notices) toasted.add(toastKey(notice));
    }

    /** The newest notice for a condition, live or settled, or null if there is not one. */
    Notice latest(String key) {
        for (int i = notices.size() - 1; i >= 0; i--) {
            if (notices.get(i).getKey().equals(key)) return notices.get(i);
        }
        return null;
    }

    /** The live notice for a condition, or null if there is not one. */
    public Notice live(String key) {
        for (int i = notices.size() - 1; i >= 0; i--) {
            Notice notice = notices.get(i);
            if (notice.getKey().equals(key) && !notice.isResolved()) return notice;
        }
        return null;
    }

    public void markRead(Notice notice, int month) {
        if (notice != null) notice.markRead(month);
    }

    /* ==================================================================
       SAVE AND LOAD
       ================================================================== */

    /**
     * Takes over a loaded inbox wholesale.
     *
     * The same shape as HistorySave.restoreFrom and for the same reason: Gson
     * leaves a field alone when the JSON has no key for it, so a save written
     * before the inbox existed arrives here as null and has to come out as an
     * empty list rather than a crash. A city that loads with no notices is
     * correct - it is a city nothing had been said to yet, and next month the
     * conditions that are still true will say it again.
     */
    public void restoreFrom(List<Notice> loaded) {
        restoreFrom(loaded, null);
    }

    void restoreFrom(List<Notice> loaded, Currency currency) {
        notices = loaded == null ? new ArrayList<>() : new ArrayList<>(loaded);
        notices.removeIf(java.util.Objects::isNull);
        if (currency != null) notices.forEach(notice -> notice.useCurrency(currency));
    }

    void redenominate(double scale) {
        notices.forEach(notice -> notice.redenominate(scale));
    }

    public void reset() {
        notices = new ArrayList<>();
        stories = new ArrayList<>();
    }

    /* ==================================================================
       THE ALERTS' STORIES (UX3)

       A condition is a mark on the alert row since UX3, not a line of this
       list; what the inbox keeps of it is its story - opened, dismissed, back
       a step worse, settled, each with its month - so "what was that mark
       three months ago" has the answer a notice had.
       ================================================================== */

    /** One alert from its opening to its settling. */
    public static final class AlertStory {

        /** What a line of a story says. */
        public static final String OPENED = "opened", DISMISSED = "dismissed", BACK_WORSE = "back, worse a step",
                BACK_YEAR = "back, a year on", SETTLED = "settled";

        /** A story's most lines: an alert dismissed and back for decades keeps its opening and its newest. */
        static final int LINES = 24;

        private String kind, title;
        private List<Integer> months = new ArrayList<>();
        private List<String> said = new ArrayList<>();

        /** Gson needs it. */
        AlertStory() { }

        AlertStory(String kind, String title) {
            this.kind = kind;
            this.title = title;
        }

        /** A copy that shares nothing with this one: the autosave is written on another thread (Notice.copy). */
        AlertStory copy() {
            AlertStory c = new AlertStory(kind, title);
            c.months = months == null ? null : new ArrayList<>(months);
            c.said = said == null ? null : new ArrayList<>(said);
            return c;
        }

        public String kind()  { return kind == null ? "" : kind; }
        public String title() { return title == null ? "" : title; }

        /** How many lines it has, each with its month; the first is its opening. */
        public int size() { return months == null || said == null ? 0 : Math.min(months.size(), said.size()); }
        public int month(int i) { return months.get(i); }
        public String said(int i) { return said.get(i); }

        /** The month of its last line. */
        public int lastMonth() { return size() == 0 ? 0 : month(size() - 1); }
        public boolean isSettled() { return size() > 0 && SETTLED.equals(said(size() - 1)); }

        /** The month it opened: its first line's. */
        public int opened() { return size() == 0 ? 0 : month(0); }

        /** The month it settled, or -1 while it is open. */
        public int settled() { return isSettled() ? lastMonth() : -1; }

        private void say(int month, String what) {
            months.add(month);
            said.add(what);
            while (months.size() > LINES) {
                months.remove(1);
                said.remove(1);
            }
        }

        private void unsay(String what) {
            int last = size() - 1;
            if (last < 0 || !what.equals(said(last))) return;
            months.remove(last);
            said.remove(last);
        }
    }

    /** Every story, the one last added to first: the order the list draws. */
    public List<AlertStory> storiesNewestFirst() {
        List<AlertStory> out = new ArrayList<>(stories);
        Collections.reverse(out);
        out.sort((a, b) -> Integer.compare(b.lastMonth(), a.lastMonth()));
        return out;
    }

    /** Every story, in the order they opened: what a save keeps. */
    public List<AlertStory> stories() { return stories; }

    /* ----- what the Alerts page's History reads (UX23): counts of the record, so no screen counts them ----- */

    /** How many alerts the record holds. */
    public int recorded() { return stories.size(); }

    /** How many of them are still open: not settled. */
    public int stillOpen() {
        int n = 0;
        for (AlertStory s : stories) if (!s.isSettled()) n++;
        return n;
    }

    /** How many settled in this month or after it. */
    public int settledSince(int month) {
        int n = 0;
        for (AlertStory s : stories) if (s.isSettled() && s.settled() >= month) n++;
        return n;
    }

    /** How many are still open that opened before this month. */
    public int openBefore(int month) {
        int n = 0;
        for (AlertStory s : stories) if (!s.isSettled() && s.opened() < month) n++;
        return n;
    }

    /** The month the first alert in the record opened, or -1 where the record is empty. */
    public int firstOpened() {
        int first = -1;
        for (AlertStory s : stories) if (s.size() > 0 && (first < 0 || s.opened() < first)) first = s.opened();
        return first;
    }

    /** The newest story of a kind, or null. */
    public AlertStory story(String kind) {
        for (int i = stories.size() - 1; i >= 0; i--) if (stories.get(i).kind().equals(kind)) return stories.get(i);
        return null;
    }

    /** A line of an alert's story: OPENED begins a new one, any other is added to the kind's newest. */
    void tellAlert(String kind, String title, int month, String what) {
        AlertStory story = AlertStory.OPENED.equals(what) ? null : story(kind);
        if (story == null) {
            story = new AlertStory(kind, title);
            stories.add(story);
            if (!AlertStory.OPENED.equals(what)) story.say(month, AlertStory.OPENED);
        }
        if (title != null && !title.isEmpty()) story.title = title;
        story.say(month, what);
    }

    /** The same alert back within Alerts.SAME_MONTHS of clearing: its "settled" is taken back, and where it has no story one is opened. */
    void reopenAlert(String kind, String title, int month) {
        AlertStory story = story(kind);
        if (story == null) tellAlert(kind, title, month, AlertStory.OPENED);
        else story.unsay(AlertStory.SETTLED);
        titleAlert(kind, title);
    }

    /** The last line of a kind's story taken back, where it is this one (an undone dismissal). */
    void untellAlert(String kind, String what) {
        AlertStory story = story(kind);
        if (story != null) story.unsay(what);
    }

    /** An open alert's title as it reads now ("No ground to build on", after "Little ground to build on"). */
    void titleAlert(String kind, String title) {
        AlertStory story = story(kind);
        if (story != null && title != null && !title.isEmpty() && !story.isSettled()) story.title = title;
    }

    /** The stories settled longer ago than a notice is kept, dropped. */
    void cullStories(int month) {
        stories.removeIf(s -> s.isSettled() && month - s.lastMonth() > KEEP_MONTHS);
    }

    /** Takes over a loaded city's stories: none in a save from before the alert row. */
    public void restoreStories(List<AlertStory> loaded) {
        stories = loaded == null ? new ArrayList<>() : new ArrayList<>(loaded);
        stories.removeIf(s -> s == null || s.size() == 0);
    }

    /* ----- what the envelope and its list read (UX3): the letters, which are the notices no alert tells ----- */

    /** The letters, newest first. */
    public List<Notice> lettersNewestFirst() {
        List<Notice> out = newestFirst();
        out.removeIf(n -> !Alerts.isLetter(n));
        return out;
    }

    /** What goes on the envelope since UX3: the letters unread, settled or not. */
    public int unreadLetters() {
        int n = 0;
        for (Notice notice : notices) if (!notice.isRead() && Alerts.isLetter(notice)) n++;
        return n;
    }

    /** The newest unread letter that still stands, or null: what turns the envelope red. */
    public Notice urgentLetter() {
        for (int i = notices.size() - 1; i >= 0; i--) {
            if (notices.get(i).isUrgent() && Alerts.isLetter(notices.get(i))) return notices.get(i);
        }
        return null;
    }

    /* ==================================================================
       WHAT EACH ONE SAYS

       Lifted from the four banners in UserInterface, unchanged in wording,
       because the wording was the part that worked. What changed is where they
       are built: here, from the city, every month - rather than on a screen,
       from the city, whenever somebody happened to be looking at it.
       ================================================================== */

    private static List<String> sheddingBody(Game game) {

        List<String> lines = new ArrayList<>();
        if (!game.isConstructionShedding()) return lines;

        double capacity = game.getBuildingManager().getTotalConstructionCapacity();
        boolean covered = game.isAutoSubsidised(game.getSectors().construction());
        double lost = game.getConstructionShedPoints();

        lines.add(String.format("Construction sold %,.0f points of capacity - it has no", lost));
        lines.add("orders, so it is losing money and shrinking to fit.");
        lines.add("");
        lines.add(String.format("Capacity left:      %,.0f pts", capacity));
        lines.add(covered
                ? "Standing policy:    ON - the city covers its losses"
                : "Standing policy:    off - nothing is protecting them");
        lines.add("");
        lines.add("Everything you build runs through these crews. Once they are");
        lines.add("gone, rebuilding them is the slowest thing in the game.");
        return lines;
    }

    private static List<String> landLockBody(Game game) {

        List<String> lines = new ArrayList<>();
        if (!game.isPrivateInvestmentLandLocked()) return lines;

        java.util.Set<String> blocked = game.getLandBlockedSectors();
        double free = game.getLandManager().getAvailableSqFt();
        double used = game.getLandManager().getUtilisation() * 100;

        lines.add(blocked.size() == 1
                ? String.format("%s wants to expand and cannot -", sectorLabel(game, blocked.iterator().next()))
                : String.format("%d sectors want to expand and cannot -", blocked.size()));
        lines.add("there is no land left to build on.");
        lines.add("");
        // Each sector waiting and the ground it asked for (PT1-M2), in its own refusal's numbers.
        java.util.Map<String, String> needs = game.getLandBlockedNeeds();
        for (String key : blocked) {
            String need = needs.getOrDefault(key, "");
            lines.addAll(wrapped(sectorLabel(game, key) + (need.isEmpty() ? "" : ": " + need), BODY_COLUMNS));
        }
        lines.add("");
        lines.add("Land free:          " + LandManager.areaWords(free));
        lines.add(String.format("Land in use:        %.0f%%", used));
        // ...and (ET5) the ground the city owns that no port links, which is no room for them: named, with what links it.
        double unlinked = game.getLandManager().getUnlinkedFreeSqFt();
        if (unlinked > 0) {
            lines.addAll(wrapped(LandmassView.unlinkedWords(unlinked, game.getLandManager().getUnlinkedNames())
                    + "; only a port can be built there.", BODY_COLUMNS));
        }
        lines.add("");
        lines.add("They will keep asking every month and keep being refused,");
        lines.add("and this notice comes again each year the wait lasts.");
        lines.add("Nothing else is wrong, and nothing will fix itself.");
        return lines;
    }

    /** A sector's name from its key, as the land office's Waiting card names it (the key when there is no such sector). */
    private static String sectorLabel(Game game, String key) {
        Sector s = game.getSectors().byKey(key);
        return s == null ? key : s.label();
    }

    private static List<MoneyText> bankBody(Game game) {
        Bank bank = game.getBank();
        if (!bank.isInsolvent()) return List.of();
        List<String> lines = new ArrayList<>();
        MoneyText.Writer w = new MoneyText.Writer();

        // Since 0.7.14 nobody absorbs the hole: the bank carries it at the
        // central bank's window and waits for the city - this notice is only
        // ever live on the button, since automatic resolves it the same month.
        lines.add("It lost more than it owned, and it is frozen: no business can");
        lines.add("borrow to build or to cover a loss, the families can draw on");
        lines.add("their credit only for its interest, and the private sector");
        lines.add("has stopped building. It carries its hole at the central");
        lines.add("bank's window meanwhile, at the window's rate.");
        lines.add("");
        lines.add(String.format("To resolve it:      %s", w.sum(bank.recapitalisationNeeded())));
        lines.add(String.format("The treasury holds: %s", w.sum(game.getCash())));
        lines.add("");
        lines.add("Resolving it pays the hole and the capital to reopen, from");
        lines.add("the treasury's cash and the rest advanced by the central");
        lines.add("bank. The city takes every share; the old owners lose");
        lines.add("everything.");
        return lines.stream().map(w::keep).toList();
    }

    /** The shared date's reform (CUR1): what each money dropped, and that nothing real moved. */
    static List<String> reformBody(Game game, MoneyReform.Reform r) {
        if (r == null || !r.date()) return new ArrayList<>();
        StringBuilder s = new StringBuilder();
        s.append(CityCalendar.monthName(r.month())).append(' ').append(CityCalendar.yearOf(r.month()))
                .append(" is the shared date, every ").append(MoneyReform.EVERY_YEARS)
                .append(" years: each money dropped the zeros its prices had gained since the founding. ");
        String own = game.getCurrency().name();
        s.append(r.cityZeros() > 0
                ? "Your " + own + ": one new for " + Formats.INSTANCE.count(Math.pow(10, r.cityZeros())) + " old, now the "
                        + game.getDenomination().name(game.getCurrency()) + ". "
                : "Your " + own + " kept its unit: its prices are up less than tenfold. ");
        Integer usd = r.zeros().get(Nations.DOLLAR);
        s.append(usd != null
                ? "The US dollar: one new for " + Formats.INSTANCE.count(Math.pow(10, usd)) + " old. "
                : "The US dollar kept its unit. ");
        int others = r.zeros().size() - (usd != null ? 1 : 0);
        if (others > 0) {
            String most = null;
            for (Map.Entry<String, Integer> e : r.zeros().entrySet())
                if (!e.getKey().equals(Nations.DOLLAR) && (most == null || e.getValue() > r.zeros().get(most))) most = e.getKey();
            s.append(others).append(others == 1 ? " other money" : " other moneys").append(" reformed, the most ")
                    .append(most).append(" by ").append(Formats.INSTANCE.count(Math.pow(10, r.zeros().get(most)))).append(". ");
        }
        s.append("Nothing real changed: every price, wage, balance, debt and rate is divided by its own money's factor,"
                + " and the charts are redrawn in the new units. Settings can turn this off.");
        return wrapped(s.toString(), BODY_COLUMNS);
    }

    /** The month the city resolved the bank (0.7.14): the log's sentence, with its figures. */
    private static List<MoneyText> resolvedBody(Game game, TreasuryFund.Resolution r) {
        if (r == null || r.month() != game.getMonth()) return List.of();
        List<String> lines = new ArrayList<>();
        MoneyText.Writer w = new MoneyText.Writer();
        lines.add("The bank failed. The city took all its shares; the old owners");
        lines.add(String.format("lost everything (%s at the last price).", w.sum(r.ownersLost())));
        lines.add("");
        lines.add(String.format("The city put in:    %s", w.sum(r.paid())));
        lines.add(String.format("  from its cash     %s", w.sum(r.fromCash())));
        lines.add(String.format("  advanced by the   %s", w.sum(r.advanced())));
        lines.add("  central bank");
        lines.add(String.format("The hole:           %s", w.sum(r.shortfall())));
        lines.add(String.format("Capital to reopen:  %s", w.sum(r.exitCapital())));
        if (r.preferredCancelled() > 0) {
            lines.add(String.format("The city's preferred, %s, went with the hole.", w.sum(r.preferredCancelled())));
        }
        lines.add("");
        lines.add("It reopened the same month. Its new shares go to others, so");
        lines.add("the city's stake falls as it rebuilds.");
        return lines.stream().map(w::keep).toList();
    }

    /** The bank's offer (0.7.14): the popup's sentence, TARP's terms. */
    private static List<MoneyText> preferredBody(Game game) {
        if (!game.isPreferredOfferPending()) return List.of();
        List<String> lines = new ArrayList<>();
        MoneyText.Writer w = new MoneyText.Writer();
        Bank bank = game.getBank();
        if (!(game.preferredOfferSize() > 0)) {
            lines.add("The bank's capital is back at its target, and it asks the city");
            lines.add("for nothing this month. Its offer stands with its capital plan:");
            lines.add(String.format("%d of %d months in a row over its minimum, so far.", bank.adequateCapitalMonths(), Bank.RESTORATION_MONTHS));
            return lines.stream().map(w::keep).toList();
        }
        lines.add("The bank fell under its minimum capital and asks the city to");
        lines.add(String.format("buy %s of preferred shares: %.0f%% a year for five", w.sum(game.preferredOfferSize()),
                Bank.PREFERRED_RATE * 100));
        lines.add(String.format("years, then %.0f%%, repayable at par after three years;",
                Bank.PREFERRED_STEP_RATE * 100));
        if (game.preferredOfferWarrantValue() > 0) {
            lines.add(String.format("with warrants on %s of its shares at %s.",
                    w.sum(game.preferredOfferWarrantValue()), w.sum(game.preferredOfferStrike())));
        } else {
            lines.addAll(wrapped(game.preferredOfferNoWarrants() + ".", BODY_COLUMNS));
        }
        if (bank.preferredOfferCapped()) {
            lines.add("");
            lines.add("That is 3% of its risk-weighted assets, the most it may ask;");
            lines.add(String.format("the other %s it leaves to its own share issues.",
                    w.sum(bank.preferredOfferShortOfTarget())));
        }
        lines.add("");
        lines.add("Accept or decline it on the Bank tab. Declined, it asks again");
        lines.add("in three months while its capital plan holds.");
        return lines.stream().map(w::keep).toList();
    }

    /**
     * FIRMS GOING BUST (0.7.8). A sector defaults a slice at a time now - a
     * small flow most months wherever anybody owes much - so the notice is
     * raised only on what a player should hear about
     * (BusinessDebtManager.defaultsAreNews()): the backstop, where a whole
     * sector went under, or a sector past the default point, where half its
     * firms fail within a year. Empty otherwise, which is the common case.
     */
    private static List<MoneyText> defaultsBody(Game game) {
        BusinessDebtManager credit = game.getEconomyManager().getBusinessDebtManager();
        List<String> news = new ArrayList<>();
        for (String s : credit.sectors()) if (credit.defaultsAreNews(s)) news.add(s);
        if (news.isEmpty()) return List.of();
        List<String> lines = new ArrayList<>();
        MoneyText.Writer w = new MoneyText.Writer();

        lines.add(news.size() == 1
                ? "Firms in one sector went bust this month, and the bank"
                : String.format("Firms in %d sectors went bust this month, and the bank", news.size()));
        lines.add("wrote their loans off:");
        lines.add("");
        for (String s : news) {
            if (credit.wasRestructuredThisMonth(s)) {
                lines.add(String.format("%-16s went under whole - %s written off,", s,
                        w.sum(credit.getWrittenOffThisMonth(s))));
                double forgiven = game.getEconomyManager().getOverdraftForgivenThisMonth(s);
                lines.add(String.format("%-16s %s of unpaid bills forgiven, shut out", "", w.sum(forgiven)));
                lines.add(String.format("%-16s for %d months", "", credit.getBlockedMonths(s)));
            } else {
                lines.add(String.format("%-16s %.1f%% of its debt defaulted, %s written off", s,
                        credit.getDefaultShareThisMonth(s) * 100, w.sum(credit.getWrittenOffThisMonth(s))));
                lines.add(String.format("%-16s (%.2fx its assets now: %.0f%% of its firms fail a year)", "",
                        credit.getLeverage(s), credit.getDefaultRate(s) * 100));
            }
        }
        lines.add("");
        Bank bank = game.getBank();
        if (bank.getBranches() > 0) {
            lines.add(String.format("Of all it wrote off this month, the bank had %s", w.sum(bank.getAllowanceUsed())));
            lines.add("set aside already; the rest came out of its profit.");
            lines.add("");
        }
        lines.add("A sector keeps losing firms while it owes more than its plant");
        lines.add("can carry. It stops when it earns its way back or sheds debt.");
        return lines.stream().map(w::keep).toList();
    }

    /**
     * Crime at one and a half times Canada's rate or worse, or people the
     * police caught with no cell to hold them (2026-09-11). The reasons come
     * first, because they are the only thing that removes it - the police
     * second, and the cells third.
     */
    private static List<MoneyText> crimeBody(Game game) {
        Crime crime = game.getCrime();
        boolean high = crime.getRateVsCanada() >= CityNeeds.CRIME_RED;
        boolean unheld = crime.getNotHeld() >= CityNeeds.CELLS_YELLOW;
        if (!high && !unheld) return List.of();
        List<String> lines = new ArrayList<>();
        MoneyText.Writer w = new MoneyText.Writer();

        if (high) {
            lines.add(String.format("%,.0f crimes a year per 100,000 people - %.1f times Canada's.",
                    crime.getRatePer100k(), crime.getRateVsCanada()));
            Crime.Cause top = null;
            for (Crime.Cause c : Crime.Cause.values()) {
                if (c == Crime.Cause.NO_CAUSE) continue;
                if (top == null || crime.getCrimes(c) > crime.getCrimes(top)) top = c;
            }
            if (top != null && crime.getPressure() > 0) {
                lines.add(String.format("The biggest reason is %s: %.0f%% of it.",
                        top.label().toLowerCase(), 100 * crime.getCrimes(top) / Math.max(1e-9, crime.getCrimes())));
            }
            lines.add(String.format("Police cover %.0f%% of the city. Full coverage would take 90%% off",
                    crime.getCoverage() * 100));
            lines.add("the rest - never all of it. Only work, homes and money remove the reasons.");
            lines.add(String.format("%.1f people were killed last month; %s was stolen.",
                    crime.getKilled(), w.sum(crime.getStolen())));
            lines.add("");
        }
        if (unheld) {
            lines.add(String.format("%,.0f people the police caught had no cell to go to, so they are",
                    crime.getNotHeld()));
            lines.add("still on the street. A jail or a penitentiary holds them.");
        }
        return lines.stream().map(w::keep).toList();
    }

    /**
     * The three things healthcare is silently costing the city, when they apply.
     *
     * ONE NOTICE, UP TO FOUR PARAGRAPHS, rather than four notices - they are one
     * subject and one answer, and an inbox with four red lines in it teaches a
     * player to stop reading red lines.
     *
     * Ordered by how expensive each is right now rather than by category, so
     * whatever is actually hurting most is the first thing read. Empty when the
     * city has nothing to answer for, which is the common case in a city that
     * has built its clinics and its cemetery.
     */
    private static List<String> healthcareBody(Game game) {

        Health health = game.getHealth();
        Healthcare service = game.getHealthcare();
        BuildingManager bm = game.getBuildingManager();
        PopulationCohorts cohorts = game.getCohorts();
        double[] staffing = game.getPopulationManager().getJobFillRate();

        List<String> lines = new ArrayList<>();

        /* 1. the dead, because it is the sharpest and the cheapest to fix */
        if (service.getUnburied() > 0) {
            lines.add(String.format("%,.0f people have nowhere to be buried. It is adding %.0f",
                    service.getUnburied(), health.getUnburiedRate() * 100));
            lines.add("points to the sick rate. A cemetery or a crematorium ends it.");
            lines.add("");
        }

        /* 2. general care, which is the largest standing loss */
        double generalCover = Health.coverageOf(
                bm.getStaffedCareCapacity(CareType.GENERAL, staffing), cohorts.total());
        if (generalCover < GENERAL_SAID && cohorts.total() > 0) {
            lines.add(String.format("Only %.0f%% of the city can see a doctor, so %.0f%% of every",
                    generalCover * 100, health.getBaselineRate() * 100));
            lines.add("month's work is not done. Clinics and hospitals fix it.");
            // The long sick (2026-09-11): the same shortfall now kills.
            Sickness sickness = game.getSickness();
            double longSick = sickness.peoplePastTwoMonths(cohorts);
            if (longSick >= 1) {
                lines.add(String.format("%,.0f people have been ill for more than two months, and",
                        longSick));
                lines.add(String.format("%,.0f died of it last month. Only %.0f%% of the sick get",
                        sickness.getLastDeaths(), sickness.recoveryAt(generalCover) * 100));
                lines.add("better each month here.");
            }
            lines.add("");
        }

        /* 3. the two that kill people rather than slow them down */
        double childCover = Health.coverageOf(
                bm.getStaffedCareCapacity(CareType.CHILDCARE, staffing),
                CareType.CHILDCARE.populationServed(cohorts));
        double seniorCover = Health.coverageOf(
                bm.getStaffedCareCapacity(CareType.SENIOR, staffing),
                CareType.SENIOR.populationServed(cohorts));

        if (childCover < .5) {
            lines.add(String.format("Childcare reaches %.0f%%, so infants die at %.1fx the rate a",
                    childCover * 100,
                    Healthcare.mortalityFactor(AgeBand.BABY, childCover, .5, .5)));
            lines.add(String.format("half-served city loses - %.2f%% a year - and %.0f%% fewer",
                    AgeBand.BABY.getAnnualMortality()
                            * Healthcare.mortalityFactor(AgeBand.BABY, childCover, .5, .5) * 100,
                    (1 - Healthcare.birthFactor(childCover)
                            / Healthcare.birthFactor(1)) * 100));
            lines.add("children are born than in a city that has somewhere to put them.");
            lines.add("");
        }

        if (seniorCover < .5) {
            lines.add(String.format("Senior care reaches %.0f%%. Covering them would cut senior",
                    seniorCover * 100));
            lines.add(String.format("deaths to %.0f%% of today's and lift the homes' draw by %.0f%%.",
                    Healthcare.mortalityFactor(AgeBand.SENIOR, .5, .5, 1) * 100,
                    (Migration.seniorCarePull(1) - Migration.seniorCarePull(seniorCover)) * 100));
            lines.add("");
        }

        // Drop the trailing blank so the notice does not end in whitespace.
        if (!lines.isEmpty()) lines.remove(lines.size() - 1);
        return lines;
    }
}
