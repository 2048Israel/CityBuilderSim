# GameVersion.java - 8,458 lines · 6 methods · 5 constants · model

`ham/citybuildersim/GameVersion.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> What build this is, and what shape its saves are.
> 
> VERSION names the producing build in the window and every save; bump it on release.
> 
> SAVE_FORMAT identifies the persisted schema. Newer saves and those below
> OLDEST_LOADABLE_FORMAT are refused intact. Before launch a breaking change
> raises both numbers; a defaulted addition needs neither. From launch the
> floor is the actually distributed final demo, and every later breaking
> format carries its SaveConversions step. WHY (SAVE1): a default release
> does not prove demo distribution; docs/steam/distributed-demo.md records it.
> 
> "Build EXE.bat" derives APPVER/jpackage from the VERSION declaration: keep one
> quoted literal on that line, ending in a semicolon. Its findstr matches the
> declaration keywords through the equals sign, so prose is not another match.
> WHY (2026-09-14): duplicated versions drifted to source 0.5.1 versus exe 0.5.0;
> matching the name alone also mistook this comment for a declaration.

**Used by (38):** [BankRulesCheck](BankRulesCheck.md), [BridgeCheck](BridgeCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [Credits](Credits.md), [CreditsCheck](CreditsCheck.md), [DemoCap](DemoCap.md), [EarthDepositsCheck](EarthDepositsCheck.md), [EarthSite](EarthSite.md), [EarthTerrainCheck](EarthTerrainCheck.md), [EnsembleCheck](EnsembleCheck.md), [Feedback](Feedback.md), [FirstHourCheck](FirstHourCheck.md), [Game](Game.md), [GameLog](GameLog.md), [GoldMiningCheck](GoldMiningCheck.md), [KeptCheck](KeptCheck.md), [LandmassCheck](LandmassCheck.md), [LaunchNote](LaunchNote.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [MaterialsCheck](MaterialsCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [RankingsCheck](RankingsCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayMode](ReplayMode.md), [RobustnessCheck](RobustnessCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [UserInterface](UserInterface.md), [WellCheck](WellCheck.md), [YearBook](YearBook.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 7351 | `GameVersion.VERSION` | `"0.9.357"` | Bump on release. |
| 8387 | `GameVersion.SAVE_FORMAT` | `69` | MKT1: the fare applied, the rider split and the fares banked cannot be recovered from format 68 after the fare policy has moved. |
| 8390 | `GameVersion.LAUNCH_SAVE_FORMAT` | `0` | The distributed final demo's format, pinned at launch forever; zero keeps prelaunch floor bumps. |
| 8398 | `GameVersion.OLDEST_LOADABLE_FORMAT` | `69` | The oldest save format this build loads. |
| 8406 | `GameVersion.NAME` | `"Civic Ledger"` | The game's name, on the title screen and in the window's title (BR1, 2026-10-27: Jerus chose Civic Ledger, the name itch.io and the releases already wore). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 8438 | **type** `public final class GameVersion` | What build this is, and what shape its saves are. |
| 8408 | 1 | `private GameVersion()` |  |
| 8411 | 3 | `public static String title()` | For the window title. |
| 8421 | 3 | `public static boolean isFromNewerBuild(int saveFormat)` | True when a save claims a format this build does not know how to read. |
| 8430 | 3 | `public static boolean isNoLongerReadable(int saveFormat)` | True when a save is older than this build loads, below OLDEST_LOADABLE_FORMAT: refused as a newer build's is, its file left as it was, the player told in noLongerReadable()'s words. |
| 8439 | 6 | `public static String fromNewerBuild(String savedBy)` | What the player is told about a save from a newer build (FW1): which build wrote it, so they know the build that opens it, as noLongerReadable() names the older one. |
| 8452 | 6 | `public static String noLongerReadable(String savedBy)` | What the load screen's slot list, a refused load and the log tell the player when a save is older than this build loads: the build that saved the city, which still opens it, and this one, which cannot. |

