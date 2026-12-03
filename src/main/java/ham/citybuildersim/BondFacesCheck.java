package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * A household cell's bonds in two arrays (BondFaces, OBK1) against the
 * TreeMap they were in before: every operation a caller makes, and every
 * walk and sum, the same to the bit.
 *
 * WHY: OBK1 moved the cells' bond holdings out of a TreeMap<Integer, Double>
 * because its lookups and recounts were 7% of a played month; the month
 * must not move by a bit, so the arrays are held to the TreeMap op by op
 * here, and the played city's months are compared with main's outside
 * (docs/queue/OBK1-notes.md: the saved city and the playtest's trace).
 *
 * What this has to prove:
 *  1. Every Map operation the callers make (put, get, remove, containsKey,
 *     size, the walks of entries, ids and faces, an entry's setValue, the
 *     walk's remove, replaceAll, clear, equals and hashCode) gives what the
 *     TreeMap gives, over a long seeded run with faces that tie, vanish and
 *     sit at the edges of a double; and the total is the TreeMap's faces
 *     summed from the first id, to the bit, after every one.
 *  2. ...a total whose order matters: faces whose sum in id order differs
 *     from their sum in any other, so a total in another order is caught.
 *  3. The cell's own reads and writes (Household.bondFace(), setBondFace(),
 *     putBondFace(), recountBonds(), a reform's scale and clearAll()) on a
 *     cell, against a TreeMap twin driven the same way.
 */
public final class BondFacesCheck {

    static int fails;

    static void check(String label, boolean ok) {
        System.out.println((ok ? "OK   " : "FAIL ") + label);
        if (!ok) fails++;
    }

    public static void main(String[] args) {
        operations();
        orderedTotal();
        theCell();
        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ------------------------------ helpers ------------------------------ */

    /** The TreeMap's faces summed from the first id: main's recountBonds(). */
    static double treeTotal(Map<Integer, Double> tree) {
        double t = 0;
        for (double v : tree.values()) t += v;
        return t;
    }

    /** Whether the two hold the same ids in the same order with the same faces to the bit, walked by entries, by ids and by faces. */
    static boolean sameWalk(BondFaces a, TreeMap<Integer, Double> b) {
        if (a.size() != b.size() || a.isEmpty() != b.isEmpty()) return false;
        Iterator<Map.Entry<Integer, Double>> x = a.entrySet().iterator(), y = b.entrySet().iterator();
        while (x.hasNext() && y.hasNext()) {
            Map.Entry<Integer, Double> p = x.next(), q = y.next();
            if (!p.getKey().equals(q.getKey()) || Double.doubleToRawLongBits(p.getValue()) != Double.doubleToRawLongBits(q.getValue())) return false;
        }
        if (x.hasNext() || y.hasNext()) return false;
        if (!new ArrayList<>(a.keySet()).equals(new ArrayList<>(b.keySet()))) return false;
        List<Long> av = new ArrayList<>(), bv = new ArrayList<>();
        for (double v : a.values()) av.add(Double.doubleToRawLongBits(v));
        for (double v : b.values()) bv.add(Double.doubleToRawLongBits(v));
        return av.equals(bv);
    }

    static boolean sameBits(Double a, Double b) {
        return a == null ? b == null : b != null && Double.doubleToRawLongBits(a) == Double.doubleToRawLongBits(b);
    }

    /** A face as the model makes them, and the edges a double has: ties, a negative zero, the smallest and largest, a NaN. */
    static double face(Random r) {
        switch (r.nextInt(12)) {
            case 0: return 0;
            case 1: return -0.0;
            case 2: return Double.MIN_VALUE;
            case 3: return 1e300;
            case 4: return 0.1;                                  // a tie with every other 0.1
            case 5: return -r.nextDouble();
            case 6: return Double.NaN;
            case 7: return Math.nextUp(1.0);
            default: return r.nextDouble() * Math.pow(10, r.nextInt(12) - 4);
        }
    }

    /* ------------------------------ 1. every operation ------------------------------ */

    static void operations() {
        System.out.println("--- 1. every operation a caller makes gives what the TreeMap gives, and the total is its sum from the first id ---");
        Random r = new Random(20261202L);
        BondFaces a = new BondFaces();
        TreeMap<Integer, Double> b = new TreeMap<>();
        long ops = 0, walksDiffered = 0, readsDiffered = 0, totalsDiffered = 0, equalsDiffered = 0, setValues = 0, walkRemoves = 0, scales = 0, clears = 0;
        int widest = 0;
        for (int step = 0; step < 400_000; step++) {
            int id = r.nextInt(r.nextBoolean() ? 90 : 4_000) - (r.nextInt(50) == 0 ? 5 : 0);   // a few ids below zero, as no bond's is, still in order
            int op = r.nextInt(100);
            if (op < 38) {
                double v = face(r);
                if (!sameBits(a.put(id, v), b.put(id, v))) readsDiffered++;
            } else if (op < 52) {
                if (!sameBits(a.remove(id), b.remove(id))) readsDiffered++;
            } else if (op < 70) {
                Double tv = b.get(id);
                if (!sameBits(a.get(id), tv) || a.containsKey(id) != b.containsKey(id)
                        || Double.doubleToRawLongBits(a.face(id)) != Double.doubleToRawLongBits(tv == null ? 0 : tv)) readsDiffered++;
            } else if (op < 78) {
                double v = face(r);
                a.putFace(id, v);
                b.put(id, v);
            } else if (op < 82) {
                if (a.removeFace(id) != (b.remove(id) != null)) readsDiffered++;
            } else if (op < 87) {
                // An entry's setValue on the walk, every third one.
                Iterator<Map.Entry<Integer, Double>> x = a.entrySet().iterator(), y = b.entrySet().iterator();
                for (int k = 0; x.hasNext(); k++) {
                    Map.Entry<Integer, Double> p = x.next(), q = y.next();
                    if (k % 3 == 0) {
                        double v = face(r);
                        if (!sameBits(p.setValue(v), q.setValue(v))) readsDiffered++;
                        setValues++;
                    }
                }
            } else if (op < 92) {
                // The walk's remove, every fourth one, on the ids' walk and on the entries' by turns.
                boolean byIds = r.nextBoolean();
                Iterator<?> x = byIds ? a.keySet().iterator() : a.entrySet().iterator();
                Iterator<?> y = byIds ? b.keySet().iterator() : b.entrySet().iterator();
                for (int k = 0; x.hasNext(); k++) {
                    x.next();
                    y.next();
                    if (k % 4 == 1) { x.remove(); y.remove(); walkRemoves++; }
                }
            } else if (op < 96) {
                double k = r.nextBoolean() ? 1e-3 : 7.25;
                a.replaceAll((i, v) -> v * k);
                b.replaceAll((i, v) -> v * k);
                scales++;
            } else if (op < 97) {
                a.clear();
                b.clear();
                clears++;
            } else {
                // equals both ways, against the TreeMap and against a twin of its own, and the hash.
                BondFaces c = new BondFaces();
                for (Map.Entry<Integer, Double> e : b.entrySet()) c.putFace(e.getKey(), e.getValue());
                if (!a.equals(b) || !b.equals(a) || !a.equals(c) || a.hashCode() != b.hashCode() || a.hashCode() != c.hashCode()) equalsDiffered++;
                if (!b.isEmpty()) {
                    c.putFace(b.firstKey(), b.firstEntry().getValue() == 12345.0 ? 54321.0 : 12345.0);
                    if (a.equals(c) || c.equals(b)) equalsDiffered++;
                }
            }
            ops++;
            widest = Math.max(widest, a.size());
            if (!sameWalk(a, b)) walksDiffered++;
            if (Double.doubleToRawLongBits(a.total()) != Double.doubleToRawLongBits(treeTotal(b))) totalsDiffered++;
        }
        check("fixture: the run made " + ops + " operations, " + setValues + " entries set on the walk, " + walkRemoves + " removed by the walk, "
                + scales + " scales and " + clears + " clears, the widest cell " + widest + " bonds",
                ops == 400_000 && setValues > 1_000 && walkRemoves > 1_000 && scales > 100 && clears > 100 && widest > 40);
        check("every put, remove, get, containsKey and face read what the TreeMap read, to the bit (" + readsDiffered + " differed)", readsDiffered == 0);
        check("after every operation the walks of entries, ids and faces were the TreeMap's, in its order, to the bit (" + walksDiffered + " differed)",
                walksDiffered == 0);
        check("...the total was its faces summed from the first id, to the bit (" + totalsDiffered + " differed)", totalsDiffered == 0);
        check("...and equals and hashCode answered as the TreeMap's, both ways (" + equalsDiffered + " differed)", equalsDiffered == 0);

        BondFaces e = new BondFaces();
        e.putFace(3, 1);
        e.putFace(5, 2);
        boolean refused = false;
        try {
            for (Map.Entry<Integer, Double> f : e.entrySet()) e.putFace(f.getKey() + 1, 9);
        } catch (java.util.ConcurrentModificationException ex) {
            refused = true;
        }
        check("a bond added while its cell is walked stops the walk, as the TreeMap's does", refused);

        // REV-OBK1's P2: a change outside the walk while a bond is still to be read stops it, as the TreeMap's does;
        // with nothing left to read, it ends quietly, as the TreeMap's does.
        boolean[] removed = { stops(new BondFaces(), 2, false, m -> m.remove(1)), stops(new TreeMap<>(), 2, false, m -> m.remove(1)),
                stops(new BondFaces(), 2, false, m -> ((BondFaces) m).removeFace(1)) };
        check("a bond removed while one is still to walk stops the walk, as the TreeMap's does (by remove: " + removed[0]
                + ", by removeFace: " + removed[2] + ", the TreeMap: " + removed[1] + ")", removed[1] && removed[0] && removed[2]);
        boolean cleared = stops(new BondFaces(), 1, false, Map::clear), treeCleared = stops(new TreeMap<>(), 1, false, Map::clear);
        check("a clear in the middle of a walk stops it, as the TreeMap's does (" + cleared + ", the TreeMap: " + treeCleared + ")",
                treeCleared && cleared);
        boolean quiet = stops(new BondFaces(), 2, true, m -> m.remove(3)), treeQuiet = stops(new TreeMap<>(), 2, true, m -> m.remove(3));
        check("...and a walk that removed its own bond and read the last ends quietly when that last is removed, as the TreeMap's does ("
                + quiet + ", the TreeMap: " + treeQuiet + ")", !treeQuiet && !quiet);
    }

    /**
     * Whether a walk of the bonds 1, 2 and 3 stops (ConcurrentModificationException) once `meddle` changes them from outside:
     * the walk reads `read` bonds first, and with `ownRemove` removes the last of them itself and reads the next.
     */
    static boolean stops(Map<Integer, Double> m, int read, boolean ownRemove, java.util.function.Consumer<Map<Integer, Double>> meddle) {
        for (int id = 1; id <= 3; id++) m.put(id, (double) id);
        Iterator<Map.Entry<Integer, Double>> it = m.entrySet().iterator();
        for (int k = 0; k < read; k++) it.next();
        if (ownRemove) { it.remove(); it.next(); }
        meddle.accept(m);
        try {
            while (it.hasNext()) it.next();
            return false;
        } catch (java.util.ConcurrentModificationException e) {
            return true;
        }
    }

    /* ------------------------------ 2. a total whose order matters ------------------------------ */

    static void orderedTotal() {
        System.out.println("--- 2. the total is summed in id order: faces whose sum in any other order differs ---");
        // Put in descending id order, so a total in the order of arrival would be the reverse.
        double[] faces = { 1, 1, 1e16 };
        int[] ids = { 9, 4, 2 };
        BondFaces a = new BondFaces();
        TreeMap<Integer, Double> b = new TreeMap<>();
        for (int i = 0; i < ids.length; i++) { a.putFace(ids[i], faces[i]); b.put(ids[i], faces[i]); }
        double idOrder = treeTotal(b);
        double arrival = 0;
        for (double f : faces) arrival += f;
        check("fixture: summed in id order (1e16 first) the faces give " + idOrder + ", in the order they came " + arrival,
                idOrder != arrival);
        check("the total is the sum in id order, to the bit (" + a.total() + ")",
                Double.doubleToRawLongBits(a.total()) == Double.doubleToRawLongBits(idOrder));
    }

    /* ------------------------------ 3. the cell ------------------------------ */

    static void theCell() {
        System.out.println("--- 3. the cell's own reads and writes against a TreeMap twin ---");
        HouseholdBalance balance = new HouseholdBalance();
        Household c = balance.cell(FamilyStructure.COUPLE, PayTier.COLLEGE);
        c.households = 100;
        TreeMap<Integer, Double> twin = new TreeMap<>();
        Random r = new Random(7);
        long differed = 0, removedByZero = 0;
        for (int step = 0; step < 20_000; step++) {
            int id = 1 + r.nextInt(80);
            double v = r.nextInt(6) == 0 ? (r.nextBoolean() ? 0 : -r.nextDouble()) : r.nextDouble() * 1e4;
            boolean recount = r.nextInt(3) > 0;
            // main's putBondFace and setBondFace: a positive face put, any other removed.
            if (v > 0) twin.put(id, v); else if (twin.remove(id) != null) removedByZero++;
            if (recount) c.setBondFace(id, v); else c.putBondFace(id, v);
            if (!recount) c.recountBonds();
            if (Double.doubleToRawLongBits(c.bonds()) != Double.doubleToRawLongBits(treeTotal(twin))
                    || Double.doubleToRawLongBits(c.bondFace(id)) != Double.doubleToRawLongBits(twin.getOrDefault(id, 0.0))
                    || !sameWalk(c.bondFace, twin)) differed++;
        }
        check("fixture: " + removedByZero + " holdings set to nothing or less, and dropped", removedByZero > 100);
        check("each set and recount left the cell's faces, its walk and its total the TreeMap twin's, to the bit (" + differed + " differed)",
                differed == 0);
        double scale = 1.0 / 3;
        c.redenominate(scale);
        twin.replaceAll((id, v) -> v * scale);
        check("a reform scales every face as the twin's, and the total is recounted from them, to the bit",
                sameWalk(c.bondFace, twin) && Double.doubleToRawLongBits(c.bonds()) == Double.doubleToRawLongBits(treeTotal(twin)));
        c.clearAll();
        check("a cleared cell holds no bond and no total", c.bondFace.isEmpty() && c.bonds() == 0 && c.bondFace(1) == 0);
    }
}
