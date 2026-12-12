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
| SCT1 | The suite cut to its budget (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"; `docs/contract.md`, section 1): 60 summed minutes on the box for every harness together (cost.tsv's summed_s at 3,600; 9,239 today). Read from the runs since 11-10 what each harness caught that no other did; delete those that caught nothing of their own, merge those that play the same city, shorten the longest (KeptCheck 1,123 s, PanelPagesCheck 815, CentralBankCheck 725, UiSteadyCheck 520, MoneyPagesCheck 439 are 31% of it). Known-red lines for a harness that goes, go with it; a known red nobody will mend before launch is deleted or asserts what is true. If 60 minutes cannot be reached without losing a check that caught a real fault, stop at what is safe and report the number | [SCT1](docs/queue/SCT1.md) |
| SAVE1 | Save conversion (Jerus, 2026-12-11, from the desk chat: "yes, at luanch saves must no longer break, that means implementing save conversion"): contract section 1's old-saves rule rewritten (the floor never rises after the launch build; a bump ships its converter), a converter chain n to n+1 at load with the original kept, the launch floor the last free demo's format, a harness of real saves per released format that only grows; must ship before the late-January launch build | [docs/queue/SAVE1.md](docs/queue/SAVE1.md) |
| CAP1 | The demo stops at January 1950 (Jerus, 2026-12-11, from the desk chat: "late january and then cap the demo", 1950 his suggestion): the clock stops at the cap, a closing screen with the city's 50 years and the store link, screens and history still open, new cities allowed; a build switch only the demo build sets; a cap save loads and continues in the paid build; must ship before the late-January launch | [docs/queue/CAP1.md](docs/queue/CAP1.md) |
| FG1 | A first goal (Jerus, 2026-12-11, from the desk chat: "Yes, send it"): "next to pass: <real city region> at N people", one step up the Rankings at a time (2025 figures, WorldMeasures, 62 city regions), shown where a new player sees it; not the founded spot's real growth (no history held); after TOUR1 | [docs/queue/FG1.md](docs/queue/FG1.md) |
| FRZ2 | The sound row (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"; FRZ1's two leftovers with SND1-M): the console can never stall the game, and a click in the menu (cut from FRZ1, Jerus 2026-12-11 23:01): the console half of the log on its own daemon thread with a bounded queue that drops, proved by a console that never returns; "no sounds in menu" and "sounds died after a few clicks" proved or mended on his real paths; and SND1-M, the music: first the two latent faults REV-SND1 found in ui/Sound, then 3 to 5 calm tracks on shuffle; its tracks are his to pick; the rest does not wait for them | [docs/queue/FRZ2.md](docs/queue/FRZ2.md) |
| SPD1 | One speed row (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): AP9 (slot 9 at 50x: private investment, the households' bond faces, the bond clearing; exact), LRS1 (the map's links and runs, faster and exact: AP3, AP4, AP14), MWT3 (a purchase's own ground recount, read from the Earth's file on the screen's thread, warmed or moved) and MKT1 (a page's draw no longer prices the debt market: priced at the month's end, a page only reads); 12-12 from parked: MSC1 (a huge city's map save) and HA1-CLOCK (the autosave month); the land purchase first as SPD1-L, MKT1 last; each part's row and brief in the brief | [SPD1](docs/queue/SPD1.md) |
| SCW1 | What a player sees wrong on a screen (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): UIW1 (words and figures a page prints wrong: FC2-N, TXR1, NZF1, BSK1, FRP1) and MFT1 (the main menu over a city at 1536 x 864 draws the version line over Quit); each part's row and brief in the brief | [SCW1](docs/queue/SCW1.md) |
| MVF1 | The map's visible faults (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): MRL1 (the map's railway: ML1, RH1, PW2-T), MPL1 (the plan's boxes and streets: PW2-B, BMV1, MSNC1) and RIM1 (the map's packed rim: the homes no district's plan holds, packed and drawn at the city's edge); each part's row and brief in the brief | [MVF1](docs/queue/MVF1.md) |
| WD1 | Finishing (half-built, 12-11 cut): The world file's makers: FAOSTAT, USGS and EIA downloaded, their output figures in `tools/world/` where the fallback estimate stands now, and a re-bake after LC3's (WN0-M; Jerus, 2026-10-31: "Take all (Recommended)"); with LC3-L's ★1 (the household consumption deflator at the re-bake) and ★3 (R2 read again at its ensemble), and WN3-D (each seller's base-year unit value from BACI's tonnes), folded in from Pending on 2026-11-16 | [WD1](docs/queue/WD1.md) |
| KAN1 | Finishing (half-built, 12-11 cut): A kept page holds the words in view, not its pixel: the eye's law (CSS scroll anchoring) at the top, the middle and the foot alike, so a row that comes above the window never slides the rows in view (GSS1 kept the pixel law, consistently, and its foot now slides by a row above and becomes a middle place at the first monthly alert, REV-GSS1 1). Restate together, by reality: KeptCheck.scrollLost and its pixel law, MA2's bottom intent, FrameCheck 13's foot lines, and GSS1's cases 1 and 4; a log or console sticks to its bottom (REV-GSS1 2). Marks skip a text repeated within the band (Kept.grownUnder and FrameBench's rule, REV-GSS1 3). No tolerance loosened; hard KeptTiming | [GSS1 notes](docs/queue/GSS1-notes.md) (star 2, star 7, "What a player sees"), REV-GSS1 |
| WRS2 | A seller's rows under the market meet, so a city's rows follow its sellers, not its months. After WRS1 a seller's rows over the market are cut to it, but rows under the market neither sell nor meet: each month's intake enters at the market's point and the older rows walk down 1% a month in step, so a rising quote leaves each month's row apart for good. KeptCheck's city on the laptop swings from month 1,700 on both trees, between about 30,000 and 146,000 rows on the batch to 7,382 and past 316,000 on main by 4,731 (the batch 137,233 at 3,233, 60,933 estates' and 74,346 defaults', none over the market; main 100,600 at 1,734, over it, and 316,839 at 4,731, 48,808 over it), and the batch's month at about 7,000 people went from 172 ms CPU at 1,646 rows to 373 at 137,233. Trace the shape row by row first. It passes the filter: Jerus asked for a month that costs in proportion (12-09) | docs/queue/WRS1-notes.md section 3 (5), "Past 1,229" |
| PTW1 | A terminal of a kind already standing is ordered on what no berth takes, not on the kind's whole trade. `Ports.payingTerminal()` (Ports.java:330) chooses the largest terminal whose break-even the kind's whole sea trade reaches, the berths standing included, so once Bulk Terminals stand, any uncovered tonnes that pay back a Bulk Berth order another Bulk Terminal (REV-WRS1 r4). LongPlaytest's own run on the laptop (12-11, probe `target/wrs1/term/`) ordered 6 so on main, at 4% to 57% of the terminal's month uncovered (month 1,517 to 2,145, with 2 to 16 of them standing), and 3 on WRS1's tree. Those cities' trade grew into them within a year (the kind's berths 90% to 100% busy a year on), but the order is under the terminal's own break-even, and the advice's card and the auto-builder choose by the same function. It passes the filter: a player sees the advice and the auto-builder buy a terminal the cargo no berth takes does not pay back, which a city whose trade stalls leaves idle. SL1's first terminal (none of its name standing) is the rule and stays; PortCheck's SL1 section (:621-654) holds it | docs/queue/WRS1-notes.md section 4, "PTW1" |
| SCH1 | The founding school seats equal at every level, 200 each from 1900, 300 each from a modern start (Jerus, 2026-12-12, desk chat: "Increase the starting elementary, middle, high school base numbers aka what the city can support before you build the firsr school"; "Why so few fuking high school seats shouldnt they be equal?"); moves the city; alone (12-12, asked "both together, or just the seats?": "Just seats"; ERA1 stays parked) | [SCH1](docs/queue/SCH1.md) |

## Pending

Not done, and waiting on Jerus: what he must settle before the launch.

| item | what is left | why it waits | brief |
|---|---|---|---|
| CR1-J-A | a player EULA carrying Microsoft's Distributable Code conditions, and the name on the copyright line (0.9.144) | Microsoft's terms (VS 2022 4.b.ii, the Windows SDK's ii) ask that end users agree to terms protecting its DLLs at least as much as its own and that the publisher indemnify Microsoft; the terms ship in the image and on Credits, but neither store shows them as an agreement. Recommended: Steam's custom EULA field and the itch.io page, incorporating the files in legal\ by reference, Jerus treated as a licensee (he holds the VS and SDK licences) rather than redistributing Adoptium's and Gluon's copies under 4.a.iv, the conditions being the same. The line reads "Copyright (c) 2026 Jerus" (Credits.COPYRIGHT): his legal name or the publisher instead is his call | docs/queue/CR1-J-notes.md |
| CR1-J-S | Steam and itch.io onto a CR1-J build (0.9.144) | steam-build's app_build_5571850.vdf and Upload to Steam.bat point at content-0.9.1 (Oracle's NFTC runtime, no source\), and the live itch.io 0.9.1 download is the same build. Steps: copy a CR1-J build to steam-build\content-<version>\CityBuilderSim; run Packaging verify on that copy with Temurin's java before upload; point the vdf's ContentRoot and Desc at it, mend the bat's header and upload; replace the itch.io download with the same zip. Never upload content-0.9.1 again | docs/queue/CR1-J-notes.md |
