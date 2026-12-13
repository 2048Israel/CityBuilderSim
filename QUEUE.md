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
| SAVE1 | Save conversion (Jerus, 2026-12-11, from the desk chat: "yes, at luanch saves must no longer break, that means implementing save conversion"): contract section 1's old-saves rule rewritten (the floor never rises after the launch build; a bump ships its converter), a converter chain n to n+1 at load with the original kept, the launch floor the last free demo's format, a harness of real saves per released format that only grows; must ship before the late-January launch build | [docs/queue/SAVE1.md](docs/queue/SAVE1.md) |
| TXS1 | The taxes, one place to manage each (Jerus, 2026-12-13, desk chat, with five screenshots: "notice how hard and unintuitive it is to manage a specific tax", "the side one screen is perfect, but getting to the side screen is purely by accident basically", "and look at that"): TXS1-T first and alone, the staged tray that widens the narrow panel (Pieces.stagedTray 592 px in a 560 panel, on Taxes, Zoning, Promises > Schools and Research); then a YOUR TAXES card with a row and a "By sector >" button for each tax, and the side screen's own city rate on top with a sector's rate shown as a rate; display only | [TXS1](docs/queue/TXS1.md) |
| TOUR2 | The tutorial in eight cards (Jerus, 2026-12-13, desk chat, shown the picture, "Yes do it": "tutorial refernces policy twice ... when mentioning auto construction say that recommend turning it on ... the tutorial is worded in a way that makes the player not want to read it, fix it, perhaps adding icons reducing repitition so much or being more creative"): 8 cards for the 18 stops, the 13 rail stops as one, automatic building's card carrying the real switch marked RECOMMENDED (off by default still); display only | [TOUR2](docs/queue/TOUR2.md) |
| HHS1 | A household's books in a side screen (Jerus, 2026-12-13, desk chat, of People > Household money, shown the picture, "Yes do it": "what if that is a sidebar instead? ... a big sidebar such that all the info is in one frame without having to scroll"): the cell's books docked beside the panel, all in one frame at 1536 x 958, every line kept, the basket's words true to their source; display only | [HHS1](docs/queue/HHS1.md) |
| SVS1 | Save safety before the launch (Jerus, 2026-12-12 18:2x, desk chat: "And yes move them from parked to list"): DS-SAVE findings 2, 3, 5, 6, 7 and 8 (two writers on one slot, a city of two dates after a crash, a failed retry eating the good backup, quit dropping the latest play, one autosave for every city, a broken month becoming the autosave); right after SAVE1, on the same files | [SVS1](docs/queue/SVS1.md) |
| SPD1 | One speed row (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): AP9 (slot 9 at 50x: private investment, the households' bond faces, the bond clearing; exact), LRS1 (the map's links and runs, faster and exact: AP3, AP4, AP14), MWT3 (a purchase's own ground recount, read from the Earth's file on the screen's thread, warmed or moved) and MKT1 (a page's draw no longer prices the debt market: priced at the month's end, a page only reads); 12-12 from parked: MSC1 (a huge city's map save) and HA1-CLOCK (the autosave month); the land purchase first as SPD1-L, MKT1 last; each part's row and brief in the brief | [SPD1](docs/queue/SPD1.md) |
| SCH1 | The 1900 start's schooling and jobs, one batch, one 80 (Jerus, 2026-12-12, desk chat): the founding school seats equal at every level, 200 each ("Increase the starting elementary, middle, high school base numbers aka what the city can support before you build the firsr school"; "Why so few fuking high school seats shouldnt they be equal?"; "Just seats"); jobs ask for a diploma as the equipment arrives, not from 1900 ("have it such that as equipment gets introduced those that require no diploma now requires diploma"; closes ERA1); and the "All fitted" start goes ("Also remove the fitted start"); first in line once FRZ2 is through the box | [SCH1](docs/queue/SCH1.md) |
| BNK1 | The young towns' banks (Jerus, 2026-12-12 18:2x, desk chat: "And yes move them from parked to list"): DS-BANK's two mends, a processor's first-plant loan capped at the bank's equity and Exchange.mark no longer priced by a decades-old trade (16 towns to m480: failures 26 to 8); from SCH1's tree, step 0 whether SCH1 alone moved the failures; the whole suite and an 80 | [BNK1](docs/queue/BNK1.md) |
| WD1 | Finishing (half-built, 12-11 cut): The world file's makers: FAOSTAT, USGS and EIA downloaded, their output figures in `tools/world/` where the fallback estimate stands now, and a re-bake after LC3's (WN0-M; Jerus, 2026-10-31: "Take all (Recommended)"); with LC3-L's ★1 (the household consumption deflator at the re-bake) and ★3 (R2 read again at its ensemble), and WN3-D (each seller's base-year unit value from BACI's tonnes), folded in from Pending on 2026-11-16 | [WD1](docs/queue/WD1.md) |
| EP1b | From parked 2026-12-13, his (Jerus, desk chat: "i noticed some other nations rates purely follow USA, so probably means you should move the relevant batch that is parked to the current list"; measured: on Historical 1900-1999 every one of the eight banks' rates follows the Fed's at 0.995-1.000 and the moneys do not move at all, from the stand-in century's US prices): cut in two, EP1b-A first and alone (each nation's own prices, the eight banks' real rates and the moneys from 1900: calls 6 and 8), then EP1b-B (people, output and the 1900 rulers: calls 5 and 7) if the time before the launch allows; its re-bake on WD1's file, after WD1 ships | | [EP1b](docs/queue/EP1b.md) |
| CUR1 | The moneys reform themselves (Jerus, 2026-12-13, desk chat: "Basically say every 150 years or something, if one keeps it enabled in settings, all the currencies including yours adjust, thus not affecting any charts too much"): one shared date every 150 years from the founding, each money (the city's and every nation's) dropping the whole powers of ten it gained since its last unit, a Settings switch on by default, the player's own reform button unchanged; units only, nothing real moves | [CUR1](docs/queue/CUR1.md) |
| KAN1 | Finishing (half-built, 12-11 cut): A kept page holds the words in view, not its pixel: the eye's law (CSS scroll anchoring) at the top, the middle and the foot alike, so a row that comes above the window never slides the rows in view (GSS1 kept the pixel law, consistently, and its foot now slides by a row above and becomes a middle place at the first monthly alert, REV-GSS1 1). Restate together, by reality: KeptCheck.scrollLost and its pixel law, MA2's bottom intent, FrameCheck 13's foot lines, and GSS1's cases 1 and 4; a log or console sticks to its bottom (REV-GSS1 2). Marks skip a text repeated within the band (Kept.grownUnder and FrameBench's rule, REV-GSS1 3). No tolerance loosened; hard KeptTiming | [GSS1 notes](docs/queue/GSS1-notes.md) (star 2, star 7, "What a player sees"), REV-GSS1 |
| GM1 | From parked 2026-12-13 (the parked file's "one way more": WRS2 parked, its lane free, none of the 12 able to start in it; his six did not fit: EP1b and FM2 wait on WD1, XC1 and RW1 under desk-chat's studies, CFW1 on SAVE1's and SVS1's save files, CT1 UI-wide across KAN1's): gold's money, two findings of FB14: the start-on-gold box opens M0 under zero (every preset founded on gold the default way goes under from month 161-163, as the bank's coupons, principal and window retire uncapped once the gold's sales have retired M0; never off the box, never the 1900 way), and GD4's mint (goldMintedLifetime) is not a term of the equity identity | docs/queue/FB14-notes.md, sections 5 and 8 |

## Pending

Not done, and waiting on Jerus: what he must settle before the launch.

| item | what is left | why it waits | brief |
|---|---|---|---|
| CR1-J-A | a player EULA carrying Microsoft's Distributable Code conditions, and the name on the copyright line (0.9.144) | Microsoft's terms (VS 2022 4.b.ii, the Windows SDK's ii) ask that end users agree to terms protecting its DLLs at least as much as its own and that the publisher indemnify Microsoft; the terms ship in the image and on Credits, but neither store shows them as an agreement. Recommended: Steam's custom EULA field and the itch.io page, incorporating the files in legal\ by reference, Jerus treated as a licensee (he holds the VS and SDK licences) rather than redistributing Adoptium's and Gluon's copies under 4.a.iv, the conditions being the same. The line reads "Copyright (c) 2026 Jerus" (Credits.COPYRIGHT): his legal name or the publisher instead is his call | docs/queue/CR1-J-notes.md |
| CR1-J-S | Steam and itch.io onto a CR1-J build (0.9.144) | steam-build's app_build_5571850.vdf and Upload to Steam.bat point at content-0.9.1 (Oracle's NFTC runtime, no source\), and the live itch.io 0.9.1 download is the same build. Steps: copy a CR1-J build to steam-build\content-<version>\CityBuilderSim; run Packaging verify on that copy with Temurin's java before upload; point the vdf's ContentRoot and Desc at it, mend the bat's header and upload; replace the itch.io download with the same zip. Never upload content-0.9.1 again | docs/queue/CR1-J-notes.md |
