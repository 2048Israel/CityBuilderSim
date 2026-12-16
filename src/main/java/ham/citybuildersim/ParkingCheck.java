package ham.citybuildersim;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ham.citybuildersim.sectors.RealEstate;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;
import java.util.function.ToDoubleFunction;

/**
 * The aggregate parking model: pools, rights, leases and their bills (RES4, slice 1: the model's own sections, each on
 * a synthetic fixture built from the recipes; no Game).
 *
 * WHAT THIS HAS TO PROVE (sections 1-9, the model on synthetic fixtures; sections 10-17 follow):
 *
 *   1. THE DOOR'S ARITHMETIC IS THE BINOMIAL ONE, fractional households included: the bays a door's households use of
 *      their own and the bays they need from the pool equal an enumeration of every car subset, and a car added to a door
 *      needs a bay with the probability the difference of two such expectations says.
 *   2. THE CAPITAL IS EXACT: a form's homes plus its optional parking are its whole structure and land, a fully
 *      included form (C14) has no optional capital, and per bay the optional capital reproduces the study's reference
 *      ratio (C06 against C10: the catalogue's own anchors, 109 and 338).
 *   3. PRIVATE, INCLUDED, OPTIONAL AND EXTRA BAYS BILL AS THEY ARE: a home's own bay bills nothing, an included right
 *      bills nothing, a home with no bay bills its cars at the pool's ask, a second household on an included door
 *      bills the car past the right. A partial title transfer moves the rights atomically.
 *   4. THE RESERVATION STANDS UNUSED: included rights are reserved whether the cars come or not, and a household with no
 *      car brings no bill: S = I + L + V with L zero.
 *   5. A POOL FILLS AND EMPTIES: low demand leaves vacancy and leases every funded need, high demand fills it to its last bay,
 *      the excess is shared pro rata whatever order the needs came in and is counted, never leased; a ask the households
 *      cannot pay and a pool with nothing to let are counted apart; the ask walks up under high demand and down under low.
 *   6. FRACTIONS CONSERVE: leases of a fraction of a door, households per door and car probabilities that are not whole
 *      numbers sum exactly to the pool's lettings, and S = I + L + V with every term nonnegative.
 *   7. INCUMBENTS KEEP THEIR BAYS over a newcomer, a pool that shrank cuts them pro rata, and a household route moves bays and
 *      bills along with the households, totals unchanged.
 *   8. THE COMMON POOL: a facility moves to its common account in parts that never pass the whole; the account takes its share
 *      of the receipts, pays its share of the carry as far as its cash goes and owes the rest; Real Estate books the rest.
 *   9. A SAVE ROUND TRIPS BIT FOR BIT, and a corrupt snapshot is refused with the old state intact.
 *
 * RES4, slice 3: the same model in a played city (sections 10-17, each on a city of its own, a today's village with apartments built
 * in it and its households held at the cars a section states, since a village's own cars come slowly):
 *
 *  10. THE MONTH'S BOOKS CLOSE: S = I + L + V and every term nonnegative each month for twelve, the money audits exact, Real Estate's
 *      parkingLet is the struck share of the bills the households paid, and the households were billed what was struck.
 *  11. THE COMMON POOL SETTLES THROUGH THE GAME: the transfer's own month bills at the share struck before it, the account takes
 *      billedShare x the receipts and pays the carry share as far as its cash goes, Real Estate banks the recovered carry as upkeep
 *      sold at its next strike, the audit has the ParkingCommon line, and the books stay exact.
 *  12. CONSTRUCTION: a stack on site adds no supply, completion adds exactly n x sharedParking, retirement trims by k x sharedParking
 *      and no lease is left past the trimmed lettable.
 *  13. A SHORTAGE DELETES NO CAR: cars past the lettable bays are counted unserved, split into full pool, priced out and no supply.
 *  14. A PARTIAL TRANSFER OF TITLES moves the included rights with them, and the pool's I is unchanged.
 *  15. THE PROJECT'S CARRY IS ALLOCATED ONCE: the pool carries phi of it, the homes the rest.
 *  16. A RELOAD continues to the bit, and an older save with no parking loads empty and strikes its leases afresh.
 *  17. MEASUREMENTS, written to target/RES4-parking-report.md: the recipes, a 36-month city, the fee sensitivity and full occupancy.
 *  18. A BAY BOOKED ON A CELL WITH NO HOUSEHOLDS LEFT is unsettled rent, whole (REV-RES4): the cell held a lease at the clearing and
 *      its households fell to exactly none before the settlement; Real Estate books its share of the whole bill regardless.
 *  19. THE COMMON ACCOUNTS EARN THE BANK'S INTEREST, PRO RATA TO THEIR CASH (REV-RES4 4): credited to each pool in proportion to what it
 *      holds, recorded per pool as the month's figure, reset in a month that pays none, saved, redenominated and refused when not finite.
 *  20. A TRUST ACCOUNT IS A BANK DEPOSIT (REV-RES4 4), not Real Estate's cash to spend: the sector deposits, M2 and the bank's own base
 *      carry it, and the interest the bank pays on the sectors' deposits is conserved between the sectors' tills and the accounts, split
 *      at the base the bank charged it on, none of the accounts' share going to Real Estate.
 *  21. THE SAVE SCALES (ScaleCheck.scale(), the study's copy at K times): the copy loads with its parking accepted, the pools' bays, bills, cash
 *      and cars, the leases, the cars counted by reason and the month's parking billed are K times, the asks, shares and the next car's fee are
 *      the city's own, and each pool's receipts are still exactly its scaled leases' bills.
 *  22. A CELL'S BILL IS ITS LEASES' BILLS, READ BARE (KT4): billFor() reads sums struck once a list of leases, and after everything that puts
 *      another list in force - a month's allocation, a snapshot, none, a reset, a redenomination - every cell reads, to the bit, what a scan of
 *      the leases in force adds up to. A played city's every household cell does too, each month (section 10).
 *
 * Every fixture CAUSES its condition: the cars come from the probability handed to door(), the full pool from needs that pass
 * its lettable bays, the shortage from a pool with nothing to let.
 */
public class ParkingCheck {

    static int fails = 0;
    /** The checks made so far: each section says how many it made. */
    static int checks = 0;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        System.out.printf("%-92s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double actual, double expected, double tol) {
        checks++;
        boolean ok = Math.abs(actual - expected) <= Math.max(tol, Math.abs(expected) * tol);
        if (!ok) fails++;
        System.out.printf("%-92s %s  %.9g against %.9g%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    static boolean near(double a, double b) { return Math.abs(a - b) <= 1e-9 * Math.max(1, Math.abs(b)); }

    static boolean refused(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException | IllegalStateException e) { return true; }
    }

    interface Section { void run() throws Exception; }

    /** A section that throws is a FAIL, and the next one still runs. */
    static void section(String title, Section s) {
        System.out.println("--- " + title + " ---");
        int before = checks;
        try { s.run(); }
        catch (Throwable e) {
            fails++;
            System.out.println("FAIL  " + title + " threw " + e);
            for (int i = 0; i < Math.min(8, e.getStackTrace().length); i++) System.out.println("        at " + e.getStackTrace()[i]);
        }
        System.out.println("    (" + (checks - before) + " checks in this section)");
    }

    // ---------------------------------------------------------------- fixtures

    /** A structure's capital and its land, in the model's money: every form's partition is taken at this scale. */
    static final double STRUCTURE = 1e6, LAND = 2e5;
    /** A budget no ask passes: the households that can pay whatever the pool asks. */
    static final double RICH = 1e12;
    /** The catalogue's $m figures are printed to three decimals (5.600 on 47.988): a relative miss of 1e-4 is inside what it states. */
    static final double CATALOGUE = 1e-4;

    static HousingForms.Form form(String code) {
        return HousingForms.ALL.stream().filter(f -> f.code().equals(code)).findFirst().orElseThrow();
    }
    static HousingRecipe.Dwelling dwelling(String code, String id) {
        return form(code).recipe().mix().stream().filter(d -> d.id().equals(id)).findFirst().orElseThrow();
    }
    static HousingInventory.Key key(String code, String dwelling) { return new HousingInventory.Key(form(code).id(), dwelling); }

    /** The stock rows of these forms, this many standing structures of each. */
    static List<HousingInventory.Stock> stock(long structures, String... codes) {
        List<HousingInventory.Stock> rows = new ArrayList<>();
        for (String code : codes) {
            HousingForms.Form f = form(code);
            for (HousingRecipe.Dwelling d : f.recipe().mix())
                rows.add(new HousingInventory.Stock(new HousingInventory.Key(f.id(), d.id()), f.recipe(), d, structures, 0));
        }
        return rows;
    }

    static final IntFunction<Parking.Capital> CAPS = id -> {
        HousingForms.Form f = HousingForms.of(id);
        return f == null ? null : Parking.capital(f, STRUCTURE, LAND);
    };
    static final IntToDoubleFunction NO_CARRY = id -> 0;

    static Parking.Need need(String cell, String code, String dw, double count, double households, double p, double slack) {
        return Parking.needOf(cell, key(code, dw), dwelling(code, dw), count, households, p, slack);
    }

    static void alloc(Parking par, List<HousingInventory.Stock> stock, List<Parking.Need> needs, List<Parking.Lease> incumbents, int month) {
        par.allocate(stock, CAPS, NO_CARRY, needs, incumbents, month);
    }

    static double anchorOf(String code) {
        return Parking.capital(form(code), STRUCTURE, LAND).perBay() * RealEstate.LANDLORD_YIELD / 12;
    }

    static double bays(Parking par, String cell) {
        double sum = 0;
        for (Parking.Lease l : par.leases()) if (l.cell().equals(cell)) sum += l.bays();
        return sum;
    }

    // ---------------------------------------------------------------- brute force

    /** Every car subset of k households, weighted: the definition the model's binomial sums must equal. */
    static double[] bruteExact(int k, double p, double ePrivate, double eIncluded) {
        double used = 0, included = 0, need = 0;
        for (int mask = 0; mask < (1 << k); mask++) {
            int x = Integer.bitCount(mask);
            double pr = Math.pow(p, x) * Math.pow(1 - p, k - x);
            used += pr * Math.min(x, ePrivate);
            included += pr * Math.min(Math.max(x - ePrivate, 0), eIncluded);
            need += pr * Math.max(x - ePrivate - eIncluded, 0);
        }
        return new double[] {used, included, need};
    }

    static double[] brute(double m, double p, double ePrivate, double eIncluded) {
        if (m < 1) m = 1;
        int k = (int) Math.floor(m);
        double f = m - k;
        double[] a = bruteExact(k, p, ePrivate, eIncluded);
        if (f <= 0) return a;
        double[] b = bruteExact(k + 1, p, ePrivate, eIncluded);
        return new double[] {a[0] * (1 - f) + b[0] * f, a[1] * (1 - f) + b[1] * f, a[2] * (1 - f) + b[2] * f};
    }

    static double bruteAddedExact(int k, double p, double e) {
        double with = 0, without = 0;
        for (int mask = 0; mask < (1 << k); mask++) {
            int x = Integer.bitCount(mask);
            double pr = Math.pow(p, x) * Math.pow(1 - p, k - x);
            with += pr * Math.max(x + 1 - e, 0);
            without += pr * Math.max(x - e, 0);
        }
        return with - without;
    }

    static double bruteAdded(double m, double p, double e) {
        double n = Math.max(m, 1) - 1;
        int k = (int) Math.floor(n);
        double f = n - k;
        double a = bruteAddedExact(k, p, e);
        return f > 0 ? a * (1 - f) + bruteAddedExact(k + 1, p, e) * f : a;
    }

    // ---------------------------------------------------------------- main

    public static void main(String[] args) {
        section("1. door() and addedCarNeed() against every car subset", ParkingCheck::doors);
        section("2. exact capital, and the study's reference anchors", ParkingCheck::capitals);
        section("3. private, included, optional and extra bays bill as they are", ParkingCheck::billing);
        section("4. an unused reservation stands, a household with no car bills nothing", ParkingCheck::reservation);
        section("5. a full pool and an empty one, low demand and high", ParkingCheck::fullAndEmpty);
        section("6. fractional quantities conserve, S = I + L + V", ParkingCheck::fractions);
        section("7. incumbents keep their bays, a route carries them", ParkingCheck::incumbents);
        section("8. the common pool", ParkingCheck::common);
        section("9. a save round trips, a corrupt one is refused", ParkingCheck::saves);
        section("10. a played city with leases: S = I + L + V, the audits, Real Estate's parkingLet, the bills paid", ParkingCheck::played);
        section("11. the common pool through a real settlement", ParkingCheck::commonPool);
        section("12. construction: on site adds no supply, completion adds exactly, retirement trims", ParkingCheck::construction);
        section("13. a shortage deletes no car and is counted by reason", ParkingCheck::shortage);
        section("14. a partial transfer of rights moves the included rights with the titles", ParkingCheck::titles);
        section("15. the project's carry is allocated once, to the homes and to the parking facility", ParkingCheck::allocated);
        section("16. a reload, and an old save with no parking", ParkingCheck::reload);
        section("17. measurements (target/RES4-parking-report.md)", ParkingCheck::measurements);
        section("18. a bay booked on a cell with no households left at the settlement is unsettled rent, whole", ParkingCheck::emptyCell);
        section("19. the common accounts earn the bank's interest pro rata to their cash, and a month that pays none leaves none", ParkingCheck::trustInterest);
        section("20. a trust account is a bank deposit: in the sector deposits, M2 and the bank's base, its interest conserved", ParkingCheck::trustDeposits);
        section("21. a city with parking, its save scaled K times by the study's method: the copy loads and its pools, leases and bills are K times", ParkingCheck::scaled);
        section("22. a cell's bill is what a bare scan of the leases in force adds up to, to the bit, whatever put them in force", ParkingCheck::bareBills);
        System.out.println();
        if (fails == 0) {
            System.out.println("A bay is let to who needs it, billed at the pool's ask, and counted wherever it goes.");
        } else {
            System.out.println(fails + " check(s) failed.");
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- 1

    static void doors() {
        double[] ms = {1, 1.5, 2, 3.25};
        double[] ps = {0, .3, 1};
        double[][] es = {{0, 0}, {1, 0}, {0, 1}, {2, 0}, {1, 1}};
        int cases = 0, bad = 0;
        double worst = 0;
        for (double m : ms) for (double p : ps) for (double[] e : es) {
            double[] got = Parking.door(m, p, e[0], e[1]);
            double[] want = brute(m, p, e[0], e[1]);
            cases++;
            for (int i = 0; i < 3; i++) worst = Math.max(worst, Math.abs(got[i] - want[i]));
            if (Math.abs(got[0] - want[0]) > 1e-12 || Math.abs(got[1] - want[1]) > 1e-12 || Math.abs(got[2] - want[2]) > 1e-12) {
                bad++;
                System.out.printf("   door(%s, %s, %s, %s) = %s against %s%n", m, p, e[0], e[1],
                        java.util.Arrays.toString(got), java.util.Arrays.toString(want));
            }
        }
        check("door() equals the enumeration at " + cases + " cases (worst miss " + worst + ")", bad == 0);
        double[] whole = Parking.door(2, .3, 1, 0);
        check("a door's cars are used or needed: the three figures sum to the mean m x p",
                near(whole[0] + whole[1] + whole[2], 2 * .3));
        double[] frac = Parking.door(3.25, .43, 1, 1);
        check("...at a fractional m too", near(frac[0] + frac[1] + frac[2], 3.25 * .43));
        check("m below 1 is a door of one household", java.util.Arrays.equals(Parking.door(.4, .3, 1, 0), Parking.door(1, .3, 1, 0)));
        check("p is clamped to [0, 1]", java.util.Arrays.equals(Parking.door(2, 1.7, 1, 0), Parking.door(2, 1, 1, 0))
                && java.util.Arrays.equals(Parking.door(2, -.4, 1, 0), Parking.door(2, 0, 1, 0)));
        check("a private bay beside an included one is the same two bays as two private",
                near(Parking.door(3, .5, 1, 1)[2], Parking.door(3, .5, 2, 0)[2]));
        check("a negative or non-finite right is refused", refused(() -> Parking.door(2, .5, -1, 0))
                && refused(() -> Parking.door(Double.NaN, .5, 0, 0)));

        int addedBad = 0, identityBad = 0, addedCases = 0;
        for (double m : ms) for (double p : ps) for (double e : new double[] {0, 1, 2}) {
            addedCases++;
            double got = Parking.addedCarNeed(m, p, e);
            if (Math.abs(got - bruteAdded(m, p, e)) > 1e-12) {
                addedBad++;
                System.out.printf("   addedCarNeed(%s, %s, %s) = %s against %s%n", m, p, e, got, bruteAdded(m, p, e));
            }
            // A door of m households is a door of m - 1 plus one household, a car with probability p: the need's difference.
            if (m >= 2) {
                double diff = Parking.door(m, p, e, 0)[2] - Parking.door(m - 1, p, e, 0)[2];
                if (Math.abs(diff - p * got) > 1e-12) identityBad++;
            }
        }
        check("addedCarNeed() equals the difference of two enumerations at " + addedCases + " cases", addedBad == 0);
        check("...and p x addedCarNeed(m) is door(m) less door(m - 1), the added household's own car", identityBad == 0);
        check("a car added to a door with no bay of its own always needs one", near(Parking.addedCarNeed(1, .3, 0), 1));
        check("...and to a one-household door with a bay of its own, never", near(Parking.addedCarNeed(1, .3, 1), 0));
    }

    // ---------------------------------------------------------------- 2

    static void capitals() {
        double whole = STRUCTURE + LAND, tol = MoneyAudit.tolerance(whole);
        int closed = 0, reads = 0;
        for (HousingForms.Form f : HousingForms.ALL) {
            Parking.Capital c = Parking.capital(f, STRUCTURE, LAND);
            double included = 0, homes = 0;
            for (HousingRecipe.Dwelling d : f.recipe().mix()) {
                included += d.count() * d.includedParking();
                homes += d.count() * f.homeCapital(d.id(), STRUCTURE, LAND);
            }
            if (Math.abs(c.homes() + c.optional() - whole) <= tol) closed++;
            else System.out.printf("   %s: homes %.4f + optional %.4f against %.4f%n", f.code(), c.homes(), c.optional(), whole);
            if (near(c.homes(), homes) && near(c.lettable(), f.recipe().sharedParking() - included)
                    && near(c.optional(), c.optionalStructure() + c.optionalLand())
                    && near(c.phi(), c.optional() / whole)
                    && near(c.perBay(), c.lettable() > 0 ? c.optional() / c.lettable() : 0)) reads++;
            else System.out.printf("   %s: a figure does not read from its parts%n", f.code());
        }
        check("every form: homes + optional = structure + land (" + closed + " of " + HousingForms.ALL.size() + ")",
                closed == HousingForms.ALL.size());
        check("every form: lettable, phi and perBay read from the recipe and the shares (" + reads + ")", reads == HousingForms.ALL.size());
        Parking.Capital c14 = Parking.capital(form("C14"), STRUCTURE, LAND);
        check("C14, whose every bay is included, has no optional capital and nothing to let",
                c14.optional() <= tol && c14.lettable() == 0 && c14.perBay() == 0);
        check("a form with no optional parking and no bays (C02) has nothing to let",
                Parking.capital(form("C02"), STRUCTURE, LAND).lettable() == 0);
        check("a negative capital is refused", refused(() -> Parking.capital(form("C06"), -1, 0)));

        // Section 12's catalogue: C06 14.388 building + 0.100 parking on 1.250 land, C10 47.988 + 5.600 on 1.200 ($m, here dollars).
        Parking.Capital c06 = Parking.capital(form("C06"), 14.488e6, 1.25e6);
        Parking.Capital c10 = Parking.capital(form("C10"), 53.588e6, 1.2e6);
        close("C06 optional capital is the parking 0.100 and the land the homes leave (0.350)", c06.optional(), .45e6, CATALOGUE);
        close("C10's optional capital is its 5.600 less the 16 included bays' share (64 of its 80 bays let)", c10.optional(), 5.6e6 * 64 / 80, CATALOGUE);
        close("C06 lets 20 bays", c06.lettable(), 20, 0);
        close("C10 lets 64 bays of its 80, 16 are included", c10.lettable(), 64, 0);
        close("the per-bay capital ratio C06 : C10 is the catalogue's (0.100 + 0.35)/20 : 5.6/80",
                c06.perBay() / c10.perBay(), ((0.100 + 0.35) / 20) / (5.6 / 80), CATALOGUE);
        double a06 = c06.perBay() * RealEstate.LANDLORD_YIELD / 12, a10 = c10.perBay() * RealEstate.LANDLORD_YIELD / 12;
        check("the anchors are the catalogue's 109 and 338 to the dollar (" + a06 + ", " + a10 + ")",
                Math.round(a06) == 109 && Math.round(a10) == 338);
    }

    // ---------------------------------------------------------------- 3

    static void billing() {
        int c02 = form("C02").id(), c07 = form("C07").id();
        // A house with a bay of its own, every household a car: the bay is its own, nothing is let or billed.
        Parking house = new Parking();
        alloc(house, stock(10, "C02"), List.of(need("A", "C02", "H120", 10, 10, 1, RICH)), List.of(), 1);
        Parking.Pool hp = house.pool(c02);
        check("C02, p = 1: a pool of private bays only, no supply", hp != null && hp.supply() == 0 && hp.privateBays() == 10 * dwelling("C02", "H120").privateParking());
        check("...its cars use their own bays and bill nothing", house.leases().isEmpty() && house.receipts() == 0
                && hp.privateUsed() == 10 && house.noSupply() == 0 && house.unservedByCell().isEmpty());

        // A door with an included right: the right is used, nothing is billed.
        Parking incl = new Parking();
        alloc(incl, stock(2, "C07"), List.of(need("A", "C07", "L", 8, 8, 1, RICH)), List.of(), 1);
        Parking.Pool ip = incl.pool(c07);
        check("C07 L, p = 1: an included right per door is used and bills nothing", incl.leases().isEmpty()
                && incl.receipts() == 0 && ip.includedUsed() == 8 && near(ip.included(), 2 * 4));

        // Homes with no bay of their own: their cars take optional bays at the pool's ask.
        Parking par = new Parking();
        List<HousingInventory.Stock> st = stock(10, "C07");
        double ask = anchorOf("C07");
        alloc(par, st, List.of(need("B", "C07", "S", 20, 20, 1, RICH), need("B", "C07", "F", 30, 30, 1, RICH),
                need("B2", "C07", "S", 5, 5, 1, RICH),
                need("D", "C07", "L", 10, 20, 1, RICH), need("D#sharing", "C07", "F", 2, 10, 1, RICH)), List.of(), 1);
        Parking.Pool p = par.pool(c07);
        check("a new pool opens at its anchor", near(p.ask(), ask) && near(p.anchor(), ask));
        double optional = 0, extra = 0;
        for (Parking.Lease l : par.leases()) if (l.cell().equals("B")) { optional += l.optional(); extra += l.extra(); }
        check("C07 S and F, p = 1: every car is an optional bay (50), none extra", near(optional, 50) && extra == 0);
        check("...billed bays x the ask, and a cell whose name only begins with 'B' (B2: 5 bays) is not its bill",
                near(par.billFor("B", 1), 50 * ask) && near(bays(par, "B2"), 5));
        double dOptional = 0, dExtra = 0, dBays = 0;
        for (Parking.Lease l : par.leases()) if (l.cell().equals("D") && l.home().dwelling().equals("L")) { dOptional += l.optional(); dExtra += l.extra(); dBays += l.bays(); }
        check("C07 L with two households on a door, p = 1: the second car is an extra bay, one a door (10), none optional",
                near(dExtra, 10) && dOptional == 0 && near(dBays, 10));
        check("...and the first car used the door's included right (10 of the pool's)", near(p.includedUsed(), 10 + 0));
        check("a sharing cell's bays bill to its owner cell's line: billFor() reads 'D' and 'D#sharing' alike",
                near(par.billFor("D", 2), (10 + bays(par, "D#sharing")) * ask / 2) && par.billFor("D", 0) == 0);
        check("receipts() is every bill and the pool's receipts are its own", near(par.receipts(), p.receipts()) && near(par.receipts(c07), p.receipts()));
        check("the pool's lettable bays are its supply less the included rights", near(p.lettable(), p.supply() - p.included()));
        double quoted = par.quote(key("C07", "S"), dwelling("C07", "S"), 1, 1);
        check("a household's quoted bill is the ask for the bay it needs (m = 1, p = 1)", near(quoted, p.ask()));
        check("...and half the ask at p = .5, one household to a door", near(par.quote(key("C07", "S"), dwelling("C07", "S"), .5, 1), p.ask() * .5));
        check("...nothing on a class with a bay of its own (C07 L, one household, one right)", par.quote(key("C07", "L"), dwelling("C07", "L"), 1, 1) == 0);
        check("...and nothing where the pool has nothing to let (C02)", house.quote(key("C02", "H120"), dwelling("C02", "H120"), 1, 1) == 0);

        // The rights follow the titles: a partial transfer moves them atomically, the pool's reservation does not move.
        List<BuildingsTemplate> templates = new ArrayList<>();
        HousingForms.installFallback(templates);
        BuildingsTemplate t07 = templates.stream().filter(t -> t.getId() == c07).findFirst().orElseThrow();
        HousingInventory inv = new HousingInventory(() -> List.of(new BuildingsStacks(t07, 4)), () -> 0L);
        HousingInventory.Key lKey = key("C07", "L");
        HousingRecipe.Dwelling lDwelling = dwelling("C07", "L");
        double before = Parking.includedRights(inv, lKey, HousingInventory.Owner.REAL_ESTATE, lDwelling);
        inv.transfer(lKey, HousingInventory.Owner.REAL_ESTATE, HousingInventory.Owner.HOUSEHOLD, 5, 0);
        double household = Parking.includedRights(inv, lKey, HousingInventory.Owner.HOUSEHOLD, lDwelling);
        double estate = Parking.includedRights(inv, lKey, HousingInventory.Owner.REAL_ESTATE, lDwelling);
        check("C07 holds 16 included rights (4 structures x 4 L homes)", near(before, 16));
        check("a partial transfer of 5 L homes moves 5 rights to the buyer and leaves 11, the total unchanged",
                near(household, 5) && near(estate, 11) && near(household + estate, before));
        Parking titled = new Parking();
        alloc(titled, inv.stock(), List.of(), List.of(), 1);
        check("...and the pool's included reservation is the structures' whoever holds the title",
                near(titled.pool(c07).included(), before) && near(titled.pool(c07).supply(), 4 * 12));
    }

    // ---------------------------------------------------------------- 4

    static void reservation() {
        int id = form("C07").id();
        List<HousingInventory.Stock> st = stock(5, "C07");
        List<Parking.Need> nobody = List.of(need("A", "C07", "S", 10, 10, 0, RICH), need("A", "C07", "F", 20, 30, 0, RICH),
                need("B", "C07", "L", 8, 16, 0, RICH));
        Parking par = new Parking();
        alloc(par, st, nobody, List.of(), 1);
        Parking.Pool p = par.pool(id);
        check("C07 with no car anywhere: the pool reserves its included rights (5 structures x 4)", near(p.included(), 5 * 4));
        check("...lets nothing and bills nothing", p.leased() == 0 && par.leases().isEmpty() && par.receipts() == 0 && p.receipts() == 0);
        check("...the vacant is supply less the reservation (60 - 20 = 40)", near(p.supply(), 60) && near(p.vacant(), p.supply() - p.included()));
        check("...no household went unserved", par.unservedByCell().isEmpty() && par.noSupply() == 0 && par.fullPool() == 0 && par.pricedOut() == 0);
        check("...a household with no car needs no bay: its need is zero, not a bill of zero",
                nobody.stream().allMatch(n -> n.bays() == 0 && n.cars() == 0));
        Parking cars = new Parking();
        alloc(cars, st, List.of(need("A", "C07", "S", 10, 10, 1, RICH), need("B", "C07", "L", 8, 8, 1, RICH)), List.of(), 2);
        check("the reservation is the same with the cars there: it is the structures' and not the use's",
                near(cars.pool(id).included(), p.included()) && near(cars.pool(id).supply(), p.supply()));
        check("...and the cars the rights hold, L, bill nothing while S's bill", near(cars.pool(id).leased(), 10) && cars.pool(id).includedUsed() == 8);
    }

    // ---------------------------------------------------------------- 5

    static void fullAndEmpty() {
        int id = form("C08").id();
        List<HousingInventory.Stock> st = stock(1, "C08");
        // Low demand: a tenth of the households have a car.
        Parking low = new Parking();
        alloc(low, st, List.of(need("A", "C08", "F", 63, 63, .1, RICH)), List.of(), 1);
        Parking.Pool lp = low.pool(id);
        check("C08 lets 32 bays to its 63 doors", near(lp.lettable(), 32) && near(lp.supply(), 32) && lp.included() == 0);
        check("p = .1: the cars (6.3) are all leased and the pool has vacancy", near(lp.leased(), 6.3) && near(lp.vacant(), 32 - 6.3));
        check("...nobody unserved, none rationed", low.fullPool() == 0 && low.unservedByCell().isEmpty() && near(lp.demand(), 6.3));

        // High demand: every household has a car; two cells with the same need share what there is, in whichever order they came.
        List<Parking.Need> ab = List.of(need("A", "C08", "F", 31.5, 31.5, 1, RICH), need("B", "C08", "F", 31.5, 31.5, 1, RICH));
        List<Parking.Need> ba = List.of(ab.get(1), ab.get(0));
        Parking high = new Parking(), flipped = new Parking();
        alloc(high, st, ab, List.of(), 1);
        alloc(flipped, st, ba, List.of(), 1);
        Parking.Pool hp = high.pool(id);
        check("p = 1: the pool is full to its last bay (V = 0)", near(hp.leased(), 32) && hp.vacant() <= 1e-9 && hp.leased() <= hp.lettable());
        check("...the 31 bays it has not are counted rationed and unserved, not leased", near(high.fullPool(), 31)
                && near(high.unservedByCell().getOrDefault("A", 0.0) + high.unservedByCell().getOrDefault("B", 0.0), 31) && near(hp.unserved(), 31));
        check("...equal needs share pro rata: 16 bays each", near(bays(high, "A"), 16) && near(bays(high, "B"), 16));
        check("...and the order they came in confers no priority (bit for bit)", high.leases().equals(flipped.leases())
                && high.unservedByCell().equals(flipped.unservedByCell()) && high.fullPool() == flipped.fullPool());
        Parking unequal = new Parking();
        alloc(unequal, st, List.of(need("A", "C08", "F", 10, 10, 1, RICH), need("B", "C08", "F", 53, 53, 1, RICH)), List.of(), 1);
        check("unequal needs share in proportion to what they asked (10 : 53)",
                near(bays(unequal, "A") / 10, bays(unequal, "B") / 53) && near(bays(unequal, "A") + bays(unequal, "B"), 32));

        // A budget short of the ask is priced out; a pool with nothing to let is no supply; neither deletes the cars.
        Parking priced = new Parking();
        double ask = anchorOf("C08");
        alloc(priced, st, List.of(need("A#sharing", "C08", "F", 10, 10, 1, ask / 2), need("B", "C08", "F", 10, 10, 1, Double.NaN),
                need("C", "C08", "F", 10, 10, 1, RICH)), List.of(), 1);
        check("a slack under the ask, or none known, is priced out (20 bays) and counted to the owner cell",
                near(priced.pricedOut(), 20) && near(priced.unservedByCell().getOrDefault("A", 0.0), 10)
                        && near(priced.unservedByCell().getOrDefault("B", 0.0), 10) && bays(priced, "A#sharing") == 0 && bays(priced, "B") == 0);
        check("...and the one who can pay has its bays (10), priced-out demand is not the pool's demand", near(bays(priced, "C"), 10) && near(priced.pool(id).demand(), 10));
        Parking none = new Parking();
        alloc(none, stock(1, "C14"), List.of(need("A", "C14", "A", 10, 20, 1, RICH)), List.of(), 1);
        double expected = 10 * Parking.door(2, 1, 0, 1)[2];
        check("C14, whose every bay is included, has nothing to let: the cars past the rights are no-supply (" + expected + ")",
                near(none.noSupply(), expected) && none.leases().isEmpty() && none.pricedOut() == 0 && near(none.unservedByCell().getOrDefault("A", 0.0), expected));
        Parking nopool = new Parking();
        alloc(nopool, stock(1, "C08"), List.of(need("A", "C06", "S", 10, 10, 1, RICH)), List.of(), 1);
        check("a need on a form with no pool at all is no-supply too", near(nopool.noSupply(), 10) && nopool.leases().isEmpty());

        // The ask over 24 months: high demand raises it, low lets it fall; both stay finite and nonnegative.
        double anchor = anchorOf("C08");
        double[] highPath = path(st, 1.0, NO_CARRY, RICH);
        double[] lowPath = path(st, .1, NO_CARRY, RICH);
        check("24 months of high demand: the ask rises above the anchor, finite and nonnegative", highPath[1] > anchor * 1.2 && highPath[2] >= 0 && Double.isFinite(highPath[1]));
        check("24 months of low demand: the ask falls below the anchor and stays finite and nonnegative", lowPath[1] < anchor * .9 && lowPath[2] >= 0 && Double.isFinite(lowPath[1]));
        double phi = Parking.capital(form("C08"), STRUCTURE, LAND).phi();
        double carryTotal = 30 * anchor * 32;                   // a facility whose carry is far past what its bays let at the anchor
        double[] carried = path(st, 1.0, i -> carryTotal / phi, RICH);
        check("a full pool whose carry passes its rents walks up to carry over the bays let, past the carry-free path",
                carried[1] > highPath[1] && carried[1] <= carryTotal / 32 * (1 + 1e-9));
        double[] bound = path(st, 1.0, NO_CARRY, anchor * 1.5);
        check("households that can pay 1.5 x the anchor price themselves out above it (" + bound[4] + " bays in the worst month): the ask stays finite and nonnegative",
                Double.isFinite(bound[1]) && bound[1] >= 0 && bound[1] <= highPath[1] * 1.0001 && bound[4] > 0);
    }

    /**
     * 24 months of one cell's need against a C08 pool, each month's incumbents the last month's leases:
     * {month 0 ask, ask after, lowest ask, last demand, most bays priced out in a month}.
     */
    static double[] path(List<HousingInventory.Stock> st, double p, IntToDoubleFunction carry, double slack) {
        Parking par = new Parking();
        double min = Double.MAX_VALUE, priced = 0;
        int id = form("C08").id();
        for (int month = 1; month <= 24; month++) {
            par.allocate(st, CAPS, carry, List.of(need("A", "C08", "F", 63, 63, p, slack)), par.leases(), month);
            priced = Math.max(priced, par.pricedOut());
            par.reprice(0);
            min = Math.min(min, par.pool(id).ask());
        }
        par.allocate(st, CAPS, carry, List.of(need("A", "C08", "F", 63, 63, p, slack)), par.leases(), 25);
        return new double[] {anchorOf("C08"), par.pool(id).ask(), min, par.pool(id).demand(), priced};
    }

    // ---------------------------------------------------------------- 6

    static void fractions() {
        int c08 = form("C08").id(), c07 = form("C07").id();
        double m = 1.6, p = .43;
        // A pool with room: five leases of a fraction of a door.
        double[] counts = {.37, .5, 1.3, 2.7, 4.1};
        List<Parking.Need> needs = new ArrayList<>();
        double sum = 0, expected = 0;
        for (int i = 0; i < counts.length; i++) {
            needs.add(need("C" + i, "C08", "F", counts[i], counts[i] * m, p, RICH));
            sum += counts[i];
            expected += counts[i] * brute(m, p, 0, 0)[2];
        }
        Parking par = new Parking();
        alloc(par, stock(3, "C08"), needs, List.of(), 1);
        Parking.Pool pool = par.pool(c08);
        double leased = 0;
        for (Parking.Lease l : par.leases()) leased += l.bays();
        check("leases of fractions of a door: the bays let are the enumeration's need (" + expected + ")", near(leased, expected) && near(pool.leased(), leased));
        check("...every cohort's bays are m x p of its doors (" + m * p + " a door)", par.leases().stream().allMatch(l -> near(l.bays(), m * p * counts[Integer.parseInt(l.cell().substring(1))])));
        identity("C08, room to spare", pool);
        check("...none rationed, none unserved", par.fullPool() == 0 && par.unservedByCell().isEmpty() && sum > 0);

        // A mixed form with included rights: the L doors' first car is the right's, the second a bay.
        Parking mixed = new Parking();
        List<Parking.Need> mn = List.of(need("A", "C07", "S", .37, .37 * m, p, RICH), need("A", "C07", "F", 1.3, 1.3 * m, p, RICH),
                need("A", "C07", "L", 2.7, 2.7 * m, p, RICH));
        alloc(mixed, stock(7, "C07"), mn, List.of(), 1);
        double want = (.37 + 1.3) * brute(m, p, 0, 0)[2] + 2.7 * brute(m, p, 0, 1)[2];
        check("C07 with the rights on L: the bays let are the enumeration's (" + want + ")", near(mixed.pool(c07).leased(), want));
        identity("C07, rights on L", mixed.pool(c07));
        check("...the rights used are the enumeration's", near(mixed.pool(c07).includedUsed(), 2.7 * brute(m, p, 0, 1)[1]));

        // A pool that these fractions overfill: its lettings are its lettable bays to the last ulp, never past.
        Parking full = new Parking();
        List<Parking.Need> many = new ArrayList<>();
        for (int i = 0; i < 7; i++) many.add(need("C" + i, "C08", "F", 14.3 + i * .37, (14.3 + i * .37) * m, p, RICH));
        alloc(full, stock(1, "C08"), many, List.of(), 1);
        Parking.Pool fp = full.pool(c08);
        check("a pool the fractions overfill is let to its lettable bays and not past (" + fp.leased() + " of " + fp.lettable() + ")",
                fp.leased() <= fp.lettable() && fp.lettable() - fp.leased() <= FamilyModel.packingRounding(fp.lettable()));
        identity("C08, overfilled", fp);
        double demand = 0;
        for (Parking.Need n : many) demand += n.bays();
        check("...and what it could not let is counted: demand = leased + rationed", near(demand, fp.leased() + full.fullPool()));

        // RES3c's lodgers hold no door: a lease of a sliver of a door carries households that ride on their hosts' doors
        // (HousingMarketCheck's door census met 0.42 households on 4.2e-7 doors). Past two to a share they are guests, and
        // the bays of a host's door are the hosts': each guest's car needs a pool bay.
        double sliver = 4.244064066165889E-7, lodgers = 0.4204873411200396;
        Parking.Need ride = Parking.needOf("G", key("C08", "F"), dwelling("C08", "F"), sliver, lodgers, 2, p, RICH);
        double guests = lodgers - 2 * sliver;
        check("a lodgers' lease of a sliver of a door: the households past two to a share are guests (" + guests + ")",
                near(Parking.riding(sliver, lodgers, 2), guests) && Parking.riding(1, 2, 2) == 0 && Parking.riding(1, 1.5, 2) == 0);
        check("...the hosted two to a door need what door() says, each guest's car a pool bay",
                near(ride.bays(), sliver * brute(2, p, 0, 0)[2] + guests * p) && near(ride.cars(), lodgers * p));
        Parking.Need ownBay = Parking.needOf("G", key("C02", "H120"), dwelling("C02", "H120"), sliver, lodgers, 2, 1, RICH);
        check("...a guest's car passes a host door's own bay too: extra need, and the door's bays are the hosts'",
                near(ownBay.extra(), guests + sliver * Parking.door(2, 1, dwelling("C02", "H120").privateParking(), dwelling("C02", "H120").includedParking())[2])
                        && ownBay.optional() == 0);
        check("...and a door capped below one household is refused", refused(() -> Parking.riding(1, 1, .5)));
    }

    /** S = I + L + V with every term nonnegative. */
    static void identity(String label, Parking.Pool p) {
        double tol = MoneyAudit.tolerance(p.supply());
        check(label + ": S = I + L + V within tolerance, every term nonnegative",
                Math.abs(p.supply() - (p.included() + p.leased() + p.vacant())) <= tol
                        && p.supply() >= 0 && p.included() >= 0 && p.leased() >= 0 && p.vacant() >= 0);
    }

    // ---------------------------------------------------------------- 7

    static void incumbents() {
        int id = form("C08").id();
        HousingInventory.Key f = key("C08", "F");
        List<HousingInventory.Stock> st = stock(1, "C08");
        // A newcomer asks as much as the sitting tenant: the tenant keeps its bays.
        Parking par = new Parking();
        alloc(par, st, List.of(need("B", "C08", "F", 20, 20, 1, RICH), need("A", "C08", "F", 20, 20, 1, RICH)),
                List.of(new Parking.Lease("A", f, 20, 0, 100)), 1);
        check("a full pool: the incumbent keeps its 20 bays whole", near(bays(par, "A"), 20));
        check("...the newcomer has the 12 left and 8 are rationed", near(bays(par, "B"), 12) && near(par.fullPool(), 8)
                && near(par.unservedByCell().getOrDefault("B", 0.0), 8) && !par.unservedByCell().containsKey("A"));
        Parking none = new Parking();
        alloc(none, st, List.of(need("B", "C08", "F", 20, 20, 1, RICH), need("A", "C08", "F", 20, 20, 1, RICH)), List.of(), 1);
        check("...with no incumbent the same needs share 16 each", near(bays(none, "A"), 16) && near(bays(none, "B"), 16));
        // An incumbent keeps no more than its need now funds.
        Parking less = new Parking();
        alloc(less, st, List.of(need("B", "C08", "F", 25, 25, 1, RICH), need("A", "C08", "F", 5, 5, 1, RICH)),
                List.of(new Parking.Lease("A", f, 30, 0, 100)), 1);
        check("an incumbent keeps what its need still funds (5 of 30), the freed bays go to the newcomer (25)",
                near(bays(less, "A"), 5) && near(bays(less, "B"), 25));
        // A pool that shrank under its incumbents cuts them pro rata, and a newcomer gets nothing.
        Parking shrunk = new Parking();
        alloc(shrunk, st, List.of(need("A", "C08", "F", 25, 25, 1, RICH), need("B", "C08", "F", 25, 25, 1, RICH), need("N", "C08", "F", 5, 5, 1, RICH)),
                List.of(new Parking.Lease("A", f, 25, 0, 100), new Parking.Lease("B", f, 25, 0, 100)), 1);
        check("a pool of 32 under incumbents of 50: each is cut pro rata to 16, the newcomer has none",
                near(bays(shrunk, "A"), 16) && near(bays(shrunk, "B"), 16) && bays(shrunk, "N") == 0);
        check("...the 23 bays no one could hold are counted rationed (50 + 5 - 32)", near(shrunk.fullPool(), 23) && near(shrunk.pool(id).leased(), 32));
        check("an incumbent on a home the stock no longer has is dropped, not carried",
                refusedFree(st, new Parking.Lease("A", new HousingInventory.Key(9999, "X"), 5, 0, 5)));

        // A route: a third of a cell's households move, and their bays and bills go with them.
        Parking.Lease a = new Parking.Lease("A", f, 20, 0, 100), b = new Parking.Lease("B", f, 4, 0, 8);
        var route = new HouseholdBalance.HousingRoute(Map.of("A", 10.0), Map.of("A", Map.of("B", 3.0)));
        List<Parking.Lease> moved = Parking.carry(List.of(a, b), route);
        double kept = 0, taken = 0, keptBill = 0, takenBill = 0;
        for (Parking.Lease l : moved) {
            if (l.cell().equals("A")) { kept += l.bays(); keptBill += l.bill(); }
            if (l.cell().equals("B")) { taken += l.bays(); takenBill += l.bill(); }
        }
        check("30% of cell A's households move to B: A keeps 14 bays and 70, B has its 4 and 8 and the 6 and 30 that came",
                near(kept, 14) && near(keptBill, 70) && near(taken, 10) && near(takenBill, 38));
        check("...totals unchanged and the cohorts coalesced", near(kept + taken, 24) && near(keptBill + takenBill, 108) && moved.size() == 2);
        check("a route that moves nobody leaves the leases as they are", Parking.carry(List.of(a, b), HouseholdBalance.HousingRoute.NONE).equals(List.of(a, b)));
        var all = new HouseholdBalance.HousingRoute(Map.of("A", 10.0), Map.of("A", Map.of("B", 10.0)));
        List<Parking.Lease> everyone = Parking.carry(List.of(a), all);
        check("a cell that sends all its households leaves none behind", everyone.size() == 1 && everyone.get(0).cell().equals("B") && near(everyone.get(0).bays(), 20));

        // HO1 (AP11): the figures are kept by place, and a cell's destinations are worked out once for all its rows. Against the rule itself,
        // lease by lease through a sorted map, over owners' rows and tenants', in any order, some with no bay at all: the same to the bit.
        java.util.Random random = new java.util.Random(11);
        String[] cells = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M"}, dwellings = {"F", "H120", "C2", "Aa", "BB"};
        boolean same = true, inOrder = true;
        int rows = 0, owners = 0, left = 0;
        for (int t = 0; t < 60; t++) {
            List<Parking.Lease> in = new ArrayList<>();
            for (int n = random.nextInt(120); n > 0; n--) {
                double bays = random.nextInt(9) == 0 ? 0 : 1 + 9 * random.nextDouble(), extra = bays * random.nextInt(2) * random.nextDouble();
                in.add(new Parking.Lease(cells[random.nextInt(cells.length)] + (random.nextBoolean() ? Parking.OWNED : ""),
                        new HousingInventory.Key(5 + random.nextInt(12), dwellings[random.nextInt(dwellings.length)]), bays - extra, extra, bays * 3));
            }
            if (t % 2 == 0) in.sort(java.util.Comparator.comparing(Parking.Lease::cell));      // a cell's rows together, as a month has them, and not
            Map<String, Double> before = new java.util.HashMap<>();
            Map<String, Map<String, Double>> moves = new java.util.HashMap<>();
            for (String c : cells) {
                if (random.nextInt(8) != 0) before.put(c, 10 * random.nextDouble());
                if (random.nextInt(3) == 0) continue;
                Map<String, Double> to = new java.util.LinkedHashMap<>();
                for (int n = random.nextInt(4); n > 0; n--) to.put(cells[random.nextInt(cells.length)], random.nextInt(5) == 0 ? 0 : 4 * random.nextDouble());
                moves.put(c, to);
            }
            java.util.TreeMap<String, Parking.Lease> slow = new java.util.TreeMap<>();
            for (Parking.Lease l : in) {
                String base = Parking.owner(l.cell()), suffix = l.cell().substring(base.length());
                double of = before.getOrDefault(base, 0.0), sent = 0;
                if (of > 0 && moves.containsKey(base)) for (var e : moves.get(base).entrySet()) {
                    double part = Math.min(1 - sent, e.getValue() / of);
                    if (!(part > 0)) continue;
                    sent += part;
                    slow.merge(slot(e.getKey() + suffix, l.home()), new Parking.Lease(e.getKey() + suffix, l.home(), l.optional() * part, l.extra() * part, l.bill() * part), ParkingCheck::both);
                }
                if (sent < 1) slow.merge(slot(l.cell(), l.home()), sent > 0 ? new Parking.Lease(l.cell(), l.home(), l.optional() * (1 - sent), l.extra() * (1 - sent), l.bill() * (1 - sent)) : l, ParkingCheck::both);
                else left++;
            }
            List<Parking.Lease> rule = new ArrayList<>();
            for (Parking.Lease l : slow.values()) if (l.bays() > 0) rule.add(l);
            List<Parking.Lease> carried = Parking.carry(in, new HouseholdBalance.HousingRoute(before, moves));
            same &= new java.util.HashSet<>(carried).equals(new java.util.HashSet<>(rule)) && carried.size() == rule.size();
            for (int n = 0; n < carried.size(); n++) {
                inOrder &= n < rule.size() && carried.get(n).equals(rule.get(n));
                rows++;
                if (carried.get(n).cell().endsWith(Parking.OWNED)) owners++;
            }
        }
        check("the leases carried are the rule's, lease by lease (" + rows + " rows, " + owners + " of owners, " + left + " of cells that all left)", same && rows > 1000 && owners > 300 && left > 50);
        check("...in (cell, home) order, whatever order they came in", inOrder);
        Parking whole = new Parking(), parts = new Parking();
        List<Parking.Need> wants = List.of(need("B", "C08", "F", 20, 20, 1, RICH), need("A", "C08", "F", 20, 20, 1, RICH));
        alloc(whole, st, wants, List.of(new Parking.Lease("A", f, 20, 0, 100)), 1);
        alloc(parts, st, wants, List.of(new Parking.Lease("A", f, 12, 0, 60), new Parking.Lease("A", f, 8, 0, 40)), 1);
        check("an incumbent's bays in two leases are its bays (" + bays(parts, "A") + ")", near(bays(parts, "A"), 20) && parts.leases().equals(whole.leases()));
    }

    /** Whether an incumbent on a home that is not in the stock leaves no lease behind. */
    static boolean refusedFree(List<HousingInventory.Stock> st, Parking.Lease ghost) {
        Parking par = new Parking();
        alloc(par, st, List.of(need("A", "C08", "F", 5, 5, 1, RICH)), List.of(ghost), 1);
        return par.leases().stream().noneMatch(l -> l.home().recipe() == 9999) && near(bays(par, "A"), 5);
    }

    // ---------------------------------------------------------------- 8

    static void common() {
        int id = form("C08").id();
        List<HousingInventory.Stock> st = stock(2, "C08");
        double phi = Parking.capital(form("C08"), STRUCTURE, LAND).phi();
        double receipts = 20 * anchorOf("C08");
        // The facility's carry is three times what the bays let: the account cannot meet its share.
        double carryHigh = 3 * receipts;
        Parking par = new Parking();
        par.allocate(st, CAPS, i -> carryHigh / (phi * 2), List.of(need("A", "C08", "F", 20, 20, 1, RICH)), List.of(), 1);
        check("the pool's carry is the facility's whole carry (" + carryHigh + ")", near(par.pool(id).carry(), carryHigh) && near(par.pool(id).receipts(), receipts));
        par.transferToCommon(id, .25);
        par.transferToCommon(id, .5);
        check("a quarter and then a half to the common account: three quarters of the facility is held in common", near(par.pool(id).commonShare(), .75));
        check("a further half is refused and nothing changes", refused(() -> par.transferToCommon(id, .5)) && near(par.pool(id).commonShare(), .75));
        check("a negative, non-finite or unknown-pool transfer is refused too", refused(() -> par.transferToCommon(id, -.1))
                && refused(() -> par.transferToCommon(id, Double.NaN)) && refused(() -> par.transferToCommon(9999, .1)) && near(par.pool(id).commonShare(), .75));
        // The month's bills were struck before the transfers: Real Estate booked them whole, so the account takes none of them.
        check("a transfer after the month's bills were struck leaves that month's split whole: Real Estate books every one",
                near(par.realEstateReceipts(), receipts) && par.pool(id).billedShare() == 0);
        Parking.Settlement late = par.settleCommon();
        check("...and the common account takes in and owes nothing of that month", late.received() == 0 && late.recovered() == 0 && par.callDue() == 0);
        par.allocate(st, CAPS, i -> carryHigh / (phi * 2), List.of(need("A", "C08", "F", 20, 20, 1, RICH)), par.leases(), 2);
        check("the next month's bills are struck at three quarters in common", near(par.pool(id).billedShare(), .75));
        check("Real Estate books the quarter of the receipts that is still its own", near(par.realEstateReceipts(), .25 * receipts));
        Parking.Settlement s = par.settleCommon();
        check("the common account took in three quarters of the receipts", near(s.received(), .75 * receipts) && near(par.pool(id).commonReceived(), .75 * receipts));
        check("...paid what its cash held (no more than it took in) and owes the rest of its share of the carry",
                near(s.recovered(), .75 * receipts) && near(par.commonCash(), 0) && near(par.callDue(), .75 * carryHigh - .75 * receipts)
                        && near(par.pool(id).recovered(), s.recovered()));
        // A carry under the receipts: the account pays its share whole and keeps the cash over, month on month.
        double carryLow = receipts / 2;
        Parking rich = new Parking();
        rich.allocate(st, CAPS, i -> carryLow / (phi * 2), List.of(need("A", "C08", "F", 20, 20, 1, RICH)), List.of(), 1);
        rich.transferToCommon(id, .75);
        rich.allocate(st, CAPS, i -> carryLow / (phi * 2), List.of(need("A", "C08", "F", 20, 20, 1, RICH)), rich.leases(), 2);
        Parking.Settlement first = rich.settleCommon();
        check("a carry under the receipts: the account pays its share of it whole (" + .75 * carryLow + "), owes nothing",
                near(first.recovered(), .75 * carryLow) && rich.callDue() == 0 && near(rich.commonCash(), .75 * (receipts - carryLow)));
        rich.allocate(st, CAPS, i -> carryLow / (phi * 2), List.of(need("A", "C08", "F", 20, 20, 1, RICH)), rich.leases(), 3);
        rich.settleCommon();
        check("...and its cash accumulates month on month", near(rich.commonCash(), 2 * .75 * (receipts - carryLow)));
        rich.transferToCommon(id, .25);
        rich.allocate(st, CAPS, i -> carryLow / (phi * 2), List.of(need("A", "C08", "F", 20, 20, 1, RICH)), rich.leases(), 4);
        check("the whole facility may pass to the common account, and not past it", near(rich.pool(id).commonShare(), 1)
                && refused(() -> rich.transferToCommon(id, .01)) && rich.realEstateReceipts() == 0);
        Parking untouched = new Parking();
        alloc(untouched, st, List.of(need("A", "C08", "F", 20, 20, 1, RICH)), List.of(), 1);
        Parking.Settlement none = untouched.settleCommon();
        check("a facility with nothing in common settles nothing and Real Estate books all its receipts",
                none.received() == 0 && none.recovered() == 0 && near(untouched.realEstateReceipts(), untouched.receipts()));
    }

    // ---------------------------------------------------------------- 9

    /** A parking state with every kind of thing in it: four pools, leases, a common account, the counters. */
    static Parking busy() {
        Parking par = new Parking();
        List<HousingInventory.Stock> st = new ArrayList<>(stock(5, "C07"));
        st.addAll(stock(2, "C08"));
        st.addAll(stock(1, "C14"));
        st.addAll(stock(4, "C02"));
        double phi07 = Parking.capital(form("C07"), STRUCTURE, LAND).phi(), phi08 = Parking.capital(form("C08"), STRUCTURE, LAND).phi();
        IntToDoubleFunction carry = id -> id == form("C07").id() ? 1234.5678 / (phi07 * 5) : id == form("C08").id() ? 2345.678 / (phi08 * 2) : 0;
        List<Parking.Need> needs = List.of(need("A", "C07", "S", 10.37, 10.37, .43, RICH), need("A", "C07", "F", 20, 32, .43, RICH),
                need("B#sharing", "C07", "L", 8, 40, .7, RICH), need("C", "C08", "F", 45.5, 70, .9, RICH),
                need("D", "C14", "A", 10, 20, 1, RICH), need("E", "C02", "H120", 4, 8, 1, RICH),
                need("F", "C08", "F", 30, 30, .5, 1e-3));
        for (int month = 1; month <= 3; month++) {
            par.allocate(st, CAPS, carry, needs, par.leases(), month);
            par.reprice(.003);
        }
        par.transferToCommon(form("C08").id(), .3);
        par.allocate(st, CAPS, carry, needs, par.leases(), 4);
        par.settleCommon();
        // The account holds cash (the facility's receipts do not cover its carry in this fixture), earned interest on it.
        Parking.State cash = par.forSave();
        for (Parking.PoolState p : cash.pools) if (p.recipe == form("C08").id()) p.commonCash = 25;
        par.restore(cash);
        par.creditInterest(.5);
        par.setNoHome(3.5); par.setOutside(.25); par.setNewCarParking(12.3456789);
        return par;
    }

    static boolean sameBits(Parking.State a, Parking.State b) {
        if (a.month != b.month || a.pools.size() != b.pools.size() || !a.leases.equals(b.leases) || !a.unservedByCell.equals(b.unservedByCell)) return false;
        if (Double.doubleToLongBits(a.noSupply) != Double.doubleToLongBits(b.noSupply) || Double.doubleToLongBits(a.fullPool) != Double.doubleToLongBits(b.fullPool)
                || Double.doubleToLongBits(a.pricedOut) != Double.doubleToLongBits(b.pricedOut) || Double.doubleToLongBits(a.noHome) != Double.doubleToLongBits(b.noHome)
                || Double.doubleToLongBits(a.outside) != Double.doubleToLongBits(b.outside) || Double.doubleToLongBits(a.newCarParking) != Double.doubleToLongBits(b.newCarParking)
                || Double.doubleToLongBits(a.newCarWeight) != Double.doubleToLongBits(b.newCarWeight)) return false;
        try {
            for (int i = 0; i < a.pools.size(); i++) for (var field : Parking.PoolState.class.getFields()) {
                Object x = field.get(a.pools.get(i)), y = field.get(b.pools.get(i));
                if (x instanceof Double dx ? Double.doubleToLongBits(dx) != Double.doubleToLongBits((Double) y) : !x.equals(y)) {
                    System.out.println("   differs: pool " + a.pools.get(i).recipe + " " + field.getName() + " " + x + " against " + y);
                    return false;
                }
            }
        } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        return true;
    }

    static void saves() {
        Parking par = busy();
        Parking.State state = par.forSave();
        check("the busy city has pools, leases, a common account, unserved cars and a counter to save",
                state.pools.size() == 4 && !state.leases.isEmpty() && par.commonCash() + par.callDue() > 0
                        && !state.unservedByCell.isEmpty() && state.newCarParking > 0);
        Gson gson = new Gson();
        String json = gson.toJson(state);
        Parking back = new Parking();
        back.restore(gson.fromJson(json, Parking.State.class));
        check("save, Gson, restore: every pool field, lease and counter bit for bit", sameBits(state, back.forSave()));
        check("...and the text a second save writes is the first's", gson.toJson(back.forSave()).equals(json));
        check("...the figures read the same through the views", back.pools().equals(par.pools()) && back.leases().equals(par.leases()));

        // A snapshot copy is its own: changing what was saved does not change the model.
        Parking.State copy = par.forSave();
        copy.pools.get(0).ask += 1;
        copy.leases = new ArrayList<>();
        check("a saved snapshot is a copy, not a view", sameBits(state, par.forSave()));

        Parking target = busy();
        String intact = gson.toJson(target.forSave());
        Parking.State bad = target.forSave();
        Parking.Lease first = bad.leases.get(0);
        double lettable = target.pool(first.home().recipe()).lettable();
        bad.leases.set(0, new Parking.Lease(first.cell(), first.home(), lettable + 5, 0, first.bill()));
        check("a snapshot whose leases pass their pool's lettable bays is refused", refused(() -> target.restore(bad)));
        check("...and the model is as it was", gson.toJson(target.forSave()).equals(intact));
        Parking.State noPool = target.forSave();
        noPool.leases.add(new Parking.Lease("Z", new HousingInventory.Key(9999, "X"), 1, 0, 1));
        check("a lease whose recipe has no pool is refused, the model intact", refused(() -> target.restore(noPool)) && gson.toJson(target.forSave()).equals(intact));
        Parking.State share = target.forSave();
        share.pools.get(0).commonShare = 1.5;
        check("a common share past the whole is refused, the model intact", refused(() -> target.restore(share)) && gson.toJson(target.forSave()).equals(intact));
        Parking.State nan = target.forSave();
        nan.pools.get(1).ask = Double.NaN;
        check("a non-finite figure is refused, the model intact", refused(() -> target.restore(nan)) && gson.toJson(target.forSave()).equals(intact));
        Parking.State negative = target.forSave();
        negative.noSupply = -1;
        check("a negative counter is refused, the model intact", refused(() -> target.restore(negative)) && gson.toJson(target.forSave()).equals(intact));
        Parking.State badInterest = target.forSave();
        badInterest.pools.get(0).commonInterest = Double.POSITIVE_INFINITY;
        Parking.State negativeInterest = target.forSave();
        negativeInterest.pools.get(0).commonInterest = -.5;
        check("an interest on a common account that is not finite, or is negative, is refused, the model intact (REV-RES4 4)",
                refused(() -> target.restore(badInterest)) && refused(() -> target.restore(negativeInterest))
                        && gson.toJson(target.forSave()).equals(intact));
        com.google.gson.JsonObject older = gson.toJsonTree(state).getAsJsonObject();
        for (var q : older.getAsJsonArray("pools")) q.getAsJsonObject().remove("commonInterest");
        Parking oldSave = new Parking();
        oldSave.restore(gson.fromJson(older, Parking.State.class));
        check("a save from before the interest existed has none: every pool reads 0 and the rest of the snapshot is as saved",
                oldSave.commonInterest() == 0 && oldSave.commonCash() == par.commonCash() && oldSave.leases().equals(par.leases())
                        && par.commonInterest() > 0);

        // REV-RES4 5: a pool's figures agree with the leases they were struck with, or the load is refused whole.
        Parking.State own = busy().forSave();
        boolean receiptsAreBills = true;
        for (Parking.PoolState p : own.pools) {
            double sum = 0;
            for (Parking.Lease l : own.leases) if (l.home().recipe() == p.recipe) sum += l.bill();
            receiptsAreBills &= p.receipts == sum;
        }
        check("the snapshot the model saves: every pool's receipts are its own leases' bills, to the bit", receiptsAreBills);
        Parking.State cent = target.forSave();
        Parking.PoolState billedPool = cent.pools.stream().filter(p -> p.receipts > 0).findFirst().orElseThrow();
        billedPool.receipts += .01;
        check("a snapshot whose pool receipts are a cent over its leases' bills (the leases untouched) is refused, the model intact",
                refused(() -> target.restore(cent)) && gson.toJson(target.forSave()).equals(intact));
        Parking.State ulp = target.forSave();
        Parking.PoolState ulpPool = ulp.pools.stream().filter(p -> p.receipts > 0).findFirst().orElseThrow();
        ulpPool.receipts = Math.nextDown(ulpPool.receipts);
        check("...and one a single bit under them", refused(() -> target.restore(ulp)) && gson.toJson(target.forSave()).equals(intact));
        Parking.State lettableOnly = target.forSave();
        Parking.PoolState lettablePool = lettableOnly.pools.stream().filter(p -> p.lettable > 0).findFirst().orElseThrow();
        lettablePool.lettable += 1;
        check("a snapshot whose lettable bays are not its supply less its included rights is refused, the model intact",
                refused(() -> target.restore(lettableOnly)) && gson.toJson(target.forSave()).equals(intact));
        Parking.State included = target.forSave();
        Parking.PoolState includedPool = included.pools.stream().filter(p -> p.lettable > 0).findFirst().orElseThrow();
        includedPool.included += 1;
        check("...as is one whose included rights moved and its lettable bays did not", refused(() -> target.restore(included))
                && gson.toJson(target.forSave()).equals(intact));
        Parking.State overRights = target.forSave();
        Parking.PoolState allIncluded = overRights.pools.stream().filter(p -> p.recipe == form("C14").id()).findFirst().orElseThrow();
        boolean fullyIncluded = allIncluded.lettable == 0 && allIncluded.supply > 0 && allIncluded.included == allIncluded.supply;
        allIncluded.included += 1;
        check("...and one whose all-included pool (C14, nothing to let) holds a right more than its bays, which the clamp alone "
                + "let through: refused, the model intact", fullyIncluded && refused(() -> target.restore(overRights))
                && gson.toJson(target.forSave()).equals(intact));

        // REV-RES4 3: the next car's quote follows the asks a reprice strikes, with no allocation between them.
        Parking.State weighed = busy().forSave();
        weighed.newCarWeight = 10;
        int poolsWeighed = 0;
        for (Parking.PoolState p : weighed.pools) if (p.lettable > 0) p.addedNeed = 1.5 + poolsWeighed++;
        Parking quoted = new Parking();
        quoted.restore(weighed);
        double asksBefore = 0;
        for (Parking.Pool p : quoted.pools()) asksBefore += p.ask();
        quoted.reprice(.003);
        double expectedQuote = 0, asksAfter = 0;
        for (Parking.PoolState p : quoted.forSave().pools) {
            asksAfter += p.ask;
            if (p.lettable > 0) expectedQuote += p.addedNeed * p.ask;
        }
        expectedQuote /= 10;
        check("a reprice moves the asks (" + asksBefore + " to " + asksAfter + ") and the next car's quote with them, to the asks it struck ("
                + quoted.newCarParking() + ")", poolsWeighed >= 2 && asksBefore != asksAfter && quoted.newCarParking() == expectedQuote);
        double asked = quoted.newCarParking();
        quoted.restore(quoted.forSave());
        check("...and a snapshot carries the weights, so a reload quotes the same", quoted.newCarParking() == asked
                && quoted.forSave().newCarWeight == 10);
        target.restore(null);
        check("a null snapshot resets the model", target.pools().isEmpty() && target.leases().isEmpty() && target.receipts() == 0
                && target.noSupply() == 0 && target.month() == Integer.MIN_VALUE);
        Parking fresh = new Parking();
        fresh.restore(gson.fromJson("{}", Parking.State.class));
        check("an older save with none of it restores an empty model", fresh.pools().isEmpty() && fresh.leases().isEmpty());

        // A redenomination moves every money figure by the scale and no quantity.
        Parking money = busy();
        Parking.State was = money.forSave();
        money.redenominate(10);
        Parking.State now = money.forSave();
        boolean moneyMoved = true, quantitiesStayed = true;
        for (int i = 0; i < was.pools.size(); i++) {
            Parking.PoolState a = was.pools.get(i), b = now.pools.get(i);
            moneyMoved &= near(b.ask, a.ask * 10) && near(b.anchor, a.anchor * 10) && near(b.carry, a.carry * 10) && near(b.receipts, a.receipts * 10)
                    && near(b.commonCash, a.commonCash * 10) && near(b.callDue, a.callDue * 10) && near(b.commonReceived, a.commonReceived * 10)
                    && near(b.recovered, a.recovered * 10) && near(b.commonInterest, a.commonInterest * 10)
                    && near(b.commonCarry, a.commonCarry * 10) && near(b.service, a.service * 10) && near(b.callService, a.callService * 10);
            quantitiesStayed &= b.supply == a.supply && b.included == a.included && b.lettable == a.lettable && b.demand == a.demand
                    && b.unserved == a.unserved && b.commonShare == a.commonShare && b.privateUsed == a.privateUsed;
        }
        for (int i = 0; i < was.leases.size(); i++) {
            moneyMoved &= near(now.leases.get(i).bill(), was.leases.get(i).bill() * 10);
            quantitiesStayed &= now.leases.get(i).optional() == was.leases.get(i).optional() && now.leases.get(i).extra() == was.leases.get(i).extra();
        }
        moneyMoved &= near(now.newCarParking, was.newCarParking * 10);
        check("redenominate(10): every ask, anchor, carry, receipt, account, its interest, bill and the new-car figure x 10", moneyMoved
                && was.pools.stream().anyMatch(p -> p.commonInterest > 0));
        check("...no quantity moved: bays, demand, shares, unserved", quantitiesStayed && now.unservedByCell.equals(was.unservedByCell)
                && now.noHome == was.noHome && refused(() -> money.redenominate(0)));
        boolean scaledReceiptsAreBills = true;
        for (Parking.PoolState p : now.pools) {
            double sum = 0;
            for (Parking.Lease l : now.leases) if (l.home().recipe() == p.recipe) sum += l.bill();
            scaledReceiptsAreBills &= p.receipts == sum;
        }
        Parking reread = new Parking();
        check("...each pool's receipts still its scaled leases' bills to the bit, so the redenominated snapshot loads (REV-RES4 5)",
                scaledReceiptsAreBills && !refused(() -> reread.restore(now)));
    }

    // ---------------------------------------------------------------- 22

    /** What a cell's leases bill over its doors, read bare: every lease in force scanned, as billFor() did before KT4. */
    static double bareBill(Parking par, String cell, double count) {
        if (!(count > 0)) return 0;
        double sum = 0;
        for (Parking.Lease l : par.leases()) if (l.cell().equals(cell) || l.cell().startsWith(cell + "#")) sum += l.bill();
        return sum / count;
    }

    static boolean sameBill(Parking par, String cell, double count) {
        return Double.compare(par.billFor(cell, count), bareBill(par, cell, count)) == 0;
    }

    /** The cells section 22 reads: one with leases of two homes, one whose name only opens with another's, a sharing cell and its owner, a name of two '#', its owners, and cells with none. */
    static final String[] BILLED = {"B", "B2", "D", "D#sharing", "D#sharing#b", "E", "E#x", "E#x#y", "X", "", null};

    /** Every cell of BILLED reads its leases bare; says how many of them bill anything. */
    static int bareBillsOf(String when, Parking par) {
        int billed = 0;
        String wrong = "";
        for (String cell : BILLED) {
            for (double count : new double[] {1, 3, .25, 0}) {
                if (!sameBill(par, cell, count)) wrong += " " + cell + " over " + count + ": " + par.billFor(cell, count) + " against " + bareBill(par, cell, count);
            }
            if (par.billFor(cell, 1) > 0) billed++;
        }
        check(when + ": every cell's bill is its leases' bills, read bare, to the bit" + wrong, wrong.isEmpty());
        return billed;
    }

    /**
     * Held figures are proved by what can change them: the sums are warmed on the leases in force, each act puts other leases in force, and the same
     * cells are read again. Each act has to change a bill, or reading the old sums would pass.
     */
    static void bareBills() {
        Parking par = new Parking();
        List<HousingInventory.Stock> st = stock(10, "C07");
        check("no lease yet: no cell bills anything", bareBillsOf("a new model", par) == 0);
        List<Parking.Need> needs = List.of(need("B", "C07", "S", 20, 20, 1, RICH), need("B", "C07", "F", 10, 10, 1, RICH), need("B2", "C07", "S", 5, 5, 1, RICH),
                need("D", "C07", "L", 10, 20, 1, RICH), need("D#sharing", "C07", "F", 2, 10, 1, RICH), need("E#x#y", "C07", "F", 3, 6, 1, RICH));
        alloc(par, st, needs, List.of(), 1);
        int billed = bareBillsOf("a first allocation", par);
        check("fixture: of the cells read, B, B2, D and its sharing cell, and E with the two names before its leases' bill (" + billed + ")", billed == 7);
        check("...and D's bill is more than its sharing cell's own, E's what E#x#y pays", par.billFor("D", 1) > par.billFor("D#sharing", 1)
                && par.billFor("E", 1) == par.billFor("E#x#y", 1) && par.billFor("E#x", 1) == par.billFor("E", 1));
        Parking.State first = par.forSave();

        double before = par.billFor("B", 1);
        alloc(par, st, List.of(need("B", "C07", "S", 8, 8, 1, RICH), need("X", "C07", "F", 4, 4, 1, RICH)), List.of(), 2);
        check("fixture: the next allocation changed B's bill and gave X one", par.billFor("B", 1) != before && bareBillsOf("the next allocation", par) == 2 && par.billFor("X", 1) > 0);

        before = par.billFor("B", 1);
        par.restore(first);
        check("fixture: a snapshot restored put B's first bill back", bareBillsOf("a snapshot restored", par) == 7 && par.billFor("B", 1) > before);

        before = par.billFor("B", 1);
        par.redenominate(100);
        check("fixture: a redenomination scaled it", bareBillsOf("a redenomination", par) == 7 && near(par.billFor("B", 1), before * 100));

        par.restore(null);
        check("fixture: an older save with no parking leaves no bill", bareBillsOf("a null snapshot", par) == 0);
        par.restore(first);
        check("fixture: ...the snapshot again, read", par.billFor("D", 1) > 0);
        par.reset();
        check("fixture: a reset leaves no bill", bareBillsOf("a reset", par) == 0);
    }

    // ================================================================ the city sections, 10 to 17

    /** Two billion present-day dollars of fixture equity: HousingMarketCheck's endowment for a city, given before its first audit opens. */
    static final double ENDOWMENT = 2_000_000 * PriceLevel.FACTOR;
    /** The cars per household a motorised fixture holds its households at, since a village's own cars come slowly: the premise of the leasing sections. */
    static final double CARS = .6;
    /** Every household with a car: the premise of the shortage and the construction sections, where the cars must pass the bays. */
    static final double ALL_CARS = 1;
    /** The most months a stack ordered through the gates is waited for before its section calls the fixture failed. */
    static final int MOST_MONTHS = 60;
    /** The ask multiples the fee sensitivity prices the last month at. */
    static final double[] MULTIPLES = {.5, 1, 1.5, 2};
    /** Where the measurements are written. */
    static final java.nio.file.Path REPORT = java.nio.file.Path.of("target", "RES4-parking-report.md");
    /** A stream the game's own monthly reports are written to, so the log keeps the harness's lines. */
    static final PrintStream QUIET = new PrintStream(new OutputStream() {
        @Override public void write(int b) { }
        @Override public void write(byte[] b, int off, int len) { }
    });
    /** Every figure the measurements print, to be asserted finite. */
    static final List<Double> FIGURES = new ArrayList<>();

    static double fig(double v) { FIGURES.add(v); return v; }
    static double ratio(double a, double b) { return b != 0 ? a / b : 0; }
    static String codeOf(int recipe) { HousingForms.Form f = HousingForms.of(recipe); return f == null ? "#" + recipe : f.code(); }

    static BuildingsTemplate template(Game g, String code) { return g.getBuildingManager().getTemplate(form(code).id()); }

    /** Business investment and the auto-builder held, as HousingMarketCheck.holdHousingFixture holds a city's stock still. */
    static void hold(Game g) {
        for (String sector : Sectors.KEYS) g.getBusinessInvestment().holdSector(sector);
        g.getBusinessInvestment().holdBranches();
        g.getAutoBuilder().setOn(false, null);
    }

    /**
     * The probe village as RES4 asserts it: no household buys a home from its first month (HomeMarket.startsBuying off while the
     * village is built, HomeMarket.setHouseholdBuying(false) after). With owners the market sets a recipe's common share from the
     * titles, so a fixture that strikes a share by the facility's own transfer would see it reset, and a form with a household title
     * cannot be retired. The market still strikes its charges and runs its cohorts. A section about homes (HomeMarketCheck,
     * SaveFileCheck) uses city(), where they buy.
     */
    static Game ownerFreeCity(String label) {
        HomeMarket.startsBuying = false;
        try { return ownerFree(city(label)); }
        finally { HomeMarket.startsBuying = true; }
    }

    /** A loaded or rebuilt city's market, which starts buying again (nothing of it is saved): off, for a fixture that plays months as RES4's. */
    static Game ownerFree(Game g) {
        g.getSectors().realEstate().homeMarket().setHouseholdBuying(false);
        return g;
    }

    /** Today's city: the probe village with its depot and market, held, with the cash, the ground and Real Estate's equity a fixture builds on. */
    static Game city(String label) {
        Game g = LongPlaytest.probeTodayCity(GameFiles.scratch(label), null);
        hold(g);
        g.setCashForTest(2 * ENDOWMENT);
        g.getSectors().realEstate().setCash(ENDOWMENT);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 20_000_000);
        return g;
    }

    /** An order for n of a form's structures, standing at once or through the gates (the depot, the crews and the cash). */
    static boolean build(Game g, String code, long n, boolean standing) {
        PrintStream was = System.out;
        System.setOut(QUIET);
        try { return g.buildStack(template(g, code), n, standing) == Game.BuildResult.SUCCESS; }
        finally { System.setOut(was); }
    }

    /** Every housing form but this one retired, its ground released, as loadedDoorCensus clears a city for its fixture. */
    static void keepOnly(Game g, String code) {
        var bm = g.getBuildingManager();
        for (BuildingsTemplate t : bm.getTemplatesBySector(Sectors.REAL_ESTATE))
            if (t.getHousingRecipe() != null && t.getId() != form(code).id() && bm.getQuantity(t.getId()) > 0) {
                long removed = bm.retire(t, bm.getQuantity(t.getId()));
                g.getLandManager().release(removed * t.getLandSqFt(), t.getSector(), Game.groundUse(t));
            }
    }

    /** The structures of a form standing, and on site: the most of its dwellings' stock rows, which each carry the whole stack. */
    static long standing(Game g, String code) {
        return g.getBuildingManager().getHousingInventory().stock().stream().filter(s -> s.key().recipe() == form(code).id())
                .mapToLong(HousingInventory.Stock::structures).max().orElse(0);
    }
    static long onSite(Game g, String code) {
        return g.getBuildingManager().getHousingInventory().stock().stream().filter(s -> s.key().recipe() == form(code).id())
                .mapToLong(HousingInventory.Stock::pipelineStructures).max().orElse(0);
    }

    /** Households brought up to this many cars each: the premise a section states, held before each month it strikes the bays on. */
    static void motorise(Game g, double perHousehold) {
        for (Household h : g.getHouseholdBalance().cells()) if (h.cars < perHousehold) h.cars = perHousehold;
    }

    /** A cohort's place in (cell, home) order. */
    static String slot(String cell, HousingInventory.Key home) { return String.format("%-12s %6d %s", cell, home.recipe(), home.dwelling()); }

    static Parking.Lease both(Parking.Lease a, Parking.Lease b) {
        return new Parking.Lease(a.cell(), a.home(), a.optional() + b.optional(), a.extra() + b.extra(), a.bill() + b.bill());
    }

    /** One month, the game's own reports out of the log, the households motorised first when a section says how many cars. */
    static void play(Game g, double cars) {
        if (cars > 0) motorise(g, cars);
        PrintStream was = System.out;
        System.setOut(QUIET);
        try { g.toggleNextMonth(); }
        finally { System.setOut(was); }
    }

    static double carsOf(Game g) {
        double sum = 0;
        for (Household h : g.getHouseholdBalance().cells()) sum += h.totalCars();
        return sum;
    }

    static double parkingLet(Game g) {
        return g.getSectors().realEstate().statement().otherParts.getOrDefault(Sector.PARKING_LET, 0.0);
    }

    /** HousingMarketCheck.audits: the pools' and the households' residual of the month within the money audit's tolerance. */
    static void audits(Game g) {
        var a = g.getLastMoneyAudit();
        var h = g.getLastHouseholdsAudit();
        check("month " + g.getMonth() + " pools conserve money (residual " + a.residual + ")",
                Math.abs(a.residual) <= MoneyAudit.tolerance(Math.abs(a.before) + Math.abs(a.after) + a.inflows + a.outflows));
        check("month " + g.getMonth() + " households conserve money (residual " + h.residual + ")",
                Math.abs(h.residual) <= MoneyAudit.tolerance(h.moved() + Math.abs(h.before) + Math.abs(h.after)));
    }

    // ---------------------------------------------------------------- 10

    static void played() {
        Game g = ownerFreeCity("res4-played");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        var bm = g.getBuildingManager();
        var re = g.getSectors().realEstate();
        Parking par = re.parking();
        check("fixture: the housing market is active and a Construction Depot stands",
                re.housingMarket().active() && bm.getQuantity(bm.getTemplateByName("Construction Depot").getId()) > 0);
        check("fixture: 3 C08 and 4 C07 stand at once", build(g, "C08", 3, true) && build(g, "C07", 4, true));
        check("fixture: 3 C08 and 3 C07 are ordered through the gates and are on site",
                build(g, "C08", 3, false) && build(g, "C07", 3, false) && onSite(g, "C08") == 3 && onSite(g, "C07") == 3);
        g.getCohorts().migrate(450);
        int c08 = form("C08").id(), c07 = form("C07").id();
        double receipts = 0, let = 0;
        int leasing = 0;
        boolean sawC08 = false, sawC07 = false;
        int quoted = 0;
        for (int i = 0; i < 12; i++) {
            double struckShare = par.realEstateReceipts(), struck = par.receipts();
            play(g, CARS);
            String m = "month " + g.getMonth();
            for (Parking.Pool p : par.pools()) identity(m + " pool " + p.recipe(), p);
            audits(g);
            Parking.State quoteState = par.forSave();
            double quote = 0;
            for (Parking.PoolState p : quoteState.pools) if (p.lettable > 0) quote += p.addedNeed * p.ask;
            quote = quoteState.newCarWeight > 0 ? quote / quoteState.newCarWeight : 0;
            check(m + ": the next car's quote (" + par.newCarParking() + ") is struck at the asks the month repriced to (" + quote + ") (REV-RES4 3)",
                    par.newCarParking() == quote);
            if (par.newCarParking() > 0) quoted++;
            close(m + ": Real Estate's parkingLet is its share of the bills struck the month before", parkingLet(g), struckShare, 1e-9);
            double billed = g.getHouseholdBalance().getLastParkingBilled();
            double unsettled = struck - billed;
            check(m + ": the households were billed no more than was struck (" + billed + " of " + struck + ")", billed <= struck + 1e-9 * Math.max(1, struck));
            check(m + ": ...and what they were not billed went unsettled (" + unsettled + " of the unsettled rent line "
                    + g.getHouseholdBalance().getUnsettledRent() + ")", unsettled <= g.getHouseholdBalance().getUnsettledRent() + 1e-9 * Math.max(1, struck));
            boolean bare = true;
            for (Household h : g.getHouseholdBalance().cells()) bare &= sameBill(par, h.key(), 1) && sameBill(par, h.key(), h.households);
            check(m + ": every household cell's bill is its leases' bills, read bare, to the bit (KT4)", bare);
            if (!par.leases().isEmpty()) leasing++;
            receipts += par.receipts();
            let += parkingLet(g);
            sawC08 |= par.pool(c08) != null && par.pool(c08).leased() > 0;
            sawC07 |= par.pool(c07) != null && par.pool(c07).leased() > 0;
            System.out.printf("   %s: %d lease cohorts, %.1f bays let, bills %.6g, billed %.6g, Real Estate booked %.6g, cars %.1f%n",
                    m, par.leases().size(), par.leases().stream().mapToDouble(Parking.Lease::bays).sum(), par.receipts(), billed, parkingLet(g), carsOf(g));
        }
        check("not vacuous: leases were struck in " + leasing + " of 12 months, bills struck " + receipts + ", booked by Real Estate " + let,
                leasing > 0 && receipts > 0 && let > 0);
        check("...and both the C08 and the C07 pool let bays", sawC08 && sawC07);
        check("...and the next car was quoted a positive fee in " + quoted + " of 12 months, so the quote checks are not vacuous", quoted > 0);
        check("...the stacks ordered through the gates completed into supply (C08 " + standing(g, "C08") + " standing, " + onSite(g, "C08")
                + " on site)", standing(g, "C08") > 3 && par.pool(c08).supply() == standing(g, "C08") * form("C08").recipe().sharedParking());
    }

    // ---------------------------------------------------------------- 11

    static void commonPool() {
        Game g = ownerFreeCity("res4-common");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        var re = g.getSectors().realEstate();
        Parking par = re.parking();
        check("fixture: 6 C08 and 3 C07 stand", build(g, "C08", 6, true) && build(g, "C07", 3, true));
        g.getCohorts().migrate(450);
        for (int i = 0; i < 3; i++) play(g, CARS);
        int id = form("C08").id();
        check("fixture: the C08 pool lets bays at its ask and holds none of the facility in common (" + par.pool(id).leased() + " bays, share "
                + par.pool(id).commonShare() + ")", par.pool(id).leased() > 0 && par.pool(id).commonShare() == 0);
        par.transferToCommon(id, .4);
        check("a transfer between months: .4 of the facility is the common account's", near(par.pool(id).commonShare(), .4));
        String line = "+ " + re.key() + " ParkingCommon";
        boolean received = false, owed = false;
        double paidBefore = 0;
        for (int month = 1; month <= 4; month++) {
            if (month == 3) par.transferToCommon(id, .2);
            Parking.Pool a = par.pool(id);
            double struckShare = par.realEstateReceipts();
            // what the facility's owners owe is its carry as they are billed it (HO1): no property tax, which their titles pay, and the manager's own service with its sales tax
            double in = a.billedShare() * a.receipts(), due = a.billedShare() * a.commonCarry();
            double cash = a.commonCash() + in, paid = Math.min(cash, due);
            if (month == 1) {
                check("the transfer's own month bills at the share struck before it: billedShare " + a.billedShare() + " against share " + a.commonShare()
                        + ", Real Estate books every bill", a.billedShare() == 0 && near(a.commonShare(), .4) && near(struckShare, par.receipts()));
            } else if (month == 3) {
                check("a second transfer: the month bills at " + a.billedShare() + ", the share struck before it, against share " + a.commonShare(),
                        near(a.billedShare(), .4) && near(a.commonShare(), .6));
            } else if (month == 2) {
                check("the month after the transfer bills at the share it was struck at (" + a.billedShare() + ")", near(a.billedShare(), .4));
            }
            play(g, CARS);
            Parking.Pool b = par.pool(id);
            String m = "month " + g.getMonth();
            close(m + ": the common account received billedShare x receipts (" + a.billedShare() + " x " + a.receipts() + ")", b.commonReceived(), in, 1e-9);
            close(m + ": ...and paid out of its cash as far as the facility's carry share went", b.recovered(), paid, 1e-9);
            // The households' settlement runs before the bank's step in the month, so the bank's interest on the account's cash
            // (REV-RES4 4) lands on what settleCommon left.
            close(m + ": its cash is what settleCommon leaves, and the bank's interest on it (" + b.commonInterest() + ") after", b.commonCash(), cash - paid + b.commonInterest(), 1e-9);
            check(m + ": the owners' carry leaves the property tax to their titles (" + a.commonCarry() + " of " + a.carry() + ", service " + a.service() + ")", a.commonCarry() > 0 && a.service() > 0 && a.service() < a.commonCarry());
            close(m + ": its call due is what it could not pay", b.callDue(), a.callDue() + due - paid, 1e-9);
            close(m + ": Real Estate booked only its own share of the bills as parkingLet", parkingLet(g), struckShare, 1e-9);
            // The recovered carry is booked at the households' settlement, after Real Estate's strike: upkeep sold waits in the pending
            // ledger for its next strike (HL1: MoneyAudit counts it with the seller's pool), so the statement shows it a month on.
            close(m + ": ...and the recovered carry is booked as upkeep sold, banked at Real Estate's next strike", re.pending().upkeepSold, paid, 1e-9);
            close(m + ": ...and last month's recovered carry was banked at this month's", re.statement().otherParts.getOrDefault(Sector.UPKEEP_SOLD, 0.0), paidBefore, 1e-9);
            paidBefore = paid;
            close(m + ": the audit's ParkingCommon line is what the households paid in", g.getLastMoneyAudit().figures.getOrDefault(line, 0.0), in, 1e-9);
            close(m + ": ...and the game reads the same figure", g.getLastParkingCommonReceived(), in, 1e-9);
            audits(g);
            received |= in > 0;
            owed |= b.callDue() > 0;
            System.out.printf("   %s: bills %.6g at share %.2f, common in %.6g, paid %.6g, cash %.6g, call due %.6g (carry share %.6g)%n",
                    m, a.receipts(), a.billedShare(), in, paid, b.commonCash(), b.callDue(), due);
        }
        check("not vacuous: the common account took in money, and the facility's carry left it owing or paid", received && (owed || par.pool(id).recovered() > 0));
    }

    // ---------------------------------------------------------------- 12

    static void construction() {
        Game g = ownerFreeCity("res4-construction");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        var bm = g.getBuildingManager();
        Parking par = g.getSectors().realEstate().parking();
        keepOnly(g, "C08");
        int id = form("C08").id();
        double shared = form("C08").recipe().sharedParking();
        check("fixture: 2 C08 stand and no other housing does", build(g, "C08", 2, true));
        g.getCohorts().migrate(450);
        for (int i = 0; i < 2; i++) play(g, ALL_CARS);
        Parking.Pool before = par.pool(id);
        check("fixture: the pool stands at 2 x " + shared + " bays (" + before.supply() + ")", before.supply() == 2 * shared && before.structures() == 2);
        boolean ordered = build(g, "C08", 2, false);
        check("a stack of 2 ordered through the gates, a depot present, is on site (" + onSite(g, "C08") + " structures)", ordered && onSite(g, "C08") == 2);
        play(g, ALL_CARS);
        Parking.Pool during = par.pool(id);
        check("on site it adds no supply: S stays " + during.supply() + " with " + onSite(g, "C08") + " structures still on site",
                standing(g, "C08") == 2 && onSite(g, "C08") > 0 && during.supply() == before.supply() && during.structures() == 2);
        boolean exact = true, balanced = true, monotone = true;
        double last = during.supply();
        int months = 1;
        while (onSite(g, "C08") > 0 && months < MOST_MONTHS) {
            play(g, ALL_CARS);
            months++;
            Parking.Pool p = par.pool(id);
            exact &= p.supply() == standing(g, "C08") * shared && p.structures() == standing(g, "C08");
            balanced &= Math.abs(p.supply() - (p.included() + p.leased() + p.vacant())) <= MoneyAudit.tolerance(p.supply())
                    && p.included() >= 0 && p.leased() >= 0 && p.vacant() >= 0;
            monotone &= p.supply() >= last;
            last = p.supply();
        }
        check("the stack completed in " + months + " months (" + standing(g, "C08") + " standing, " + onSite(g, "C08") + " on site)",
                onSite(g, "C08") == 0 && standing(g, "C08") == 4);
        check("every month the pool's supply was the standing structures x " + shared + " exactly, S = I + L + V, and it never fell", exact && balanced && monotone);
        check("on completion the pool's supply grew by exactly 2 x " + shared + " (" + before.supply() + " to " + par.pool(id).supply() + ")",
                par.pool(id).supply() == before.supply() + 2 * shared);
        play(g, ALL_CARS);
        Parking.Pool full = par.pool(id);
        long k = 2;
        BuildingsTemplate t = template(g, "C08");
        long removed = bm.retire(t, k);
        g.getLandManager().release(removed * t.getLandSqFt(), t.getSector(), Game.groundUse(t));
        play(g, ALL_CARS);
        Parking.Pool trimmed = par.pool(id);
        check("fixture: " + k + " structures were retired (" + removed + ") and " + standing(g, "C08") + " stand", removed == k && standing(g, "C08") == 4 - k);
        check("retiring " + k + " trims the supply by exactly " + k + " x " + shared + " (" + full.supply() + " to " + trimmed.supply() + ")",
                trimmed.supply() == full.supply() - k * shared);
        check("the bays were let past what is left before the trim (" + full.leased() + " let, " + trimmed.lettable() + " lettable after): the trim bites",
                full.leased() > trimmed.lettable());
        check("no lease is left past the trimmed lettable (" + trimmed.leased() + " of " + trimmed.lettable() + ")",
                trimmed.leased() <= trimmed.lettable() + MoneyAudit.tolerance(trimmed.lettable()));
        identity("after the trim", trimmed);
        audits(g);
    }

    // ---------------------------------------------------------------- 13

    static void shortage() {
        Game g = ownerFreeCity("res4-shortage");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        Parking par = g.getSectors().realEstate().parking();
        keepOnly(g, "C08");
        check("fixture: 4 C08 stand and no other housing does", build(g, "C08", 4, true));
        g.getCohorts().migrate(450);
        for (int i = 0; i < 4; i++) play(g, ALL_CARS);
        int id = form("C08").id();
        Parking.Pool p = par.pool(id);
        List<Parking.Need> rawNeeds = List.copyOf(par.lastNeeds());
        double rawDemand = rawNeeds.stream().filter(n -> n.home().recipe() == id).mapToDouble(Parking.Need::bays).sum();
        check("fixture: the actual raw bay need passes the pool's lettable bays (" + rawDemand + " against " + p.lettable() + ")", rawDemand > p.lettable());
        close("raw need is funded demand plus priced-out and no-supply need", rawNeeds.stream().mapToDouble(Parking.Need::bays).sum(),
                par.pools().stream().mapToDouble(Parking.Pool::demand).sum() + par.pricedOut() + par.noSupply(), 1e-9);
        // The parking month struck again on a copy of the pools, so the city's own books (Real Estate's booking, the households' bills) are untouched.
        Parking again = new Parking();
        again.restore(par.forSave());
        double before = carsOf(g);
        again.month(g, HouseholdBalance.HousingRoute.NONE);
        double after = carsOf(g);
        check("the parking month deletes no car: the households' cars were " + before + " and are " + after,
                before > 0 && Double.compare(before, after) == 0);
        Parking.Need excluded = again.lastNeeds().stream().filter(n -> n.home().recipe() == id && n.bays() > 0
                && Double.isFinite(n.slack()) && n.slack() < again.pool(id).ask()).findFirst().orElse(null);
        check("budget exclusion actually reaches a car-owning cohort: " + (excluded == null ? "none" : excluded.cell() + " slack " + excluded.slack())
                + " against bay fee " + again.pool(id).ask() + ", priced out " + again.pricedOut(), again.pricedOut() > 0 && excluded != null);
        double unserved = par.unservedByCell().values().stream().mapToDouble(Double::doubleValue).sum();
        double reasons = par.fullPool() + par.pricedOut() + par.noSupply();
        check("cars with no bay are counted: unserved " + unserved + " > 0", unserved > 0);
        close("...and split into its reasons: fullPool " + par.fullPool() + " + pricedOut " + par.pricedOut() + " + noSupply " + par.noSupply(), reasons, unserved, 1e-9);
        check("...the played city actually has cars priced out (" + par.pricedOut() + ")", par.pricedOut() > 0);
        boolean within = true;
        for (Parking.Pool q : par.pools()) within &= q.leased() <= q.lettable() + MoneyAudit.tolerance(q.lettable());
        check("every pool lets no more than its lettable bays (C08: " + par.pool(id).leased() + " of " + par.pool(id).lettable() + ")", within);
        check("the pool's own unserved is what its households could not park (" + par.pool(id).unserved() + ")", par.pool(id).unserved() > 0);
        System.out.printf("   cars %.1f; noHome %.2f outside %.2f; fullPool %.2f pricedOut %.2f noSupply %.2f; C08 let %.2f of %.2f, demand %.2f%n",
                after, par.noHome(), par.outside(), par.fullPool(), par.pricedOut(), par.noSupply(), p.leased(), p.lettable(), par.pool(id).demand());
        fundedShortage(g, par, rawNeeds, id);
        play(g, ALL_CARS);
        identity("the month after", par.pool(id));
        audits(g);
    }

    /** A separate funding counterfactual on copies; no original city budget, car or book is changed. */
    static void fundedShortage(Game g, Parking live, List<Parking.Need> rawNeeds, int recipe) {
        var bm = g.getBuildingManager();
        var em = g.getEconomyManager();
        Parking.State saved = live.forSave();
        double carsBefore = carsOf(g);
        Parking control = new Parking(), funded = new Parking();
        control.restore(saved); funded.restore(saved);
        List<Parking.Need> fundedNeeds = new ArrayList<>();
        for (Parking.Need n : rawNeeds) {
            Parking.Pool pool = funded.pool(n.home().recipe());
            double slack = n.slack();
            if (pool != null && pool.lettable() > 0) {
                double cost = n.households() > 0 ? n.bays() * pool.ask() / n.households() : 0;
                slack = cost + pool.ask(); // Actual per-household bay cost, plus one bay of headroom.
            }
            fundedNeeds.add(new Parking.Need(n.cell(), n.home(), n.households(), n.cars(), n.privateUsed(),
                    n.includedUsed(), n.optional(), n.extra(), slack));
        }
        IntFunction<Parking.Capital> capitals = id -> {
            HousingForms.Form f = HousingForms.of(id);
            BuildingsTemplate t = bm.getTemplate(id);
            return f == null || t == null ? null : Parking.capital(f,
                    Math.max(0, em.housingStructureValue(t)), Math.max(0, em.housingLandValue(t)));
        };
        IntToDoubleFunction carry = id -> bm.getTemplate(id) == null ? 0 : em.housingCarry(bm.getTemplate(id));
        IntFunction<Parking.CommonCost> common = id -> {
            if (bm.getTemplate(id) == null) return null;
            EconomyManager.CarryParts parts = em.housingCarryParts(bm.getTemplate(id));
            double service = em.managementBill(parts.payroll());
            return new Parking.CommonCost(parts.repairs() + parts.power() + parts.water() + service, service);
        };
        // Both copies start from the same actual pools, stock and incumbents. Only the second input's slack differs.
        var stock = bm.getHousingInventory().stock();
        var incumbents = live.leases();
        control.allocate(stock, capitals, carry, common, rawNeeds, incumbents, g.getMonth());
        funded.allocate(stock, capitals, carry, common, fundedNeeds, incumbents, g.getMonth());
        Parking.Pool pool = funded.pool(recipe);
        double raw = rawNeeds.stream().filter(n -> n.home().recipe() == recipe).mapToDouble(Parking.Need::bays).sum();
        check("copied actual budgets reach exclusion before the funding counterfactual", control.pricedOut() > 0);
        close("funding the copy preserves the actual raw C08 bay need", pool.demand(), raw, 1e-9);
        check("the separately funded shortage fills the pool and counts its unserved cars", funded.pricedOut() == 0 && funded.fullPool() > 0
                && pool.leased() <= pool.lettable() && pool.lettable() - pool.leased() <= FamilyModel.packingRounding(pool.lettable()));
        close("...its unchanged raw need is leased or still unserved", pool.leased() + pool.unserved(), raw, 1e-9);
        close("...funding changes no no-supply need", funded.noSupply(), control.noSupply(), 1e-9);
        identity("separately funded C08 copy", pool);
        check("both copied allocations leave the original cars, parking books and raw budgets unchanged",
                Double.compare(carsBefore, carsOf(g)) == 0 && sameBits(saved, live.forSave()) && rawNeeds.equals(live.lastNeeds()));
    }

    // ---------------------------------------------------------------- 14

    static void titles() {
        Game g = ownerFreeCity("res4-titles");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        var inv = g.getBuildingManager().getHousingInventory();
        Parking par = g.getSectors().realEstate().parking();
        check("fixture: 8 C07 stand", build(g, "C07", 8, true));
        for (int i = 0; i < 2; i++) play(g, CARS);
        int id = form("C07").id();
        HousingInventory.Key key = key("C07", "L");
        HousingRecipe.Dwelling d = dwelling("C07", "L");
        HousingInventory.Owner re = HousingInventory.Owner.REAL_ESTATE, hh = HousingInventory.Owner.HOUSEHOLD, estate = HousingInventory.Owner.ESTATE;
        double total = standing(g, "C07") * d.count() * d.includedParking();
        double includedBefore = par.pool(id).included();
        double vacant = inv.vacant(key, re);
        check("fixture: the L homes carry included rights (" + d.includedParking() + " each) and some stand vacant (" + vacant + ")", d.includedParking() > 0 && vacant > 2);
        double a = vacant / 2;
        double reBefore = Parking.includedRights(inv, key, re, d), hhBefore = Parking.includedRights(inv, key, hh, d), estateBefore = Parking.includedRights(inv, key, estate, d);
        inv.transfer(key, re, hh, a, 0);
        inv.transfer(key, hh, estate, a / 2, 0);
        double reNow = Parking.includedRights(inv, key, re, d), hhNow = Parking.includedRights(inv, key, hh, d), estateNow = Parking.includedRights(inv, key, estate, d);
        check("a part of the title moved between owners: " + a + " homes to a household, half of them on to an estate",
                near(inv.owned(key, hh), a / 2) && near(inv.owned(key, estate), a / 2));
        check("the included rights moved with the titles exactly: real estate " + reBefore + " to " + reNow + ", household " + hhBefore + " to " + hhNow
                + ", estate " + estateBefore + " to " + estateNow,
                near(reBefore - reNow, a * d.includedParking()) && near(hhNow - hhBefore, a / 2 * d.includedParking()) && near(estateNow - estateBefore, a / 2 * d.includedParking()));
        double sum = reNow + hhNow + estateNow + Parking.includedRights(inv, key, HousingInventory.Owner.OUTBOUND, d);
        check("...the owners' rights still sum to the structures' (" + sum + " against " + total + ")", near(sum, total) && near(par.pool(id).included(), includedBefore));
        play(g, CARS);
        Parking.Pool p = par.pool(id);
        check("the pool's I is unchanged by the transfer, struck again the next month (" + includedBefore + " to " + p.included() + ")", near(p.included(), includedBefore));
        identity("the month after the transfer", p);
        check("...and the rights the owners hold still sum to I (" + (Parking.includedRights(inv, key, re, d) + Parking.includedRights(inv, key, hh, d)
                        + Parking.includedRights(inv, key, estate, d)) + ")",
                near(Parking.includedRights(inv, key, re, d) + Parking.includedRights(inv, key, hh, d) + Parking.includedRights(inv, key, estate, d), p.included()));
        audits(g);
    }

    // ---------------------------------------------------------------- 15

    static void allocated() {
        Game g = new Game(GameFiles.scratch("res4-allocated"));
        g.run();
        var bm = g.getBuildingManager();
        var em = g.getEconomyManager();
        var re = g.getSectors().realEstate();
        var market = re.housingMarket();
        var inv = bm.getHousingInventory();
        Parking par = re.parking();
        for (HousingForms.Form f : HousingForms.ALL) bm.addStack(bm.getTemplate(f.id()), 2, true);
        // The quote and the pools struck at one instant, as HousingMarketCheck strikes an unbuilt form's: the prices of the month do not move between them.
        market.clear(g, List.of(new HousingChoice.Demand("planner-adults", 80, 2, 0, true, 0, false, 1000)));
        par.month(g, HouseholdBalance.HousingRoute.NONE);
        double interest = re.carriedInterest(), basis = 0;
        var classes = market.classes();
        Map<HousingInventory.Key, HousingMarket.ClassState> byKey = new java.util.HashMap<>();
        for (var c : classes) byKey.put(new HousingInventory.Key(c.recipe, c.dwelling), c);
        for (HousingInventory.Stock s : inv.stock()) {
            var c = byKey.get(s.key());
            if (c != null) basis += (c.homes + s.pipeline()) * c.capital;
        }
        int lets = 0;
        for (HousingForms.Form f : HousingForms.ALL) {
            BuildingsTemplate t = bm.getTemplate(f.id());
            double structures = standing(g, f.code());
            double structure = Math.max(0, em.housingStructureValue(t)), land = Math.max(0, em.housingLandValue(t));
            double phi = Parking.capital(f, structure, land).phi();
            double carry = em.housingCarry(t);
            Parking.Pool p = par.pool(f.id());
            double pool = p == null ? 0 : p.carry();
            double homes = 0;
            for (HousingRecipe.Dwelling d : f.recipe().mix()) {
                var c = byKey.get(new HousingInventory.Key(f.id(), d.id()));
                if (c == null) continue;
                var row = inv.stock().stream().filter(s -> s.key().equals(new HousingInventory.Key(f.id(), d.id()))).findFirst().orElseThrow();
                double debt = basis > 0 && c.homes + row.pipeline() > 0 ? interest * c.capital / basis : 0;
                homes += d.count() * (c.carry - debt);
            }
            boolean lettable = f.recipe().sharedParking() > f.recipe().mix().stream().mapToDouble(d -> d.count() * d.includedParking()).sum();
            if (lettable) lets++;
            check(f.code() + ": " + structures + " built" + (lettable ? ", it lets bays" : ", it lets none") + ": phi " + phi + ", project carry " + carry,
                    structures >= 2 && (lettable ? phi > 0 : phi < 1e-9));
            close(f.code() + ": the pool's carry is phi x the project's carry x structures", pool, phi * carry * structures, 1e-9);
            close(f.code() + ": the homes carry (1 - phi) x the project's carry per structure", homes, (1 - phi) * carry, 1e-9);
            close(f.code() + ": the pool's carry per structure and the homes' sum to the project's carry", pool / structures + homes, carry, 1e-9);
        }
        check("every form that lets bays was built and measured (" + lets + " of " + HousingForms.ALL.size() + ")", lets > 0);
        System.out.printf("   Real Estate's carried interest at the strike: %.9g, the debt share read off the classes that stand%n", interest);
    }

    // ---------------------------------------------------------------- 16

    static void reload() throws Exception {
        Game g = ownerFreeCity("res4-reload");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        Parking par = g.getSectors().realEstate().parking();
        check("fixture: 5 C08 and 4 C07 stand", build(g, "C08", 5, true) && build(g, "C07", 4, true));
        g.getCohorts().migrate(450);
        play(g, 0);
        // What an older version saved: a city whose households own no car yet, so no bay was let and none was booked or billed.
        check("fixture: the households own no car yet and no bay is let (cars " + carsOf(g) + ", bills " + par.receipts() + ")",
                carsOf(g) == 0 && par.leases().isEmpty() && par.receipts() == 0 && parkingLet(g) == 0);
        g.awaitSaves();
        check("the early city saves natively (slot 10)", g.saveGame(10, "RES4 before any car").whole());
        GameFiles earlyFiles = g.getGameFiles();
        // The early public checkpoint remains immutable while a private copy grows into the mature scenario.
        g.awaitSaves();
        SaveWriter.Job seed = g.prepareSaveForChecks(0, "RES4 mature seed");
        GameFiles matureFiles = GameFiles.scratch("res4-reload-mature");
        check("fixture: the mature scenario has a whole private native seed",
                new SaveWriter.Job(matureFiles, 0, seed.data(), seed.history(), seed.map()).write().whole());
        g = new Game(matureFiles);
        g.loadGameSave(0);
        check("fixture: the mature seed loads through the game", g.getLoadFailure() == null);
        hold(g);
        ownerFree(g);
        check("fixture: the mature seed retains the early month and every parking figure",
                g.getMonth() == seed.data().getMonth() && sameBits(par.forSave(), g.getSectors().realEstate().parking().forSave())
                        && new Gson().toJson(par.forSave()).equals(new Gson().toJson(g.getSectors().realEstate().parking().forSave())));
        par = g.getSectors().realEstate().parking();
        for (int i = 0; i < 3; i++) play(g, CARS);
        int id = form("C08").id();
        par.transferToCommon(id, .3);
        play(g, CARS);
        play(g, CARS);
        check("fixture: bays are let (" + par.leases().size() + " cohorts, bills " + par.receipts() + ") and a share is held in common ("
                + par.pool(id).commonShare() + ", billed at " + par.pool(id).billedShare() + ")",
                !par.leases().isEmpty() && par.receipts() > 0 && near(par.pool(id).commonShare(), .3) && near(par.pool(id).billedShare(), .3));
        Gson gson = new Gson();
        g.awaitSaves();
        check("the city saves natively (slot 10)", g.saveGame(10, "RES4 parking").whole());
        Game back = new Game(g.getGameFiles());
        back.loadGameSave(10);
        hold(back);
        ownerFree(back);   // RES4's facility alone: a loaded city's market buys for households again, and no title may move a recipe's common share
        Parking loaded = back.getSectors().realEstate().parking();
        check("the loaded city's parking is the saved city's, every figure", gson.toJson(par.forSave()).equals(gson.toJson(loaded.forSave())) && sameBits(par.forSave(), loaded.forSave()));
        check("...and its lease cohorts, bills and common account read the same", loaded.leases().equals(par.leases()) && loaded.receipts() == par.receipts()
                && loaded.commonCash() == par.commonCash() && loaded.callDue() == par.callDue());
        play(g, CARS);
        play(back, CARS);
        check("both advance one month: the leases are equal to the bit", g.getSectors().realEstate().parking().leases().equals(loaded.leases()));
        check("...the whole of the parking state is, to the bit and as saved text", sameBits(par.forSave(), loaded.forSave()) && gson.toJson(par.forSave()).equals(gson.toJson(loaded.forSave())));
        check("...Real Estate's parkingLet is (" + parkingLet(g) + ")", Double.compare(parkingLet(g), parkingLet(back)) == 0);
        check("...the households' parking bill is (" + g.getHouseholdBalance().getLastParkingBilled() + ")",
                Double.compare(g.getHouseholdBalance().getLastParkingBilled(), back.getHouseholdBalance().getLastParkingBilled()) == 0);
        audits(g);
        audits(back);

        // A save from before RES4 has no parking at all: the early save, with the key taken out.
        JsonObject saved = JsonParser.parseString(Files.readString(earlyFiles.saveFile(10))).getAsJsonObject();
        check("the save carries the parking by name", saved.has("parking"));
        GameFiles oldFiles = GameFiles.scratch("res4-reload-old");
        Files.createDirectories(oldFiles.savesDirectory());
        if (Files.exists(earlyFiles.historyFile(10))) Files.copy(earlyFiles.historyFile(10), oldFiles.historyFile(10));
        if (Files.exists(earlyFiles.mapFile(10))) Files.copy(earlyFiles.mapFile(10), oldFiles.mapFile(10));
        Game old = new Game(oldFiles);
        saved.remove("parking");
        Files.writeString(oldFiles.saveFile(10), gson.toJson(saved));
        old.loadGameSave(10);
        check("fixture: the old save loads through the game", old.getLoadFailure() == null);
        hold(old);
        ownerFree(old);   // RES4's facility alone, as for `back`
        Parking none = old.getSectors().realEstate().parking();
        boolean noBills = true;
        for (Household h : old.getHouseholdBalance().cells()) noBills &= none.billFor(h.key(), 1) == 0 && none.billFor(h.key(), h.households) == 0;
        check("an old save (no parking key) loads with no leases, no receipts and no bill for any cell",
                none.leases().isEmpty() && none.receipts() == 0 && none.pools().isEmpty() && noBills && !old.getHouseholdBalance().cells().isEmpty());
        play(old, CARS);
        check("...its next month strikes the leases afresh (" + none.leases().size() + " cohorts, bills " + none.receipts() + ")", !none.leases().isEmpty() && none.receipts() > 0);
        for (Parking.Pool p : none.pools()) identity("the old save's month, pool " + p.recipe(), p);
        audits(old);
        double struck = none.receipts(), struckShare = none.realEstateReceipts();
        play(old, CARS);
        close("...and the month after bills what it struck: the households pay the bays and Real Estate books its share", old.getHouseholdBalance().getLastParkingBilled(), struck, 1e-9);
        close("...Real Estate's parkingLet is the struck share", parkingLet(old), struckShare, 1e-9);
        for (Parking.Pool p : none.pools()) identity("the old save's second month, pool " + p.recipe(), p);
        audits(old);
    }

    // ---------------------------------------------------------------- 18 (called after 17: its sections write a report, this one sits with the city's)

    /** The census of the cells the family matrix does not hold, as Game wired it: HouseholdBalance keeps it private, so a fixture that holds a cell at none for a month reads it back. */
    @SuppressWarnings("unchecked")
    static ToDoubleFunction<Household> outsideCensusOf(HouseholdBalance hb) throws Exception {
        java.lang.reflect.Field f = HouseholdBalance.class.getDeclaredField("outsideCensus");
        f.setAccessible(true);
        return (ToDoubleFunction<Household>) f.get(hb);
    }

    /**
     * REV-RES4 1: a cell holding a lease whose households fall to exactly none before the settlement. The leases standing at the top of
     * a month were struck at the last clearing, on the census then (Game's own); the month's settlement bills them. The cell is held
     * at none for the month, so the settlement meets a cell with a booked bay bill and nobody to bill. Real Estate books its share of
     * every bill struck, so the bill the households were not charged is unsettled rent, whole, or the households' money audit does
     * not close (the pool holds half its facility in common, so the bill reaches the audit as the common account's receipts too). The
     * cell is a tenant as well, and the landlords booked its rent in full: its rent is unsettled, whole, beside the bay bill, or the
     * audit is out by exactly that rent (the settlement's zero branch had added the per-household rent times none, which is none).
     */
    static void emptyCell() throws Exception {
        Game g = ownerFreeCity("res4-empty-cell");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        HouseholdBalance hb = g.getHouseholdBalance();
        Parking par = g.getSectors().realEstate().parking();
        check("fixture: 3 C08 and 4 C07 stand at once", build(g, "C08", 3, true) && build(g, "C07", 4, true));
        g.getCohorts().migrate(450);
        for (int i = 0; i < 3; i++) play(g, CARS);
        // A half of each pool's facility is its common account's, so the month's receipts reach the audit twice: Real Estate's and the account's.
        // Struck before the cell is chosen, so the month the share is billed at is the month the cell's bill stands in: a cell this poor can be
        // outbid for its bays the month between (EDU2's town, where the out of work lost theirs).
        java.util.Set<Integer> pooled = new java.util.TreeSet<>();
        for (HousingInventory.Stock st : g.getBuildingManager().getHousingInventory().stock()) if (par.pool(st.key().recipe()) != null) pooled.add(st.key().recipe());
        for (int r : pooled) par.transferToCommon(r, .5);
        play(g, CARS);
        // The cell: one the family matrix does not hold (the out of work, the students), with the largest bill, so its count is Game's outside census.
        Household target = emptyCellTarget(hb, par, -1);
        check("fixture: a cell the family matrix does not hold leases bays and is billed (" + (target == null ? "none"
                : target.key() + ", bill " + par.billFor(target.key(), 1) + " on " + target.households + " households") + ")", target != null);
        if (target == null) return;
        String key = target.key();
        int recipe = leasedRecipe(par, key);
        check("fixture: the pool bills at its half share, the share its transfer struck (" + par.pool(recipe).billedShare() + ")", near(par.pool(recipe).billedShare(), .5));
        check("fixture: the cell's bill stands in the month before (" + par.billFor(key, 1) + ") and no rent is unsettled (" + hb.getUnsettledRent() + ")",
                par.billFor(key, 1) > 0 && near(hb.getUnsettledRent(), 0));

        ToDoubleFunction<Household> real = outsideCensusOf(hb);
        // What the last clearing struck, which this month's settlement bills (as played() reads it), before the cell is held at none.
        double bill = par.billFor(key, 1), struck = par.receipts(), struckShare = par.realEstateReceipts();
        double rent = g.getSectors().realEstate().housingMarket().rentFor(key, 1);
        hb.setOutsideCensus(c -> c.key().equals(key) ? 0 : real.applyAsDouble(c));
        play(g, CARS);
        hb.setOutsideCensus(real);

        String m = "month " + g.getMonth();
        double billed = hb.getLastParkingBilled(), unsettled = hb.getUnsettledRent();
        check(m + ": the cell held a lease and a bill (" + bill + ", and a rent of " + rent + ") when the settlement came and its households were exactly none ("
                + target.households + ")", bill > 0 && rent > 0 && target.households == 0);
        System.out.printf("   %s: struck %.9g, billed %.9g, the empty cell's bill %.9g and rent %.9g, unsettled rent %.9g (struck - billed - bill = %.3g)%n",
                m, struck, billed, bill, rent, unsettled, struck - billed - bill);
        close(m + ": every other cell was billed its bay bill, so the households were billed what was struck less the empty cell's", struck - billed, bill, 1e-9);
        close(m + ": the empty cell's whole bill is in the unsettled rent, beside the rent struck on it", unsettled - rent, bill, 1e-9);
        close(m + ": Real Estate books its share of the whole struck bills, the empty cell's too", parkingLet(g), struckShare, 1e-9);
        audits(g);
        play(g, CARS);
        audits(g);
    }

    /** The cell outside the family matrix with the largest bay bill, of those leasing in a recipe's pool (any pool at -1), or null. */
    static Household emptyCellTarget(HouseholdBalance hb, Parking par, int recipe) {
        Household target = null;
        for (Household h : hb.cells())
            if (h.shape() == null && (recipe < 0 || leasedRecipe(par, h.key()) == recipe)
                    && par.billFor(h.key(), 1) > (target == null ? 0 : par.billFor(target.key(), 1))) target = h;
        return target;
    }

    /** The recipe of the pool a cell's last lease stands in, or -1. */
    static int leasedRecipe(Parking par, String key) {
        int recipe = -1;
        for (Parking.Lease l : par.leases()) if (l.cell().equals(key) || l.cell().startsWith(key + "#")) recipe = l.home().recipe();
        return recipe;
    }

    // ---------------------------------------------------------------- 19

    /**
     * REV-RES4 4: the bank's interest on the common accounts' deposits is credited to each pool in proportion to its cash (a pool
     * with none earns none), recorded per pool as the month's commonInterest, and a month that pays nothing leaves no figure of the
     * last. Built on a snapshot that gives two pools cash of 30 and 10 (the others none), the rest of it the busy city's.
     */
    static void trustInterest() {
        Parking par = busy();
        Parking.State s = par.forSave();
        int holding = 0;
        for (Parking.PoolState p : s.pools) { p.commonCash = holding == 0 ? 30 : holding == 1 ? 10 : 0; p.commonInterest = 0; holding++; }
        par.restore(s);
        int first = s.pools.get(0).recipe, second = s.pools.get(1).recipe;
        check("fixture: two pools hold cash (30 and 10) and none has been paid interest", par.commonCash() == 40 && par.commonInterest() == 0);
        double credited = par.creditInterest(2);
        close("interest of 2 on 40 is credited whole", credited, 2, 1e-12);
        close("...to the first pool, 30 of the 40", par.pool(first).commonInterest(), 1.5, 1e-12);
        close("...and to the second, 10 of the 40", par.pool(second).commonInterest(), .5, 1e-12);
        close("...each account's cash grew by its share", par.pool(first).commonCash(), 31.5, 1e-12);
        check("...a pool with no cash earned none", par.pools().stream().filter(p -> p.recipe() != first && p.recipe() != second)
                .allMatch(p -> p.commonInterest() == 0 && p.commonCash() == 0));
        close("...and the accounts hold the 40 and the interest", par.commonCash(), 42, 1e-12);
        close("...the model's total is the pools' sum", par.commonInterest(), 2, 1e-12);
        Parking.State saved = par.forSave();
        check("the interest is in the snapshot: the first pool's saved figure is its share", saved.pools.get(0).commonInterest == par.pool(first).commonInterest());
        par.creditInterest(0);
        check("a month in which the bank pays nothing resets every pool's figure and moves no cash",
                par.commonInterest() == 0 && par.pools().stream().allMatch(p -> p.commonInterest() == 0) && near(par.commonCash(), 42));
        check("...as does a negative figure, which no account is charged", par.creditInterest(-3) == 0 && par.commonInterest() == 0 && near(par.commonCash(), 42));
        Parking empty = new Parking();
        check("no account holds cash: the interest has nowhere to go, nothing is credited and none is recorded", empty.creditInterest(5) == 0 && empty.commonInterest() == 0);
        Parking none = busy();
        Parking.State drained = none.forSave();
        for (Parking.PoolState p : drained.pools) { p.commonCash = 0; p.commonInterest = 3; }
        none.restore(drained);
        check("...nor where every account is empty (the figure of a month before is cleared)", none.creditInterest(5) == 0 && none.commonInterest() == 0);
    }

    // ---------------------------------------------------------------- 20

    /** What the sectors are in credit for (an overdraft is a loan, not a negative deposit): Game.getSectorDeposits() less the trust. */
    static double sectorsInCredit(Game g) {
        double sum = 0;
        for (String key : Sectors.KEYS) sum += Math.max(0, g.getEconomyManager().getSectorCash(key));
        return sum;
    }

    /** A figure against the model's to a part in a billion of the figure, with no absolute floor: the interest a trust account earns is a few cents. */
    static void relative(String label, double actual, double expected) {
        checks++;
        boolean ok = Math.abs(actual - expected) <= 1e-9 * Math.max(Math.abs(expected), Double.MIN_NORMAL);
        if (!ok) fails++;
        System.out.printf("%-92s %s  %.9g against %.9g%n", label, ok ? "OK" : "FAIL", actual, expected);
    }

    /** The press's refresh of the bank's book (Game.refreshBank(), private), as the end of the month leaves the stocks: what a load re-reads. */
    static void refreshBank(Game g) {
        try {
            java.lang.reflect.Method m = Game.class.getDeclaredMethod("refreshBank");
            m.setAccessible(true);
            m.invoke(g);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Game.refreshBank() could not be called", e);
        }
    }

    /** The capital the village's bank is given in trustDeposits(): enough, placed at the policy rate, that its margin pays the deposit rate it chooses. */
    static final double BANK_CAPITAL = 400_000;

    /**
     * REV-RES4 4: a condominium's reserve is a bank deposit, so the parking pools' common accounts are in the sector deposits (and so M2)
     * and in the bank's own base, though not Real Estate's cash to spend. Both the facility's pools are held wholly in common, so the
     * account takes every bill and pays the carry out of it; the cars come at ALL_CARS so the pools fill and their asks walk up past the
     * carry, and the account's cash builds month on month. The bank's interest on the sectors' deposits is struck on the base it read
     * (the sectors in credit and the accounts) and handed out on the same one: the sectors' tills and the accounts share it, the accounts
     * pro rata to their cash, and Real Estate's till is credited its own share and no more.
     */
    static void trustDeposits() {
        Game g = ownerFreeCity("res4-trust");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        var re = g.getSectors().realEstate();
        Parking par = re.parking();
        var bank = g.getBank();
        var em = g.getEconomyManager();
        check("fixture: 6 C08 and 3 C07 stand", build(g, "C08", 6, true) && build(g, "C07", 3, true));
        g.getCohorts().migrate(450);
        for (int i = 0; i < 3; i++) play(g, ALL_CARS);
        int c08 = form("C08").id(), c07 = form("C07").id();
        par.transferToCommon(c08, 1 - par.pool(c08).commonShare());
        par.transferToCommon(c07, 1 - par.pool(c07).commonShare());
        check("fixture: both pools are held wholly in common", near(par.pool(c08).commonShare(), 1) && near(par.pool(c07).commonShare(), 1));
        // The village's bank lends nothing and earns next to nothing, so rule 2 holds its savers at no interest: it is given the capital that
        // earns the policy rate on its reserves, before the month's audit opens, as a city is given its endowment.
        bank.injectCapital(BANK_CAPITAL);
        int held = 0, paid = 0;
        double sumTrust = 0, sumInterest = 0, sumTrustInterest = 0;
        for (int i = 0; i < 10; i++) {
            play(g, ALL_CARS);
            String m = "month " + g.getMonth();
            double sectors = sectorsInCredit(g), trust = par.commonCash(), c = par.commonInterest();
            double interest = bank.getDepositInterestToSectors(), base = bank.getSectorDeposits();
            double recorded = 0;
            for (String key : Sectors.KEYS) recorded += em.getDepositInterestPaid(key);
            double before = trust - c;
            relative(m + ": the sector deposits are the sectors in credit and the common accounts (" + sectors + " and " + trust + ")",
                    g.getSectorDeposits(), sectors + trust);
            relative(m + ": ...M2 carries them", g.getM2(), g.getHouseholdDeposits() + sectors + trust + bank.getForeignDeposits() + g.getCentralBank().getCurrency());
            relative(m + ": the interest the bank paid the sectors is the sectors' recorded interest and the accounts'", recorded + c, interest);
            if (interest > 0 && base > 0 && before > 0) {
                relative(m + ": the accounts' share is the interest times their cash over the base it was struck on (" + before + " of " + base + ")",
                        c, interest * before / base);
                relative(m + ": ...and the sectors' tills were credited the rest, none of the accounts' share (" + recorded + ")", recorded, interest * (base - before) / base);
                boolean pro = true;
                for (Parking.Pool p : par.pools()) pro &= Math.abs(p.commonInterest() - c * (p.commonCash() - p.commonInterest()) / before) <= 1e-9 * Math.max(c, Double.MIN_NORMAL);
                check(m + ": ...and each account was credited in proportion to its cash", pro);
            }
            audits(g);
            // The audit's own tolerance is a cent, wider than the accounts' interest here: so the residual itself is held under a tenth of it,
            // which a second credit of that interest (to Real Estate's till as well) would break.
            if (c > 0) check(m + ": the pools' residual (" + g.getLastMoneyAudit().residual + ") is under a tenth of the accounts' interest (" + c
                    + "), which reached the accounts once and Real Estate's till not at all", Math.abs(g.getLastMoneyAudit().residual) < c / 10);
            refreshBank(g);
            relative(m + ": the bank's own base, read again off the stocks, is the sectors in credit and the common accounts", bank.getSectorDeposits(), sectors + trust);
            if (trust > 0) held++;
            if (c > 0) paid++;
            sumTrust += trust; sumInterest += interest; sumTrustInterest += c;
            System.out.printf("   %s: sectors in credit %.6g, common accounts %.6g, bank's base %.6g, interest to the sectors %.6g of it the accounts' %.6g"
                    + " (deposit rate %.4f chosen %.4f held %s, placement income %.6g)%n", m, sectors, trust, base, interest, c,
                    bank.depositRate(), bank.getChosenDepositRate(), bank.isDepositPayoutHeld(), bank.getPlacementIncome());
        }
        check("not vacuous: the accounts held cash in " + held + " of 10 months (" + sumTrust + ") and were credited interest in " + paid
                + " (" + sumTrustInterest + " of the " + sumInterest + " the bank paid the sectors)", held > 5 && paid > 5 && sumTrustInterest > 0 && sumInterest > sumTrustInterest);
    }

    // ---------------------------------------------------------------- 21

    /** The pool figures that grow with the city (bays, bills, cash, cars): ScaleCheck.scale() multiplies them by K. */
    static final java.util.Set<String> POOL_EXTENSIVE = java.util.Set.of("structures", "supply", "included", "privateBays", "privateUsed",
            "includedUsed", "lettable", "carry", "demand", "unserved", "receipts", "commonCash", "callDue", "commonReceived", "recovered",
            "addedNeed", "commonInterest", "commonCarry", "service", "callService");
    /** ...and the ones that are a price, a share or a name, which it leaves. */
    static final java.util.Set<String> POOL_INTENSIVE = java.util.Set.of("recipe", "ask", "anchor", "commonShare", "billedShare");

    /** A quantity K times another, to a part in a billion. */
    static boolean times(double actual, double was, long k) {
        return Math.abs(actual - was * k) <= 1e-9 * Math.max(Math.abs(was * k), Double.MIN_NORMAL);
    }

    /**
     * ScaleCheck.scale() on a city with parking: its copy K times over (the study's method) loads, the bays, bills, cash and cars of the
     * pools, the leases and the cars counted by reason are K times, the asks, shares and the next car's fee are the city's, each pool's
     * receipts are still exactly its scaled leases' bills (Parking.restore() refuses a snapshot whose are not), and the month's parking
     * billed is K times. The accounts hold cash and interest in the fixture (a snapshot gives them, the audit is not run past the save),
     * so the scaling of those figures is exercised, and a pool figure the scaler has not classed fails here.
     */
    static void scaled() throws Exception {
        Game g = ownerFreeCity("res4-scaled");   // RES4's facility alone: no household buys a home (HO1), from the first month of the village (a title would move a recipe's common share and bar a retirement)
        Parking par = g.getSectors().realEstate().parking();
        check("fixture: 5 C08 and 4 C07 stand", build(g, "C08", 5, true) && build(g, "C07", 4, true));
        g.getCohorts().migrate(450);
        for (int i = 0; i < 3; i++) play(g, CARS);
        int id = form("C08").id();
        par.transferToCommon(id, .3);
        for (int i = 0; i < 2; i++) play(g, ALL_CARS);
        Parking.State seeded = par.forSave();
        int n = 0;
        for (Parking.PoolState p : seeded.pools) { p.commonCash = 25 + n; p.callDue = 3 + n; p.commonInterest = .01 * (1 + n); n++; }
        seeded.unservedByCell.put("fixture#cell", 2.5);
        par.restore(seeded);
        double billed = g.getHouseholdBalance().getLastParkingBilled();
        check("fixture: bays are let (" + par.leases().size() + " cohorts, bills " + par.receipts() + ") and the households were billed (" + billed + ")",
                !par.leases().isEmpty() && par.receipts() > 0 && billed > 0 && par.commonCash() > 0 && par.commonInterest() > 0);
        check("the city saves natively (slot 10)", g.saveGame(10, "RES4 parking, to scale").ok);
        long k = 4;
        GameFiles copy = GameFiles.scratch("res4-scaled-copy");
        ScaleCheck.scale(g.getGameFiles().saveFile(10), copy.saveFile(10), k);
        if (Files.exists(g.getGameFiles().historyFile(10))) Files.copy(g.getGameFiles().historyFile(10), copy.historyFile(10));
        Game big = new Game(copy);
        PrintStream was = System.out;
        System.setOut(QUIET);
        try { big.loadGameSave(10); }
        finally { System.setOut(was); }
        ownerFree(big);   // RES4's facility alone, as for `back`: the scaled copy plays a month against the original's
        Parking bigPar = big.getSectors().realEstate().parking();
        check("the copy at K = " + k + " loads with its parking accepted (load failure " + big.getLoadFailure() + ", " + bigPar.pools().size() + " pools)",
                big.getLoadFailure() == null && bigPar.pools().size() == par.pools().size() && !bigPar.pools().isEmpty());
        Parking.State a = par.forSave(), b = bigPar.forSave();
        boolean classed = true;
        for (var field : Parking.PoolState.class.getFields()) classed &= POOL_EXTENSIVE.contains(field.getName()) || POOL_INTENSIVE.contains(field.getName());
        check("every pool figure is classed here as K times or the city's own, so a figure added to the model fails until ScaleCheck.scale() is told", classed);
        boolean poolsScaled = a.pools.size() == b.pools.size();
        java.util.List<String> unscaled = new ArrayList<>();
        for (int i = 0; poolsScaled && i < a.pools.size(); i++) for (var field : Parking.PoolState.class.getFields()) {
            try {
                double x = ((Number) field.get(a.pools.get(i))).doubleValue(), y = ((Number) field.get(b.pools.get(i))).doubleValue();
                boolean ok = POOL_EXTENSIVE.contains(field.getName()) ? times(y, x, k) : y == x;
                if (!ok) unscaled.add("pool " + a.pools.get(i).recipe + " " + field.getName() + " " + x + " to " + y);
            } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        }
        check("each pool's figures are K times (bays, bills, cash, interest, cars) or the city's own (ask, anchor, shares, recipe) " + unscaled,
                poolsScaled && unscaled.isEmpty());
        boolean leases = a.leases.size() == b.leases.size();
        for (int i = 0; leases && i < a.leases.size(); i++) {
            Parking.Lease x = a.leases.get(i), y = b.leases.get(i);
            leases &= x.cell().equals(y.cell()) && x.home().equals(y.home()) && times(y.optional(), x.optional(), k) && times(y.extra(), x.extra(), k)
                    && times(y.bill(), x.bill(), k);
        }
        check("each lease is the same cohort with its bays and bill K times (" + a.leases.size() + " cohorts)", leases && !a.leases.isEmpty());
        boolean receipts = true;
        for (Parking.PoolState p : b.pools) {
            double sum = 0;
            for (Parking.Lease l : b.leases) if (l.home().recipe() == p.recipe) sum += l.bill();
            receipts &= p.receipts == sum;
        }
        check("...and each pool's receipts are exactly its scaled leases' bills, the figure a load holds them to", receipts);
        boolean unserved = a.unservedByCell.keySet().equals(b.unservedByCell.keySet());
        for (var e : a.unservedByCell.entrySet()) unserved &= b.unservedByCell.get(e.getKey()) != null && times(b.unservedByCell.get(e.getKey()), e.getValue(), k);
        check("the cars unserved by cell are K times (" + a.unservedByCell.size() + " cells)", unserved && !a.unservedByCell.isEmpty());
        check("...and the cars counted by reason, and the weight the next car's fee is struck over",
                times(b.noSupply, a.noSupply, k) && times(b.fullPool, a.fullPool, k) && times(b.pricedOut, a.pricedOut, k)
                        && times(b.noHome, a.noHome, k) && times(b.outside, a.outside, k) && times(b.newCarWeight, a.newCarWeight, k));
        check("...while the next car's fee and the month are the city's own", b.newCarParking == a.newCarParking && b.month == a.month);
        close("the parking the households were billed in the month is K times", big.getHouseholdBalance().getLastParkingBilled(), billed * k, 1e-9);
        System.out.printf("   the copy's pools %d, leases %d, receipts %.6g against %.6g x %d, common cash %.6g against %.6g%n", b.pools.size(), b.leases.size(),
                bigPar.receipts(), par.receipts(), k, bigPar.commonCash(), par.commonCash());
    }

    // ---------------------------------------------------------------- 17

    static String money(double v) { return String.format(Locale.ROOT, "%.6g", fig(v)); }
    /** A model money figure (thousands at the founding price level) in present-day dollars. */
    static double dollars(double v) { return fig(v * 1000 / PriceLevel.FACTOR); }

    /**
     * The city of the measurements: today's village with the auto-builder ON and its investment free (unlike the other fixtures), run for the
     * months, a snapshot at each of the marks. The village's own builder puts up houses, which let no bays, so the premise is the apartments
     * a growing city has: 4 C08 and 6 C07 standing at the start, and the households 450 more.
     */
    static Game grow(String label, double cars, int[] marks, StringBuilder md, String title) {
        HomeMarket.startsBuying = false;   // RES4's facility alone: the measurement is of the bays' own demand, and a household that buys a home leaves the renters' leases (HO1)
        Game g;
        try { g = LongPlaytest.probeTodayCity(GameFiles.scratch(label), null); }
        finally { HomeMarket.startsBuying = true; }
        ownerFree(g);
        g.setCashForTest(2 * ENDOWMENT);
        g.getSectors().realEstate().setCash(ENDOWMENT);
        g.getLandManager().setOwnedSqFt(g.getLandManager().getOwnedSqFt() + 20_000_000);
        check("fixture: 4 C08 and 6 C07 stand, and the auto-builder is on with Real Estate's investment free", build(g, "C08", 4, true) && build(g, "C07", 6, true));
        g.getAutoBuilder().setOn(true, null);
        g.getCohorts().migrate(450);
        md.append("### ").append(title).append("\n\n");
        md.append("| month | pool | structures | S | I | L | V | L / (S - I) | demand | unserved | bills | ask | bill per leasing household | bill $ | share of take-home |\n");
        md.append("|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|\n");
        StringBuilder reasons = new StringBuilder();
        int next = 0;
        for (int month = 1; month <= marks[marks.length - 1]; month++) {
            play(g, cars);
            if (month != marks[next]) continue;
            next++;
            Parking par = g.getSectors().realEstate().parking();
            var balance = g.getHouseholdBalance();
            double households = 0;
            for (Household h : balance.cells()) households += h.households;
            for (Parking.Pool p : par.pools()) {
                if (!(p.supply() > 0)) continue;
                double bays = 0, bill = 0, income = 0;
                for (Parking.Lease l : par.leases()) if (l.home().recipe() == p.recipe()) {
                    Household h = balance.cellByKey(Parking.owner(l.cell()));
                    bays += l.bays();
                    bill += l.bill();
                    if (h != null) income += l.bays() * h.disposable();
                }
                double average = ratio(bill, bays);
                md.append(String.format(Locale.ROOT, "| %d | %s | %.0f | %.0f | %.0f | %.2f | %.2f | %.4f | %.2f | %.2f | %s | %s | %s | %.2f | %.5f |%n",
                        month, codeOf(p.recipe()), fig(p.structures()), fig(p.supply()), fig(p.included()), fig(p.leased()), fig(p.vacant()),
                        fig(ratio(p.leased(), p.supply() - p.included())), fig(p.demand()), fig(p.unserved()), money(p.receipts()), money(p.ask()),
                        money(average), dollars(average), fig(ratio(bill, income))));
                System.out.printf("   month %d %s: S %.0f I %.0f L %.2f V %.2f occupancy %.4f demand %.2f unserved %.2f bills %.6g ask %.6g, bill per leasing household %.6g ($%.2f) = %.5f of take-home%n",
                        month, codeOf(p.recipe()), p.supply(), p.included(), p.leased(), p.vacant(), ratio(p.leased(), p.supply() - p.included()),
                        p.demand(), p.unserved(), p.receipts(), p.ask(), average, dollars(average), ratio(bill, income));
            }
            reasons.append(String.format(Locale.ROOT, "- month %d: %.0f households, %.1f cars (%.4f a household); unserved by reason: full pool %.2f, priced out %.2f, no supply %.2f; "
                            + "cars with no lease %.2f, cars of cells that never lease %.2f; the pool ask a new car would pay %s%n",
                    month, fig(households), fig(carsOf(g)), fig(ratio(carsOf(g), households)), fig(par.fullPool()), fig(par.pricedOut()), fig(par.noSupply()),
                    fig(par.noHome()), fig(par.outside()), money(par.newCarParking())));
        }
        md.append("\n").append(reasons).append("\n");
        System.out.print(reasons.toString().replace("- month", "   month"));
        return g;
    }

    /** Bays let and the bills at the pool's ask, the needs' slack divided by x, on a copy of the city's pools with no incumbents. */
    static double[] priced(Game g, double x) {
        var bm = g.getBuildingManager();
        var em = g.getEconomyManager();
        Parking par = g.getSectors().realEstate().parking();
        Parking copy = new Parking();
        copy.restore(par.forSave());
        List<Parking.Need> needs = new ArrayList<>();
        for (Parking.Need n : par.lastNeeds())
            needs.add(new Parking.Need(n.cell(), n.home(), n.households(), n.cars(), n.privateUsed(), n.includedUsed(), n.optional(), n.extra(), n.slack() / x));
        IntFunction<Parking.Capital> capitals = id -> {
            HousingForms.Form f = HousingForms.of(id);
            BuildingsTemplate t = bm.getTemplate(id);
            return f == null || t == null ? null : Parking.capital(f, Math.max(0, em.housingStructureValue(t)), Math.max(0, em.housingLandValue(t)));
        };
        IntToDoubleFunction carry = id -> bm.getTemplate(id) == null ? 0 : em.housingCarry(bm.getTemplate(id));
        copy.allocate(bm.getHousingInventory().stock(), capitals, carry, needs, List.of(), g.getMonth());
        double bays = 0;
        for (Parking.Lease l : copy.leases()) bays += l.bays();
        return new double[] {bays, copy.receipts()};
    }

    static void measurements() throws Exception {
        StringBuilder md = new StringBuilder("# RES4: the parking measurements\n\n");
        md.append("Money is in the game's model money: thousands at the founding price level, so a figure times 1000 over PriceLevel.FACTOR (")
                .append(String.format(Locale.ROOT, "%.6f", PriceLevel.FACTOR)).append(") is present-day dollars (the `$` columns). ")
                .append("A leasing household is one lease bay (the model's saturation is one car a household, and the forms that let bays have none of their own).\n\n");

        // b) the city, natural cars, then the same city motorised.
        int[] marks = {12, 24, 36};
        md.append("## b) a 36-month today city, the auto-builder on\n\n");
        Game g = grow("res4-measure", 0, marks, md, "its own cars");
        Parking par = g.getSectors().realEstate().parking();
        check("the city ran 36 months with the auto-builder on and its pools stand (" + par.pools().size() + ")", !par.pools().isEmpty() && g.getAutoBuilder().isOn());

        // a) the recipes, at this city's own structure and land values
        md.insert(md.indexOf("## b)"), recipeTable(g));

        // c) the fee sensitivity on the last month
        md.append(sensitivity(g));
        // d) full occupancy
        md.append(occupancy(g));
        // The same city with every household motorised: the sections above on cars the model has to park.
        md.append("## b') the same city, its households held at ").append(CARS).append(" cars each\n\n");
        Game motorised = grow("res4-measure-cars", CARS, marks, md, "cars held at " + CARS);
        md.append(sensitivity(motorised));
        md.append(occupancy(motorised));

        Files.createDirectories(REPORT.getParent());
        Files.writeString(REPORT, md.toString());
        check("every figure measured is finite (" + FIGURES.size() + " of them), and the report is written (" + REPORT + ")",
                FIGURES.stream().allMatch(Double::isFinite) && Files.size(REPORT) > 0);
    }

    static String recipeTable(Game g) {
        var bm = g.getBuildingManager();
        var em = g.getEconomyManager();
        StringBuilder md = new StringBuilder("## a) the recipes C01-C14 at this city's structure and land values\n\n");
        md.append("| form | doors | private bays per door | included bays per door | shared bays per structure | lettable per structure | optional capital per bay | anchor per bay-month | anchor $ | phi |\n");
        md.append("|---|---|---|---|---|---|---|---|---|---|\n");
        for (HousingForms.Form f : HousingForms.ALL) {
            BuildingsTemplate t = bm.getTemplate(f.id());
            double structure = Math.max(0, em.housingStructureValue(t)), land = Math.max(0, em.housingLandValue(t));
            Parking.Capital cap = Parking.capital(f, structure, land);
            double doors = f.recipe().mix().stream().mapToDouble(HousingRecipe.Dwelling::count).sum();
            double priv = f.recipe().mix().stream().mapToDouble(d -> d.count() * d.privateParking()).sum();
            double included = f.recipe().mix().stream().mapToDouble(d -> d.count() * d.includedParking()).sum();
            double anchor = cap.perBay() * RealEstate.LANDLORD_YIELD / 12;
            md.append(String.format(Locale.ROOT, "| %s %s | %.0f | %.3f | %.3f | %.0f | %.0f | %s | %s | %.2f | %.5f |%n", f.code(), f.name(), fig(doors),
                    fig(ratio(priv, doors)), fig(ratio(included, doors)), fig(f.recipe().sharedParking()), fig(cap.lettable()), money(cap.perBay()), money(anchor),
                    dollars(anchor), fig(cap.phi())));
            System.out.printf("   %s: doors %.0f, private %.3f and included %.3f a door, shared %.0f lettable %.0f, optional capital a bay %.6g, anchor %.6g ($%.2f a month), phi %.5f%n",
                    f.code(), doors, ratio(priv, doors), ratio(included, doors), f.recipe().sharedParking(), cap.lettable(), cap.perBay(), anchor, dollars(anchor), cap.phi());
        }
        return md.append("\n").toString();
    }

    static String sensitivity(Game g) {
        StringBuilder md = new StringBuilder("### c) the fee sensitivity on the last month\n\n");
        Parking par = g.getSectors().realEstate().parking();
        double[] bays = new double[MULTIPLES.length], bills = new double[MULTIPLES.length];
        double breakEven = Double.POSITIVE_INFINITY;
        int wanting = 0, funded = 0;
        for (Parking.Need n : par.lastNeeds()) {
            Parking.Pool p = par.pool(n.home().recipe());
            if (n.bays() > 0 && p != null && p.lettable() > 0 && p.ask() > 0) {
                wanting++;
                if (n.slack() >= p.ask()) {
                    breakEven = Math.min(breakEven, n.slack() / p.ask());
                    funded++;
                }
            }
        }
        md.append(String.format(Locale.ROOT, "%d needs struck in the month, %d of them wanting bays from a pool that lets; %d are funded at the ask, and the first of those to drop out of the lease is at an ask multiple of %s.%n%n",
                par.lastNeeds().size(), wanting, funded, Double.isFinite(breakEven) ? String.format(Locale.ROOT, "%.3f", fig(breakEven)) : "none (no funded need)"));
        for (Parking.Pool p : par.pools()) if (p.lettable() > 0)
            md.append(String.format(Locale.ROOT, "- %s: %.2f bays of demand for %.0f lettable (%s)%n", codeOf(p.recipe()), fig(p.demand()), fig(p.lettable()),
                    p.demand() >= p.lettable() ? "the pool binds: the bays let cannot follow the ask" : "the pool has room"));
        md.append("\n");
        md.append("| ask multiple | bays let | bills at the ask | receipts x multiple | arc elasticity of bays let to the ask (from the row above) |\n|---|---|---|---|---|\n");
        for (int i = 0; i < MULTIPLES.length; i++) {
            double[] r = priced(g, MULTIPLES[i]);
            bays[i] = r[0];
            bills[i] = r[1];
            double arc = 0;
            if (i > 0) {
                double q = bays[i] + bays[i - 1], pp = MULTIPLES[i] + MULTIPLES[i - 1];
                arc = ratio(ratio(bays[i] - bays[i - 1], q), ratio(MULTIPLES[i] - MULTIPLES[i - 1], pp));
            }
            md.append(String.format(Locale.ROOT, "| %.1f | %.3f | %s | %s | %.4f |%n", MULTIPLES[i], fig(bays[i]), money(bills[i]), money(bills[i] * MULTIPLES[i]), fig(arc)));
            System.out.printf("   ask x %.1f: %.3f bays let, bills %.6g, receipts x multiple %.6g, arc elasticity %.4f%n", MULTIPLES[i], bays[i], bills[i], bills[i] * MULTIPLES[i], arc);
        }
        double q = bays[MULTIPLES.length - 1] + bays[0], pp = MULTIPLES[MULTIPLES.length - 1] + MULTIPLES[0];
        double whole = ratio(ratio(bays[MULTIPLES.length - 1] - bays[0], q), ratio(MULTIPLES[MULTIPLES.length - 1] - MULTIPLES[0], pp));
        md.append(String.format(Locale.ROOT, "%nThe arc elasticity over the whole range, x%.1f to x%.1f: %.4f (%d funded needs at the ask).%n%n", MULTIPLES[0], MULTIPLES[MULTIPLES.length - 1], fig(whole), funded));
        System.out.printf("   the first need drops out at an ask multiple of %s; arc elasticity over the range %.4f%n", Double.isFinite(breakEven) ? String.format(Locale.ROOT, "%.3f", breakEven) : "none", whole);
        return md.toString();
    }

    static String occupancy(Game g) {
        StringBuilder md = new StringBuilder("### d) full occupancy as a sensitivity\n\n");
        md.append("| pool | optional capital | measured bills | at 100% occupancy | measured yield | yield at 100% |\n|---|---|---|---|---|---|\n");
        var bm = g.getBuildingManager();
        var em = g.getEconomyManager();
        Parking par = g.getSectors().realEstate().parking();
        double capital = 0, measured = 0, full = 0;
        for (Parking.Pool p : par.pools()) {
            if (!(p.lettable() > 0)) continue;
            HousingForms.Form f = HousingForms.of(p.recipe());
            BuildingsTemplate t = bm.getTemplate(p.recipe());
            Parking.Capital cap = Parking.capital(f, Math.max(0, em.housingStructureValue(t)), Math.max(0, em.housingLandValue(t)));
            double optional = cap.optional() * p.structures(), letAll = p.lettable() * p.ask();
            capital += optional;
            measured += p.receipts();
            full += letAll;
            md.append(String.format(Locale.ROOT, "| %s | %s | %s | %s | %.5f | %.5f |%n", f.code(), money(optional), money(p.receipts()), money(letAll),
                    fig(ratio(p.receipts() * 12, optional)), fig(ratio(letAll * 12, optional))));
            System.out.printf("   %s: optional capital %.6g, bills %.6g, at full occupancy %.6g, yield %.5f against %.5f%n", f.code(), optional, p.receipts(), letAll,
                    ratio(p.receipts() * 12, optional), ratio(letAll * 12, optional));
        }
        md.append(String.format(Locale.ROOT, "| all | %s | %s | %s | %.5f | %.5f |%n%n", money(capital), money(measured), money(full), fig(ratio(measured * 12, capital)), fig(ratio(full * 12, capital))));
        md.append(String.format(Locale.ROOT, "The landlord's gross yield the anchors are struck on: %.5f a year.%n%n", fig(RealEstate.LANDLORD_YIELD)));
        System.out.printf("   all pools: optional capital %.6g, bills %.6g against %.6g at full occupancy; yield %.5f against %.5f (landlord yield %.5f)%n",
                capital, measured, full, ratio(measured * 12, capital), ratio(full * 12, capital), RealEstate.LANDLORD_YIELD);
        return md.toString();
    }
}
