# PolicySaveInventory.java - 370 lines · 20 methods · 0 constants · model

`ham/citybuildersim/PolicySaveInventory.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Classifies the keys declared by DataSave and the leaves of its policy carriers.
> A new field or mixed-array slot needs a replay or an explicit reason to exclude it.

**Uses:** [EducationType](EducationType.md) (7), [SaveFileCheck](SaveFileCheck.md) (5), [DataSave](DataSave.md) (3), [WageBand](WageBand.md) (1), [JobType](JobType.md) (1), [HoldingsRules](HoldingsRules.md) (1), [BankRules](BankRules.md) (1), [CreditRules](CreditRules.md) (1)

**Used by (1):** [SaveFileCheck](SaveFileCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 22 | `private final Map<String, Type> declared` |  |
| 23 | `private final Set<String> classified` |  |
| 24 | `private final Set<String> unswept` |  |
| 25 | `private final Set<Enum<?>> mapped` |  |
| 26 | `private final Set<Enum<?>> remaining` |  |
| 351 | `private final String key` |  |
| 352 | `private int next` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 350 | **type** `final class PolicySaveInventory` | Classifies the keys declared by DataSave and the leaves of its policy carriers. |
| 28 | 4 | `private PolicySaveInventory(Set<Enum<?>> remaining)` |  |
| 33 | 8 | `static void check(DataSave saved, Set<Enum<?>> remaining)` |  |
| 42 | 15 | `private void scalarDials()` |  |
| 58 | 72 | `private void recordDials()` |  |
| 131 | 64 | `private void arrayDials(DataSave saved)` |  |
| 196 | 19 | `private static void foreignDials(Slots fx)` |  |
| 216 | 3 | `private static void ruleDials(Slots slots, Enum<?>[] dials)` |  |
| 220 | 74 | `private void exclusions()` |  |
| 295 | 13 | `private void report()` |  |
| 309 | 7 | `private void fields(String prefix, Class<?> type)` |  |
| 317 | 7 | `private void record(String key)` |  |
| 325 | 6 | `private Slots slots(String key, double[] saved)` |  |
| 332 | 5 | `private Type expand(String key)` |  |
| 338 | 7 | `private void replay(String key, Enum<?>...dials)` |  |
| 346 | 3 | `private void exclude(String keys)` |  |
| 350 | 20 | **type** `private final class Slots` |  |
| 354 | 1 | `Slots(String key)` _(in PolicySaveInventory.Slots)_ |  |
| 356 | 1 | `void replay(Enum<?>...dials)` _(in PolicySaveInventory.Slots)_ |  |
| 358 | 3 | `void replay(int count, Enum<?>...dials)` _(in PolicySaveInventory.Slots)_ |  |
| 362 | 3 | `void exclude(int count)` _(in PolicySaveInventory.Slots)_ |  |
| 366 | 3 | `void excludeThrough(int end)` _(in PolicySaveInventory.Slots)_ |  |

