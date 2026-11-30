# BMD1 - the research labs' descriptions, and BuildMenuCheck's exit: notes

Batch BMD1, built by a headless Opus session from the orchestrator's brief (`docs/queue/FS5-notes.md`, "BMD1") on
`batch/BMD1`, cut from main at 8f78eaac8 (0.9.233) and merged with 4a915970b (0.9.234: KTO1, CRL1, SW1),
2006d58fe (0.9.235: WM1, and GB7) and 149f4ad1a (0.9.236: ASH4-A). Every call
this batch took without Jerus is marked ★. Text and one harness: no figure of the model moves, `buildings.json` is
untouched, nothing is saved.

## 1. What was found

**The cause is the brief's.** On main `./batch-check.sh BuildMenuCheck` prints four FAILs (the Engineering, Medical,
Business and Law Research Labs each "describes itself as nothing"), "4 check(s) failed", and exits 0, so the suite
read it OK. `BuildScreen.whatItDoes()` had no branch for a lab (it makes no good and is no care or school), and
`BuildMenuCheck.main()` had no `System.exit`.

**What a lab does in the model** (read in `Research`, `Game.payPrizes()`, `Game.considerLabs()`): 100 posts of one
field (`LAB_POSTS`), which work the open problems the field's prize pays for and the city can beat the world to,
cheapest first (`chase()`, `labTarget()`); a find pays the purse once, split by the work done, the labs' part to their
owner (Business Services) and the rest to the schools; it sells nothing. In a city founded the default way
everything is known, so nothing is open.

**The other harnesses' exits.** All 276 in `AllChecks.HARNESSES` were read for an exit that cannot fail.
BuildMenuCheck was the only one with no `System.exit` and no throw. Ten more end on a plain exit line
(AshbourneCheck, AuctionCheck, BondPremiumCheck, HouseholdFlowCheck, HouseholdStageCheck, ParkingCheck, RailCheck,
RailDepotCheck, RestaurantsCheck, WantedPostsCheck), and each is guarded by its `fails`. So there is none to list.

**Reading every description found more that was plainly false** (section 2). The new assertions "says it does
nothing" and "a thing of itself" would have found the transit lines' "Carries 0 trips" and the substations'
"Generates 0.0 kW", which main's check passed.

## 2. What changed

- **`BuildScreen.labLines()`**: posts and field; that it sells nothing and how a purse is split; then one line on the
  state now (nothing open by default; no prize set; a prize that pays for nothing; the first problem a lab would
  take, from `Research.labTarget()`). The card's hero for a lab read "exports 0 a month" and now "holds 100 research
  posts"; its detail says a find pays it its share.
- **Plainly false sentences, mended:**
  - planted stand: hero "lifts 0 a month" is now the wood it grows; its detail said its inputs cost more than it makes.
  - transit lines "Carries 0 trips" → "Carries up to N commuters a month off the road. It carries no freight."
  - highways: "Every building puts load on the network" → through trips; no building fronts one.
  - substations "Generates 0.0 kW" → what they carry, and that they generate none; the weather's plants say "on average
    over the year", the others "up to".
  - the refinery's units take "the refinery's own streams", not "the crude units' run"; its tanks were said once per
    product and are shared, so once; "cars of cars", "or imported" for a good no one imports.
  - sea terminals: "One berth for ..." with a whole list that was not the cargo kind's; "The city builds it and pays
    its crews with transit's" (Freight has paid them since FR3).
  - filling stations past what they can sell: wholesale plus 18%, not 18% on the pump price (`Retail.queuePrice()`);
    Tank Farm (the Tanker Terminal's crude, as far as it has room); platforms (the city's sales come by shuttle);
    Strategic Reserve (on your order); an iron mine's field names its type.
  - groceries: coverage is people, stock is room for each good; schools: the bottleneck's share, not seats; childcare:
    the ×40 is each way from half coverage (`Healthcare.swing()`); general care: this month's recovery rates.
  - rail: what neither it nor the ships carry goes by lorry; truck depot: "with their drivers".
- **`BuildMenuCheck`**: `faults()` holds the old laws and two new ones; "A BROKEN DESCRIPTION" breaks eight sentences
  and each is a fault; "THE LABS" takes the four labs through the four states of the prize, against the model's own
  `labTarget()` rather than a fixed name; it ends `System.exit(failures > 0 ? 1 : 0)`.
- **`BuildCardCheck`**: the two heroes' expected figures are `Research.LAB_POSTS` and `Forestry.growthOf(t)`.

## 3. The checks

All on this PC (the gate box had ASH4-A's ensemble, so GB7's check ran here), run one at a time except as section 4
says. The green list ran on the batch's code over 8f78eaac8; the two lists after it and the mutations say where.

- **Mutations of `BuildScreen`**, compiled into a folder of their own and run as `BuildMenuCheck`, the tree untouched:
  the Law lab's description emptied: 17 failed, **exit 1**; the transit branch gone: 3 failed, **exit 1** (the new
  "says it does nothing" law, "Carries 0 trips" on Bus Network, Light Rail Line and Metro Line); the prize's test
  inverted: 12 failed, **exit 1**. A failing fixture also gave the suite's own red through `batch-check.sh` (exit 4, "BuildMenuCheck | exit 1"), so the judge sees it.
- **Green, exit 0, on 8f78eaac8 plus the batch (run with `java` by hand, or batch-check for the first three):** BuildMenuCheck, BuildCardCheck, NewUnitCheck, ResearchViewCheck, and the picked BondPremiumCheck,
  BridgeCheck, BuildingDataCheck, BuildingStackCheck, ChildcareCheck, ConstructionControlCheck, EssentialWorksCheck,
  ForeignChoiceCheck, HistoricalRecipeCheck, HousingCheck, HydroCheck, LandmassCheck, MoneyWordsCheck, OilCheck,
  PortCheck, PowerPlantsCheck, ReadPathCheck, RunWorksCheck, SectorStatementCheck, SlopeCheck, StaffingDrawCheck,
  SubstationCheck, TownGridCheck, WaterCheck, WellCheck, WorksFinanceCheck, ZoningViewCheck.
- **Red only with main's recorded lines:** SectorFlowCheck (SFP1, two lines) and RoadCheck (FS12, two lines); both are
  in main's `gate.txt` and `known-reds.txt`, and neither reads a line this batch changed.
- **On the merges:** BuildMenuCheck, BuildCardCheck, RoadCheck, SectorFlowCheck and KeptCheck through `batch-check.sh`
  on the 2006d58fe merge: the first two green, the other three red only with lines main already records (KeptCheck's is
  HT1-H's policyRow; 6745 s, the laptop being crowded). LongPlaytest through `batch-check.sh` on the 149f4ad1a merge:
  OK, exit 0. `--fast` on every merge: exit 0, 0 firm stale findings.
- **Not judged here:** TimingCheck (a picked harness, timed soft in a builder's run and judged nightly). The rest of the
  pick was not rerun on the last merge. The orchestrator's mail of 16:39 says the bundle's dry run (NGR1, FO2 and
  UX5 with this batch) runs the whole pick on the box, and to stop waiting for the laptop.
- `sh tools/pick.sh origin/main HEAD` on the merged head: review **not needed**, 35 of 276 harnesses. The default
  trace is unchanged: the diff is the screen's words, the card's two heroes and two harnesses, so no ensemble.

## 4. Said openly

- A batch-check was started at 86.96% committed, past the 85% rule: the reading and the start were in one command. Its
  compile failed and no harness ran. Every later start goes through a wait on the reading.
- Three of the picked runs crossed the tool's 10-minute limit and moved to the background, and the next call started
  beside them, so for a while two ran at once. All ended as listed; none failed for it. The last of the three wrappers
  was stopped by the background limit after its harnesses had ended.
- KeptCheck was first run with `java` by hand (before GB7's mail asked for `batch-check.sh`) and read two reds: main's
  known one (HT1-H) and "soft-only renderer images have zero GC retention age". The second is not the code's: AllChecks
  starts KeptCheck with `-XX:SoftRefLRUPolicyMSPerMB=0` (`AllChecks.java:552`), and my command did not. The run in
  section 3 is the one with the flag.
- A direct LongPlaytest of mine was stopped by its own process id after 622 s (the chain traced to my shell first), and
  so was a first `--pick` call, when it would have run past the tool's two hours. One later `--fast` was started without
  a memory reading of its own.
- The mended sentences were read in source in the batch. The list in section 5 is a helper's reading, a part of it
  checked by me and not each line.

## 5. Design questions, not mended

Descriptions that are incomplete or unclear, left for a batch or UX7 to settle:

- Boutique, Department Store, Diner and Restaurant print only "Uses", and nothing of what they sell.
- The labs sit in the Business Services group under "work the world buys", though nothing of theirs is sold.
- "warehouses N" is per good and blind to its unit; Quarry's aggregate on limestone is not said.
- Rail's note and "network can reach" use a tonnage that includes the sea's (`getTradeTonnes`); a railed tonne counts
  a quarter of a truck.
- Bridges: the deck's $70 and $306 a tonne are founding-level, and the 35 m span is past the 30 m limit; the three
  kinds differ in deck and price only.
- "Cremation costs roughly what it costs to run" was fitted at founding; the pipeline's "40 years".
- Ports' "N% of what a lorry charges" leaves out handling and dues; the Truck Depot says the same in horse and
  driverless eras; "vans and trucks" though trucks are a good of their own; childcare and senior "places".
- Not said at all: the river under a hydro plant, the forest limit, old metal for the Scrap Yard and Scrap Copper
  Refinery, sites already taken, a licence, a works' own generation, captive inputs.

## 6. For the manual

Not this batch's. An edition after this one: the four Research Labs (what they work on, and that only an unfitted city
has a problem open), and BuildMenuCheck's new exit if the manual describes the checks.

## 7. For the ship

A small batch with no dry run of its own (the pick is not ALL and the publisher is not touched); it rides in a joint
dry run with NGR1, FO2 and UX5, whose pick is ALL. It moves no figure, so it touches no ensemble baseline. UX7 reads the same
descriptions after this.
