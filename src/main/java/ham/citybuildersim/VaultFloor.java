package ham.citybuildersim;

/**
 * A floor under the vault (UX22, docs/queue/UX22.md, "Two model changes"; mockup 15): a standing order for the
 * treasury to keep N months of imports in reserves, off, 3 or 6, spending at most a share of its cash a month.
 *
 * WHY: the vault was filled by hand only, on Trade's exchange, so a city whose imports grew watched its cover
 * thin month by month until a shock found it empty. Three months of imports is the usual yardstick for reserve
 * adequacy (ForeignAccounts.importCover()'s rule of thumb, the IMF's traditional metric); the share caps what a
 * month's order may take from the treasury, so the floor is reached over months, never in one draining buy.
 *
 * The rule is buy(), struck each month beside step 57 of docs/month-order.md (Game.buyToTheFloor(), after
 * Game.settleTheEdge() has paid for the band's or the peg's dollars) through Game.payForReserves(), the money path
 * the exchange's Buy takes without Buy's decision line (the order is the decision, logged when set); the dock's "this
 * month it would buy" is Game.vaultFloorWouldBuy(), the same rule on
 * today's figures. Off by default, a new city's and an older save's (a save with no "vaultFloor" key), so the
 * month runs as it did before UX22.
 */
public final class VaultFloor {

    /** The floor's choices in months of imports: off, three (the usual rule of thumb), six; the first is off. */
    public static final int[] MONTHS_CHOICES = { 0, 3, 6 };

    /** The most of the treasury's cash the order may spend a month, its three choices: half a percent, one, two. */
    public static final double[] SHARE_CHOICES = { .005, .01, .02 };

    /** A new city's and an older save's share, the middle choice: the floor's own default when it is turned on. */
    public static final double DEFAULT_SHARE = .01;

    private int months;
    private double share = DEFAULT_SHARE;
    // What the order bought at the month's step, local money: a flow, so saved (a reloaded city cannot rebuild it).
    private double boughtThisMonth;
    private double boughtLife;

    /**
     * What the order buys this month, local money: what the vault lacks of `months` of imports, `months x
     * monthlyImports - vaultWorth` (ForeignAccounts.importCover()'s two halves, at today's rate), held to `share`
     * of the treasury's cash; nothing with the order off, nothing at or over the floor, nothing from a treasury
     * with no cash, and nothing on a figure that is not a number.
     */
    public static double buy(int months, double share, double monthlyImports, double vaultWorth, double treasuryCash) {
        if (months <= 0 || !(share > 0) || !(monthlyImports > 0) || !(treasuryCash > 0) || !Double.isFinite(vaultWorth)) return 0;
        double need = months * monthlyImports - Math.max(0, vaultWorth);
        double most = share * treasuryCash;
        double b = Math.min(need, most);
        return b > 0 && Double.isFinite(b) ? b : 0;
    }

    /** The floor in months of imports: 0 is off. */
    public int getMonths()             { return months; }
    /** True while the order stands. */
    public boolean isOn()              { return months > 0; }
    /** The most of the treasury's cash it spends a month. */
    public double getShare()           { return share; }
    /** What it bought this month, at the step. */
    public double getBoughtThisMonth() { return boughtThisMonth; }
    /** ...and since the city began. */
    public double getBoughtLife()      { return boughtLife; }

    /** Sets the order: the months held to the nearest choice at or under it (none under 0), the share to the nearest of SHARE_CHOICES. */
    void set(int months, double share) {
        int m = 0;
        for (int c : MONTHS_CHOICES) if (c <= months) m = c;
        this.months = m;
        this.share = nearestShare(share);
    }

    /** The choice of SHARE_CHOICES nearest a share; DEFAULT_SHARE for one that is not a number. */
    public static double nearestShare(double share) {
        if (!Double.isFinite(share)) return DEFAULT_SHARE;
        double best = SHARE_CHOICES[0];
        for (double c : SHARE_CHOICES) if (Math.abs(c - share) < Math.abs(best - share)) best = c;
        return best;
    }

    /** The month's top: nothing bought yet. */
    void startMonth()                  { boughtThisMonth = 0; }

    /** What the step bought. */
    void noteBought(double local) {
        if (local > 0) { boughtThisMonth += local; boughtLife += local; }
    }

    /**
     * A currency reform (Game.reformCurrency()): what it bought is local money, so it is in the new money as everything else
     * is; the months and the share are not money. WHY (REV-UX22 1): left out, the dock's "Bought since the city began" added
     * the old money to the new after a reform.
     */
    void redenominate(double scale) {
        boughtThisMonth *= scale;
        boughtLife *= scale;
    }

    /** The order and its two figures, for DataSave: {months, share, bought this month, bought since the city began}. */
    double[] toSaveArray() {
        return new double[] { months, share, boughtThisMonth, boughtLife };
    }

    /** ...and back: null (a save from before UX22) is the order off at the default share, nothing bought. */
    void restore(double[] s) {
        months = 0;
        share = DEFAULT_SHARE;
        boughtThisMonth = boughtLife = 0;
        if (s == null) return;
        if (s.length > 1) set((int) Math.round(s[0]), s[1]);
        if (s.length > 2 && s[2] > 0) boughtThisMonth = s[2];
        if (s.length > 3 && s[3] > 0) boughtLife = s[3];
    }
}
