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
| WRD1 | Few words on every screen before the launch (Jerus, 2026-12-17 14:50, desk chat: "Wist wait, bo wrd befor eluanch"; "Launch is supposed to be a clean game"; his own, back from parked, no place taken): WRD1-A's rules plus Few words (docs/contract.md 1, 12-17); WRD1-B the money screens, WRD1-C Sector, Trade, Services, People and Government, WRD1-D the rest and WRD1-A's screens once more | [WRD1](docs/queue/WRD1.md) |
| CON1 | The construction page (Jerus, 2026-12-14, desk chat, two screenshots: "should just be a toggle to switch from timeline to the completion thing, also that old construction screen is wierd and outdated, and is pink even the correct colour here? also that sidebar for construction is wierd cause esc wont close it"; his own, no place taken): one bar a site with a Progress | Timeline switch, the side panel gone into Build > Construction, the payer's colour; and the abroad offer's "months sooner" read from the old wait (34 sooner than 18), with the payers' test on the same terms as its own part. His "Yes, remove it" (12-14) | [CON1](docs/queue/CON1.md) |
| BRW1 | One way to borrow (Jerus, 2026-12-14, desk chat, Build > Funding beside Finances > Borrow: "also it conflicts so much, the difference doesnt it"; his own, no place taken): the map's ticket as the one quick way everywhere, Build > Funding and the land office's funding page gone, Finances > Borrow kept whole; money paths unchanged. His "yes" (12-14); after CUR1 ships. (The wrong "+2.43 pts for asking this much" figure went to WGB1) | [BRW1](docs/queue/BRW1.md) |
| BNK1 | The young towns' banks (Jerus, 2026-12-12 18:2x, desk chat: "And yes move them from parked to list"): DS-BANK's two mends, a processor's first-plant loan capped at the bank's equity and Exchange.mark no longer priced by a decades-old trade (16 towns to m480: failures 26 to 8); from SCH1's tree, step 0 whether SCH1 alone moved the failures; the whole suite and an 80 | [BNK1](docs/queue/BNK1.md) |
| WD1 | Finishing (half-built, 12-11 cut): The world file's makers: FAOSTAT, USGS and EIA downloaded, their output figures in `tools/world/` where the fallback estimate stands now, and a re-bake after LC3's (WN0-M; Jerus, 2026-10-31: "Take all (Recommended)"); with LC3-L's ★1 (the household consumption deflator at the re-bake) and ★3 (R2 read again at its ensemble), and WN3-D (each seller's base-year unit value from BACI's tonnes), folded in from Pending on 2026-11-16 | [WD1](docs/queue/WD1.md) |
| EP1b | From parked 2026-12-13, his (Jerus, desk chat: "i noticed some other nations rates purely follow USA, so probably means you should move the relevant batch that is parked to the current list"; measured: on Historical 1900-1999 every one of the eight banks' rates follows the Fed's at 0.995-1.000 and the moneys do not move at all, from the stand-in century's US prices): cut in two, EP1b-A first and alone (each nation's own prices, the eight banks' real rates and the moneys from 1900: calls 6 and 8), then EP1b-B (people, output and the 1900 rulers: calls 5 and 7) if the time before the launch allows; its re-bake on WD1's file, after WD1 ships | | [EP1b](docs/queue/EP1b.md) |
| GDV2 | GDP priced right and read over twelve months (Jerus, 2026-12-18, desk chat, on GDV1's finding: "i agree 12 month figure, but thiink about calculation more", then "Yes, queue it"; his own, no place taken, last in line): the crews' work abroad priced steadily on tapered contracts, GDP on screens and in every model reader over 12 months, GDP per person over the average population, measured before and after with the exchange rate's swing | [docs/queue/GDV2.md](docs/queue/GDV2.md) |
| CFW1 | From parked 2026-12-18, a free lane (Jerus 12-18 ~15:40: "Then expand the queue"), his: The care-fee waiver as a policy (Jerus, 12-04: "yes a policy"): a Policy lever (on or off, or a means-tested coverage) so households with no income (EI run out, or lost their home) get ordinary care, the city paying the waived fees with its cost in the lever's preview; saved; HealthCheck asserts both settings in place of MED2's carve-out | [CFW1](docs/queue/CFW1.md) |
| PLN2 | The land at scale, from PLN1's finding (Jerus, 2026-12-18 ~18:15, desk chat: "Queue, end of queue before launch"; ~18:20: "I feel like this actually speeds up the gate and gameplay regardless"), his own, no place taken: buying and owning land costs what the land changed, not what the city owns. Region totals reused by the draft, the recount and the next offer (`Landmasses.readOwned` held 89% of PLN1's samples); landmass totals updated on the changed tiles only (`keepFor`'s 17 bytes a tile is 8.78 GiB at the full grid); `CityMap.syncLand` on demand (the month after a purchase took 62 s at 159,488 km2, and 634 ms already at 0.78 km2); rules for ground outside the square and for foreign sales. A country or continent order is his question. Done: PLN1's probe passes the x100 step; normal play and the gate measured before and after. Never a gate for planet size; no price change. | [PLN2](docs/queue/PLN2.md) |
| RW2 | Research dates and work, play unchanged, RW1's first proposed row (Jerus, 2026-12-18 ~18:35, desk chat: "Ya rw2, then rw3 after luanch or before maybe but for now after"), his own, no place taken: the research preview tells invention, adoption and waiting apart (ResearchCatalog, Research, ResearchPreview, ResearchView); the dates derived from the existing codes, no rule switched on, LongPlaytest's trace byte-identical. RW3 waits in the parked list with his "maybe". | [RW2](docs/queue/RW2.md) |
| LND2 | Land orders by step, his answer to PLN2's question (Jerus, 2026-12-18 ~22:10, desk chat: "Steps, first just rectangles then municipalities then provinces then countries then continents. In the queue but not urgent, everything else taking priority"), his own, last in line: one purchase of every unowned plot a municipality's, a province's, a country's or a continent's seller or sellers sell, exact to its border, priced as the same ground in rectangles, on PLN2's region totals. The builder settles where the borders come from and which steps the data allows now; steps can ship one at a time. | [LND2](docs/queue/LND2.md) |

## Pending

Not done, and waiting on Jerus: what he must settle before the launch.

| item | what is left | why it waits | brief |
|---|---|---|---|
| CR1-J-A | a player EULA carrying Microsoft's Distributable Code conditions, and the name on the copyright line (0.9.144) | Microsoft's terms (VS 2022 4.b.ii, the Windows SDK's ii) ask that end users agree to terms protecting its DLLs at least as much as its own and that the publisher indemnify Microsoft; the terms ship in the image and on Credits, but neither store shows them as an agreement. Recommended: Steam's custom EULA field and the itch.io page, incorporating the files in legal\ by reference, Jerus treated as a licensee (he holds the VS and SDK licences) rather than redistributing Adoptium's and Gluon's copies under 4.a.iv, the conditions being the same. The line reads "Copyright (c) 2026 Jerus" (Credits.COPYRIGHT): his legal name or the publisher instead is his call | docs/queue/CR1-J-notes.md |
| CR1-J-S | Steam and itch.io onto a CR1-J build (0.9.144) | steam-build's app_build_5571850.vdf and Upload to Steam.bat point at content-0.9.1 (Oracle's NFTC runtime, no source\), and the live itch.io 0.9.1 download is the same build. Steps: copy a CR1-J build to steam-build\content-<version>\CityBuilderSim; run Packaging verify on that copy with Temurin's java before upload; point the vdf's ContentRoot and Desc at it, mend the bat's header and upload; replace the itch.io download with the same zip. Never upload content-0.9.1 again | docs/queue/CR1-J-notes.md |
