# The queue

The batches waiting to be done, in order, and nothing else: one line each and
a link to its brief. Jerus, 2026-10-11: "a proper md file with just the
batches queued, just indexed and as soon as a batch is done its gone from
that md fully ... just minimal info, just with links or something, not actual
stuff".

- **12 rows until the late-January 2027 launch** (Jerus, 2026-12-11 23:07:
  "if i were to let claude run for 2 years, in 2 years the queue would be 500,
  with more and more endless work heading no where"; 23:11: "Yes, cut it").
  The order is this table's; the top row is next. The three half-built
  batches under the 12 finish what is built now, not its next round, and are
  not replaced.
- **No batch adds rows** (`docs/contract.md`, section 1). A row comes in only
  when Jerus asks or a player hits it, and takes a place among the 12; if none
  is free, he is asked which leaves.
- **Everything else is parked** in `docs/queue/parked-2026-12-11.md`. Nobody
  works on it, studies it or re-sorts it. A row comes out when Jerus names it,
  and then takes a place among the 12. One way more (Jerus, 23:14: "if lane is
  free cause queue is empty or could do something, then it tells me and starts
  one more item from the parked. and so on"): a lane with none of the 12 to
  start takes one parked item at a time, and he is told, not asked; the
  parked file's head says which item.
- **Done: delete the row**, in the merge that ships it. What shipped is the
  changelog's to say; this file keeps no history. Since BP1 `ship.sh` deletes
  the row in the merge; a batch branch leaves this file alone.
- **A blocked batch moves to Pending at once**, pushed the same turn, so the
  next row in its lane can start (2026-10-24); the orchestrator returns it to
  Queued when its block clears, saying so in the queue commit (BP1-C ★2).
  What a batch leaves undone is no new row (`docs/contract.md`, section 1).
- **Pending holds what Jerus must settle before the launch.** A row leaves
  when he reviews it. The orchestrator settles a row that waits only on calls
  with a recommendation, taking that way and saying which and why in the notes
  (Jerus, 2026-10-23: "dont most end up being rec?").
- **No detail here.** The brief holds it - a study in `docs/studies/`, a note
  in `docs/queue/`, or a file in the project, named.

## Queued

| batch | what | brief |
|---|---|---|
| FRZ1 | The old monthly text report prints only when Settings' "Monthly reports" is on (Jerus, 2026-12-11, from the desk chat, after 0.9.317 froze twice from NetBeans on a blocked console: "barely can play a few months before its gets stuck", "why is that even therer?"; narrowed 23:01: "check original 26 files, back in sept 1 ... should take less than 10 minutes and require no suite"): printStartOfMonth, printEndOfTurn, BuildingManager's and BuildingsStacks' construction lines; PlaytestFixCheck turns the reports on. Ships on his word with the named checks only. | [docs/queue/FRZ1.md](docs/queue/FRZ1.md) |
| PKR1 | A batch that leaves the simulation alone (sound, screens, text, packaging) runs its pick, the maps, Stale and its scripts' self-tests at its dry run and gate, not the whole suite (Jerus, 2026-12-11 22:10, from the desk chat, "Yes, send it"); no nightly whole run (dropped 23:37), and the whole suite passed on a build before any Steam or itch upload; AllChecks name-only diffs and pom.xml dependency-only diffs pick. Step 0 first: every NEW red since 11-20 in such a batch, and whether its pick held it. | [docs/queue/PKR1.md](docs/queue/PKR1.md) |
| TOUR1 | The first hour (Jerus, 2026-12-10 and 12-11, from the desk chat: the tour, "just a screen tutorial like when starting city player can click tuorial or not"; widened 12-11, "Yes, send it": first the 80's medians at 30 minutes (is the first half hour a decline?), a one-click quick start, the opening policies' defaults in one click on a first city, an advice box that always names a next step from one source of wording with the tour, plainer first-hour labels): Tutorial or Skip when a city is founded; five stops in his order (where to build; auto construction and investors; issuing debt; policies briefly; the rail one entry at a time, "this is where X and Y"); the clock paused, Skip one click, reopenable from the menu; stops a list of stable ids a harness walks; never blocks a harness or bench; after LN1 (edits its "no tutorial yet" line) | [docs/queue/TOUR1.md](docs/queue/TOUR1.md) |
| WRS1 | A lot's sale takes whole rows, oldest first, as a listing service sells whole listings, every price kept to the bit, with its own 80. Today a sale takes a share of every row (`HomeMarket`'s pro rata), so a row never empties and a long-played city's rows outgrow its homes: KeptCheck's city at month 1,224 holds 143,312 rows for 864 homes, its month 491 ms on the laptop; a bound that moved prices made it 223 ms, one that kept them 702 (SSP1's measure). It passes the filter: Jerus asked for a month that costs in proportion (12-09); 12-11: "Move wrs1 closer, thats important" (moved up to after LN1) | docs/queue/SSP1-notes.md Step 3 |
| SCT1 | The suite cut to its budget (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"; `docs/contract.md`, section 1): 60 summed minutes on the box for every harness together (cost.tsv's summed_s at 3,600; 9,239 today). Read from the runs since 11-10 what each harness caught that no other did; delete those that caught nothing of their own, merge those that play the same city, shorten the longest (KeptCheck 1,123 s, PanelPagesCheck 815, CentralBankCheck 725, UiSteadyCheck 520, MoneyPagesCheck 439 are 31% of it). Known-red lines for a harness that goes, go with it; a known red nobody will mend before launch is deleted or asserts what is true. If 60 minutes cannot be reached without losing a check that caught a real fault, stop at what is safe and report the number | [SCT1](docs/queue/SCT1.md) |
| SAVE1 | Save conversion (Jerus, 2026-12-11, from the desk chat: "yes, at luanch saves must no longer break, that means implementing save conversion"): contract section 1's old-saves rule rewritten (the floor never rises after the launch build; a bump ships its converter), a converter chain n to n+1 at load with the original kept, the launch floor the last free demo's format, a harness of real saves per released format that only grows; must ship before the late-January launch build | [docs/queue/SAVE1.md](docs/queue/SAVE1.md) |
| CAP1 | The demo stops at January 1950 (Jerus, 2026-12-11, from the desk chat: "late january and then cap the demo", 1950 his suggestion): the clock stops at the cap, a closing screen with the city's 50 years and the store link, screens and history still open, new cities allowed; a build switch only the demo build sets; a cap save loads and continues in the paid build; must ship before the late-January launch | [docs/queue/CAP1.md](docs/queue/CAP1.md) |
| FG1 | A first goal (Jerus, 2026-12-11, from the desk chat: "Yes, send it"): "next to pass: <real city region> at N people", one step up the Rankings at a time (2025 figures, WorldMeasures, 62 city regions), shown where a new player sees it; not the founded spot's real growth (no history held); after TOUR1 | [docs/queue/FG1.md](docs/queue/FG1.md) |
| FRZ2 | The sound row (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"; FRZ1's two leftovers with SND1-M): the console can never stall the game, and a click in the menu (cut from FRZ1, Jerus 2026-12-11 23:01): the console half of the log on its own daemon thread with a bounded queue that drops, proved by a console that never returns; "no sounds in menu" and "sounds died after a few clicks" proved or mended on his real paths; and SND1-M, the music: first the two latent faults REV-SND1 found in ui/Sound, then 3 to 5 calm tracks on shuffle; its tracks are his to pick; the rest does not wait for them | [docs/queue/FRZ2.md](docs/queue/FRZ2.md) |
| SPD1 | One speed row (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): AP9 (slot 9 at 50x: private investment, the households' bond faces, the bond clearing; exact), LRS1 (the map's links and runs, faster and exact: AP3, AP4, AP14), MWT3 (a purchase's own ground recount, read from the Earth's file on the screen's thread, warmed or moved) and MKT1 (a page's draw no longer prices the debt market: priced at the month's end, a page only reads); each part's row and brief in the brief | [SPD1](docs/queue/SPD1.md) |
| SCW1 | What a player sees wrong on a screen (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): UIW1 (words and figures a page prints wrong: FC2-N, TXR1, NZF1, BSK1, FRP1) and MFT1 (the main menu over a city at 1536 x 864 draws the version line over Quit); each part's row and brief in the brief | [SCW1](docs/queue/SCW1.md) |
| MVF1 | The map's visible faults (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): MRL1 (the map's railway: ML1, RH1, PW2-T), MPL1 (the plan's boxes and streets: PW2-B, BMV1, MSNC1) and RIM1 (the map's packed rim: the homes no district's plan holds, packed and drawn at the city's edge); each part's row and brief in the brief | [MVF1](docs/queue/MVF1.md) |
| WD1 | Finishing (half-built, 12-11 cut): The world file's makers: FAOSTAT, USGS and EIA downloaded, their output figures in `tools/world/` where the fallback estimate stands now, and a re-bake after LC3's (WN0-M; Jerus, 2026-10-31: "Take all (Recommended)"); with LC3-L's ★1 (the household consumption deflator at the re-bake) and ★3 (R2 read again at its ensemble), and WN3-D (each seller's base-year unit value from BACI's tonnes), folded in from Pending on 2026-11-16 | [WD1](docs/queue/WD1.md) |
| KAN1 | Finishing (half-built, 12-11 cut): A kept page holds the words in view, not its pixel: the eye's law (CSS scroll anchoring) at the top, the middle and the foot alike, so a row that comes above the window never slides the rows in view (GSS1 kept the pixel law, consistently, and its foot now slides by a row above and becomes a middle place at the first monthly alert, REV-GSS1 1). Restate together, by reality: KeptCheck.scrollLost and its pixel law, MA2's bottom intent, FrameCheck 13's foot lines, and GSS1's cases 1 and 4; a log or console sticks to its bottom (REV-GSS1 2). Marks skip a text repeated within the band (Kept.grownUnder and FrameBench's rule, REV-GSS1 3). No tolerance loosened; hard KeptTiming | [GSS1 notes](docs/queue/GSS1-notes.md) (star 2, star 7, "What a player sees"), REV-GSS1 |
| YS1 | Finishing (half-built, 12-11 cut): The cost check stops an unchanged batch at random: LN1's month read +14.3% then +4.0% on one tree (the box's yardstick 5.60 against 7.10 ms, a spread twice the 5% margin), and `## cost` cannot say "rise 0"; measure the spread, steady the yardstick or set the margin from it, allow a verified untouched-model statement (a check is red without it: tools/cost.sh stops gates) | [docs/queue/YS1.md](docs/queue/YS1.md) |

## Pending

Not done, and waiting on Jerus: what he must settle before the launch.

| item | what is left | why it waits | brief |
|---|---|---|---|
| CR1-J-A | a player EULA carrying Microsoft's Distributable Code conditions, and the name on the copyright line (0.9.144) | Microsoft's terms (VS 2022 4.b.ii, the Windows SDK's ii) ask that end users agree to terms protecting its DLLs at least as much as its own and that the publisher indemnify Microsoft; the terms ship in the image and on Credits, but neither store shows them as an agreement. Recommended: Steam's custom EULA field and the itch.io page, incorporating the files in legal\ by reference, Jerus treated as a licensee (he holds the VS and SDK licences) rather than redistributing Adoptium's and Gluon's copies under 4.a.iv, the conditions being the same. The line reads "Copyright (c) 2026 Jerus" (Credits.COPYRIGHT): his legal name or the publisher instead is his call | docs/queue/CR1-J-notes.md |
| CR1-J-S | Steam and itch.io onto a CR1-J build (0.9.144) | steam-build's app_build_5571850.vdf and Upload to Steam.bat point at content-0.9.1 (Oracle's NFTC runtime, no source\), and the live itch.io 0.9.1 download is the same build. Steps: copy a CR1-J build to steam-build\content-<version>\CityBuilderSim; run Packaging verify on that copy with Temurin's java before upload; point the vdf's ContentRoot and Desc at it, mend the bat's header and upload; replace the itch.io download with the same zip. Never upload content-0.9.1 again | docs/queue/CR1-J-notes.md |
