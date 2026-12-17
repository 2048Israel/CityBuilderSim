# SavePaths.java - 79 lines · 6 methods · 0 constants · model

`ham/citybuildersim/SavePaths.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Physical save paths, including absent targets beneath real parents.

**Used by (18):** [DataSave](DataSave.md), [FirstHourCheck](FirstHourCheck.md), [GameFiles](GameFiles.md), [OptionalReads](OptionalReads.md), [PendingHistories](PendingHistories.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveFolderClaim](SaveFolderClaim.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 68 | **type** `final class SavePaths` | Physical save paths, including absent targets beneath real parents. |
| 13 | 1 | `private SavePaths()` |  |
| 15 | 24 | `static Path canonical(Path path)` |  |
| 41 | 21 | `private static Path nearestExisting(Path path) throws IOException` | Resolve the nearest existing physical ancestor once, without replaying its whole drive-root prefix. |
| 63 | 5 | `static Path within(Path root, Path path) throws IOException` |  |
| 69 | 5 | `static Path relative(Path root, String name) throws IOException` |  |
| 75 | 4 | `static Path bounded(Path root, Path path)` |  |

