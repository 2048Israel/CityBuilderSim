package ham.citybuildersim;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.DoubleSupplier;

/**
 * The city's trade by partner: what it sold to each nation and bought of each this month and so far this year, by good, and every finished year's
 * table (batch WN3; docs/studies/spec-nations.md 6 and 8).
 *
 * <p>WHY THIS EXISTS. Until the world was a market the city traded with "the world": GoodsMarket recorded a fill with the world as its other side,
 * and no screen could say who the world was. The market (WorldMarket) now says who took the city's exports and who sold its imports
 * (allocate(), by the same fills the band is made of); the map draws the month's trade as lanes (TradeLanes), a nation's card says what it took and
 * sold this year, and City History reads the years behind. All of that is this one record, kept at the end of each month by Game (THE WORLD MARKET,
 * tallyThePartners()) from the month's own fills and draws: the values are what the trades came to (units times the price each was struck at, in the
 * city's money, thousands), split to the nations pro rata to the units the market allocated, so a nation's share of a good's value is its share of
 * the units and the nations add up to the month's trade, to the rounding. Trade with no partner - a good the world file does not model, or one with
 * no buyers or no sellers at the city's site - is kept apart (noPartnerExports(), noPartnerImports()) so the total still reconciles.
 *
 * <p>NOT THE BALANCE OF PAYMENTS' MONTH (TPF1, 2026-12-02). ForeignAccounts' exports and imports are the month the sectors'
 * statements were struck at this month's start, mostly the month before this one, and they hold the services no nation is named for;
 * these are the month just traded, goods only. Both are true, and they do not foot: TradeFoot is the bridge, to the cent.
 *
 * <p>THE BAND IS STRUCK FROM IT TOO. The month's units by good - every fill and every draw with the world on the other side (monthExportUnits(),
 * monthImportUnits()) - are what the next month's band is made of (Markets.setWorldBand()). GoodsMarket's own tally would not do: the clearing wipes
 * it of the draws made before it, and the city's fuel for its fleets and its builders' materials are all draws (a playtest city's petrol and diesel
 * imports are millions of units a month in the trades and none in the tally).
 *
 * <p>THE YEAR TURNS HERE. The first tally of a calendar year (Nations.yearOf(month)) sends the finished year's table to the history (history(),
 * rounded to cents of the city's money and hundredths of a unit, as every series kept for ever is) and starts the year empty. The history is saved in
 * the HistorySave, a list a year; the month's and the year to date in the DataSave (State), because a flow cannot be reconstructed from the state a
 * month ended in: the lanes a loaded city draws are last month's trade.
 *
 * <p>THE LANES' FLOOR (TP1). The map draws a partner only over a floor in the city's money, and the money is the record's own: each snapshot carries
 * minLane(), TradeLanes.minLane() of the price index (setPriceIndex()) and the currency's unit (setMoneyUnit()) at the tally or the reform that
 * published it, so the floor and the figures it is held against are always in the same money. A floor in absolute money (MIN_LANE alone) drifted
 * with inflation and, after a reform dividing every trade by a hundred, hid every lane.
 *
 * <p>TWO THREADS. The model's thread writes, and publishes an immutable Snapshot through a volatile at the end of every tally (close()); the
 * screen's thread reads the snapshot and never sees a half-tallied month. Everything else here is the model thread's alone.
 *
 * <p>THE CARGO TABLE (WN7). The month's tonnes are also kept by kind of cargo (Good.cargo()) and nation, a table for exports and one for imports,
 * cleared with the month and kept in the State: what CallPartners draws a ship's or a train's partner by (the map sends a boat to the nation its cargo
 * is bound for). A good that ships in no kind of cargo is in the month's tonnes by nation and in no kind. Nothing in the model's month reads it.
 */
public final class PartnerTrade {

    /** A good and a nation, and what the city sold there and bought of it over a span: units, and thousands of the city's money. Immutable. */
    public record Cell(Good good, int nation, double unitsOut, double unitsIn, double valueOut, double valueIn) { }

    /** A finished year's table, sparse: the cells of the (good, nation) pairs that traded, in good order and then nation order. Immutable. */
    public record Table(int year, List<Cell> cells) {
        public Table {
            cells = cells == null ? List.of() : List.copyOf(cells);
        }

        /** The same year and cells with every cell's money times `scale` (a currency reform, DZ1); the units, the good and the nation as they are. */
        public Table scaled(double scale) {
            List<Cell> out = new ArrayList<>(cells.size());
            for (Cell c : cells) out.add(new Cell(c.good(), c.nation(), c.unitsOut(), c.unitsIn(), c.valueOut() * scale, c.valueIn() * scale));
            return new Table(year, out);
        }
    }

    /** A good's trade with the world in a month, in its units: what the city sold abroad and what it bought. Immutable. */
    public record GoodUnits(Good good, double unitsOut, double unitsIn) { }

    /** The places a table's units are rounded to when it goes to the history: hundredths of a unit. */
    static final double HISTORY_ROUND = 100;

    /**
     * ...and its money: hundredths of a thousand at today's prices, so 100 / PriceLevel.FACTOR places at the founding's (EP1's gate review). The
     * history is read by the model (Game.cityExportPriceLevel() weights the world's prices by the year's exports by good), and a young city sells a
     * good to a nation for a thousandth of a thousand: rounded to hundredths those cells were zero or a step apart, the weights and so the terms
     * of trade and the D$ were another's, and ScaleCheck's town parted from its twin at the January of its second year.
     *
     * <p>...in the money of the day (DZ1, 2026-11-02): the grid followed the price factor and not the reform's unit, so a reformed city's history
     * rounded a hundred times coarser against its money and DenominationCheck's reformed twin parted from its plain one in the January of month 169
     * (the terms of trade). roundMoney() now rounds to this many places times the unit (setMoneyUnit()). The units (HISTORY_ROUND) are real and do
     * not change.
     */
    static final double HISTORY_ROUND_MONEY = HISTORY_ROUND / PriceLevel.FACTOR;

    /**
     * The state a save carries, plain fields (Gson matches them by name): the month last tallied by nation, with the trade that had no partner, and the
     * year to date by nation and by (good, nation). Nations are indexed from 0 (nation - 1), as the feed's are.
     */
    public static final class State {
        public int month = -1, year = -1;
        public double[] exportValue, importValue, exportTonnes, importTonnes;
        public double noPartnerExports, noPartnerImports;
        public double[] yearExportValue, yearImportValue, yearExportTonnes, yearImportTonnes;
        /**
         * The month's tonnes by kind of cargo and nation (WN7), flat: Ports.Cargo's ordinal times the nations, plus the nation less one; exports, then
         * imports. A save written before WN7 reads them null, and the month then restores with none: the first month of such a city has no partners.
         */
        public double[] cargoExportTonnes, cargoImportTonnes;
        public List<Cell> yearCells;
        /** The month's units by good, every good with trade: what the next band is struck from (GoodsMarket's own tally leaves out the draws made before the clearing). */
        public List<GoodUnits> goodUnits;
        /** The month's (good, nation) cells (UX22, monthCells()): a save from before them reads null, and that month then has none. */
        public List<Cell> monthCells;
    }

    /**
     * The month and the year as the screen's thread reads them, and the map's feed over them: every array is this snapshot's own and is never
     * written once it is published, so a reader may keep them and compare them (TradeLanes does, every frame). Money is the city's, thousands.
     * Nations are numbered from 1 and the arrays indexed by the nation less one.
     */
    public record Snapshot(int month, int year,
                           double[] exportValue, double[] importValue, double[] exportTonnes, double[] importTonnes,
                           double[][] cargoExportTonnes, double[][] cargoImportTonnes,
                           double noPartnerExports, double noPartnerImports,
                           double[] yearExportValue, double[] yearImportValue, double[] yearExportTonnes, double[] yearImportTonnes,
                           List<Cell> yearCells, List<Table> history, List<GoodUnits> goodUnits,
                           double standInLat, double standInLon, String[] names, double minLane,
                           List<Cell> monthCells) implements TradeLanes.Feed {

        /* month(), standInLat(), standInLon() and minLane() are the record's own accessors, which are the Feed's (minLane: TP1, the floor of a lane
           in the money the figures are in, struck when the snapshot is published). */

        @Override public double[] exportsByNation() { return exportValue; }

        @Override public double[] importsByNation() { return importValue; }

        @Override public TradeLanes.YearToDate yearToDate(int nation) {
            int i = nation - 1;
            if (i < 0 || i >= yearExportValue.length) return null;
            return new TradeLanes.YearToDate(yearExportValue[i], yearImportValue[i], yearExportTonnes[i], yearImportTonnes[i]);
        }

        @Override public String nameOf(int nation) {
            return names == null || nation < 1 || nation > names.length ? null : names[nation - 1];
        }

        /** How many nations the figures are of. */
        public int nations() { return exportValue.length; }

        /**
         * What the city sold the world of a good in the month last tallied, in the good's units (WN6: the Partners page marks where the city stands on a
         * good's curve by it; the live record's monthExportUnits() is the model's thread's, this snapshot's is safe from any). 0 for a good with no trade.
         */
        public double monthExportUnits(Good good) {
            for (GoodUnits u : goodUnits) if (u.good() == good) return u.unitsOut();
            return 0;
        }

        /** ...and what it bought of the world. */
        public double monthImportUnits(Good good) {
            for (GoodUnits u : goodUnits) if (u.good() == good) return u.unitsIn();
            return 0;
        }

        /**
         * The month's tonnes of one kind of cargo sold to each nation (`out`) or bought of each, indexed by the nation less one (WN7: CallPartners
         * draws a ship's or a train's partner by them). A good that ships in no kind of cargo (Good.cargo() null: check) is in the month's tonnes by
         * nation and in none of these. This snapshot's own array, never written.
         */
        public double[] cargoTonnes(Ports.Cargo c, boolean out) {
            return (out ? cargoExportTonnes : cargoImportTonnes)[c.ordinal()];
        }

        /** The month's trade with the nations, both ways together, thousands of the city's money. */
        public double monthTotal() {
            double s = 0;
            for (double v : exportValue) s += v;
            for (double v : importValue) s += v;
            return s;
        }
    }

    private final int n;

    /** The month being tallied, or -1 before the first; its figures by nation. */
    private int month = -1;
    private final double[] exportValue, importValue, exportTonnes, importTonnes;
    private double noPartnerExports, noPartnerImports;

    /** The month's tonnes by kind of cargo (Ports.Cargo's ordinal) and nation, exports and imports (WN7): each good's tonnes by nation, added to its cargo's row. */
    private final double[][] cargoExportTonnes, cargoImportTonnes;

    /** The month's world trade by good, in units: {out, in}. Only goods with trade. The model's thread's, for the band. */
    private final Map<Good, double[]> monthUnits = new EnumMap<>(Good.class);

    /** The calendar year held, or -1; its figures by nation and by (good, nation): {units out, units in, value out, value in}. */
    private int year = -1;
    private final double[] yearExportValue, yearImportValue, yearExportTonnes, yearImportTonnes;
    private final Map<Good, TreeMap<Integer, double[]>> cells = new EnumMap<>(Good.class);

    /**
     * The month's (good, nation) cells, {units out, units in, value out, value in} (UX22): what split() works out a good at a time and added only to
     * the nation's month and the year's cell, now kept beside monthUnits, cleared where the month opens and saved as goodUnits is. No figure changes.
     */
    private final Map<Good, TreeMap<Integer, double[]>> monthCellMap = new EnumMap<>(Good.class);

    /** The finished years, oldest first. */
    private final List<Table> history = new ArrayList<>();

    private double standInLat = Double.NaN, standInLon = Double.NaN;
    private String[] names;

    private volatile Snapshot published;

    /** The currency's unit as it stands now (Denomination.getUnit()): 1 until a reform, then the old money per new. Read live; never saved. */
    private DoubleSupplier moneyUnit = () -> 1;

    /** The city's price index as it stands now (PriceIndex.getIndex(): the basket against the basket at founding, 1 until it is based). Read live; never saved. */
    private DoubleSupplier priceIndex = () -> 1;

    /** A record for a world of `nations` nations: nothing tallied, no month. */
    public PartnerTrade(int nations) {
        if (nations < 1) throw new IllegalArgumentException("partner trade: " + nations + " nations");
        this.n = nations;
        exportValue = new double[n];
        importValue = new double[n];
        exportTonnes = new double[n];
        importTonnes = new double[n];
        cargoExportTonnes = new double[Ports.Cargo.values().length][n];
        cargoImportTonnes = new double[Ports.Cargo.values().length][n];
        yearExportValue = new double[n];
        yearImportValue = new double[n];
        yearExportTonnes = new double[n];
        yearImportTonnes = new double[n];
        publish();
    }

    /** How many nations. */
    public int nations() { return n; }

    /**
     * The currency's unit, read live (DZ1): the history's money is rounded to HISTORY_ROUND_MONEY places times it, so the grid is the same real size
     * in the money as it stands after a reform. Null reads 1, as does a unit that is not finite and positive.
     */
    public void setMoneyUnit(DoubleSupplier unit) {
        moneyUnit = unit == null ? () -> 1 : unit;
    }

    private double unit() {
        double u = moneyUnit.getAsDouble();
        return Double.isFinite(u) && u > 0 ? u : 1;
    }

    /**
     * The city's price index, read live (TP1): with the money's unit it is what the map's lane floor is in real terms (TradeLanes.minLane()), struck
     * into every snapshot published. Null reads 1, as does an index that is not finite and positive.
     */
    public void setPriceIndex(DoubleSupplier index) {
        priceIndex = index == null ? () -> 1 : index;
        publish();
    }

    /** The floor of a lane now, in the city's money as it stands: TradeLanes.minLane() of the price index and the unit. */
    private double minLaneNow() {
        double i = priceIndex.getAsDouble();
        return TradeLanes.minLane(Double.isFinite(i) && i > 0 ? i : 1, unit());
    }

    /**
     * Where the city stands, for a generated world's arrows at the edge of its map (TradeLanes.Feed.standInLat()), NaN for a city on the real Earth,
     * and the nations' names (index nation - 1). Set once the market is built; published with the next snapshot.
     */
    public void setPlace(double standInLat, double standInLon, String[] names) {
        this.standInLat = standInLat;
        this.standInLon = standInLon;
        this.names = names == null ? null : names.clone();
        publish();
    }

    /* =====================================================================
       THE TALLY
       ===================================================================== */

    /**
     * One good's trade with the world in a month, split to the nations: the exports by the allocation's units to each nation and the imports by its
     * units from each, the value of each side pro rata to the units (so a nation's share of the value is its share of the units), the tonnes the units
     * over `unitsPerTonne`. An allocation that gives no units to a side (null, or a good the market has no buyers or sellers of) leaves that side's
     * value with no partner. A month earlier than the one held starts a new one; the first tally of a calendar year turns the year.
     *
     * @param month         the game's month the trade is of
     * @param allocation    who took the exports and who sold the imports (WorldMarket.allocate()), or null for a good the market does not model
     * @param exportUnits   the month's exports of the good, in its units: the sum the allocation was made of, and what monthExportUnits() says next month
     * @param exportValue   ...and what they came to, thousands of the city's money
     * @param importUnits   the month's imports of the good, in its units
     * @param importValue   ...and what they came to
     * @param unitsPerTonne the good's units to the tonne, for the tonnes beside the money; 0 for none
     */
    public void tally(int month, Good good, WorldMarket.Allocation allocation, double exportUnits, double exportValue, double importUnits, double importValue,
                      double unitsPerTonne) {
        open(month);
        if (exportUnits > 0 || importUnits > 0) {
            double[] u = monthUnits.computeIfAbsent(good, g -> new double[2]);
            u[0] += Math.max(0, exportUnits);
            u[1] += Math.max(0, importUnits);
        }
        double[] to = allocation == null ? null : allocation.exportUnitsTo();
        double[] from = allocation == null ? null : allocation.importUnitsFrom();
        if (!split(good, to, exportValue, unitsPerTonne, true)) noPartnerExports += Math.max(0, exportValue);
        if (!split(good, from, importValue, unitsPerTonne, false)) noPartnerImports += Math.max(0, importValue);
    }

    /** Spreads one side of a good over the nations by units; false (and nothing kept) where the units add to nothing. */
    private boolean split(Good good, double[] units, double value, double unitsPerTonne, boolean out) {
        if (units == null || units.length != n) return false;
        double sum = 0;
        for (double u : units) if (u > 0) sum += u;
        if (!(sum > 0)) return false;
        double v = Math.max(0, value);
        double[] monthValue = out ? exportValue : importValue, monthTonnes = out ? exportTonnes : importTonnes;
        double[] yearValue = out ? yearExportValue : yearImportValue, yearTonnes = out ? yearExportTonnes : yearImportTonnes;
        TreeMap<Integer, double[]> byNation = cells.computeIfAbsent(good, g -> new TreeMap<>());
        TreeMap<Integer, double[]> monthByNation = monthCellMap.computeIfAbsent(good, g -> new TreeMap<>());
        Ports.Cargo cargo = good.cargo();
        double[] monthCargo = cargo == null ? null : (out ? cargoExportTonnes : cargoImportTonnes)[cargo.ordinal()];
        for (int i = 0; i < n; i++) {
            double u = units[i];
            if (!(u > 0)) continue;
            double share = v * u / sum;
            double tonnes = unitsPerTonne > 0 ? u / unitsPerTonne : 0;
            monthValue[i] += share;
            monthTonnes[i] += tonnes;
            if (monthCargo != null) monthCargo[i] += tonnes;
            yearValue[i] += share;
            yearTonnes[i] += tonnes;
            double[] cell = byNation.computeIfAbsent(i + 1, k -> new double[4]);
            cell[out ? 0 : 1] += u;
            cell[out ? 2 : 3] += share;
            double[] monthCell = monthByNation.computeIfAbsent(i + 1, k -> new double[4]);
            monthCell[out ? 0 : 1] += u;
            monthCell[out ? 2 : 3] += share;
        }
        return true;
    }

    /**
     * The month's tally is done: publishes the snapshot the screens read. A month with no trade at all is a month all the same (the year turns in it
     * and the figures are zero).
     */
    public void close(int month) {
        open(month);
        publish();
    }

    /** Starts a month: clears the month's figures, and turns the year first if the month is the next calendar year's. */
    private void open(int m) {
        if (m == month) return;
        int y = Nations.yearOf(m);
        if (y != year) {
            if (year >= 0) finishYear();
            year = y;
        }
        month = m;
        java.util.Arrays.fill(exportValue, 0);
        java.util.Arrays.fill(importValue, 0);
        java.util.Arrays.fill(exportTonnes, 0);
        java.util.Arrays.fill(importTonnes, 0);
        for (double[] row : cargoExportTonnes) java.util.Arrays.fill(row, 0);
        for (double[] row : cargoImportTonnes) java.util.Arrays.fill(row, 0);
        noPartnerExports = noPartnerImports = 0;
        monthUnits.clear();
        monthCellMap.clear();
    }

    /**
     * What the city sold the world of a good in the month last tallied, in its units: every fill and every draw of the month, the draws made before the
     * clearing too (GoodsMarket's own tally wipes those at the clearing: the fleets' fuel and the builders' materials are all draws). The band of the month
     * after is struck from this (Game, THE WORLD MARKET). 0 for a good with no trade, and before the first month.
     */
    public double monthExportUnits(Good good) {
        double[] u = monthUnits.get(good);
        return u == null ? 0 : u[0];
    }

    /** ...and what it bought of the world. */
    public double monthImportUnits(Good good) {
        double[] u = monthUnits.get(good);
        return u == null ? 0 : u[1];
    }

    /** Sends the year held to the history, rounded, and starts the next empty. */
    private void finishYear() {
        history.add(new Table(year, cellList(true)));
        cells.clear();
        java.util.Arrays.fill(yearExportValue, 0);
        java.util.Arrays.fill(yearImportValue, 0);
        java.util.Arrays.fill(yearExportTonnes, 0);
        java.util.Arrays.fill(yearImportTonnes, 0);
    }

    /** The year's cells in good order and then nation order, rounded for the history or exact for the state. */
    private List<Cell> cellList(boolean rounded) {
        return cellList(cells, rounded);
    }

    /** ...of either map: the year's or the month's (UX22). */
    private List<Cell> cellList(Map<Good, TreeMap<Integer, double[]>> cells, boolean rounded) {
        List<Cell> out = new ArrayList<>();
        for (Map.Entry<Good, TreeMap<Integer, double[]>> g : cells.entrySet()) {
            for (Map.Entry<Integer, double[]> e : g.getValue().entrySet()) {
                double[] c = e.getValue();
                out.add(rounded
                        ? new Cell(g.getKey(), e.getKey(), round(c[0]), round(c[1]), roundMoney(c[2]), roundMoney(c[3]))
                        : new Cell(g.getKey(), e.getKey(), c[0], c[1], c[2], c[3]));
            }
        }
        return out;
    }

    private static double round(double v) { return Math.round(v * HISTORY_ROUND) / HISTORY_ROUND; }

    /** Rounded to HISTORY_ROUND_MONEY places times the unit: hundredths of a thousand at today's prices, in the city's money as it stands now (DZ1). */
    private double roundMoney(double v) {
        double places = HISTORY_ROUND_MONEY * unit();
        return Math.round(v * places) / places;
    }

    /* =====================================================================
       READS - the snapshot, and the history
       ===================================================================== */

    /** The snapshot the screens read: the last month closed, whole, immutable. Safe from any thread. */
    public Snapshot snapshot() { return published; }

    /**
     * The month's (good, nation) cells (UX22, docs/queue/UX22.md, The figures): the month last closed, as the snapshot published it, in good
     * order and then nation order; each nation's cells add to its month's value both ways, as split() spread them. Empty before the first month.
     */
    public List<Cell> monthCells() {
        Snapshot s = published;
        return s == null ? List.of() : s.monthCells();
    }

    /** The finished years, oldest first, as a copy; the model's thread. */
    public List<Table> history() { return List.copyOf(history); }

    /** How many years the history holds. */
    public int yearsFinished() { return history.size(); }

    /** The month last tallied, or -1. */
    public int month() { return month; }

    /** The calendar year held, or -1. */
    public int year() { return year; }

    private void publish() {
        published = new Snapshot(month, year,
                exportValue.clone(), importValue.clone(), exportTonnes.clone(), importTonnes.clone(),
                copy(cargoExportTonnes), copy(cargoImportTonnes),
                noPartnerExports, noPartnerImports,
                yearExportValue.clone(), yearImportValue.clone(), yearExportTonnes.clone(), yearImportTonnes.clone(),
                List.copyOf(cellList(false)), List.copyOf(history), unitsByGood(),
                standInLat, standInLon, names, minLaneNow(),
                List.copyOf(cellList(monthCellMap, false)));
    }

    /** The month's units by good as the snapshot keeps them, in good order. */
    private List<GoodUnits> unitsByGood() {
        List<GoodUnits> out = new ArrayList<>(monthUnits.size());
        for (Map.Entry<Good, double[]> e : monthUnits.entrySet()) out.add(new GoodUnits(e.getKey(), e.getValue()[0], e.getValue()[1]));
        return List.copyOf(out);
    }

    private static double[][] copy(double[][] a) {
        double[][] out = new double[a.length][];
        for (int i = 0; i < a.length; i++) out[i] = a[i].clone();
        return out;
    }

    /* =====================================================================
       THE SAVE
       ===================================================================== */

    /** What a save keeps, fresh arrays and a fresh list: nothing here is shared with the model. */
    public State toState() {
        State s = new State();
        s.month = month;
        s.year = year;
        s.exportValue = exportValue.clone();
        s.importValue = importValue.clone();
        s.exportTonnes = exportTonnes.clone();
        s.importTonnes = importTonnes.clone();
        s.cargoExportTonnes = flat(cargoExportTonnes);
        s.cargoImportTonnes = flat(cargoImportTonnes);
        s.noPartnerExports = noPartnerExports;
        s.noPartnerImports = noPartnerImports;
        s.yearExportValue = yearExportValue.clone();
        s.yearImportValue = yearImportValue.clone();
        s.yearExportTonnes = yearExportTonnes.clone();
        s.yearImportTonnes = yearImportTonnes.clone();
        s.yearCells = cellList(false);
        s.goodUnits = new ArrayList<>();
        for (Map.Entry<Good, double[]> e : monthUnits.entrySet()) s.goodUnits.add(new GoodUnits(e.getKey(), e.getValue()[0], e.getValue()[1]));
        s.monthCells = cellList(monthCellMap, false);
        return s;
    }

    private static double[] flat(double[][] a) {
        int n = a.length == 0 ? 0 : a[0].length;
        double[] out = new double[a.length * n];
        for (int i = 0; i < a.length; i++) System.arraycopy(a[i], 0, out, i * n, n);
        return out;
    }

    /** The flat table back into its rows; zeros where the save has none (an older save: Gson leaves the key null), or has it the wrong length or not a number. */
    private void unflat(double[] flat, double[][] rows) {
        boolean ok = flat != null && flat.length == rows.length * n;
        if (ok) for (double v : flat) ok &= Double.isFinite(v) && v >= 0;
        for (int i = 0; i < rows.length; i++) {
            if (ok) System.arraycopy(flat, i * n, rows[i], 0, n);
            else java.util.Arrays.fill(rows[i], 0);
        }
    }

    /**
     * Puts a saved month and year back and publishes them. False, and nothing changed, where the state is not this world's (another file's nations)
     * or holds a figure that is not a number; the record then starts as a new city's.
     */
    public boolean restore(State s) {
        if (s == null || !sized(s.exportValue) || !sized(s.importValue) || !sized(s.exportTonnes) || !sized(s.importTonnes)
                || !sized(s.yearExportValue) || !sized(s.yearImportValue) || !sized(s.yearExportTonnes) || !sized(s.yearImportTonnes)
                || !(s.noPartnerExports >= 0) || !(s.noPartnerImports >= 0) || !Double.isFinite(s.noPartnerExports) || !Double.isFinite(s.noPartnerImports)) {
            return false;
        }
        month = s.month;
        year = s.year;
        System.arraycopy(s.exportValue, 0, exportValue, 0, n);
        System.arraycopy(s.importValue, 0, importValue, 0, n);
        System.arraycopy(s.exportTonnes, 0, exportTonnes, 0, n);
        System.arraycopy(s.importTonnes, 0, importTonnes, 0, n);
        unflat(s.cargoExportTonnes, cargoExportTonnes);
        unflat(s.cargoImportTonnes, cargoImportTonnes);
        noPartnerExports = s.noPartnerExports;
        noPartnerImports = s.noPartnerImports;
        System.arraycopy(s.yearExportValue, 0, yearExportValue, 0, n);
        System.arraycopy(s.yearImportValue, 0, yearImportValue, 0, n);
        System.arraycopy(s.yearExportTonnes, 0, yearExportTonnes, 0, n);
        System.arraycopy(s.yearImportTonnes, 0, yearImportTonnes, 0, n);
        cells.clear();
        if (s.yearCells != null) {
            for (Cell c : s.yearCells) {
                if (c == null || c.good() == null || c.nation() < 1 || c.nation() > n) continue;
                cells.computeIfAbsent(c.good(), g -> new TreeMap<>())
                        .put(c.nation(), new double[] { c.unitsOut(), c.unitsIn(), c.valueOut(), c.valueIn() });
            }
        }
        monthUnits.clear();
        if (s.goodUnits != null) {
            for (GoodUnits u : s.goodUnits) {
                if (u == null || u.good() == null || !(u.unitsOut() >= 0) || !(u.unitsIn() >= 0) || !Double.isFinite(u.unitsOut()) || !Double.isFinite(u.unitsIn())) continue;
                monthUnits.put(u.good(), new double[] { u.unitsOut(), u.unitsIn() });
            }
        }
        monthCellMap.clear();
        if (s.monthCells != null) {
            for (Cell c : s.monthCells) {
                if (c == null || c.good() == null || c.nation() < 1 || c.nation() > n) continue;
                monthCellMap.computeIfAbsent(c.good(), g -> new TreeMap<>())
                        .put(c.nation(), new double[] { c.unitsOut(), c.unitsIn(), c.valueOut(), c.valueIn() });
            }
        }
        publish();
        return true;
    }

    /** Puts the finished years back (HistorySave) and publishes. Cells of a good this build does not know, or a nation this world lacks, are dropped. */
    public void restoreHistory(List<Table> years) {
        history.clear();
        if (years != null) {
            for (Table t : years) {
                if (t == null) continue;
                List<Cell> kept = new ArrayList<>();
                for (Cell c : t.cells()) if (c != null && c.good() != null && c.nation() >= 1 && c.nation() <= n) kept.add(c);
                history.add(new Table(t.year(), kept));
            }
        }
        publish();
    }

    /**
     * A currency reform (DZ1): every money figure of the record times `scale` - the month's and the year's by nation, the trade with no partner, each
     * cell's value out and in, and every finished year's table - then publishes. Tonnes, units and the cargo rows are not money and stay. A scale
     * that is not finite and positive does nothing.
     *
     * <p>WHY. Game.reformCurrency() divided every money figure of the city but this one: the year held and the years behind it stayed in the old
     * unit, and Game.cityExportPriceLevel() and tradeByNation() weigh the world's prices by them, so a reform in mid-year weighed one year's exports
     * in two units and the reformed twin's terms of trade, and so its D$, parted from the plain one's.
     */
    public void redenominate(double scale) {
        if (!Double.isFinite(scale) || !(scale > 0)) return;
        for (int i = 0; i < n; i++) {
            exportValue[i] *= scale;
            importValue[i] *= scale;
            yearExportValue[i] *= scale;
            yearImportValue[i] *= scale;
        }
        noPartnerExports *= scale;
        noPartnerImports *= scale;
        for (TreeMap<Integer, double[]> byNation : cells.values()) {
            for (double[] cell : byNation.values()) {
                cell[2] *= scale;
                cell[3] *= scale;
            }
        }
        for (TreeMap<Integer, double[]> byNation : monthCellMap.values()) {
            for (double[] cell : byNation.values()) {
                cell[2] *= scale;
                cell[3] *= scale;
            }
        }
        history.replaceAll(t -> t.scaled(scale));
        publish();
    }

    private boolean sized(double[] a) {
        if (a == null || a.length != n) return false;
        for (double v : a) if (!Double.isFinite(v)) return false;
        return true;
    }
}
