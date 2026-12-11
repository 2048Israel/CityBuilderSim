# RendererBench.java - 120 lines · 8 methods · 1 constants · interface

`ham/citybuildersim/ui/RendererBench.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Harness boundary for retired windows and renderer faults; no graphics backend, cache flags or budgets change.
> 
> <p>WHY. The earlier assertions could report all OK while Prism printed renderer-thread exceptions that never reached the
> harness's FX calls. In particular, equal snapshots could be two failed pictures. Preserve the raw stderr diagnostics,
> make renderer faults a finding, and prove that retired windows release their graphs before the next page is judged.

**Uses:** [UserInterface](UserInterface.md) (3), [FollowBench](FollowBench.md) (3), [FrameBench](FrameBench.md) (2)

**Used by (6):** [ConstructionPageCheck](ConstructionPageCheck.md), [FrameBench](FrameBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [RankingsCheck](RankingsCheck.md), [UiSteadyCheck](UiSteadyCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 25 | `RendererBench.CLOSED` | `new ArrayList<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 26 | `private static int lastClosedToastLives` |  |
| 27 | `private static volatile boolean watching` |  |
| 28 | `private final PrintStream original, tapped` |  |
| 29 | `private final AtomicInteger faults` |  |
| 30 | `private final AtomicReference<String> first` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 99 | **type** `public final class RendererBench implements AutoCloseable` | Harness boundary for retired windows and renderer faults; no graphics backend, cache flags or budgets change. |
| 23 | 2 | **type** `private record Closed(String screen, WeakReference<FrameBench> bench, WeakReference<UserInterface> ui, Weak...` |  |
| 32 | 32 | `private RendererBench()` |  |
| 65 | 7 | `public static RendererBench watch()` |  |
| 73 | 8 | `static void closed(FrameBench bench, UserInterface ui, Scene scene)` |  |
| 83 | 24 | `public static boolean closedFixtures(PrintStream out) throws Exception` | As KeptCheck's retired-fixture law: return caller frames, drain FX work, then collect twice. |
| 108 | 1 | `public static int lastClosedToastLives()` |  |
| 110 | 1 | `public int faults()` |  |
| 111 | 1 | `public void report(PrintStream out)` |  |
| 113 | 7 | `public void close() throws Exception` |  |

