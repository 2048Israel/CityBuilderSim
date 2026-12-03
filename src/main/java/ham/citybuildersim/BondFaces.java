package ham.citybuildersim;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * One household cell's bonds: the face per household it holds of each, by
 * the bond's id (CorporateBond.id()), as two arrays kept in id order, the
 * order a TreeMap kept them in, so every walk over a cell's bonds is the
 * same walk and every sum of them the same sum, to the bit.
 *
 * WHY (OBK1, 2026-12-02): it was a TreeMap<Integer, Double>, and the
 * household cells' bond work is nearly all reads of it: every bond is a
 * stock of the books (HouseholdBalance.stocks()), read for every cell and
 * every move of people, and every cell's total is recounted from it. On a
 * played city at month 1,200 (141 cells holding about 55 bonds each, 68
 * bonds in all) its lookups were 4.6% of the month and the recounts 2.2%:
 * each a walk of boxed keys and nodes, where a cell's 55 ids and faces fit
 * in two short arrays. The brief's three costs (the book's insertion, the
 * settle's recount at every fill, the fold's spread) had been mended by
 * AP8, AP11 and RES3 before OBK1 measured them: docs/queue/OBK1-notes.md.
 *
 * A Map as the TreeMap was, for every caller that walks or compares it;
 * the cell's own reads and writes (Household.bondFace(), putBondFace(),
 * recountBonds()) go through face(), putFace() and total(), unboxed. A
 * value is stored as given (a face of 0 or less is the caller's to remove,
 * as before); a null key or value is refused, as no caller sets one.
 */
final class BondFaces extends AbstractMap<Integer, Double> {

    private int[] ids = new int[8];
    private double[] faces = new double[8];
    private int size;
    /** Structural changes (an id added or removed), for the iterators' fail-fast check, as TreeMap's. */
    private int modCount;

    private int find(int id) { return Arrays.binarySearch(ids, 0, size, id); }

    /** The face per household held of one bond, 0 when none is. */
    double face(int id) {
        int i = find(id);
        return i >= 0 ? faces[i] : 0;
    }

    /** Sets the face held of one bond, adding the bond when it is new. */
    void putFace(int id, double face) {
        int i = find(id);
        if (i >= 0) { faces[i] = face; return; }
        i = -i - 1;
        if (size == ids.length) {
            ids = Arrays.copyOf(ids, size * 2);
            faces = Arrays.copyOf(faces, size * 2);
        }
        System.arraycopy(ids, i, ids, i + 1, size - i);
        System.arraycopy(faces, i, faces, i + 1, size - i);
        ids[i] = id;
        faces[i] = face;
        size++;
        modCount++;
    }

    /** Drops one bond. @return whether it was held */
    boolean removeFace(int id) {
        int i = find(id);
        if (i < 0) return false;
        removeAt(i);
        return true;
    }

    private void removeAt(int i) {
        System.arraycopy(ids, i + 1, ids, i, size - i - 1);
        System.arraycopy(faces, i + 1, faces, i, size - i - 1);
        size--;
        modCount++;
    }

    /** The faces summed in id order: the TreeMap's values() summed from the first. */
    double total() {
        double t = 0;
        for (int i = 0; i < size; i++) t += faces[i];
        return t;
    }

    /* ------------------------------ the Map ------------------------------ */

    @Override public int size() { return size; }

    @Override public boolean isEmpty() { return size == 0; }

    @Override public boolean containsKey(Object key) { return key instanceof Integer id && find(id) >= 0; }

    @Override public Double get(Object key) {
        if (!(key instanceof Integer id)) return null;
        int i = find(id);
        return i >= 0 ? faces[i] : null;
    }

    @Override public Double put(Integer key, Double value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        Double was = get(key);
        putFace(key, value);
        return was;
    }

    @Override public Double remove(Object key) {
        if (!(key instanceof Integer id)) return null;
        int i = find(id);
        if (i < 0) return null;
        double was = faces[i];
        removeAt(i);
        return was;
    }

    @Override public void clear() {
        if (size > 0) modCount++;
        size = 0;
    }

    @Override public void replaceAll(BiFunction<? super Integer, ? super Double, ? extends Double> function) {
        for (int i = 0; i < size; i++) faces[i] = Objects.requireNonNull(function.apply(ids[i], faces[i]));
    }

    @Override public Set<Map.Entry<Integer, Double>> entrySet() {
        return new AbstractSet<>() {
            @Override public int size() { return size; }
            @Override public Iterator<Map.Entry<Integer, Double>> iterator() { return new Walk(); }
        };
    }

    /**
     * The bonds in id order; remove() drops the last one returned, as TreeMap's iterator does. A change made
     * outside the walk stops it at its next step whenever a bond was still to be read when the change came (`end`,
     * the size the walk last knew), as TreeMap's iterator, which holds its next node, stops: a removal or a clear()
     * never ends it quietly (REV-OBK1, P2: the walk read `next < size`, so a removal with one bond still to walk, or
     * a clear(), ended it and skipped that bond).
     */
    private final class Walk implements Iterator<Map.Entry<Integer, Double>> {
        private int next, last = -1, expected = modCount, end = size;

        @Override public boolean hasNext() { return modCount == expected ? next < size : next < end; }

        @Override public Map.Entry<Integer, Double> next() {
            if (modCount != expected) throw new ConcurrentModificationException();
            if (next >= size) throw new NoSuchElementException();
            last = next++;
            return new Face(ids[last]);
        }

        @Override public void remove() {
            if (last < 0) throw new IllegalStateException();
            if (modCount != expected) throw new ConcurrentModificationException();
            removeAt(last);
            next = last;
            last = -1;
            expected = modCount;
            end = size;
        }
    }

    /** One bond's entry, read and written through to the arrays by its id. */
    private final class Face implements Map.Entry<Integer, Double> {
        private final int id;

        Face(int id) { this.id = id; }

        @Override public Integer getKey() { return id; }

        @Override public Double getValue() {
            int i = find(id);
            if (i < 0) throw new IllegalStateException("bond " + id + " is no longer held");
            return faces[i];
        }

        @Override public Double setValue(Double value) {
            Objects.requireNonNull(value);
            int i = find(id);
            if (i < 0) throw new IllegalStateException("bond " + id + " is no longer held");
            double was = faces[i];
            faces[i] = value;
            return was;
        }

        @Override public boolean equals(Object o) {
            return o instanceof Map.Entry<?, ?> e && getKey().equals(e.getKey()) && getValue().equals(e.getValue());
        }

        @Override public int hashCode() { return getKey().hashCode() ^ getValue().hashCode(); }

        @Override public String toString() { return id + "=" + getValue(); }
    }
}
