# CityBuilderSim.java - 83 lines · 3 methods · 0 constants · interface

`ham/citybuildersim/CityBuilderSim.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The way in.
> 
> Deliberately does NOT extend Application, and that is load-bearing rather than
> a style choice: the JVM launcher checks whether the main class is an
> Application subclass and, if it is, refuses to start unless javafx.graphics is
> on the MODULE path - the "JavaFX runtime components are missing" error. A
> launcher class that merely calls launch() sidesteps that check, which is the
> only reason the packaged jar runs at all. See claude/packaging-and-distribution.md.

**Uses:** [SaveFolderClaim](SaveFolderClaim.md) (5), [GameFiles](GameFiles.md) (2), [GameLog](GameLog.md) (2), [Feedback](Feedback.md) (1), [Sound](Sound.md) (1), [DemoCap](DemoCap.md) (1), [UserInterface](UserInterface.md) (1)

**Used by (1):** [SaveSafetyCheck](SaveSafetyCheck.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 61 | **type** `public class CityBuilderSim` | The way in. |
| 32 | 22 | `static SaveFolderClaim.Outcome gate()` | The start-up's gate, main's first act (SVS1 REV #15, #20): the save folder's claim, then the log. |
| 55 | 15 | `public static void main(String[] args)` |  |
| 79 | 4 | `private static void installCrashHandler()` | Catches what nothing else did. |

