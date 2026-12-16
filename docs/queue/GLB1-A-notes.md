# GLB1-A — A globe for the main screen

## Before building (main 4ac5de891, TOUR2)

In a scratch FirstHourBench at 1920 × 1080 with no slots the first row was
Start with the tutorial. I founded Ashbourne at 44.65 N 63.6 W and saved the
autosave, then Vila Clara at 41.15 N 8.61 W in scratch slot 10. Month 1,
0 people, format 68. The JSON had earthLat. SaveHeader had zero Earth fields.
Neither name was a pin. Continue loaded Ashbourne. Esc's last three rows
were Record this city: off, Replay a recording and Quit. There was no Resume
or Main menu. The clean --fast compiled, 0 firm Stale findings.

### Turning the globe

FoundingScreen.Globe.redraw uses GlobePicture.view, at this distance
GlobePicture.frame. I timed that CPU draw on the laptop with earth-2,
4 arcminute texture, GlobeFrame.mostKmPx(), 30° N, 2° longitude each frame,
20 warmups then 60 frames per size. These are ms/frame, median / p90, before
the FX upload. The four-worker run on the same machine approximates a smaller
CPU, not a measurement on a second machine.

| pixels | 20 workers | 4 workers |
| --- | --- | --- |
| 560 × 270 | 1.96 / 2.34 | 7.02 / 11.34 |
| 1920 × 1080 | 21.29 / 27.05 | 44.37 / 55.67 |
| 960 × 540 | 6.09 / 6.83 | 19.39 / 26.51 |
| 640 × 360 | 9.55 / 17.77 | 4.82 / 5.47 |
| 480 × 270 | 5.23 / 11.54 | 3.57 / 4.95 |

★ Draw fewer pixels while turning. Even before lighting and upload a full
frame at 1080p can take longer than 1/30 s. Keep the pins at display resolution.

## The two menus

★ MenuGlobe uses the founding globe's Earth data, projection, rotation and
wheel zoom. It lights the globe on a worker. At most one frame is being
painted per view, then it takes the latest camera. Motion gets 640 × 360
pixels' worth at the window's aspect ratio. After 145 ms still it sharpens
up to four million pixels. The buttons land on the projection just drawn.
A hidden hemisphere has no buttons. Drag to bring a city round.

★ On a cold start Continue still loads the autosave. A first visit still
starts with the tutorial. New city and the tutorial use TOUR2's existing
founding paths, including the tutorial's chosen spot and skipped policies.
The start screen's Tutorial follows Load a city. The footer has the version,
Credits, Recordings when there is one and Send feedback. The launch note
stays. FoundingScreen and OpeningPolicies belong to B.

★ Keep the live city behind Main menu. Leaving the pause box that way calls
Game.saveForQuit and waits just as Quit does. Even a failed write leaves
Continue able to resume. Esc over a city takes its picture for the dimmed
background. Resume and Esc go back to the page where the city paused.
Quit to desktop opens showQuitDialog unchanged. ReplayMode draws the film
button, its two tooltips and the size beside the red stop square. There is
no recorder control on the playing surface.

## Pins and pictures in round 1 (superseded by the review fixes below)

★ Keep all of A outside SAVE1's files. The header still decides readability.
SavedPlaces reads extra fields by name on a worker from the matching slot
and date. Earth requires the world kind, Earth data and both coordinates.
Save order is newest first. A city ID, where present, distinguishes cities.
Before IDs, use the name, founding cash, seed and site. Two separate older
foundings identical on all those fields can share a pin. Every save remains
selectable. A missing seed keeps its own slot. A generated city stays in
Load a city. No change to Game, DataSave, SaveHeader, GameFiles, SaveWriter
or the save format.

★ Play takes the latest slot, with a vertical list for older saves. Picking
a pin flies towards the site. A matching picture fades in. Without one the
globe stays in view. No city or map is loaded for a preview.

★ NightMap takes the city's existing district pictures or the far map's
shares for as yet undrawn neighbourhoods. It keeps the holdings and up to
25 districts round the site. A worker reads terrain, frames a busy cluster
on one shore even in a small settlement and draws the lights. These are
illustrative windows. The colours follow land use. A 1440 × 810 PNG with
a short identity header goes beside the JSON as .json.night by atomic
rename. A missing, unreadable, oversized or stale photo is disposable.

★ The map is copied on the screen thread. Nothing in the save writer or
Game.toggleNextMonth asks for a picture. A clock save hands off on the next
FX turn or between two months in the same frame. A reset inside the 30 s
floor can have no write. The picture worker waits at most eight seconds for
a matching file notification, checking the date interval, month, site, seed,
name and map stamp before drawing. A late file can miss a preview. A manual
save captures before submission and queues only on success, even if the
player changes cities before it finishes. Quit and window close keep a
bounded shutdown wait for the last image and use an in-memory PNG stream.
A city without a map yet has the globe fallback.

The first draft read the live city on the numbered save's return and could
miss an autosave that landed late or lose its month on a fast frame. The
save-path review led to the earlier manual snapshot, the file notification,
the time and stamp checks, the between-month handoff and the shutdown test.
The first village framing centred on open water. Measuring density within
the actual crop brought the small settlement into view.

## Round 1 checks on 67478b546 with main 5e9310975

- The first laptop run of FirstHourCheck and LaunchNoteCheck passed. Stale
  found CLAUDE.md's old count of 129 interface files. Corrected to 133.
  Final --fast compiled, regenerated the maps and had zero firm findings.
- On gatebox, 8/8 named passed, 267 s. EarthFoundingCheck, FoundingSchoolsCheck,
  FoundingYardCheck, OpeningPoliciesCheck and GlobeCheck covered founding,
  starting policies and the globe. ReplayCheck and SaveSlotCheck covered
  replay and slots. FirstHourCheck covered the tutorial, the pin, the photo,
  older saves, Back, generated and unreadable saves, the pause rows and film
  toggle. Three Monocle checks ran. SaveSlotCheck's five measured autosaving
  months had a 44.7 ms median against 25 ms, ordinary months 40.1 ms. Each
  due month wrote once. This advisory time measures Game.toggleNextMonth
  alone. No UI or photo code runs inside it.
- The final --pick passed 14/14 in 291 s on gatebox. Its 12 names were
  BondPremiumCheck, BuildMenuCheck, ClockCheck, DemoCapCheck, FirstHourCheck,
  LandCheck, LaunchNoteCheck, MapCheck, MapHooksCheck, NewGameCheck,
  TimingCheck and ZoningViewCheck. Substring selection also ran BridgeMapCheck
  and KeptTimingCheck. All six display harnesses started. Soft timing mode
  skips KeptTimingCheck's timed sections and MapCheck's rendering. MapHooksCheck
  lacked a standing city-owned nonbridge type with zero demolishable units for
  one card case. MapCheck at ten billion had two advisory times, sidecar read
  1,030 ms against 500 and reconcile 5.24 ms CPU against 5. The 29,601-district
  sidecar round-tripped byte for byte. Both timings are in unchanged CityMap.
- The old checks asked for the version to the left and the replay rows in
  the column. LaunchNoteBench now checks the whole version below it.
  LaunchNoteCheck includes 960 × 540. FirstHourCheck checks the new order
  and recording control down to 1280 × 720, with a separate scratch run
  at 960 × 540. Reused its cold window and scratch saves. Synchronous menu
  opens drop the extra 50 ms arrival wait each time and keep all three
  layout pulses. No new harness, no change to a save or conservation law.
- Scratch game, Windows JavaFX software rendering. Ashbourne
  loaded via Play without a photo. After Main menu, its pin showed the
  picture and Play reopened month 85, 655 people. No edge faults at
  1920 × 1080 or 960 × 540. Both sizes of main, esc, night and closer (the
  tighter village view) went to desk-chat under target/GLB1-A-pictures,
  outside git.
- Danzik on a generated world opened through Continue with zero pins.
  The real CRL2 format-67 fixture stayed unreadable at the format-68 floor.
  An Earth format-68 scratch save labelled 0.9.337 (version field changed
  for this probe) with a corrupt picture still opened Pictou via Play.
- Scratch Danzik on Earth, 120 map handoffs, median 37 µs, p90 71 µs on
  the founding map. Slot 10 at month 1 and the skip's autosave at month 13
  had matching images of 29,873 and 77,933 bytes. The temporary directory
  cleanup removed the first exit fixture during shutdown. Repeated in a
  persistent scratch directory under target. A fresh JVM's first picture
  on Game.toggleQuit matched the exit save's savedAt 1797302363857.
- The pick says the simulation is untouched. No playtest change, ensemble,
  format bump or dry run. No decision waits on Jerus. Stranger review
  requested on the UI, threading and saves including the optional picture.

## REV-GLB1-A, first corrections

- 6 and 7 reproduced on ce0533e18928. ReplayCheck's existing preferences
  window has a live city when it enters the recording. Open People, press P
  and fire Back to the replay, then call the bar's Leave handler. Both new
  assertions failed. The first lost the panel. The second put the replay
  under the real city's pause box. The menu now remembers the outgoing page
  before replay takes the key. Leave restores the real resume target and
  goes directly to the globe. The same ReplayCheck passed on the laptop
  with the two corrections and a separate assertion that P offered Back.
  No extra recording, city, stage or timed wait.
- 8. Each older save's tooltip uses the header already on its slot, via the
  same slotSummary overload as SAVE1. This removes up to ten JSON parses
  from opening a pin.
- 4. NightMap now queries the ownership quadtree only for the districts it
  draws. It keeps full squares or the flags of mixed tiles, never the
  purchase log. In a month-13 scratch city on Earth, 200 captures had a
  median of 51.1 µs and p90 of 113.4 µs with 57 fills. Adding 16,384
  single-plot fills far outside the picture gave 27.0 and 43.2 µs and
  identical pixels (array hash 1524232264). The second run was warm. The
  bound comes from 25 districts of at most 8 × 8 tiles each.

## REV-GLB1-A after SAVE1, delta 2

Merged e9fe194d1 including SAVE1 (44ba2cf90). Kept its load, conversion,
backup and save paths. Findings 4, 6, 7 and 8 are above. No change to the
look of the three views since the pictures sent to desk-chat.

★ 1. Remove the directory watcher and all guesses based on when the clock
counter resets. Only Game.prepareSave with a real writer job and a picture
listener can take a view. SaveSlotCheck 7c.7 counted zero captures and zero
releases on five skipped autosaves. One second beyond the 30 s floor there
was one write, one capture and one release, all with the same pair token.
No picture work opens a city's JSON in response to a file event.

★ 2. Use the job's existing savePairToken for the frozen view and the
picture header. No new saved field. Only capture from the map that supplied
the job's map bytes. No map or no Earth site means no picture. The writer
releases the view after a successful write outside the locks. Paint and PNG
encoding stay on the picture worker. A newer capture replaces the older
callback even before the writer returns.

★ 3. Stage the image in a unique temporary file beside the save. Under
SAVE1's slot lock, read through the token, refuse a mismatch or missing
city and rename atomically. A successful replacement retires the previous
picture under that lock. A pin opening a picture checks the embedded token
against the header and checks the current JSON again on a worker.
FirstHourCheck used Main menu's save, displayed its picture, delayed the
old picture past a same-month overwrite and then tested deletion. Neither
late publication landed. The old pin's token failed the fresh check.

★ 5. The open city owns a cancellable queue. Dismiss the queue on leaving,
window close and quit. Detach the listener, cancel waiting and running
work and refuse late callbacks. A final save has its own single-use worker
so leaving can still produce a picture of that save. Shut it down after
the write and allow at most eight seconds at exit. A separate Windows
scratch probe delayed two same-month slot 10 callbacks. Only the newest
produced a picture. A blocked queue shut down on close and rejected the
late callback. The final autosave worker terminated with its own stamp in
the PNG wrapper. No queue or shutdown hook watches the directory.

8 also uses SAVE1's header pass for the coordinates, city ID and token.
A generated city still has no site. No picture requires loading the city.

### Checks on 285739002

- SaveCompatibilityCheck R19 first reported 14 unclassified optional read
  edges. Marked the two optional picture operations as entries, routed their
  reads through OptionalReads and kept the writer's required operations in
  Job.write. No guard change. SaveCompatibilityCheck and SaveSlotCheck then
  passed together on the box.
- Final --fast compiled and regenerated the maps. Stale had 0 firm and 265
  soft findings. The named run used the twelve original pick names above,
  the four founding and policy checks, GlobeCheck, ReplayCheck, SaveSlotCheck,
  SaveFileCheck, ReadPathCheck and SaveCompatibilityCheck. Including the two
  substring matches, 22 of 24 passed on Windows after WRD1-A took the box.
  This includes FirstHourCheck with TOUR2 and the new picture assertions.
  The 14 advisory times were 12 in MapCheck and one each in SaveSlotCheck
  and ReplayCheck.
- ReplayCheck's existing Follow move took 2,150 ms to reach a 1,500 ms
  grace period on the loaded laptop. On the box it took 257 ms. P, Back
  with People still open and Leave to the globe all passed.
- Windows only, SaveSlotCheck 7d heldOpen failed before the first refused
  swap. It writes literal old and new as a history. SAVE1's GameFiles.swapIn
  now calls SavedHistory.checkReplacement before trying the move. It
  refused malformed JSON at line 1 column 1, so there were zero retries and
  no .bak. The fixture and this code are unchanged from main. Reported to
  the orchestrator for separate handling. No change to history protection,
  the swap test or its assertions. On the box SaveSlotCheck and ReplayCheck
  passed together in 159 s. Linux skips the Windows-only held-open case.
- The pick now says ALL 326 because the save hook touches Game.java.
  No --pick, dry run or ensemble at mends. No changes to month rules,
  founding, save format or load floor. No decision waits on Jerus.

## REV-GLB1-A round 2, timed save lock (delta 3)

The sole remaining finding concerned 1 and 3. FirstHourCheck now holds
autosave.write.lock during the token read and the publication of a real
picture from its scratch city. Both checks failed on c4b6719dc with
"Autosave is busy". The overlap trips immediately in the same JVM. A writer
behind another thread could wait up to 1,000 ms and then fail.

★ 3d58da9d4 removes both uses of the writer's lock from previews. Only
picture publishers take the picture mutex and .night.lock. The save never
takes either. A publisher checks the current pair token before the atomic
move and again afterwards, removing the picture if a replacement or deletion
won the race. A pin still checks the embedded token and the actual city.
The writer retires the old picture after releasing its locks and before
releasing the new job's callback. Its timeout, retries and save checks stay
unchanged.

★ On Windows a scratch atomic replacement failed with the live name open
for reading. With the reader holding a temporary hard link the move succeeded,
the reader still saw the first content and the live name held the second.
Read the token through that link and verify it still names the current
city. Remove the link in finally. If hard links are unavailable the globe
is the fallback. On Unix compare the file key before and after reading,
using the link if the filesystem supplies no key.

Read SVS1's GameFiles and SaveWriter changes at 3aba0f53f. Its ordered
queue keeps each callback. Neither ordering nor a folder claim is needed
for these token checks. SVS1 remains separate pending ship.

- --fast compiled, regenerated the maps and found 0 firm Stale findings.
  On the box FirstHourCheck, SaveCompatibilityCheck, SaveSlotCheck,
  SaveFileCheck and ReadPathCheck passed together in 231 s. Both new
  assertions passed along with same-month replacement and deletion.
  Windows-only SaveSlotCheck 7d belongs to SVS1.
- Windows scratch, actual saveForQuit then saveForClose. Kept the Main
  menu publication stalled for two seconds and the token reader open on
  its link through close. The close replaced slot 0 with no extra swap
  retries while publication was still stalled. Only its token matched.
  On release its picture landed and no temporary file remained. The
  separate delayed callback, cancellation and shutdown probe passed again.
- No visible changes. The pick remains ALL. No dry run at mends.

## Round 3 SHIP and merge check

REV-GLB1-A approved 7679d0217. Merged 6457ced93 through SIGN1 as
3f00ad84a. WRD1-A's changes to Game and FirstHourCheck merged cleanly.
Regenerated the four conflicting generated files. --fast compiled and
Stale had 0 firm findings. FirstHourCheck passed on the box, including
the tutorial and both picture checks while the slot lock was held.

Retook all eight pictures from the merged JavaFX game on Windows with
scratch saves only. The main screen showed Ashbourne and Vila Clara. Play
opened Ashbourne at month 85. Esc offered Quit to desktop last, and Main
menu produced the picture shown on Ashbourne's pin. Both 1920 × 1080 and
960 × 540 of main, founding, Esc and night went to desk-chat under
target/GLB1-A-pictures/3f00ad84a, outside git. The layout probe reported
no faults. The unchanged founding screen at 960 visibly crops the right
of the map and scrolls vertically. Reported with the pictures for GLB1-B.

The final pick is ALL 326. The orchestrator takes the full dry run after
the ready handoff. No builder dry run or ensemble.

## First whole-suite dry and fixes, 2026-12-16

The orchestrator's dry of 30d7bf8e860b5e2b201496c3afb75df5336eca5b on
6457ced936df9817368883dee718eb11a89e56e2 stopped at the suite, 2,317 s,
exit 4. The stopped run is /home/jerus/cbs/runs/cbs-gate-GLB1-A-vjT9RLwH
on the box, with the two harness logs in
`%TEMP%\cbs-gate-GLB1-A-vjT9RLwH\checks` on the laptop. No reuse requested.

- MoneyReformCheck 15 found one missing signature and one missing caller.
  ★ Pin Game.setSavePicture(Game.SavePicture) for ui/UserInterface alone
  and add that caller beside HistoryInstallFailure on Game.saveForQuit().
  Both belong to the city's life group. One attaches or clears the save
  listener. The other saves the city on leaving for the globe. Neither
  accepts a sum or places an order. The same gate now reports zero unlisted
  signatures and zero callers outside their lists.
- MapWaitCheck 7 opened the ground in the same JavaFX turn that attached
  the title screen. That transient menu had already asked GlobePicture
  to make the installed Earth's texture. Its workers were counted even
  though the map had requested no picture of the fixture Earth.
  ★ Defer the menu's start one FX turn, check it is still attached before
  starting the reader and again before asking for the shared texture.
  Keep the first Earth identity lookup on the worker. No frame starts
  before the menu data arrives. The unchanged check now finds no picture
  or worker on opening, still none at 0.055 km per pixel and the request
  at 0.210, before handover at 0.48. The Monocle framebuffer exceptions
  also seen on main and the log's other diagnostic lines needed no waiver.
- On a11b8bc85, --fast compiled and regenerated the maps, Stale 0 firm
  and 265 soft. MoneyReformCheck, MapWaitCheck and FirstHourCheck passed
  together on the box in 220 s. The visible menu still showed the Earth
  pin and its night picture. No known-reds changes. The orchestrator
  reruns the whole suite.

## For the manual

Drag to turn Earth. Use the wheel to zoom. Pick a city's pin for Play or
an older save. Load a city also lists cities on generated worlds. Esc pauses
over your city. The film button starts recording. Press the red square to
stop. Open Recordings at the foot of the main screen. Main menu keeps your
city. Quit to desktop asks before closing.
