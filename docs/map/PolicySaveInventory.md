# PolicySaveInventory.java - 377 lines · 20 methods · 0 constants · model

`ham/citybuildersim/PolicySaveInventory.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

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
| 358 | `private final String key` |  |
| 359 | `private int next` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 357 | **type** `final class PolicySaveInventory` | Classifies the keys declared by DataSave and the leaves of its policy carriers. |
| 28 | 4 | `private PolicySaveInventory(Set<Enum<?>> remaining)` |  |
| 33 | 8 | `static void check(DataSave saved, Set<Enum<?>> remaining)` |  |
| 42 | 15 | `private void scalarDials()` |  |
| 58 | 76 | `private void recordDials()` |  |
| 135 | 66 | `private void arrayDials(DataSave saved)` |  |
| 202 | 19 | `private static void foreignDials(Slots fx)` |  |
| 222 | 3 | `private static void ruleDials(Slots slots, Enum<?>[] dials)` |  |
| 226 | 75 | `private void exclusions()` |  |
| 302 | 13 | `private void report()` |  |
| 316 | 7 | `private void fields(String prefix, Class<?> type)` |  |
| 324 | 7 | `private void record(String key)` |  |
| 332 | 6 | `private Slots slots(String key, double[] saved)` |  |
| 339 | 5 | `private Type expand(String key)` |  |
| 345 | 7 | `private void replay(String key, Enum<?>...dials)` |  |
| 353 | 3 | `private void exclude(String keys)` |  |
| 357 | 20 | **type** `private final class Slots` |  |
| 361 | 1 | `Slots(String key)` _(in PolicySaveInventory.Slots)_ |  |
| 363 | 1 | `void replay(Enum<?>...dials)` _(in PolicySaveInventory.Slots)_ |  |
| 365 | 3 | `void replay(int count, Enum<?>...dials)` _(in PolicySaveInventory.Slots)_ |  |
| 369 | 3 | `void exclude(int count)` _(in PolicySaveInventory.Slots)_ |  |
| 373 | 3 | `void excludeThrough(int end)` _(in PolicySaveInventory.Slots)_ |  |

