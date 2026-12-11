# BondFacesCheck.java - 271 lines · 10 methods · 0 constants · harnesses

`ham/citybuildersim/BondFacesCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> A household cell's bonds in two arrays (BondFaces, OBK1) against the
> TreeMap they were in before: every operation a caller makes, and every
> walk and sum, the same to the bit.
> 
> WHY: OBK1 moved the cells' bond holdings out of a TreeMap<Integer, Double>
> because its lookups and recounts were 7% of a played month; the month
> must not move by a bit, so the arrays are held to the TreeMap op by op
> here, and the played city's months are compared with main's outside
> (docs/queue/OBK1-notes.md: the saved city and the playtest's trace).
> 
> What this has to prove:
>  1. Every Map operation the callers make (put, get, remove, containsKey,
>     size, the walks of entries, ids and faces, an entry's setValue, the
>     walk's remove, replaceAll, clear, equals and hashCode) gives what the
>     TreeMap gives, over a long seeded run with faces that tie, vanish and
>     sit at the edges of a double; and the total is the TreeMap's faces
>     summed from the first id, to the bit, after every one.
>  2. ...a total whose order matters: faces whose sum in id order differs
>     from their sum in any other, so a total in another order is caught.
>  3. The cell's own reads and writes (Household.bondFace(), setBondFace(),
>     putBondFace(), recountBonds(), a reform's scale and clearAll()) on a
>     cell, against a TreeMap twin driven the same way.

**Uses:** [BondFaces](BondFaces.md) (14), [HouseholdBalance](HouseholdBalance.md) (2), [Household](Household.md) (1), [FamilyStructure](FamilyStructure.md) (1), [PayTier](PayTier.md) (1)

**Used by (1):** [BondCheck](BondCheck.md)

## Sections

| line | section |
|---:|---|
| 51 | · helpers |
| 95 | · 1. every operation |
| 219 | · 2. a total whose order matters |
| 238 | · 3. the cell |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 238 | **type** `public final class BondFacesCheck` | A household cell's bonds in two arrays (BondFaces, OBK1) against the TreeMap they were in before: every operation a caller makes, and every walk and sum, the same to the bit. |
| 38 | 4 | `static void check(String label, boolean ok)` |  |
| 43 | 7 | `public static void main(String[] args)` |  |

### helpers (lines 51-94)

| line | len | member | says |
|---:|---:|---|---|
| 54 | 5 | `static double treeTotal(Map<Integer, Double> tree)` | The TreeMap's faces summed from the first id: main's recountBonds(). |
| 61 | 14 | `static boolean sameWalk(BondFaces a, TreeMap<Integer, Double> b)` | Whether the two hold the same ids in the same order with the same faces to the bit, walked by entries, by ids and by faces. |
| 76 | 3 | `static boolean sameBits(Double a, Double b)` |  |
| 81 | 13 | `static double face(Random r)` | A face as the model makes them, and the edges a double has: ties, a negative zero, the smallest and largest, a NaN. |

### 1. every operation (lines 95-218)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 103 | `static void operations()` |  |
| 205 | 13 | `static boolean stops(Map<Integer, Double> m, int read, boolean ownRemove, java.util.function.Consumer<Map<Integer, Double>> med...` | Whether a walk of the bonds 1, 2 and 3 stops (ConcurrentModificationException) once `meddle` changes them from outside: the walk reads `read` bonds first, and with `ownRemove` removes the last of them itself and reads... |

### 2. a total whose order matters (lines 219-237)

| line | len | member | says |
|---:|---:|---|---|
| 221 | 16 | `static void orderedTotal()` |  |

### 3. the cell (lines 238-271)

| line | len | member | says |
|---:|---:|---|---|
| 240 | 31 | `static void theCell()` |  |

