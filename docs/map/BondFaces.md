# BondFaces.java - 200 lines · 25 methods · 0 constants · model

`ham/citybuildersim/BondFaces.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> One household cell's bonds: the face per household it holds of each, by
> the bond's id (CorporateBond.id()), as two arrays kept in id order, the
> order a TreeMap kept them in, so every walk over a cell's bonds is the
> same walk and every sum of them the same sum, to the bit.
> 
> WHY (OBK1, 2026-12-02): it was a TreeMap<Integer, Double>, and the
> household cells' bond work is nearly all reads of it: every bond is a
> stock of the books (HouseholdBalance.stocks()), read for every cell and
> every move of people, and every cell's total is recounted from it. On a
> played city at month 1,200 (141 cells holding about 55 bonds each, 68
> bonds in all) its lookups were 4.6% of the month and the recounts 2.2%:
> each a walk of boxed keys and nodes, where a cell's 55 ids and faces fit
> in two short arrays. The brief's three costs (the book's insertion, the
> settle's recount at every fill, the fold's spread) had been mended by
> AP8, AP11 and RES3 before OBK1 measured them: docs/queue/OBK1-notes.md.
> 
> A Map as the TreeMap was, for every caller that walks or compares it;
> the cell's own reads and writes (Household.bondFace(), putBondFace(),
> recountBonds()) go through face(), putFace() and total(), unboxed. A
> value is stored as given (a face of 0 or less is the caller's to remove,
> as before); a null key or value is refused, as no caller sets one.

**Used by (2):** [BondFacesCheck](BondFacesCheck.md), [Household](Household.md)

## Sections

| line | section |
|---:|---|
| 92 | · the Map |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `private int[] ids` |  |
| 40 | `private double[] faces` |  |
| 41 | `private int size` |  |
| 43 | `private int modCount` | Structural changes (an id added or removed), for the iterators' fail-fast check, as TreeMap's. |
| 147 | `private int next, last` |  |
| 171 | `private final int id` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 164 | **type** `final class BondFaces extends AbstractMap<Integer, Double>` | One household cell's bonds: the face per household it holds of each, by the bond's id (CorporateBond.id()), as two arrays kept in id order, the order a TreeMap kept them in, so every walk over a cell's bonds is the sa... |
| 45 | 1 | `private int find(int id)` |  |
| 48 | 4 | `double face(int id)` | The face per household held of one bond, 0 when none is. |
| 54 | 15 | `void putFace(int id, double face)` | Sets the face held of one bond, adding the bond when it is new. |
| 71 | 6 | `boolean removeFace(int id)` | Drops one bond. |
| 78 | 6 | `private void removeAt(int i)` |  |
| 86 | 5 | `double total()` | The faces summed in id order: the TreeMap's values() summed from the first. |

### the Map (lines 92-200)

| line | len | member | says |
|---:|---:|---|---|
| 94 | 1 | `public int size()` |  |
| 96 | 1 | `public boolean isEmpty()` |  |
| 98 | 1 | `public boolean containsKey(Object key)` |  |
| 100 | 5 | `public Double get(Object key)` |  |
| 106 | 7 | `public Double put(Integer key, Double value)` |  |
| 114 | 8 | `public Double remove(Object key)` |  |
| 123 | 4 | `public void clear()` |  |
| 128 | 3 | `public void replaceAll(BiFunction<? super Integer, ? super Double, ? extends Double> function)` |  |
| 132 | 6 | `public Set<Map.Entry<Integer, Double>> entrySet()` |  |
| 146 | 22 | **type** `private final class Walk implements Iterator<Map.Entry<Integer, Double>>` | The bonds in id order; remove() drops the last one returned, as TreeMap's iterator does. |
| 149 | 1 | `public boolean hasNext()` _(in BondFaces.Walk)_ |  |
| 151 | 6 | `public Map.Entry<Integer, Double> next()` _(in BondFaces.Walk)_ |  |
| 158 | 9 | `public void remove()` _(in BondFaces.Walk)_ |  |
| 170 | 30 | **type** `private final class Face implements Map.Entry<Integer, Double>` | One bond's entry, read and written through to the arrays by its id. |
| 173 | 1 | `Face(int id)` _(in BondFaces.Face)_ |  |
| 175 | 1 | `public Integer getKey()` _(in BondFaces.Face)_ |  |
| 177 | 5 | `public Double getValue()` _(in BondFaces.Face)_ |  |
| 183 | 8 | `public Double setValue(Double value)` _(in BondFaces.Face)_ |  |
| 192 | 3 | `public boolean equals(Object o)` _(in BondFaces.Face)_ |  |
| 196 | 1 | `public int hashCode()` _(in BondFaces.Face)_ |  |
| 198 | 1 | `public String toString()` _(in BondFaces.Face)_ |  |

