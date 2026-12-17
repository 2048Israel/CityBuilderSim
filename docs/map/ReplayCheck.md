# ReplayCheck.java - 2,594 lines · 54 methods · 2 constants · harnesses

`ham/citybuildersim/ReplayCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Replay of a recorded city (batch TR1, 2026-10-31): the recorder, the throwaway copy, the input log, and what recording costs;
> and Follow (batch TR2, 2026-11-09): the timeline of the input logs and the player that plays it, with TR1's four review fixes.
> Timing harness (Timing.HARNESSES): section 6 judges the recorder's FX-thread cost through Timing.
> 
> What it has to prove (the numbers are the brief's section 7, docs/queue/TR1.md):
>   1. a recording writes one month each, and a rewind rewrites from the next: a grown city, "Record this city" on, played 24
>      months, has 24 month files, the meta and the history, and only its native save files plus bounded verified metadata under
>      saves/; loaded back at month 12 (the save carries the switch and the id) and played 3 months with the property tax moved (R0: the income tax is shut until 1917, so the open dial),
>      the months past 15 are gone, 13 to 15 are rewritten (13's save carries the new rate) and 1 to 12 are byte for byte what
>      they were; a city founded after that records nothing; and a writer held behind by the backlog never holds the clock;
>   2. replaying month N gives the figures the city had at N: population, cash, GDP, the price level and the map's building
>      count, at the first, a middle and the last month; a quick step swaps the map to N's count and nothing else; the
>      recording's history cut at a month is the history the city had then, series by series, and a cut is right across the
>      yearly fold and the finished years of trade;
>   3. nothing sticks: a rate changed on the copy is the recorded one after a step away and back, the copy records nothing and
>      lives in a folder of its own, and the recording's files and the player's folder are byte for byte unchanged;
>   4. the input log round-trips - every kind, event for event, the moves closer than MOVE_EVERY_MS dropped, the sittings oldest
>      first, a file cut mid-record reads back a prefix, a sitting still open reads up to its last flush - and a re-enacted Save,
>      Load and Quit on the copy writes nothing outside the copy's own folder;
>   5. the camera's arithmetic (CameraPath): a glide's ends are exact on the globe and the plane, its middle scale the ends'
>      geometric mean, its ease symmetric, monotone and still at both ends, the centre's share the formula's (2/3 at the middle
>      for a ratio of 4, the eased share when the scales match, halfway on the equator), its month linear; the fly out ends at
>      the widest scale on the city and takes as long as the doublings say; the smooth hand's five notches sum to ZOOM_STEP^5
>      and ease out, a held key's velocity rises and falls without a jump, a hitch is a pause, a drift moves until still();
>      5b. the graphs behind the city (ReplayGraphs): the recording's months in order, scaled to its highest, a year of GDP;
>      5c. a quick step leaves most of the map's pictures as they were: a month on, fewer than half the tiles in view have another
>      stamp, those that have the same stamp paint the same pixels in both maps, and the new map's tiles read the ground carried over;
>      5d. a replay's camera move loads first and then runs (CM1): in the real window, off screen, the normal game draws its map with
>      no camera, no loaded move and nothing pinned; a glide from the street to the whole map reaches Ready with every plan view
>      loaded, holds its pins while it waits and runs on a click; a glide across months does the same and runs on a key; while
>      they run no frame asks the worker, draws unpainted ground or lets a picture go, over at least L0 and FAR for the first, and
>      afterwards nothing is pinned or held; and Esc while a glide loads leaves the camera idle with nothing held (ReplayMoveProbe.check;
>      skipped where JavaFX cannot start, as in the cloud);
>   6. recording costs the month only its fill and changes nothing in it: two same cities played 12 months, one recording, agree
>      to the last digit; the recorder's FX-thread cost per month is within SaveWriter.CLOCK_MS (printed, with the size of a month's
>      file and of the history, and of a month at deflate level 6 and 1);
>   7. TR1's review (TR2): a log writer whose write failed takes no more events and lets go of its file (it can be deleted); a save
>      whose recording id is not the shape Recording.newId writes ("../escape", a drive path) gives no folder, recording off, and
>      records nothing outside recordings/; a first write after a load that fails leaves no month of the old timeline past it, and
>      one that cannot clear the old months writes nothing and ends the recording on the next month; a month that autosaves is
>      filled once, and the recording's month is the autosave's save but for its name; a recording's tasks queued behind a first write
>      that fails (the writer held: the months after it, the history an autosave hands over, the history switching off writes) write
>      nothing beside the old months, and a new timeline (switched off and on) is not ended by the failure of the one before;
>      R16-Q2 replaces both first tasks across windows: the following archived month retains its full own origin and graphs;
>   8. the timeline (InputTimeline, FollowPlayer): two sittings with a rewind give a segment each (and a third where the recording
>      holds the older one's later months), startOf finds a month's segment and marker, a skipped month the marker past it, and
>      none a month no log reaches; a sitting that loads an earlier save is cut into runs; stateAt gives the screen, the mouse, the
>      window, the map and the buttons; a gap of more than IDLE_GAP_MS plays in IDLE_KEEP_MS with idle skipping on and in full with
>      it off; crossing a segment switches sittings; stopping and rejoining at now() lands where it stopped;
>   9. Follow into a headless copy: a real recording and a sitting logged with the writer, played by FollowPlayer into a Target over
>      a ReplayCity that loads each month whole as the log turns it: the copy is at each logged month in order, the screens arrive
>      in logged order at their logged times divided by the speed (to the frame), joining mid-month loads the month and catches
>      its input up flagged, and ends on the screen playing from the month's start reaches; nothing in the recording is written;
>  10. Follow in the real window: the rules (FollowRules) drop what a copy must not do again - anything logged on a game menu (Save,
>      Load, New city, Settings and Quit live there) or while the copy is on one, anything under a dialog, a click on a node that
>      opens a menu or moves the clock, Space, Left, Right and F11, Esc and P where they would open the menu - and keep the
>      rest; then a sitting logged with the writer over a copy of the recording is played into the window by frames: the copy
>      is at each logged month as its marker passes, each click on a rail tab takes it to that tab's screen before the SCREEN
>      marker comes and the screens arrive in order, the click on the Menu button is dropped and Follow stays on through every
>      press, the ghost sits at the logged pointer, a stop and a join in mid-month reaches the screen and month that a run
> ... (9 more lines in the source)

**Uses:** [InputLog](InputLog.md) (201), [Recording](Recording.md) (118), [CameraPath](CameraPath.md) (106), [GameFiles](GameFiles.md) (76), [InputTimeline](InputTimeline.md) (50), [FollowRules](FollowRules.md) (49), [ReplayCity](ReplayCity.md) (38), [Game](Game.md) (35), [HistorySave](HistorySave.md) (30), [DataSave](DataSave.md) (27), [FollowPlayer](FollowPlayer.md) (26), [SavedTimeline](SavedTimeline.md) (16), [SaveWriter](SaveWriter.md) (16), [ReplayGraphs](ReplayGraphs.md) (15), [CityMap](CityMap.md) (11), [SavedHistory](SavedHistory.md) (11), [SavedGenerations](SavedGenerations.md) (11), [FollowBench](FollowBench.md) (10), [ReplayMoveProbe](ReplayMoveProbe.md) (8), [MapTiles](MapTiles.md) (7), [MapFrame](MapFrame.md) (7), [GamePrefs](GamePrefs.md) (7), [TaxPolicy](TaxPolicy.md) (5), [World](World.md) (4), [TilePainter](TilePainter.md) (4), [SavePaths](SavePaths.md) (4), [PartnerTrade](PartnerTrade.md) (4), [Timing](Timing.md) (3), [SaveSlotCheck](SaveSlotCheck.md) (3), [TempDirs](TempDirs.md) (3)... and 9 more

**Used by (3):** [FollowBench](FollowBench.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveSlotCheck](SaveSlotCheck.md)

## Sections

| line | section |
|---:|---|
| 821 | · 1. a recording writes one month each, and a rewind rewrites from the next |
| 1094 | · 3. nothing sticks |
| 1159 | · 4. the input log round-trips; a re-enacted Save, Load, Quit writes nothing |
| 1294 | · 5. the camera's arithmetic |
| 1527 | · 5d. a replay's camera move loads first, then runs with nothing unpainted and nothing asked (CM1) |
| 1566 | · 6. recording costs the month only its fill, and changes nothing in it |
| 1753 | 7. TR1's review: a failed log write, an id from a save, a failed first write, a month that autosaves |
| 2103 | 8. the timeline |
| 2345 | 9. Follow into a headless copy |
| 2447 | 10. Follow in the window |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 97 | `ReplayCheck.GROWN` | `48` | The month the section 1 to 4 city is grown to before it is recorded. |
| 100 | `ReplayCheck.GROWN_SIX` | `36` | The month the section 6 cities are grown to. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 94 | `static int fails` |  |
| 2107 | `final ReplayCity copy` |  |
| 2108 | `final List<String> calls` |  |
| 2109 | `final List<InputLog.Event> events` |  |
| 2110 | `final List<Boolean> catching` |  |
| 2111 | `final List<Integer> months` |  |
| 2112 | `final List<String> screens` |  |
| 2113 | `final List<Double> screenTimes` |  |
| 2114 | `double elapsed` |  |
| 2115 | `String screen` |  |
| 2116 | `boolean loaded` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 92 | 2503 | **type** `public class ReplayCheck` | Replay of a recorded city (batch TR1, 2026-10-31): the recorder, the throwaway copy, the input log, and what recording costs; and Follow (batch TR2, 2026-11-09): the timeline of the input logs and the player that play... |
| 103 | 4 | `static void helper(String label, boolean ok)` | An assertion's line: Timing.verdict says OK, FAIL, or SOFT with the figure and its budget. |
| 109 | 10 | `static double[] districtsMiddle(CityMap map)` | The middle of a map's districts in plots {x, y}: where a view of the city looks. |
| 121 | 13 | `static long[] stampsOf(MapTiles tiles, CityMap map, List<long[]> view)` | The stamps of the tiles in a view, their district plans drawn first as the view's worker draws them (the jobs run and kept here). |
| 136 | 3 | `static boolean near(double a, double b, double tol)` | Whether two figures agree to {@code tol}, absolutely under 1 and relatively over it. |
| 141 | 1 | **type** `record Figures(long population, double gdp, double cash, double price, long buildings)` | What the city shows at a month's end: the figures the replay has to give back. |
| 143 | 6 | `static Figures figuresOf(Game g)` |  |
| 151 | 9 | `static String parted(Figures got, Figures want)` | Whether two figures agree, and which differ when they do not (the words for the line). |
| 162 | 10 | `private static boolean sameHistoryFigures(HistorySave expected, HistorySave actual)` | A replay cut may restamp ownership; every recorded figure, axis, fold and trade table must still agree. |
| 174 | 15 | `private static boolean graphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception` | The actual G layer must draw precisely the prefix whose branch the journal can prove. |
| 191 | 88 | `private static void journalBranchProofChecks(Recording original, int forkMonth, HistorySave oldPrefix, HistorySave newMaster, b...` | Reuse the real rewind's unchanged old checkpoint, new branch and abandoned master; play no more months. |
| 280 | 5 | `private static boolean r16Audited(Game city)` |  |
| 287 | 57 | `private static boolean r17NativeMetadata(Path path, GameFiles files, Recording recording, List<SavedTimeline.Context> nativeCit...` | Whole writes may leave only their small native authorities, independently tied to this fixture's actual cities. |
| 345 | 12 | `private static boolean r17NativeWitness(SavedGenerations.Witness witness, List<SavedTimeline.Context> nativeCities, GameFiles f...` |  |
| 358 | 25 | `private static boolean r17NativeSaveMember(Path path, GameFiles files, List<SavedTimeline.Context> nativeCities) throws IOExcep...` |  |
| 385 | 47 | `private static void r16ThirdBranchChecks(GameFiles files, Recording original, HistorySave branchB, byte[] abandonedA, Map<Integ...` | A19 is a native save captured before the real A24 -> A12 -> B15 rewind above. |
| 434 | 74 | `private static void r16ReplacedFirstRecording(GameFiles source, Recording original, int m0) throws Exception` | Two windows replace the first queued month and history; A's following month must still carry its full own origin. |
| 510 | 15 | `private static GameFiles r17RecordingClone(String label, GameFiles source, Recording original) throws Exception` | Copy real native snapshots and recording bytes; each destructive rewind gets its own namespace. |
| 527 | 13 | `private static boolean copyNativeCheckpoint(GameFiles source, int from, GameFiles destination, int to) throws Exception` | Retain actual public native outputs without publishing the live source Session into the fixture's other folder. |
| 542 | 146 | `private static void r17OwnCheckpoint(GameFiles source, Recording original, int m0) throws Exception` | A12 -> B13-18, then A15 -> C16: prove the retained B15 against B's own checkpoint. |
| 690 | 8 | `private static Map<String, String> r18Originals(Path directory) throws Exception` | Only immutable full originals: bounded heads and rolling backups may change during ordinary continuation. |
| 700 | 65 | `private static void r17FirstOriginFailure(GameFiles source, Recording original, int m0) throws Exception` | Origin preservation really fails in the OS; queued successors encounter a repaired target. |
| 767 | 12 | `public static Map<String, String> hashes(Path dir) throws Exception` | Every file under a folder: its path from the folder, its size and its SHA-256 (public since TR2: FollowBench asks it in the window). |
| 781 | 8 | `public static String firstDifference(Map<String, String> before, Map<String, String> after)` | The first difference between two maps of hashes, in words, or null when they are the same. |
| 791 | 9 | `static void clockMonth(Game game)` | Plays one month on the clock's path with the month's printed report silenced: the city prints its reports to the log. |
| 801 | 5 | `static Map<Integer, byte[]> monthBytes(Recording rec) throws IOException` |  |
| 807 | 5 | `public static void main(String[] args) throws Exception` |  |
| 813 | 845 | `private static void runChecks() throws Exception` |  |
| 1664 | 28 | `static void reformChecks(Game city) throws Exception` | A month recorded before a reform replays in its own unit (REV-CUR1 14): the recording's history is rebased by every reform after the month, its save not, so the copy's charts read the history put back in the save's unit. |
| 1694 | 21 | `static Recording landChangeRecording() throws Exception` | Two consecutive recorded months separated by a real land purchase; no other fixture's city is changed (CM2). |
| 1723 | 21 | `static void movedChecks(ReplayMoveProbe.Moved m, double glideSeconds, String ranBy, boolean acrossLevels)` | Section 5d's assertions for one glide, loaded and run in the window (ReplayMoveProbe.check()): it reached Ready with every plan view loaded, held its pins while it waited, ran on the click or the key; no frame of its ... |
| 1746 | 6 | `static boolean closedIgnores(InputLog.Writer closed) throws Exception` | Whether a closed log ignores an event added to it: nothing more is read from its file. |

### 7. TR1's review: a failed log write, an id from a save, a failed first write, a month that autosaves (lines 1753-2102)

| line | len | member | says |
|---:|---:|---|---|
| 1756 | 3 | **type** `interface Body` | A body that may throw: what {@link #printed} runs. |
| 1757 | 1 | `void run() throws Exception` _(in ReplayCheck.Body)_ |  |
| 1761 | 11 | `static String printed(Body body) throws Exception` | What a body prints to the log, as a string (and not to the log). |
| 1774 | 5 | `static GameFiles.Result printedResult(java.util.function.Supplier<GameFiles.Result> write) throws Exception` | What a task's write returns, with what it prints kept out of the log. |
| 1781 | 8 | `static boolean awaitTrue(java.util.function.BooleanSupplier condition, long ms) throws InterruptedException` | Waits up to {@code ms} for a condition, polling; whether it came true. |
| 1790 | 5 | `static int occurrences(String text, String part)` |  |
| 1797 | 148 | `static void reviewChecks(Game a, Game b, GameFiles filesA, GameFiles filesB) throws Exception` | {@code a} and {@code b}: the section 6 cities, both recording. |
| 1951 | 22 | `static boolean tripFirstWrite(Game city) throws Exception` | The city's own first write after a load: a month written, a month past the next one made undeletable (a directory with a file in it), recording switched off and on as a load does; the first month then cannot clear the... |
| 1975 | 3 | `public static byte[] bytesOrNull(Path file) throws IOException` | The bytes of a file, or null where there is none. |
| 1980 | 6 | `static Path trapMonth(Recording rec, int month) throws IOException` | A month made undeletable at {@code month}: a directory with a file in it stands where the month's file goes. |
| 1988 | 10 | `static void removeTraps(Recording rec) throws IOException` | The traps trapMonth made, taken away, so the next fixture's first write is not stopped by an older one. |
| 2006 | 45 | `static String queuedBehindBrokenFirstWrite(Game city, int months, boolean switchOff) throws Exception` | TR2's review, the tasks queued behind a first write that fails. |
| 2059 | 43 | `static String newTimelineAfterBrokenOne(Game city) throws Exception` | TR2's review, a timeline whose first write fails and a new one after it. |

### 8. the timeline (lines 2103-2344)

| line | len | member | says |
|---:|---:|---|---|
| 2106 | 33 | **type** `static final class Tape implements FollowPlayer.Target` | What a Follow target was handed, in order; with a copy it loads each month whole, as Follow does in the window (sections 8 and 9). |
| 2118 | 1 | `Tape(ReplayCity copy)` _(in ReplayCheck.Tape)_ |  |
| 2120 | 5 | `public void loadMonth(int month)` _(in ReplayCheck.Tape)_ |  |
| 2126 | 10 | `public void event(InputLog.Event e, boolean catchingUp)` _(in ReplayCheck.Tape)_ |  |
| 2137 | 1 | `long count(InputLog.Kind kind)` _(in ReplayCheck.Tape)_ |  |
| 2141 | 6 | `static void playOut(FollowPlayer player, Tape tape, double frameMs)` | Plays the timeline out in frames of {@code frameMs}; the tape's clock is the frames' end. |
| 2148 | 3 | `static int[] months(int from, int to)` |  |
| 2152 | 184 | `static void timelineChecks()` |  |
| 2337 | 7 | `static boolean playsNothing(InputTimeline empty)` |  |

### 9. Follow into a headless copy (lines 2345-2446)

| line | len | member | says |
|---:|---:|---|---|
| 2347 | 99 | `static void followChecks(Recording rec, GameFiles files) throws Exception` |  |

### 10. Follow in the window (lines 2447-2594)

| line | len | member | says |
|---:|---:|---|---|
| 2449 | 81 | `static void followRulesChecks()` |  |
| 2535 | 39 | `static void prefsChecks(Recording rec) throws Exception` | 11. |
| 2579 | 15 | `static void followWindowChecks(Recording rec) throws Exception` | Section 10 in the real window, off screen: FollowBench's findings on the Reenactor and on a sitting followed in a copy of {@code rec}, each printed as a line. |

