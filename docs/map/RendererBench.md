# RendererBench.java - 114 lines · 7 methods · 1 constants · interface

`ham/citybuildersim/ui/RendererBench.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Harness boundary for retired windows and renderer faults; no graphics backend, cache flags or budgets change.
> 
> <p>WHY. The earlier assertions could report all OK while Prism printed renderer-thread exceptions that never reached the
> harness's FX calls. In particular, equal snapshots could be two failed pictures. Preserve the raw stderr diagnostics,
> make renderer faults a finding, and prove that retired windows release their graphs before the next page is judged.

**Uses:** [UserInterface](UserInterface.md) (3), [FollowBench](FollowBench.md) (3), [FrameBench](FrameBench.md) (2)

**Used by (3):** [FrameBench](FrameBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [UiSteadyCheck](UiSteadyCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 25 | `RendererBench.CLOSED` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 26 | `private static volatile boolean watching` |  |
| 27 | `private final PrintStream original, tapped` |  |
| 28 | `private final AtomicInteger faults` |  |
| 29 | `private final AtomicReference<String> first` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 93 | **type** `public final class RendererBench implements AutoCloseable` | Harness boundary for retired windows and renderer faults; no graphics backend, cache flags or budgets change. |
| 23 | 2 | **type** `private record Closed(String screen, WeakReference<FrameBench> bench, WeakReference<UserInterface> ui, Weak...` |  |
| 31 | 32 | `private RendererBench()` |  |
| 64 | 6 | `public static RendererBench watch()` |  |
| 71 | 8 | `static void closed(FrameBench bench, UserInterface ui, Scene scene)` |  |
| 81 | 22 | `public static boolean closedFixtures(PrintStream out) throws Exception` | As KeptCheck's retired-fixture law: return caller frames, drain FX work, then collect twice. |
| 104 | 1 | `public int faults()` |  |
| 105 | 1 | `public void report(PrintStream out)` |  |
| 107 | 7 | `public void close() throws Exception` |  |

