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
  when Jerus asks or a player hits it. A row he adds needs no place: the 12
  holds against growth on its own, not against him (Jerus, 2026-12-14, asked
  which row leaves for WRD1-A: "nothing leaves, basically the limit isnt
  really a hard limit its purely just ao that it doesnt grow out of control,
  if i add it can get qlot bigger, just it cannot grow organically"). A row
  for a fault a player hits takes a place among the 12; if none is free, he
  is asked which leaves.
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
| FWR1 | The fund's warrants on the bank (found in Jerus's city, 2026-12-14, desk chat: "see the bug in the revenue thing"): warrants written at the bank's floor price on trillions of shares, then split, marked undiluted, so Government > Overview reads 194,329,910.9 years of revenue, and the bank's buyback, the fund's transfer and expiry can move that sum; bounded warrants, existing cities put right, the plain sentence for a city in debt. Started 12-14 at the front, ahead of BNK1 | [FWR1](docs/queue/FWR1.md) |
| TOUR2 | The tutorial in eight cards (Jerus, 2026-12-13, desk chat, shown the picture, "Yes do it": "tutorial refernces policy twice ... when mentioning auto construction say that recommend turning it on ... the tutorial is worded in a way that makes the player not want to read it, fix it, perhaps adding icons reducing repitition so much or being more creative"): 8 cards for the 18 stops, the 13 rail stops as one, automatic building's card carrying the real switch marked RECOMMENDED (off by default still); display only | [TOUR2](docs/queue/TOUR2.md) |
| GLB1 | The main screen, founding and the starting policies on one globe (Jerus, 2026-12-14, desk chat, shown the working mock-up: "Currently loving it, that mockup is great, obviously a few polishing up and stuff and making it pc screen"; his own row, no place taken): GLB1-A first and alone when TOUR2 ships, the main screen on a full-size globe with a pin a city and its night picture, and the Esc box with the film icon for recording; then GLB1-B, founding and the starting policies (None, Lean, Generous: his numbers) on the same globe. A ships with today's founding if B would miss the 01-19 freeze | [GLB1](docs/queue/GLB1.md) |
| WRD1-A | Fewer words on the screens a new player sees first (Jerus, 2026-12-14, desk chat, asked whether before the launch for those screens: "Yes before"): the launch note (the start screen, founding page and opening policies are GLB1's, which replaces them); the map's advice, alerts and goal card; Build's list and card; Finances, Bank and Policy as first opened. A label and a figure instead of a sentence, no figure, warning or cost dropped, no glued half-sentences; TOUR2's card words stay. Display only. After TOUR2 and TXS1 ship, clear of CUR1's UI files, started by about 01-10 (the freeze is about 01-19). The rest of WRD1 stays parked | [WRD1-A](docs/queue/WRD1-A.md) |
| WGB1 | Policy > Wages, two faults in his screenshot (Jerus, 2026-12-14, desk chat: "also another bug"; his own, no place taken): the names under the wage line printed on top of each other (Line.rows() by insertion order, its last row with no test for room; Credit's bank rules share it), and "workers lifted 0" when a staged floor lifts everyone paid under it next month (the preview reads where wages head, not the floor's hold); display and preview only | [WGB1](docs/queue/WGB1.md) |
| CON1 | The construction page (Jerus, 2026-12-14, desk chat, two screenshots: "should just be a toggle to switch from timeline to the completion thing, also that old construction screen is wierd and outdated, and is pink even the correct colour here? also that sidebar for construction is wierd cause esc wont close it"; his own, no place taken): one bar a site with a Progress | Timeline switch, the side panel gone into Build > Construction, the payer's colour; and the abroad offer's "months sooner" read from the old wait (34 sooner than 18), with the payers' test on the same terms as its own part. His "Yes, remove it" (12-14) | [CON1](docs/queue/CON1.md) |
| HHS2 | People > Household money after HHS1 (Jerus, 2026-12-14, desk chat, with a screenshot: "be nice to polish it up a bit, and also be able to switch to networth the left one, and also on the right i think ... food assistance as ei"; the polish "yes build it"; his own, no place taken): the food voucher missing from a household's flow, left over and cover (a family on +$32 of voucher reads -$22), the table's Net worth view, and the books' polish with today's statement kept as "Every number" | [HHS2](docs/queue/HHS2.md) |
| BRW1 | One way to borrow (Jerus, 2026-12-14, desk chat, Build > Funding beside Finances > Borrow: "also it conflicts so much, the difference doesnt it"; his own, no place taken): the map's ticket as the one quick way everywhere, Build > Funding and the land office's funding page gone, Finances > Borrow kept whole; money paths unchanged. His "yes" (12-14); after CUR1 ships. (The wrong "+2.43 pts for asking this much" figure went to WGB1) | [BRW1](docs/queue/BRW1.md) |
| LND1 | The land office and its map (Jerus, 2026-12-14, desk chat, five screenshots: "the tiles look ugly ... the land office is really crowded ... to select what land to buy on the map instead of random its a tiny obscure button"; his own, no place taken): "0 m²" for a plot of water and "Buy the best N" taking plots with no dry ground; then buying on the main map as the land office opens, no figures in houses ("yes better, but, not relative to houses"). After BRW1 (the same funding page) | [LND1](docs/queue/LND1.md) |
| TXS2 | Policy > Taxes, a cleaner page (Jerus, 2026-12-14, desk chat: "also taxes its a tad ugly"; his own, no place taken): the five tabs in one row, three figures, one card. His go (12-14) from the second drawing, taxes-mockup-2; starts when WGB1 ships; the picture to desk-chat before it ships. (The fault, + on all three cutting the sales tax, went to WGB1) | [TXS2](docs/queue/TXS2.md) |
| SVS1 | Save safety before the launch (Jerus, 2026-12-12 18:2x, desk chat: "And yes move them from parked to list"): DS-SAVE findings 2, 3, 5, 6, 7 and 8 (two writers on one slot, a city of two dates after a crash, a failed retry eating the good backup, quit dropping the latest play, one autosave for every city, a broken month becoming the autosave); right after SAVE1, on the same files | [SVS1](docs/queue/SVS1.md) |
| SPD1 | One speed row (Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the launch, 23:11: "Yes, cut it"): AP9 (slot 9 at 50x: private investment, the households' bond faces, the bond clearing; exact), LRS1 (the map's links and runs, faster and exact: AP3, AP4, AP14), MWT3 (a purchase's own ground recount, read from the Earth's file on the screen's thread, warmed or moved) and MKT1 (a page's draw no longer prices the debt market: priced at the month's end, a page only reads); 12-12 from parked: MSC1 (a huge city's map save) and HA1-CLOCK (the autosave month); the land purchase first as SPD1-L, MKT1 last; each part's row and brief in the brief | [SPD1](docs/queue/SPD1.md) |
| SCH1 | The 1900 start's schooling and jobs, one batch, one 80 (Jerus, 2026-12-12, desk chat): the founding school seats equal at every level, 200 each ("Increase the starting elementary, middle, high school base numbers aka what the city can support before you build the firsr school"; "Why so few fuking high school seats shouldnt they be equal?"; "Just seats"); jobs ask for a diploma as the equipment arrives, not from 1900 ("have it such that as equipment gets introduced those that require no diploma now requires diploma"; closes ERA1); and the "All fitted" start goes ("Also remove the fitted start"); first in line once FRZ2 is through the box | [SCH1](docs/queue/SCH1.md) |
| BNK1 | The young towns' banks (Jerus, 2026-12-12 18:2x, desk chat: "And yes move them from parked to list"): DS-BANK's two mends, a processor's first-plant loan capped at the bank's equity and Exchange.mark no longer priced by a decades-old trade (16 towns to m480: failures 26 to 8); from SCH1's tree, step 0 whether SCH1 alone moved the failures; the whole suite and an 80 | [BNK1](docs/queue/BNK1.md) |
| WD1 | Finishing (half-built, 12-11 cut): The world file's makers: FAOSTAT, USGS and EIA downloaded, their output figures in `tools/world/` where the fallback estimate stands now, and a re-bake after LC3's (WN0-M; Jerus, 2026-10-31: "Take all (Recommended)"); with LC3-L's ★1 (the household consumption deflator at the re-bake) and ★3 (R2 read again at its ensemble), and WN3-D (each seller's base-year unit value from BACI's tonnes), folded in from Pending on 2026-11-16 | [WD1](docs/queue/WD1.md) |
| EP1b | From parked 2026-12-13, his (Jerus, desk chat: "i noticed some other nations rates purely follow USA, so probably means you should move the relevant batch that is parked to the current list"; measured: on Historical 1900-1999 every one of the eight banks' rates follows the Fed's at 0.995-1.000 and the moneys do not move at all, from the stand-in century's US prices): cut in two, EP1b-A first and alone (each nation's own prices, the eight banks' real rates and the moneys from 1900: calls 6 and 8), then EP1b-B (people, output and the 1900 rulers: calls 5 and 7) if the time before the launch allows; its re-bake on WD1's file, after WD1 ships | | [EP1b](docs/queue/EP1b.md) |
| CUR1 | The moneys reform themselves (Jerus, 2026-12-13, desk chat: "Basically say every 150 years or something, if one keeps it enabled in settings, all the currencies including yours adjust, thus not affecting any charts too much"): one shared date every 150 years from the founding, each money (the city's and every nation's) dropping the whole powers of ten it gained since its last unit, a Settings switch on by default, the player's own reform button unchanged; units only, nothing real moves | [CUR1](docs/queue/CUR1.md) |

## Pending

Not done, and waiting on Jerus: what he must settle before the launch.

| item | what is left | why it waits | brief |
|---|---|---|---|
| CR1-J-A | a player EULA carrying Microsoft's Distributable Code conditions, and the name on the copyright line (0.9.144) | Microsoft's terms (VS 2022 4.b.ii, the Windows SDK's ii) ask that end users agree to terms protecting its DLLs at least as much as its own and that the publisher indemnify Microsoft; the terms ship in the image and on Credits, but neither store shows them as an agreement. Recommended: Steam's custom EULA field and the itch.io page, incorporating the files in legal\ by reference, Jerus treated as a licensee (he holds the VS and SDK licences) rather than redistributing Adoptium's and Gluon's copies under 4.a.iv, the conditions being the same. The line reads "Copyright (c) 2026 Jerus" (Credits.COPYRIGHT): his legal name or the publisher instead is his call | docs/queue/CR1-J-notes.md |
| CR1-J-S | Steam and itch.io onto a CR1-J build (0.9.144) | steam-build's app_build_5571850.vdf and Upload to Steam.bat point at content-0.9.1 (Oracle's NFTC runtime, no source\), and the live itch.io 0.9.1 download is the same build. Steps: copy a CR1-J build to steam-build\content-<version>\CityBuilderSim; run Packaging verify on that copy with Temurin's java before upload; point the vdf's ContentRoot and Desc at it, mend the bat's header and upload; replace the itch.io download with the same zip. Never upload content-0.9.1 again | docs/queue/CR1-J-notes.md |
