# The changelog - what shipped, newest first

The live changelog since 2026-10-20 (Jerus: the record "in GitHub", so no
session has to paste into the claude.ai project). One block per version, at
most 12 lines (CLAUDE.md, "Each batch is told once"), in the house shape:
`### version - batch, title - date, state, see notes`, then one paragraph.
Since BP1 (2026-10-24) a batch's block comes from its
`docs/queue/<id>-ship.md`, its `{next}` the version: `ship.sh` puts it at the
top in the merge, and the branch leaves this file alone. A branch with no
ship file - a docs pass that writes none, an old-style branch - still adds
its own block at the top in its own merge.

The older record: the project's `claude/changelog.md` ("Civic Ledger: Java
Game") holds the blocks from 2026-09-11 up to the batch before I12, and
`changelog-archive.md` beside this file the blocks before 2026-09-11. The
blocks from 0.7.143 to 0.8.10 below waited in `pending.md` for a paste that
never came, and were moved here on 2026-10-20.

---

### 0.9.363 — GDV2, GDP priced right and read over twelve months — 2026-12-18, ready, see docs/queue/GDV2-notes.md
GDP is now read over the last twelve months. The Economy page shows GDP
per person and the year against the year before. The summary shows a
year, and the graph's per-person line uses the year's average people.
Lenders, bond buyers, the exchange rate and foreign flows read the same
year, so a month of heavy building no longer makes the city look richer
to its lenders. Builders sell spare work abroad at a steady price: what
the city's standing buildings cost to build, at the exchange rate. One
expensive order at home no longer moves it tenfold. A young city's GDP
swings 22% a month instead of 38%, a grown city's 12% instead of 19%.
Cost at the gate: on box: month 15.92 yardsticks (main 13.71, +16.1%), +14.5% at matched load (main scaled to 13.90, the yardstick 6.22 ms against 5.96), 99.0 ms (main 81.7, +21.2%), at 4704645 people, 25 sectors, 608 home-market rows; 316 harnesses, 32.5 s a harness (main 32.2, +0.8%), 10266 s summed, 2755 s wall; over the margin, explained under ## cost (rise 2.29 yardsticks, content 3.37 yardsticks). - rise: 2.29 yardsticks. LongPlaytest's month 2000-2400 read 17.47 yardsticks in the branch's suite (box, 12-18, yardstick 7.83 ms under the box's full load) against main's 13.98 at 6.06 ms, which is 15.18 matched to the load (tools/cost.sh's exponent 0.32). - content: 3.37 yardsticks. The batch's path ends the playtest's city 22.2% larger: 4,704,645 people at month 2405 against main's 3,849,646, and 608 home-market rows against 449. Main's matched month in proportion to its people is 15.18 x 1.222 = 18.55 yardsticks, above the 17.47 measured: a person costs less a month, not more. The month runs nothing new but a twelve-entry sum (NationalAccounts.getAnnualisedGdp()) read by six readers, and the standing mix's price a point. - The suite: GdpOverYearCheck is new, 37 s on the laptop under load (one city of 14 months, one of 4, two save round trips). Re-caused fixtures add a little: LongPlaytest's bond town up to 24 months (4 on the branch), Village1900Check six saves and one month replayed, MoneyPagesCheck one bare central bank, AutoBuildCheck one save and load, AuctionCheck one callable sale. Nothing was cut to pay for them: the readers of GDP had no harness.

### 0.9.362 — RW2, research dates and work, play unchanged — 2026-12-18, ready, see docs/queue/RW2-notes.md
The research model now knows a discovery's three dates apart, as RW1 proposed: its invention (the world's date), when
the city may first research it, and when it arrives from abroad if the city never finds it, with the wait between.
They come from a date rule each city holds: today's (every field's lag, no wait) for every city, so play is unchanged;
RW1's (research ten years early, the arrival twenty years late) kept for RW3, which switches it on, and for the checks.
The month's arrivals, the purse's deadline, the labs, the research preview and the timeline read the city's dates;
an arrival never comes before a discovery it needs, and research.json reports a loop of needs. Each project row on
Policy > Research now says when the discovery arrives from abroad, with the three dates in its (i). Nothing is saved.
Cost at the gate: on box: month 13.71 yardsticks (main 14.00, -2.1%), -1.5% at matched load (main scaled to 13.92, the yardstick 5.96 ms against 6.06), 81.7 ms (main 84.9, -3.8%), at 3849646 people, 25 sectors, 449 home-market rows; 315 harnesses, 32.2 s a harness (main 32.4, -0.5%), 10153 s summed, 2415 s wall. The month runs today's arithmetic: on today's rule every date is the world's, by the same sums, and each Research works its arrivals out once, when it is made. The new sections take about 3 s together on the laptop, timed alone; no assertion was cut.

### 0.9.361 — CFW1, Care fee waiver — 2026-12-19, ready, see docs/queue/CFW1-notes.md
Policy > Transfers > Health now lets the city pay care fees for
unemployed households without EI, whatever their savings. This
includes households that lost their home.
The monthly estimate uses current fees and available care. The waiver
starts off in new and existing cities. It covers treatment only.
Changing it leaves the previous month's bill intact. Save format 69
and the default playtest are unchanged.
Cost at the gate: on box: month 14.00 yardsticks (main 14.57, -3.9%), -1.0% at matched load (main scaled to 14.14, the yardstick 6.06 ms against 6.66), 84.9 ms (main 97.0, -12.5%), at 3849646 people, 25 sectors, 449 home-market rows; 315 harnesses, 32.4 s a harness (main 32.5, -0.2%), 10200 s summed, 2468 s wall. The month counts eligible heads in the existing access pass. No new harness. The waiver checks reuse HealthCheck's month 67 twins and dial save, the reloaded fee city in SaveFileCheck and both existing Policy page visits in place of separate city setups.

### 0.9.360 — WRD1-C, few words on Sectors, Trade, Services, People and Government — 2026-12-19, ready, see docs/queue/WRD1-C-notes.md
The five opening panels went from 486 words in view to 343 at 1280 × 720.
Figures, prices and warnings stay with their controls in the panel and in Wide.
Sectors shows which businesses are ready to build. Trade labels the balance
and exchange rate and shows the limits on both shock cards.
Health shows fees recovered. People names the gap from population potential
and shows eligible workers alongside posts. Government separates net income,
the budget balance and the change in cash.
No change to play or saves. The default LongPlaytest trace is byte-identical.
Cost at the gate: on box: month 14.57 yardsticks (main 13.98, +4.2%), +1.1% at matched load (main scaled to 14.41, the yardstick 6.66 ms against 6.06), 97.0 ms (main 84.7, +14.5%), at 3849646 people, 25 sectors, 449 home-market rows; 315 harnesses, 32.5 s a harness (main 32.6, -0.3%), 10223 s summed, 2402 s wall; ## cost says the model is untouched, and it is not (src/main/java/ham/citybuildersim/ReformDials.java). model: untouched ReformDials changes only the expected text for an existing Forestry estimate.

### RW1 — The world's delay, a study — 2026-12-18, ready, see docs/queue/RW1-notes.md
The study compares four 2,400-month cities and shorter matched runs.
With no local research a twenty-year wait moves the first tractors from
1917 to 1937. The proposed rule gives cities ten years to invent early
and twenty to adopt before knowledge arrives for free. It keeps the
world's patent dates and protects older fitted cities. Findings and two
builder proposals are in docs/studies/RW1.md. No game change.

### PLN1 — Buying land until the first failure — 2026-12-18, ready, see docs/queue/PLN1-notes.md
A scratch city played and reloaded at 159,488 km². The next purchase,
targeting 1,509,949 km², hit the 30-minute limit while the land office
replaced offers. Recounting land by landmass took most of the sampled
purchase time. At the last completed size, updating the map took 61 seconds
in the first month. The next two months together took about a second.
The study in docs/studies/PLN1.md separates the cost of handling land from
the city's ability to pay. No game or check changed.

### FEED1 — the horse feed a tractor farm still loses — 2026-12-18, ready, see docs/queue/FEED1-notes.md
Step 0 found that R6e-CAPTIVE no longer reproduces on main (0.9.359, `15c8d0293`): R1g (`47ae0d63f`, 0.9.206, 2026-11-24, two days after R6e queued it) already added `} else o.captive = 0;` to both `Sector.produceFlow` and `Sector.produceStock` with `Village1900Check.lastHorse`. Verified empirically on main with R6e's Mixed Farm fixture, a live `nextMonth()` SCH1 tractor refit (months 212–214), and `loadGameSave`: once `horseShare` reaches 0, `Output.captive` clears to 0 and fresh crops equal gross with zero lost feed. No code or model change was needed; trace untouched.

### 0.9.359 — WRD1-B, few words on the money screens — 2026-12-18, ready, see docs/queue/WRD1-B-notes.md
Policy, Finances, Bank and the city's fund use shorter labels in the panel and in Wide.
Figures, costs, limits and warnings stay with the decisions they affect.
Hover over a slider's number for its range and step. Information buttons explain estimates.
Transfers shows each programme's outcome once. The position puts its four jumps on one row.
The banks use shorter statement headings. The fund distinguishes a holdings search from a security search.
The debt card shows face, carrying and market values. Fund orders show how much free cash can buy.
Across 43 quick-start visits the full panels and Wide each have 46% fewer words.
No change to play or saves. The default LongPlaytest trace is byte-identical.
Cost at the gate: on box: month 13.98 yardsticks (main 14.22, -1.7%), -0.5% at matched load (main scaled to 14.05, the yardstick 6.06 ms against 6.29), 84.7 ms (main 89.4, -5.3%), at 3849646 people, 25 sectors, 449 home-market rows; 315 harnesses, 32.6 s a harness (main 31.8, +2.4%), 10257 s summed, 2459 s wall; ## cost says the model is untouched, and it is not (src/main/java/ham/citybuildersim/ReformDials.java). model: untouched No added harness or played months. One extra unplayed city checks missing food data. The existing console scroll test uses two real bill terms.

### GDV1 — why the city's monthly GDP swings so much, a study — 2026-12-18, ready, see docs/queue/GDV1-notes.md
A study only: nothing in the game changes (Jerus, 12-18: "Yes, in the queue but non urgent"; the
itch.io "too volatile"). On main a grown city's GDP swings 19% a month (Canada's 0.34%), a young
one's 38-41%. About 90% of it is the builders: their idle crews' work sold abroad is priced by
whatever site is open at home (a road makes the same month's work sell for a tenth) and stops in
full once nine months are queued, and home orders come in bursts. Inventories carry none of it;
the founding years' swings in people and demand are growth, not noise. The fix, proposed the way
agencies book and publish, waits on Jerus: docs/studies/GDV1.md.

### 0.9.358 — CUR2, the city's starting currency — 2026-12-18, ready, see docs/queue/CUR2-notes.md
Pick a place on Earth and the city starts with its own version of the
country's money at the latest rate in the game. Bogotá starts in pesos.
Move the city and the money follows until you edit it. Set the number
of local units per US dollar, pick another currency under More options,
or click Dollar 1:1. A generated world starts at one to one. Changing
the rate scales local prices, wages and balances together. It leaves
the city's land, supplies and US dollars alone.
Cost at the gate: on box: month 14.22 yardsticks (main 13.87, +2.5%), +0.4% at matched load (main scaled to 14.17, the yardstick 6.29 ms against 5.88), 89.4 ms (main 81.6, +9.6%), at 3849646 people, 25 sectors, 449 home-market rows; 315 harnesses, 31.8 s a harness (main 31.8, +0.2%), 10021 s summed, 2938 s wall. The conversion runs once at founding. A reform date uses the factor since founding. No new monthly pass or harness. The currency cases share OpeningPoliciesCheck's section 10 window and NewGameCheck's snapshot and scratch files. Five opening comparisons reuse one city and one reference instead of building five pairs or playing years. The merged run took 299 s on the box for 14 named checks, including the automatic reform cases and the save twin at 49. No assertion was cut.

### 0.9.357 — LST1, sale listings in a long city — 2026-12-18, ready, see docs/queue/LST1-notes.md
The housing market now looks up each class's asking prices in order.
Once a buyer has found the cheapest offers it can finance up to the
existing limit, it can skip the rest. Each seller keeps the same
prices, debts and place in line. In a city with 16,000 people and
114,000 unsold rows, the month fell from 192 to 108 ms of CPU time.
Sales and prices matched throughout the replay. All eight files of
the default playtest trace were byte-identical. The same checks now
count prices tested, check which offer wins a tie and verify loan
balances after partial sales. A partial sale also releases the
records used to settle it.
Cost at the gate: on box: month 13.87 yardsticks (main 13.86, +0.1%), +1.7% at matched load (main scaled to 13.64, the yardstick 5.88 ms against 6.19), 81.6 ms (main 85.8, -4.9%), at 3849646 people, 25 sectors, 449 home-market rows; 315 harnesses, 31.8 s a harness (main 32.1, -1.0%), 10004 s summed, 2184 s wall.

### 0.9.356 — SCH1, schooling and jobs in a 1900 city — 2026-12-12, ready, see docs/queue/SCH1-notes.md
A new city starts in 1900 with 200 elementary, 200 middle and 200 high school seats. Attendance still follows the year. A works now hires hands trained on the job for its older machinery and asks for more diploma holders as it fits new tools. In buildings without equipment, diploma requirements rise with historical high school completion. The founding screen opens every new city with the equipment of 1900. Existing cities founded with all equipment fitted can still load. Building orders include the crew, equipment deliveries and supplier costs for the quantity chosen. A mechanised farm can sell the crops its horses used to eat.
Cost at the gate: on box: month 13.86 yardsticks (main 13.18, +5.2%), +5.7% at matched load (main scaled to 13.11, the yardstick 6.19 ms against 6.30), 85.8 ms (main 83.0, +3.4%), at 3849646 people, 25 sectors, 449 home-market rows; 315 harnesses, 32.1 s a harness (main 31.6, +1.6%), 10102 s summed, 2754 s wall; over the margin, explained under ## cost (rise 1.06 yardsticks, content 1.54 yardsticks). rise: 1.06 yardsticks — direct model-thread CPU on the gate box over LongPlaytest months 2000–2399. At matched load RLY1 takes 12.565 yardsticks per month and repaired SCH1 takes 13.625. The same SCH1 city before the repairs took 15.132. content: 1.54 yardsticks — the buyer search reaches 269,579 eligible offers a month against RLY1's 147,354. Applying RLY1's cost per reached offer to the additional volume gives 1.536 yardsticks. The whole home market takes 1.675 more on the direct clock, and the rest of the month takes 0.615 less. The paired runs and four native-city controls are in the December 18 cost section of SCH1-notes.md.

### 0.9.355 — LND1-B, the land office on the main map — 2026-12-17, ready, see docs/queue/LND1-B-notes.md
Opening the Land office now turns free-pick buying tools on immediately over the main map beside the panel, removing the separate map page, hero canvas, numbered hatched offers, NEW tags, and every house comparison. Three "Pick it for me" quick picks offer compact patches of the cheapest dry land joined to the city, laid on the map to adjust before buying; room left is measured in buildable dry land area and share built, with detailed figures folded under "Prices and every number" and inline funding kept for BRW1. Map layers (Resources, Borders, Nations, Trade routes) move under the bottom-right layers button on every page, and the Land office follows the Few words rule.
Cost at the gate: on box: month 13.18 yardsticks (main 12.90, +2.2%), -0.2% at matched load (main scaled to 13.21, the yardstick 6.30 ms against 5.85), 83.0 ms (main 75.5, +9.9%), at 3583081 people, 25 sectors, 368 home-market rows; 312 harnesses, 31.6 s a harness (main 31.7, -0.4%), 9847 s summed, 2395 s wall. model: surgical REV-LND1-B fixes only (Game.buyLandParcels draft hold during multi-parcel buys, LandMarket.holdDrafts, LandManager.getLinkedBuildableDrySqFt getter); LongPlaytest default trace byte-identical to origin/main (4,992,216 people at m2405); no save changes. no new harness; LandCheck §33 and REV-LND1-B checks added across PanelPagesCheck, MapWaitCheck, MapHooksCheck, NeedsBarCheck, FundingPageCheck; tools/pick.sh reports ALL (327 harnesses) -> dry run on gatebox after REV-LND1-B round 3 SHIP.

### 0.9.354 — GLB1-B, founding and the starting policies on the globe — 2026-12-17, ready, see docs/queue/GLB1-B-notes.md
Founding a city is two steps in a panel beside the main screen's globe, which carries into it: step 1 is where (search a place, Random, or click land on the globe, zoomed by the wheel or its + and -), the name and the starting money, the rest under More options.
Step 2, Starting policies: Pensions, EI and Food assistance, each None, Lean or Generous (None to start); Off every wage shows what comes off every wage, Fine-tune opens the five dials, and EI's tooltips say its insured maximum and twelve months.
The city is founded at Start the city, which dives into the spot, as step 1 showed it (step 2 and the dive hold the place; no city is founded behind the quit question); Back or Esc goes from step 2 to step 1 with everything kept; Enter is Next, then Start.
The popup of promises after founding is gone, with its sector subsidies (set on the Policy tab, as before) and the first city's "Use the defaults": all on None founds the city "Start as it stands" founded, save for save.
The tutorial founds from step 1, with no starting policies.
Every step fits a 1280 x 720 window without scrolling, with almost no small text: what the lines said is in the tooltips.
Cost at the gate: on box: month 12.90 yardsticks (main 13.01, -0.8%), -0.7% at matched load (main scaled to 12.99, the yardstick 5.85 ms against 5.89), 75.5 ms (main 76.6, -1.4%), at 3583081 people, 25 sectors, 368 home-market rows; 312 harnesses, 31.7 s a harness (main 31.4, +1.0%), 9891 s summed, 2809 s wall; ## cost says the model is untouched, and it is not (src/main/java/ham/citybuildersim/Currency.java). model: untouched - nothing a month runs changed (outside ui/ the diff is three harnesses, FirstHour's removed DEFAULTS words and Currency.nameProblem's sentence); the default trace is unchanged, the same save as main's at months 1, 3 and 13 (no ensemble). Suite on the box after REV-GLB1-B round 1: OpeningPoliciesCheck 236.0 s (about 132-150 on main; its sections 10-12 are the review's: the place held, the keys and redraw, the globe), FirstHourCheck 204.7 s (183.0 at SVS1), UiSteadyCheck 255.5 s (its page walk now draws step 2).

### 0.9.353 — RLY1, the railway sidings' slowdown — 2026-12-17, ready, see docs/queue/RLY1-notes.md
Large cities with a railway run their months faster again. Each time the railway was laid, the map looked for a siding to every works the main line could not reach, plot by plot along hundreds of ways, and almost always found none; in a city of 3.4 million people that search took more than a fifth of the month (22%), and the map as a whole 29%.
The search now looks first where each way was blocked the last time, and walks a way again only where that plot has opened. The sidings laid are exactly the ones laid before, and the played city is the same to the byte.
In the long test city of three and a half million people the month costs 11% less (14.27 to 12.66 yardsticks), and the map's cost no longer grows faster than the city.
Cost at the gate: on box: month 13.01 yardsticks (main 14.37, -9.5%), -8.1% at matched load (main scaled to 14.15, the yardstick 5.89 ms against 6.18), 76.6 ms (main 88.8, -13.7%), at 3583081 people, 25 sectors, 368 home-market rows; 312 harnesses, 31.4 s a harness (main 31.6, -0.6%), 9789 s summed, 2138 s wall. The month falls; nothing is added. On the box, LongPlaytest's default run on both trees back to back (main c98b6f1b9, then RLY1 e7f906399; the same city, 3,583,081 people at month 2405): months 2000 to 2400 from 14.27 to 12.66 yardsticks a month (-1.61, -11.3%), 85.5 to 70.4 ms of CPU a month (yardstick 5.99 and 5.56 ms). On the laptop (main 419189551 and cf7d1c637, its own city to 4,992,216 people, both runs traced alike): JFR on the model thread, Game.reconcileMap from 3,045 of 12,036 samples (25.3%) to 839 of 8,703 (9.6%), CityRuns.laySidings from 2,281 to 139; the map's CPU in months 2200 to 2300 from 187.0 to 24.4 ms a month, level with months 1900 to 2000 (32.2 ms) though the city grew x1.7 in people and x2.3 in buildings; the laptop's yardsticks 28.40 to 25.27, under different loads (the yardstick 19.14 and 11.33 ms), so the box's pair is the measure. Main's untraced laptop run, the changelog's figure: in months 2200 to 2300 the sidings 111.9 of a 510.9 ms month (21.9%), the map 146.3 ms (28.6%). The siding searches' answers are main's to the bit (a hash of all 3,075), and the default trace is byte-identical, so no ensemble.

### 0.9.352 — SVS1, save safety before the launch — 2026-12-17, ready, see docs/queue/SVS1-notes.md
Only one copy of the game can use the saved cities at a time; a second copy says so and opens nothing for writing.
Every save waits its turn whole: a later save to the same slot no longer replaces an earlier one, its notice or its callback.
Quit and closing the window stay open when the city could not be saved: Cancel, Try again or Quit without saving. A refusal no retry mends (a month that failed) says what is not saved and has no Try again.
Quit, closing the window, New city, Load and keeping the autosave never freeze while a save is written: "Saving <city>..." comes up with Cancel, and Quit without saving for an exit.
A save to a numbered slot that fails while the game is quitting is shown before it closes, and still shown if the quit is cancelled. One whose city was written but not its history says the city was saved without it.
Loading the autosave over a city in play asks first, offering to save that city to an empty slot; a slot filled since is left untouched and nothing is loaded.
The autosave never writes over a different city put in its place by another program or an older version; the autosaves pause with a notice instead.
After a failed autosave the status says so instead of "This city is autosaved."
New city and Load autosave the city in play first, then ask before another city's autosaves replace a city whose only copy is the autosave, offering an empty slot.
A month that fails stops the clock and pauses the autosaves, so it never replaces the last good one.
Checked first on 0.9.345: SAVE1 had already closed a refused load replacing the city in play, a crash between a city and its history, and a retry consuming the backup.
Cost at the gate: on box: month 14.37 yardsticks (main 14.13, +1.7%), +1.8% at matched load (main scaled to 14.12, the yardstick 6.18 ms against 6.20), 88.8 ms (main 87.6, +1.4%), at 3583081 people, 25 sectors, 368 home-market rows; 312 harnesses, 31.6 s a harness (main 31.4, +0.6%), 9851 s summed, 2329 s wall. The month runs one null check (a test seam) and a try block more; each autosave reads slot 0's header under its lock, and a save of a slot that has a backup copies its three backup files once more; nothing it computes changes, and the default trace is unchanged (no ensemble). SaveSafetyCheck is new: 154 assertions, 12.2 s on the box after review round 2 (180-192 s on the loaded laptop after round 1). FirstHourCheck's new section 11: 13.2 s on the box, and section 12 one window start more. The restated fixtures: SaveSlotCheck about 13 laptop seconds more, SaveCompatibilityCheck's deferred-map section 30.6 laptop seconds, ReplayCheck 0.3 s. The whole suite on the box: 2439 s wall (LND1-A's gate 2468 s). Nothing was replaced: every other save harness proves SAVE1's machinery this batch builds on. Pick is ALL (Game.java, simulation scope); review covers saves, threading and UserInterface.

### 0.9.351 — MKT1, the city's borrowing rate at month end — 2026-12-17, ready, see docs/queue/MKT1-notes.md
The city prices its debt after settlement. Reading a quote leaves
the rate alone. The preview shows the rate and rating after the sale.
In the default playtest the month 78 overdraft raised the rate from
5.9907% to 6.0657%. Reloading keeps fares and deductions already
collected. Cutting wage tax to zero still settles the last levy.
Currency reform converts earlier bills, grants and investment
decisions. Small prices stay visible. Payment checks, loan minimums
and money controls follow the new unit. A rollover that raises
nothing books no new debt. A partial buyback leaves the balance
owing. Saves now need format 69 to keep the full receipts. Older
files stay untouched. The refusal names the build that opens them.
Cost at the gate: on box: month 14.13 yardsticks (main 12.22, +15.6%), +15.8% at matched load (main scaled to 12.20, the yardstick 6.20 ms against 6.24), 87.6 ms (main 76.2, +15.0%), at 3583081 people, 25 sectors, 368 home-market rows; 311 harnesses, 31.4 s a harness (main 30.0, +4.7%), 9764 s summed, 2728 s wall; over the margin, explained under ## cost (rise 1.71 yardsticks, content 2.14 yardsticks). rise: 1.71 yardsticks content: 2.14 yardsticks Timing Game.reconcileMap on both trees in months 2000–2399 gave 5.76% of model CPU on main and 20.39% on MKT1. At matched gate costs that is 0.71 and 2.85 yardsticks. Railway siding requests rose from 4,543 to 8,518. The rest of the month fell by 0.43 yardsticks. One closing calculation replaces repeated pricing in previews. The loader reuses the validated city. SaveFileCheck compares 115 policy changes through settlement. DenominationCheck tests five issues, a short rollover, partial retirement and small payments before and after reform. FundLedgerCheck trades a small bond. MoneyWordsCheck parses the sources once and tests bad examples separately. It also checks orders, dials and receipts. No new harness or timing allowance.

### 0.9.350 — LND1-A, land receipts that count water, and the best N that stops at dry ground — 2026-12-16, ready, see docs/queue/LND1-A-notes.md
Land purchase receipts and their log notes now report dry ground and water
separately, plus any ice on polar plots, instead of measuring dry ground alone:
a water plot no longer reads "Bought 0 m²", multi-plot totals include both dry
ground and water, and zero-priced bare-ice plots buy and log cleanly. "Buy the
best N" (Game.nextLandParcels) now stops at offers with dry ground; the stepper,
button label, exact single-offer price, ground bar, room line and BEST VALUE
badge reflect only dry offers, while a shelf without dry ground tells the player
to pick directly. Land funding drops bought plots and never issues debt for
missing ones. Monthly decisions, transactions and saves are unchanged
(LongPlaytest's 2,400-month trace is byte-identical across all eight CSVs).
Cost at the gate: on box: month 12.22 yardsticks (main 13.20, -7.4%), -1.4% at matched load (main scaled to 12.39, the yardstick 6.24 ms against 7.59), 76.2 ms (main 100.2, -24.0%), at 2651661 people, 25 sectors, 823 home-market rows; 311 harnesses, 30.0 s a harness (main 29.1, +3.1%), 9330 s summed, 2468 s wall; ## cost says the model is untouched, and it is not (src/main/java/ham/citybuildersim/Game.java). model: untouched. Game.landAreaWords() formats receipts only when a plot is bought (LongPlaytest's 2,400-month trace is byte-identical across all eight CSVs). Game.nextLandParcels() is read only by LandScreen and test benches. LandCheck section 32 and FundingPageCheck section 5 add the red-before/green-after checks (LandCheck ~20–34 s on gatebox). No new harness.

### 0.9.349 — WIN1, the game window's minimum size, 1280x720 — 2026-12-16, ready, see docs/queue/WIN1-notes.md
The game's window now shrinks no smaller than 1280 x 720 (a 1080p screen at
150%), or the screen's own size where the screen is smaller; it was 960 x 540
(Jerus, 2026-12-16: "Yes, 1280×720"). The checks test that size instead: every
bench window below it is held at it, so FirstHourCheck's, LaunchNoteCheck's,
PolicyPagesCheck's, MoneyPagesCheck's, ConsoleBench's, KeptCheck's and
PanelPagesCheck's small windows move to 1280 x 720 or above, and the tour's
scroll-in fixture moves onto a screen smaller than the least. At that size the
docked household books' "What they have and owe" heading ran over its first
row, on main too: its pictogram now stands beside the words, and the column
counts the heading's lines. Display only: the month, the saves and
LongPlaytest's trace are unchanged.

### 0.9.348 — GLB1-A, Saved cities on the globe — 2026-12-16, ready, see docs/queue/GLB1-A-notes.md
Turn the globe on the main screen and pick a city to see it at night,
play the latest save or open an older one. Load a city also lists cities
on generated worlds. The picture lives beside the save. An older save
works without one. Esc opens a small menu over the paused city. Press
the film button to record, the red square to stop. Recordings appear at
the foot of the main screen. Main menu keeps the city. Quit to desktop
asks before closing. Founding and the tutorial keep their starting choices.
Cost at the gate: on box: month 13.20 yardsticks (main 12.21, +8.1%), +2.2% at matched load (main scaled to 12.92, the yardstick 7.59 ms against 6.36), 100.2 ms (main 77.7, +29.0%), at 2651661 people, 25 sectors, 823 home-market rows; 311 harnesses, 29.1 s a harness (main 30.4, -4.4%), 9049 s summed, 2344 s wall. The picture uses the existing stamp on the save job. The calendar and founding rules stay the same. SaveSlotCheck reuses the autosave floor test. FirstHourCheck reuses the cold window and scratch slots. Synchronous menu opens save 50 ms each by waiting only for layout. The pin waits for its own file and button. The lock assertions reuse its autosave and picture. No new harness.

### 0.9.347 — SIGN1, a signed Windows build — 2026-12-16, ready, see docs/queue/SIGN1-notes.md
JavaFX's DLLs now ship inside the game's runtime: Build EXE.bat links JavaFX
from OpenJFX's pinned jmods, so nothing unpacks into .openjfx\cache at the
first start (main's build wrote 55 DLLs there), and the window shows about a
second sooner on the laptop. The image grows from 586.3 to 605.9 MB, the zip
from 510.7 to 516.8 MB. The build signs every unsigned exe and dll with Azure
Artifact Signing through signtool, its settings in a file outside the
repository; without that file it prints one skipped line and goes on. A check
after it lists every exe and dll without a signature and stops a build that
should have signed them: 12 of 127 today, the launcher and JavaFX's own DLLs.

### 0.9.346 — WRD1-A, plain words in Policy, Finances and Bank — 2026-12-16, ready, see docs/queue/WRD1-A-notes.md
Policy names the minimum wage and explains the wage ranges and job
counts. Transfers replaces Promises on the tab and its links.
Finances separates issued debt from overdrafts and central bank
advances. The console counts issues even when the city owes money
without an outstanding bill or bond. Bank explains how capital limits
lending, which loans count and what the city pays to reopen a failed
bank. The first panels in the quick start went from 110 words to 100
in Policy, 101 to 83 in Finances and 127 to 93 in Bank.
Cost at the gate: on box: month 12.21 yardsticks (main 11.84, +3.1%), +2.1% at matched load (main scaled to 11.96, the yardstick 6.36 ms against 6.17), 77.7 ms (main 73.1, +6.3%), at 2651661 people, 25 sectors, 823 home-market rows; 311 harnesses, 30.4 s a harness (main 30.6, -0.5%), 9467 s summed, 2269 s wall. The model files supply labels and explanations. Monthly decisions, transactions, currency units and the save format are unchanged.

### 0.9.345 — SAVE1, cities carry forward from launch — 2026-12-16, ready, see docs/queue/SAVE1-notes.md
Cities from launch carry forward through explicit converters, with originals kept before overwriting.
Restoration validates the active catalogue before changing the city; repeated loads replace stacks.
Read-only copies open for Save As. Streamed loads and headers use less memory; fixtures stay out of player jars.
Whole save jobs serialize, and factual partial-write warnings stay separate from refused attempts.
Redirected folders and aliases work; saved generations identify divergent play before writing.
Complete matching pairs take priority, and honest old saves retain their earlier graphs.
Proven prefixes stay exact without inventing missing flows; financial years count actual recorded dates.
City, map and history retain one recoverable backup generation; unavailable backups stay untouched while the city saves.
Earlier unproven graphs stay labelled and reachable, outside live graphs and economic decisions.
Replay follows its shown checkpoint; continuing the latest city creates no redundant full-history archive.
Warnings settle on full disk-pair proof. Bounded maps retain dated layouts; warm map reads leave land measurement to the month or save.
Cost at the gate: on box: month 11.84 yardsticks (main 12.43, -4.7%), -2.7% at matched load (main scaled to 12.17, the yardstick 6.17 ms against 6.60), 73.1 ms (main 82.0, -10.9%), at 2651661 people, 25 sectors, 823 home-market rows; 311 harnesses, 30.6 s a harness (main 28.4, +7.7%), 9512 s summed, 2582 s wall. Loaded-history recovery can change economic decisions, so no untouched-model exemption. SAVE1's real-save fixtures (interrupted writes, a malformed backup, exact reopens) exceed the brief's 3,600-second budget, with no cut found that keeps what they prove. Publisher self-tests on the box: ship-selftest 274 of 274, save-fixtures 14 of 14. Format and floor 68, launch pin 0; WD1's 69 is not on main, and a 68-to-69 converter is owed only if 68 is the distributed launch floor. Evidence in the notes.

### 0.9.344 — CUR1, the moneys reform themselves — 2026-12-13, ready, see docs/queue/CUR1-notes.md
Every 150 years from the founding (January 2050 for a 1900 city), every money whose prices have risen tenfold or more drops the
whole powers of ten of the rise: the city's own (the reform button's reformCurrency, in one step), the US dollar and every nation's
money, so prices read again as they did at the founding. A Settings switch ("Moneys reform themselves", on, kept with the city) and
one inbox notice; the button and its preview unchanged. A nation's money past a thousand times between dates drops early, silently
(Historical: ZWN 17 zeros from 2006, VES 14, TRY, GHS and 26 more, as they really did). Units only: one city played with the reform
and without agrees to a billionth through the year after the date (LongPlaytest's twins), and the 80 passes. Fixed on the way, in
any reform: figures left in the old money (the transit fare, gold's mint price, the homes' power tariff, the treasury's close and
advances, the smallest issue's floor, logs, reports and pages); a press or a draft from before a reform is refused or reset with one
line, never spent in the new money; and decisions that turned on a rounding residue (the bank's buyback, a bond sold whole, a sale's
cents, the share book's one price, a household's leftover budget) now measure it against its source, so a reform changes none.
Cost at the gate: on box: month 12.43 yardsticks (main 13.44, -7.5%), -9.7% at matched load (main scaled to 13.77, the yardstick 6.60 ms against 6.12), 82.0 ms (main 82.2, -0.2%), at 2651661 people, 25 sectors, 823 home-market rows; 310 harnesses, 28.4 s a harness (main 27.3, +4.1%), 8801 s summed, 2496 s wall.

### 0.9.343 — HHS2, Food help and net worth in Household money — 2026-12-15, ready, see docs/queue/HHS2-notes.md
People > Household money counts each household’s paid food voucher in
Left over and Months of cover. Food help has its own line, separate from
EI. The books also count board received, investment income and deposit
interest. Each household and its tier now use the pay and bills settled
for those households, including payroll premiums, loans and ownership
costs. Every number shows small repayments and credits even below $0.50.
Saving keeps the breakdown of bills, investment returns and savings
movements. Pension contributions show the rate charged that month.
Older saves show net income and total bills and flag the missing detail
until the next settlement.
Switch the table to Net worth to compare savings and investments
after card and student debt. Every household shows the weighted average
for that pay tier. Select a household to see income, costs, the balance
and net worth on The month. Open Every number for the full statement,
including individual fees and savings transactions.
Cost at the gate: on box: month 13.44 yardsticks (main 13.87, -3.1%), +1.9% at matched load (main scaled to 13.19, the yardstick 6.12 ms against 7.16), 82.2 ms (main 99.3, -17.2%), at 3381568 people, 25 sectors, 558 home-market rows; 309 harnesses, 27.3 s a harness (main 27.9, -2.1%), 8431 s summed, 2268 s wall.

### 0.9.342 — TXS2, Policy > Taxes, a cleaner page — 2026-12-15, ready, see docs/queue/TXS2-notes.md
Each tax now has a slider and step buttons beside its monthly revenue.
All three moves profit, sales and wage tax by one step and keeps their
differences. Select its name to set a single rate. By sector and By pay band
open the individual dials. Everyone sets the city rate, marked by a tick
on each dial. Reset returns a payer to that rate. Select a name or amount
for the estimated tax and budget changes. Sales shows refunds on its row.
The page separates last month's receipts from estimates at the rates shown.
Pay band amounts and the count of bands with tax change as you drag.
The tax note explains how the four taxes add up with the others on Revenue.
Fuel duty, port dues, capital gains and farmland share one expandable row.
The panel and its dock fit at 960 × 540. Tax rules are unchanged.

### 0.9.341 — WRD1-A1, plain words on the opening screens — 2026-12-15, ready, see docs/queue/WRD1-A1-notes.md
The eight tutorial cards use 200 words, down from 252. They name the
Build and Policy controls and explain automatic repayments. The launch
note keeps the demo limit and save warning. Alerts name their figures
and destinations. The map and tutorial say when the bank is missing or
has failed. Build shows the selected order’s cash shortfall and explains
how bills can use bond proceeds. Infrastructure’s “Output or staffing”
filter explains which test applies to each building. The map fits at
960 × 540 and the Finances and Bank links reach their cards at that size.
Long labels fit on the private building card, the Borrow ticket and
Household money. WRD1-A continues with Finances, Bank and Policy.
Cost at the gate: on box: month 13.87 yardsticks (main 13.68, +1.4%), -2.9% at matched load (main scaled to 14.28, the yardstick 7.16 ms against 6.26), 99.3 ms (main 85.6, +16.0%), at 3381568 people, 25 sectors, 558 home-market rows; 309 harnesses, 27.9 s a harness (main 27.8, +0.4%), 8613 s summed, 2175 s wall. The gate counts Alerts, FirstHour and FirstGoal as simulation files. They supply the displayed words. The monthly decisions, transactions and save format are unchanged. The checks also press the Finances and Bank controls at two window sizes.

### 0.9.340 — WGB1, Policy > Wages, the borrowing card's credit line and the taxes' together row — 2026-12-14, ready, see docs/queue/WGB1-notes.md
The names under the wage line and Credit's bank rules never overlap: a name with no room goes in its
tick's or its zone's tooltip, which the mouse reaches under the dial's knob. The floor's card shows
what the floor does next month as the month works it out: who is paid under it today, their pay next
month and the payroll. Under the tie to the average wage the knob stands at the floor the month will
set; where the setting and next month's floor differ, each figure says which it is. The count of
workers at the floor names its limit, up to 2% above the set minimum. Below that it shows where
wages walk to in a year. On the borrowing cards, the credit line compares the yield with the same
paper at the same months left with nothing asked, so the term is no longer the cost of asking; it
gives what the term adds, names a shorter term only when the card offers a cheaper one, and says
when to ask for less. With the three income taxes apart, - and + on the together row move each one a
step, keep the gaps and stop at an end. Display only.
Cost at the gate: on box: month 13.68 yardsticks (main 13.61, +0.5%), +1.8% at matched load (main scaled to 13.43, the yardstick 6.26 ms against 6.52), 85.6 ms (main 88.7, -3.5%), at 3381568 people, 25 sectors, 558 home-market rows; 309 harnesses, 27.8 s a harness (main 28.0, -0.7%), 8581 s summed, 2082 s wall. model: the month is untouched. LabourMarket's month calls new functions of its own figures (marketTarget, wageStep, floorSetAt, tieShareSetAt, floorStruck, livingTargetAt, costOfLivingNext, floorIndexedAt), the same expressions in the same order. Game's strikeTheFloor() is startOfMonthUpdate's last lines, extracted. Game gains three readers: rateAskingNothing() and askBaseline(), called only when a borrowing card is drawn, and costOfLivingNext(), called only by the Wages page. PolicyPreview gains floorHoldAt(), called only by the Wages page. FundingPageCheck's new section 8 reads section 1's pages and builds no town of its own (33 s on the box with it). PolicyPagesCheck adds the names' layouts and the together row's presses (270 s on the box). PolicyPreviewCheck plays one month on each of three copies of the played city, through a scratch save, and runs the month's labour by hand on three more (about 35 s on the laptop in all). No new harness.

### 0.9.339 — FWR1, the fund's warrants on the bank — 2026-12-14, ready, see docs/queue/FWR1-notes.md
Jerus's city said "The government holds 194329910.9 years of its
revenue": the warrants that came with the bank's preferred were written
at the floor quote on trillions of shares of a bank with thousands, and
the buyback, the fund's transfer and the exercise moved that money. Now
one figure values them everywhere: diluted, on the bank's shares as they
stand, at the city's mark. They reach at most a fifth of the bank's
shares, kept through every split, retirement and exercise, so all the city
holds in its bank is worth no more than the bank, at any price. The
buyback pays at most that figure, never a stale quote, and its offering
sells at the same mark; an exercise issues the shares a cash exercise at
the strike nets, every block due together, the share price falls to
match, and resting orders stay as placed. An older save, once, at its
load: warrants past the fifth cut, the fund's pending transfer reduced to
10% of what it held at load and had paid, one letter saying what was done
and on what figures, and every letter on the bank's price written again,
a wealth band near its bound kept; his slot
2 now reads "Owes 7.6 years of its revenue". An offer with no warrants
says why.
Cost at the gate: on box: month 13.61 yardsticks (main 13.52, +0.7%), -0.1% at matched load (main scaled to 13.62, the yardstick 6.52 ms against 6.37), 88.7 ms (main 86.1, +3.0%), at 3381568 people, 25 sectors, 558 home-market rows; 309 harnesses, 28.0 s a harness (main 28.1, -0.6%), 8640 s summed, 2472 s wall. Month: the same work; the warrants' value adds a dilution factor to the loop over the blocks it already ran, the desk's own-share bid one sum over them a fill, an exercise once at expiry; a load caps the fund's pending transfer in one sum. Suite: FundCheck's 4b, Jerus's test after every event with its loads, re-saves and six plays, costs 5.6 s of FundCheck's 80 s on the laptop under load at delta 3 (3.2 s of 58 at delta 2); FundCheck is 24 s on the box (19 s at delta 3: delta 4's three more saves and loads), 4b about 2 s of it; section 5's twin cities about half a second. It replaces nothing, 9e's 240 months being RB1's fixed point. No new harness or timing allowance.

### 0.9.338 — TOUR2, the tutorial in eight cards — 2026-12-13, ready, see docs/queue/TOUR2-notes.md
The tutorial is eight short cards where it had eighteen stops: build, investors, automatic
building, borrow, rules, warnings, the rest of the rail, go. Each has an icon, a title, a
sentence or two, chips and dots, beside its control, and never over the ring's middle in a small
window. Automatic building's card has the real
switch, marked RECOMMENDED, off until the player turns it on. The thirteen rail stops are one
card. "Start the city" starts the clock; a × or Esc leaves at any card. Replayed, it leaves
every page as it was. A held key or a double-click acts only on the screen it began on, a
right-click not at all. Tutorial is a row of the menu; with no save file the start screen
opens on "Start with the tutorial", big and blue, into card 1. Where the game differs from
Jerus's pictures: Lending rules for Interest rate, police among the six, the switch as it
stands, a ×, the city's own figures (in the notes). The window shrinks no smaller than
960 x 540, or the screen where that is smaller, on whichever screen it is. No save change.
Cost at the gate: on box: month 13.52 yardsticks (main 13.14, +2.9%), +2.2% at matched load (main scaled to 13.23, the yardstick 6.37 ms against 6.24), 86.1 ms (main 82.0, +5.0%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 28.1 s a harness (main 27.9, +0.9%), 8694 s summed, 2061 s wall. Display only. No simulation and no played months were added to the month. FirstHourCheck's section 5 walks eight cards at two sizes where it walked eighteen stops; the switch's four windows are one. Section 8, the input fence's table (30 s on the box), replaced section 4's held-key offer windows, section 5's Enter and Right windows and the switch's double-click, and FirstHourBench leaves a press 50 ms before its settle, not 150. The start screen's three folders share one window; DemoCapCheck 6 walks the tutorial at the cap. Gate box, on main 534be608f: FirstHourCheck 192 s on main, 159 s here; with section 9 (the fence reads the window, one window, replacing nothing: the switch's fold and the 50 ms press paid for it), 152 s on 22af66062, the box quiet; with section 10 (the fence's two rules, one fixture to each of review 5's eight, on section 9's window: 10 s of it on the laptop, replacing nothing, the harness still 26 s under main's), 166 s on the box beside CUR1's two checks; with review 7's corner (the tour replayed to its last card: section 9 19 s to 30 s on the laptop, replacing nothing), 186 s on the box beside CUR1's and MKT1's four checks, on 0.9.336; review 8 took the replay out for eight clicks on the ring's line and corners (section 9 25 s on the laptop), 178 s on the box beside 26 picked checks; review 10's walk in resizedWalk (the least window and three more, automatic building off and on, 64 cards pressed by coordinates: 8 s on the laptop, replacing review 9's four-window walk of about 19 s; review 11's checks of the window's least, a table and a stage of their own, add milliseconds; review 12's steps apart, a pulse each, leave smallWindows at 7.9 s on the laptop). Laptop on main 89589fa9c: DemoCapCheck 115 s on main, 117 s here. No harness added.

### 0.9.337 — HHS1, a household's books in a side screen — 2026-12-13, ready, see docs/queue/HHS1-notes.md
People > Household money: a click on a household opens its books in a wide card docked beside the panel, from
the panel to the Needs column. The list stays where it was scrolled, with the open cell outlined. Another
household swaps the books; the same one again or the × closes them. Families, the retired, those outside the
families and a tier's head all open there.

A family's card is four figures, then the month as a flow or a statement, then three columns: this month, what
they have and owe, and where it goes. A student loan, and money abroad, the city's paper and business bonds,
each stand under their own head, under whichever column is shortest. The switch of the flow and the statement
stands on the title's line. The retired and those outside the families have the four figures and the columns:
their ledger keeps no statement of the month. A tier's head has the month alone: a tier keeps no ledger of its
own. Lines at nothing are named in one line, and a holding worth under a dollar here keeps its line and its face.
No line nets what was put by against what was drawn: the model keeps no such figure. "Worth, all debts off" is
the model's financialAssets() less the cards and the student loan, in Wide too. A month that leaves any kind
short says by how much, with the months of savings behind it: a family's and the retired's are their matrix
cell's, everyone else's against a full basket.

At 1536 x 958 an ordinary family's books are one frame on either half: savings, a card balance, a student
loan being repaid, shares, seven fee parts, a plan held to what they could pay for. So are a well-off family's,
with money abroad, paper and bonds besides. A ledger with every line at once (all eight fee parts too) scrolls
at 958. At 1536 x 864 the room is 598 px. That family's card scrolls there on either half (651 px on the
statement, the shorter), and the scroller stops above the console. A family with fewer lines in its flow draws
the flow shorter, from the room, and fits. The card follows the window's width and height while the clock stands.

The basket says its true sources, in Wide too:
- the full basket is the basket;
- "wanted" is the plan before money;
- "planned" is what they could pay for, named "Planned, capped" where that held it below the want;
- the baskets got at the sale are a line;
- the shops' figure is a head's share of the city's, and says so.

A month that cost more than came in says so in the flow, without naming what paid for it. Display only.
Cost at the gate: on box: month 13.14 yardsticks (main 13.15, -0.1%), -0.5% at matched load (main scaled to 13.20, the yardstick 6.24 ms against 6.16), 82.0 ms (main 81.0, +1.2%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.9 s a harness (main 28.0, -0.3%), 8619 s summed, 2070 s wall. model: display getters alone, for the books (REV-HHS1 delta 2's 1): HouseholdAccounts' Statement.takeHome(), wageTaxOf(), contributionsOf() and rowWageTaxRate(); HouseholdBalance's shareValue(), sharesValue(), stakeIn(), abroadValue(), paperValue(), bondsValue() and studentMonthsToRun(); and HouseholdBooks, a new view model beside Household that puts the getters together for the books' shares, months owed, gap, worth, shortfall and months of cover (REV-HHS1 delta 3's 1, REV-HHS1-c 1). The month calls none of them, and no line it runs changes: financialAssets() is byte-identical to main's. tools/cost.sh counts these files as the model's all the same. Suite: PanelPagesCheck 12b (new, 5.7 s laptop) replaces section 12's panel passes over the books, now the dock's (6.65 s: four cells, the tier's click, the outside kinds; Wide still reads them all), about 0.9 s less. 12c (new, REV-HHS1) draws the fullest ledger at two windows on both halves: 3.8 s on the box, 4.3 s on the laptop. 12d (new, REV-HHS1 delta 2) draws an ordinary family at 958 and 864 on both halves, the window narrowed at 1400, a well-off family at 958 on both halves, the retired's and the students' short months, and (REV-HHS1-c round 2) a month the exchange rate moves and two months whose rows come and go: 8.7 s on the laptop, added - the reviews asked for exactly these, and no other section draws them. KeptCheck: section 114 adds the household's books (one PanelBench frame, one month). UX20's panel case moved there with every comparison it made (cell and tier, 4 months each half, fresh draws, switch, camera): 18.1 s on the box. That is about what it cost on KeptBench. UX20's panel case keeps one month of the list with the cell open and outlined, against a page built new (REV-HHS1-c 5). ui/PageDock: a docked page may hand show() a redraw, run when the window's width or height moves (REV-HHS1-c 4); the books are the only page that does.

### 0.9.336 — TXS1-B, a plain way to each tax — 2026-12-14, ready, see docs/queue/TXS1-B-notes.md
Jerus: "notice how hard and unintuitive it is to manage a specific tax", and the
side screen he liked was found "purely by accident". Policy > Taxes now has YOUR
TAXES: a row for each of Profit, Sales, Wage and Property with what it took last
month, its rate with a step down and up, and "By sector ›" ("By pay band ›" on
Wage); the row or its button opens Who pays on that tax, and stays marked while it
is open. "Profit, sales and wage together" is the last row, in place of Unlink and
Link. Who pays starts with the tax's city rate, so one tax is managed in one
place, and what is staged on either goes with you between them. A sector's own
rate, opened under its row, reads as the rate it pays - "15.00% → 14.50%", "0.50
points under the city's 15.00%", with "Back to the city's rate" - and the tray's
chip says "Construction's profit tax 15.00% → 14.50%". What it keeps is still its
move off the city's rate; its dial stops where that rate reaches 0%. Display
only: no rule, figure, saved field or save format moves.

Departures from his picture (the picture is the start, not law):
- The dock's head is the page's path, "Taxes › Who pays", as every docked page's
  is ("Promises › Schools"); the tax is named under it by the switch's lit chip
  and by "THE CITY'S PROFIT RATE". His picture: "Taxes › Sales tax".
- No "press a rate to change it" over the payers: a row's chip is its button,
  the list's foot says "A row opens its own rate", and Taxes keeps one cue,
  "press a tax to see who pays and set it" (Jerus: where a label will do, add no
  long text).
- The open row's "By sector ›" is not filled: the row itself is marked open,
  ground and edge, the Promises list's way, one mark a row.
- The city's rate card is titled for its tax, "THE CITY'S PROFIT RATE" (his "THE
  CITY'S RATE"), and keeps what it would do and its (i)s; Who pays keeps PAID,
  REFUNDED and NET.
- The refund's alarm stays above the taxes, where an alarm stands on every page.
- "13.50 points under the city's 15.00%" stands over the ladder, a dial card's
  place for its status line; a move held at an end of its range says "held at
  0.00%", and its tray chip adds the points kept.
- The tray's caption stays STAGED (TXS1-T), not "1 CHANGE WAITING".
- Laid wide, the rows' steppers stand at the sheet's right, as OTHER DUTIES'
  figures do.
- A band's own rate is "College wage tax" in the tray (a band has no possessive
  that reads), a sector's "Construction's sales tax".
- Farmland's relief keeps its card between YOUR TAXES and OTHER DUTIES, where
  its one dial stands (the Land office's farmland line opens it); his picture
  has none there.
- "By sector ›" is a grey stepper, as the rows' − and + are; his picture
  outlines it in the accent.
- The together row has the coin, the Taxes tile's icon, so the five rows line
  up; his picture's row has none.
- Left as it is: a row's door opens Who pays as a page of its own, so at
  1280 x 720 with a change staged the panel goes back to its top and the
  marked row (Property's, Wage's) can stand out of view - every page opens at
  its top (KP6's page scope), the Promises list's doors too; keeping the
  scroll across two page scopes is more than a line or two.
Cost at the gate: on box: month 13.15 yardsticks (main 12.73, +3.3%), +1.3% at matched load (main scaled to 12.99, the yardstick 6.16 ms against 5.79), 81.0 ms (main 73.7, +9.9%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 28.0 s a harness (main 27.7, +0.9%), 8648 s summed, 2534 s wall; ## cost says the model is untouched, and it is not (src/main/java/ham/citybuildersim/CityNeeds.java). No played months, and no new section. PolicyPagesCheck's sections 3 and 4 grew by 16 assertions and lost the three dials and Unlink and Link they swept: timed alone at the same hour on the laptop, main 115-133 s, this branch 85-98 s. REV-TXS1-B's mends then added 14 assertions to section 4 (stagedAcross: the staged list across Taxes and Who pays, each a fault a player met) and 9 to section 10 (the tray at 1280 x 720), replacing nothing: sections 4 and 10 timed together at the same hour, 7dcffef63 70 s, the mends 80 s. Delta 2's mends added 4 more to section 4 (191 to 195: the Land office's door, the together row from a parted Profit, the held move's thumb, line and Apply), replacing nothing: section 4 alone 69 s before and after. KeptCheck 78 is restated, not grown. rise: 0 yardsticks content: 0 yardsticks model: untouched, the Taxes page, Who pays and their checks

### 0.9.335 — HA1-CLOCK, a shorter pause on the autosave month — 2026-12-14, ready, see docs/queue/HA1-CLOCK-notes.md
The world market prepares next year's prices over the preceding months.
Prices still change in January. A new site or berth gets a fresh local
calculation. With a 6,000-month history on the quiet gate box the median
autosaving month fell from 34.7 ms to 20.9 and 20.7 ms in two runs,
under the same 25 ms limit. The other months took 20.5 ms, up from
19.4 ms. All eight playtest traces matched byte for byte. The save
format and autosave interval are unchanged.
Cost at the gate: on box: month 12.73 yardsticks (main 13.51, -5.8%), -4.4% at matched load (main scaled to 13.31, the yardstick 5.79 ms against 6.06), 73.7 ms (main 81.9, -10.0%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.7 s a harness (main 27.0, +2.9%), 8571 s summed, 2213 s wall. WorldMarketCheck adds exhaustive price comparisons and exercises both adoption and rejection of prepared work. Shorter searches and removing the second sorted market for held goods pay for these cases across the existing years. The box's recorded time for the harness went from 44.0 to 29.5 seconds under different loads. No new harness, content allowance or timing margin. SaveSlotCheck kept every step and write.

### 0.9.334 — GM1, gold's money: M0 never under nothing, and the mint in the equity identity — 2026-12-13, ready, see docs/queue/GM1-notes.md
A central bank takes back no more money than it made (REV-FB14's first finding). A treasury payment to it
past the reserves the gold's sales left (a coupon, the overdraft's interest, paper falling due, a buyback)
is lent back on the treasury's overdraft, printed, on its own journal line. The overdraft's repayment stops
at the reserves, the rest still owed, and an open-market sale fetches no more than the reserves it is paid
in (Game.pressRoom, which the Policy screen's quote reads too, in the month's order; the screen gives the
face of every move as an estimate). So M0 never goes under nothing, and the cover never reads a negative M0 as covered.
The audit stays unbroken and the bank keeps nothing. GD4's mint is a term of vaultInNewMoney() (the second
finding): a month under Gold with a gold mine keeps nothing (GoldMiningCheck 5, 7). New: GoldStandardCheck
16, CentralBankCheck 15b and a quote audit on every month it plays; CentralBankCheck 6 restated (its set
cash took M0 to D$-65k), and AuctionCheck 9's advance to the cent (a town with no reserves has its
rounding lent back). No saved field. Suite: unit fixtures, and three months played in 15b (REV-GM1).
Cost at the gate: on box: month 13.51 yardsticks (main 13.03, +3.7%), +4.1% at matched load (main scaled to 12.97, the yardstick 6.06 ms against 6.15), 81.9 ms (main 80.1, +2.2%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.0 s a harness (main 27.9, -3.4%), 8328 s summed, 1950 s wall. The month runs main's arithmetic unless a payment or a sale asks the central bank for more than its reserves; the default city's trace is byte-identical, both ways (notes, section 5).

### 0.9.333 — TXS1-T, the staged tray fits the panel — 2026-12-13, ready, see docs/queue/TXS1-T-notes.md
One change waiting on Policy > Taxes in the narrow panel widened the page past the
panel's side: the tray of staged changes needed 592 px of the panel's 560, so the
tabs and Apply were cut at the edge, STAGED shrank to "..." and the budget's words
lay over the change. Promises > Schools, Research and a zone's page under Zoning
broke the same way. The tray now takes its form from the width it is given: where
the changes, the budget and the buttons fit in one row it keeps the wide sheet's
row, and where they do not it stacks - the changes, then the budget before and
after, then Apply and Discard side by side. Past six changes the newest six show
and the rest are one chip, "+N earlier", whose tip lists them, so a page with every
sector's rate staged keeps Apply and Discard in the window. Pressed, it opens the
earlier changes under the newest, each with its own × to take just that one back,
in a short scroller inside the tray, and pressed again it folds them away.
Departures from Jerus's picture: the caption still reads STAGED, not "1 CHANGE
WAITING", since every word that stands stays, and it heads the changes in the wide
row too. Display only: no rule, figure, saved field or save format moves.

### 0.9.332 — MSC1, faster saves and loads for large maps — 2026-12-13, ready, see docs/queue/MSC1-notes.md
The game reuses the mine locations it finds while saving or loading a map
and copies building counts a district at a time. On the quiet gate box the
5-billion map took 216 ms to write and 318 ms to read, down from 385 and
547 ms. At 10 billion the same work took 345 and 402 ms, down from 589
and 921 ms. All four passed the 500 ms limit. The compressed files matched
byte for byte. The save format and the city's figures are unchanged.
Cost at the gate: on box: month 13.03 yardsticks (main 12.97, +0.5%), +0.3% at matched load (main scaled to 12.99, the yardstick 6.15 ms against 6.12), 80.1 ms (main 79.4, +0.9%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.9 s a harness (main 28.4, -1.7%), 8621 s summed, 1933 s wall. MapCheck uses the same native cities and the same clocks. It now reports each direction at both sizes. The two existing small fixtures also check a mine across a district border and separate wall histories on the same local plot. The four timed operations together fell from 2.44 to 1.28 seconds. The harness count, months played and limits are unchanged.

### 0.9.331 — AP14, a faster first month after loading a large city — 2026-12-13, ready, see docs/queue/AP14-notes.md
After loading an Earth city, the map finds connected land by drawing just the
plots the search needs from each uncached tile. On a city of 19.1 million
people this scan took 1.78 seconds, down from 21.50. The first month took
13.24 seconds, down from 34.37. Six months of figures, routes and the saved
map matched, as did all eight playtest files. The rules and save format
are unchanged.
Cost at the gate: on box: month 12.97 yardsticks (main 13.45, -3.6%), -4.8% at matched load (main scaled to 13.62, the yardstick 6.12 ms against 5.89), 79.4 ms (main 79.2, +0.3%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 28.4 s a harness (main 27.9, +1.9%), 8774 s summed, 2167 s wall. EarthTerrainCheck uses its existing 256 pairs of Rotterdam tiles. It checks the four samples against the same full tiles already drawn and verifies that the cold tiles stay cold. No new harness, played month or timing limit.

### 0.9.330 — AP4, faster island links on the map — 2026-12-13, ready, see docs/queue/AP4-notes.md
When an island gains or loses a link, the map checks which owned plots change status and
remeasures the affected districts. On an archived city of 17.3 million, three changes of
the linked islands took 34 district measurements instead of 463. Updating the map's
island picture took 500, 73 and 258 ms, down from 4,515, 5,462 and 3,636 ms.
District totals, sites, routes and the saved map matched. The eight default playtest
files were byte-identical. No change to the game rules or save format.
Cost at the gate: on box: month 13.45 yardsticks (main 12.99, +3.5%), +4.7% at matched load (main scaled to 12.85, the yardstick 5.89 ms against 6.10), 79.2 ms (main 79.2, +0.0%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.9 s a harness (main 27.7, +0.8%), 8614 s summed, 2462 s wall. LandmassCheck uses its existing island, terminal and purchase fixtures. It reads a twin from each map's own sidecar to compare against the full pass. There are no additional played months or new harnesses.

### 0.9.329 — KAN1, A kept page holds the words in view — 2026-12-13, ready, see docs/queue/KAN1-notes.md
Kept pages hold a surviving unique word when rows above the window change,
including at the foot; repeated words within its band are skipped. The top stays
the top, and logs and the same console card follow their end. A different card
opens at its heading through repeated draws before layout and yields to scrolling
input. Changing log ages and debt countdowns keep their entry; a dock redraw keeps
sibling logs held. Anchors require positive common area through the viewport and
every clip: partial words count, tangencies and hidden words do not. Tall wrapped
words retain their own position; graphic words are read without caption skin
duplicates. Fitting presses and unmapped modified keys leave the heading open.
Eight native monthly Spending/Lending pictures are recorded in KAN1-picture-evidence.md.
Cost at the gate: on box: month 12.99 yardsticks (main 13.20, -1.6%), -0.6% at matched load (main scaled to 13.07, the yardstick 6.10 ms against 6.30), 79.2 ms (main 83.1, -4.7%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.7 s a harness (main 28.3, -2.3%), 8549 s summed, 2129 s wall; ## cost says the model is untouched, and it is not (src/main/java/ham/citybuildersim/KeptScrollReading.java). model: untouched No new harness or extended played-city fixture. Added controls use model-free layout, real redraws and restored scratch state. Final approved source a5cc3c5a9, main 24b995bce: full box KeptCheck 8,890 OK/0 FAIL, 620.7 s. Hard KeptTimingCheck 70 OK, 34/34 budgets; worst fraction Household money 4.3/8.0 ms; smallest spare construction 1.3/4.0 ms. Hard --timing --here on that same box clone: 18 harnesses/488 s, 16 pass, 2 existing known red (SaveSlot 35.2/25 ms; Map 500 ms line twice), no NEW, batch exit 3. Kept/timing evidence: target/KAN1-box239-kept-run and target/KAN1-box239-timing-run; clone cbs/runs/KAN1box237-04348c280e7544b3b515a13a7a0069db/clone. Reservation released. No code changed after SHIP; these are docs-only records. The orchestrator runs the pick-46 dry alone next; provisional marker retained until its green result.

### 0.9.328 — AP9, faster months in a large city — 2026-12-13, ready, see docs/queue/AP9-notes.md
The automatic builder reuses unchanged land measurements when trying a purchase.
Investors price a building's equipment once per decision. The bond market finds a
household directly by its order name, then checks its cash and holdings at the trade.
In a city of 19.2 million the mean headless month fell from 23,683 to 5,910 ms.
At 50×, Build rose from 0.034 to 0.131 months per second and Land from 0.045 to 0.177.
New offers still take seconds to measure in this city. The older slot 9 reader showed
no overall headless gain. Money and population matched through both paired runs and
the eight default playtest files were identical. No save change.
Cost at the gate: on box: month 13.20 yardsticks (main 14.13, -6.6%), -6.9% at matched load (main scaled to 14.17, the yardstick 6.30 ms against 6.23), 83.1 ms (main 88.1, -5.7%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 28.3 s a harness (main 28.3, -0.1%), 8746 s summed, 2184 s wall. The three checks reuse their existing towns, markets and island. The investment pass runs on the vehicle works fixture. The bond comparison also covers the old name lookup. No new harness or played months. The paired default playtest took 1,075 s against 1,126 s.

### 0.9.327 — MVF1, the map's visible faults — 2026-12-13, ready, see docs/queue/MVF1-notes.md
The map draws rail turnouts through occupied plots, keeps the same freight allocation when reloaded, and fits longer shore stations when their straight approach allows it. Shore streets keep their space, buildings held at a district wall keep their place on replay, and the street watch counts legal connections. The city packs the homes it cannot place at its rim in arrival order and uses more eligible street frontage before sending homes there.
Cost at the gate: on box: month 14.13 yardsticks (main 13.72, +3.0%), +2.1% at matched load (main scaled to 13.84, the yardstick 6.23 ms against 6.06), 88.1 ms (main 83.2, +5.9%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 28.3 s a harness (main 27.8, +1.9%), 8751 s summed, 2306 s wall.

### 0.9.326 — SPD1-L, faster land purchases in large cities — 2026-12-13, ready, see docs/queue/SPD1-L-notes.md
Buying the first plot in a city of 19.2 million took 7,026 ms, down from 47,830 ms.
Buying the next ten together took 5,936 ms, down from 529,877 ms. These were single trials
on the same laptop and a scratch copy of slot 6. The Land office prepared the ground separately
in 1,366 ms and 2.9 ms. Both purchases made zero Earth file reads on the screen thread.
The city reuses unchanged terrain counts and recounts water and unlinked resource sites once per order.
It still prices each plot in turn. A stuck highway link keeps its failed search until a purchase
touches the ground it read or another input changes. Prices, payments and receipts matched
exactly, as did all eight playtest traces. The save format stays the same.
Cost at the gate: on box: month 13.72 yardsticks (main 15.26, -10.1%), -4.6% at matched load (main scaled to 14.38, the yardstick 6.06 ms against 7.30), 83.2 ms (main 111.4, -25.3%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.8 s a harness (main 26.0, +7.1%), 8590 s summed, 2409 s wall. The existing land and map checks reuse their cities. GatewayCheck trims the search area around one hub to pay for the extra cases. The focused run fell from 2.774 to 2.483 seconds. The two additional review cases reused the same pieces and took 2.506 seconds for the section against 2.524 seconds in the paired run. The cold office check reuses its first draw for recovery.

### 0.9.325 — SCW1, what a player sees wrong on a screen — 2026-12-12, ready, see docs/queue/SCW1-notes.md
An investment refused under a borrowing ban now names the rate the business's till would pay.
Revenue shows the fuel duty per litre, the port dues multiplier, the capital gains inclusion and
dividend tax per holder. When spending leaves only a rounding residue in a business's till,
Investors shows a zero dividend. Its expanded Order book shows the full dividend the company
paid. The orphans' row keeps the leading zero in a share of a basket
and says when they got none or almost none. A sector with workers and takings but no building
of its own gives both figures on its Industry card. The main menu's version clears Quit at
1536 × 864. The tutorial follows the clock's state at entry. The influenza warning opens
Health and names the wave and the all-cause sickness figures. Confirmation dialogs keep
keyboard focus. A letter offers a button only when it has a destination.
Cost at the gate: on box: month 15.26 yardsticks (main 14.51, +5.2%), -1.3% at matched load (main scaled to 15.46, the yardstick 7.30 ms against 5.99), 111.4 ms (main 86.9, +28.2%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 26.0 s a harness (main 27.5, -5.5%), 8023 s summed, 2229 s wall. rise: 0 yardsticks content: 0 yardsticks The payout keeps an invoice's funding residue and the interest it earned in the till. A refused order under a borrowing ban reads the sector's rate with zero new debt. suite: about +4.5 s measured on the laptop, menu sizes (1.60 s), confirmations and letters (1.76 s), four levy rows (0.40 s), dividends (0.53 s), and one Freight month (0.16 s). Allow a further 3 s for one alert detail draw and two tutorial card reads.

### SCT1 — the suite cut to its budget — 2026-12-12, ready, see docs/queue/SCT1-notes.md
The suite's time taken from how its checks run, no check lost (Jerus's point 4
and his correction of 12-12). A bench's wait for the page to settle no longer
runs to its cap while a toast's timer plays (`Arrival.moving()`, every bench
harness); CentralBankCheck plays STRICT_SHAPES' other 23 cities only for FS10's
finding (`-Dcbs.strictCities=true`), 740 s to 61 on the box; ChainPictureCheck
is SectorPictureCheck's section 9 on its big city, 418 s to 234; PriceLevelCheck
starts each pair of children together. Four parked known reds assert what is
true: MonetaryCheck's timing on verified premia and its rent line on the class
the starts fell in, CopperRefiningCheck's Rod Mills within their own cathode
and wire, ChainPictureCheck's premise the law of every city. Summed on the box:
9,452 s before (TOUR1), about 8,400 after: 140 minutes, 60 not reached.
Cost at the gate: on box: month 14.51 yardsticks (main 14.33, +1.3%), +4.7% at matched load (main scaled to 13.86, the yardstick 5.99 ms against 6.65), 86.9 ms (main 95.3, -8.8%), at 5337853 people, 25 sectors, 513 home-market rows; 309 harnesses, 27.5 s a harness (main 29.7, -7.4%), 8488 s summed, 2141 s wall. rise: 0 yardsticks - how: model untouched; the diff is harnesses and ui/ bench code (Arrival, FrameBench), nothing a month runs. content: 0 yardsticks - how: no new simulation. suite: SCT1 adds no harness and removes ChainPictureCheck (199 s, its assertions in SectorPictureCheck 9). Seconds a harness, box (12-12 after-measure, sets of three to six, against the 14 full suites of 12-10/11): CentralBankCheck 740 to 61, SectorPictureCheck with ChainPictureCheck 418 to 234, MoneyPagesCheck 371 to 329, AlertsCheck 109 to 69, PanelPagesCheck 363 to 346, FundingPageCheck 39 to 32, FrameCheck 110 to 109. Summed: 9,452 s (TOUR1) before, about 8,400 after (about 140 minutes against the aim of 60; the sum of the savings measured, the dry run's own figure to replace it).

### 0.9.324 — PTW1, a terminal ordered on what no berth takes — 2026-12-12, ready, see docs/queue/PTW1-notes.md
Once a Bulk Terminal stands, the port advice and the auto-builder order another only when
the cargo left for it can pay its dues. A smaller shortfall can still buy Bulk Berths.
A city's first Bulk Terminal can still qualify on its whole dry-bulk trade, even when
smaller berths already handle much of it. The same rule applies to other terminal types.
Cost at the gate: on box: month 14.33 yardsticks (main 15.00, -4.5%), -5.5% at matched load (main scaled to 15.17, the yardstick 6.65 ms against 6.42), 95.3 ms (main 96.3, -1.0%), at 5337853 people, 25 sectors, 513 home-market rows; 310 harnesses, 29.7 s a harness (main 30.9, -4.0%), 9198 s summed, 2515 s wall.

### 0.9.323 — FG1, a first goal — 2026-12-12, ready, see docs/queue/FG1-notes.md
A card under Needs names the city's first goal: the next real city region up
the Rankings to pass in people, "NEXT TO PASS · Hobart · 60,001 people" to
begin with, a bar of how far the city is and its own people beside it. Pass it
and the next one up shows (Tartu, Dunedin, Reykjavik... Jakarta at 41.9
million); past all 62 the card says so. Its hover names the region's nation,
the figure's year and source and how many people to go; a click opens the
Rankings on people with that region open. The figures are the Rankings' own
(Real world 2025). The tutorial's last stop ends with the goal. Under the wide
sheet, on the menu, in cinematic mode and while the map's key covers its place
it is away. Nothing saved changes.
Cost at the gate: on box: month 15.00 yardsticks (main 15.07, -0.5%), -2.0% at matched load (main scaled to 15.30, the yardstick 6.42 ms against 6.12), 96.3 ms (main 92.2, +4.4%), at 3221519 people, 25 sectors, 888 home-market rows; 310 harnesses, 30.9 s a harness (main 30.7, +0.5%), 9577 s summed, 2075 s wall. rise: 0 yardsticks - how: the month is untouched. The diff's model-side class is FirstGoal, a reading of the city's people against WorldMeasures' file at every draw, and FirstHour's one seam line; no month code, no sector, no saved field. content: 0 yardsticks - how: no new simulation. suite: FirstGoalCheck is new, 0.9 s on the laptop (pure, no window). NeedsBarCheck section 10, the card in the window the check already makes, adds 6-7 s on the laptop (56 s on main, 62 s on the branch, run back to back the same way); its walk of the 63 goals draws the card alone and reads it in one visit to the FX thread (23 s with a page's settle for each). It replaces none of its own seconds: the card had no harness to fold into, and the one candidate in NeedsBarCheck, section 5's hover walk (about 16 s of settles), waits on the map's frame draw, so it is left as it was.

### 0.9.322 — FRZ2, the console off the game's thread, and the menu's clicks measured — 2026-12-12, ready, see docs/queue/FRZ2-notes.md
The console can no longer stop the game (FRZ1's freeze was a println on a full pipe). GameLog still writes its file on the caller's thread, and it hands the console's copy to a daemon thread of the console's own. That thread holds at most half a log's worth of lines: past that a line is dropped, said once in the file and once in the console. Jerus's "no sounds in menu" and "sounds died after a few clicks" were measured on his laptop from NetBeans and from the exe, both on scratch. Every press clicks in Windows' mix, about 265 ms late (JavaFX's AudioClip). His speakers' amplifiers sleep after a few seconds of quiet and take 1.3 s to wake, longer than any click lasts, so the click is unchanged; music will keep them awake. An audible window now loads every effect as it opens, so the first press no longer waits for the media natives (once 6.6 s on the busy laptop). SND1-M's two faults are mended ahead of its tracks. A full sound queue drops only effects, never the music's start, next track, volume or close. And a play's end moves the music on only while that play is still playing. RobustnessCheck and SoundCheck prove each.
Cost at the gate: on box: month 15.07 yardsticks (main 16.22, -7.1%), -0.7% at matched load (main scaled to 15.18, the yardstick 6.12 ms against 7.52), 92.2 ms (main 122.0, -24.4%), at 3221519 people, 25 sectors, 888 home-market rows; 309 harnesses, 30.7 s a harness (main 30.2, +1.7%), 9501 s summed, 2055 s wall. rise: 0 yardsticks - how: the month is untouched. The diff's classes are GameLog (the console's copy of each line), ui/Sound, ui/SoundBench and three harnesses; no month code, no sector, no saved field. content: 0 yardsticks - how: no new simulation. suite: no harness added and nothing replaced. RobustnessCheck gains one section on fakes (eight consoles: 5,500 lines, then 300,000 empty, one-byte and line-end writes, then an 803-line overflow, then one 10 MB write, two streams on one file, and 30 rows and a tail; daemon threads, no window) and SoundCheck nine lines on bare benches (a Sound and a fake speaker, no window), whose waits end when the sound thread drains: milliseconds. On the box before REV-FRZ2's mends, FRZ2's pick ran RobustnessCheck in 6.0 s and SoundCheck in 8.4 s; SND1's full gate on main ran them in 7.7 s and 7.0 s; RobustnessCheck ran 2.8 to 8.2 s across the day's gates. After the mends, on the laptop (the box busy), 14.2 s and 22.0 s: 2.4 and 2.6 times the box, as the pick's other harnesses ran 2.5 to 3 times. After REV-FRZ2-r2's three more fixtures, on the laptop again, 13.3 s and 21.1 s.

### 0.9.321 — CAP1, the demo stops at January 1950 — 2026-12-12, ready, see docs/queue/CAP1-notes.md
Jerus (12-11): Early Access in late January 2027, "and then cap the demo" at
1950. The demo build (Build EXE.bat demo, docs/steam/demo.md) carries a marker
in its jar; CityBuilderSim.main reads it (DemoCap). There the clock stops when a
city reaches January 1950 (Game.ourMonth refuses the month, the window's clock
stops), and a closing screen gives the city's fifty years, says the save carries
over to the full game and opens its store page (app 5571850); every screen stays
open, play brings the screen back, a new city gets its own fifty years. The paid
build has no marker: its month is unchanged, no 80, no saved field. DemoCapCheck
(new, ~90 s on the laptop) proves both builds and a capped save playing on in
the paid one. It replaced no harness's seconds: none on main asserted the cap,
and 85 s of its own are one fixture every window section shares, a city the paid
build plays 587 months to January 1949; a month counter jumped on a young city
would cost less and prove no fifty-year save.
Cost at the gate: on box: month 16.22 yardsticks (main 14.95, +8.5%), +3.3% at matched load (main scaled to 15.70, the yardstick 7.52 ms against 6.45), 122.0 ms (main 96.5, +26.4%), at 3221519 people, 25 sectors, 888 home-market rows; 309 harnesses, 30.2 s a harness (main 30.6, -1.0%), 9345 s summed, 2127 s wall.

### SCT1-C — the month's cost judged at matched load — 2026-12-12, ready, see docs/queue/SCT1-C-notes.md
The cost check stopped batches for the box's load, not their code: the second yardstick still climbs with the
load, and CAP1 (one boolean a month) read +6.0% at a yardstick of 7.34 ms against main's 6.45, stopped twice;
TOUR1 (text) took three gates. Jerus, 12-12: "Do recommended for monthcheck", judge at matched load.
`tools/cost.sh` now scales main's yardsticks by (the run's yardstick ms / main's) ^ 0.32, each ms a row's
month ms / yardsticks, and judges the 5% margin on that, both ways: a lighter load than main's is judged more
strictly. The exponent is least squares on logs over fourteen readings of one unchanged month on the box, 5.6
to 7.1 ms (YS1's eleven alone gave 0.19, short of today's heavier gates by 2 to 4%). The line prints the raw
comparison and the matched one; the ledger, its rows and the margin are unchanged. At matched load none of
today's four stops would have stopped (CAP1 +1.7% and +1.1%, TOUR1 +3.4% and +0.5%). Seven new cost-selftest
cases (a load-only rise passes, a real 6% rise stops at the same, a heavier and a lighter load), 51 of 51;
ship-selftest 264 of 264 on the box; contract 1's sentence says it. Tools only, untagged.

### 0.9.320 — WRS1, a lot's sale takes whole rows, oldest first; a seller who must cuts to the market, an owner no lower than its debts — 2026-12-11, ready, see docs/queue/WRS1-notes.md
The home market's rows no longer grow with a city's age. A lot's sale takes its rows whole, oldest first (rows
listed as long share pro rata), each paid at its own ask; every price kept, except that a seller who must sell
cuts an ask stranded over the market down to the class's market point. The estates, the leavers and the bank's
foreclosures are cut to the market whatever is owed; the spare and traded homes, whose owners live on, no lower
than what their homes owe, so no cut sells them short. Real Estate's tenanted exits keep their 1% a month. The
cut is down only, booked as markdown. KeptCheck's city on the laptop at month 1,229: 1,526 rows against main's
50,750 (604 of them traders', over the market, walking down from their debts), the month 215 ms CPU against 256. HomeRowsCheck (new) proves
the sale, the prices, the money, the saves, the cut and the floor; RES5Check 19's leaver restated to the
market; PackageCheck 8's fire comes before its three months of buying, and its burned lot's market stands six months
unsold first (the rows a sale leaves are its newest); PromisesFlowCheck 4 counts the playtest's own Construction
subsidy as a protected month; AutoBuildCheck 3 takes a sea terminal
its own port measure ordered, where its cargo pays it back (FR3's rule). Past 1,229 KeptCheck's city swings
between about 30,000 and 146,000 rows here to 7,382, mostly under the market (WRS2 queued), and past 300,000 on main;
LongPlaytest's holds two a seller. The 80-city ensemble passes every hard criterion against 0.9.316
(23 of 25 in all, R2 unmoved; two seeds' deflation spells of 21 and 14 months in the dip every seed has at
month 2,365, which main's 0.9.303 ran 16 months).
Cost at the gate: on box: month 14.95 yardsticks (main 18.27, -18.2%), 96.5 ms (main 128.5, -24.9%), at 3221519 people, 25 sectors, 888 home-market rows; 308 harnesses, 30.6 s a harness (main 30.8, -0.7%), 9412 s summed, 2078 s wall.

### 0.9.319 — TOUR1, the first hour — 2026-12-11, ready, see docs/queue/TOUR1-notes.md
A city founded now offers a short tutorial, Tutorial or Skip, and Tutorial in
the menu opens it again: where to build, automatic building and the investors,
borrowing, the policies, then the rail one entry at a time, the clock paused
while it is up and put back after. On a new profile the founding page opens on
a random place of the real Earth with fresh water in reach and its name filled
in, and a first city's opening policies have "Use the defaults (change later
in Policy > Promises)".
The advice box never says "nothing to suggest": with no build advised it names
the next step in the tutorial's words (play, Build, Borrow, Policy, History),
and under a warning the page the game names for it. Plainer labels on the
strip, the console and the alert chip ("first rate in ~37 months", "no workers
free", "like for like", "idle cash", "bank trust"). Nothing saved changes.
Cost at the gate: on box: month 18.27 yardsticks (main 17.78, +2.8%), 128.5 ms (main 123.1, +4.4%), at 3315885 people, 25 sectors, 473 home-market rows; 307 harnesses, 30.8 s a harness (main 30.2, +2.0%), 9452 s summed, 2432 s wall. rise: 0 yardsticks - how: the month is untouched. The diff's model-side classes are FirstHour (words and a reader of the city), the display words of GovernmentView, CityNeeds and Rollover made constants and relabelled, and LaunchNote's one line; no month code, no sector, no saved field. content: 0 yardsticks - how: no new simulation. suite: FirstHourCheck is new, 203 s on the box (12-12, beside KeptCheck; 320 s on the laptop run alone); it replaces none of its own seconds: the first hour had no harness to fold into it. Its one overlap, LaunchNoteCheck's assertion of the tutorial's offer, was a true repeat of FirstHourCheck 4 and is dropped (TOUR1-notes.md, the review, 3).

### PKR1 — a batch that leaves the simulation alone runs its pick, not the whole suite — 2026-12-12, ready, see docs/queue/PKR1-notes.md
A batch that leaves the simulation alone (screens, sound, text, scripts, packaging) now runs its picked harnesses, the maps, Stale
and the changed scripts' self-tests at its dry run and its gate, where any game class, resource or pom.xml line ran the whole suite
(Jerus, 12-11 22:10: "Yes, send it"). One that touches it (the month, money, saves, sectors, buildings.json, a ui/ class the long
playtest reads) keeps the whole suite, and in doubt it does. tools/pick.sh says which on a new "scope" line, the one place the rule
is written; the merge's Gate: line and a full gate's gate.txt say what ran and why. Registering a harness in AllChecks picks the
added harness, not ALL, and a pom.xml diff that only adds a dependency or <file> lines picks PackagingCheck, CreditsCheck and the
dependency's users. Step 0: the 6 NEW reds in such batches since 11-20 were all held by their pick; SND1 would have run 32
harnesses, NewGameCheck among them. The nightly is unchanged (rule 3 dropped on his word, 23:37); before an upload to Steam or
itch the whole suite has passed on that build. Untagged; a self-test case for every rule.

### YS1 — the cost check's yardstick steadied and an untouched model proved by the diff — 2026-12-11, ready, see docs/queue/YS1-notes.md
The gate's check that the game grows no slower stopped two batches of text at random: its yardstick, the
fixed piece of work the month is measured in, spread 14% over five readings of one unchanged model. Its
second edition, a third each of memory read at random, powers and logarithms, and calls to objects, timed
before every month of the window, spread 3.1% over eleven runs on the box under four loads where the month
in milliseconds moved 17.5%; the margin stays 5%. A batch whose diff changes nothing a month runs now
passes a reading over the margin, its row marked as noise and never a baseline, and its ship file may say
"model: untouched", which the diff must bear out. A real rise on a changed model still stops. The ledger
judges each edition of the yardstick against its own rows, main's measured in the second at 0.9.316 (16.91
yardsticks a month). Nothing a player sees changes.

### 0.9.318 — FRZ1, the old monthly report leaves the console — 2026-12-11, ready, see docs/queue/FRZ1-notes.md
Jerus froze 0.9.317 twice from NetBeans on a console nobody read, and asked
of the monthly CITY FINANCIAL REPORT "why is that even therer?". The old text
report from before JavaFX now prints only with Settings' "Monthly reports" on
(off by default; it printed every month regardless): Game.printStartOfMonth
and printEndOfTurn return unless it is, and the materials and
finished-construction lines (BuildingManager, BuildingsStacks) are gone. No
model figure changes, no saved field. PlaytestFixCheck reads the report with
the switch on and proves a month prints none of it with it off. Narrowed and
shipped on Jerus's word (12-11 23:01) without the whole suite; the console
half of the log on its own thread and the menu click moved to FRZ2.

### SND1-F — NewGameCheck names ui/Sound's window-kept fields — 2026-12-11, ready, see docs/queue/SND1-F-notes.md
NewGameCheck names ui/Sound's window-kept fields (SND1's one red, passed on Jerus's word in 0.9.317). The check is green again. Its three lines in docs/notes/gate.txt stay until the next full gate, FRZ1's, rewrites that record with NewGameCheck green; only ship.sh writes the gate's record.

### 0.9.317 — SND1, the game's first sound — 2026-12-11, ready, see docs/queue/SND1-notes.md
The game has sound (Jerus, 12-11: "i just realized the game has no sounds"). Five effects, made in code by tools/SoundEffects and shipped as small WAVs: a click on anything pressed, a knock when an order is placed, two notes when a bond or bill is sold, a low warning when an alert turns red or a letter stops the clock, and a chime at each population milestone. Each has a gap so a burst is one sound, and a city's first month is silent. ui/Sound is the only class that plays anything, on a daemon thread of its own that never blocks a press; a missing or unplayable file is silence and one log line. Settings gains Sound: a switch and three volumes (Volume, Music, Effects), kept with the game. The music player is in and empty: Jerus turned down the proposed tracks, and the music waits on a source with clear perpetual game rights. javafx-media joins the build with its LGPL notices on the Credits page, which lists every sound under "The sounds"; the exe grows by 1.4 MiB and its smoke run played the click. Every harness window is silent: only CityBuilderSim.main marks a player's game. SoundCheck holds it. SND1 shipped on Jerus's word without a second suite run. Its ALL dry run had one red, NewGameCheck's 3 lines, and it went through on his words: ui/Sound's window-kept fields were not yet named in the check's list, a bookkeeping gap in the check, not a fault in the game. Its 3-line fix follows at once as SND1-F.
Cost at the gate: on box: month 18.75 yardsticks (main 18.91, -0.8%), 129.9 ms (main 134.5, -3.4%), at 3315885 people, 25 sectors, 473 home-market rows; 306 harnesses, 30.2 s a harness (main 32.0, -5.7%), 9239 s summed, 2359 s wall.

### 0.9.316 — HL2, the households' own faults mended — 2026-12-10, ready, see docs/queue/HL2-notes.md
A family whose savings cover its card debt now repays it and is not declared bankrupt, shut out of
credit or sent away: per household, bankruptcies and the families leaving over them fall by 34% and
50% on two seeds. A sale nobody paid for is no longer a sale: what the households were billed and
could not pay goes back to whoever billed it, where before it was money made from nothing. It falls
on the shopping first, as a family in distress pays the rent or the mortgage and cuts the food (a
homeowner whose income covers its mortgage is no longer counted behind on it): the shops take back
the shopping and the petrol, and past it the landlords the rent and the parking ("Sales nobody paid
for" on their statements), the bank its fees, the utility the power, and the city its own fees and
fuel duty (a spending line of its own, "Fees nobody paid"); the card's unpaid interest stays on the
card, late, and a student instalment on the loan; the tax comes back only on what was taxed. The public pay, pensions and wage tax reach the
households as the month struck them, a bond's holders follow the families who hold it, and the fuel
duty reaches the households' books in step. The households' own lines are held at nought every month
of the long play, and the eight lines no measured city struck each have a caused month. The
80-city ensemble passes every hard criterion against 0.9.309 (23 of 25 in all, R2 unmoved): the
cities on autopilot end larger, and fewer of their banks fail. Early on they are smaller: in December
1910 (month 120) 0.87 times the size they were on the four builds before (16 seeds), 0.93 times
main's over 32 seeds replayed, and 0.97 times by month 240. Most of it comes from the families who
now repay their card debt out of their savings: with that alone switched off, the month-120 cities
are 1.14 times as large.
Cost at the gate: on box: month 18.91 yardsticks (main 27.92, -32.3%), 134.5 ms (main 162.1, -17.0%), at 3315885 people, 25 sectors, 473 home-market rows; 305 harnesses, 32.0 s a harness (main 31.0, +3.2%), 9770 s summed, 2516 s wall. No rise: 18.56 yardsticks a month (103.2 ms) on the box in the ALL dry run on 61bd72969 against main's 26.42 (161.7 ms, 0.9.314); 17.18 on the first dry run, 67606461e. The fall is not isolated: the city is another one (3,315,885 people and 473 home-market rows at m2405 against 4,404,729 and 7,299), and nothing here was made for speed.

### 0.9.315 — LN2, the launch note's late-January dates — 2026-12-11, ready, see docs/queue/LN2-notes.md
The launch note no longer says March: its first paragraph is now "This demo is
the whole game, free until the paid release in late January 2027. After that,
the free demo stops at 1950, and your saves carry over to the full game if you
buy it.", and straight after it "Until then, a new version may not load your
old saves, and you may run into bugs." (Jerus, 2026-12-11: Early Access in late
January, then the demo capped; before any Steam or itch upload of 0.9.314).
The tutorial and feedback lines are unchanged. The cap itself is CAP1's.
LaunchNoteCheck asserts both paragraphs word for word, their order, and that
no paragraph says March.
Cost at the gate: on box: month 27.92 yardsticks (main 26.42, +5.7%), 162.1 ms (main 161.7, +0.2%), at 4404729 people, 25 sectors, 7299 home-market rows; 305 harnesses, 31.0 s a harness (main 31.5, -1.5%), 9468 s summed, 2058 s wall. rise: 0 yardsticks - how: the month is untouched. The diff's only classes are LaunchNote (two strings) and LaunchNoteCheck; LN2's LongPlaytest log equals LN1's shipped gate's line for line but for clock times (4,404,729 people, 7,299 home-market rows at month 2405), and the month took 162.1 ms against main's 161.7 (+0.2%). The +5.7% in yardsticks is the yardstick, 5.81 ms against 6.12; on this same path the box has read it 5.60 to 7.10 ms, the month 25.41 to 29.04 yardsticks (YS1). content: 0 yardsticks - how: no new simulation.

### 0.9.314 — LN1, the launch note and Send feedback — 2026-12-11, ready, see docs/queue/LN1-notes.md
The game opens on a note while it is a free demo, closed with one OK: the
demo is the whole game, free until March 2027; saves carry over to the full
game; there is no tutorial yet; between December and March a new version may
not load old saves and bugs may show; feedback is greatly appreciated
(`LaunchNote.SHOWN`, one switch; a bench's or harness's window never shows
it). Send feedback, on the note and at the main menu's top right (a city open
too), opens a box that posts what the player types, an optional contact, the
version and the Windows version to beyond-compounding.com/api/feedback, on a
thread of its own with a 10 s timeout; a failed send keeps the words. The
exe's runtime gains jdk.crypto.ec for the https handshake. LaunchNoteCheck.
Cost at the gate: on box: month 26.42 yardsticks (main 25.41, +4.0%), 161.7 ms (main 180.5, -10.4%), at 4404729 people, 25 sectors, 7299 home-market rows; 305 harnesses, 31.5 s a harness (main 31.2, +1.0%), 9615 s summed, 2063 s wall. rise: 0 yardsticks - how: the model is untouched (no file the month runs is in the diff); the dry run's path equals main's 0.9.313 gate to the digit (4,404,729 people, 7,299 home-market rows at month 2405); the month's ms fell 9.9% (162.7 against 180.5) while the yardstick ran 21% faster (5.60 ms against 7.10), so the +14.3% in yardsticks is the yardstick's spread under the pool's load, not the month.

### 0.9.313 — R3b-R, The labs' stake reserved from the Exchange's buyback — 2026-12-11, ready, see docs/queue/R3b-R-notes.md
The Exchange leaves Business Services' committed lab stake beside its
operating cushion before buying back shares. The reserve comes from labs
on site and standing, and is also excluded from spare money in share fair
value. Each fill rechecks current cash, cushion and stake, protecting even
an earlier bid after new commitments or spending. Fair-value explanations
name the retained stake. PrizeCheck keeps its active-lab and no-buyback laws.
Native issues and retained profits cause qualified buyers and actual buybacks
from extra cash. Its old cushion red is retired, with its exit and tally.
Fully funded loan-package orders take the whole offer of their kind.
Versioned: the existing share valuation shows the revised spare money.
The 80-city ensemble passes M1/F1 against 0.9.307 (24/26 active criteria).
Cost at the gate: on box: month 25.41 yardsticks (main 24.36, +4.3%), 180.5 ms (main 147.2, +22.6%), at 4404729 people, 25 sectors, 7299 home-market rows; 304 harnesses, 31.2 s a harness (main 31.7, -1.5%), 9488 s summed, 2446 s wall.

### ME2 — The manual's edition — 2026-12-11, ready, see docs/queue/ME2-notes.md
The manual was published in place from Version 22 (`1794279014-df0c`) as Version 23 (`1796956099-dfc2`), checked against build 0.9.310: 113 post-ME1 manual-note sections plus WG1-M audited, superseded texts dropped, wages, families and homes, health, lending, utilities and the current interface updated.
Claude rebuilt and compared the publish payload byte for byte: 1,225,371 bytes, SHA256 `decf8b15628e095c41f43eb5e82bf4b8730d63280808d92cb42293782792962d`.
The wrapped pull equals the checked output byte for byte: 1,225,534 bytes, SHA256 `ce5d300d781fe92253646af631e97970555a01547b7c4f9ea943b67a77c50fd6`; both generated manual files are committed in `39db0d4b9` (26 sections).
**For Jerus:** the public share link is pinned to `1789516590-71a7`; visitors see the new edition only after he updates the version in the artifact's Share menu. The artifact remains public, with its title and URL unchanged.
Docs only, untagged; deterministic rebuild, nine negative controls and publication comparisons pass. The local `--fast --here` check passes after merging main; the pick is NONE. No review, box run or ensemble is needed.

### 0.9.312 — SSP1, The suite cut, and a slower game not allowed — 2026-12-10, ready, see docs/queue/SSP1-notes.md
A bench reads a page once it is still, not after a fixed 600 or 1,500 ms (`ui/Arrival.java`): no job of
the interface's workers out or its reply not yet on the page, no planet's picture being made, the map's
view settled, then no animation and the window unmoved over two looks 40 ms apart; a page whose work never
comes back fails at 30 seconds, naming what is out (FrameCheck 15). The gate box runs five harnesses at once
(`AllChecks.BOX_PARALLEL`). Two lookups held, no figure moved (rents by cell, the asks' grid; LongPlaytest's eight
traces byte-identical to main's). Every full gate records the month's cost (LongPlaytest's months 2,000-2,400,
in ms and in yardsticks) and the suite's seconds a harness in `docs/notes/cost.tsv`, each against the rows of
the machine that measured it; a month over main's by 5% in yardsticks stops the gate unless the ship file's `##
cost` measures it as new simulation, and a gate without its figures does not publish (docs/contract.md 1). A
long-played city's month still slows with its age through the home market's rows: WRS1.

### XC1-S — the currency's balance pull, studied again — 2026-12-10, ready, see docs/queue/XC1-S-notes.md
XC1's study reruns twelve matched 2,400-month cities and a paired power-cost
control on a fixed source/data snapshot. The old pull has 8.68 times the
existing level's steady response; it recovers but severely stunts growth.
The study proposes unclamping the existing level, preserving its weight
and speed, with the PWP1/HDY1 power-calibration and MPL1 map admission
conditions kept explicit. Every monetary/quantity identity and reload
passes; prototype calibration/map reds remain visible. No game code changes.

### 0.9.311 — LP4, The player's hand on loan packages — 2026-12-10, ready, see docs/queue/LP4-notes.md
The fund's page has THE BANK'S LOANS: what the bank sold this month of each kind (insured mortgages, uninsured
mortgages, card balances), what the fund bought at what price per 100 and what went abroad, what the fund holds of
each, and the room its rule has left for insured loans (10% of its worth less the loans it holds). The player orders
a kind for next month's sale: it buys ahead of the rule at the fund's own price, where that is at par or better or the
bank is short of capital, its cash held until then; what the sale does not take is dropped, and Cancel withdraws it.
Insured loans bought by order count against the rule's room; the order is held to the fund's cash, not to the room, and
the ticket says it can take the fund past its share. The card stands on the loans' own page too. Before,
the only order was of any kind and the month's insured sale took it first (REV-LP1 P2-9). The orders by kind are
saved beside LP1's (no format bump). The default playtest's eight trace CSVs are byte-identical to 0.9.309's: no 80
owed. PackageCheck 9 and 10 (the hand played), FinancesPanelCheck 17, SaveFileCheck's LP4 lines.

### 0.9.310 — GSS1, A kept page's scroll holds when a month turns — 2026-12-09, ready, see docs/queue/GSS1-notes.md
KeptCheck's three scroll reds (Government's Spending page at months 5898 and 7117, Lending wide at 7384): two of
three proven to one cause in Kept.Places, 5898 by class. A place at the foot was put back at the foot whatever grew,
so a taller head moved its pixel, and a middle place that a shrinking month clamped to the foot became a foot place.
Now the foot keeps its pixel as the middle does, following only what grows under the words at the window's top (a
row in view and the toasts' room still keep a page at its foot), and a clamped place stays a middle place until the
player moves it. KeptCheck's Lending months redraw through the Bank's real show path, as Government's do; a new GSS1
section proves five cases, four red on main's Kept; FrameCheck 13's foot lines follow the same law. A stopgap: at the
foot a row that comes above the window now slides the rows in view, and the page is a middle place from then on; the
eye's law (anchoring) is KAN1, queued (notes ★2).

### KBM1 — KeptCheck causes its own bond market — 2026-12-09, ready, see docs/queue/KBM1-notes.md
KeptCheck's bond pages (section 60, 62's held bond, KF63's let-go month, Search's pages and the panel's Finances) no longer depend on
the played city having a bond market: KeptBondMarket sells minimum-size native business bonds through BondMarket.issue, by the sector
with the most equity the market quotes, at its clearing coupon, until each page's premise holds, and sells nothing where it already
holds (main's city). Each issue, and the bank's new shares sold through Game.capitaliseBank where its capital is what the book lacks,
closes the books in KPB1's window at the original tolerances. On MED4's empty-market tree, red there on its dry run Sk65M83w, the 15
KBM1 rows of known-reds go green with it (one red left, KLB1's, known on that tree); with business bonds mutated away they are red
under the first fixture. 62's fallback settle and KF63's are not yet audited in a window: KSW1, queued (REV-KBM1 finding 1).
Test-only: no model, save or screen file; the eight default CSVs unchanged by construction.

### 0.9.309 — LP1, Banks selling loans — 2026-12-08, ready, see docs/queue/LP1-notes.md
The bank sells packages of its new loans: half of each month's insured mortgages at par or better, and half of its
uninsured mortgages and card balances less what Policy's new "Retention on loans sold" makes it keep (5%), below par
only when its capital rule binds. The city's fund (by a rule) and investors abroad buy, at part 1
of the study's prices to the cent. The bank keeps servicing for a fee, passes on what the borrowers pay, and
the buyers of uninsured loans and cards bear their share of losses (the treasury still pays insured ones). Laxity
widens approvals, and each loan defaults at the laxity it was made at; buyers stop when defaults run half over
what they are used to. A new card,
LOANS THE BANK SOLD, sits on Lending; the fund's Portfolio holds LOANS FROM THE BANK; the bank's statement shows the
sales' gains, the servicing and the interest passed on. Saved whole, no format bump. New PackageCheck; MoneyPagesCheck 18.
Measured: 44% of insured and about 30% of uninsured loans and cards sold over 30 years, against 64% in US agency pools.

### 0.9.308 — NRG1, The nightly's ring at 4,000 months — 2026-12-09, ready, see docs/queue/NRG1-notes.md
The playtest's ring watch, restated by reality. It flagged industry's mean distance from the founding site farther
than the homes', a near tie whose sign followed the path: red on 0.9.306's night (MA3's city, 56.52 km against 54.80),
green on 0.9.307's. A modern metro's industry stands at or beyond its housing's mean distance, in sectors (Glaeser
and Kahn, Kneebone, the Paris region). In Osaka's 70 km region in 2018, 21% of manufacturing jobs stood beyond the
residents' 90th percentile and 43% inside their median (8% and 55% in 1960). The watch now has two arms. It flags a
ring when over a third of industry stands beyond the homes' 90th percentile, and a rim (Jerus's "industrial in the
outer rim") when under a quarter stands inside their median. It prints the means, the spread, and the ring every 500
months. A new harness, IndustryRingCheck: a ring and a rim are red; sector cities, the night's figures and Osaka's
region are not. No model change: the eight trace CSVs are byte-identical.

### KCP1 — Kept construction marks, Government folds and panel paper — 2026-12-09, ready, see docs/queue/KCP1-notes.md
Bundles KGF1 and KPB1; retires KCP1. Main's construction row is
quiet; a caused hidden gauge residual gets a local layout fix.
Government retains common fold nodes and state across caused low-wealth
transitions. Native households and firms fund panel paper after a real
RE loss, with a paid nonbank subscription causing scarce bank subscribers.
Declared endowments, treasury payments and native receipts close both
money identities through loss, settlement and bank control at unchanged
tolerances; an omitted injection fails the check and a scale control passes.
The scratch proof preserves the ordinary city's advisor cadence.
Five owned reds retired. Untagged; no pixel, model or save change;
the accepted pre-PW8 proof has eight byte-identical default CSV pairs.

### 0.9.307 — PW8, Homes pay for their power — 2026-12-08, ready, see docs/queue/PW8-notes.md
The households pay their homes' electricity to the utility (spec-electricity Q4, Jerus: "yes, its own batch"): each
cell's draw, the homes it leases and holds by the dwellings' cost weights, is struck at the month's end on the share of
the homes the grid lights, at the residential tariff, and paid at the next settlement as "Power for the home", the
eighth fee part (`HomePower`, `HouseholdBalance`); the utility books it (`MoneyAudit` `+ utilities HomePower`), and it is
household consumption in the month's GDP. The tariff (`RateCase`) is heard once a year on a twelve-month test year at
the cost of service, a revenue requirement over the kWh delivered (Bonbright; FPC v. Hope, 1944): the plants' payroll,
what the plants that ran spent on their kWh, and the standing plants' capital at replacement cost, a level annuity at
the planner's real rate over its life, with their repairs, let in only up to the year's peak hour and NERC's 15%
reserve (used and useful; an overbuilt city's owner bears the rest), and the wires; never a short half-block's VOLL
(`UtilitiesHandler.getTariffPricePerKwh()`, `USEFUL_RESERVE`). Real Estate pays the vacant doors' and the lamp-lit homes'
power; the rent's carry, the owners' costs, a condo's fee and the parking's common cost drop it, and the lender counts
it at the tariff as the heat of a house and a condo. A new home clears its tenant's whole cost: the build hurdle is the
carry and the power times the margin, cleared by the rent and the tenants' bill, the gross rent HUD's Fair Market Rents and
the LIHTC cap count (the young city had overbuilt on the power-free carry, a third of its homes empty; `HousingCheck` 8).
In a city founded the 1900 way a home draws the year's power: its building's draw times the year's US residential customer
over today's (EIA's 10,791 kWh a year, 2022), 0.024 of it in 1912, 0.051 in 1930, 0.36 in 1960 and 0.84 in 1980, the series
(Historical Statistics' S 70, EEI's in the Statistical Abstracts) run on until it reaches today's, so the share is 1 from
December 2000 and no home steps at any month; a home proposed, pending or being built enters the grid's, the wires' and the
works' forecasts and its build card at the draw of the month it will stand (`RealEstate.drawScaleAt`, `NewUnit.drawIn`,
`HomePowerCheck` 11). Saved, no format bump. `HomePowerCheck`; fifteen harnesses restated
or extended (the notes, 4, 7, 8, 10 and 11). The reality check: 1.31-2.29% of the households' spending in 1999-2024 (the median 1.65%) against the
CEX's 2.3%, LongPlaytest asserting the median modern year at 1-4% (the floor lowered for the draw, a quarter to two fifths of a real
home's, until HDY1) and no year past 8.71%, the highest national share Eurostat records (HICP weights, Bulgaria 2004),
the guard against the shortage price passed through, 25-33%; PWP1 (the
playtest's short grid) and HDY1 queued.
Bundled: YTR1, the young city's broke-treasury trap (the orchestrator's call of 2026-12-09, PW8 notes 15). The test player
(`GovernmentPlayer`) read the government's wealth with the vault's foreign reserves and the fund at its marks, and gave the taxes
away while the treasury's own cash was nil; with the profit and sales taxes at nothing, the playtest's ground rule refused
every ground bond, the land ran out and the young city held at 5,000-8,000 people. It now reads the treasury's own position
(`positionYears()`: its cash, the fund at book, less the debt, the vault left out) and gives nothing back while its cash is
under a month of its spending (`CASH_MONTHS`, Canada's Department of Finance's month of net cash flows); `GovernmentPlayerCheck`
causes the three readings that misled it. LongPlaytest's city now grows on: 9,797 people at m604 with $24.9M in the
treasury, 22,549 at m754 and 3.78 million at the end (main's 1.39 million). In 16 seeds, the share of the months m400-m840
with the treasury under 100 falls from 0.12 to 0.01 on main and is 0.02 on PW8. The bank's rescue warrants, the fund's mark
that spiked, are queued as WRT1.

### 0.9.306 — UXE3, The console's laid-out debt cells — 2026-12-09, ready, see docs/queue/UXE3-notes.md
The bottom console budgets complete snapped figure minima in integer device pixels against the widths HBox actually allocates, and repacks when those widths or the device grid change. Debt cells stay inside their wings, exact fits retain the last figure, and a one-device-pixel shrink drops it at 100%, 125% and 150%. The original guards, first-figure rule and type scale remain. Caused checks and settled same-main before/after pictures cover both city scales. Interface only, with an unchanged default playtest trace. Retires UXE3 from Queued.

### 0.9.305 — UXE2, Words at an edge on single screens — 2026-12-08, ready, see docs/queue/UXE2-notes.md
Research's lead times turn to the other side of a dot near the plot's edge;
Finances keeps both endpoint dates inside its price path; the map's unlinked
island chips stay whole at the top and bottom of the view. Type sizes stay
the same. BorrowBench now sees either ellipsis and an emptied word. Rankings'
endpoint ranks already fit, and FinancesBench already detects both ellipses
and empty text; caused guards retain those cases.
The seven uncertain sites were read in caused cities. Interface only.

### 0.9.304 — LQ3, the fortune's other spending, a study — 2026-12-08, ready, see docs/queue/LQ3-notes.md
The fortune's other spending: on main 0.9.303, three played cities put consumption at 28.6-34.7% of
GDP and the counter below BEA's other-goods mark. Switched external prototypes price local services,
meals and travel; replacing an existing bill does not add consumption or prove the later wealth
path. Five calls recommend building service destinations, keeping the meal term, deferring an
automatic .4 share and reconciling the consumption boundary. PCB1 and LQ4-LQ6 are proposed in that
order. No model, save, resource or screen change.

### 0.9.303 — MA3, Manufacturing and Automotive: the books in line — 2026-12-07, ready, see docs/queue/MA3-notes.md
The eight works of Manufacturing and Automotive buy what their industry buys besides their recipe: BEA's purchases of
fabricated metal, machinery and motor vehicles less the game's own lines and the recipe's goods, from D$146k a month
for the Fabrication Shop to D$6.3m for the Assembly Plant. They are built at their industry's census assets a sale,
0.29 to 0.41 of a year's sales where they stood at 0.63 to 1.23, and the Machine Works runs a machine shop's crew, 117
posts where it ran 173. Both sectors' planners weigh the purchases as the Wire & Cable Works' insulation, and the
sector page shows them apart from the steel. At the literals' mid-band each keeps its industry's margin: the
fabricators 17.5% and 22.8% against the census's 20.4%, the Machine Works 17.0% against 17.0%, the car plants 18-21%
against BEA's 13-19%. A Machine Works exporting at the floor no longer pays: machinery's band runs further under its
price than its industry keeps. Its 80 against 0.9.300 passes, hard criteria 10 of 10, its people level with the
baseline's; two of its sixteen cities stay under 60,000 people at m2400 against one, so MA4 follows (docs/ensemble/MA3.md).

### 0.9.302 — HO5, The home market and the household's books on the screens — 2026-12-08, ready, see docs/queue/HO5-notes.md
Household money gains THEIR HOMES under the families' debt: how many own and rent, what a home costs at the month's price,
how many years of a household's gross pay that is, the month's sales and how many months the homes for sale would take to
sell, who owns by stage of life against the share who would, what the owners owe against what their homes are worth, and
the owners who traded up or down. The Bank's Lending gains the families' two books under the borrowers, THE FAMILIES'
CARDS and THE FAMILIES' MORTGAGES: each book, its rate, what is late or behind, and the month's lending, repaying and
losses. Every figure comes from HousingView.homes(), REU1's view extended to the owners, the market and the bank's books,
and both pages keep their nodes and scroll across the month (KeptCheck 115). HousingViewCheck 11-13 pin each figure to
its getter on a city that causes it; MoneyPagesCheck 17 the books' words. UI only: the trace does not move.

### 0.9.301 — KLB1, UI: a kept node keeps the layout of its last use — 2026-12-07, ready, see docs/queue/KLB1-notes.md
UI: two states of JavaFX 21's own that no draw sets, mended in Kept's factories (RES5's dry run, KeptCheck 31 and SectorPictureCheck 8).
A label emptied after it had words keeps its skin's wrap size, so its empty line went unclipped (a hidden segment label 0 x 15 kept,
0 x 0 new): `Kept.newLabel()`, whose text goes with its words, now makes every kept label that can empty (SegmentBar, the construction
gauge, CohortBars, MirrorRows, ReplayMode, MapView, FoundingScreen, ShareLadder). A Text's height depended on JavaFX's JVM-wide string cache, which
hands a label's centred line metrics to a plain Text of the same words and font ("132k t" 15 px against 13): `Kept.text()` gives a
picture's words the centred bounds, one height always, the words where they were (SectorScreen's runs and halos). Turning the cache off
was rejected: it cost kept pages 1.4 to 2 times their month. KeptTextCheck, new, causes both: 8 of 25 FAIL on main, all OK here.
Interface only; no pixel moves. TXH1 queued (a measuring Text's height under the same cache).

### 0.9.300 — HO2, Owners through life — 2026-12-07, ready, see docs/queue/HO2-notes.md
An owner whose stage of life changes now trades its home. When the young turn 35 or a couple retires, the homes they
bring into the new stage are weighed against the door that stage would choose. Where it has more bedrooms the owners trade
up, where fewer, down. Those who can buy that door at its quote, their home's equity put down beside their savings under the
city's lending rules, seek a home of that size, and those who buy one put the old home up for sale, as a mover lists once
it has its next door, under a new kind of seller, a trade (HomeMarket.Kind.TRADE). It is listed from the next month and
closed when a buyer funds it: the loan is paid first and the rest goes to the cell's savings (MoneyAudit's
HomeSaleProceeds). An owner who cannot buy, who finds no door that month, or whose home is worth less than it owes, keeps
it. Estates and leavers already sold through the market (HO1). HomeMarketCheck section 45 proves the trades on a live
village, every month audited and each guard red by its own mutation; it is red without them. No saved field, no format bump.

### 0.9.299 — KMW1, a kept node resets the sizes it does not own — 2026-12-07, ready, see docs/queue/KMW1-notes.md
A kept page hands its nodes back by class and by order, so where a row before a node came or went the node was another call's, and it
kept the min width (or any size) that call had set: MED3's land office kept "THE LAND IS NOT BOUGHT" at -fx-min-width USE_PREF_SIZE,
which a page built new lacks (KeptCheck 33). Kept now owns a stock node's six sizes by its draw (JavaFX's nodes and its own boxes):
what its last draw's code set and this draw's did not goes back to a new node's, told by JavaFX's style origin, with no invalidation
where the draw sets the same size again. A size the node was born with, one a listener set, a bound one and a styled one stay, and a
node of the game's own class keeps its sizes (HousingPane sets its height only when its picture changes). Pieces.prefSize, SheetTable.fit
and Settings.square set an unchanged size through its property rather than skip it, so their draw claims it and no layout is asked.
KeptSizesCheck (new) causes the case for each size, red on main (7 of 44), and counts the layouts an unchanged redraw asks. KLB1, the
same law on another property, needs its own mend at the call and stays queued.
KeptTimingCheck hard on the box: 34 of 34 within their dials, the nearest Real Estate's Operations 10.7 of 15 ms.

### 0.9.298 — MED5, Health: dialysis — 2026-12-07, ready, see docs/queue/MED5-notes.md
Kidney failure has a saved pool (KidneyPool). People enter it by age at USRDS's 2023 incidence, the adults at their own
since 1980, held before. Dialysis (M4) serves it at general care's coverage along a ramp from March 1960 through the US's
served shares of 1980 and 1990, whole by 1999. The served die at USRDS's dialysis death rates inside today's base. The new
patients it does not serve, all of them before M4, are booked as kidney failure's dead. So that they are not counted twice,
today's base loses the dialysed's dying until the ramp serves them, at Canada's incidence: from the coded kidney dead, up
to each band's treated incidence, and from the other causes, the 37% of the rest that US certificates code there. By age a
city before dialysis then dies of it within the US's early-1950s record (85 and over: 382.3 a 100,000 against 309.0 to
442.2). A city that finds dialysis early, or keeps its general care, loses fewer. The pool ages and leaves with the cohorts
at the month's end, so a reload plays on unbroken. An old save starts it empty and it fills, with no format bump.
Its 80 against 0.9.293 passes, hard criteria 10 of 10, its people level with the baseline's (docs/ensemble/MED5.md).

### 0.9.297 — PX2, the + floor at a join along the cut — 2026-12-07, ready, see docs/queue/PX2-notes.md
A district plan's join along a cut (shore()) no longer meets a street in a T
within LATTICE plots of a +: the walk goes on, or the dead end waits as a stub
for the ground past it. On 0.9.208's MapCheck 1 city two joins made the spine's
clamped end a T 3 plots from a +; when the strip past the cut was bought the
spine ran on through it, a + FB5's floor kept. Main's played cities had moved
past the pair, but its pinned input still drew it. PlanCheck 12c causes the case:
74 of 448 boxes break the floor without it, every check holds in all with it,
no box moves, no house is lost. The four PX2 known-reds rows come off. Map only:
LongPlaytest's eight trace files are byte-identical over 300 months.

### 0.9.296 — REU1, The Real Estate page: pictograms and the model's figures — 2026-12-07, ready, see docs/queue/REU1-notes.md
Real Estate's The month opens with THE HOMES. A bar per form shows its homes to one scale, in five parts: lived in by their
owners, owned and empty, held by estates and leavers, Real Estate's let, Real Estate's empty. Homes listed for sale are hatched
inside their part, homes on site dashed after it, with one mark per form, never a tile per home. Shared parking reads S = I + L
+ V beside the cars with no bay. Eight cells give the month's own figures: let and sold by seller, for sale, who was left out,
the landlords' books, what owners paid, the common accounts, parking and on site. The wide page adds the listings by seller,
ask and age, and a table of every class with its rent, quote and staleness. HousingView and HousingPicture are pure, and
HousingViewCheck reconciles five caused fixtures (empty, mixed, parking-short, unsold, household-owned) to the model and a
saved twin. HomeMarket.commonDue is a new read-only getter. No model step, saved field or format changed.

### 0.9.295 — R1g-H, the 1900 home once mortgages exist: bought or rented (a study) — 2026-12-07, ready, see docs/queue/R1g-H-notes.md
A measure, no model change. The playtest's 1900 city owns .004-.131 of its homes by window (.056 over 1910-1930), against the census's .30 (1901) to .46-.49 (1921-1931) for a Canadian city, mostly owned outright on loans of half the price for five years; today's city .20-.23 past its 100th year against 66%. What holds the 1900 buyers is not the mortgage: from about 1905 to 1960 the town's working households spend .5-.95 of their take-home on food (42.5% of a 1901 budget, BLS) and the cards take more, so the cash test fails 91-95% at any price, and a home costs 1.05-3.0 times its rent to keep. The loosest credit terms the dials allow add a fifth to the share; the record's halve it. The 1900 home stays rented for now; the cause is queued as VB1, the 1900 terms after it. The probe that measures it, on the playtest itself, is `docs/studies/r1g-h/`.

### 0.9.294 — CL7, the industry ring counts every box the map draws — 2026-12-07, ready, see docs/queue/CL7-notes.md
LongPlaytest's ring watch (CL3) now counts every box the map draws: each
district plan's, and the band's packing at the city's edge, which lives in the
band's Pack and was never read. On 0.9.290 at seed 0's m4000 that packing is
103,991 boxes, 30% of the drawn city, nearly all homes near 80 km. Counted, the
nightly's ring is green: industry 54.84 km against the homes' 57.63 (the plans
alone, 53.39 against 46.62), and on 0.9.292's city 43.53 against 67.94. Seed
1's child turns red on 0.9.293's city. The packing deals the largest footprint
first from the farthest tile, so 155 packed industry boxes stand at 18.92 km;
it stays a known red under RIM1, queued for the packed rim. The brief's tries
were measured and reverted: (a) moved the ring the wrong way; (b) stayed red
and moved standing buildings. The flag is unchanged; no model figure moves.

### 0.9.293 — MED4, Health: polio — 2026-12-07, ready, see docs/queue/MED4-notes.md
Polio is a cause of death (health.md §5, §10.3, ★6 (a), deaths only). `CausesOfDeath.Cause.POLIO` is a cause of 1900's kind on Canada's own years: the ordinary 0.5 per 100,000 before 1927, then a figure a year 1927-1965 from PHAC's cases and the Year Book's deaths (1953: 481 dead, 3.25 per 100,000; a year with none found takes the Year Book's 1953 pair of what PHAC counts, all cases to 1948, paralytic after), none after. Its dead fall July to November (93.8%, Serfling and Sherman 1953, PO-32) and move from small children to adults between 1926 and 1953 (PO-3, Texas 1952 for the under-fifteens, PO-33). M3, the Salk vaccine, is its step: x.003 over ten years from April 1955, the row's month, so a city that finds it in 1940 has no 1953. A twelve-cause save is read as it was, nobody dead of polio. CausesOfDeathCheck section 16, each guard red by mutation; MedicineCheck's M3 a step.

### 0.9.292 — RES5, Real Estate's homes sold standing, and every unsold ask lowered 1% a month — 2026-12-07, ready, see docs/queue/RES5-notes.md
On main a landlord that could not make its homes pay held them for ever: HO1's no-demolition rule refused the exit and nothing was
listed, and an estate's or a leaver's ask stopped falling at 80% of the class quote and rose with it. Now the ordinary and the
distressed rules put Real Estate's homes up for sale standing (`HomeMarket.Exit`, saved), vacant first and the let ones to their
own tenants alone; no structure, land, material or debt moves until a buyer funds a close, a short sale is paid from its spare
cash or refused, and it builds and buys no homes of a kind it is selling. Every seller's row asks its own price, a point of one
grid tied to the tick, today's cent at the founding's level, so a city at any price level asks on the same points: struck at the point at or under the quote, joining the seller's row up to two points under it, then a
point (1%) lower each unsold month down to the tick. So each home asks its own schedule less under 2.9701% (1 - .99^3), once, and no ask ever
rises; a currency reform scales the grid and changes no row. Slot 6 with 2% of its homes put up: 96% sold in five years at 1%
(67% at 0.5, 98% at 2), 33 months on the market. The run found let homes for sale sinking the quote 4% a month, mended.
A month 822 -> 803 ms beside other runs. REV-RES5's four findings and both delta looks mended (tenants see every ask, their unmet asks lean no
quote, no meeting lifts an ask or cuts one past its stated bound, no ask under the tick, the reform keeps the market). RES5Check,
22 sections, each guard red by mutation.

### 0.9.291 — MED3, Health: the medical rows' steps — 2026-12-07, ready, see docs/queue/MED3-notes.md
The medical rows now move the causes they act on (health.md §10.2, ★4 (a), ★5 (a)). `CausesOfDeath.STEPS` gains insulin by band (teens .58, adults .931, DK-9), angioplasty, statins and the workplace smoking ban on heart disease in adults and seniors (Ontario's decomposition, HD-24), imatinib and checkpoint immunotherapy on cancer from the teens up, and PCV7 on babies' pneumonia (.61, G-M9). Each factor is a sourced dial computed from its parts. History holds each step: the diabetes knots at 1922 and 1925, and a babies' pneumonia history to 2006, added to what the swing keeps. A city founded the 1900 way that finds a row ahead of the world takes its step that many months early. `research.json` gains M11, M13-M18, M21, M22 and L6 in date order, all in `MedicalRows.CODES`; M14, M15, M16, M18, M21 and M22 are dated entries that move nothing. `MedicineCheck` section 8 (233 assertions, five mutations red), `CausesOfDeathCheck` sections 12-14 restated, and `ResearchCheck`'s counts restated. No save change.

### 0.9.290 — UX26, The chain's Picture, every sector together — 2026-12-06, ready, see docs/queue/UX26-notes.md
Sectors > The chain opens a combined Picture in Wide: every sector on its stage,
its works and stocks beside the month's trades, bought abroad at the left and sold
abroad at the right, on one dollar scale. Imported, Exported and The balance name
the sale record's measure; Only abroad and a good's recipe path light its nodes and ribbons.
The existing camera pans, zooms and fits; tap a sector for The month or double-click
to focus it. By stage and the breaks stay beside it. After a load the structure
stays and the next month brings its ribbons back. Interface only; no model or
save change.

### 0.9.289 — AP13, a played city's islands: each island's bridge survey kept, and its seeds found once — 2026-12-06, ready, see docs/queue/AP13-notes.md
Jerus's slot 6 (19.1 million people, 42 islands no bridge or port links) took 14-19 s a month, 86% of it the islands
notice's bridge surveys: the game kept one survey, so the twelve islands a crossing reaches evicted each other every month,
each survey read `World.idsNear` afresh for each of the city's 119,808 owned tiles, and the Build screens' quotes found
their island evicted (1.1-1.2 s a redraw after a month). Now `Game` keeps a survey per island under the one key (the
landmasses' version, the land's stamp, the `CityLand`, the harness's ground), all dropped when it moves, and `BridgeGround`
finds every landmass's seed tiles in one pass per ground. On the slot 6 copy beside other builders: a month 27 s -> 1.4 s,
the first 102 s -> 23 s, the 42 islands cold 83 s -> 4.2 s, the Build pages after a month 1,959 and 1,910 ms -> 158 and
28 ms. Not one figure moves: the copy stepped six months saves the same but for its time, the 4,000-month trace's md5s are
the same. `BridgeCheck` 8; each raise red by mutation.

### 0.9.288 — MA2, a manufactured good's world band held to its chain — 2026-12-06, ready, see docs/queue/MA2-notes.md
Fabricated steel, machinery, cars, vans, rolling stock and trucks sell at their chain's price where the city stands:
their input bands at the city's site and berth by their shares, plus their own part on the manufactures level (MA1's star4).
The hold is the city's view in refill; nations' January, mill and buyer prices and every other band's formula are unchanged.
The real policy rate's gap from neutral builds a stance over a year, lowering expected inflation under tightening and raising it under easing (MTR1).
The stance is saved in the anchor's tenth slot; older saves start with none, with no format bump.
Bank resolution quotes the payment at the saved leverage rule against the exposure its cash creates, accounting for clearing an overdraft first.
A bank whose earnings have restored its capital recovers through the native rule without another payment or ownership change; thresholds stand.
WorldMarketCheck's held-band mutations, ExpectationsCheck's channel/save cases and CreditCrunchCheck's native rescue cases cover the model.
Fresh80 against0.9.286 passes M1/F1 10/10 and24/25 active criteria; docs/ensemble/MA2.md records30a550c84, preserved after the reviewed default-neutral dial mend.
Fresh native ALL300 has19 exact known assertions and no NEW; Replay0, Credit108 and the reviewed model stand; the sealed run is retained for guarded reuse.

### 0.9.287 — UX23, Policy, History, Rankings, the city, Alerts, Construction, the map card and the opening redone — 2026-12-06, ready, see docs/queue/UX23-notes.md
To UX19D's picks. Policy is a panel beside the map: on top what needs a decision, then five areas. Taxes is one page (the
take, one linked dial for the three income rates, property apart, the other duties as rows) with Who pays docked beside;
Wages the floor on the line of the wages that judge it; Credit, new, the bank's rules and the borrowers' on tracks;
Promises one list by whom, worst first, a row docking its page, and The money as a Sankey (PromisesFlow); Research one
page. History is one chart with its picker; Rankings a panel, the place above and what it takes to pass it; each alert
mark carries its figure, and Alerts has the counts and the oldest on top, its rows grouped. Construction: the builders,
the queue's own gauge, Sites and Timeline one list, Pull down docked. The map card leads with what a building does and
its ways on (Pull down, Light it); the lit card dims the rest of the map. The opening is one page. Money's policy rate
and reform open UX22's The dials, Zoning UX21's Land office. Interface only: the playtest's trace is byte-identical.
The full native picture sets are kept in the trailer folder; nine representative pairs and every SHA-256 are in docs/queue/UX23.
Compact marks commit once per redraw; restored Letters checks cover notice reuse, fresh-page equality and scroll through new mail.

### 0.9.286 — CBAC1, the central bank's paper at amortised cost — 2026-12-06, ready, see docs/queue/CBAC1-notes.md

The central bank carries the city's paper at amortised cost. A purchase premium or discount is earned off by the interest
method over the paper's life, to the first call on a callable line. A sale or call books its gain against carrying amount;
at maturity the paper carries par. The balance sheet keeps face and unamortised premium separately, and income shows the
month's amortisation. The ladder's gain, book card and ratios read cost, including the paper-amortisation ratio.
Old saves carry their paper at face, the figure they carried before; fixtures prove purchases, yields, sales, calls,
maturity, saves, the held pair, remittances and conservation to the cent. The rule's neutral remains main's.

### 0.9.285 — UX25, every sector its own picture, as full as the steelworks' — 2026-12-05, ready, see docs/queue/UX25-notes.md
The fourteen sectors with no picture of their own (every one but the refinery and the materials industries) now open their
The month on one: what each bought and from whom (each seller off the trade record, the world, its own works, its store),
each kind of works filled to its run with the gate that binds and what one more would face, what it made and who took it,
and what it holds under its roof (a shop, a kitchen, an office, a site, a depot). The seven goods makers are drawn in tonnes,
with the water a bottling plant adds and the oil a well no longer gives; the rest in money, the value they add split into
the income statement's own rows. It zooms and pans like the Sankeys, and a click on a seller or a buyer opens it. Gold
Mining joins the materials industries' pictures, the tenth. The money Sankey on The month is gone: the picture took its
place. SectorPictureCheck holds each seller's and buyer's money to its origin and every shipper's freight bill
to Freight's. Works and goods balance through months with costs above sales or returned payments, in a
young town and the playtest's city.

### 0.9.284 — HF1, the families keep their own: a lost job, an eviction, the newcomers — 2026-12-02, ready, see docs/queue/HF1-notes.md
A lost job no longer splits a household (Jerus's Ashbourne finding 16): the housed out of work are built into the families with everyone else, and only those who live alone are a household of the out
of work's own, keeping their door; the record is struck before that split, so a layoff moves no household. An out-of-work adult at a family's table is no earner at its tier: the tier's EI at the
tables goes on its row and to its households by their out of work, the rest by their earners, and a family bids for a home on its earners' wages and that benefit, not on a wage for every grown-up. The
households the city counts (the history, RealEstate's count, the People line, the HOMES need) are the families' and the alone's. The broke who leave the city take their households' children (DRC1),
and the children left over are placed with their adults while they last, in a month short of adults taking one from a household of adults alone (ORB1). On AshbourneCheck 4's 16% layoff the households
move -0.13% where main's moved -7.96% and the doors sought +4.07%; the played town's orphans stand at 0 to 0.35 where main's rose by 10.7 at an eviction. Across the 80 HF1's cities hold fewer people:
their medians stand at 0.66 to 0.93 of the base's by policy on 0.9.282 (twins on the same seeds, about the draw). One town runs the other way: the 1900 default city stands at 2.7 times main's by 1951
(6,456 people against 2,357), and it is that town's path. Its first bakery comes three months sooner and larger, the landlords build homes for the posts, and main's run out of land for eighteen
months. It is not that fewer of the broke leave: HF1's city loses more of them. Settles DRC1 and ORB1. FamilyModel's save gains a tail, no format bump. The Investors' share ladder clears hidden text
and the Land office resets its short-buy heading on kept redraws.

### 0.9.283 — UXM1, the map's half of UX21: plants lit, the traffic lens, the chain's call-outs — 2026-12-05, ready, see docs/queue/UXM1-notes.md
In the panel, the Sectors list's row under the pointer lights its sector's plants on the map beside it, red where the
sector is losing, the map's key saying the loss a month; a sector's The month lights its works as before, and the row of
ITS BUILDINGS under the pointer its own kind alone. A traffic lens tints every street by the streets' one flow (the
model keeps the city's, not a street's: red congested, amber busy, green clear; far out, where a district's plan is
let go, the paved streets its far picture draws), its key the flow and its thresholds:
Traffic in the console's card of the lenses, or Roads' "Traffic on the map"; None puts it out. The chain in the panel
has call-outs at the town's edge: what the businesses buy abroad, and where the chain breaks, coming in at its west, and
what they sell abroad going out under it. Interface only (ui/MapLenses new), the trace unchanged; MapHooksCheck 18-21 and 13's last line.

### 0.9.282 — DK1, the share desk's room when its book is full — 2026-12-03, ready, see docs/queue/DK1-notes.md
The share desk takes no lot from a limit's leftover that is only rounding. RS1 resolved its room under the caps at the cap's own size, but a cap on the bank's equity carries the rounding of the assets and liabilities equity is the difference of: on HN1's path a full desk's rooms ran to 158 steps of the cap, and DenominationCheck's twins took different dust lots from month 176. Each of the desk's rooms - under its caps, its bank's capital to spare, and its excess over the caps - is now resolved at the size of the bank's balance sheet (Exchange; Bank untouched). On main the capital carry's one-step residue bought 4.7e-8 shares of Real Estate in month 1912 of the default playtest and set its closing price; no longer. ExchangeCheck DK1-1 to DK1-3 cause each, red on main; DenominationCheck's decade on HN1's path holds to 1e-13, from eight lines red. No save format change.

### 0.9.281 — NRD1, the nightly's two new reds on 0.9.279 — 2026-12-05, ready, see docs/queue/NRD1-notes.md

A month whose figures are not finite no longer poisons the city's hot money. When the city's rate or GDP came out as
NaN for one month, the hot-money stock took the NaN and kept it, and saved it. It reached the bank's foreign deposits
and equity, and since LE1 (whose wholesale spread reads that equity) the household rate too. So PrizeCheck's blocked
month (cash set NaN by the check's own hand) threw "Invalid housing quantity" the month after, bisected to LE1. Now
such a month moves no hot money: the stock stands and last month's spread holds (CapitalFlowCheck section 10, red by
mutation). KeptTimingCheck costs every page of the fund, one since UX22, and fails at once on an exception: section 68's
two-page index had thrown and hung the night's hard timing to its 1,740 s timeout. The layout watch's m2002 move
is BMV1's class, red on 0.9.273 too; its case and a lead are in BMV1's brief.

### GCL1 — the display harnesses' spurious GCLocker out-of-memory — 2026-12-05, ready, see docs/queue/GCL1-notes.md
Three dry runs (AP12, UX22, UX21) were lost to `Retried waiting for GCLocker too often` and an OutOfMemoryError in
MoneyPagesCheck or MapHooksCheck, each green alone. JDK 21's G1 gives an allocation up after three waits on another
thread's JNI critical region (`GCLockerRetryAllocationCount`, 2, a diagnostic flag); on Monocle the software renderer holds
one for every Pisces draw, and the collections it puts off fill the heap late in a run. AllChecks now starts every harness
JVM on JDK 21 with `-XX:+UnlockDiagnosticVMOptions -XX:GCLockerRetryAllocationCount=100` (`AllChecks.GCLOCKER_RETRIES`;
JDK 22's region pinning, JEP 423, needs none, and the guard drops it). A probe at the suite's three at once gave up 24
times in three JVM-minutes at 2 (51 on the box), once at 5, never at 10 or 100, for the same work; fewer at once did not
help, and 32 MB regions cost 18% of it. KnownRedsCheck 9: a real leak beside four threads in critical regions still ends
red within 30 s. `docs/gatebox.md` names the options. Untagged: the game does not change.

### 0.9.280 — UX21, Sectors, Infrastructure, the Land office and Zoning redone — 2026-12-04, ready, see docs/queue/UX21-notes.md
To UX19B's picks. Sectors opens on three tabs: The economy (UX20's page), The list
(every sector from `SectorsView`, sorted by what it kept, lost or runs, each with its icon, its month's move and the gate that
holds its plant, the bare sectors folded by why) and The chain, new (what is bought and sold abroad, the chains by stage, where
each breaks). A sector has three pages. The month: what holds the plant as six tiles, the binding one lit with its door, and
its buildings. The books, its switch Picture | Statement: the Picture, its money as a Sankey whose every band opens the Statement at its row, with the sheet
card and the cash bridge; and the Statement, profit or loss, financial position, cash flows and changes in equity on one
page. Investors: the word with Construction's door, the shareholders' four figures, the share as a ladder. The old Income,
Balance sheet and Cash & debt pages go; a door by their names lands on their statement. Infrastructure has four modes (Roads,
Transit, Freight with the carrier moved in, Ports); the Land office two tabs, Buy ground as one page (buying from the map
kept) and Zoning. No two sectors share a look-alike icon. Interface only: the playtest's trace is byte-identical to main's.

### 0.9.279 — UX22, Finances, the Bank, the central bank and Trade redrawn — 2026-12-04, ready, see docs/queue/UX22-notes.md
The money screens drawn to UX19C's starred mockups. Finances: the city's fund is one page, and it
can pay out What it earns instead of a share of its worth (saved; an old save reads the old rule).
The Bank: one switch between the commercial bank and the central bank; the bond market moves in;
Lending tints the map by its loans' tone; Its books reads as Picture | Statement for both banks.
The central bank: inflation against its target is the Overview's verdict, with six cells of what
it sets and Money docked; The dials are one home for the rate, the market's path, the currency's
five ways and reform with a preview of what a figure would read. Trade: the three gauges a shock
is judged on lead its overview; The vault and the $ is one page, with a floor under the vault
(keep 3 or 6 months of imports, saved, off by default); What we trade draws the goods by partner
as Sankeys; Partners fits a figure of any width. The default trace is byte-identical (LongPlaytest
2,405 months), so no ensemble and no format bump.

### 0.9.278 — UX20, People, Household money, Services and Government redone — 2026-12-04, ready, see docs/queue/UX20-notes.md
People, Household money, Services and Government are redrawn to the UX19A mockups. People has one head, its alarms with
doors, and six groups. Household money is everyone's month as one matrix of shapes and pay tiers, by what is left over or
by months of cover; a click opens a household's month as a Sankey (`HouseholdFlow`), and the statement now prints its fee
parts, home fuel and parking, so it foots. Health, Education (Overview, Schools, After school; the ladder moves here from
Policy › Wages), Utilities (the water works' power one internal line) and Safety (the forecast of one more station,
`Crime.oneMoreStation`) are new pages. Government's month is a Sankey (`GovernmentFlow`, `BudgetLines`). Each tax shows its
rate, and Spending's lines and the debt are a statement. Output moves to Sectors › The economy, its first tab. The playtest
trace is byte-identical to main's, so no ensemble. BooksPanelCheck, PanelPagesCheck 5-9, 11 and 12, KeptCheck, SankeyCheck,
HouseholdCheck, CrimeCheck and GovernmentViewCheck cover the new pages, and every new check is shown red by mutation.

### 0.9.277 — UXE1, no word at or past a drawn edge — 2026-12-04, ready, see docs/queue/UXE1-notes.md
Jerus, 12-03: "some words are right on the edge, and sometimes outside". Every chart's decision flags now place their words
whole inside the plot: to the flag's right where they fit, turned to its left near the right edge with the pennant, else the
flag stands bare and its card says them; never cut (UX22's pictures: "Bough...", "Bought $3.22B..."). The basket's mark word
and a recession's name likewise. The toasts stand above the bottom console wherever it reaches their corner, and above its open
card (the bank-failed toast lay over the console's figures). Quick build's row in the console fits its wing: the advice's tiles,
then YOUR LAST's, as many as the wing holds, an empty group's words under its caption (Jerus's 1928 city: More and its chooser
stood over the money wing's "MONEY AND DEBT" and its figures), and its wings are laid out again after the window is resized
(on 0.9.274 a shrunk window left them blank, icons piled in a corner, while nothing else changed). DrawnEdgeCheck asserts all
of it at 1920 x 1080 and 1536 x 864, the console's wings at 1920 x 1200 and 1536 x 960 too, in the young town and a city of
millions and on a chart drawn by hand, each assertion shown red by mutation. Interface only.

### 0.9.276 — LE1, the commercial bank's three: connected groups before the large-exposure limit, its own wholesale credit risk, overdue window principal (with BFW1 and BWP1) — 2026-12-02, ready, see docs/queue/LE1-notes.md
The bank now knows its borrowers. Each industry's debt is owed by its four largest firms, sized from the Census's CR4 by Zipf's law, and by the rest. Four companies that control two industries' leaders count as one counterparty, and so do the four food manufacturers that Industry and Food Processing both read from NAICS 311 (`LargeExposures`). A new saved dial, `BankRules.Dial.LARGE_EXPOSURE` (off; Basel's 25% of Tier 1 its reference; the city's paper and insured mortgages exempt), resizes or refuses the shortfall loan, the project, the interim loan and the bond desk's take before anybody spends. One firm at its limit leaves its industry's other firms their room; an order of buildings the limit refuses is halved to what fits; a bank with no branches is outside the limit; and the bond desk bids an issuer's bonds together and asks the room again at the fill (REV-LE1). Foreign wholesale money is a twelve-month ladder with a locked rate, a twelfth rolled each month (BFW1). It is priced at the sovereign's quote plus the bank's own spread, 1.05 points a point of capital under target (IMF WP/17/116). It is closed to an insolvent bank or one in resolution: the stock is held and never grows, and the window is asked for the rest against its collateral. Window principal past its due tranche pays OC10 4.2's 500bp increment, once (BWP1). New harnesses: `LargeExposureCheck` and `WholesaleFundingCheck`; four bank harnesses restated to the new law. The fix that a loaded city's bank weighs the city's paper as the running city left it (`Bank.HeldBooks` carries `cityWeighted`) is LE1's, but it reached main first with LQ2 at 0.9.266.

### 0.9.275 — EDU3, attendance by year, and TG1's guard on the students' grant — 2026-12-02, ready, see docs/queue/EDU3-notes.md
A school in a city founded the 1900 way teaches the share of its age who went that year (`SchoolAttendance`, NCES's Digest of
Education Statistics 2022, tables 201.20 and 201.10, the year's ratio over today's): in 1900 three children in four at the
common school and one teen in ten at the high school, every one by 1991 and 2020. So 1900's town founds with its high school
(`Education.FOUNDING_HIGH_1900` .102) and seats its common school for the .758 who would go, its diplomas count off the
apprentices' quota, and the build advice sizes a school for who would go; a city founded today's way is unchanged to the bit
(SchoolAttendanceCheck). TG1 and TG2: no money is handed to a households' row with nobody in it. A grant on TUITION_SHARE pays
nothing with no student counted (LongPlaytest's industrial city, m137, 0.48), its back pay waits for a student, and wages on a
post filled after the census go to the tiers the census counts (the 1900 city, m414, 0.35; EducationCheck 13b and 13c).
The ensemble: a 1900 founding grows more slowly from about 1922 to 1960, while the town graduates at its year's rate and the
works staff to today's bands (on 0.9.274, 32 seeds against main: 1.77x at m402, 2.07x at m480, 2.04x at m600, 1.7x to m1200), level by m2400.

### 0.9.274 — MED2, health: today's causes — 2026-12-02, ready, see docs/queue/MED2-notes.md
Heart disease, stroke, cancer, diabetes and kidney failure are named shares of each age band's deaths of age, at Canada's
2024 rates. Pneumonia, TB and children's diarrhoea are named at today's level past 1980. Each cause carries its history,
so the adults' deaths of age run at 2.3 times today's in 1951 and the seniors' at 2.1, and every band's at today's from 2024.
Babies' and children's causes are names only. The elders' heart disease and stroke are fitted to Statistics Canada's 1921,
1951 and 1981 life tables; each fit is the floor, today's level, held to 2024. On 0.9.267 the elders stand +41%, -10% and
+36% over the three tables. Against a control with today's history off on the same main, MED2 moves the 1981 elders by
+42 points on 0.9.258 (from -3.1%) and by -28 on 0.9.267 (from +63.9%). Between those mains the control moved 67 points and
MED2 2, so that error is the default city's elder care, not pneumonia (at today's level by 1980) and not MED2's own base
factor of 1.10; queued (LTC1). In every month the named causes and the rest sum to the base by band (CausesOfDeathCheck,
and the playtest's audit). The Services table lists the five with their 1900 rates; its notes follow the model: the TB
sick while TB's 1900 excess kills, and from 1980 the diseases of 1900 down to today's level. An old save keeps its seven
causes.

### 0.9.273 — KFS1, Kept and Sankey premises a moved city leaves uncaused — 2026-12-03, ready, see docs/queue/KFS1-notes.md
A chart keeps the lines it put in panes of their own in its session setup, by key, beside its window and the player's
places, so a page built new, a screen come back to or the chart opened full size lays its panes as the chart the player
left: on HCT1's city the debt and forces cards' doors drew a line "own" kept and "left" built new. Another city opened
clears that memory. KeptCheck's bond book measures its closed size in the month its levels open (it had 344 lines the
month before, 317 open); SankeyCheck causes both balance signs through the policy rate, over the world's (hot money in,
a surplus) and at its floor (it leaves, a deficit). The four KFS1 known reds are retired. Harnesses and the chart only;
the playtest's trace is unchanged. Found in passing and queued as FDR1: a loan taken abroad between presses never
reaches the month's financial account.

### 0.9.272 — PFR1, the power plants' fuel pays its freight, and the order floors count power (with PWF1) — 2026-12-03, ready, see docs/queue/PFR1-notes.md
The plants' coal and oil reached them through `Markets.draw()` with no buyer's row, so no haul was billed or carried
for them: in month 9 of a city burning its own mine's coal, 4,106 t moved free. They are now a shipper (`Shipper`,
`UtilitiesHandler.FuelRow`; `buyPowerFuel()` runs just before `chargeFreight()`): Haulage's leg, the railway's and
the quay's are billed and paid out of the electricity income, to the cent and noted in the audit; Haulage's fleet,
short, carries the fuel first and hires outside carriers (paid abroad) for what its trucks cannot; the merit order and
the planner price it delivered (EIA: transport was 41% of coal's delivered cost to power plants in 2022). The Freight
page lists "Power plants" among the shippers. PWF1: `Sector.runPowerCost()` puts a run's power past the standing
draw (a works making power credited its surplus) in `flowCostPerUnit()`, so the buffer gate, the export bound and the
forecast see it, and in the refinery's cost of a barrel. New PlantFreightCheck and PowerFloorCheck; HaulageCheck,
PowerPriceCheck, FreightViewCheck, the rail and port sums and CopperRefiningCheck restated; four harnesses' fixtures
priced at the cap or 3,900 times the tariff given a real one; PW5-F1's thermal "made nothing" left the law. No save bump.
<!-- PWF1's Queued row goes out by the orchestrator's records push, as KBQ1's and FPA1's did for KPZ1. -->

### 0.9.271 — UX27, the bottom console drawn to its mockup — 2026-12-03, ready, see docs/queue/UX27-notes.md
The bottom console is drawn to UX14's mockup inside its same crowned shell, with a thin line of the accent along its crown.
Nothing in it stands within 8 px of an edge, at full HD and at the laptop's size: no word, door or tile name near the crown,
the foot or a card's side, and a tile's long name drops a generic last word ("Small Childcare") rather than being cut. Its
doors are framed buttons of one size with icons: Borrow in the money blue, Buy back and "Rollover: same structure" plain, each
lit under the pointer and darker pressed. Quick build has two labelled groups, THE ADVICE ("all three ≈ $X", Build Overview's
own total) and YOUR LAST (your orders, else the city's sites, else what it has built most), as framed tiles with counts and
two-line names. The money wing is a row of five figures with sub-lines, RATED in the top strip's colours. The knob is round,
the wing's chooser a sliders button beside it, and folded, the cap carries the build and money icons either side of the knob.
Interface only: every figure is the getter it read before, and every Build still goes through placeRun.

### 0.9.270 — HCT1, homes keep their served order through a currency reform — 2026-12-03, ready, see docs/queue/HCT1-notes.md
Both matching passes group households and homes by their eligible choices and
preference order to rounding, retaining exact affordability and actual bills.
Emergency housing measures subtraction residues against their original stock
and census; a rounding residue creates no new household, group or host room.
Temporary rooms keep the identity of their actual home and host kind. Caused
denomination, budget, household, door and rental conservation checks cover the
boundaries; the twelve HCT1 world-city denomination findings are retired.
Hosts give up space only for accepted groups. A paid catalogue town saves,
loads and carries its reconciled housing book through three more months.
Bills and cash drift use the priced money bound. The eighty-city ensemble
passes all ten hard criteria against 0.9.267; informational scores are 22/26.

### 0.9.269 — UX16, buying on credit: how the gap is paid, and for how long — 2026-12-03, ready, see docs/queue/UX16-notes.md
Every "on credit" button opens a funding page. On Build and in the land office it now offers three ways
to pay the gap: a bond of 5, 10, 20 or 30 years, a bill of 3, 6 or 12 months, each with a term dropdown,
and the overdraft (the central bank's advances at the policy rate, within the ceiling's room). Each
card shows its rate and what it costs a month. Below the cards, "only what the cash covers" builds or
buys what the treasury pays outright, and "More ways to borrow" opens UX15's Borrow page with the gap
filled in. One model, GapFunding, quotes and books every way through Game's own doors. The pages open
at today's terms (the 20-year bond and the 6-month bill), to the bit, and nothing is saved. The playtest
trace is byte-identical, so no ensemble is owed. GapFundingCheck and FundingPageCheck prove each way
books what it quoted; 18 of 19 mutations go red.

### 0.9.268 — UX23-C, the time chart once for every chart — 2026-12-03, ready, see docs/queue/UX23-C-notes.md
Every chart is now one chart (`ChartModel`, `ui.TimeChart`). Its window is typed into From and To or
dragged as a span on the strip; the range buttons, pan, the wheel and the double-click stay. "+ a series"
puts any series City History records on any chart, through a picker with a search and History's presets.
Nothing is drawn flat, by one dial (`OWN_PANE_SHARE`, a third, rejoining at `OWN_PANE_REJOIN`): a line
moving under a third as far as its unit's largest mover gets a pane of its own, titled with why, a screen's
own lines too (the central bank's M0 under M2), while a threshold stays beside its line; each chip places
its line by hand. The index rebases every line to 100 at the window's start, said on each chip and on a
small chart; the cursor reads each line in its own unit. A small chart opens full size from its corner.
What a player sets is kept for the session by the chart's key, never in the save. Fourteen screens' calls
ask `TimeChart.kept`. ChartCheck 10-15, HistoryCheck 8 and KeptCheck 14b, each red by mutation. Interface only.

### 0.9.267 — SW3, First works at opening and the site clock (with SW4) — 2026-12-03, ready, see docs/queue/SW3-notes.md
The first works are warranted against demand at their quoted opening, using the town's observed population growth bounded by standing and pending housing; Jerus's 30% share stays, and live works on site keep their warrant through a reversed trend. Advice and automatic orders share that decision, with an earlier unresolved work reconsidered when later orders move its opening; the physical Water alert can remain below the share, and debt can hold a warranted order. The shared site display, fitted-shell restart and capped sites ahead use the current advance's clock. Power's wire window retains preparation already owed, counts each unit at its actual commissioning including old units brought forward, and keeps every dated carry the final paid order needs. The inherited multi-unit cap delay and missed whole-order deadline, combined crew/site clock and different foreign pace remain explicitly queued as SW6, SW5 and SW7.

### HT1-H2 — the remaining harness premises caused natively — 2026-12-02, ready, see docs/queue/HT1-H2-notes.md
HoldersCheck's whole book now reads the law the model keeps. A town's desk is never quiet: households
short of money or leaving sell it paper every month, as they did while the Fed and the Bank of
Canada bought in 2020. So the check reads the law with the desk in it, every holder counted. The
central bank takes all of the bank's paper at the month's top, before any household's, at its
market value. The households lose exactly the step's rest, their desk sales and their estates'
custody. A households-first mutant of the operation turns it red. KeptCheck's panel sells its paper
once the regulator eases the capital minimum through the bank rules pane, where main's bank had no
room left on the box; green there and twice on the laptop. OrderDoorCheck's landlord at the lender's edge was not caused: no lender finances a
block in seed 12 or in two towns where posts outran homes, so it waits under HT1-H3.

### 0.9.266 — LQ2 with RB2 and OP2, luxury retail's margin, the fund's withdrawal and the student-loan flag — 2026-12-03, ready, see docs/queue/LQ2-notes.md

Luxury Retail's ceiling is 2.5 times landed cost, settling near the Census's
specialty stores. The Boutique serves 13 pieces a month and the Department
Store 149, with three months' stock each and coverage raised alongside the
smaller margin to preserve the planned payroll share; the ceiling displays
its decimal. The fund reserves last month's carried withdrawal before
striking the new due, through one calculation in settlement and preview.
Student loans keep their founding availability as the dead opening flag
retires. Saves now retain the bank's city-paper capital weight, preserving
its lending headroom across a reload. Notes retain the study readings,
first-decade wages and profit, save continuation and mutation proofs.

### 0.9.265 — OBK1, the bond market's cost in household cells — 2026-12-02, ready, see docs/queue/OBK1-notes.md
The households' bonds cost a played month less, and nothing in it moves. Measured again on a played city at month
1,200, the three costs HS2 named (the order book's insertion, the settle's recount at every fill, the empty cells'
fold) had been mended already by AP8, AP11 and RES3, and none grew with the square of the cells. What the cells cost
now was each cell's bonds kept in a tree map: its lookups were 5% of the month and its recounts 2%. They are two
arrays in bond order now (BondFaces), so every walk and every sum is the one it was: the lookups fell to 1.8% of the
month, the recounts to 0.1%, the books' move of people from 12.3% to 7.2%. The saved city stepped on main and on OBK1
saves the same bytes, and the playtest's eight trace files are main's. BondFacesCheck holds the arrays to a tree map
operation by operation, and BondCheck checks the played city's cells against one.

### 0.9.264 — UX18, placing on the map goes — 2026-12-03, ready, see docs/queue/UX18-notes.md
Placing on the map is gone (Jerus, 12-02: "get rid of it and remove the option to place it on the map"). The
Build card's "Place on the map", the footprint that followed the pointer, its tag and its reading of the ground
retire with PlaceGhost, PlaceBench and MapView's ghost; the card's one button orders where the map itself puts
it and says just the order, "Build n · $X" (or on credit, or why it is held), with no "on the best plot" under
it. The card, the console's quick-build tiles and the order bar all order through one path. Buying land from
the map stays as it was: the land tools, a click on an offer, its card. MapHooksCheck's section 14 now proves
the card has one order, the bare ground orders nothing and an offer's click opens its card. No model change:
the default playtest's trace is byte-identical before and after.

### 0.9.263 — MTI1, two figures that do not foot (with TPF1 and CCB1) — 2026-12-02, ready, see docs/queue/MTI1-notes.md
Each is two true measures of different things, now named apart. The investors'
12 units of building materials a month against Construction's 57 imported is
the builders' order book, read before the sites draw. The trend and the month's
take count the imports, as apparent consumption does, and a first plant refused
on the book now says so (`BusinessInvestment.forecastTerms`). The partners' month
against the accounts' is a month's timing plus the services no nation is named
for (BPM6 10.27), and `TradeFoot` bridges them to the cent. A works' trades
against its statement are the month just played against the books struck before
it, plus Retail's resale at the pump, and `SalesFoot` bridges them. The model
does not move.

### 0.9.262 — HO4, the credit levers on Policy — 2026-12-03, ready, see docs/queue/HO4-notes.md
The rules the city's bank lends to households by are the player's: `CreditRules` (new, the bank's, saved in `DataSave`, no format
bump, an old save at the defaults) holds the card's rate cap and minimum payment, the stress test's add-on, GDS and TDS, the
minimum down payment and the amortization, each starting at the constant HC1 and HO1 were built on. The households' month reads
the card's two, the home market the loan's five (`HomeLoan.Terms`, closings and contracts, copied once a month); a loan already
made keeps its amortization. Policy's Bank rules page gains "Lending to households": a Ladder per rule in today's style and what
they make of a card and a first home today (`PolicyPreview.creditAt`). L9, the mortgage stress test (2016), enters
`research.json` as a Policy lever open from the founding. At the defaults the 2,405-month playtest's eight traces are main's to
the byte; each rule moves its mechanic by its constant (`CardCheck`, `HomeMarketCheck` 44, `PolicyPreviewCheck` 11,
`SaveFileCheck`), each shown red by mutation, and a market played under every rule moved conserves money. LP1's retention lever
is LP1's (LP1-R).

### 0.9.261 — UX24, one Sankey drawer for every flow — 2026-12-03, ready, see docs/queue/UX24-notes.md
Trade's river and every business's Operations card are drawn by one Sankey drawer (Jerus, 12-02: "diagrams like
sankeydiagrams"): `Sankey` (pure: nodes, links FLOW, ABROAD or CLOSING, a builder that refuses a negative and adds the one
closing band a node needs, `foot()`, the layout to scale with its MIN_PX hairlines counted) and `ui/SankeyPane` through Kept,
with a camera (the wheel, a drag, a double-click to focus, Fit, an overview; laid out again at the zoom, so the text keeps its
size). `TradeRiver.of` replaces `TradeScreen.bopRiver` (its deficit or surplus the closing band, `|balance()|`);
`SectorFlow.sankey` draws what goes in, the plant and what comes out over the Operations rows; the refinery's and the industries'
pictures paint with the same ribbon. SankeyCheck (new) holds every width to the figures it splits within a cent on the young
town month by month and the city of millions, the pane kept across the clock, and its camera; each of its five sections is red
by a mutant. No month moves.

### 0.9.260 — UX14, the bottom console's wings — 2026-12-02, ready, see docs/queue/UX14-notes.md
The map gains its crowned bottom console, with two independently chosen wings kept in GamePrefs: quick build,
money and debt, gauges or lenses. Quick build reuses the building tiles and Build 1 path, with advice and recent
player orders; packing chooses the site. Debt/GDP leads the debt wing; Borrow opens the ticket, while buyback, rollover and the card of every
piece open directly over the map. The wings fold without moving the view, stay clear of the panel and zoom, and redraw
through Kept with the card's pixel scroll held. Lenses sit beside zoom; the clock and Treasury stay in the top strip.

### 0.9.259 — MSB1, one mine's site stands once on its box — 2026-12-02, ready, see docs/queue/MSB1-notes.md
Where two fields lie on each other, two of their sites can round to one box of plots, and the map
listed that box once per site, so it counted, tinted and outlined it twice: a 6 x 6 iron box at
366135, 372664 on the coast UX17 found it on, and 386 pairs on the Earth at Tom Price. The map's
list (`CityMap.siteListWithRuns`) now holds each box once on the whole map, even where its sites lie
in two districts. The site kept carries a works if either does, and every site still takes its place
in its holding's works. So no works, count, plan or reserve moves, and a save loads to one box.
`MapCheck` 27 proves it on both worlds, red with the old list. The trace does not move.

### 0.9.258 — KPZ1, three seams of Kept: the Profit axis, the book panel's node, the Finances panel's empty book (with KBQ1 and FPA1) — 2026-12-02, ready, see docs/queue/KPZ1-notes.md
Three places where a page kept between redraws parted from a page built new. The Bank's Profit waterfall stood a walk's zero line at
-0.0 when the walk never went below zero, which a kept axis took and a new one did not; it stands at +0.0. The Finances panel asked its
alert bands before its head priced the debt market, so on an empty book "pinned" and "overdrawn" came one draw late and an unchanged
redraw made them; it asks the head's figures first, as the wide sheet does. KeptCheck causes both on fixtures of its own: a walk kept
across a zero line against one built new, to the bit and the pixel, and an empty book's rate taken into the pin and out by the model's
own price, in the panel, wide and back. The power row in a sector's output is known by one shared name and says what it is, and the
auction chart puts its shapes on the rasterizer's 1/256-pixel grid, so face dust that moves a mid-height band by a float's rounding no
longer repaints an unchanged picture.
<!-- KBQ1's and FPA1's Queued rows go out by the orchestrator's records push. -->

### 0.9.257 — MWT2, the pointer never waits for the Earth's file — 2026-12-02, ready, see docs/queue/MWT2-notes.md
On Earth, the pointer's ground, fields and place words, an offer card's fields and rings, and the island hatch are read by the map's worker. Complete answers appear when ready; a late answer cannot replace a newer hover or another city's card. The offer card says “Reading the ground…” while its fields come, and Enter acts only on the current complete answer. A single listed offer uses those same field counts, and so do the land office's rows on every redraw, a click's and a purchase's: a typed deposit's tooltip says “types: reading the ground…” until they come. Moving the pointer retains one waiting read per reader, with the latest input taking its place. Private Earth worlds and geology read outside the shared cache monitor keep those reads from holding the month's world. Loaded replay moves retain their island geometry. MapWaitCheck covers the event paths, cold cached redraws, complete values and replay handoffs. No model figure or save format changes.

### 0.9.256 — CRL2, the data credits left open — 2026-12-02, ready, see docs/queue/CRL2-notes.md
The Credits page now names the historical tables and modern calibration sources, their terms, reference
periods and transformations, with the ECB and Bank of Canada free-at-source notices in the public README
too. The historical Statistics Canada ruling is settled by table; the forest anchors are verified against
FAO's open database. The unlicensed IMF reserve-share preset is removed; all-US$, match-trade and chosen
shares remain. Saves from 0.9.255 and older do not open in this build: use 0.9.255 for its format-67
cities, or the build that wrote an earlier city. Format 68 refuses the old reserve-policy ordinals,
held by a genuine format-67 pair and all earlier refusal checks. The remaining calibration figures
and the default playtest are unchanged by CRL2.

### 0.9.255 — WM2, the same-month margin call — 2026-12-02, ready, see docs/queue/WM2-notes.md
The central bank calls a shortfall caused by foreign collateral repricing in
the month it happens, after the currency, price index and expectations have
been handed on. A third window settle repays what reserves can meet and leaves
the rest owed. Both money audits are struck again; every gross and net foreign
flow stays the same to the bit, while the repayment is recorded as domestic
money destroyed. The regression causes a peg break and foreign debt revaluation,
with full and short reserves, and retains the later callable-history control.
Native reload continuations matched to the cent within ReloadCheck's tolerance;
the save format is unchanged.
The 80-run ensemble passed all 10 hard money and findings criteria.

### HT1-H — Harness fixtures that cause their condition — 2026-12-02, ready, see docs/queue/HT1-H-notes.md
Cause premises through native fixtures in FundCheck, PlanCheck, CurrencyCheck,
EducationCheck, BondCheck, TownGridCheck, InvestCheck, CarCheck and KeptCheck.
Measure Kept's note in one month, grow Search with a funded issue, and sell
paper that lasts through the panel's watches. Preserve the existing money,
save and numerical laws, with production mutations proving repaired guards.
Retire exemptions with per-line executions or main's reviewed replacements;
transfer unfinished premises to HT1-H2 and the paid-rent sign to RTS1.
Harnesses only, no model or version change; publish --no-tag.

### 0.9.254 — AP12, a played city's month, its three dearest reads — 2026-12-02, ready, see docs/queue/AP12-notes.md
The test player's city at month 1204 (602,000 people) spent a third of its month in three reads of the advice, each the city's own
parts found again inside one reading: what power has and needs (`BuildAdvice.supplyDemand`, 14.5%: every stack walked for the plants,
the site for its loads), a plan's change in running cost (`runningChange`, 9%: the gravel roads and a building's bill priced afresh at
each month of its life) and the job fill rate (4.5%). One reading of the advice now finds them once (`WorksValue`, THE DEAREST READS:
the plants and their firm supply at each share, the works on site, the fill rates, a building's bill, the gravel roads, the life's trend,
the price of a point) and lets them go at its end, and a road's streams are read once for many mixes. On the gate box a month at
602,000 people takes 68 ms, from 84 (23% more months a second), and at 50,000 people 38 ms, from 42 (10% more). No figure moves: the
4,000-month playtest's trace is the same byte for byte, and so are three played cities stepped by both trees and saved, but for the
save's time; every held figure is the bare one (4.9 million compared); `HeldQuotesCheck`'s new sections change each of 25 things the
reads depend on, compare every held figure with the bare one, and are red under 43 mutations.

### 0.9.253 — SFP1, the sector flow counts the power sold (with FRW1 and AU1) — 2026-12-02, ready, see docs/queue/SFP1-notes.md
The sector's output flow includes power sold to the grid, so its revenue agrees with the income statement, including after a load.
Its power row has its own caption. A catalogue fixture causes the finished generating works, including the pulp mill, and checks paid
and unpaid months. The family rent weights already saved by RES3 now have a regression that causes subtraction dust and checks both
load readers and ordinary continued play to the bit. The auction chart compares and paints the same prepared geometry and displayed
words, keeping its picture still when only undrawn figures move and repainting when the drawn figures change.
<!-- FRW1's and AU1's rows go out by the orchestrator's records push. -->

### 0.9.252 — UX12, the Bank, the central bank and Trade in the panel — 2026-12-01, ready, see docs/queue/UX12-notes.md
The two banks and Trade open in the panel beside the map, their long tables wide. The central bank's nine tabs are six (Overview, The
dials, Inflation & trust, Its books, and Holdings and History once they hold something), with six figures at the top of each; a page with
nothing on it is one line. Everything it can set is on one page, each power one control that says the value the model holds: the policy
rate and the currency picked and then applied, the target, how strictly it is held, the share of the term paper, the advance, its holdings'
and the bank's rules at once. What is in danger is coloured at the model's own lines: the central bank's equity under nothing, inflation
off its target, trust under a half, the bank's two ratios under their minimum, and a profit is green only while the bank pays it out. The
bank's rescue and its offer of preferred are cards on three pages and one line on the rest; the profit's waterfall is at its page's top.
A regime picked on the central bank's page drops a peg's staged money, as Policy's does. New: MoneyPagesCheck (every page's fit at two
windows and in five cities, the dials, the doors, danger, one alert, kept, Trade's figures and doors, the home book); KeptCheck walks the
three in the panel, its 104-106 read the pages there are, 78 a month that shows the profit tax; KeptTimingCheck costs Trade and the Bank
in the panel. What the bank lent on the families' homes (HO1) has its lines on Lending and the balance sheet.

### 0.9.251 — UX17, the alert row from one verdict (with EIF1 and EDL1) — 2026-12-01, ready, see docs/queue/UX17-notes.md

An alert is red where its need is: the mark, its card and its place in the row, the sidebar's circle, Build's ring and the page read one
verdict (the share served: under 100% red, from 100% tight). A road at 104 to 111% served was a red mark beside an amber circle, general
care a red circle and no mark, and a building on site turned a red mark amber. What NEEDS YOU lists, the steps a mark put away comes back
at and what the builders ask are as they were. Crime above Canada's, a caught person not held and a month's load not delivered colour
every place alike; out of work is red past 12% on the mark too.
Before a city's first month the policy cards say that no wage is paid, no senior lives here and nobody is on EI, where they counted on a
payroll of $0, and EI's insured maximum is today's unskilled wage's, not "$0 a month" (the opening policies and the Policy tab).
The map counts and tints a neighbouring district's site that reaches into a tile in view; the sea's platforms and wells and the globe's
hold have their checks (`AlertsCheck` 13, `NeedsBarCheck` 2b, `OpeningPoliciesCheck` 8, `MapHooksCheck` 15-17). The interface alone, no ensemble.

### 0.9.250 — DM5, a building a mine moves is moved once — 2026-12-01, ready, see docs/queue/DM5-notes.md
The nightly's red ("a building on the map moved", four nights since 11-21; on main's 4,000 months 7 times, 76 boxes) is a mine's
ring taking the ground of boxes the plan had placed on the resource's field, the last resort, and placing them on it again in the way
of the next ring: in the 12-01 city 1,395 moves by 1,179 buildings, 198 of them more than once, one four times. `DistrictPlan.moveOff()`
builds what a mine or a well moves again off the fields, or sends it on to the next district, so none is moved twice within its
district (0 in the same city); a run's moved boxes and the arrivals still build on a field last. The layout watch counts the boxes a
mine's ground takes apart from a move, as it does a run's, flags one built on a field again (red on main's plan in the 12-01 and
11-29 cities: the 13 Home Care Services), and no longer lets a box sent on hide one that moved. 4,000 months on the branch: 0 moved.
Map only, the eight trace CSVs byte-identical over the 4,000 months.

### 0.9.249 — UX7, the build screen: groups, an icon per building, the city's own told from the market's — 2026-12-01, ready, see docs/queue/UX7-notes.md
Build opens beside the map (UX1's P4 A, mockups 9 and 10): two labelled sets of category buttons, the city's job with each need's dot and the market's; Industry's 18 groups in
five families that fold and keep their counts; a tile a building, its UX6 icon, what stands in its owner's colour and what is on site in its payer's; ▲ where its owner would
lose, ★ the most per money only among those that pay; "Needed now", "Can staff", "All", "The city's own" and four sorts. One card at the foot: what it makes, all in, its price in
months, its staff, what its owner would make; no stepper. "Place on the map" hands the cursor a ghost that fits or says why not, its kind's standing outlined, Esc stops; a click
orders one, and the map picks the plot (a building has no place in the model). Wide opens the category as one sortable table. The old page showed 76 open cards on the big city's
Industry (13,162 nodes, 13,507 px; 785 ms a draw); it is now 1,363 nodes and 125 ms. No model file a month runs moves, so no ensemble. `BuildCardCheck` 16, `MapHooksCheck` 14 and
`KeptCheck` 107 hold it.

### 0.9.248 — UX11, Finances in the panel and the wide sheet — 2026-12-01, ready, see docs/queue/UX11-notes.md

Finances opens in the 560 px panel beside the map, every page of it, and lays wide on Wide. The hub's doors are first, and Borrow at
home and abroad are two of the seven (UX15's one screen). Each page's head is its own figures, not the hub's five on all fourteen, given
once for both forms and held to their getter and to the row they stand over. The wide tables are one piece with a first column that
stays, groups, shading and totals: every issue, the book's every line, the fund's holdings and activity, a line's next six months; a bond
is found by typing its business, number, coupon or the year it falls due, not from 12 chips of 181. A column of the ladder opens the
book on that year's lines, and the settings' rows and the tables' rows answer the keyboard. The fund's return is written out beside its chart (worth then, put in, paid out, made,
worth now): "+19.5% over 10Y" stood beside a line that had not risen. Debt service's headline is the next 12 months in every city.
THE RATE is YOUR RATE, on Borrow too; the fund's "dial" is THE YEARLY SHARE; settings are rows and switches, not tabs; Pay in and Draw
out are first on Rules & cash; a default charge that has faded to 0.0 points no longer warns. `FinancesPanelCheck` (new, twelve sections).
The interface alone, no ensemble.

### 0.9.247 — HO1, owning a home — 2026-12-01, ready, see docs/queue/HO1-notes.md
Families buy homes. Each month, after the cars and before the luxuries, Real Estate lists homes whose quote is above both what a lender values
them at (V_L) and, while no more than a natural share of the class stands empty over the year, what another would cost to put up, families who
may take a loan buy them (a thirty-year loan at a five-year rate, 5% down and the insured premium financed with it, GDS 39% and TDS 44% two points over, half the common fee in the ratios and all of it in the cash test) and Real Estate buys back below V_L;
a tenant may buy its own class and a refusal goes on renting. An owner pays no rent: its share of the common cost (a fixed-weight account of the
homes and the parking facility they own together, the parking's receipts first), property tax, heat and loan, settled on the opening positions;
a loan keeps its own contract (its rate, its renewal at month 60, its last payment), held in pools of one month's loans of a kind, rate and life. Estates, leavers and defaults sell in cohorts by
age, claims first, the net to the heirs, out of the city or the cell. A home waiting still owes its loan. The bank's room is one pool for insured
and uninsured loans. A manager's own work is a taxed sale; what it pays on as the owners' agent is not. The landlords never retire a home for money,
and the city buys out and pulls down only buildings the landlords still hold whole; a fire spares no house for its title: the lot and its owner's
savings pay the loan, and the owner owes the rest as it did, to pay or default on like any debt. What is common is shared over what stands. What the owners pay the treasury and its insurance of their loans
are the budget's lines. Households that own and become one sell the home they do not live in, what it leaves short theirs to pay and owe, and a flatshare carries nobody's home. Everything is aggregate: no person, home or loan has a record, and a thousandfold city plays the
same. Real Estate's cash flow carries homes sold and bought; the bank's home book is weighted at 0 and 35%, and at 100% what is owed on a home that is gone; an older save loads with no owners (no
format bump). The homes are 9 to 15% of a month (the search asks once a cell for the homes it can
afford; a loan's sums move with the loans), and AP11 is in this batch. The 80 passes, hard 10 of 10; its median city has 48% of EDU2's people at month 720, 44% at 1,200 and 79% at 2,400, and that is not HO1's: 32
cities against EDU2's 32 on seeds 16-47 are level (.97 at 720), and EDU2's own block 0-15 grew twice as fast as its other seeds, unexplained.
HomeMarketCheck (43 sections, 1,454 checks), SaveFileCheck, ParkingCheck, BondCheck, and the affected harnesses.

### 0.9.246 — UX9, People, Services, Infrastructure and the Land office in the panel (with UX10) — 2026-12-01, ready, see docs/queue/UX9-notes.md

The four tabs open in the 560 px panel beside the map, every page of them: the figures in one row, the cards as rows with the one
served ring, their bar and one "Build for it", a wide table a line and "Open wide"; the wide forms behind Wide, of the same reading.
The books stand open (their folds are gone), a page with nothing built is one line, the roads' and lines' upkeep is in Infrastructure's books.
No page contradicts itself: what is short is the ring's, a full cemetery and full berths are warnings, $0 police with officers on
shift is the founding constabulary, the officers are the month's everywhere, and a road with a highway says which flow its curve is.
The causes of death are the era's. The Land office has no second map: an offer is picked on the ground beside it. A toast over the map
moves no panel page. `PanelPagesCheck` (new, 14 sections); UiSteadyCheck's -services- and -infrastructure- green (UX2's mend). The
interface alone, no ensemble. With it, UX10, Sectors and Government in the panel: a row a business with what cuts its plants, its five
pages as tabs, the equity's walk a bridge on its own scale; a headline's share is its rows' sum (it was the year's over the month's
rows), a month's surplus in a deficit year is never green, what the bars leave is their own difference, every gain on a line (one was
in the balance and on none), Output's bar takes imports off past GDP's mark; `BooksPanelCheck` (new). docs/queue/UX10-notes.md.

### 0.9.245 — EDU2, the founding schools (with BKH1) — 2026-12-01, ready, see docs/queue/EDU2-notes.md
A founded city starts with school places and a few research posts (Jerus, 2026-11-22: "city with nothing starts with some
space, aka say 50 seats at each step, including college or something"): today's town with 61 elementary, 46 middle, 73
high, 6 college and 28 university places (the last two its full-time students), and 1900's with 44 and 33, and no high
school, college or university: `cover()` would give the diploma to every teen of the age where one in ten went (EDU3).
They are an endowment, as the founding care is: no plot, payroll, upkeep or staffing discount, one set per founding
endowment, and a school built adds to them. The faculty are two science and two policy staff today and two science in
1900, with room for two posts a field. Without them today's city had no elementary school for 12 years, no college for
35 to 40 and no university for 87 and more; with them skilled workers are 94% against 84% at month 120 and the
university band 25 against 4 (twelve villages). Early the village is a median 9% smaller (students do not work) and by
month 300 the larger in 8 of 12; the 1900 village's growth is unchanged. A save from before has none.
FoundingSchoolsCheck (seven sections) is new.
With it, BKH1, the bank's stance holds across its minimum: a bank that closes a month under its minimum capital is on a
capital plan until it has closed twelve months in a row at or over it (12 USC 1831o: a restoration plan stands until four
consecutive quarters of adequate capital). On the plan its stance stays, it pays no dividend, buys back no share or
warrant and repays the city nothing (the preferred's dividend accrues), and its offer to the city stands on one card,
asking for nothing in a month it is at its target; declined, it asks again after the quarter. A fall, a failure and a
resolution are read at once. Its lending never reads the plan, the offer's size is main's rule and dividends are paid
where they were. The save carries the plan; an old save starts from its own books. New: BankStanceCheck (notes:
docs/queue/BKH1-notes.md).
The bundle's ensemble of 80 on 0.9.243 passes its hard criteria 10 of 10: 40,000 people at month 564 in the median (624),
1.04 times the people at month 2,400 under AUTO2 and 1.69 and 2.48 times under SHOCK and HIGH, 120 bank failures in 63 runs
(114 in 58), and SHOCK's K2 fails (info) at the twin's own inflation.

### 0.9.244 — UX15, a new borrow screen — 2026-12-01, ready, see docs/queue/UX15-notes.md
**Jerus, 2026-11-27: "not the old borrow, a new much better borrow screen, that shows the info, but is also very intuitive and easy to
borrow fast, yet all availbe options iwth icons and stuff"**, and of the mockups, "i love ticket.png image for its wuick borrow". Finances'
Borrow is one page in the panel: an amount with six presets, six terms with their yields, the five kinds by icon, Callable, at home or in any
of the eight moneys, and its quote docked over the map - the rate, each month, the interest in all, the debt, the debt to GDP, the rate and
the rating before and after, who buys it, and one button. **Quick borrow** is the same ask as one strip over the map (the ticket), from
Finances today and from the console's Borrow when UX14 ships. The rarer settings fold under More. What is quoted is what is booked: no
month lands while Borrow is held down, and a quote that moved under the press is booked at today's when it is no worse by more than a quarter
of a point, and otherwise not at all (of 120 presses at 10x, 20x and 50x, 66 booked nothing before, 4 now). New getters: the city's debt, its
debt to GDP, a year's deficit.
Found on the way: a press could book another price than the one read, and abroad a sale could cost more than it raised; both are refused.
No month moves: the trace is the same.

### 0.9.243 — SW2, the water works first on the city's own crews while water is short (with ARL1, PB1) — 2026-12-01, ready, see docs/queue/SW2-notes.md
While the city makes less water than it asks for and the player has set no order, the city's own water works that would cover
it take its share of the crews before its other sites, after any death care and the builders' depots served first; only the
buildings the shortage needs, only works that would add something, never another owner's site, never past an order of the
player's. On 0.9.238 a town short with a works on site waited 26, 6 and 13 months in three of sixteen ZERO_HOT seeds (the other
thirteen play the same to the byte) and waits 13, 6 and 10 with the rule; half of the city's share gave 16, 6 and 13 and was not
taken. What the whole holds back is the city's own: one seed's police station opened in m401 for main's m385 (m397 at half). The
shortage read is the last settled month's, saved (`DataSave.waterSettled`; an older or cut save starts at what its services
say), so a purchase, a load or a preview moves nothing; a quote stands in the order its site will once placed, its preparation
first, and a power plant's no sooner than its build time, by whichever hand times it. The construction page's line says when it
acts. WaterFirstCheck: the plant opens in month 9, against 31 without. No save format change.
With it, ARL1, the test player's servicing test counts principal, and the 1900 city's unsettled fees (PB1): The test player borrows by Ontario's Annual Repayment Limit: a year of the book's own coupons and level principal, and the
new bond's, within 25% of a year's tax (it tested the interest alone, at the next bond's rate). `-Dplaytest.servicing=interest`
keeps the old rule, equal to it in all eight traces over 605 months. The first bond refused that the interest alone lends:
m119 on the 1900 city, m64 on today's Rotterdam. The 1900 city grows later (108,000 people at m1200 against 480,000, 4.5M against
5.3M at m2400) and interest stays 45% of tax on Rotterdam at m801-1200, for most of that debt is the automatic builder's. It is
the test player's rule only. PB1: the unsettled fees were RES3's to mend (0.9.216) and are nought; `LongPlaytest`'s nine own-line
bounds are set again from the 1900 city's own runs, none widened. All eight LongPlaytest md5s move by design. docs/queue/ARL1-notes.md.
The ensemble of 80 on 0.9.242 passes its hard criteria 10 of 10 and its info T2 under HIGH falls 32% (a fail): an arm with the old
borrowing rule puts that on ARL1 (SW2 alone -4%, above the line), and three seeds' later growth on it too; ZERO_HOT's population
is 12% lower by it, AUTO2's median is not (docs/queue/SW2-notes.md 5e).

### 0.9.242 — MKR2, the draw hands over what it says it took, and a residue is no household (PH1) — 2026-11-30, ready, see docs/queue/MKR2-notes.md
`Markets.draw()` split what it took by `local * stock / held` a maker, so a lone maker gave a step more or less than the draw said
(one in eleven). It and `quote()` share one `split()`: a shed a draw empties is sold whole, a quote is its draw, and `local` is its
trades' own sum to the bit. PH1: `Unemployment.reconcile()` put a pool's last digit in the off-EI group, 2^-43 households whose hunger,
means income and debt ceiling were the next arrivals'; a residue is nobody now and the three go with the people who move. Hunger's share
is of the people the last sale measured, saved beside everybody here (no floor move). `SpreadPlanner`'s year of margins (CY1) was money
no reform divided; DenominationCheck's decade parts in `HousingChoice` still (HCT1). With it, OX2: the arrivals' children come with their
adults (`FamilyModel.arrive`), a month short of adults keeps the established's families with children first: a layoff's greatest excess
of orphans over its twin falls from 2.013 to 0.604, an arrivals wave's from 10.66 to 0.43. docs/queue/OX2-notes.md. And AP10, the
auto-builder's share of Ersia's month, 44.4 to 20.6%: a reading of the advice reads the bidders, runs each auction and prices each order
once (`WorksValue`) and lets them go at its end, and a sale its households can buy whole at the dearest reads no 170-band table. No figure
moves; `HeldQuotesCheck` (36 mutations) compares every held quote with the bare one. docs/queue/AP10-notes.md.

### 0.9.241 — NGR1, a new city in a played game is the city founded in a fresh one (with LPM1, FO2, BMD1, UX5) — 2026-11-30, ready, see docs/queue/NGR1-notes.md
A city founded, or a save loaded, in a game that had played another kept 104 fields of it after a year: the bank's customers and
equity stood, so its founders' issue was not made, and the cash was 829.30 off at the second month, 9 people at the third.
buildWorld() cleared what was final by a list; the list is gone. Every field of Game is the city's and is put back to a new Game's own as
a city is founded or loaded, unless it says it outlives the city, with its reason (OutlivesTheCity, 27 do); a final field that does
not say so stops the class. The window's half-made state of the last city (a loan typed, an order's ticket, a security open, drawn-month marks,
the Sector tab's own Sector) goes at Found and Load, by each screen's leaveCity(), and the clock stands stopped; pages, views and
preferences stay. NewGameCheck 17-19: ten lives then a founding, every field and two months to the bit; every field poisoned; every
number and flag of the window. SaveFileCheck's walk reads which object too, and HBS1's exemptions for a used game are gone. LPM1: the land bought
since the last press is saved, with its dollars, so the month to come books it; older saves read none. The default trace does not move.
With it, FO2, the opening policies: Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up some policies before game start, aka pension
food assistance amd ei, subsidy. like same as in policy acreen ... click and set or just skip and done". "Found the city" founds it as before
and shows the opening policies before the map: Pensions, Out of work, Food and Subsidies, the Policy tab's own cards over the same staged set
(`ui/OpeningPolicies`, drawn through `Kept`), nothing on the city until "Start the city" or Enter puts them on by the cards' own setters; "Skip"
or Esc is a founding nobody touched, with no line in the decision log. A city started with promises pays its first pensions in the first month
and collects contributions in the second, saves before the first press and plays on to the bit, and nothing of the last city is in the dials.
Nothing new is saved; the test players never see it; "Found with defaults" has been gone since 0.7.21. `OpeningPoliciesCheck` (the real window,
nine mutants red) and four promise cases in `SaveFileCheck` prove it. Main's pictures do not move but for the popup's five; the trace is main's. docs/queue/FO2-notes.md.
With it, BMD1, the research labs' descriptions and BuildMenuCheck's exit: The four Research Labs' build cards were empty (FS5). Each now says what it does in the model: 100 research posts in its
field that work the open problems the field's prize pays for, cheapest first; it sells nothing; a find pays the purse once,
split by the work done, the labs' part to Business Services; and one line on the state now (nothing open in a city founded the default
way, no prize set, a prize that pays for nothing, or the first problem a lab would take, from the model's own labTarget). BuildMenuCheck now
exits 1 on any failure; its assertions also find a description that says it does nothing ("Carries 0 trips") or counts a
thing of itself ("120 cars of cars"), and red on a mutated lab, transit line and prize. Read once, every other card's
sentence was mended where it was plainly false: the planted stand, transit lines, highways, substations, the refinery's units,
the sea terminals, the filling station, the Tank Farm, platforms, the Strategic Reserve, groceries, schools, childcare and
general care, and the iron mine's field. No figure moves and buildings.json is untouched; what is a design question is listed in the notes. docs/queue/BMD1-notes.md.
With it, UX5, the map's hooks, a card on a building and a page that lights its buildings: From UX1 (mockups 1, 2 and 9). A click on a building on the map opens a small card beside it: its icon, whose it is (the
city's in pink, the market's in violet, by its owner's name), what it does with its figure, its staff, its cost a month, how
many stand, and a link to its page; Esc, its ×, or a click elsewhere closes it, and it follows its building as the map moves.
A page about some buildings (a business's books, a service's page, Transit, Freight, Ports, Build with an order) has "On the
map" by its path: the map comes forward with them outlined, tinted by tile or district further out, a short legend of what
is lit, and the way back. In the panel they light by themselves. A need lights what answers it (UX4 calls it): no need has a
figure by district, so no district is tinted. The map's key has one fold, its button by the zoom. Every figure is a getter's
(MapBuildings, CityMap's read of what stands where); how the map is drawn is not touched, and no figure moves. A recorded sitting keeps the map's view and the card opened, and
replays to the same building; the lit frame and the pointer read the tiles in view, not the city. MapHooksCheck
(new) clicks all 149 kinds the young town draws and holds the set lit to the pixel; UiSteadyCheck 5 holds both still. docs/queue/UX5-notes.md.

### 0.9.240 — MWT1, The map never waits for the Earth's picture — 2026-11-30, ready, see docs/queue/MWT1-notes.md

The screen and the month waited on the Earth's one lock, held over the file's read and the inflate by 19 least-priority
threads making the globe's picture (110 s of 616 in the measured city). Now a tile in hand is never waited for and one
tile's read never holds another's; nothing of the Earth's is held at the least priority, and a thread reading a tile another
waits for is lifted; the map's deposits and tile ground are read by the map's worker and drawn when there; the picture is
made when the view nears the globe, in bands of a degree, on a quarter of the cores once a city's map is open, and one begun
before gives its threads back. Found with it: an interrupted read (a hover's quote cancelled) shut the planet's file for the
run. No model figure moves: 1,200 months' traces are byte-identical on the Earth and a generated world, so no ensemble.
`MapWaitCheck` (138 assertions) holds it, 61 mutations red; a replay's loaded move loads its deposits too (ReplayCheck 5d), and
LandNationsCheck's low-priority quote is judged over forty looks (notes 3). The laptop's D3D probe waits for a quiet hour.

### GB8 — The gate's tools refuse a word that is no batch — 2026-11-30, ready, see docs/queue/GB8-notes.md

`gate.sh` and `gate-box.sh` took any first word that passed the id's form for a batch's id, so `gate-box.sh --help`, `status` and
`--status` each opened a run on the gate box (four on 2026-11-30), which counts as a gate to every check and ensemble there until it
dies. They now take a batch's id (its branch on origin, or its `docs/queue/ID-ship.md`, so `ASH4-A` and `RN1-H-M` stay ids), `--stop`,
and `--nightly` or `--ensemble LABEL` as before, print the usage on `--help`, and refuse every other word with the usage in three
lines before anything is opened or asked of the box. A look that opens nothing is `bash tools/check-box.sh --status`: what runs on
the box, since when, the checks, what is reserved, in at most eight lines. The gate no longer mails "ID shipped" to a shipped builder
(its state line says so). Tools only, their self-tests and the words of `docs/gatebox.md`, `docs/contract.md` and `docs/orchestrator.md`.

### 0.9.239 — PL1, a building's power draw follows what it does — 2026-11-30, ready, see docs/queue/PL1-notes.md
A building drew its template's power whatever it did: an idle works loaded the grid, and was billed, as a full one. Its
draw is now a standing share, which no output moves, and the rest in proportion to its activity: what a works would make of
its nameplate with its power whole, or the share of its posts filled where it makes nothing sold, struck once a month as the
month's goods are made (`Sector.settleActivity()`, saved) and read by the load, the water works, the bill and the utility's
invoice alike; a brownout neither lowers it nor raises it. What a works' own plant generates follows what was made, the
brownout in it (a blast furnace not blown makes no gas), and the electrolysers' saving the hydrogen made. The shares are of
electricity, by sector (`PowerDraw`): the EIA's MECS 2022 and CBECS 2018, the DOE's mining study, New York's farm audits (an
estimate): a refinery 5 %, a steelworks 11 %, a coal mine 27 %, a farm 45 %, a shop 88 %. Homes, the city's own buildings,
the bank, rail, oil and forestry draw whole. Forecasts plan at the activity no month's order cut, and weigh new units whole,
so a plant built ahead is not undersized. `PowerDrawCheck` (426 assertions): a works staffed then idle, its load and bill to
1e-9; brownouts; the held figures, each red by mutation; saves in the founding month and mid-month.

### 0.9.238 — UX4, the needs sidebar — 2026-11-30, ready, see docs/queue/UX4-notes.md
The city's eleven needs stand as small circles at the window's right edge, 112 px wide over the map (UX1, mockup 1): homes,
jobs, food; power, water, health, schools, safety; streets, freight, land. A ring is how far the need is met, in its colour,
its word and a short figure beside it ("48% · short"); pointing tells its line, a click opens its page, and the one whose page
is open is lit. On a wide page the circles alone stand in the map's gutter. One reading: CityNeeds has one verdict for every
need (share, colour, word), which the sidebar, Build's tiles and rings, the Services rings, and the People page's homes and
hunger read. "Served" is said only of a need wholly met, red only under 100%, a ring is full exactly when its need is met.
Services' power is the peak hour's, the lesser of the plants and the wires: 5%, where it read "320% served, enough" in green
over a brownout; a care's is who is treated, so a fee half its people cannot pay reads 50%. The map's cards stand clear of the
bar. A month makes no node of it and moves no circle; NeedsBarCheck (new) holds it. The figures' trace is unmoved.
With it, UX8, the figures read one way: every page now writes its money the same way. A figure in text is whole dollars under
$10,000, then three significant figures in k, M, B or T, and never past T: "$948k", "$14.2M", "$2.26T" (the sheet's
"$14,155,161.0k" and "$2,261.6B" are gone). A table takes the one unit its largest row needs, said once in its head ("in $
millions, rounded"), its cells bare figures to one decimal, an entry under that "<0.1": a sector's statements, the bank's and
the central bank's sheets, the fund's portfolio, the debt desk and the bonds. A chart's axis reads in its largest tick's unit
("$4T", not "$4000B"). The city's sign is one sign on every page ("D$" is gone), the minus stands before it, and "US$" or
another money's mark stands only where two moneys meet; a foreign mark that is the city's own sign gives way to its code. A
factor prints at most three significant figures ("×30.7k", "×0.0004"). The price of one share, bond, unit or building keeps its
cents to $10,000 and its dollars to $1M ("$10,049"); only totals and axes scale under that. What a city keeps is written in its
own money, and Zoning's pages read in km² throughout. Formats is the model's one place and ui/Money the interface's; the
planners' sentences keep their bytes and are read at the page (Formats.read()), so an old save's read the new way too.
FormatsCheck, MoneySignCheck, MoneyWordsCheck and CurrencyCheck hold it. docs/queue/UX8-notes.md.
With it, FAR1: the city fund's Activity drew a row for every lot each month its sector's bonds were written down: 3,974 nodes
on the nightly's city, and the nightly's KeptTimingCheck out of its 2 GB there. A month's write-downs of one sector's bonds are
now one line that opens to its lots, every figure the lots' sum and the record unchanged: 854 nodes, and the page's kept month
205.0 to 15.6 ms. The harness makes its months and its fresh pages in a call each of the toolkit's thread, which let them go,
and watches that they do: it found the sectors' hatched fill holding every page it was drawn on for the session, mended at the
cause. KT4: Household money's kept month, 25.7 and 38.6 ms with a cell's books open against a budget of 8, is 2.6 and 4.0: a
parking bill walked every lease of the city a household statement's cell; it reads a sum struck once a list of leases. The
trace's eight files equal main's. docs/queue/FAR1-notes.md.
With it, KT3: since RES3 a landlord's home is weighed on the housing forecast, and each of the 14 built three of its own: for
its estimate, for the lender's rent, for the lender's roll. The landlords' Investors page built 42 a draw, its statement 42,
and the Build tab's Homes cards 84, each card being weighed twice. A draw builds one now (`BuildCard.homes()`) and hands it to
every home it weighs; a card is weighed once. Passed, not held: nothing outlives the draw. The month's catalogue was on one
already; an order built three (an estimate its lender never read, the lender's, and its count asked again) and builds one, so
LongPlaytest's 2,400 months build 6,738 forecasts for 11,321. On the laptop, loaded, at 9,547 people: the Investors page 264 to
38 ms, its statement 284 to 40, the Homes cards 729 to 62. No figure moves: the trace's eight md5s are main's, and 106 drawings
of the pages are main's node for node and pixel for pixel. BuildCardCheck section 15 (new) holds each home, weighed together,
to what it says alone, to the bit; KeptCheck section 47 counts the forecasts; seventeen mutations each read red.
docs/queue/KT3-notes.md.

### 0.9.237 — FC3, the foreign crews take their share of a contract — 2026-11-30, ready, see docs/queue/FC3-notes.md
A payer's site handed to the foreign crews moved its whole home contract to them, whatever points went: a site whose other
points were on FC2's pooled book had the home crews draw its material with nothing left to earn (ASH4c's ZERO_HOT seed 3, GDP
-85 at m275), and R1g's premium could take the allowance for material still to be drawn. `BuildingsStacks.handAbroad()` now moves
the points handed over the payer's own points of the site (value, units, allowance and points alike), the record owes the units
the contract moved, and `earnAhead()` leaves the allowance (`getHomeSpare()`). ForeignChoiceCheck 11 to 18: on main's methods the
claimed site draws 15,339 units against nothing from month 15 and GDP is -1,124 at its least; the totals to the cent through a
second handover, a cancel, a demolition, either crew last, a failing payer, a load and two payers. No format bump; a save made
mid-handover reads as it was saved. The 80 runs: no finding and no negative month; AUTO2's A3 (info) FAILs on one seed, 12 months.

### 0.9.236 — ASH4-A, one issue takes at most a quarter of a household's spare — 2026-11-29, ready, see docs/queue/ASH4-A-notes.md
From Jerus's answer of 2026-11-29 ("Yes cap for now"): one issue of the city's paper takes at most a quarter of the
households' savings past their cushion, counted in money (Auction.MAX_SPARE_IN_ONE_ISSUE, a dial a later batch may
restate). D32's bid, a fifth of the issue per point of spread over the deposit rate, stands under it. On ASH4's town a
30-year issue of four times the spare took 93.0% of the owner families' balance and now takes 23.1%; where the others'
room is small the sale falls short (2,186k against 6,015k there). That it is on the city's paper alone, not on a
business's bond (which reads as on main to the bit), is the orchestrator's call: ASH4-B asks Jerus. Reality: UCITS lets a
fund hold at most 30% in one government issue. What the households no longer take, the bank buys at the same yield, and
the one cost measured is its capital ratio, about 2 points thinner in the run traced (its room never short, the
treasury's interest level). The ensemble against 0.9.235: 80 of 80, PASS, hard 10 of 10, M1 0 and F1 0. Bank failures read 174
against 159 (81 against 79 with the months four policies share counted once), AUTO2 ends at 6.83M people against 6.98M, and
SHOCK and HIGH end smaller in 11 and 10 of 16 cities: none is significant. IssueCapCheck (seven sections) is new.

### GB7 — the builders' heavy checks run on the gate box — 2026-11-30, ready, see docs/queue/GB7-notes.md
A builder's suite, pick or named harnesses run on the gate box while it is free (Jerus, 2026-11-29: the laptop's memory
capped the lanes while the box idled; "preserving for gates and ensembles aka when its free its available"). batch-check.sh
hands them to tools/check-box.sh: the working tree goes as it stands, committed or not; the branch's own batch-check.sh runs
there in a clone; the output streams back, the logs land in target/checks, the exit codes and tags are as here. The compile,
pick, maps and Stale stay on the laptop, as do --fast, --timing, --judge and --here. A gate, dry run, night or ensemble there,
or reserved (check-box.sh --reserve ID, --release ID), sends a check to the laptop, a harness at a time, each asked for under
the 85% rule and beside no gate there; one that comes stops it in seconds and waits for nothing. A stopped caller or dropped
connection leaves nothing there; a box that does not answer is said and mailed once. A long harness gets an hour there, two
here; a run under 5 of the box's seconds stays. check-box-selftest.sh: 118 and 141 cases. Nothing of a gate or ensemble moved.

### 0.9.235 — WM1, the window's margin call is judged when it can be made — 2026-11-29, ready, see docs/queue/WM1-notes.md
The playtest's audit read the bank's window against its collateral at the month's end, after the month's reprices, so a window lent inside
its cap read as lent past it: a peg's break (ASH4, and the baseline's ZERO_HOT seed 15), the foreign debt's revaluation (BPM1's seed 4 at
m286 and ZERO_HOT seed 3 at m213; ASH4-A's m2366, which was the weaker D$ and not the rate's rise). It is now judged against the cap its
settle read, and the margin call at the next month's first settle, which must take the shortfall or leave it owed to the cent
(`LongPlaytest.WindowWatch`, read through `CentralBank.windowProbeForTest`, null in a game). A window lent past its own settle's cap, a call
never made or put off with the reserves there, principal written off, and anything lent outside a settle past the collateral of its moment
are each a finding; main's reading missed most of these. BankRulesCheck 3f to 3h prove it on fixtures for the peg's break, the dollar debt, a
rate rise and reserves short, and twenty-four mutations are red. The trace does not move: the 80-run ensemble passes hard 10 of 10 with F1 at 0 of 80
(0.9.228's 2 were this line), and its CSVs equal 0.9.228's in every column but the findings'. The same-month call is queued (WM2).

### 0.9.234 — KTO1, a harness out of memory ends at once — 2026-11-30, ready, see docs/queue/KTO1-notes.md
On 2026-11-30 KeptTimingCheck's FX thread outlived its OutOfMemoryError and hung to AllChecks' 1,740 s limit, and so did three of
the six runs of its timing pair. Each harness JVM now has `-XX:+ExitOnOutOfMemoryError`; `AllChecks` reads the JVM's one line as
a red of its own, which a known red before it would have covered (KnownRedsCheck section 9). `tools/nightly-timing.sh` stops a
pair at its first incomplete side, says which, never judges it OK or SLOWER, and goes on; the night's own such run counts too.
With it, CRL1: the Credits page has "The icons", Lucide's licence in full (ISC, and Feather's part, MIT), in the jar and beside
the exe (`legal/lucide/LICENSE`), pinned, and a build without it stops (`CreditsCheck` section 12); 87 of the 89 Lucide outlines
in `ui/Icons` are its 1.84.0's. Three credits of the nations' data were mended; what else is owed is CRL2. docs/queue/CRL1-notes.md.
With it, SW1: "No building the city could staff would move it now" (OA1, two years at 40% water) was never the staff: the works
was on site, the outcome AHEAD given NOTHING's words. The inbox's line now says the works on site and the months to the first
opening, or the water spent, posts nobody fills, or no order due. Words only: ZERO_HOT 6, 9 and 15 byte for byte;
WaterStaffCheck (new). What keeps the water short: SW2, SW3. docs/queue/SW1-notes.md.

### 0.9.233 — UX3, the alert row — 2026-11-30, ready, see docs/queue/UX3-notes.md
Every condition the game warns of is one mark under the top strip, beside the panel (UX1, mockup 7; Jerus: "appear on the
top and you can click to open or right click to make disappear"). A new model, Alerts, holds 38 kinds, one mark each, read
from the getters the old warnings read: the kind's icon on red or amber, a count where it stands for several, bad first, the
newest first, eight and then "+N". Pointing tells what it is; a left click opens it in the 560 px panel (its figures, its
last two years against the steps it worsens by, what to do, "Dismiss until it worsens"), the first page in UX2's panel; a
right click puts it away, with an Undo. A dismissed alert is back when it worsens a step, turns bad, or still holds twelve
months on; it leaves by itself when its condition clears. The dismissed are saved, no format bump. The inbox keeps letters
and each alert's story. Gone: the Needs you chip, its drawer and pin, the toasts' [!] cards, the bank's card on its 16 pages,
Trade's four. A month makes no node of the row and moves no page; AlertsCheck (new) and FrameCheck 14 hold the rules.

### 0.9.232 — HBS1, a save right after a hand build reloads exactly — 2026-11-30, ready, see docs/queue/HBS1-notes.md
A city saved before its first press reloads as the live city, to the bit: whatever was ordered, its state before the press and
its first two months, in cash, every pool of money, the people and the goods. The state was the founding's, not the build's: the live city has struck
none of the figures a month strikes (posts, fills, wage bills, utility prices and dispatch, the bank's branches, the world market), and a load
struck them all, so such a save came back as a city whose first month was half struck, 1.17 in cash off at a bare founding and
8.54 with a school ordered. A save in the founding month now strikes nothing as it loads but what the founding struck,
its wage table (Game, THE FOUNDING MONTH). No saved
field and no format bump; older saves in that month read right too. Bank.reset() empties the carry book it left. SaveFileCheck proves
the kinds of build, the orders taken back, the foundings, a city mid-construction and loads into a played game, every field of the two
games before a press among them: 197 of its 318 new checks red on main. The trace of a
city never saved does not move. Land bought between presses (LPM1) and a new city founded in a used game (NGR1) are queued.

### 0.9.231 — KT2, the Sectors list's kept month — 2026-11-30, ready, see docs/queue/KT2-notes.md
The nightly of 2026-11-29 read the Sectors list's kept month at 47.1 ms against KEPT_SECTORS_MS 18, from 6.16 on 0.9.215.
On the quiet gate box 0.9.215 reads 5.3 to 5.7 ms, RES3 (0.9.216, the next merge) 46.0, main 65.9 to 71.6. Each card shows
its sector's word, and asked `BuildCard.sectorInvestors()` for it, which weighed every market building of the sector; the
first-month line asked again. Since RES3 weighing a home is the whole housing forecast, run again for each of the
landlords' 14 forms: 2.1 ms each, 30 ms a list, twice a draw (1,012 of the profile's 1,077 samples). The word weighs nothing
now: `sectorInvestors()` reads what the sector filed and what is on its sites, and `sectorBuildings()` weighs each building
for the Investors page, which shows it. The list's kept month is 3.0 to 3.7 ms, budget 18 unchanged. The list and
each sector's Operations and Investors pages are node for node and pixel for pixel as before (308 drawings); the trace's
eight md5s are main's. BuildCardCheck section 8 and KeptCheck section 47 count the weighings. The landlords' Investors page
and the Homes cards still pay one forecast a home: KT3.

### 0.9.230 — UX6, the icon set: an icon and a colour per building — 2026-11-30, ready, see docs/queue/UX6-notes.md
From UX1 (Jerus: "an icon and colour per building"). Every one of the 174 kinds has an outline of its own on Icons' grid
(122 new, 58 of them Lucide's and 64 drawn here; no two kinds share one), and the same thing in another size wears the
same outline over a bar, short under the smaller and long under the larger. Every kind has a colour: a hue per family,
five steps of it over a group's kinds. Industry's five families (food, metals, making, materials, energy) are straw,
steel, copper, green and petrol, the city's own the people teal, the market's the business violet, each 4:1 or better on
the panel and on a raised block and none near a verdict's. `ui/BuildingLook` is the one place to ask, for Build's tiles
(UX7), the map's card (UX5) and Construction: no page draws them yet. A building added later without a line gets its
group's base glyph and its family's colour. BuildingDataCheck holds all of it: an icon and a colour each, no two of a
group alike, every path read by JavaFX's own reader on the 24 by 24 grid, any two of a group apart at 20 px, the colours
measured. Every class but these is main's byte for byte, so no page and no figure moves. Waits on nothing.

### 0.9.229 — UX2, the frame: the map as the ground — 2026-11-29, ready, see docs/queue/UX2-notes.md
The first of the UI lane's builds, from UX1's four picks (all A). The city opens on its map, and every page lies over it:
the rail's minimap is gone, and the map's key folds behind a door under the zoom, bottom right. The 84 px header is one
52 px strip: the clock and speed, then the treasury, population, GDP, inflation, out of work and the rate, each a label
in its area's colour over its figure and short line (which yields to its tooltip in a 1,536 window), then Needs you,
the building chip (the construction strip's tab until now), the rating, the inbox and Menu, moved from the rail's foot.
ui/Frame holds the 560 px panel beside the rail and the wide sheet over the dimmed map to a 44 px gutter, each under a
path line (Back, the crumbs, Wide, close): Back and Esc step up a level, a crumb's page keeps its scroll, and the same
rail button again closes it. No page has its narrow form yet (UX9-UX13), so every page opens wide, unchanged. The keys
1-9 and 0 press the first ten rail buttons, Esc folds the sheet, then the panel, and Space pauses. A month keeps every
scroller on a page at its pixel, on every page, and a toast coming or going keeps the page's (UX1's F3, Kept.Places).
FrameCheck proves the frame in the real window;
the model is untouched (the trace's eight md5s are main's).

### 0.9.228 — MKR1, Markets' clearing takes the whole bid when covered — 2026-11-29, ready, see docs/queue/MKR1-notes.md
Main's latent rounding, found at R1g's second dry run. A market gave each buyer bid x fill / bid of the local fill,
and each seller its piece take x offer / offered; with the offers covering the bids these round a step either way in
about one bid in twelve, and a step low was bought from the world. On R1g's path RefineryCheck's 600-house town met it
at m18: 9.09e-13 barrels (2^-40) of crude imported against "imported == 0"; BA1 had dodged it by holding 1900's deaths
off. Now a covered buyer takes its whole bid and imports nothing (Markets.share()), and the pieces the sellers give add
up to the take (handOver(): each its pro rata piece, the one with most on offer the rest). MarketClearCheck proves it and
goes red on the old lines; RefineryCheck runs 1900's deaths again. Every clearing's last digits move: the 80-run ensemble
on 0.9.227 passes (M1 0; F1 two ZERO_HOT runs, seed 3 from m204 and seed 15 at m82, both WM1's line, for the baseline's six).

### 0.9.227 — BPM1, the bank's purchased bond premiums carried — 2026-11-29, ready, see docs/queue/BPM1-notes.md
The bank now carries a premium it pays for the city's paper at cost and earns it off over the paper's life by the interest method,
to the first call on a callable line, as a real bank's book at amortised cost does (the OCC's Bank Accounting Advisory Series, 1A
questions 16 and 17). Main floored the bank's own discount at nothing and lost the premium to its equity the month it bought, at
the auction's settle and at the desks, the channel of ASH2's extra falling-rate failures. Its discounts move from straight-line to
the interest method with it. The desks buy at cost; a sale to the central bank or a buyback books its real gain or loss against
what the bank carried, each line's own whole. The Bank tab's balance sheet draws a net premium as the
tick at the net of what the bank owes, where the sheet nets it. No new saved field; old saves load as they were. BondPremiumCheck proves each path on a fixture of its own
and replays CBK3's ZERO_HOT seed 4; BankCheck, HoldersCheck and CentralBankCheck are restated to the real law. The central bank's
amortised cost is queued (CBAC1). The 80-run ensemble on 0.9.226 fails F1 and ships by name (the orchestrator,
2026-11-29): in two cities not on the baseline (seed 4 at m286, ZERO_HOT seed 3 at m213) the month's last reprice, of the dollar debt,
left the bank's window over its collateral cap by 0.0038 and 0.136. That is main's order of the month, which WM1, widened, is to
mend next; whether BPM1 makes it commoner over all seeds was not counted. M1 passes, and bank failures are 146 for 318.

### 0.9.226 — ASH2, the city's rate rule smooths and looks through food — 2026-11-29, ready, see docs/queue/ASH2-notes.md
From Jerus's Ashbourne findings 7, 14, 14b and 4. Handed the dial, the rule set it whole each month: one month's 1% in
prices moved the rate 1.5 points and back a year later (261 bp in two months), and a food shock took it from 11.7% to
22.4% in six months. Now it runs the world's banks' shadow, closing half its gap to the rule's rate in nine months, the
dial on the quarter point nearest it (Clarida, Galí and Gertler's 0.79 a quarter), at every strictness. It reads core
inflation, the index less food, energy and the city's fees (the Czech National Bank's), so the food shock asks 5.2 to
8.7%. The market prices the rule it knows (Broadbent, 2022), and trust judges the bank on its rule's path, not its lag:
judged on the whole advice, credibility fell to 50% and AUTO2's inflation rose to 3.36%; now 2.76%, main's 2.99%. The
shadow is saved (no format bump), and a band's mix adds today's currency term whole. Finding 4's 302 bp was the rule's
own volatility; the smoothed path prices it at 75 bp. RateRuleCheck proves it. The bank fails more on the way down than
main's (102 against 84 in AUTO2): it books a premium paid for city paper at once (main's; BPM1 mends).

### 0.9.225 — RES4, aggregate parking capacity and bills — 2026-11-29, ready, see docs/queue/RES4-notes.md
A city's parking bays are now aggregate pools, one per housing form. Supply comes from standing structures, and included rights are reserved with their titles. The rest is let to the households whose cars need a bay. Need is the exact binomial expectation per door: private bays first, and a lodger's car on the pool. The ask is struck on the facility's own capital and repriced by the housing rule. A standing project's homes carry the rest of its carry, and an unbuilt form's homes carry all of it, as RES3c's hurdle needs. Households pay with their fixed bills, so their next housing budget and a car's full cost both see it. Real Estate books a "Parking let" line. A share of a facility can pass to a common account, which pays its carry at cost and owes the rest as a call (HO1's to bill); its cash is a bank deposit, in M2, and earns its share of the deposit interest. A shortage deletes no car and is counted by reason. An old save reads as no leases and no bills. ParkingCheck's 569 checks cover each caused line, S = I + L + V every month, and the money to the cent. Measured demand, occupancy and fees: docs/queue/RES4-parking.md.

### 0.9.224 — ASH3, four small mends from Ashbourne and the founding year's hunger — 2026-11-28, ready, see docs/queue/ASH3-notes.md
The buyback and holdings cards say what the commercial bank books on the paper it gives up, and its capital ratio after.
A practice waiting on licences is demand for the school that grants them. The rollover nets maturities against last
year's operating surplus, what the city built left out (a saved series of its capital spending; the IMF's net operating
balance). Retail weighs every format when any is short and keeps its 5% headroom spare; a short shelf's price climbs
above a rising floor. A new town's first shop is read by the share of its job its staff would do, the order that closes
the gap is asked and built on its own, and every count is asked each test it was ordered under: the default town orders
its store in month 3 and is fed by month 8, where it went hungry to month 15. AshbourneMendsCheck; TreasuryCheck,
HungerCheck, MonetaryCheck (the 40% rate's grocery shortage is priced, its laws read at the shelf's floor) and
GoldStandardCheck (a gold town may leave by its own break, as Britain did in 1931) restated. The ensemble on the
new main: no money audit fails and no info verdict moves; one ZERO_HOT run meets WM1's window finding, a peg broken
after the month's last settle.

### 0.9.223 — ASH4, four checks from Ashbourne — 2026-11-28, ready, see docs/queue/ASH4-notes.md
From Jerus's Ashbourne findings 5, 12, 11 and 16, each caused on a fixture in AshbourneCheck. Finding 5 was a bug: the
households keep three months in the bank before they buy shares or paper, and the owner families, who take home nothing
but dividends, kept none, so a 30-year city bond took 91% of Ashbourne's deposits in three months. The cushion is now three
months of take-home or of the month's outgoings, the greater (HouseholdBalance.cushion), wherever savings are held:
shares, the city's paper, bonds and money abroad. The outgoings are the rent and the other bills first, then everyday
spending without what a fortune asks for, so a bond never takes next month's rent and a cushion grows with spending, never
with wealth; they are saved with each cell. What a household spends, on a car, a meal or a luxury, still leaves three
months of take-home in the bank (HouseholdBalance.spendingCushion), as before.
Finding 12 is real in the model: the yen piece is priced on the yen curve, unchanged by the D$, and 1917's yen rate is the
stand-in century's 13% where the Bank of Japan's was 5.11%, which EP1b's real rates mend. Finding 11 is real: two Lime Kilns
closed, and with one block of the month fewer over the 10 MW wires the scarcity price fell 78.5% for 12.9% less load.
Finding 16 is a defect of design: a lost job splits a family at once and the families re-form at 1% a month; its mend is
queued as HF1, which keeps the out-of-work adults in their households.
The 80-run ensemble on the model merged with 0.9.222 passes, hard 10 of 10, as it did on 0.9.221's. On 0.9.219's it
failed F1 by one path, AUTO2 seed 3 at month 148: CBK3's window audit read the cap after the same month's peg break had
repriced the bank's paper under a lawful loan, and the next month's settle called the margin. That is main's code; it
passes by name and is queued as WM1. There, bank failures rose in AUTO2, 76 against 52, 29 of them in seed 0 against
none; on 0.9.222's they are 55 against main's 58. It stays an unresolved risk, neither noise nor validated.

### 0.9.222 — PW9-G, wires ready with the power — 2026-11-28, ready, see docs/queue/PW9-G-notes.md
A utility orders no generation past what its wires will carry (REV-PW9 P1-b: 0.9.218's modern city ordered a 21 MW
diesel and nine steam stations behind 15 MW, and its July ran short by the wires). At a power order, a bond-raised one
too, the automatic builder first orders the wires the plant's load needs, through the grid's own step and its gates,
and allows no more of the plant than the wires opening by then carry in every month from its opening to its date, with
its own points on the crews, no cancelled or foreign-held site credited early, and the count the builders or the money
leave read again. The carry the plants rely on by each month keeps its date against power's later orders until the
standing wires carry it; other works never wait for it, and where they make the wires late, the plants' date moves
with them (a generator waits for its interconnection). The grid's forecast reads the busiest month to its horizon at
the city's latitude. No catalogue id; the saves gain the promised carry, no format bump. PowerWiresCheck is new; three
older fixtures are isolated from the law. The ensemble passes (hard 10 of 10); two info rows move to FAIL inside their
seeds' spread: ZERO_HOT H2 (-0.10% against -0.50%) and HIGH R2 (+0.41 points against +0.54).

### 0.9.221 — HG1, an empty shop starves a town — 2026-11-28, ready, see docs/queue/HG1-notes.md
Jerus's new 1900 city ("did the inflation broke?", desk chat 11-28) had no shop in 79 months. Retail's staffing
gate counted only spare workers, and the founding's own posts kept the diploma band short, so every shop format
was refused. Meanwhile 97.5% of the town went hungry, the price index never based, and the top bar said "Nothing
needs you". A shop the town goes short of is now staffed at the city's fill, as every post of its tier is, but only
as many as close the gap its shops, even fully staffed, leave in the households' need; the 80% stays. The index
bases on rent and any outside good bought (meals, fuels, cars), never fees, and groceries join it after a year of
sales without a jump.
NEEDS YOU has a FOOD row, listed from 4% hungry and red from 20%, with the door that mends it (Build > Shops, or
the food promise). On his copy: shops at m81, shelves full by m86, the index based at m103, the first rate at m116.
HungerCheck proves each part.

### 0.9.220 — CBK2, QE and QT at the player's pace — 2026-11-28, ready, see docs/queue/CBK2-notes.md
Jerus, 2026-11-26: "setting it at 10% doesnt mean it goes to 10% right away,
just means thats teh cap". The holdings dial is now the cap, reached at the
player's pace: Auto, as before, or a set share of the term paper a month,
both ways. QT runs off and sells at market, the gain or loss in the bank's
profit, or runs off alone, capped at the pace. A law on direct purchases,
off by default as at the Fed, the ECB and the Bank of Japan, lets the bank
bid a share of each term issue at the auction's price within the cap,
as the Bank of Canada does; past 3% of GDP a year it costs trust, adds
up to 9 points to expected inflation and weakens the D$ (Argentina 2020,
Ghana 2022). On Policy's Bank rules page and the central bank's Policy page;
the defaults leave every city as it was (CentralBankPaceCheck).

### 0.9.219 — CBK3, the window against collateral and the bank's rules as dials — 2026-11-28, ready, see docs/queue/CBK3-notes.md
The window lends against eligible loans and government paper after haircuts;
the share desk needs stable cash, and excess wholesale funding is borrowed
abroad at a term rate in the city's own money. Nine saved bank controls appear
on Policy and the central bank's Policy page. Statements separate actual
window and foreign borrowing, old saved claims remain truthful, and mature
share valuation no longer revives an old offering price at zero earnings.
Monthly play audits both funding limits and counts when stable cash binds.
An unpaid window-interest bill stays owed and bears the past-due rate until paid.
Government keeps its native scroll gutter, so wrapped redraws stay put.
The copied-city evidence, ensemble comparisons, individual failure increases and
native credit-crunch fixture evidence are recorded in the notes.

### 0.9.218 — ASH1, power for a small town — 2026-11-27, ready, see docs/queue/ASH1-notes.md
From Jerus's Ashbourne findings 1, 2, 9 and 8. The overview's POWER row read the plants alone and said "204% served" while the
wires shed 4.6% of the month; it now reads the lesser of the plants and the wires, "by the wires" and red when they shed load,
and its card offers the wires. The only grid step past the free 10 MW was a Cr 22.1M, 100 MW Substation; the Distribution
Substation (id 173) is 5 MW at the same price, ground and crew per MW, after 1924 city substations of 3-6 MW, and the
auto-builder grows the wires in those steps. The grid's posts are offered at the share of the carry the peak uses, so an
idle Substation no longer takes a small town's diploma holders. The months left on a site read its pace, the work the
month gives it, on every screen (28 months had read where 17-18 was the pace). The auto-builder no longer orders a grid site
again while its small units open in turn. TownGridCheck proves each, the money audit exact over a growing town.

### UX1 — the interface rework's study — 2026-11-27, ready, see docs/queue/UX1-notes.md
The study for Jerus's interface rework: the map as the ground of every screen, going deeper while it stays in view, alerts as a row of marks at the top. A picture tool, `ui.PagePictures`, writes every rail page and sub-page of a city, 122 of them, at 1920x1080 from a copied slot or the playtest's city at any month. A new harness, `UiSteadyCheck` (in AllChecks and its display list), holds the real window still on every page. An unchanged redraw must move nothing, rebuild nothing and grow nothing, and a month must keep the scroller's pixel. Its 33 reds on today's pages are three faults, each a known red owned by the row that mends it: Services and Infrastructure breathe by a pixel, Revenue rebuilds a line, and Build's Industry holds its place as a fraction. The audit reads all 122 pages on three cities, the young town of slot 1 and the playtest's city at 606 and 2,406 months, and finds alarms buried in six places, walls of cards, money written many ways, and Build not telling the city's buildings from the market's. Ten mockups in the game's own look over the real map draw four picks for Jerus, each with a recommendation and its alternatives: where pages open, the needs, the alerts and the build screen. Twelve rows, UX2 to UX13, are queued with their briefs, written to the recommendations. Nothing a player sees changes; `docs/studies/ux1/`.

### 0.9.217 — AP8, slot 9 at 50x: the households' bond orders and the build quote — 2026-11-27, ready, see docs/queue/AP8-notes.md
Slot 9 was still short of 10 months a second at 50x after AP7. Each household bid the bond market posted walked every
better bid on its side, working out the rounding band at each one. A side that stands in plain price order now finds the
place by halving, and the old walk finishes from there. A bid out of plain order, which rounding allows, puts the side
back on the walk until it empties. The build quote read the order's terms abroad twice and now reads them once. It is
exact: the playtest trace's eight md5s are main's. OrderBookCheck proves the order writer by writer against a book that
walks, to the bit. BondCheck proves it in play and across a load, and BuildAdviceCheck proves the quote. Each removed
invalidation shows red. On slot 9 the bids' placing fell from 5.7% of the window's thread to 2.6% and the quote from
8.4% to 4.7%. A headless month is 2-6% shorter. Build and Land stay under 10: AP9 is queued with the next causes.

### 0.9.216 — RES3, home choice, typed rents and the 14-form catalogue — 2026-11-25, ready, see docs/queue/RES3-notes.md
Activates fourteen residential recipes and thirty-two comparable dwelling classes,
with funded census budgets, retained paid and hosted incumbents, explicit sharing
and crowding, class rents and actual occupied receipts. The existing builder and
funding path receive the actual mix, costs and work; the synthetic pipeline is retired.
Commits historical and present-day quote, budget, availability and paid-build reports.
Emergency shelter keeps funded demand for separate doors; paid and hosted placements
clear together. Past the census line, more than two a room, a family lives overcrowded
as the 1901 census counted it, never doorless, and a family that could pay and finds no
door standing boards with a housed one, paying its hosts board, as a fifth to a third of
town households took boarders about 1900; a household beside another family is overcrowded
only past two persons a room; movers weigh the half share they would take,
and the incoming forecast is bounded by migration's own draw.
Feasible orders use the affordable backlog and actual operating returns.
Rent CPI follows comparable class bills; completed consumer purchases supply reference
weights, including saved new-car and petrol observations and separate home fuels.
The fund's Search keeps the rows on show at each Show more and makes only the next forty.
The bank repays the central bank's window only out of the reserves there are, the rest owed to the next settle and charged the window's rate until it is repaid, so M0 never goes below nothing.
Contract funding, class flows, wage indices and CPI observations use save format/floor 67.

### 0.9.215 — AP7, slot 9 at 50x: the maintenance valuation's eligibility read once — 2026-11-26, ready, see docs/queue/AP7-notes.md
Slot 9 was still slow at 50x after AP6 (Jerus, 2026-11-25: "ok once again, slow down, slot 9"). Whether a city warrants
its first school or plant was asked again at every count the auto-builder tried and at every date of a works' maintenance
horizon, each time walking the known buildings and their research, though nothing in the city moves inside one search.
It is now read once per search or valuation and never kept past it. It is exact: the playtest trace's eight md5s are
main's. BuildAdviceCheck proves it writer by writer (people, a build, a demolition, a template, a research step, a load),
each on a city of its own, held against bare to the bit, and every block red when the answer is kept. On slot 9 that read
fell from 13.2% of the window's thread to 2.4%; Build went from 7.4 to 8.7 and from 6.1 to 9.0 months a second, Land 7.3 to
7.7 and 7.4 to 7.9. Build and Land are still short of 10: AP8 is queued with the next causes, measured.

### 0.9.214 — CBK1, the Bank tab's two banks and the central bank's page — 2026-11-26, ready, see docs/queue/CBK1-notes.md
The Bank tab opens on a choice (Jerus, 2026-11-26: "when you click bank you have two options, the commercial bank, and the
central bank"). The commercial bank keeps its pages, behind "Bank › Commercial bank". The central bank has nine of its own.
Its income statement runs from the window, the treasury's advances and its paper, less reserves, to the profit, the
remittance and the loss carried. Its balance sheet stands against a year ago, and money made and destroyed comes to the
change in M0 to the cent. Holdings shows the maturity ladder at face and market, with what it takes off the curve. The
other pages are inflation and trust, M0 against M2 with the vault, history, and Policy's own dials. Finances › Money and
Government open them. The figures are written beside the month and read by nothing in it, so the playtest trace's eight
md5s are main's; they are saved at the end of its own array, so an old save reads them as zeros. CentralBankStatementCheck
holds the statements to its figures, and KeptCheck 104-106 the pages.

### 0.9.213 — AP6, slot 9 at 50x: the posts past, the bond book and the month's sector walks — 2026-11-26, ready, see docs/queue/AP6-notes.md
The jobs array reads the farms' posts past once per call; the month reuses AP5's stamped raw posts and ordered sector groups, with offered shares and sector getters live.
Household bond posting folds each touched ledger once with the original sorted sum, retaining eager settlement elsewhere.
Warmed writer checks compare the held readings with the bare ones as raw bits; all 20 notification/input/work mutations are red, including a new stack on site and exceptional bond settlement.
The slot-9 copy's paired headless mean is 293.4 → 271.3 ms/month; at 50x Build 3.7 → 6.7, Land 3.9 → 6.1, People 3.6 → 8.1 and Sectors 4.8 → 9.7 months/second.
Frame p95 remains above every budget; AP7 queues the maintenance valuation's repeated eligibility reads, measured and not built. Save format unchanged.
All eight default trace MD5s equal main's; no ensemble. Compile, save/reload, bond, labour and builder checks pass with named main reds; the ALL run's funded-sale fixture red also reproduces on pinned main.

### 0.9.212 — MR1, Manufacturing's re-order after a bleed sale — 2026-11-26, ready, see docs/queue/MR1-notes.md
Manufacturing arms recovery at the distress rule's operating-loss runway while
lent, then waits for twelve consecutive closed months covering running costs
before ordering new plant. Short self-funded losses leave ordering unchanged.
Its saved record excludes plant-sale scrap receipts; interest alone does not
restart recovery. A caused bleed fixture proves the hold and return to ordering
across a save. PopulationCheck keeps its city and 80% decade bound, measures the
actual migration target, and reconciles it from that city's own draws and pulls.

### 0.9.211 — AP5, the auto-builder's pass holds the labour figures — 2026-11-26, ready, see docs/queue/AP5-notes.md
Slot 9 was slow again at 50x (Jerus, 2026-11-25: "ok once again, slow down, slot 9"). The auto-builder's pass, half the
window's thread, asked again for the vacancies, the posts and a sector's buildings for every works it valued. While the
pass, or the Build Overview's draw, holds its scope, the vacancies are now held against every number their fill reads.
The stacks' posts and each sector's stacks are held against a count raised after every change to a stack's buildings, a
building's posts or sector, or the list, so after every order. It is exact: the playtest trace's eight md5s are main's,
and so is slot 9's log. On slot 9 a month went from 476 to 359 ms headless, and 50x from 5.6-9.2 to 7.7-10.0 months a
second. LabourCheck changes each input after a figure is held and compares the next reading with the bare one;
AutoBuildCheck compares 20,424 held readings in a real pass, none off by a bit. Four screens are still short of 10 a
second: AP6 is queued with the next causes, measured.

### 0.9.210 — QR1, the distress rule sells plant that pays its running costs — 2026-11-26, ready, see docs/queue/QR1-notes.md
The distress rule now requires the operating-loss runway as well as net losses before selling plant. Interest alone cannot make an overdrawn sector liquidate plant that pays its running costs; its unpaid debt remains with the existing bank restructuring. Sustained operating losses still sell at the existing quarter rate. Statement-driven fixtures prove the interest-only hold, both sides of the operating-loss threshold, recovery and the surviving restructuring path. The bank's sale fixtures still exercise their money audits to the cent.

### 0.9.209 — PW9, a small firm plant for the early towns — 2026-11-26, ready, see docs/queue/PW9-notes.md
An 850 kW Small Steam Station gives 1900–1914 towns a firm coal-fired choice
with period capital, fuel efficiency and a 15-month construction setting.
The ordinary planner orders it for a 1906 town that otherwise buys the
86 MW Oil-Fired Plant. Catalogue parity, fuel buying and date gates are
checked. The town keeps its jobless founding power when new utilities hire;
built plants still depend on their workers. Queued generation and loads
are compared by whole dispatch months and the next seasonal peak, preserving interim
needs. Existing plant ids and the save format stay intact.
Future power offers pass the ordinary first-unit funding screen before
vetoing an affordable present step.

### FS6 — the map sweep: MapCheck, PlanCheck, OrderSearchCheck, BuildingStackCheck, GatewayCheck — 2026-11-25, ready, see docs/queue/FS6-notes.md
The map sweep's five harnesses cause their premises on fixtures of their own and assert them hard, with no waiver
(flaky-suite study 6.5; takes BQ1, LM1-R and KS1-rest's three map timing lines). MapCheck 2c buys its two blocks
as the land market sells them, whole blocks of the level that may hold ground the city owns, beside the district's
streets, so the second block's arrivals reach open and closed cells and its share law checks something; a block
apart from the streets keeps none of the streets laid on it, as land with no road to it is not built up. 8d's mine
copy holds what its ground holds by the auto-builder's ground rule and is drawn one for one before and after the
birth. The + floor on MapCheck 1's played city (Map 1, Plan 17) is PX2's. Harnesses only. Untagged: the game is unchanged.

### PF1 — the power forecast reads works under construction — 2026-11-25, ready, see docs/queue/PF1-notes.md
REV-PW3g read LongPlaytest's m116-m150 power served at 0.57-0.61 as a power forecast blind to a mill under construction.
PF1's trace on 0.9.208 found that the forecast already carries every non-power works on site, at its rated draw, from the
month its queue opens it (`WorksValue.pendingPowerLoad()` in `BuildAdvice.powerSupplyDemand()`, since HW1), and the need
date reads it, so no game code changes. PowerPlanCheck 9 now pins the law end to end. Two towns know only the Diesel
Station. In the one with a Large Mini-Mill on site, whose opening falls a month at a time, 6 diesels are ordered on line 12
months before the mill opens. Its twin without the mill orders nothing at any of 48 steps, and under a trend-only forecast
three of its checks go red. A utility plans a large load the same way, from its signed request on its ramp schedule
(ERCOT's 2025 Long-Term Load Forecast). The 1900 default city never learns the mill in 240 months. Today's city still steps
at m120, from plant leads of 30-130 months against a 29-month build, and has no small firm row before the 1910 diesel (PW9's).
Untagged: the game is unchanged.

### 0.9.208 — OA1, the open ask holds an essential works for years — 2026-11-25, ready, see docs/queue/OA1-notes.md
Automatic building's open ask (D30) now spends the bond money it raised on the works it raised it for. The reserve
was taken out of an ask's proceeds, and once its sales passed the order's cost nothing was offered again, so the debt
limit's test never ran: in PW3's ensemble a Water Treatment Plant's ask held its raised money for 135 months with water
served at 26%, its earmark keeping every other order waiting "for Water". An ask's proceeds now come first, outside
the reserve, as a real city's restricted bond proceeds sit beside its operating reserve (GASB 54, GFOA), and they pay
the works as a fenced fund would: where the month's bills drew the cash under them, the order is placed all the same
and the treasury is overdrawn by what the bills drew, as far as the central bank advances. The paper is never sold
twice; an ask the treasury cannot pay waits at most six months open, then is withdrawn (the six months a tax-exempt
issuer has to expect to bind its proceeds, 26 CFR 1.148-2(e)(2)). AskProceedsCheck causes it from a town short of
water, the drawn and short-market cases played for months (15 red on the old rule); AuctionCheck's "bills draw the
money" and WorksFinanceCheck's fully raised ask are restated to that law.

### 0.9.207 — FB11, held towns: why no works pays, and the advisor's land funding — 2026-11-25, ready, see docs/queue/FB11-notes.md
The playtest's player buys the ground a sector waits on with a bond, where its cash share could not. While the city's landlords or a works wait for
ground, the player pays what the share allows from the cash and raises the rest, an overdraft with it, on the funding page's bond (the land office's
own route). It does so only when its own test for borrowing carries it: the interest on the whole debt, the new bond in it, at the bond's quoted
rate, at most a quarter of the tax (main's rule, no principal in it). Never when the land is paid from the vault; never for ground nobody asked for.
LandMarket's whole offers, prices and sellers are untouched; `-Dplaytest.groundFunding=off` plays the old player. In Rotterdam's 1900 city, held
283 of 401 months for ground on 0.9.206 with up to 394,000 in its treasury, the landlords waited 4 months and it held 443,756 people at month
1,302 (42,503 on main). Measured again on 0.9.206, the held towns of seeds 3, 11 and 13 (RE3-J) and seed 14's housing finding (FB11H) are gone
on both foundings, so those two rows left the batch.

### 0.9.206 — R1g, the 1900 city grows — 2026-11-24, ready, see docs/queue/R1g-notes.md
A city founded the 1900 way grows now, and the founding screen and the playtest (the gate's audit) found it by default: today's city under
`-Dplaytest.founded=today`. It had stalled at a few hundred people, because 1901's wages paid for today's homes (rent 0.61 of take-home at
month 60) and today's diploma posts met 1901's workers. Its homes are built to 1900's standard, and their cost moves with the households' pay,
on its last twelve months' mean, capped at today's home (Jerus: "its cost moves with WAGES"; `-Dr1g.walk=off` holds it at 0.29 of today's).
With no school, the young learn the year's trade at work as apprentices. On 0.9.174 the playtest's 1900 city held 1,852,269 people at month
2,400, its rent .307 of take-home on average. The default city now starts in 1900, so the 80-run ensemble plays it too: its final
populations are 68% of today's city's under AUTO2, 59% under ZERO_SLACK, 25% under ZERO_HOT, 24% under SHOCK and 15% under HIGH, and the
five T2 rows read FAIL against 0.9.202's baseline (docs/ensemble/R1g.md; M1 and F1 pass in all five). The walk's months are saved, with no format bump. Village1900Check proves the stall, each fix
and the walk. The city's repairs to its own buildings are government consumption now, paid or owed: their imported material came off GDP
with nothing against it, so a 1900 city whose building stopped read GDP below zero (GdpCheck). The foreign contractor's points are earned at
his price the month he builds them, their material on top, out of the contracts whose payers paid it, never more: the 1900 village, whose own crews are a handful,
earned them at its sites' rate and imported them at his, and read GDP below zero at month 15 (ForeignCrewsCheck). The 1900 playtest is the
slower (38 minutes for 2,400 months on the PC against 18). A farm fitting its last tractor now clears its old captive feed, so its crop
agrees after a reload.

### 0.9.205 — RG1, farm ground at a farm price, by policy — 2026-11-25, ready, see docs/queue/RG1-notes.md
A new policy on Policy › Zoning: the fields' zone may be made a farmland reserve, as BC's Agricultural Land Reserve,
Oregon's exclusive farm-use zones and Ontario's Greenbelt are. Its ground goes to farms alone, the fields and the city's
own Wind and Solar Farms. It sells and is assessed at the farmland price: what a hectare of farm ground sells for in the
nation that sells the city its land (Statistics Canada's farm land a hectare, by each nation's land factor), outside the
crowding premium, never above the going price. A crowded city's wind farm, whose ground was three quarters of its
capital, has it at under 1%, so the planner builds farms where it built none. The city gives up the difference on every
sale and on the roll. It is off by default: no zone, or a zone at a share, prices the ground as before, and an older save
reads as no reserve. FarmlandReserveCheck causes both paths. To look at on the PC: the fields' zone page, the reserve's
card under ITS PRICE, and the dial kept while the reserve stands.

### BX2 — PackagingCheck reads BX1's zip line — 2026-11-25, ready, see docs/queue/BX2-notes.md
BX1 named Windows' own `tar.exe` by its full path in `Build EXE.bat`, and PackagingCheck still found the zip
by `tar -a -c`, so main was red on "the image is staged and checked after jpackage and before the zip" from
4183928ca on. BX1's gate never ran PackagingCheck: `tools/pick.sh` tied no harness to the bat, and R1g's dry
run found the red. The check now finds the zip by its full line and asserts that the zip is made by Windows'
own tar, never a bare `tar` from PATH. The pick runs PackagingCheck when the bat changes. Untagged: the game
is unchanged.

### BX1 — Build EXE.bat's zip is a zip from any shell — 2026-11-25, ready, see docs/queue/BX1-notes.md
`Build EXE.bat` zips the game with Windows' own `tar.exe`, named by its full path. Called from Git Bash, a bare
`tar` was Git's GNU tar, which ignores `-a`: 0.9.204's `CityBuilderSim-0.9.204.zip` came out a plain tar
(603,791,360 bytes, a whole number of 10,240-byte records, zeros at the end) with exit 0, so the
Compress-Archive fallback never ran, and butler refused it ("zip: not a valid zip file"). The release went up
re-zipped by hand (itch.io, channel `windows`, build #2497681). Untagged: the game is unchanged.

### 0.9.204 — WG3, schooling on pay after cost — 2026-11-25, ready, see docs/queue/WG3-notes.md
College, university and the four professional schools now enrol on what a qualification pays after its cost: the path's
earnings once its courses end, less every fee along it, valued at the dearer of the student loan's rate, the policy rate
and a 3% floor over the adult stage's working years left. The wages a student gives up count once, as the gap to the
step below (the study's prototype had counted them twice). A degree promises its best job open without a licence, no
longer the doctor's wage, so a founding whose degree pays 1.15 diplomas draws no university class. High school keeps its
coverage and affordability rule. Policy → Wages has a second page, The ladder: each qualification's pay and pay after
cost on one axis, with its posts, holders, course months, fees, wages forgone and a verdict. To look at on the PC: The
ladder at a narrow window, both adult stages, the shared zero, negative outlines and muted no-post rows.

### 0.9.203 — PW1-R, PW1's review follow-ups: power billed on the kWh served — 2026-11-25, ready, see docs/queue/PW1-R-notes.md
Power is billed on the kWh the month served. The grid dispatched each month at its season, July's load about a fifth above the year's mean and April's an eighth below, and bought its fuel on those kWh, but billed every class the year's mean, so the utility's margin took the gap. A bill is now the draw at the ratio delivered, the season its book was dispatched at and the class's price; the prices stay a kW of the year's mean, which the works' choices read. The water's bills carry the season too, its works' power served at it, while the planners read the water's price at the year's mean; the Services screen shows the month's load the bills carry. A works' own generation is worth, in its plans, its draw replaced at its class's price and its surplus at what the grid pays the works for it, no longer all of it at the class price (SpreadPlanner.ownCosts). A saved struck book is held field for field through a save (SaveFileCheck); a save's fuel names are read through Good.byName, and the month between a dispatch and the statements it bills is said where the book is described. BuildCardCheck's POWER row is held to the grid's own figure and reads whether a wind or solar farm stands.

### 0.9.202 — PW3, wind and solar by place and season, and the power planner — 2026-11-24, ready, see docs/queue/PW3-notes.md
Wind, solar and the rivers now run by calendar month (EIA's 2025 fleet), the sun by latitude and rack (PVGIS 5.3, CC BY 4.0), and a city south of the equator on its own season. A wind or solar farm's firm credit falls with the variable rows' share of the energy, to a tenth at half. The power planner, in the advice and the automatic builder alike, runs the reserve test first: firm supply against the year's peak hour with a 15% margin, the works' own power counted, a plant on site counted from its opening, and each plant at its own posts' fill. Among the firm rows its order is the one cheapest a firm kW-year for the slice of the load the gap lies in: coal short at the base, a peaker short at the peak. A wind or solar farm counts at its falling credit, so wind alone never passes the test; where one farm's credit closes the gap and its year's cost, less the running it saves, is below the firm pick's, the farm is the order. A gap under three tenths of a plant (Jerus's share for oversized works) orders it only when the peak of the year's highest month is short at the plant's own completion, and a gap only the planner's horizon and margin project waits. A plant is ordered only when no faster one, on the menu now or brought by the calendar in time, could still be on line by the date that month falls short and meet it for less, so a slow plant is committed early only as the cheapest way to meet that date, and a gap of a few megawatts waits for a diesel's last month on time. So a small town is no longer sold, on credit, a plant many times the size of its grid, and the other works wait on power only when that month's peak is short of it. A power site past its deadline is no longer dropped whole: each plant on it counts from its revised opening, so a late coal plant is not ordered twice. When the test passes, the spread orders one more plant where re-dispatching the year shows it saves more than it costs: wind beside diesel, nothing beside coal. A large plant's ground is assembled past the listing, up to 96 offers, priced at the whole offers' own prices before any money moves; an order that cannot be placed buys no ground and sells no bond. Research E25, the single-axis tracker, lifts a solar farm from the fixed rack's yield. PowerPlanCheck is new.

### 0.9.201 — R6e-rest, the engineering rows R6e held — 2026-11-24, ready, see docs/queue/R6e-rest-notes.md
A city founded the 1900 way now finds the pressure exchanger (E22, 1997). A Desalination Plant built before it draws 13,454 kW, not today's 10,880, until the player fits the exchanger, and a plant built after comes fitted. The step is Las Palmas III's measured 3.49 to 2.68 kWh a m3, on the reverse-osmosis step alone.
While its patent runs, to June 2017, a city that fits it pays the licence on the power it saves.
Reverse osmosis itself, GPS autosteer, driverless haul trucks, endless strip, calcined-clay cement and the electric long-haul truck stay as they were: no source gives a measured step the game's figures can undo, and the notes say what was searched.
Saves from before this version no longer load (format 66).

### 0.9.200 — FS5, the KeptCheck sweep from section 55 — 2026-11-24, ready, see docs/queue/FS5-notes.md
KeptCheck causes its fund settlements, standing bids, held household cells, paper holdings and policy controls, and awaits the saved-city worker's result.
Retention counts the nodes drawn again; recurring rebuilds, repeated geometry differences and every content mismatch remain hard. Trade count-up covers changed and unchanged saved-month words at the real clock rungs.
Fresh Bank and Government comparisons restore their body and target owners even after an aborted draw; no-window bench minimaps stop their retaining timer.
Blank native label skins no longer keep a font strut after their words disappear, with exact signature, pixel and node-identity controls.
The unchanged 1536 MiB object budget normalizes reconstructible renderer caches and soft-reference age while preserving Canvas targets; a separate weak-reference guard rejects deliberately retained real pages.

### 0.9.199 — CY1, the planner appraises a processing works over its cycle — 2026-11-24, ready, see docs/queue/CY1-notes.md
A processing sector (Iron & Steel, Copper Refining, Wood Products, Cement & Concrete) now tests each works it might order on the lesser of the month's earnings and their mean over its last 12 months, so a one-month spike or a cycle's best month no longer orders a works the year does not pay for (FC2's seed 1 ordered one a month to 181 Rod Mills on a three-month cycle; CU2's seed 1 a refinery on a one-month spike). Its words say when the year held an order back.
A kind counts idle when its last works earns below nothing in the month or over its year. A paying month no longer starts the count again. A kind idle over its year is sold without waiting for the whole sector's six losing months, but only in a month its last works loses in and over its year, so a recovery's paying months sell none.
Copper Refining builds no more of a kind while its works making the same goods, standing and on site, would run under 60% of nameplate on last month's make (180 mills stood at a quarter of theirs for want of cathode that paid).
Each kind's year and the month's run are saved with its sector; an older save starts with an empty year.

### 0.9.198 — FC2b, the choices that use the foreign crews — 2026-11-24, ready, see docs/queue/FC2b-notes.md
A payer may now hand its share of one site's remaining work to the foreign crews (Jerus, 2026-11-22: "something finished in 20 months is better than something finished in 100 months"). They build it on the site at their own pace, about the threshold's months, and at their price; the payer pays the extra over the home price, and money already spent is sunk. A business weighs it each month by its earnings brought forward over the months saved, which is the interest on its cost plus the earnings past it. The city hands a site from the Construction screen's Foreign crews card (Jerus: "if roads are causing the issues then you could pay more to get just roads fixed"), which shows the price, the months saved and the interest saved. A shared site splits by the points each payer put on it, and the other payers' work stays with the city's crews. The crews' bill is the builders' import of services. Save format 65.

### 0.9.197 — FC2, construction traded with the world — 2026-11-23, ready, see docs/queue/FC2-notes.md
Jerus, 2026-11-22: "make it a imported/exported good... the base cost is still in domestic currency but the excess is in foreign currency". Foreign crews are always on offer at the city's base price for a point plus an excess of 15% of the world's base price for the same work, in foreign money (`BuildersShort.FOREIGN_EXCESS`), so a strong D$ makes them cheaper and a weak one dearer.
An order's work goes abroad past the months queued at which the builders' premium reaches that excess: never under the 9-month knee, and at most 21 months whatever the currency (`SURE_MONTHS`, a year past the knee, the time an owner takes to tender work abroad and have the winner start); 20.5 at par.
A weak currency barely raises the threshold: the cap, the premium at 21 months (16%), is barely over the 15%, so a D$ about 6% under par already sits at it and every weaker one changes nothing more than the share of the price paid in foreign money, while a strong D$ lowers the threshold as far as the knee.
An order's work past the threshold goes to the foreign crews as it is billed, a building the threshold falls in split at it (so one giant building, a substation or a power plant, no longer holds the city's queue past the threshold and sends every later order abroad), at what its quote charged for them: the excess at the month the order itself makes them run, so the payer pays a big backlog's dearer price and the builders' cash carries no gap. Work quoted at home stays at home, and a restart, a demolition and the paving are priced at the premium at home. A cancelled order takes its own share of the crews' book off it, and a currency reform carries the book's price and the world's price of a point, so a reformed city is the same city. Their month is their book in the threshold's months, so a 240-month backlog is built at the threshold's pace. Their excess rises with their month, half way to +80% at twice the builders' own (`SUPPLY_HALF`), and they bring their own crews.
Under the knee the builders sell the points no site took abroad, at the world's base and the city's own excess, booked once as the builders' exports in the audit, the national accounts and the current account.
The Construction screen's gauge and rows, the build card's line and the BUILDERS flag show both offers; the Trade tab carries the builders' export on a row of its own, so its sold abroad is still the balance of payments' exports. FC1's 5% floor, its double price and its quarter-month capacity are gone.
The figures rest on the World Bank's 7.5% domestic preference, the cost of flying crews in (up to 10% of a job), expatriate costs, demand surge after disasters (10-50%), and the time to procure works abroad (270 days in Korea, years in the slowest; FIDIC's 42 days to commence).
ForeignCrewsCheck proves each bound at three rates, under domestic inflation, for the export and for a 240-month backlog, its bill the payer's quote to the bit, for the building the threshold splits, the cancels and a currency reform; ForeignCheck's founded town, with the crews on, is built partly abroad at its payers' price (139,931 points quoted for 37,152.30, billed to 1.96e-16, the 500 houses whole at month 13 with 1,253 people); ConstructionTrapCheck moved to the new truth. A saved split factor under 1e-12 now loads as saved. No format bump.

### 0.9.196 — R6f, research: the 1996-2024 medicine, business and law rows — 2026-11-24, ready, see docs/queue/R6f-notes.md
Three rows enter research with something behind them, each undone in a 1900 city until it is known.
M12, robot-assisted surgery (Jul 2000): its 0.23 days off keyhole surgery on 0.78% of stays, so
general care's stays are a little longer before it; the four later stays rows keep 1950's 10.0 days.
B10, the AI assistant (Nov 2020): the Contact Centre's agents are 14% more posts before it, for the
same calls. L8, Basel III (Jan 2013): the 8% minimum stands throughout; the 2.5-point conservation
buffer comes with the row, and before it a bank's buffer is its own worst year alone. A load or a find
re-derives the bank's rule and the medicine at once. ModernRowsCheck proves the three. A city founded
the default way is unchanged. SAVE_FORMAT and its floor rise to 64: a format-63 Contact Centre before
B10 loads modern. M19 (hospital at home) and B9 (the tick) are queued, with what each needs.

### 0.9.195 — LP-G1, keep ground ahead across the player's long skips — 2026-11-23, ready, see docs/queue/LP-G1-notes.md
The test player looks at its ground across a skip: `LongPlaytest.skipWatchingGround()` runs the skip a month at a
time and makes the unchanged `keepGroundAhead()` look whenever `BuildAdvice.HORIZON` months have passed since the
last, in the playtest's loop, its Earth city and the ensemble's controller (the cash share per look, the line and
the hold when the share cannot pay are as they were; the fixtures `probePlay()` builds keep main's rhythm). The
default seed 0 went 62 months unlooked (m742-804) with its landlords held for land m756-804; now no gap passes
six months and every month held for land follows an offer the share could not pay. The same in the ensemble's
seed 9 (no look m482-603 before). Held for land, the player's city grew slowly: seed 0 now ends at 5.7 million
people (1.3 million), in about twice the time. `GroundSkipCheck`: the old skip's hold, the timely look, the
unaffordable offer. Versioned with no change to the game: the ensemble's baseline moves (docs/ensemble/0.9.195.md).

### 0.9.194 — PW2, the power plants and their fuels — 2026-11-23, ready, see docs/queue/PW2-notes.md
Five new power plants, each burning its fuel from the market by the MWh: the Oil-Fired Plant (1900), the Diesel Station (1910), the
Oil-Fired Turbine (1949), the Biomass Plant (1970) and the Solar Farm (1982); the Coal Power Plant and the Wind Farm refigured to
spec-electricity §2.3 (coal 325 MW at $3,271 a kW, 60 months, 200 acres; wind 20 MW at 33.8%, from December 1980). Fuel oil and diesel
are bought from Refining, pellets from Wood Products, the rest imported, each paid once in the money audit and the Trade tab. The sun
runs after the wind, by its hours. A coal, oil-fired or biomass plant stands only where the city owns sea, a lake or a river (NO WATER
TO COOL IT); a plant stands no sooner than its months, whatever the crews; each kind is offered from the year it was first built
(Jerus: "the rec, later research will change this"), so a 1900 city's first power is the oil-fired plant. Natural gas (PW7) waits
for the world file's re-bake. New harness PowerPlantsCheck.

### 0.9.193 — PW1-W, water priced from its cost — 2026-11-23, ready, see docs/queue/PW1-W-notes.md
The sea's water is priced as PW1 prices power, at its margin: while the city needs it, a unit costs its tariff and the
desalination works' power over the water the sea delivers, at the struck commerce price with PW5's wires. A plant under half
used spreads its power over the water served instead, recovered once and over no more than half its output, so a sliver of
the sea has a bounded price. While the land's water (the wells and the fresh works) serves, the price is the tariff, which
pays the fresh works' power. The water's books buy all the works' power of the power's at the top of the next month, inside
the treasury, so the utilities' net is unmoved; the Services screen shows it on both books. A Desalination Plant's water
covers its power again and a patented one earns its licence: PublicLicenceCheck's four desalination reds pass. A licence's
power is now the dispatch's energy served with the plant's row moved, not the flat rule (PW1-L), and a recipe's surplus power
is weighed at the works price the strike pays it, not its class's (PW1-G). WaterPowerCheck holds the price, the bills and the
save on both sides of each edge. No format bump.

### 0.9.192 — PW5, substations — 2026-11-23, ready, see docs/queue/PW5-notes.md
Substations carry 100 MW of the peak each, ordered by the automatic builder through the
same funding, ground and construction rules as roads. Beyond the free founding 10 MW,
a city short of wires browns out in the power dispatch's existing shortfall figures.
The wires' bill now reads their capital over forty years at four percent real, repairs
and filled posts, paid through the existing city books once; industry retains its
transmission-only share. Closing costs are saved with the dispatch, so reloading keeps
the next bill exact. Currency reforms scale every wires component once. Older saves
are refused with both files and the running city intact under the raised format floor.
PW5-F1: a 45 MW town pays 11.38 cents/kWh against 5.94; each district also needs
110 repair points/month. Before HC1, seed 0's first stands at m576: builders 6,176,
standing repairs 420 (110 for the district), leaving 5,756 points for sites.

### 0.9.191 — AP2, slot 9's slow months at 17 million people — 2026-11-22, ready, see docs/queue/AP2-notes.md
On Jerus's slot 9 (17.3 million people, 321,345 buildings, 151 districts) the months the ground moved took 8-15 s. A highway piece's failed link search reruns at every purchase, and its 2-million-plot ring drew the same Earth tiles again, about 90,000 draws for 4,000 tiles, through a 256-tile memory.
The runs' ground keeps every tile a link's search reads (`CityMap.RUN_SEARCH_TILES_KEPT`, 8,192, for the search alone; `CityRuns.Ground.searching()`), and gives back its usual 256 after.
`CityLand.centreStamp()`, asked at every plot the search reads, is kept between the centre's changes. `EarthTerrain.idsNear()`, asked by every bridge survey, is kept a tile. The auction's bidders read what each sector owes from one pass over the bank's book (`BusinessDebtManager.getPrincipalsByKey()`).
Every figure is the same to the bit. GatewayCheck, LandCheck, LandmassCheck and HoldersCheck each gain a section proving their kept read equals the read afresh and moves with what it reads, and the playtest's trace is the same byte for byte over 2,405 months.
On slot 9 the month went from a mean of 5.9 s, a median of 3.1 s and a worst of 12.9 s to 2.5 s, 2.4 s and 4.8 s, with every month's population and the whole log the same. The paused Build Overview's model went from about 590 ms to 540 ms.
A waiting link's search (about 1.5 s a land month), the re-measure when an island is linked, and the Overview's auction quotes are left for Jerus.

### 0.9.190 — HC1, credit cards — 2026-11-22, ready, see docs/queue/HC1-notes.md
Households carry card balances within each cell: thin buffers meet unexpected
bills, a 3% minimum is a fixed bill, and holders can fall behind, recover or
charge off without discharging their neighbours. Borrower status ends at
estates; discharged families leave debt-free from their source cells. The
neutral card APR is 21.35%, capped at 35%; the bank books payments and losses.
Household money shows debt holders, medians, means, payment burdens, arrears
and yearly surveys by tier and stage, per household or adult. Every new flow
has one money and national-accounts path. Save format 62 refuses older saves
without conversion; refusal of formats 60/61 and exact next-month continuation are checked.
The 80-run ensemble of f78dfd076 passes its money-audit and findings checks.

### 0.9.189 — RES2, aggregate housing inventory — 2026-11-22, ready, see docs/queue/RES2-notes.md
Separates completed residential structures from their immutable dwelling mixes,
aggregate titles, occupancy and listing subsets. The three current templates
remain compatible; the founding places are a named non-saleable endowment.
Supplies pure stock/pipeline reads, retained-occupant matching, quantity transfers,
one completion mix, saved/rebuilt cohorts and fixed asset/collateral allocation.
Preserves next-month construction work and RN2 debt allocation across reloads;
refuses genuine older saves without conversion. Caused housing/save checks pass or retain named main-only reds;
all eight default trace CSVs are observed byte-identical to current main.

### 0.9.188 — RS1, the city can sell the bank it rescued — 2026-11-22, ready, see docs/queue/RS1-notes.md
The city's hand offers its shares before world and household investors choose
their purchases, so they can buy a rescued bank and pay the fund for real
ownership. The fund's rule pauses its buying of a company the hand is selling.
A crossed book quotes the last trade, or fair value before its first, and
explains the crossing instead of showing a misleading midpoint. Rounding
residue at the desk's caps or the bank's buyback capital target cannot fund a
dust trade that replaces a real last price. Regression fixtures cover all four
findings and both sorts of buyer; no new saved state is needed.

### 0.9.187 — HS3, the household money page by stage — 2026-11-22, ready, see docs/queue/HS3-notes.md
Household money separates young and established households and opens each
stage's own books, with the retired still named by former tier and owner
families on their own line. The month's estate cash, debt settlements and
taxes on realised gains and dividends read the model's own figures. Kept
redraws update the page in place and retain its scroll; no simulation or save
change.

### FS9 (untagged) — the bank's harnesses cause what they read — 2026-11-22, ready, see docs/queue/FS9-notes.md
The bank and its borrowers' twelve harnesses (Bank, YoungBank, Mortgage, CreditCrunch, SupplierCredit, Credit, CapitalFlow, CarryTrade, Invest, DistressBleed, BankFailure, OrderDoor) cause their premises, not what a played city happens to hold.
DistressBleedCheck sets the loss and operating streaks, the desk's loan and the till, and reads planDistressRetirement at DISTRESS - 1 and DISTRESS: no LIFT_AT.
YoungBankCheck lends a lone Lime Kiln twice the young bank's equity on four twins and writes off a loss under the cushion, between cushion and equity, and past equity: resolution only past it.
MortgageCheck issues its mortgages by hand and causes the lean month; CreditCrunchCheck holds the bank where leverage binds (holdInBand), stands its landlords' ground each crunch month, and strikes the desk's rule before its caused order.
OrderDoorCheck plays seed 12 to m200 and sets HN1-A's edge by hand: the yard short of a block, the market's materials 3.5% over the planner's price.
BankCheck's nine played sections set the loan, the carry, the savers' book, the desk's trades, the allowance, the slices, the distress sale and the tab's events by hand.
CapitalFlowCheck causes its carry and its twin's profit; with BankCheck it leaves Observation.HARNESSES. BankFailureCheck and InvestCheck keep their played runs as identities, their counts printed.
The 21 FS9 known reds retire, none a fault (three of them HT1's). The batch is harness-only: the model, the screens and the trace do not move.

### 0.9.186 — R6e, GM crop history — 2026-11-22, ready, see docs/queue/R6e-notes.md
GM crops enter farm history in 1996. Before E21 is known, output is the unchanged
modern 500/69 divided by 1.22: an approximate crop-mix estimate with source limits
and CC BY 4.0 credit disclosed. PE20/E10/E21 add fixed-anchor differences; livestock,
land, jobs and inputs stay unchanged. Patentability uses the native estimate.
Captured fees now follow each farm's actual credited output, so an idle farm
cannot pay for another farm's coproducts; this also mends main's combine/milking fees.
SAVE_FORMAT and its floor rise to 60: format-59 pre-E21 choices load wrong crop
figures immediately, so older saves are refused without conversion. Other rows
retain their figures and explicit conditions below; E24 waits for PW3, E27 for E18.

### 0.9.185 — RR1, the map's roads and rails — 2026-11-22, ready, see docs/queue/RR1-notes.md
Jerus's city drawn as he saw it (slot 10's copy, months 1,204 to 1,208). A works siding drawn square from the first draw after
a month keeps its arcs (`CityMap.planSidingsRoutable()`, RailDrawCheck 31). A highway S-bend's straights stop where the next
bend's arc begins (`TileRaster.highwayLegs()`, JunctionCheck 24). ★ A main line that reaches no edge is taken back to the trains'
way (`CityRuns.cutDeadSpine()`, MainLineCheck). HWW1: where the highways' gate arm ends at the city's own water, the trucks come
in at its end (`CityMap.highwayPortal()`; his city 0 world truck routes to 7, TruckRouteCheck 11). STY1: a station at the mixed
train's tier is weighed beside the quarter line too (MainLineCheck 17 (c)). ★ A highway's end with a street beneath narrows to
that street, carried past a link's bend, and an arm waiting at the city's own water has a street laid beneath its ramp
(`TileRaster.highwayEnds()`, `DistrictPlan.rampJoins()`, JunctionCheck 25, 26). FA1's frontage avenues end at their last
crossing, no stair step past it (`DistrictPlan.frontageEnds()`, PlanCheck 20). Bergen's 48-plot station through the hub is
queued (RH1). Map only: nothing in the model reads it, and the default trace is unchanged.

### 0.9.184 — HT1, household basis and investment taxes — 2026-11-22, ready, see docs/queue/HT1-notes.md
Household stock purchases and founders carry average acquisition cost with the people; sales release it and carry unused losses. Real sale and integrated dividend taxes transfer cash to two named treasury revenues, with an adjustable inclusion dial. Cash-first secured deferral, estate step-up, survivor rollover and passive unclaimed-property custody preserve the actual stocks and payments. The incompatible save format carries basis, claims, policy and struck flows. Genuine bond extinction closes every household position without inventing cash. Independent whole and scoped reviews have cleared the money/save changes; integrated .183 custody, monetary, save and scaling checks pass. The final model ensemble passes every money audit; its exact seed14 land-funding finding passes by name with FB11H queued. The versioned ALL dry completes all234 selected harnesses and its retained-run record gate passes, with remaining assertions traced and named with queued owners. L7 retains its separate Pending account-design disposition.

### 0.9.183 — OG1, a planner orders to the gap — 2026-11-22, ready, see docs/queue/OG1-notes.md
Past a nine-month backlog the builders no longer order one depot a month. They order the gap between their
sites' month and the work a typical month sends them, plus the queue past the knee over two years, never more
than 1.8 times that month. The typical month is a saved median of a year, their own depots left out. Each
batch takes at most the premium's share of a month of the sites. Food Processing orders as many plants as the
city already eats. On the 2,424-month playtest the months past the knee fell from 685 to 438 (470 to 224 with
over 100,000 people), and the city reached 629,000 people to main's 531,000. A first cut sized to the queue
ran to 7,771 depots to main's 299 and was dropped. His own city (slot 10) plays as main and gains nothing
from this batch: its builders' order is refused at the staffing gate (0.57 of a depot's posts staffable
against 0.80, with 0.0% out of work) before OG1 sizes it. GapOrderCheck holds it.

### 0.9.182 — FB16, OE1's four follow-ups — 2026-11-22, ready, see docs/queue/FB16-notes.md
OE1's four follow-ups, one commit each, every line causing its condition. AS1: AuctionCheck §11 sells a bill at
its 1,200-month run's end and counts exactly that one sale more than the run booked. CI1: Motoring strikes the
households' car imports as the spend's import share, so paid and imported are one number; a CarCheck section walks
the import price a bit at a time until the two roundings part. PT2: PassThroughCheck §3 stands grocery stores and
stocks the shelf at the DEAR pin before the step, so the shops hand over the households' need in all 12 months. RN2:
RealEstate saves the count its closed homes' share moves against, put back after the load's rebuild, so a reload's
first month moves the share as the live city does (ReloadCheck 3k, HousingCheck); an old save loads as before, no
format bump. The playtest trace is unchanged; four known reds leave.

### SD1 — Correct scrapping wording — 2026-11-22, ready, see docs/queue/SD1-notes.md
Physically retired buildings now say Scrapped, with the same quantities,
plot-return and recovered-material details. Genuine compulsory purchases
still say Sold. Build cards keep their existing classification and compact
wording. This untagged wording correction changes no economic decisions or flows.

### RES1 — Real Estate study and HO1 implementation contract — 2026-11-22, ready, see docs/queue/RES1-notes.md
Finalized the aggregate housing design and HO1 contract after Jerus's review:
fourteen initial building forms and 32 dwelling classes, complete numerical
cost/rent/parking/fee tables, measured compute and executable underwriting/cash
fixtures. Recorded tenant retention, persistent common-cost pools, real funded
sales and the immediate financial-demolition guard; supplied RES2-RES5 and
HO1/REU1 briefs. The study-review hold is closed; actual model calibration and
code dependencies remain the named implementation gates. Documentation only.

### 0.9.181 — PW6, the recorded power month — 2026-11-21, ready, see docs/queue/PW6-notes.md
Services › Utilities shows the recorded month's six supply stacks, each plant's run,
fuel and clearing receipts, clearing prices and bill parts, firm capacity against
peak load, curtailed and unserved energy, with the dispatch and billing periods named.
Power observations and history survive saves; the completed closing dispatch is retained
for the following tariff instead of being rebuilt from ending fleet, draw or fuel prices.

### 0.9.180 — PW1, power by the merit order at the market's price — 2026-11-21, ready, see docs/queue/PW1-notes.md
Power clears by the merit order at the market's price (Jerus: "Market price"): three load blocks, each a windy and calm half, with the works' surplus first, then wind, hydro and fuelled plants.
Short half-blocks clear at the cap. Coal plants burn thermal coal bought from the market. Commerce pays energy and both wires; Heavy Industry and Mining pay energy and transmission.
A saved monthly book holds the ratio, prices and fuel; the works receive their half-block prices, and licences and recipes price power at their building's class. Pre-PW1 saves seed the ratio from their loaded dispatch.
Advice plans for the calm peak, counting a Wind Farm's firm third, and the playtest player follows it. Founded cities count the free grid immediately. Services shows prices and dispatch; Trade shows plant fuel and upkeep.
The final gate-box ensemble on the .179 merge passes all 10 M1/F1 hard criteria, 25/26 overall, with no changed verdicts against .179 (`docs/ensemble/PW1.md`). AUTO2 T2 now passes; PW1d's .174 miss stays archived.
New checks: PowerDispatchCheck, PowerPriceCheck and BuildAdviceCheck 14-15. Existing power fixtures, class-price licence/recipe checks and the pre-PW1 load check follow the market book.
OilCheck establishes real fuel demand before its observed year (recovery check: first fuel month 16, limit 36); its original assertions stay hard. Named reds are traced to PW1-W, HL2 and FS9.
PW5, PW8, the planner gaps, water tariff and remaining licence/recipe valuations stay pending.

### 0.9.179 — MC2, BF1's band share under the leverage target — 2026-11-20, ready, see docs/queue/MC2-notes.md
A bank in its band, between its minimum and its target, lends growth again. BF1 bounded new
buildings' loans and, while the leverage ratio binds, new mortgages by the bank's room to its
target, which is none anywhere under it: a bank a loss put in its band lent no growth at all.
Under the target the room is now the growth limit's share (Bank.lendingGrowthLimit(): 1% a month
halfway, rising toward the target) of each borrower's debt and, as one allowance, of the bank's
book, on the equity the month's known defaults leave, and never past the room to its minimum.
At or over the target it is BF1's room to the target, as before, and none while the month's
default takes the bank under it before its book settles; the carry trade still gets nothing under
it. BankFailureCheck section 9 causes both sides, the cap and the default with hand-built banks,
and 14 of its 17 assertions fail on the old rule. In MC1's played crunch the landlords took 6
mortgages, where none were written before.

### 0.9.178 — TN1, the trains run again — 2026-11-21, ready, see docs/queue/TN1-notes.md
Jerus: "trains no longer show up... sometimes only briefly for a few years and then disappear forever". The tonnes were railed; the
trains had no way in. As a fjord city grows, every railway arm comes to wait at its own water, or the land past its edge is water
within 64 plots toward the gateway and straight on, the only two ways a line to the world was tried: no line, no route, every train
unfit. And a station laid early at its 8-plot footprint is kept at that box for good, and since FX5 holds no train. Now a railway arm
at the edge also tries its heading turned a 45-degree corner; with no line the trains come out of a portal at the main line's end;
and a station laid short is laid again longer each January where the ground allows, beside the quarter line for one that holds no
train. Jerus's city (month 1,204: 29 trains, none run) runs 4 a month from the next January; the Bergen playtest 5 to 7 from its first
station at month 840, where main ran none. MainLineCheck 17 and GatewayCheck 22 cause each and fail on main. Map only:
the default playtest's eight trace files are byte-identical to main's.

### GB5 (untagged) — the gate box runs the harnesses that need a display — 2026-11-21, ready, see docs/queue/GB5-notes.md
The gate box has no screen, so since GB1 every gate skipped the nine harnesses that start the JavaFX toolkit, KeptCheck and KeptTimingCheck among them.
Its gates and nights now draw them on JavaFX's Monocle, headless and in software (pom.xml, test scope), which tools/gate-box.sh names to every JVM they
start; Linux lays text out through Pango (libpangoft2-1.0-0, which Jerus installed), and a box without it says so in one line.
Every display harness starts the toolkit through ui.FollowBench.startJavaFx. With no display named it skips as it did, on the PC and in the cloud;
with one named (-Dcbs.display) a toolkit that cannot start is a FAIL and exit 1, never a skip. The summary's display line lists those a run started
(AllChecks.DISPLAY), and TimingCheck 10 guards the one start, the list and the skip. On the box KeptCheck prints the PC's 4,034 lines but its heap
line, and KeptTimingCheck meets all 29 budgets, the worst at 0.42 of its own. The PC's runs are as they were.

### OB1 — live provider budget and orchestration reserve — 2026-11-21, ready, see docs/queue/OB1-notes.md
The orchestrator reads live usage and warnings every turn and before dispatch, reserves its cost through reset plus running and pending commitments,
and targets projected subscription use of 98-99% at reset without intentionally exhausting a plan. Stale readings forbid uncertain-provider launches;
current MemWatch advice routes within the ceiling, with explicit Codex workers while Claude is exhausted and reassessment after reset. Dispatches
record readings and reserve forecasts, and controller handoff precedes exhaustion. This is operational policy, not a hard MemWatch launcher guard.

### 0.9.177 — FB15, HN1's three leftovers — 2026-11-21, ready, see docs/queue/FB15-notes.md
A landlord's order is sized at the door's own price (HN1-A): `Game.doorPriceOf()`, the quote and the land as
`buildFor()` charges them, prices its equity raise, the lender's test and the build card, so a down payment raised
to the plan's figure no longer fails at the door (HousingDoorCheck's seed 12 window: nine such cuts on main, none
now). A project's order the lender refuses for the bank's capital or a ban is asked again of half (HN1-B): the till
builds what it buys, the line says why it was trimmed, and the capital marks are taken back (seed 12 to m900: 18
such month-ends, none on main); past the default point or with the bank shut it holds, as before.
`tools/ensemble/stop.ps1` makes the Git Bash form of the run's folder itself, since Git Bash hands it C:/..., then
looks once more and names what outlived the stop, exit 1; with no folder or label it stops nothing, exit 2 (HN1-C,
its selftest). The new OrderDoorCheck causes HN1-A and HN1-B, eight lines red on main. HousingDoorCheck names the
landlords' homes by the door's price too (68 orders with the segment short, none cut for the down payment), and
CreditCrunchCheck 4 causes an order the owners' issue falls short of. The played cities of MortgageCheck 12 and
CreditCrunchCheck 2 moved, their fixtures known reds under FS9. ForeignDebtCheck 7 asserts a reloaded city's first
month against its twin's, not 5% of the principal, which a month's own move crossed in the moved city.

### 0.9.176 — RB3, the fund's over-limit sale and the fixed point — 2026-11-20, ready, see docs/queue/RB3-notes.md
FS13 found FundCheck 9e's town holding 11.17% of Construction against the fixed point of 10.92%. The book had last traded under fair value,
the leavers asked 230 to 400 shares a month at the desk's bid, a buyback buying 200 took theirs first, and the fund's over-limit ask at fair
value rested 34 months running. That ask is now the market's (Exchange.limitAsk()): the last trade held between the desk's bid and fair value,
so fair value while the book trades at or over it or on a trade older than the fund's stale mark, and it is posted before the leavers, so
a buyback meets it first at its price. The fixed
point does not bend, since an unsold tenth has no rest. ExchangeCheck 7c causes the month (20 owners leaving with 2,000 shares, the fund at the
fixed point, the last trade under fair value), and each of its lines but the other sides fails on main's rule. FundCheck 9e drops FS13's
world bid and holds 10.28% on the town's own sale (10.31% and 10.30% on 60 and 84 months of founding, where main reached 11.17% and 11.14%).
The default playtest never puts the fund over its cap, and its eight trace files are byte-identical to main's, at the base and merged.

### 0.9.175 — AP1, the auto-builder's month at 400,000 people — 2026-11-21, ready, see docs/queue/AP1-notes.md
On Jerus's slot 10 (421,561 people, 57 stacks on site) the auto-builder's search asked the power ahead (`WorksValue.pendingPowerLoad`) about 1,100 times a month, and each call rebuilt the site's whole completion schedule, with the builders' staffing for every stack and every template's new-unit draw.
`WorksValue.hold()` holds the schedule and the draws in a scope, for one city on its own thread, opened by `AutoBuilder.pass` around its loop and by the Build screen's Overview around its draw.
What is held is keyed on `BuildingManager.siteStamp()` with the month and the output on site, read at every call, so an order, a cancel, a rush or a priority is read afresh at the next call. Closed, every call computes as before.
The same order and products are kept, so every figure is the same to the bit. NewUnitCheck 13 proves it at every horizon and for `relief`'s avoided loss, and proves that an order, a rush and a priority inside a scope are read, one schedule is built a scope (a count), and nothing is held once it is closed.
On slot 10 over 24 months the month went from a mean of 43.6 s and a median of 40.1 s to 4.5 s and 4.3 s, on a busy laptop, and the schedules built from 38,262 to 24. The cash, people and spending at the end are equal to the bit.
The default trace does not move: all eight playtest CSVs are byte-identical to main's over 2,405 months. The run took 660 s, against 1,116 s.

### FS4 (untagged) — KeptCheck I causes what its pages read — 2026-11-20, ready, see docs/queue/FS4-notes.md
KeptCheck's sections below 55 (the city, the chrome, People, History and the KP2-KP4 pages) cause what they read on its scratch city, not what Danzik's months happen to hold.
Each page's kept rule is the identity, its share taken against what each redraw draws again, at HANDED_BACK: a page that grows or shrinks loses nothing it did not draw.
KRT1 traced held still: a difference only of place or size is drawn again twice with the model and the clock held; repeated it fails as a kept fault, gone it is a reading (none arose).
The hovers of 35, 46 and 54 are checks, and 35 records a decision so History has its row; 11's panels show a building's opening and a notice, caused.
44's covered run is found by halves inside the decade; 51's swing is sized again each month, and a business page waits on its own figure.
KT1: the timed sections (5, 10, 13, 20, 24, 28, 32, 39, 43, 52, 68, 81, 90) move whole to KeptTimingCheck, in Timing.HARNESSES, budgets and labels as they were, each page drawn first as KeptCheck drew it.
KeptCheck is correctness alone. The eight FS4 known reds retire, none a kept fault; 89's premise, moved with the city, is FS5's, whose range it is.
The batch is harness-only: the model, the screens and the trace do not move.

### 0.9.174 — OE1, a first plant weighed at the rate it will run at — 2026-11-20, ready, see docs/queue/OE1-notes.md
An order for a sector with nothing running weighed its first plant at the empty sector's rate, its staffing at 1:
BankCheck 19's Lime Kiln at 0.97, which ran at 0.52-0.61, and AUTO2's Fabrication Shop at 0.81 (0.51-0.81).
`Sector.plannedRate()` now weighs it at the rate the month will give it (`firstPlantRate()`): the city's fill over its
own posts, the roads for its own traffic, its freight at Haulage's opening share. A running sector weighs its own rate,
as before; every reader of the estimate takes it, and YoungBankCheck section 3 fails on the old one. The young town's
spell under the bank's minimum, begun by a lone plant's write-off, is gone. A staffing hold weighs a first plant
staffed (`Sector.staffed()`), so it still asks for the wage that would staff it. The household match no longer books
its own rounding as households doubled up (`FamilyModel.packingRounding()`; HousingCheck), which had let one of
DenominationCheck's twins' landlords sell and not the other's. BuildAdvice's field earnings stay on the mines' own
rate (OE1-A). A car drawn is a car paid for: the take reads each household's want at the price the draw was
sized at (`HouseholdBalance.takeCars()`), where a household on the whole-car edge had had a car drawn, booked to
its seller and never placed (the ensemble's F1, AUTO2 seed 6 m655; CarCheck).

### FS14 (untagged) — the Exchange and the bond desk cause their conditions — 2026-11-20, ready, see docs/queue/FS14-notes.md
The sweep of the Exchange and the bond desk (FS1 study 6.13): FloatLink, Desk, Call, Holders, Bond, Equity, Exchange and ShortSelling (each
...Check) now cause the premises they used to read off a played city. The households' savings, the bank's room, the tills, the dials and the
due dates are set by hand between months; the waits go (FloatLink's 60 months for room, Call's 24 for the central bank, Desk's loop of rate
rises, Bond's year of steps). SX2: ShortSelling 7's city sells the world shares and buys half back in month 61, caused as section 9 causes it,
and the 2,000 months' audit, register and shorts-off identities stay played. Holders, Bond, Desk, FloatLink and Call drop 29 Observations and
leave Observation.HARNESSES; Equity 9 and Exchange 10 count every holder and print their found counts. All twelve FS14 known-reds rows go
green. Harness-only: the model and the trace do not move.

### 0.9.173 — NG1, imported inputs the ground does not give are not bought — 2026-11-20, ready, see docs/queue/NG1-notes.md
HL1's ensemble found a month (AUTO2 seed 12, m902) in which the works imported 2.6 times a month's inputs as their exports went. That month was GDP1's January stale price, closed in 0.9.97, and the seed no longer reaches it.
The class still live was the ground: a works the ground limits ordered its inputs for its whole plant. An Iron Mine on a worked-out field bid a month's diesel after the dig had given it no ore. A surface coal mine's diesel,
a leach plant's acid and a gold mill's acid and diesel went the same way, because an empty lift reads an order share of 1. What nothing made was imported and became nothing, and GDP fell by its value. Each building's
inputs are now ordered for the share of its run its ground gives (Sector.groundShare). The share is exactly 1 wherever the ground holds the month, so the default playtest's eight trace files are byte-identical to main's.
The inputs are not bought rather than held as stock: acid is a flow good nothing holds, and diesel kept by a worked-out mine would never be burned. Kept: a falling gold grade still mills its whole ore, the fleet's diesel and
the consumables are standing bills, and inputs held over the month's end are counted in GDP's inventory term. GroundInputCheck proves the mends and what is kept.

### FS17 (untagged) — the saves, the history and the previews cause their conditions — 2026-11-20, ready, see docs/queue/FS17-notes.md
The sweep of the saves, the history and the previews (FS1 study 6.16): SaveFile, ReadPath, Reload, History, Gdp, NewGame, PolicyPreview,
MoneyDates, Calendar and BasketYear (each ...Check) now cause the premises they used to read off a played city; SkipReport's one section is an
identity and stays. The waits go (SaveFile's two of 240 months, its 120 for a moved rate, ReadPath's 60): the savers' rate, the poorest cell
without means, the world's bid for the fund's shares, the pinned rate, the depots past the builders' month are set by the model's own calls.
PolicyPreview gives the bank its profit, lays workers off past the vacancies and reads the floor on a hand-made ladder; its 19 Observations and
SaveFile's 8 go, and both leave Observation.HARNESSES. BasketYear hands its car towns a car's price over their cushion. The 15 saved-equals-loaded
identities stay played. All four FS17 known-reds rows go green. Harness-only: the model and the trace do not move.

### FS10 (untagged) — the currency, the gold and the central bank cause their conditions — 2026-11-20, ready, see docs/queue/FS10-notes.md
The sweep for the currency, the gold and the central bank (the FS1 study): ten harnesses now cause the premises they had read off played cities.
GoldStandardCheck 9 asserts the dial at the cover the month's top holds still (HP1 item 1), and 7 holds its town's cover by gold bought by name.
ExchangeRateCheck 8b's dated peg is held solvent by dollars bought by name, its shadow gap set at the eve of August 1914; 6 and 8 read the market's dials on a bare float.
PassThroughCheck's shelf is traced to its floor, and a dear goods' D$ makes its input cost bind; the base gap is struck, not inherited.
CentralBankCheck's towns are stood whole so their cells shop, 7 restores a year of prices, and 21's rule is shown half by half on bare objects.
CurrencyRegimeCheck's six Observations go: pegs struck at their gaps, hot money and doubt placed, a year of prices restored; the seed searches are removed.
ForeignCheck reads its trade in the months its cause stands; CurrencyCheck 4 and InterventionCheck 5 cause the defence's sale; InterestAbroadCheck 9 sets the hot stock.
MonetaryCheck (MQ1) holds the D$ so a month's delay cannot move its rows, read over three calendar years with its premises hard; four harnesses leave Observation.HARNESSES.
The twenty FS10 known reds are retired, none a model fault. The batch is harness-only: the model and the trace do not move.

### 0.9.172 — GY1, the graph's GDP by the year, and debt to GDP — 2026-11-20, ready, see docs/queue/GY1-notes.md
The graph's "GDP" line is now a rolling year of output ("GDP (yr)", nominal, the twelve months summed the way real GDP's
year is, drawn from the end of the first year), so it reads on the same axis as the public debt; the month it used to
draw is still there as "GDP (month)" under the real and per-capita lines. A new line, "Debt to GDP", is the public debt
over that year of output as a per cent (205% is a debt of two years of output), the measure the debt limit reads,
blank where there is no year of output behind the month. A pin, a preset or the header GDP tile's door that named GDP now
draws the year. Both figures come from `YearBook` (`gdpYear`, `debtToGdp`) and are derived from the history already kept:
no saved field, no save format change. `YearBookCheck`'s new section builds the history by hand and asserts the
twelve-month sum, the first-year rule, and the ratio at chosen months with a year of nothing giving no figure; each
fails with the getter swapped for the month. The default playtest's trace is main's, byte for byte (eight files, 2,405 months).

### FS13 (untagged) — the fund, the treasury and the trading city cause their conditions — 2026-11-20, ready, see docs/queue/FS13-notes.md
The sweep for the fund, the treasury and the trading city (the FS1 study, 6.12, with PK1's FundCheck half): seven harnesses now cause the premises they had read off played cities.
TreasuryCheck's rollovers set the year's surplus by the tax and take the notes' due months from the pieces issued. The window is set by the share of exports on both sides of WINDOW_SHUT_SERVICE_SHARE, with no press to month 60.
ForeignDebtCheck, RestructureCheck and BuybackCheck set the exports, the dial over the world and the auction's holders (the savers' rate, the bank's room, the sale's size). Their guard and borrowing loops are gone.
CurveCheck sets the inflation and the expectation through their save arrays, and its one-ulp line states MoneyAudit.tolerance (row 114 retired).
FundCheck and FundLedgerCheck build their bank at the founding and play a named 72 months, and are green at 60 and 84 too. The desk's room, the holders and the split unit are caused. Row 82 is retired: the town's sellers used up the desk's bid before the fund's ask.
CurveCheck and FundCheck leave Observation.HARNESSES. Queued: RB3, the fund's limit ask at fair resting when a company trades under fair. The batch is harness-only: the model and the trace do not move.

### FS16 (untagged) — schools, work and the households' books cause their conditions — 2026-11-20, ready, see docs/queue/FS16-notes.md
The nine schools, work and household-books harnesses cause what they used to find by playing (the flaky-suite study's FS16
rows), harness-only: no model class moves. EducationCheck's fourteen played sections set the licensed heads, posts and
students directly and seed the courses (seeded, finishing); LabourCheck's staffing, rent, arrivals and doctor sections run
on hand-fed people and markets priced by the labour market's own months, and LabourCheck leaves Observation. The ties
and the staffing draw are seated by hand in a month, not waited 328 months for; the flatshares, the real deposit rate and
the commute are struck on set books, rates and cars; the EI city is handed its adults, the college town its students;
the 1900 arrivals are drawn by hand; the owners' listing is read at the month the founding causes it. LabourCheck's
known red ("...and not the whole mix") goes green: a departures-dominated month, not a model fault. The nine run in 96 s
where they took 267.

### 0.9.171 — MC1, a crunch no longer leaves households without a home — 2026-11-20, ready, see docs/queue/MC1-notes.md
While the bank's leverage ratio binds and it stands in its band, the mortgage desk has no capital room for a landlord's block, so it refuses the mortgage. The landlord's owners had been asked only for the down payment, which buys nothing once the loan is refused: on CU2's SHOCK seed 13, Real Estate built one block in 70 months while up to 174 households had no home. Now, while the desk would refuse the order's mortgage for the bank's capital and for nothing else (`BusinessDebtManager.mortgageShortOfCapital`, the door asked first on its own loan, recording nothing; never for a landlord banned or past its default point), `Game.consider()` asks the owners for all the till lacks on the order (`ownersAskOnMortgage`). The shares are sold households first and the world for the rest, as before. HN1's halving then finds an order the till covers outright. The bank's books and rules are untouched. `CreditCrunchCheck` plays the ensemble's seed 13, cuts the landlords' homes at m150 to the doubling valve's last 12 households, and holds the bank halfway up its leverage band for 120 months through its restore setters. With the mend the owners put in 13,431, homes go 497 to 1,522 and nobody is left with no home. Without it homes stand at 497 for a hundred months and 5.45 households are left with no home (m252). BF1's room to the leverage target, which leaves the band no insured share at all, is queued as MC2.

### RN1-H-M (untagged) — the old-works watch counts the works sent on — 2026-11-20, ready, see docs/queue/RN1-H-M-notes.md
Untagged: a harness and one map accessor, no model file. LongPlaytest's oldest-works watch named district (0,0)'s Industrial Bakery at m2400 on 2026-11-19's gates (RN1-H's city): the one box standing at m601 gone. No box had moved. The district's first bakery (m43) found no estate cell and its plan sent it on at its arrival; the second (m365) was the box drawn at m601; when the count fell 4 to 1 at m906-908, CL3's newest-first rule took m745, m744 and m365 and left m43, still sent on. The watch took the oldest of the district's own count to be drawn boxes. Now, of those oldest, the ones its plan had sent on are not its to stand (`CityMap.carriedOnLog`, read by the watch alone); the run and spill exclusions, the seed and the hard finding are as they were. MapCheck 26 causes the event on a one-district city: the law as it stood flags it, the law as it stands does not, and a drawn old box moved while the count holds is flagged by both. Main's playtest has not named the line since OP1's gate; the RN1-H-M known-reds row goes with this merge. The default playtest's trace is unmoved. And LongPlaytest.cleanUp, which harnesses call to delete their scratch cities, no longer throws when a file is renamed under its walk (the gate's EarthFoundingCheck: an autosave's .tmp, renamed by its writer); it walks again, up to 3 times.

### 0.9.170 — CPB2, no feed bought for undemanded output that cannot cover it — 2026-11-20, ready, see docs/queue/CPB2-notes.md
After CPB1's buffer gate, three paths still let a works buy imported feed for output that no one at home wanted and that the world paid less for than it cost. Sector now closes all three.
The export spare: a refused buffer became spare, and the spare was priced on the joint bill split by sales value. Beside a rod mill, an Electrolytic Refinery therefore ordered anode
for 1,684 t of cathode that shipped at 9, against 11.06 of anode a unit. While the month's feed is ordered, the spare must now cover its recipe too; feed already in hand still ships at
the marginal cost. No world outlet: vans, trucks, rolling stock and luxuries have no export price, and a NaN price never refused the feed. A buffer the world will not buy is now worth
nothing, so an undemanded van plant plans none where it planned 150 and bid 2,040 units of feed. Committed recovered copper: the order share is solved over each building's committed
floor, so no anode is bought for cathode the scrap already covers. In the default playtest the spare call changes in months 3-25 and the trucks' buffer from month 1,139.
Kept: demand, captive use, profitable runs, co-products, committed feed and sales from the shed. UndemandedFeedCheck proves both the mends and what is kept.

### FS7 (untagged) — freight, ports and the island ground cause their conditions — 2026-11-20, ready, see docs/queue/FS7-notes.md
The fifteen freight, port and island harnesses cause what they used to find by playing (the flaky-suite study's FS7 rows),
harness-only: no model class moves. A terminal, a bridge or a demolition is waited for in the builders' own work, twice the
points owed on site when the wait began (LandmassCheck.Wait), not 400, 600, 800 or 1,200 months measured once; the home fill
is read in the instant it is ordered (FF1's red, LandmassCheck 12 and IslandRail 8); Slope 9 buys its steep ground; the
railway's spurs are sized from the bulk the city offers, the sized railway's bill read off its quote's own step, the ports'
month handed to Ports, the trucks' legs to Haulage, the vans' and cars' buyers given their money. HomeRailCheck leaves
Observation (its run's railway counted, its identity asserted every month). Every FS7 known red goes green, CarCheck's five
from HS2's households among them.

### 0.9.169 — BI2, the Bank page's equity-movement alert relative to the movement — 2026-11-20, ready, see docs/queue/BI2-notes.md
The Bank page's third absolute $5 (BI1 took it off the two cards): "Something moved its equity without telling it", the waterfall's red "Not accounted for" step and the Statement page's line and alert tested the month's equity-movement residual against `.005`, so float dust lit them on a city of 1e13 and more (a double's step is .002 to .008 there, and the residual is a signed sum of seventeen figures), and the same $5 let a small bank's miss of a few dollars by. The verdict is now the model's, `Bank.EquityMovement.addsUp()`: `MoneyAudit.tolerance` of the movement's `scale()` (a cent, or a part in a trillion of the figures' size, never under 64 steps of a double there), BI1's rule with its finite guard, so a residual that is infinite or not a number shows. The screen reads it at its three sites and recomputes nothing; the figures it prints are unchanged. BankCheck causes it at both sizes with hand-built movements (a small one out by twice its bound shows; 4.5e13 with float dust only does not; the same truly out, and out by $1 billion, shows; an infinite and a missing residual show) and holds the played bank's 72 months to never showing it. The default playtest's trace is byte for byte main's, so no ensemble. A cent now bounds a small bank (about $0.26).

### FS15 (untagged) — the works and the services' town cause their conditions — 2026-11-20, ready, see docs/queue/FS15-notes.md
The sweep for the works and the services' town (the FS1 study, 6.14): five harnesses now cause the premises they had read off played towns.
ChildcareCheck's sections 2 and 4 stand on a founding built with no months, and its weighing asks the advice itself. The old copy predated HW1's fixed point (row 82).
WorksFinanceCheck's sections stand on foundings: two months struck, then their people, trend and year of GDP set by hand.
EssentialWorksCheck now sets five premises. The highway forecast's traffic is scaled between its two edges, found by bisection; the old calibration moved nothing in a town with modes.
It also sets the streets' share, the spare care (people scaled, workforce held) and the staff-short plant's workforce.
BusinessServicesCheck holds the sector whose two centres it places. AuctionCheck hands the households their spare and stands depots until the builders are not short.
AuctionCheck's Observations are hard fixtures now, and it leaves Observation.HARNESSES. Section 11's 1,200 months stay played.
The nine FS15 known reds are retired, none a model fault. The batch is harness-only: the model and the trace do not move.

### HL1-M — the railway the map draws is the railway the city holds — 2026-11-20, ready, see docs/queue/HL1-M-notes.md
Untagged: the map's runs and a harness, no model file. MapCheck 1's hard assertion called a city with one Rail Depot and no Rail Spur wrong (HL1's 120-month town at m121: 83 railway plots drawn, no model track, `trackSurplus()` 0). The map was right and the law was short a term: `CityRuns.layRail()` lays the main line to the city's edge for any city with a station whatever track the model has (FX5, "there is a railwawy depot but no rails"), so the railway drawn is the model's track less what the runs could not lay plus that line, the station's own. `CityRuns.stationLine(track)` names it (the mirror of `trackSurplus()`, derived, nothing saved) and `MapCheck.Drawn` counts it as the station's, exactly and only where a station stands: the painter draws every plot the runs lay, `rail + trackSurplus == track + stationLine`, and a line past the track needs a yard laid; no tolerance, no observation. MapCheck's new section 25 causes the case (one district owned whole, one Rail Depot: 132 plots, no siding, branch or quay spur; one Rail Spur: the track is the line's first 72 plots; 4 spurs: the surplus 156 and no station's line; the depot gone: the idle yard holds the line, then both go) and finds `Drawn.drawn()` counting a Rail Depot's yard once a tile it spans (3 for one), as the painter's `bpart` and the raster already do not. The default playtest's trace is main's, byte for byte (eight files, 2,405 months).

### 0.9.168 — BI1, the Bank page's integrity cards relative to the book — 2026-11-20, ready, see docs/queue/BI1-notes.md
The Bank page's two red cards, "Its lines do not add up" and "Its two parts do not add up to its equity", and the Balance sheet page's "Not accounted for" line tested the books' residual against an absolute $5, so float dust lit them on a big city: a double's own step is .002 to .008 at 1e13, and KeptCheck's city of 4,820 months holds books of 1e13 and more. The test is the suite's rule for comparing money now, `MoneyAudit.tolerance` (a cent, or a part in a trillion of the figures' size, never under 64 steps of a double there), and it lives in `Bank` behind public getters (`sheetAddsUp`, `yearAgoSheetAddsUp`, `equitySplitAddsUp`) that the screen reads and recomputes nothing. On a small bank the floor is a cent ($0.26) where it was $5, so a few dollars out of a book under $260 billion now shows. `BankCheck`'s new section builds a small bank $6 out (the cards show), a book of 1e13 and more with float dust only (they do not), the same book truly out (they do) and a $1 billion line left off a 5.8e13 sheet (they do: a part in ten million of it would not); with the old absolute test back, eight of its assertions fail. The default playtest's trace is main's, byte for byte (eight files, 2,405 months).

### GB3 — ensembles run on the gate box first, and BW2 — 2026-11-20, ready, see docs/queue/GB3-notes.md
A builder's 80-run ensemble (`tools/ensemble/ensemble.sh <label>`) runs on `gatebox` first, with the laptop as the overflow
(Jerus, 2026-11-20, "Gatebox first"). It hands its runs to `tools/gate-box.sh --ensemble`, GB1's road: the box plays the
branch's pushed commit eight runs at once (BO1-S's 80 in 17.5 min, against 116 on the laptop), and the runs come home to
`target/ensemble/<label>/` to be scored here as before. Gates and the nightly come first: an ensemble waits for them and
holds `~/cbs/box.lock` whole while it plays; when one comes, the runs started finish (277 s at the longest), the rest
give way, and it resumes after. It runs on the laptop and says why when two heavy jobs already run or wait on the box,
when the box is down (`jerus` mailed), or when it names its own data files. Measured first: the box's scores equal the
laptop's in 47 of 50 rows, the other three one ZERO_SLACK seed's minimums, within the ensemble's noise. With it, BW2: a
gate says "published" only when origin's main holds the batch's tip, and never on a dry run (HS2's dry run beside
FB13's ship was told "HS2 shipped"). Scripts and docs only.

### GB4 — the gate box's measurements on record — 2026-11-20, ready, see docs/queue/GB4-notes.md
`docs/gatebox.md` holds what the gate box is and what its first night measured (Jerus, 2026-11-20: "put it on github
so that if other sessions ask its there"). It covers the machine, its 7-hour soak (every test passed, 83.8 °C at
most), one job alone (3% from best core to worst, +30% beside its own core's other thread) and many at once. 16 jobs
at once run about 40% slower each, yet finish about 30% sooner than two rounds of 8. A gate someone waits on runs at
most 8 at once, one per core; a pile of independent runs fills all 16 threads. The contract's gate box bullet points
to it. Docs only.

### 0.9.167 — HS2, two adult stages — 2026-11-20, ready, see docs/queue/HS2-notes.md
The adults are two stages: the young, 18-34, who move up at 1/204 a month, and the established, 35-69, who retire at
1/420 (at 70, as before). The young form seven of the eleven household shapes and carry half the babies, a quarter of
the children and no teens. The books keep the young in 42 working cells beside the established's 66, the pool's group
is (tier, stage), and the young who turn 35 carry their money with them, HL1's identity closing every month. A theft
no household could take home is no longer taken. Saves are format 58 (57 no longer loads). The 80 pass every hard
criterion but end smaller, the final population 0.748 of BO1-S's in AUTO2 and 0.745 in ZERO_SLACK, so both T2 lines
(soft) now FAIL. Why: a young city's adults are mostly young and the young do not retire, so it keeps fewer seniors
(9% of the people against 11%) and more adults want the same jobs (unemployment 9.3% against 6.7% in m720-1440, where
the size is lost). The retired are richer (0.74 of the workers' net worth against 0.56). Twice the cells need twice
the households before each holds half of one and shops: the 1900 village keeps 13% of its households in such cells at
m12 (main 9%), 3% at m60 (2%), and is no smaller (544 people at m120 against 504).

### EDU1 — the poverty trap's gap in EducationCheck — 2026-11-20, ready, no tag (harness), see docs/queue/EDU1-notes.md
EducationCheck's "a poor city at x3 enrols fewer than at x1: the trap is back" was red on main from CU2 (0.9.130), seen only at R6b's pick, the harness being nightly.
Bisected on the kept gate runs and probes: green at SQ1's and DQ1's merges (x1 1,673, x3 1,438), red at CU2's (1,652 / 1,632). The model did not move: at x3 the
willing share still falls from .72 to .35 and the month's intake to about half of x1's. The chained world prices make the fixture city a sixth larger at five years
(23,011 people at x3 against 19,779), so x3's half-rate intake filled the one university that x1 and x0 already filled. Section 15's three cities now build three
universities, as the rest of the harness does, stepped by the month, with a fixture line that none filled at x1 or x3 (at most .72 and .32 of the staffed seats).
The trap line is unchanged: 3,307 at x1, 1,543 at x3, 3,867 at x0. It goes red with one university, where the fixture line names why, and with the fee kept out of
affordability. EducationCheck's known red is retired.

### 0.9.166 — R2e-PE4, the Cement Plant calibrated rotary-first — 2026-11-20, ready, see docs/queue/R2e-PE4-notes.md
The Cement Plant's PE4 (Edison's long kiln, 1902) is defined against its rotary kiln now, as R2e and R1d recommended: a
plant on the rotary kiln without PE4 burns the study's 30% of its cement in coal (7,500 t a month, was 6,160), the long
kiln saves 394 t of it (to E2's exact 7.0/3.3 wet form, 7,106 t) and E2's preheater the rest, to today's 3,350 t. Every
kiln step saves on the one before in either learning order, so a 1900 plant fits its long kiln from June 1902 and pays
PE4's royalty on the saving, where the refit was a loss before and was refused. Today's figures, the Large Cement Plant
and the Lime Kiln do not move; the shaft kilns keep R1c's 1,340 t over the rotary (8,840 t before PE4, was 7,500).
PostwarRecipeCheck's kiln controls follow the new calibration, each red on the old one (15 of 228), and a new section
fits a standing plant's long kiln through the crews' months and reads its royalty. The default playtest's trace is
main's, byte for byte (eight files, 2,405 months).

### FS2 (untagged) — the twins and the scale cause their conditions — 2026-11-20, ready, see docs/queue/FS2-notes.md
ScaleCheck, PriceLevelCheck and DenominationCheck cause their conditions; harness-only, the model and the trace unmoved. All fifteen
FS2 rows of known-reds.txt go green. PriceLevelCheck runs three nudges a level and compares each twin through the month before any two
cities of one level part (a parting across the levels alone fails); its history is cut by what each list held, the town's reload is
read by a rerun to that month, and the lanes are given (twice and half the floor), not found. DenominationCheck's card gives its
partner twice the floor. ScaleCheck strikes its copy at the first month from 225 that has its premises (none in 60 fails as a
fixture), reads section 9 at ten copies a side (the K = 1 city's whole units fall with them: savings 1.12e-2 to 9.05e-4) with a
treasury left unscaled shown caught, and plays the 1900 town on the literals (the world's band is no K's: prices 1.09e-3 to 2e-5).

### SB1 — a template has one stack, the premise closed — 2026-11-20, ready, see docs/queue/SB1-notes.md
SB1 queued `BuildingManager.retire()` to scrap from every stack of a template, not only the first, after HS1's OutsideCheck fixture read its early return as a fault. It is not one: `addStack` is the only place a stack is made, and it merges an order into the stack of the template's name, so a second order, a building wave, an order on site and every load add to the one stack, and a save keys a stack by its id. No city has a template with two stacks, `retire()`'s return is exact, and the model and its default trace are unchanged. `BuildingStackCheck` section 10 is the finding and its tripwire: every template of the catalogue ordered three ways stands in one stack; a played city's stack count read at the end of each of 24 months, saved and loaded, never has two of a template; and the closing path (`Game.demolish`, the next month's close) and the shedding path (`Game.retire`) take the count asked, up to what stands, leave the emptied stack in place and book the count, the ground, the posts, the log line and the salvage at what was scrapped. Run with `addStack` not merging and `retire` returning the count asked, 18 lines go red. The day a second stack of one template can stand, it goes red there, and `retire()` is the first thing to mend.

### 0.9.165 — FB14, gold: GD3's review and the start-on-gold box — 2026-11-20, ready, see docs/queue/FB14-notes.md
The founding screen has a "Start on gold" box under the money: the city opens on Gold, Defend the gold its bank's aim, with
the law's 40% of its treasury in gold and never more than the vault, so every preset's whole vault (Standard's covers 25%, and
the box's line says so; a deeper custom vault keeps the rest in dollars). Selling gold now shrinks M0: the next month's top
retires what the mint paid out, from the reserves, and the audit says it twice; until now the bank's equity paid it and the
cover drained faster than a real gold standard's. Gold's cover test retires only what the reserves can, and the cover, the free
gold and the pace read M0 after the last sale's retirement. A gold break reads "came off gold", not "the peg broke", and Gold
has a thin-cover flag. Known, and opened by the box: a city founded on gold the default way can take M0 under zero from about
month 161 (GM1). Saves: no format bump; older saves read nothing retired for gold and every break a peg's. The playtest does not
move: its city is on Lean.

### 0.9.164 — SQ1b, a month's material draw past 2^31 and buildStack's harness — 2026-11-20, ready, see docs/queue/SQ1b-notes.md
`Game.drawMaterials` rounded a month's draw of material into an int, so a draw past 2^31 units wrapped (3 x 2^31 became
a negative count): the whole draw went unbought and unbooked. The draw is a long end to end now: the yard
(`BuildingManager.takeFromYard`), the yard's delivery to a new order's sites, the run invoice's reduction of the yard,
the quote's yard, and the month's tally `materialsConsumed`, which is saved (the yard's stock and the tally are longs
in `DataSave`; an old save's int reads into one, no format bump). `BuildingStackCheck` sections 7 and 8 order 3.2e8
Houses through `Game.buildStack` on a copy whose stack stands just under the ceiling and read back its quote, its
ground, the cash it charged, the receipt, the yard's share and the run's invoice, then draw 6.4e9 units twice (the sites'
and a repair's, yard first); each old int put back turns its own assertions red. The default playtest's trace is main's,
byte for byte (eight files, 2,405 months).

### 0.9.163 — FB13, the island's words, the Government screen's coupons and the build card's licence line — 2026-11-20, ready, see docs/queue/FB13-notes.md
Three screens that kept words from before the model changed under them now say what it says. Where AL1's rule would link an unlinked island by a bridge, the Land tab's "linked" cell and tooltip, the map's chip (a third line), the island's notice and its door ("Build a bridge there ›", "See the bridge ›" while one is built) and the not-enough-land page name the bridge and its crossing first and the port after it, and the Build tab's Overview gains AN ISLAND TO LINK, a card for the link the rule would order (the island and its ground, the bridge or the two terminals, the quote's price and wait, a door to the building's card with the island chosen); where the rule links by port, or cannot, every word is the old one. The screens read the rule through its own fresh memory of a refusal and a memory of their own keyed by ground, so they say what it will order and an open screen never moves when it surveys. The Government screen's "...of which paid abroad" row says "in D$, at the month's rates · paper held now in US dollars, euros and yen", not "in dollars". The build card gains the licence line of research-design mockup 5, drawn from the patents the planners' licence is made of (the building's, its recipe's, a fitted piece's; LicenceFees.rentOnNew()): a quarter of what it adds goes abroad until the month the patent ends, or on N patents with the first and last ending, with the monthly fee, or none (found here, found since, not patented, ended). The default trace is byte for byte main's. FB13Check holds all of it.

### GB2 — the nightly runs on the gate box — 2026-11-20, ready, see docs/queue/GB2-notes.md
The nightly (`tools/nightly.sh`: the 4,000-month playtest, the nightly tier and the hard timing) runs on `gatebox`,
the quiet box that judges speed best (Jerus, 2026-11-20: "the nightly timing run needs to also move to the gatebox").
It hands its night to `tools/gate-box.sh --nightly`, GB1's way to the box: this checkout's commit of `tools/` runs
there, and its red mail comes home through GB1's relay. The box is held whole: a gate holds `~/cbs/box.lock` shared
and the night exclusive, so whichever comes first runs and the other waits. A second night is refused. The verdict,
log, tier and observation records come home, where `day.sh` reads them, and the timing figures stay per machine. The
box's first night is its baseline. The box, on UTC, runs a night in the caller's time zone, so it is dated as `day.sh`
asks. When no box answers, `jerus` is mailed and the night runs on the laptop. It starts by itself, a laptop task at
02:30 on `day.sh`'s `nightly due`, now only while the last night ran on another `VERSION` (Jerus, 2026-11-20: "it
should run every night IF the version number has changed"). GB1's relay passes the box's paths to MemWatch unconverted
(Git Bash had made `/home/jerus/...` `C:/Program Files/Git/home/jerus/...`). Scripts and docs only.

### PZ1 — PrizeCheck 12: one lab a field a month, caused again — 2026-11-20, ready, see docs/queue/PZ1-notes.md
PrizeCheck section 12's medical village, which must want two labs and order one, ordered none in its month since
BO1-S: with the owner line on the founders' shares and dividends are the owner cell's, which takes no offering, so the
trading households put up $962,726 of the $3.3M the lab needed and the order held, as the model's "owners first, never
a loan" says. The model never orders two (one order a field a month); the fixture no longer caused a purse that could
pay. The village now gets the liquidity buffer the section's other villages already had, for each lab it wants: one
the first month, the second the next. Harness only.

### 0.9.162 — BO1-S, the owner line switched on — 2026-11-20, ready, see docs/queue/BO1-S-notes.md
The owner families are on in every city: one two-adult household for each listed company, holding
its founders' shares alone, living on its dividends and selling a twentieth of each stake a year;
everyone else buys at the offerings and on the exchange. They take no job, and in a small town
they are fewer: never more than one adult in twenty, so a town under 20 adults forms no family
(under one adult is still kept for it, off work) and its companies list once it has grown to
their families. The People screen shows them outside the families: a piece of the mosaic, a
column of the outside table, a row below the rule on Household money. A theft no offender could
be handed is no longer taken (it unbalanced a tiny town's books). Saves: no format bump; an older
save's companies keep their founders' shares with the households; the year book takes the owners off
its labour force, as the model does (a new history series, the owners' adults).
Ensemble (docs/ensemble/0.9.162.md): M1 and F1 pass in every policy; AUTO2 ends at 2.44 million
people (OP1 2.85); the playtest city with the line on is a fifth smaller at month 121.

### GB1 — the gate runs on the gate box — 2026-11-20, ready, see docs/queue/GB1-notes.md
The gate and its dry runs run on `gatebox`, the quiet Ryzen box beside the laptop (Jerus, 2026-11-20). `tools/gate.sh`
hands its whole call to the new `tools/gate-box.sh`, which runs this checkout's commit of `tools/` there over SSH, its
runs in `~/cbs/runs`, started headless exactly as before. Its output comes back as written and its bus calls are posted
here, so MemWatch's gate and batch state read as before, with `machine=gatebox`. The run's files, but not its clone, are
copied home at the end. A dropped connection stops the gate there, as its caller's exit does. When no box answers,
`jerus` is mailed and the gate runs on the laptop ("notify me then run on laptop"). The box pushes with its own write
deploy key. The heavy slot is per machine. Scripts and docs only.

### 0.9.161 — OP1, every policy open from the first month — 2026-11-19, ready, see docs/queue/OP1-notes.md
Every Policy lever is open from a city's founding, in every city. The profit, wage and sales taxes
open at 15%; the pension, its contribution, EI, student aid and the health premium open at zero. The
minimum wage binds and zoning is free. Money's dial, target, holdings and regime are the player's
(or the rule's) from January 1900. The Policy, Zoning and Trade screens show no dates or shut cards,
and the inbox's "a lever opens" notices are gone. A law find opens nothing now; its text says so.
History's regimes stay history's: a 1900 city founds on gold at par, tied to the US rate; 1914 and
1931 float a dollar still on it, 1926 puts a floating one back, and a player may leave it any month.
PolicyOpenCheck replaces PolicyDatesCheck. No format bump: an old save's openings are ignored.

### 0.9.160 — R1e, a new building's equipment priced and saved at its order — 2026-11-19, ready, see docs/queue/R1e-notes.md
A new building's equipment is now chosen when its order is quoted and
accepted, not when it opens. In a city founded the 1900 way, where a plant
ordered now may go without a piece that does not pay, the quote prices the
shell and the pieces the order keeps (a piece's part of the price its goods
at the catalogue's own prices and its work at the template's own price a
point); the builders bill that, the site owes that work, the tax and the
investment are booked on it, the set is saved and delivered at the finish.
A discovery or a price change afterwards changes a new order only. The
investors, the money test, the wait, the auto-builder and a stopped site's
restart read the same set. A city founded the default way is unchanged, its
traces byte for byte.

### 0.9.159 — HS1, money follows people — 2026-11-19, ready, see docs/queue/HS1-notes.md
The month's flows now carry their money. A household that retires, ages on, loses a partner, dies
alone or leaves takes its cell's average of every stock with it before the census's pool nets the
rest. A survivor keeps everything. An estate repays the bank from its savings and passes the rest
to the working households of the dead's former tier. Leavers take theirs out through the balance of
payments, so HL1's identity closes as before. The retired keep their former tier: 24 cells, 99 in
all, shown on the People screen as "Senior couple, formerly Skilled". An orphan cell weighs by its
people for what a child can hold, never a debt, a loan or a car (OH1: the register stays whole). HouseholdFlowCheck causes each flow. Save format 57,
floor 57: an older save's retired money would load into no cell. Ensemble: M1 passes. F1's one
finding (ZERO_HOT seed 0, 1.6 households with no home in months 205-207) is FB11's held land,
passed by name. The towns take off at main's pace (T1 by m786, against m788). Unemployment runs
1.6-6.6 points higher: the retired now pay for their care, so the senior care pull draws more
people to the homes. AUTO2's final population (T2, information) is 65% of main's, two long stalls
in sixteen against one.

### 0.9.158 — QN1, new-building proposals beside canonical templates — 2026-11-19, ready, see docs/queue/QN1-notes.md
A new building is now valued as it would run, beside the template it is
of: in a city founded the 1900 way, where a plant ordered now may lack a
piece the standing fleet has or run another process, the investors'
estimates, the staffing gate, the licences, the planners' candidates and
order sizes, the posts and power on site, the Build card, the advice and
the auto-builder read the new building's own posts, draw, output and
inputs (NewUnit). Orders, stacks and sites keep the canonical template;
standing buildings keep their figures. The bank opens a branch when fees
cover the branches standing plus the new one's own cost, counted once.
A city founded the default way is unchanged, its traces byte for byte.

### 0.9.157 — RN1-H, the homes' headroom a margin over demand — 2026-11-19, ready, see docs/queue/RN1-H-notes.md
Homes now plan capacity at demand plus `BusinessInvestment.TARGET_HEADROOM`, counting standing homes and those on site once. Previously the planner waited until demand exceeded capacity by that margin, then ordered only to bare demand. The planner's quantity and the credit check use the same target. HousingCheck causes equal demand and capacity, orders exactly the margin, and proves that planned and completed reserve homes stop further orders. DiscoveryCheck includes headroom in the capacity required by research jobs. The other planners' readings were audited and left unchanged.

### 0.9.156 — HL1-R, Business Services' kept share without a cliff — 2026-11-19, ready, see docs/queue/HL1-R-notes.md
HL1 kept a quarter of the city's whole upkeep in Business Services from the first seat and none before: a margin with no
capacity behind it. It now keeps the quarter (`UPKEEP_IMPORTED`'s dial) or what its seats can serve of the month, whichever is
less: `upkeepCapacity()`, every seat at what the world pays for a seat-month, the bank's bill and the services' sharing it,
and imports the rest. No seats: all imported, as before; seats enough: the same quarter, to the bit. A city with a few seats
and a large upkeep keeps less and imports more. The audit's lines and the households' identity are as HL1 left them. The
default trace is byte-identical to main's (its city has 130,200 seats), so no ensemble. `BusinessServicesCheck` section 7
causes none, one and enough seats and fails with the cliff put back. No save change.

### 0.9.155 — SZ1, steps and lots that scale — 2026-11-19, ready, see docs/queue/SZ1-notes.md
Quantity and money buttons follow the figure's leading unit and its tenth,
never below the control's least step: building, paving, land, borrowing,
fund tickets and transfers, and reserves. The five city-paper lots follow
this month's prices, capped by the minimum issue; the player's lot rounds
down to 1-2-5. Model funding, including initial offers, keeps the exact
priced and capped amount to preserve dollar scaling. Loading restores care
offered and affordability, so automatic building sees the same shortfall.

### FS1 — the tests that break when another batch moves the played city, a study — 2026-11-19, ready, see docs/queue/FS1-notes.md
`docs/studies/flaky-suite.md` and its three tables in `docs/studies/flaky-suite/`: every harness in the suite (224, 2,619
sections on 0.9.153) sorted by how each section gets its condition. 2,027 are caused; 543 read a played city (identity
167, found 258, picked 104, order 14; 66 already Observations), and of those 425 can cause their condition while 118 are
identities that rightly stay played; 77 are on the wall clock, most through `Timing` already. Sixteen sweeps (FS2-FS17)
queued after HL1, each a gate of its picked harnesses, grouped by the fixture builders they share and ordered by today's
reds. They take HP1, HP2, SX2, KFP1, FF1, PK1, KRT1, KBP1, KRW1, QW1, MQ1, BQ1, LM1-R and KS1-rest, and the 44 known-reds
rows those rows and HL1's three FS1 rows carry are re-filed to them; PX2 is a real fault and stays. One call (FS1-C): a
plain wall-clock wait becomes a clock-free wait with a hang guard, its speed a `Timing` line. No code.

### 0.9.154 — HL1, the households' books closed — 2026-11-18, ready, see docs/queue/HL1-notes.md
Every dollar households gain or lose now has a line: their savings identity is struck beside the pools each month
and asserted by LongPlaytest and the ensemble. Care, schools, research, safety and transit buy their upkeep from
Business Services, three quarters imported with seats and all of it without; the bank buys its upkeep too, on a
separate input excluded from GDP imports because its output is in no GDP term. A bankrupt's savings repay its debt
before the rest is written off, and savings above the debt stay theirs. Migrants' money and household share trades
with the world reach the balance of payments. Nine household faults are named and bounded for HL2. Current main's
public patent imports, gold minting and noncash valuations are retained; LF1b's duplicate share pairs are kept once.
New caused checks close the household identity through public licences, noncash short closures and HN1 mortgage trims.
The final 80 score 23/26 beside main's 23/26, hard 10/10 PASS, no changed verdicts or findings; every month closes.
All 2,404 default months close; the kept full suite is rejudged with named FS1 findings and the map discrepancy queued as HL1-M.

### 0.9.153 — R6d, research: the speculative rows with something behind them — 2026-11-18, ready, see docs/queue/R6d-notes.md
The speculative tier's first two rows, each projected in R6b's window and unknown to a city founded today's way (the
default playtest is unchanged to the bit: all eight trace CSVs equal main's). **FE8**, driverless field work (projected
2033, window 2030-2036; Deere's goal of an autonomous corn and soybean season): the Grain Farm and the Mixed Farm carry
an autonomy kit, and a farm with it strikes the operator of each tractor and combine from its posts and asks for a
tenth of a post's watch in his place (an estimate: no builder gives one); R2-R's gain in hands was in with R1d. **FE10**,
electrolysis at 46 kWh a kilogram of hydrogen against 55 (projected 2034, window 2031-2037; the US energy department's
target): FE4's Hydrogen Steel Works carries an electrolyser that takes 0.486 MWh off each tonne of steel, its bill and the grid's demand;
it pays at about four times the model's tariff, not at its own. Each page was opened again and says as the study did. Saves go to
format 56 and the floor with it: a format-55 save holds no count of either piece unfitted. New: `FieldOperatorsCheck`,
`ElectrolyserCheck`.

### 0.9.152 — LM1-D, the founding's water widened to six blocks — 2026-11-18, ready, see docs/queue/LM1-notes.md
A new city whose water within `CityLand.FRESH_PATCH` (3 blocks) of its first fresh block holds less than one plant's (A24)
now widens the square a block at a time to `FRESH_PATCH_MOST` (6) and takes the first that holds it (`freshWater()`): a
river 1 to 5 plots wide held 0.14 to 0.18 km2 in 3 blocks, one plant about 30% of its 60,000 units. A river alone still
falls short at 6 and buys the rest (Paris 0.33 km2 of 0.49, Rome 0.25; they would hold it at 10 and 14 blocks), and 41 of
200 generated worlds start short where 75 did. The default world and Stockholm hold it in 3: no change, the trace
byte-identical to 0.9.150's. New: LandCheck (e), the widening on painted rivers; EarthTerrainCheck's Paris restated;
MapCheck 2h-c's first view held to the watched city's sidecar (a first view appends the walls its plans find, DM2-A).
Stopped by Jerus on 2026-11-11, merged with 0.9.150.

### FB12 — fixtures on two landmasses — 2026-11-18, ready, see docs/queue/FB12-notes.md
IslandRailCheck proves a bridge-linked map island's founding-side hub, own
track and yard on BridgeMapCheck's real terrain. KeptCheck owns ground on a
second Earth landmass and checks the land office's actual table, its model
values and its retained nodes through redraws and a changed month. Harnesses
only; no game class changes.

### 0.9.151 — HN1, households housed before the matching homes finish — 2026-11-18, ready, see docs/queue/HN1-notes.md
The landlords' order is no longer held whole when the lender's door refuses it. The plan sized it on the till and the
lender's test, but the door said no to all of it: for the bank's capital while its leverage ratio binds, or for the down
payment at the purchase's own higher price. On the ensemble's AUTO2 seed 12 that held 26-35 Low-Rise Apartments a month
from m699 to m746 with five blocks' price in the till. Doubling up filled to its ceiling, and from m744 up to 13
households had no door. A no at the door is now asked again of half the order, down to one, and the advisor's line says
the order was trimmed. HousingDoorCheck plays seed 12 on today's main and fails without the mend: 5 months held a
landlord that could buy one outright while families were short of doors. With the mend the R0h path has no finding in
748 months. LongPlaytest's watch, seed and floor are unchanged. The default playtest is main's to m1683 and parts at
m1684, when the door writes 2 of the 5 homes main held whole; the landlords are held for the bank's leverage in 3 months
against main's 34. The ensemble passes (M1 0, F1 0/16) with larger cities; paired with main, debt and claims do not rise.

### BW1 — the workflow says where it is — 2026-11-18, ready, see docs/queue/BW1-notes.md
The workflow tells MemWatch where it is instead of MemWatch guessing from logs: `tools/bus.sh` is its one way to
`cbs-bus`, doing nothing where there is none and never failing a gate or a check. `tools/gate.sh` and `ship.sh` post
each step the gate begins (merge, suite, maps, tag, push) to `state\gate.txt` with the commits, main's version, the
machine, the log, the gate's pid and start, then done or stopped with the outcome, published, reused, skipped,
timed_out and known_reds; a real gate moves the batch's own file to gating, then shipped with its version or
sent-back. A publication is one info message to the batch, a stop one urgent instruction holding its reason and every
unnamed line. The nightly mails `jerus` and the gate's keeper when the playtest is red or a timing line slower, naming
the batch. The contract gives the builders' state lines (building, ready, blocked, held); `docs/orchestrator.md`'s
waking is cut to its fallback; `ship.sh`'s stops cite `docs/contract.md`. Scripts and docs only.

### R1f — the playtest's harnesses on the 1900 city — 2026-11-18, ready, see docs/queue/R1f-notes.md
The playtest's seven harnesses now exercise explicit 1900 foundings beside their modern cities. The exchange-rate check counts the existing hold move through the 1914 suspension and 1926 return; the scale copy preserves unfitted plant, counts horse hands beyond the buildings and bounds whole posts while retaining every economic tracking limit. Power building, bill auctions, steep ground, the historical price level and the university pipeline have separate historical sections. The game model and default playtest are unchanged.

### WG1-R — WG1's review fixtures cause their own conditions — 2026-11-18, ready, see docs/queue/WG1-R-notes.md
WG1-D's five going-rate pins (CurveCheck 7, CentralBankCheck 20, HoldersCheck 12-13, HousingCheck's closed homes, KeptCheck 64) were each
taken out and the section run on the default floor (.85 of the going rate): four read as written, and their pins, out of date since GW1,
are gone. CurveCheck 7's steep dial is held two points under the dial the market expects to settle at, with its control (the same city a
month before the hold: 0.50 points from the 1-month to the 10-year, 2.0 asked); HousingCheck counts the months that met the retirement's
own conditions (56 of 120); KeptCheck 63's fund is paid in from a treasury the fixture makes have the cash (the default floor's stood at
0.0 and the fund sold to pay), and 64 says whether the figures its desk draws moved (6 of 6). KeptCheck's city keeps its floor at the
going rate for two lines further on (queued KFP1). What the pins recorded about .85 does not reproduce on 0.9.149: a city held at 15%
closes 0.713 of its debt's homes on either floor, and the bond desk redraws 6 of 6 months. Harness only; no game class changed.

### 0.9.150 — R2c-P, public works' licence fees — 2026-11-18, ready, see docs/queue/R2c-P-notes.md
In a city founded the 1900 way the city's own works now pay R2c's patent rent: a patented entry its utilities use (rapid sand, PE5;
the steam turbine and pulverised coal, PE6 and PE16; the desalination plant, E6; the wind farm, E16) pays `LicenceFees.SHARE` of its
positive public gain until `TERM_MONTHS` after history's month. The gain is the water or power it delivers over what the city would get
without it, at the planners' tariff, so surplus capacity adds nothing and a building's running cost comes off. Local finds and
unpatented entries pay nothing; no berth carries a patented entry, so Freight pays nothing it never earned. Captured at production, the
bill is paid at the next strike on the city's services line, in the same month's audit as trade, the foreign accounts, the imports and
a "Patent licences" budget line; saved, no `SAVE_FORMAT` change. The public fitting verdict, a new utility's running cost and the works
value net the bill the month would strike, only while the patent runs. `PublicLicenceCheck` holds it (67 assertions); a city founded today is untouched.

### 0.9.149 — FB9, the map's renderer and MapCheck's fixtures — 2026-11-18, ready, see docs/queue/FB9-notes.md
A mine born on a site after a cell's street was laid across it kept the street in the plan, where the buildings beside it
stand by it, but the painter stood the mine over the whole site and drew the street as the mine: its surface counted and
not drawn (paved 153 of 156 on main's played city), the street beyond the mine a piece apart, the buildings it served
beyond reach. The map now draws the street through the mine (TilePainter, and TileRaster keeps its pixels inside the
mine's box); no building moves and the plans are as they were. MapCheck 8d causes it on any path, plot and pixel; 2h-c's
mine is born under houses; 14 lays a box on every offer and one across two besides its 200 scattered ones; MapCheck stops
the JavaFX toolkit before it exits. The 8 known reds filed under FB9 are green; the map only, the playtest unmoved.

### WC1 — one contract for both builders — 2026-11-18, ready, see docs/queue/WC1-notes.md
The workflow redesign's last step (Jerus, 2026-11-11): `docs/contract.md`, one file Claude and Codex builders both
read, holds his standing rules (all of `CLAUDE.md`'s, unchanged in substance) and the process, with every decision of
`docs/queue/WC1.md` in his words, the night practice (mends and ready mails, a dry run only for a pick of ALL or a
publisher edit, the gate-run line first, no JVM beyond `--fast` during a gate, foreground subagents, outside reds named
under a queued fix, `--red-ok` only on his own word), five rules that lived only in memory notes, and the calls still
his, unanswered. `CLAUDE.md` is now the map and the tools, `docs/orchestrator.md` the orchestrator's own day,
`docs/deepseek.md` the DeepSeek tool, `docs/batch.md` a pointer; `AGENTS.md` and the agents' files point at the
contract. RL1's machinery for building on an unshipped branch goes (`tools/carries.sh` and its uses in `ship.sh`,
`pick.sh`, `wait.sh`, `day.sh`). No game code changes; 163 lines fewer over the process files.

### TW1 — TreasuryCheck's dollar-note fixture causes its own window — 2026-11-18, ready, see docs/queue/TW1-notes.md
TreasuryCheck's rollover section no longer lets the path decide whether the borrowing window is open as its dollar note
falls due. It asked for a flat D$500k six-month note and asserted the window open; the window shuts when a year's
service on what is owed abroad is more than DebtManager.WINDOW_SHUT_SERVICE_SHARE of a year's exports, and the exports
are the path's, so TQ1's path shut it (five assertions red on dc8f4da6) and DQ1 and CU2 opened it again. The note is now
sized from the city's own exports to half that share, and a save of the same city at the same month gets one sized to
twice it, with the window shut and the dollar note rolled at home as the model rolls it; the D$ is pinned in both so
the share at the maturity is the one set. Every law asserted before is kept; 17 assertions are added and each fails with
its cause removed. On dc8f4da6 the harness passes. No model change: the default trace is unmoved, no ensemble.

### 0.9.148 — TR2-G, replay's copy leaves the player's prefs alone — 2026-11-18, ready, see docs/queue/TR2-G-notes.md
In a replay the window takes a copy of the player's prefs for the recorded
city's copy, and puts his back on leaving: a click in the copy on the drawer's
pin, the construction tab, a map toggle or the Reports' pins changes the copy's
values only, never the player's in memory (where the next prefs save, after
leaving, took them to his own `settings.json`; TR1's viewer clicks did the same
since 0.9.77). The copy never writes a prefs file anywhere; his own clicks
outside the copy save as before, and his F11 in a replay is not remembered.
ReplayCheck 11 (the model, and the real window) clicks the pin and the tab in
and out of the copy and fails with the mend removed. No model change: the
default trace did not move, no ensemble.

### 0.9.147 — LB5-B, a slot's previous city kept whole while its history lands — 2026-11-18, ready, see docs/queue/LB5-B-notes.md
While a saved slot's header month and its history's last month disagree (a save landed before its history, SaveWriter's order, or its
history write failed, LB3-S), the Rankings board keeps that slot's last whole city, header and history together, instead of the new
header's name and land over the old history's figures. A whole slot's two months are equal, so a healthy slot reads as before; a slot
first read with them apart is read as it stands (no whole city of it exists). The held row is read again only when a file moves (the
stamp), so a history that never lands leaves the slot at its last whole city until the next save lands both. The mend is
`SavedCities.keepWhole`; the screen is untouched, nothing new is saved and `SAVE_FORMAT` is unchanged. `RankingsCheck` 21 holds the row
between the save and its history and 22 the failed history, a second save, the landing, a newer build and a deletion; 8 assertions
fail with the mend removed. No model change: the default trace is unmoved, no ensemble.

### 0.9.146 — CPB1, the cathode buffer at a loss — 2026-11-18, ready, see docs/queue/CPB1-notes.md
The zero-demand cathode buffer no longer buys anode for an empty yard at a negative feed spread. Sector's planner gates speculative stock fills while domestic and captive demand and profitable replenishment keep running; recovered copper already committed is transformed by its own works without starting an idle refinery beside it. Real-market checks reproduce the old loss, preserve feed/output and GDP identities, and retain the original copper and cement premises as regressions. Existing stock sales and national-account rules are unchanged; the separate export-spare and no-world-outlet paths are queued as CPB2.

### 0.9.145 — FB10, the research checks and the judge — 2026-11-18, ready, see docs/queue/FB10-notes.md
R2b-J: the judge read a harness's own tally, "ResearchViewCheck: 1 FAILED of 217", as an assertion, so a harness whose
every assertion was known stayed NEW on its count. `KnownReds.count()` takes a tally headed by the line's own harness,
with or without its total (YoungBankCheck prints none), live and in a kept run alike; a tally under another name is an
assertion, and an uncovered assertion keeps its exit and tally NEW (KnownRedsCheck 8, 7 of 11 red without the mend).
R2b-V: ResearchViewCheck 6's sector filter holds over every sector the city's stacks stand in, and a second research
town builds a known Fabrication Shop, a third sector beside the Bakery's and the farms'. RT2-P: a lab order's cost
moves within the month (597.69 before it, 612.88 at the order), so `Game.getLabQuote()` keeps each field's quote, not
saved, and PrizeCheck 12 caps the owners' raise by it. PrizeCheck 20's cushion law leaves the bundle as R3b-R, the labs'
stake reserved from the Exchange's buyback. Checks and one unsaved record: the trace is unmoved.

### 0.9.144 — CR1-J, source archives beside the exe and the OpenJDK runtime — 2026-11-18, ready, see docs/queue/CR1-J-notes.md
The sold exe now runs on Eclipse Temurin 21.0.13+9, an OpenJDK build under
the GPL with the Classpath Exception, not Oracle's runtime, whose No-Fee
Terms bar a sold product. Build EXE.bat names that JDK and checks it, and
ships beside the exe, in source\, the complete source of OpenJFX 21+31 and
of the runtime with the scripts that built it, pinned by SHA-256 and fetched
once into a cache outside git. The exe and Credits carry the game's own
copyright line; Credits adds the runtime's notices, read from the image the
game runs on, Microsoft's terms for its C and C++ runtime DLLs (the Visual
C++ and Windows SDK licences), and where the source is. A missing notice,
terms file or archive stops the build with nothing published (PackagingCheck).

### DM1-P — batch-check.sh names the Earth and world files — 2026-11-18, ready, see docs/queue/DM1-P-notes.md
Batch checks fill missing Earth and world properties from the checkout's data, falling back to the main checkout.
Batch checks, nightly and the gate share one helper. Unrelated Java flags and explicit data paths are preserved;
Windows paths use C:/ form, and one line labels each property named, already set, or not found.

### 0.9.143 — CR1-L, the libraries' notices on the Credits page — 2026-11-18, ready, see docs/queue/CR1-L-notes.md
The Credits page now shows Gson's Apache 2.0 licence and OpenJFX's GPL v2
with the Classpath Exception, its additional notices and the graphics
module's JPEG and Mesa notices, after the fonts. These releases omit legal
files from their jars, so the build packages one exact upstream release
copy of each; CreditsCheck pins their versions, hashes and full page text.
Runtime notices, source delivery and the Microsoft DLL terms await CR1-J.

### 0.9.142 — FB8, DM2's three follow-ups, the map's sidecar — 2026-11-17, ready, see docs/queue/FB8-notes.md
DM2-B: LX1's 4,000-month city refused its own sidecar at m3589 and m3952 because at m3551 the map wrote a wrong site
history: `relay()`, laying a resource's works again, took a district's last site runs off without moving its version,
so its kept site list still drew the mines, the plans over it stood, and the month's history saw no change there.
`relay()` moves it now, as `markRun()` does: LX1's tree reads back 10 of 10 reloads (8 before); MapCheck 4c causes the
route on the iron square (3 lines red before). The whole-sidecar refusal stays, documented on `matchesCurrent()`: the
one mismatch on record was the writer's; a per-district recovery is DM4, for a mismatch no writer caused. DM2-A:
MapCheck 2h-f's city has an unseen twin, never planned through the wall's birth, cure, return and second cure, saved
before its first view and then dated and drawn as the watched map. DM2-C: the site history's rectangle key is laid out
from DISTRICT, `CityMap.DISTRICT_MOST` guards the journals' packing beside it, MapCheck 4b holds the district's edges.
The map only: the trace is unmoved.

### 0.9.141 — HW1-V, refine projected ground and borrowing cash — 2026-11-17, ready, see docs/queue/HW1-V-notes.md
Projected works retain only the linked ground their class and zoning let
them reuse from purchased parcels, and keep rounded bond proceeds above
each funding gap as cash for later additions. Both the value model and its
independent advice oracle carry the corrected ground and cash. Hard parcel
and bond fixtures prove successive additions, including steep and zoned
ground, unlinked forest and exhausted offers; twelve removal checks fail
with their premises intact. Advice, ground, finance and save-path checks
pass; the default playtest trace is unchanged.

### LQ1 — the luxury queue's size, a study — 2026-11-17, ready, see docs/queue/LQ1-notes.md
`docs/studies/luxury-budget.md`, its probe, two prototypes and the real figures in `docs/studies/luxury-budget/`: the
households' luxury budget on 0.9.139 against BEA, the Census, BLS and the Fed. The counter takes 13-19% of GDP (36% in
seed 0's old city) against BEA's other goods' 9.5%. Nearly all of it is the wealth term, the whole of a wealth effect
spent at one counter on a pile of 10-17 years of disposable income (the Fed's 7.9), and the shops keep 2.66 times the
landed cost against the specialty stores' 1.92. On three seeds a margin of 1.89 takes the shops' workers down 23-45%
with the spend and the pile held; a cut in the counter's share alone grows the pile. The Department Store is never
chosen, and by the Census it has no edge to give it (REV-LX1-1). Three calls (LQ1-K); LQ2 (the margin) and LQ3 (the
fortune's other spending, a study) queued. No code.

### FB6 — KeptCheck's fixtures cause their own conditions — 2026-11-17, ready, see docs/queue/FB6-notes.md
KeptCheck's sections 44, 51, 63, 64, 66, 67 and 89 now cause what they read instead of finding it on the city's path, each with
a `fixture:` line, and their Observation guards are out; no floor or premise moved. 44 draws a run both offers fall four times
short of, with the shortfall's lines and the cap's chips, beside the usual page that an offer covers (KBF1). 51 swings the plain
business's property tax by three printed steps of its net income each month; 66 and 67 put sixty months of paper on the books
(KS2). 63 holds the fund's rule still and watches the bonds that run longest, then lets the rule go one month and watches the
holdings it settles. It also sells small bonds until Search has a third page, and gives the record a second older year (KF63,
LX1's three). 64 quotes Borrow at the fill cap; 89 holds the families across its month (KHT1). 87's trace finds the Rankings
worker's read stalling under load, not the save: KRW1. 55's Bank Profit page, red only in R6b's dry run, is KBP1. The change
is harness only; the playtest's trace is unchanged.

### 0.9.140 — FB4, three gate reviews' follow-ups — 2026-11-17, ready, see docs/queue/FB4-notes.md
GV1-R: the wealth band's notice leaves a band only 10% past its bound (`GovernmentView.BAND_MARGIN`), so wealth on a
bound no longer posts a notice a month (241 over 243 readings before, 3 now, InboxCheck); the government's debt counts
the central bank's advances and the linked bonds' indexation; the buyback advice keeps its quote while nothing it
reads has moved. WG2-R: the brake migration applied is kept and saved (`Migration.getLastBrake()`), and the People
screen's slowing word reads it; SaveFileCheck reloads a city at 239 and 240 months recorded. RB1-R: the fund's idle
cash is read after last month's toRaise is paid, the idle figures count what was paid, and FundCheck 9e counts the cap
sale (230 of 240 months) and the idle transfer (90) firing at the default dial, the holding never past the fixed
point. The playtest moves from m1322, through GV1-R's debt in its player's January read; the ensemble passes
(docs/ensemble/FB4.md: 24/26, hard 10/10, F1 as the baseline). Queued: PK1 (two fixtures that pick a month) and RB2
(the fund's due struck on a value that counts the toRaise).

### KR1 — the ship file's known-reds template has no header row — 2026-11-17, ready, see docs/queue/KR1-notes.md
`docs/batch.md` step 5's ship-file template wrote the `## known-reds` section with a header row, `Harness | part of the
red line | queued fix | date | cause`. A builder copied it as a row, and `tools/known-reds.sh` rejected it (its third
field has a space), so `batch-check.sh` stopped with exit 1 and "malformed known-reds row" (SQ1). The template now
shows the line as a placeholder row, `<Harness> | <part of the red line> | <queued fix id> | <date> | <cause>`, and says
that no section takes a header row and a known-reds row is one red. The script is not changed: it is the gate's judge,
and a malformed row stays an error. Checked on scratch copies: a header row and the unfilled placeholder are still
rejected, a filled row passes. No code, no tag; one in, one out: batch.md 5 lines added, 5 removed.

### MA1 — what carries the city next — 2026-11-17, ready, see docs/queue/MA1-notes.md
`docs/studies/manufacturing-margin.md`, its probe, the census and BEA extracts and the runs' tables in
`docs/studies/manufacturing-margin/`: Manufacturing's and Automotive's margins against the 2022 Economic Census and BEA's
use tables, as CU1 did for copper. On 0.9.138 the two carry 52-76% of the exports and 42-51% of GDP. Their goods and
wages are real, but a works buys nothing beyond its recipe, where a real one buys half to two thirds of its sales, so it
keeps 21-41% against the census's 13-23%; fabricated steel's world price floats 1.1-1.8 times its chain; a works costs
two to four times the census's assets a sale; the Machine Works has three times a machine shop's crew. On five
prototypes, with everything in line two cities of three take off, on the same two sectors at the census's margin, and
the third stays at 40 thousand people. Five calls (MA1-K); MA2 (the hold) and MA3 (the books) queued, MA4 pending on
MA3's ensemble. No code.

### 0.9.139 — FB7, counters read under load — 2026-11-17, ready, see docs/queue/FB7-notes.md
Two counters that load could move are read so that it cannot; the model and the playtest are main's. SaveSlotCheck 7d's swap counter
and its seam are the whole program's: 7d now counts with the shared save writer settled and held, the seam answering only its own
thread, and asserts the writer wrote nothing meanwhile. With another job on the writer waiting for a file inside 7d, main went red in
36 of 40 runs, FB7 in none (SS1; the first red, RT1's, was the clock SS2 mended). ReplayCheck 5d's asks were getTaskCount() deltas,
which miss a job the thread has taken and not begun: a loaded glide that asked nothing could tally -1. The map's worker now counts each
job as it is handed in (MapView.Worker), a fixture causes the moment (the old count 2 to 1, the new one holding), and no frame's asks
may come out below nothing (GR2-R). Both harnesses green 4 of 4 as two copies beside a 20-thread CPU load; FB7's three known reds retire.

### MED1 — a health study — 2026-11-17, ready, see docs/queue/MED1-notes.md
`docs/studies/health.md`, its sheets in `docs/studies/health/`: the causes of death the game lacks, 1900 to today in
Canada, and a mental hospital. Heart disease, stroke, cancer, diabetes and kidney failure become named shares of today's
base rate, each with a history factor (heart disease 5.5 times today's in 1950), so insulin, angioplasty, statins, the
smoking ban, imatinib, checkpoint drugs and PCV7 get steps a city can take early. Polio runs on Canada's own years with
the Salk vaccine as its step, and dialysis keeps a pool the hospitals serve once M4 is known. The mental hospital stays
out: nothing measures what a served patient gains. Settles R2f's ★10, R6-G-K ★2 and ★3 and R6-G-P's medical rows. Six
calls (MED1-K); MED2-MED5 queued. No code.

### 0.9.138 — LX1, Luxury Retail's sales per post — 2026-11-17, ready, see docs/queue/LX1-notes.md
A Boutique covered 320 pieces of a $22,000 good a month with seven posts, so Luxury Retail's payroll was 0.5-1.7% of
its margin on main after CU2, where BEA's other retail pays 41.7% (LS1). A Boutique now covers 7 pieces with 8 posts
and the Department Store 80 with its 91 (ids 69 and 70); their floor, cost and the piece's price are held.
`LuxuryRetail.LABOUR_SHARE` (41.7%) and a factor of two either way are the band `LuxuryRetailCheck` holds the
catalogue and a town's year to (red on main: 0.6% and 1.3%). On LS1's probe the share reads 36-41% (in the band 313
of seed 0's 331 years, none on main); the shops take a quarter of the old city's business workers, and the default
city is 912k at m2399 against main's 413k. The Department Store is never the planner's choice, as on main (LQ1's
call). A road load's last stream is the remainder of the other two's sum (`TradeCostCheck`). A 4,000-month run has
the map's save refused at m3589 and m3952, FB8's. GroceryCheck's twins hold their planners, so its vouchers' poor are
caused; fixtures that read the old path go to HP2 (PriceLevelCheck, HealthCheck, ScaleCheck, DistressBleedCheck), FB9
(MapCheck 2h-c) and KRT1 (KeptCheck 78), and PlanCheck 6's + floor on its played city to PX2. No save field, no format
bump.

### 0.9.137 — FB5, the played cities' placement — 2026-11-17, ready, see docs/queue/FB5-notes.md
The map draws every building the city has. What no plot of the city's own ground holds at its edge now stands just past it, on dry
ground the city does not own, beside a street and never in the field. In MapCheck's played city 133 stand there; 135 went
undrawn on main. A + junction no longer forms where streets laid on newly bought ground meet the T of a join along the old cut (PX1).
Instead, the newest arm that can go without parting the streets is stopped a plot short. PlanCheck's new fixture breaks the plan
in 36 of 76 cuts without this, and holds in all 76 with it. The industry ring (CL6) no longer shows on the playtest's default
path (industry 2.78 km from the founding site against the homes' 3.92). Seed 1's ring is measured and goes back to the queue as
CL7: a new cell goes to the works that bought its ground, while the homes already wait at the edge. MapCheck 1's road at month
61 is the renderer's stale tile, FB9's DM3-R. Nothing in the model reads the map, and the playtest's trace is unchanged.

### 0.9.136 — FB3, reloads that read as they were saved — 2026-11-17, ready, see docs/queue/FB3-notes.md
A loaded city now reads as it was saved in four more places. The shops' want and means are put back always, zeros too: a city saved in its
second month, when its shops want nothing, came back wanting what the load's rebuild struck (0.0625; MoneyDatesCheck). An older save's
contracts on site are read after the load strikes the builders' wages, not at the founding ladder before it, so a House either side of the
rental rebate's line gets the loaded city's share (.0000625 against 0; InvestCheck green, a premise line that the line lies between). The
draws made between the presses cross a save, so a hand order keeps its seller's row; the month closes its own before its autosave, which a
load would otherwise fill twice. The hot money's peaks cross a save, so the Trade card's "the most that was ever here" is the city's.
Groceries, housing, luxury and meals now begin each month's trades afresh, where they grew for the city's whole life. ReloadCheck causes the
stop, the hand order and the limestone carry no checkpoint reaches, asks that its skips had an outbreak and a sick month, and loads the
month-end autosave; SaveFileCheck places the hot money by name (HZ1). No save format bump; the playtest's trace is unchanged.

### 0.9.135 — AQ1, A3's one seed on GW1: the bust — 2026-11-17, ready, see docs/queue/AQ1-notes.md
GW1's seed-2 bust is off main's path, but its cause is on it: a price taker with no demand reading (Business
Services, Automotive, Manufacturing) held all its plant through years of losses the bank's shortfall desk lent it,
then, refused, sold a quarter of its biggest holding a month (on 0.9.132's AUTO2 seed 2, 6,000 posts in a year and
8% to 38% out of work). Such a sector (`Sector.bleedsWhileLent()`) now sells while the desk still lends it (its own
cash is not a lender), once its plant has run at an operating loss `DISTRESS_LOSS_MONTHS` running (a new saved
streak, old metal left out): a `BusinessInvestment.BLEED_MONTHS`-th of its biggest holding a month. A loss of interest
alone holds; overdrawn with no lender the quarter stands. Ensemble 23/26, hard 10/10, SHOCK K2 now passes; on AUTO2
the largest ten-month rise in out of work is at most 15 points (nine seeds at 20-26 on 0.9.134), 41 months over 20%
against 264. New: `DistressBleedCheck`. RN1-A closed: A3's one-month red, accepted at 0.9.63, passes on 0.9.132.
At the gate five lines pass by name: LandmassCheck 12 and CopperRefiningCheck (f), red on main in full (FF1); seed
1's industry ring (FB5); PriceLevelCheck 10's town past its horizon (HP1); PopulationCheck's fill (MR1, ★).

### 0.9.134 — OX1, the orphans behind a wave that ends at once — 2026-11-17, ready, see docs/queue/OX1-notes.md
An adult back in work, or back from a course, now brings home the children who went out with them: the builder places them after last month's kept
households and before the city's pool, by its own order and half a shape (`FamilyModel.SHAPE_TAKE`, the bare .5 named), pass after pass, until every
one is in a household with the adults who came back, never more of them than the families' own adults grew by (an
adult who left the city or went to prison left the out of work without coming home). They used to come back as loose children, the half a shape left one in seven over, and the
households' memory kept them waiting for months: a fifth of 6,000 adults back at once left 67.7 orphans that month against a twin's 6.6, nine months
to fall back (DeathRecordCheck's new section 4; now 5.26 against 6.58). In the default playtest adults came home in 838 of 2,400 months and 62,000
children with them. DeathRecordCheck's played town (28.2 orphans against its twin's 27.1 on 0.9.131) is green. Its m60 twin line is
re-filed to OX2: that town's wave ends two months before its twin's, and the arrivals behind it bring the builder's ordinary orphans sooner. Nothing
new is saved. The playtest's path moves from month 14.

### 0.9.133 — R6b, Research: the near-future rows — 2026-11-17, ready, see docs/queue/R6b-notes.md
The near future's first rows, each with what it gives. `research.json` learns `projected` and `window`, held to
`ResearchCatalog.HISTORY_ENDS` (November 2026), and a projected row says so wherever its date shows: the inbox,
the research screen's dots, rows and flags, the build card's origin. A city founded today's way never knows a row
from `NEAR_FUTURE` (January 2025) on, so the default playtest is unchanged to the bit. A city founded the 1900 way
gets **FE1**, the driverless truck: a kit at the Truck Depot, a truck working 20 hours, not one 10-hour shift, with
a tenth of a post watching it (both estimates). **FE2** is the Sulphide Leach & SX-EW Plant (153): cathode from a
sulphide field at 85%, no smelter. **FE4** is the Hydrogen Steel Works (154, projected 2028): pellets and 3.48 MWh a
tonne into steel, paying where it replaces imported steel on cheap power. Saves go to format 55, and the oldest
loadable with them: a format-54 save holds no count of the depots' kits unfitted, which would read as fitted. New:
`DriverlessTruckCheck`, `SulphideLeachCheck`, `HydrogenSteelCheck`, `ResearchCheck` 11-13. FE3, FE5, FE6, FM1
and FM2 wait for their batches.

### 0.9.132 — TQ1, the staffing gate's tie rule — 2026-11-17, ready, see docs/queue/TQ1-notes.md
A planner whose buildings the staffing gate refused hands one hold to the wage (LD1), the refusal nearest to
passing, and in a city with no spare the refused templates tie exactly (GW1's snapped share). Each of thirteen
planners broke the tie by the order its buildings are listed in: in main's default playtest a tie decided 638 of
3,502 holds, mostly in the founding, and a Builders' Yard's 20 posts were priced, never the Construction Depot's 50.
The thirteen keep their hold in one place now (`Sector.Staffing.held()`), and a tie is shared: each tied building
asks for its part of its posts, so list order decides nothing (StaffingTieCheck, red on main's rule). No save field,
no format bump. The path moves from month 4. Its two findings, households with no home in the ensemble's seed 0 (once,
month 182) and in the default playtest (months 692-745), pass by name with FB11: Real Estate held for land while
nothing buys ground. In same-state probes main's rule stalls alike (the playtest's from 560 on; seed 0's, from
month 2, is the same city just under the watch's line); the escape is a works order buying ground it does not use.

### 0.9.131 — FB2, the kept screens' geometry and retention — 2026-11-17, ready, see docs/queue/FB2-notes.md
The kept screens read the same as screens built new whatever the played city does, and each repair is caused by the states that need it (KeptCheck 103, 25 lines: each repair's lines red by hand on the old classes, none now).
The buyback ladder is drawn from what it reads of a quote, as written and at a quarter pixel, so faces moving by 1.4e-8 of themselves no longer draw it again (KL1). The header's hidden wordings and
sparkline stand where a tile built new leaves them (the RATE tile's "D$1,000,000,000.00 per US$": 18 states), a bar's tick with no name has no label on it (Your rate's dial: 0 x 20 against 0 x 13), and
Partners' buyer-entry triangles stand at their own points, not moved by a fractional layout offset (62 pixels at the finding, 0 now); Search's empty price and held words are FP1's scopes, now asserted. The Government
Overview's lines that leave and come back (a tax's slice and its key row, a bridge's step, the arrears) are parked, off the page, by the new Kept.parkedScope() and return with no node made (38 nodes before, 0 now);
the busiest month of a path whose first draw made 400 nodes reads 34, not 45, and a line's first appearance still makes its nodes. Two entries are not mended and are filed: the Wood Products Residues Text (KRT1: 0 differ over 120 months
and on KS1's own classes) and the Borrow page's ladder card coming and going with the quote (FB6's KBF1 family). Screens only: the playtest does not move.

### FB1 — three fixtures that read the city's path — 2026-11-16, ready, no tag (harness)
Two fixtures that read where the played city's path happens to stand now cause their own conditions; the model and the playtest are main's.
FoodProcessingCheck 5's Meat Works bet read the lived-in city's wages, exchange rate, demand and rate: its two profit sums stood at $-244 / $-595 on main
(green by a sign, printed Infinityx), $261 / $-156 on CU2's path and $1,255 / $679 on BS1's. It sets the world band, the founding ladder, nameplate and no city
demand itself and asserts them: $296 on a herd against $-108 on a ship's meat on main, CU2 and TQ1. HealthCheck's poor city at three prices never had a household
between one bill and fifteen (x1 and x15 served 83.1% alike), so its claims compared the twins' noise: betweenTheBills() puts the cells short of a basket at the
geometric middle of the two bills and keepBedsAhead() holds a clinic place for every person (CU2's twins outgrew 30,000). The dear twin turns away 15 points of the
care the founding fee serves (100.0% against 85.1%), buries 14.6 a year per 1,000 against 9.4, its old 91.5 against 48.5, and the three played claims are hard
again. MQ1 is not mended: the index never steadies at the founding's own dial (month 97 on main and TQ1, not in 90 months on CU2) and the late rows' noise on a
steady window is 0.64-0.95 points, over the 0.650 allowance; it stays queued with the evidence. FoodProcessingCheck's known red is gone.

### 0.9.130 — CU2, World prices chained — 2026-11-16, ready, see docs/queue/CU2-notes.md
The world market's January is chained (WorldChain, forty rows from buildings.json): a made good is the cheapest
maker's landed cost of its inputs plus its own part, so rod follows its cathode and wire its rod; a root is
anchored on its reference band; the copper charge is money on Nations' own swing (the record, ★4, waits on Jerus
as WP1-C). Seed 1 stands no Rod Mill (main's 363), seed 0 four Wire & Cable Works (main's 61); at 2100 DR Congo's
terms of trade are +0.07 (main's -0.44). Checks: WorldMarketCheck's chain, recipe, guard and charge;
CopperRefiningCheck 10-11; HistoryCheck 7, the history's six-figure prices written at today's prices (15% off the
file). Ensemble: M1 passes; F1's one finding (SHOCK seed 13, up to 174 households with no home in months 738-776)
is the bank's leverage ratio refusing the landlords' mortgages for 70 months, main's capital rule on CU2's path,
passed by name with MC1 queued; AUTO2 A3, ZERO_HOT H2 and SHOCK K2 changed, information only. A young town on
CU2's prices can now lose its bank to an over-estimated first works until OE1 (YoungBankCheck 2, named). Saves:
format 54, the floor with it.

### DQ1 — Young towns borrow ahead of their people and default — 2026-11-16, ready, no tag (harness)
Measured first: the AUTO2 bank's months under its minimum to m600 are 2 [0-17] on 0.9.128, 23 of their 65 in
write-off spells, six of those a young town's lone Fabrication Shop sold empty (86-100% of its loan written off,
a quarter priced). Four ways of holding or pricing a lone plant's loan at the bank were measured; none is taken.
Weighed, it froze the young bank; held in the project room or priced, it halved or stalled the towns; kept in the
bank's own target, it was lent on (120 months under, write-offs +37%). The miss is the order's estimate (a Lime
Kiln weighed at an operating rate of 0.97 ran at 0.52-0.61), queued as OE1 after SQ1. YoungBankCheck runs
BankCheck 19's town held nowhere: the kiln's default puts its bank at 0.7%, never in resolution. Holds released:
BankCheck 19's four, SaveFileCheck's year, CurveCheck 5's run-on, PolicyPreviewCheck's Cement and Heavy Industry,
BondCheck 7c; HoldersCheck's two, the steep city's and Freight kept, each tried. The model and trace are main's.

### 0.9.129 — SQ1, a building stack past 2^31 — 2026-11-16, ready, see docs/queue/SQ1-notes.md
A building type's units merge into one stack, and the stack kept its quantity, its on-site count and its unfitted
counts in an int: a ten-billion city housed in Houses holds about 2e9 of them, past an int's 2,147,483,647, and
ScaleCheck's copy did not load where a stack times K passed it (found by ST3). The counts are a long now: the stack,
BuildingManager's sums, orders and retirements, the advisor's plan maps of buildings, and the saved arrays
(DataSave's buildings and underConstructionById, the unfitted counts); an old save's int reads into a long, so
there is no format bump. A stack driven past 2^31 by orders and by ScaleCheck.scale() reads back whole through the
save and the load, and its homes, posts and places are its quantity times the template's (BuildingStackCheck, red on
main's int). Below the ceiling nothing moves: the default playtest's eight trace files are main's, byte for byte.

### R6-G — the catalogue's years 1996-2024, a study — 2026-11-16, ready, no tag (docs)
`docs/studies/research-1996-2024.md`: the research catalogue's rows between the online shop (B8, 1995) and the
near future, as research-1900 was for 1900-1950. Thirty rows of fifty-seven subjects gathered, each a first
commercial use with its date, a measured effect and a source that could be read: twelve engineering (GM crops to
the electric long-haul truck), twelve medicine (PCV7 to the RSV vaccine), two business and four law, on Canada's
dates. Thirteen have something in the game today and are queued as R6e (eight engineering rows) and R6f (five
medicine, business and law rows); the other seventeen wait on MED1, PW2 or PW3, a storage batch, HO4, HT1 and
FM1's batch (R6-G-P). Most of the period's medicine acts on causes the game stops counting in 1980. Six calls,
each recommended (R6-G-K). Docs only: no row in research.json, and the trace is main's. See
docs/queue/R6-G-notes.md.

### 0.9.128 — LF1b, the cells' share trades with the world, in the financial account — 2026-11-16, ready, see docs/queue/LF1b-notes.md
The households' cells selling shares to the world and buying them from it are declared to the money audit as the
cells' bonds have been: a sale abroad a financial inflow into their savings, a purchase a financial outflow out of
them, each a pair the cash identity cancels (`+ shares HouseholdsSoldAbroad` with its DOMESTIC half, and the
purchase the other way). The balance of payments' financial account held the cells' bonds and left out their shares;
it holds both, so the exchange rate reads them. In the default playtest the cells sold shares abroad in 968 months,
21% of the financial inflow in months 401-800, so the currency and the trace move; ShortSellingCheck causes the trade
in a real month and reads the lines.

### RE3 — the landlords' payroll with the rent: the trap is gone on main — 2026-11-16, ready, no tag (docs)
RE1's probe on main 0.9.126, eight AUTO2 runs (seeds 1, 3, 11 and 13, with and without the data files): RE2's trap is
gone. Seed 3 unnamed, the brief's fixture, has no loss month and no down-payment hold over two months (RE2's model: 125
and 59 in a row). Seeds 3 and 11 unnamed stand at 25,000-33,000 for over 1,000 months, held by jobs: no works pays and
the landlords are rich. Seed 13 named comes nearest: a jobs-led fall, 25 loss months, then a 35-month hold. The call:
no code; the ensemble keeps watching the trap (RE1-T's way (d)), and a study of the jobs-held towns waits on Jerus
(RE3-J). Docs only; the trace is main's. See docs/queue/RE3-notes.md.

### 0.9.127 — R2f, Research: the medical rows — 2026-11-16, ready, see docs/queue/R2f-notes.md
The catalogue's sixteen medical rows now act in a city founded the 1900 way (research-design Q17). A row found here
before the world brings its step on a cause of death forward by the months it was ahead: milk and streptomycin on TB,
the diphtheria toxoid on the childhood outbreaks, sulfa on pneumonia and mothers, penicillin on mothers. A city that
finds nothing dies on history's path as before. Until a row is known its constant is the one before it: general care
cures less before penicillin and the four rows that shorten a stay (76.5% of the fully served a month until 1943,
against today's 90%), the sick of a year or more recover at 62% of the rate before the TB drugs, and the served long
sick die 18% more often before the breathing machine. Insulin, the polio vaccine, dialysis and angioplasty have nothing
in the game to act on and wait for a health study; the X-ray and the antitoxin predate 1900. A city founded the
default way, and the playtest, are unchanged. MedicineCheck proves each row.

### R6-T — the speculative tier 2030-2060, a study — 2026-11-16, ready, no tag (docs)
`docs/studies/research-speculative.md`: the research catalogue past the evidence (Jerus, 2026-11-09: "Keep to
2060"), each row on a builder's, a government's or a trial's own target for its date and its effect, projected
and held in R6b's window. Eight rows, all 2030-2035: the tuberculosis vaccine, the sodium reactor with heat
storage, driverless field work, the 30% tandem module, electrolysis at 46 kWh a kilogram, the fusion plant,
superhot rock geothermal and power from orbit. The record runs out about 2035, and business and law give no row.
The slip allowance is staged by what had been shown: +1 being built, +3 shown but not building, +5 with the
deciding test unread. Four calls, each recommended (R6-T-K); R6d queued for FE8 and FE10; the other six rows wait
on PW2-PW4, FE3's batch and R2f (R6-T-P). Docs only: no row in research.json, and the trace is main's. See
docs/queue/R6-T-notes.md.

### 0.9.126 — R1d, Research: the 1900 city switched on, with R0d's 1901 wages — 2026-11-16, ready, see docs/queue/R1d-notes.md
The founding screen offers a 1900 city beside "All fitted", and opens on All fitted: research known as of 1900, the known
equipment unfitted, 1901's wages, the dated arrivals, basket, money and licences. The playtest plays it under
-Dplaytest.founded=1900, and there it stalls (472 people at month 60 and 159 at month 900, against today's city's 1,674
and 23,180): R1g makes it grow before the screen and the playtest switch to it. A 1900 game's rule waits for the
central bank (March 1935) and takes the dial then, unless the hand took the Advance Rate first. A works' steam share
runs through a brownout, and the grid's readers value only the electric share. A building scrapped while its fitting
is on site cancels only a job left with nothing to fit, with no refund; the builders are credited what was paid; a
fitting carries the builders' sales tax and the owner's credit share; lead times count the fitting points. The electric
drive takes 1 point plus 10 a tonne to fit; the tractor's gain counts the horses' feed and hands; carters hire their
teams, $300 of 1900 money over 120 months.

### 0.9.125 — LF1c, LF1's review follow-ups (the short's lending fee) — 2026-11-16, ready, see docs/queue/LF1c-notes.md
The Fund screen says what its record holds: a month's lending fees read "Lending fees from the world on the shares
lent to a short in N companies" (the row's kind, LENDING_FEE, was on the screen), a company's shares written off with
it read "its shares gone with the company" (they said a bond's "its face gone"), and the income card and a market-book
share lot's page say their income is dividends, coupons and lending fees. The exchange's cancelling of a company with
no shares in issue and a short open declares what it takes across the border to the audit as two valuation pairs, at
the month-end quote: the world's own shares, wiped for nothing (`+ desk WorldSharesWiped`, in the city's favour, as a
bank resolution's owners wiped abroad), and the world's short closed for nothing (`- desk ShortClosedForNothing`,
against it), so ForeignAccounts' forgiven counts them and the month still foots; the Trade screen's valuation words
take the sign. ShortSellingCheck 8 follows the month's order. No short opens in a real run: the default trace is unchanged.

### OL1 — one long-lived orchestrator — 2026-11-16, ready, no tag (process), see docs/queue/OL1-notes.md
`docs/orchestrator.md`, "The day", says the orchestrator is one session from the
app environment "CBS orchestrator" that compacts in place (window 300000, hooks
under `CBS_ORCHESTRATOR=1`, the PC hand-off note put back after each compaction),
replaced only on a failed turn, a compaction that lost something, a start above
~115k or Jerus's word; the daily hand-over is one sentence. The check-in and
wait lines no longer say each orchestrator or each day. CLAUDE.md and
`docs/batch.md` already said all they should: no change. 15 lines added, 14
removed.

### CD9b — CD9's review follow-ups (the foreign debt's) — 2026-11-16, ready, no tag (harness), see docs/queue/CD9b-notes.md
Debt.effectiveRateOf's javadoc now says what getYieldToMaturity() does since CD9
(its bracket split at a price equal to the payments' total). CurrencyCheck's two
extreme-rate sections no longer build a bare ledger and assert revalueForeign's own
formula back: they drive a real city's ledger through the extreme rate and assert the
booked exchange line CD7 keeps (NationalAccounts' debtExchangeGain), red when the
revaluation is skipped. No game or save format change.

### SR1 — A city stocked complete in bulk reloads with its cash drifting — 2026-11-16, ready, no tag (harness), see docs/queue/SR1-notes.md
The bulk-stocked causes-of-death fixture now plays beside its reload at
months 3, 12 and 60, and through January–March 1919 alongside the existing
playtest-founded twin, comparing cash, every audit pool and the full death
and sickness state to the bit. Its original cash drift is reproduced on
R0g's model and traced to unallocated fixture ground being reconstructed
on load; AW2 already saved the live land ledger and cured it. The fixture
is kept unchanged and founded()'s comment now tells that history. No game
or save format changes.

### 0.9.124 — FA1, frontage avenues beside diagonal highways — 2026-11-16, ready, see docs/queue/FA1-notes.md
Diagonal highways gain a frontage avenue just outside each verge, using the
avenue planner with separate origins and dated highway plots. New cells
build along them; existing cells retain their grid and standing buildings,
and frontage uses only available plots that keep junction spacing. Streets
still pass beneath the highway. The painter keeps both strokes and their
width where avenues cross, including across tile edges. PlanCheck and
MapCheck guard strip use, both headings, late-city use against main, retained
grid and boxes, the junction floor and the new crossings. The launcher dry
run passed and the eight traces match main's. Map only; no model or save-format change.

### 0.9.123 — R2e, Research: the 1951-2000 entries undone — 2026-11-16, ready, see docs/queue/R2e-notes.md
The postwar engineering and business catalogue now removes 27 sourced changes
from unfitted templates, with independent fitting, saved process decisions and
exact modern destination figures. Completion fitting selects one paying
equipment set; refits value one count over the rounded fleet.
Zeolite composes with catalytic cracking,
keeping the thermal process and dispatched-feed licence charges consistent.
Panel Mill opens through E19 in 1981 on FPL-GTR-59; Wood Pellet Mill through
E20 at retained 1970, explicitly undated within FPL-RP-656's 1970s.
The eight default traces match main byte for byte. Source, estimates and
verification evidence are recorded in the batch notes.

### 0.9.122 — PD1b, PD1's review follow-ups (the drivers' petrol, OilCheck 20) — 2026-11-16, ready, see docs/queue/PD1b-notes.md

OilCheck reads rebuilt shopping and fuel before the saved household statement
overwrites them, and a missing-petrol control proves the comparison detects a
mismatch. Its footing includes the homes' lamp oil and coal, exercised with a
nonzero bill. Game's comment explains the saved Motoring bill's month offset;
the model and the month's order are unchanged.
The normal launcher dry run passed (exit 0; --pick exit 3, known reds only).
All eight default trace CSVs match R0h's reference byte for byte.

### 0.9.121 — R0h, The 1918 influenza's sick counted once — 2026-11-15, ready, see docs/queue/R0h-notes.md
The influenza's acute sick now stay beside the long-sickness ring, so they are
counted in People's sick by age and Services' youngest sick bar while only the
influenza's own cause books their deaths. The acute shares cross saves by age
band; an older save without them loads none. Unit, save/load and read fixtures
cover the split, and September 1918 twins prove the January-April 1919 excess
ring deaths are zero after their measured chronic drift.

### 0.9.120 — BK2b, BK2's review follow-ups (each holder's own discount) — 2026-11-15, ready, see docs/queue/BK2b-notes.md
A partial buyback taking all but rounding-level face now takes the seller's whole unearned discount, as a transfer already does, leaving no discount dust on no face. HoldersCheck causes the ulp-short case for every seller at two price levels and covers the existing retained loss when the bank pays a premium beyond its own discount. The reopening comment now describes each holder keeping its own discount until settlement. HoldersCheck and BuybackCheck pass. The fresh-clone merge dry run is green (launcher exit 0; suite exit 3, known reds only); the default playtest trace is unchanged.

### ER1 — Rotterdam's land buyer and the shifted growth hold — 2026-11-15, ready, no tag (harness), see docs/queue/ER1-notes.md
On 0.9.117, standard Rotterdam and default cities finish 4,000 months with no
findings. Rotterdam's old twelve-thousand episode has shifted: 13,575 offered
jobs hold for 784 months while its plots remain full and builders have no queue.
Recorded hunger is predominantly priced out, rather than unfilled grocery orders.
A played-state cash-only twin stays held; the same cash plus a real land purchase
opens a Fabrication Works. ER1Check causes the land/cash condition and releases
the same private job order after annexation in about two seconds. No model code changes.
The merged 0.9.119 launcher gate has only main's known reds; its kept run is recorded.

### 0.9.119 — KP2c, The kept screens' sweep, the rest — 2026-11-15, ready, see docs/queue/KP2c-notes.md
Kept redraws retain mouse handlers, sparkline transparency and unchanged
disabled state, column and row constraints, preferred sizes and margins. Services and Infrastructure write each door's
complete style once, and the scrolling page keeps its padding. A slider
keeps the player's press through greying, ungreying and a draw's temporary
reparenting, while release elsewhere still lets it go. The vitals bar
finishes cells supplied by other makers. The sweep counts every kept
screen and the formerly invisible layout requests; comparison roots,
retired picture counters and no-stage scene dirty lists are released.

### 0.9.118 — R2d, The 1900-1950 entries undone — 2026-11-15, ready, see docs/queue/R2d-notes.md
A city founded the 1900 way now runs sourced pre-entry figures, with
independent changes that compose beside process recipes and fitted equipment.
Thirty-six undos cover twenty-eight templates; cards, margins, research rows
and refinery ribbons read the actual process. Patent rents use the actual
goods and rail invoices, with saved bills through demolition and settlement.
Fixtures cross each entry's month, fit pieces in either order, and exercise
real construction, refitting, extraction, fuel and cracking. All eight default
traces are unchanged. The notes name every estimate and the sourcing gaps
left for Jerus.

### 0.9.117 — XR7, The world's pegs overshoot both ways, and the hold capped — 2026-11-15, ready, see docs/queue/XR7-notes.md
World pegs now land past their shadow on either side through the city's existing
OVERSHOOT dial. A chosen peg breaks before a month's purchase exceeds a year's
GDP; a band gives way for that month at the same bound, avoiding the hold's
exponential bill after deep devaluations. Nonzero peg support is checked through
DataSave JSON, the real load path and next-month settlement, with money audit
tolerances unchanged. Signed-break, boundary and save fixtures pass.
The 80-run ensemble passes M1/F1 in all five policies; its only changed verdict
is informational ZERO_HOT T2, FAIL to PASS against RT2's newer baseline.
The retained full-suite check has only main's known reds and is approved for reuse.

### 0.9.116 — FP1, The fund's long lists a page at a time — 2026-11-15, ready, see docs/queue/FP1-notes.md
The fund's Search shows forty results at first, with Show more adding forty
and stating how many remain. Typing or choosing a chip starts it again.
Search keeps its row nodes when the first page changes securities.
Activity keeps its latest twelve months open and each earlier calendar year
behind a fold, with its recorded month count and net realized gains plus
income supplied by FundView. KeptCheck exercises paging, year folds and
the ledger totals, with the Fund redraw budget remeasured in five runs.
Search also repairs BF1-K's stale empty price/held glyph bounds. Its Partners
triangle finding remains with BF1-K.

### 0.9.115 — UP6b, The autosave: UP6 review follow-ups — 2026-11-15, ready, see docs/queue/UP6b-notes.md
Every autosave path now shares the skip's completion guard, preserving its return point after a month throws until load or new city, including close, Quit and Simulate more. The failure page, inbox and Quit explain when autosaves are off and how loading restores them. Autosave notices name the saved job's month even when reported later, and describe the possible mismatch between an older save and newer history after a failed write. The last-save-result comment distinguishes synchronous saves from reported background results. Scratch-folder SaveSlotCheck fixtures cause the failed skip, late report and mismatched files and verify background result reporting.

### CB2 — The central bank and monetary checks re-measured — 2026-11-15, ready, no tag (harness), see docs/queue/CB2-notes.md
CentralBankCheck measures 24 founding shapes instead of 12; all hold on
RT2 main, including seven starting under the target. Its three-in-four share
stays, now needing 18 cities, and its negative fixture still tests both sides.
MonetaryCheck's one-month timing differences now peak at 0.322 points, so its
allowance becomes 0.65, about twice that reading; the one-point transmission
floor stays. Six months of policy delay misses the premise, five does not.
PO1's observations and hard laws are unchanged. No game code changes.

### 0.9.114 — R2c, Licence fees on the current account — 2026-11-15, ready, see docs/queue/R2c-notes.md
In a city founded the 1900 way, private firms pay 25% of the positive gain from
a patented discovery imported from the world until twenty years after history's
date. Local discoveries and unpatented entries are free. IP charges leave the
firm's accounts as imported services in the same month's money audit and
foreign current account. Production's bill is saved for the next strike,
including last-term production paid after expiry; saved statements and
monthly history retain paid and accrued flows. Saved per-building amounts
keep standing planner costs identical through a load.
Planners and fitting compare gains less the licence fee. Positive-payment,
expiry, exemption, equal-gain ranking and nonzero save/read fixtures cover it.

### 0.9.113 — RT2, The other buildings counted in their sector retirement measure — 2026-11-15, ready, see docs/queue/RT2-notes.md
FoodIndustry counts baked outputs per mill in heads, worked-out CoalMining
counts raw mine nameplate, and Freight compares offered tonnes with
standing track. Freight limits a spare sale to preserve operating headroom,
including station room for goods that bulk sidings cannot handle.
Each sector has a fixture that fails before its repair. Played fixtures
keep their cities, premises and assertions through month re-picks.
The full 199-harness merge dry run is green with known reds only.
All 80 final-model ensemble runs complete; M1 and F1 pass against EN2.
ZERO_HOT T2's informational regression and H2's vacuity are recorded.

### KD1 — The suite memory guard by free GB, and the ensemble names its data — 2026-11-15, ready, no tag (process), see docs/queue/KD1-notes.md
Soft suite starts reserve commitment for running growth and another 2.5 GiB
harness, require 4 GiB available RAM and CPU below 80% over six seconds,
and report each limiting resource. Injected fixtures prove admission and
holds, including CPU crossing its ceiling during a slow memory probe.
Worktree ensembles discover both data files and record their snapshot's
inputs. EN2's baseline completed 80/80 runs, with all 10 hard criteria passing.

### 0.9.112 — R2b, Buildings on history's dates — 2026-11-15, ready, see docs/queue/R2b-notes.md
A city founded the 1900 way offers planners, city works and berths only buildings known on history's date or discovered locally; direct city and private orders refuse unknown buildings before spending or drawing materials. The refinery's dated cracking and upgrading units wait for their discoveries. Default-founded cities keep every candidate. ResearchCheck causes the planner, works, berth and direct-order cases and holds their date boundaries.

### 0.9.111 — R0f, Money on Canada's dates — 2026-11-15, ready, see docs/queue/R0f-notes.md
Cities founded the 1900 way follow Canada's dated money: reserves hold the dollar at par until August 1914 and again from July 1926 to September 1931; exhaustion ends a gold episode early and survives a save. Interest follows the world on gold, the government's Advance Rate opens in August 1914, and the Bank of Canada opens the rest of Money in March 1935. Dates cannot be discovered early. Default founding retains its existing Money mechanics. Save format and oldest readable format rise to 53, because older unfitted cities had a different monetary contract. Founded-city, save and read checks cover the dates and the remembered exit.

### 0.9.110 — RT1b, RT1 money review follow-ups — 2026-11-15, ready, see docs/queue/RT1b-notes.md
The sectors' and households' paper ledgers use the paper's relative rounding
rule, so full principal payments, buybacks and central-bank purchases leave
no ulp-sized holding. HoldersCheck causes each old remainder, tests both price
levels, preserves partial holdings and cash, and measures the real firm-paper
desk against the bank's independently recorded book; a broken split fails.

### 0.9.109 — CM1b, The replay loaded move, the review follow-ups — 2026-11-15, ready, see docs/queue/CM1b-notes.md
Replay camera moves release their stored pictures, pins and prepared months immediately when stopped while Ready, and restore their starting view if their map closes during loading. Loads remember every missing kind, stop retrying failed jobs, and refuse at a stated overall limit. Their memory budget measures growth from the starting heap, with at most one collection per load. Keys are consumed during loading, and ReplayCheck closes its replay and unregisters both map pumps before its timing section. CM2's prepared maps and ordinary game behavior are preserved.

### 0.9.108 — LD3, LD2's wage on in every harness — 2026-11-14, ready, see docs/queue/LD3-notes.md
Every harness now uses LD2's wage and the temporary carryKeptOut switch is
removed. HoldersCheck asserts that its loaded twin keeps the fixture's Heavy
Industry hold, the cause of LD2's original settlement gap. The auto-builder's
post-load orders, steep curve and pegged purchase have hard fixture laws.
DeathRecordCheck measures the layoff against the same-month open twin over
two years, with its existing OX1 rehire finding retained separately.

### 0.9.107 — CM2, the replay's loaded move on the globe — 2026-11-14, ready, see docs/queue/CM2-notes.md
Loaded replay moves now ask and draw ground charts across the whole visible globe disc in GROUND, removing coarse
planet-picture patches: the seven-move probe at 1920 × 1080 reports no unpainted frames, worker asks or picture evictions.
Glides across months retain their decoded maps and already-loaded land contexts during loading; M6's worst frame gap fell
from 180.5 ms to 49.2 ms in the matched fully off-screen probe.
Full-resolution moving globes were measured and lost frames, so half resolution is retained.
Leaving replay releases the loaded move and its retained contexts immediately. ReplayCheck covers the real chart range,
a recorded land purchase, ownership and playback without the month file; GlobeCheck preserves ordinary coverage. The normal
game is unchanged. See the notes for measurements and validation.

### 0.9.106 — QB1, The test player borrows at the quoted rate — 2026-11-14, ready, see docs/queue/QB1-notes.md
The test player compares the home and dollar quotes for its actual sale by
default, so a low foreign rate before the sale cannot choose an expensive
dollar bond. `-Dplaytest.quotedBorrowing=false` retains the previous path for
comparison. ScaleCheck copies its growing town at month 225 with its original
premises and tolerances. KeptCheck selects live paper for each debt-picture
watch and verifies it lasts through the unchanged six-month laws.
The 80-run ensemble passes all 10 M1/F1 criteria (22/26 overall); ZERO_SLACK's
population criterion is informational. Checks and gate details are in the notes.

### 0.9.105 — WN5d, The hover's quote: five findings of WN5b's review — 2026-11-14, ready, see docs/queue/WN5d-notes.md
The hover retains its previous price while this month's quote runs, and a measurement that spans months is priced on FX in the current month. Pointer changes cancel obsolete quotes between tiles and seller rows, and first-map adoption re-asks a stationary hover. RuntimeException and Error always hand their requests back, with a separate failure line and timed retry. Large low-priority ground counts use their own two-worker low-priority pool. Fixtures reproduce all five review findings before their mends and hold the quote lifecycle and owner-thread frame budget.

### 0.9.104 — HW1, The auto city builds its works when they are needed — 2026-11-14, ready, see docs/queue/HW1-notes.md
Essential works target full useful service plus the player's reserve, without their payback veto or twelve-
month cap. Cards and automatic orders share counts, opening projections and twenty-year maintained-service
values on one calendar. Plans include initial and later works, actual-use owned ground, parcel cash, quoted
financing, filled-post running, physical output losses prevented and returned payroll taxes. Road wear and
capped sickness enter the sum. Current losses rank shortages and protect funding. Prospective crew quotes
preserve an unserved essential's saved completion through reserve orders, including newly promoted builders-
first depots. Expired promises trigger fresh work, and faster alternatives advance recovery. Hard laws for
funded asks, service recovery, monthly links, eligibility and actual orders remain. Notes record final service
spells, plant choices and ensemble verdicts.

### 0.9.103 — WN5c, A picked block priced off the screen's thread — 2026-11-14, ready, see docs/queue/WN5c-notes.md
Picked blocks are measured on a copied land office away from the screen thread; the card says the price is coming and allows closing while it waits. Seller and landmass geometry is retained, so the month prices picks immediately at its current factors without repeating either plot walk. Results from changed ground, changed links, cancelled or superseded picks are rejected on the screen thread. LandNationsCheck measures clicks by level and 1/10/50 monthly picks at Windsor and the Strait and holds exact prices, current-month delivery and worker ownership.

### 0.9.102 — BF1, The hands-off bank fails on the sawmills — 2026-11-14, ready, see docs/queue/BF1-notes.md
Processing mills sell stored output to the world after local buyers.
Retirement repays loans and resolves debt left on an empty borrower;
perishable stock leaves the books, while retained oil covers its claim
at net export proceeds before a haircut. Projects and bank bond purchases
share capital room, with pending loans counted once when they settle.
Insured mortgages keep their zero risk weight and finite leverage limit.
Order books find crossings across overlapping rounding bands; money floors
follow the unit. BankFailureCheck causes the faults and audits all 120
months of 24 hands-off Random cities. The apparent share loss was a
consolidation; SX1's wage-based split rule and the real-series law stay.

### 0.9.101 — SX1, The exchange's prices readable — 2026-11-14, ready, see docs/queue/SX1-notes.md
Shares now split above a quarter of the average monthly wage and consolidate
below a four-hundredth, with every holding, order and fund cost moving together
and charts kept per founding share. One shared formatter replaces percentages
above 1,000% with compound yearly growth over an observed span or a compact
multiple. Ordinary percentages keep their precision. Exact split, conservation,
wage-band, formatter and save/reload checks cover the change.
The 80-run ensemble passes money audit and findings; the full merged gate
has only the existing PlanCheck, KeptCheck and DeathRecordCheck reds.
Split-occurrence checks reject a no-split run and verify the audit in forty
actual split months of the played fixture.

### 0.9.100 — GD4, Gold mines by geology — 2026-11-14, ready, see docs/queue/GD4-notes.md
Gold fields follow geology, with declining grades at fixed ore throughput.
Gold Mining is the twenty-fifth sector and its Mine & Mill uses permanent
id 152, after the research labs. Bullion follows GoldPrice. Under Gold the
mint buys at its par, receives the metal and issues audited money when the
sale settles. New gold enters investment as valuables. Bullion quotes,
inventory and accepted offers survive a reload and currency reform.
The save format and load floor rise together for the wider land rows.

### GG1 — The new gate's gaps — 2026-11-13, ready, no tag (process), see docs/queue/GG1-notes.md

Versioned dry runs read provisional records without advertising readiness.
The builder and gate share retirement and explicit transfer of known reds,
and registry-only changes can reuse a kept run with a fresh judgment.
Missing queue titles come from the changelog heading; added source version
tokens, lost heading separators and reused batch IDs stop publication.
The batch guide records the contract; self-tests cover all seven gaps.

### PO1 — The path lines as nightly observations — 2026-11-13, ready, no tag (process), see docs/queue/PO1-notes.md
Played-path premises in 29 harnesses report OBSERVED and skip their dependent
laws. Reached laws retain their correctness verdicts, and shared helpers keep
unlisted callers hard. Nightly records each line's last hold and merge range.
Fifteen superseded repository known-red entries are retired. Review repairs
cover legacy log bytes, running-harness attribution, full price data, independent
maturity experiments, clock ownership and visible observation totals.
The full pick and fresh no-tag gate are green with known reds. Main's hard
section 63 fund-retention miss is traced and queued as KF63.

### EI1 — The ensemble's outcome criteria as information — 2026-11-13, ready, no tag (process), see docs/queue/EI1-notes.md

The ensemble gives every criterion a hard or info class. M1 (money audit) and F1 (findings) alone determine
its batch verdict. Every other criterion keeps its measurement, threshold and verdict as information,
beside the baseline's value and verdict, with changed verdicts called out. Old baselines remain readable.
The runner retains scored artifacts and returns 4 on a hard failure. Self-tests cover information failures
passing and audit/findings failures stopping in every policy. The batch and gate rules use the same split.

### HA1 — the gate's harnesses — 2026-11-13, ready, no tag (process), see docs/queue/HA1-notes.md
Harnesses start longest first from their last durations; soft runs skip
clock-only rounds. The gate's nightly tier runs when directly picked;
nightly reds use main's judge and name their merge range. Five merged fixture
groups keep their assertions. Dead old-format converters, ConversionCheck
and the listed run observations are removed. Current-format land repair
stays; damaged centres are refused before rebuild. Gate records retain the
reds of unrun harnesses. Allocated-land restoration stays AW2's.

### 0.9.99 — AW2, allocated land kept through a normal load — 2026-11-13, ready, see docs/queue/AW2-notes.md
Saves carry the live allocated-land counter and its building footprint, so an
ordinary load keeps the same free ground and construction behaviour while
allowing for later catalogue plot changes. Saves without the counter retain
the previous footprint reconstruction; explicit zero remains zero. SaveFileCheck
causes the WG2 fixture's land gap, changed plots and continued private/automatic
building with land purchases; LongPlaytest counts and traces ledger gaps.

### RT3 — the retirement count — 2026-11-12, ready, no tag (harness), see docs/queue/RT3-notes.md
LongPlaytest counts trailing sector-year windows in which retired buildings
take over one fifth of the sector's opening posts, with episodes by sector
and the largest share and month. It reads both retirement rules' actual
sales and excludes bank branches from Retail's count.
The picked check passed with recorded known reds, and all eight default
CSV traces match main byte-for-byte.

### 0.9.98 — AW1, The auto city always builds its works — 2026-11-12, ready, see docs/queue/AW1-notes.md
The standalone test city and monetary ensemble now start automatic building
with Build from cash anyway enabled, using the existing cash-funded works
and land-purchase path. A caused fixture checks power and streets ordered
with their ground beyond the debt limit. Monthly measurements count switch
inactivity, months over the limit with no order and essential services under a fifth
served. The 80-city ensemble scores 24/26 against 0.9.97's 23/26 and retains
every previous PASS. The normal-load allocation discrepancy is queued as AW2.

### 0.9.97 — GDP1, Works forecast their inputs at current prices — 2026-11-12, ready, see docs/queue/GDP1-notes.md
Works now cost their next run on the current world, exchange and freight band,
using the shared clearing calculation instead of the preceding month's price.
The common path covers flow goods, stockable output and captive inputs;
recorded trades and the inventory rule retain their own accounting periods.
Wire and rod fixtures cause a feed-price rise, refuse exports below input
cost, and retain real margins; processing and extraction fixtures prove
unsold inventory and its later export count once. The RT3 seed-11 replay's
month 902 GDP is positive and its money audits hold. The original negative-GDP
finding is unchanged. Full checks and ensemble evidence are in the notes.

### 0.9.96 — BS1, Bond settles to a fixed point, the bid tick and the buyback — 2026-11-12, ready, see docs/queue/BS1-notes.md

Corporate bond issues converge within 1e-14, and bond orders quote on a 1e-12 price tick, keeping the price-level and denomination twins equal within their bounds. Whole-piece buybacks take every offer in full, including typed faces within the quantity rounding, and cancel unpaid sales at their exact original proceeds. The bank offers its paid face, and cancelled proceeds leave its next settlement. The cancellation has its own legend and colour. Regressions cover typed faces, premium reopenings, curve consistency, the money audit and the bank's equity split through the following months. The ensemble scores 23/26. Jerus accepts A1's 10/16 against 13/16 seeds in band and FoodProcessingCheck's meat-bet line as path noise, with the latter's fixture repair queued as FPK1. KeptCheck's funding and household tooltip fixture transitions are traced and queued as KBF1 and KHT1.

### 0.9.95 — DM2, The wall ways dated in a journal in the map's sidecar — 2026-11-12, ready, see docs/queue/DM2-notes.md

The map remembers when each wall way was kept clear or released and dates resource-site and visual-
unit changes beside its runs. Replay moves only boxes intersected by new work or a new way,
preserving every other standing box. FORMAT 16 saves these journals, with older sidecars redrawn
canonically. Actual rail and yard cure, idle expiry and return, works arriving under existing boxes,
delayed views and save/load round trips are checked. The default model trace is unchanged and the
4,000-month layout watch passes.

### KS1 — KeptCheck's fixtures cause their conditions — 2026-11-12, ready, no tag (fixtures), see docs/queue/KS1-notes.md
KeptCheck supplies counted held works, chooses an expandable income note
when it opens it, settles an explicit holding payment for its clock
checks, and supplies durable paper for Spending's debt fold. Sector
reuse measurements hold plant investment while monthly figures move.
Borrow has a finite-bid city that proves clearing and short-sale asks.
The original node-share, fresh-page and animation assertions are kept.

### GR2 — known reds in the repository, and what runs where — 2026-11-12, ready, no tag (process), see docs/queue/GR2-notes.md

The repository holds 77 harness-scoped approval parts seeded from the LM1 and
PW1 gates. AllChecks, batch-check and ship share their judge, and ship files
new unrelated reds and retires the entries a batch mends. Shared-code picks
select ALL and changed harnesses select their borrowers. Gates select the
merge's coverage and retain full, partial and fast launcher evidence with its
generated indexes for reuse against current known reds. The repaired Ready flow and stable assertion labels pass the focused checks.
The accepted fresh-clone full run remains known-red only under the stricter list.

### GR1 — timing judged nightly, not at the gate — 2026-11-12, ready, no tag (process), see docs/queue/GR1-notes.md
The gate runs its suite with timing soft. Hard timing and paired rounds move to
nightly on main, with machine-local figures, loaded-run tracking, paired median
confirmation and first-parent merge attribution. The morning summary names a
confirmed slowdown's batch and version. First quiet figures establish a baseline.
The self-tests pass, including 116 ship cases and five-merge attribution. A full
fresh-clone dry run passed and the laptop nightly retained 151 timing figures.

### GF1 — the gate fails safe — 2026-11-12, ready, no tag (process), see docs/queue/GF1-notes.md
Fresh stage results and completion proofs prevent interrupted checks from publishing.
Main's publisher judges each merge. `--branch-gate` exercises the branch publisher
only with `--dry-run`. Real publication requires a live guardian and checks
cancellation before tagging and every push attempt, rolling back stopped commits
and tags. The launcher keeps timestamped logs, returns the publisher's status,
stops its process tree and reports actual ref changes and the stop cause.
AllChecks ends over-limit harnesses and descendants after 1,740 seconds, completing
KD1's child-JVM cleanup item. AGENTS routes Codex as a builder. Verified 141/141
publisher tests, 13/13 picker tests, `--pick` 0, accepted full dry run 0 and final development stop 130.

### 0.9.94 — LM1, the land office map: a compact start, one number an offer, the deposits zoomed out — 2026-11-11, ready, see docs/queue/LM1-notes.md
A new city starts compact (Jerus, 2026-11-02, his city 7.8 km west-northwest of Stockholm on a river strip 5 km long). Its
water, one plant's, is one patch within `CityLand.FRESH_PATCH` (3 blocks) of the block it starts from, never through dry
ground, where A24 ran it along the river: Stockholm 61 blocks in 30 x 14 where it was 113 in 37 x 32. Where no patch that
compact holds a plant's water the city starts short and buys the rest (Paris 0.16 km2 of 0.49; 75 of 200 generated worlds,
5 on main); the default world founds block for block as before and the trace did not move (no ensemble). The map writes one
number an offer across the city, North 1-6 to West 19-24, as its row and its name do. Past the zoom where the deposits'
shading stops (a 2 km bar under 70 px) the map draws one icon a deposit, its resource's colour and mark (Fe, O, St, C, Cu, U),
thinned to one a 12 px square, with a Resources chip beside Nations, on by default. New: LandCheck's patch section,
EarthTerrainCheck 19 (Stockholm), MapCheck LM1. Moved fixtures: LandNationsCheck's Windsor (downtown on the bank) and
MapCheck 2c's second-block share; the new founding quiets main's six MapCheck reds, the fault not reached. Red by name:
PlanCheck 6, two + junctions 4 plots apart that CL4's curves lay on the new ground (PX1).

### 0.9.93 — RB1, the fund holds to its 10% — 2026-11-11, ready, see docs/queue/RB1-notes.md
The city's fund holds at most 10% of a company on its market book, now read on the holding too (Jerus, 2026-11-02:
"Sell the excess"). Past it, where the companies' buybacks push it, a tenth of the excess is asked each month at fair
value before the buybacks bid (`Exchange.postFundOverLimit()`), so a buyback cannot outrun it. On the probe city the
fund held 24-56% of the whole market from month 2,154 on main, and 7.3-8.9% on RB1 with no company past 10.5%. Its
idle cash, past the room its caps leave in shares and in bonds, goes to the budget at a 24th a month (or at the dial,
when that is more; nothing at a dial of 0): 16% of the probe's withdrawals. With none idle the transfer is the old one
to the bit. The Fund and Government screens say both, with the idle part of last month's and next month's transfer.
The ensemble scores 23 of 26 (`docs/ensemble/RB1.md`; 0.9.92 22): A2, A3 and R3 are main's. New: ExchangeCheck 7b,
FundCheck 9c, PolicyPreviewCheck 8's idle case, LongPlaytest's cap line. Red by name: KeptCheck 51, 66 and 67, fixtures
that look for their condition in the city (KS2), beside its two recorded reds.

### 0.9.92 — WG2, senior care's excess and the out-of-work verdict — 2026-11-11, ready, see docs/queue/WG2-notes.md
Migration aims at a healthy slack. The pulls (senior care, rent, crime) lift only the homes' draw, so senior care no
longer brings workers for jobs the city lacks (`Migration.jobsPull()`, `homesPull()`). Once the city is twenty years
old (`BRAKE_FROM_MONTH` 240, on the months migration has counted, saved), arrivals slow past 6% out of work and stop
at 12%, and the jobless past 6% drift away. The staffing gate's draw reads the same pulls and brake. The People
screen's verdict is green 3-7%, amber to 12% and red past it; its draw card shows each half with its own pulls and
says when the brake bites. On 0.9.91 the auto city is out of work 6.7% in m240-600 and 11.6% after (GV1: 10.0%, 16.1%),
at 84% of GV1's people. The ensemble scores 22 of 26 (`docs/ensemble/WG2.md`): A2 and A3 are main's; ZERO_HOT's T2
(73.4% against 75%) and HIGH's R3 (5 seeds over their twins, the slack leaving) are accepted, notes §5. New:
PopulationCheck's and StaffingDrawCheck's WG2 sections. Fifteen harnesses' fixtures cause their conditions again; no
claim moved. Red by name: HealthCheck (HX1), MapCheck and SlopeCheck (DM2, DM3), KeptCheck (KS1), LongPlaytest (CL6).

### 0.9.91 — GV1, the government's wealth and the test player's January — 2026-11-10, ready, see docs/queue/GV1-notes.md
Government > Overview shows net financial wealth in years of recorded revenue, its five bands,
and the existing buyback, tax and transfer controls with monthly previews. Band changes are saved
notices; the first full year's band is a quiet baseline. GV2 is folded in: the playtest, ensemble
and WealthRun share one January player rule, moving taxes, pensions/EI and fund withdrawal by
the wealth band, replacing scripted taxes; live cities remain under the player's hand. Discount
bills and affordable partial buybacks use the existing auction without repricing on a screen read.
GovernmentViewCheck, GovernmentPlayerCheck and InboxCheck hold the figures, gates and save path;
the final picked checks exit 0, eleven passed, and the kept page and its three doors were checked.
The ensemble finishes 80/80, 20/26 criteria, all audits clean: main's A2/A3 remain, H2 and three
population-size criteria newly fail. These findings stand, with calibration left as GV1-E.

### 0.9.90 — BO1, business owners, built and switched off — 2026-11-10, ready, see docs/queue/BO1-notes.md
The owner families (Jerus, 2026-11-02: "few in nature and very rich", "one per
listed company", "No job"): a household row after the prisoners',
`OwnerHousehold`, alone takes a listing company's founders' shares, two adults
a company, out of the labour force; it offers a twentieth of each stake a year
on the exchange (`BY_OWNERS`), a year at the floor or a failed bank sends a
family back to the population with its money and none of the shares, and
everyone else still buys. Saved, no format bump (an older save's rows read
with the owners' empty); OwnerCheck, ten sections.
Shipped switched off (`OwnerHousehold.IN_CITIES`): with it on, the playtest
city had a third of its people at month 120, the retired losing the dividends
that paid their care. The trace is byte-identical; switching on is Pending.

### 0.9.89 — GW1, the gate counts the draw — 2026-11-10, ready, see docs/queue/GW1-notes.md
The staffing gate counts, beside the workers the city has spare, the ones a building's own posts would bring within
a year (`Migration.drawFor()`, `Sector.GATE_DRAW_MONTHS` 12): only the part of migration's gap the order opens,
within the doors last month left free (`lastRoom`, saved; an older save reads it as none), at the going wage. A
drawn worker takes a post at or below their band, so a building the arrivals would staff is ordered and one whose
graduate posts nobody would come for is still refused. The hold and the build card name both counts. New:
StaffingDrawCheck; 31 harnesses whose fixtures assumed the spare alone cause their conditions again, no claim moved.
The ensemble scores 24 of 26 (`docs/ensemble/GW1.md`): AUTO2 ends 6% larger, with less unemployment and a young
city's inflation 2.74% against 3.39%, and H2 passes; A2 is main's red, A3 fails in one seed (AQ1). Red by name:
MonetaryCheck (MQ1), HealthCheck (HX1), DeathRecordCheck (OX1), KeptCheck (KL1), MapCheck (DM2). The tie rule and
the young towns' borrowing the first draw showed are queued (TQ1, DQ1).

### 0.9.88 — FM1, the money's sign and its place — 2026-11-10, ready, see docs/queue/FM1-notes.md
The city's money sign is the player's, before or after the figure ("ƒ2.6M",
"2.6M kr"), with a space only where a letter touches the number. One writer
(`Currency.write`, `qualify`, `marked`) writes every money figure on the
screens and in the model's text, so the sign chosen at founding reaches every
page; beside a foreign figure the city's initial qualifies it only where a
vault mark could be mistaken for it ("D$", "T¥"), and "kr", "zł", "R$" stand
alone. The founding screen has a sign field (three characters, typed or picked
from the signs the interface's font draws), before/after chips, and its
figures shown in the money being chosen. History's own figures keep their own
marks (C$, US$). With "$" before, every string is the old one byte for byte
and the playtest's trace is main's; `MoneySignCheck` and `MoneyWordsCheck` new.

### 0.9.87 — GD3, the gold standard — 2026-11-10, ready, see docs/queue/GD3-notes.md
Gold is the fifth regime on Policy › The currency (spec-gold-money 4.3; Jerus, 2026-11-02, every call as recommended).
Entering it strikes the mint at the day's rate times gold's price, so the D$ keeps its value (D$20.6718 an ounce at
1.00 in 1900), or at a par typed. The rate is held at the gold points, 0.5% either side of the mint price over gold's:
gold is sold first at the weak point and bought at the strong. The law's cover is 40% of M0: a sale that would leave
less takes the D$ off gold (the break's new cause), and the peg's doubt is scaled by how far the cover is short of
full. Defend the gold, the autopilot's new aim under Gold, ties the dial to the US's rate and lifts it as the cover
falls, ten points at the floor. In April 1933, February 1934 and August 1971 a city on gold is asked to stay at its
par, follow the dollar or leave gold for Lean (a notice; the buttons on Policy). Slots 152-155 of foreignAccounts, no
format bump; GoldStandardCheck. GD2's two findings mended (gold's price never throws; eightOf never finds gold).
Lean is the default and the trace is main's: no ensemble.

### 0.9.86 — WS1, the minimum-wage page — 2026-11-10, ready, see docs/queue/WS1-notes.md
Policy › Wages gets the minimum wage's page (spec-wages 3.6; Jerus, 2026-11-02: a floor that says whether it is too
much or too little). Two gauges set the floor against what unskilled work goes for (under 70% it never binds, to 100%
it binds in a glut, over it even when hands are short) and against the average wage, with the world file's 33 nations
and the OECD's 38-55% striped. Cards show what a full-time minimum job pays for against one adult living alone, who is
paid the floor or within 10% over it, and the tie, chosen as the currency's regimes are. The ladder's ghost is the
floor's own move, not the market's walk; jobs with no posts are greyed; a joined market is named. FloorView holds
every figure and PolicyPreviewCheck sums each by hand. WG1's review is mended: the tie's last average is saved and
scaled by a reform (LabourCheck shows a load undoing a move before), and the tie's share is held to .15-.70, the
world file's range, short of the ratchet at 1. No format bump. The default tie is prices, so the trace is main's: no
ensemble.

### 0.9.85 — ME1, the manual's edition — 2026-11-09, ready, see docs/queue/ME1-notes.md
One edition of the manual (Jerus: "Yes, one edition now"): the six texts that waited under Pending are in the
published page, republished in place (its Version 22), and `docs/manual.html` and `docs/manual.md` are pulled from
it. The page has 26 sections where it had 25. Added: "When the builders are short" (section 9, FC1-M); "The nations
on the Trade tab" (16, WN6-M); "Founded in 1900, at 1900's prices" (17, EP1-M), and the calendar's line says January
1900 (24); "Land is sold by its nation" (18, WN5-M); Rankings, a section of its own (23, LB3-M); "Recording and
replay" (24, TR1-M). Each text was checked against main and brought up to 0.9.76: FC1b, WN5b, CM1, LB4 and LB5, the
save format at 51, and on the Rankings 47 of 70 measures with real figures and a founding dollar worth 28.4 of
2015's. The masthead keeps its date (0.8.11); a footer line says what this edition added. Docs only: no model
change, no ensemble.
The six manual rows it carries (FC1-M, WN6-M, WN5-M, EP1-M, TR1-M, LB3-M) leave Pending in the orchestrator's queue commit.

### 0.9.84 — GD2, gold in the vault — 2026-11-10, ready, see docs/queue/GD2-notes.md
Gold is the vault's ninth reserve, XAU, at the end of its moneys (spec-gold-money 4.2; Jerus, 2026-11-02: "All four,
mines last (Recommended)"). Game hands GD1's price for the month with the cross rates. Gold earns nothing, is revalued
as the other moneys are, and leaves largest-first. It comes in only by name or under Choose: the default All US$, the
world's mix and the trade's never buy it, and it anchors no peg. WorldMoneys.EIGHT stays eight, so the debt and the
policy rates know no gold. On Trade › The reserves, the exchange gets a Gold chip (the card shows the ounces and gold's
price), the chosen mix a "Gold (no interest)" row, and the vault table a gold row in ounces and US$. It is saved in
foreignAccounts' slots 149-151; an older save loads with no gold, and there is no format bump. VaultMoneysCheck 8-12,
and SaveFileCheck's fixture holds gold. The default mix buys no gold, so the trace is main's: no ensemble.

### 0.9.83 — WG1, a real minimum wage — 2026-11-10, ready, see docs/queue/WG1-notes.md
The minimum wage was the ladder's anchor: every wage was the floor times its job's ratio, so the dial moved the
doctor's pay with the labourer's and 94% of workers were paid exactly the floor. The ladder now rests on the going
rate, what an unskilled post pays where there are exactly enough workers, and the floor lifts only the wages under
it; a new city's starts at 85% of the going rate, Nova Scotia's $17.00 over a labourer's $20.00 Job Bank median
(Jerus, 2026-11-02). The floor can be tied to prices (the default, as before), to the average wage at a share, or to
nothing, a cash figure inflation wears down; the tie is saved. The Policy floor page says who it holds: pinned at the
floor or at the market's own bottom over it; its preview counts the workers a staged floor moves, the wage bill
and the city's own payroll, job by job. The ensemble scores 25/26 against 0.9.63's 24/26. No save format change: an
old city's floor was the going rate and loads as a real minimum there. Passed by name: LongPlaytest's layout-ring
finding at m2400, a known class left for DM2 (Jerus, 2026-11-04).

### 0.9.82 — HB2, the harbour's detail: its stock, its rail and a crane — 2026-11-10, ready, see docs/queue/HB2-notes.md
Jerus's picks from the renders, 1a, 2a and 3a, on the map from the 500 m scale bar in. Each terminal's box is HB1's open
yard as a picture (`HarbourYard`), its stock at one of eight steps by how busy its kind's terminals were in the month
billed (`Ports.busy()`: sea tonnes both ways over the standing berths' month; nothing saved). The railway lays a quay
spur to each quay line within half a district of the main line, from behind a box (`CityRuns.QUAY`, an arm on none of
the model's track, the sidecar's format as it was); the terminals on a railed line show their quay track, joined across
the gaps, and a train of wagons in a month their kind moved cargo (`QuayRail`). At a docked boat a crane's line carries
a box, or a grab of ore, between ship and apron, two moves a call, two cranes at a long berth, a tanker two still arms
(`QuayCrane`, `BoatSchedule.atQuay()`). PortCheck 11 and the new QuayRailCheck and QuayCraneCheck hold the model; the
screen (`MapView.harbourYards`, `cranes`) was not seen in the window. A Bergen played 2,400 months gets two spurs and
five railed terminals, Sydney and Perth none (their ports lie past the reach). The default trace is main's: no ensemble.

### 0.9.81 — GD1, gold's price — 2026-11-10, ready, see docs/queue/GD1-notes.md
`GoldPrice` gives US$ a fine troy ounce for any month of either path, a pure function of the path, the seed and the
month, never saved (spec-gold-money 4.1; Jerus, 2026-11-02: "All four, mines last (Recommended)"). The Gold Standard
Act's US$20.6718 from 1900, a ten-month path from April 1933 to Proclamation 2072's US$35, US$35 to July 1971. On
Historical, the USGS's annual price to 2025 at each July, the months between them log-linear (gold-usd-annual.csv:
Data Series 140, public domain; Mineral Commodity Summaries 2026, CC0). After it, and on Random from August 1971, an
AR(1) in gold's real price toward 2006-2025's mean, US$48.3 of 1900: 4.749% a month, a half-life of ten years. The
Credits page carries the two USGS sources. GoldPriceCheck: the pars to the bit, the table's months, a broken table
refused, the rule's slope 0.99405 against PHI 0.99424 and its sd 0.04754 against SIGMA 0.04749, a reload continuing
the path. Nothing reads it yet (GD2 puts it in the vault), so the trace is main's: no ensemble.

### 0.9.80 — EP2, the figures a screen hides under a threshold, at 1900's price level — 2026-11-10, ready, see docs/queue/EP2-notes.md
The screens said nothing of a money line under a literal half-thousand, $500 at today's prices and $19,300 of today
at 1900's: a young city's interest not in cash, its uplift, a coupon or a holder's share said "nothing owed", "none"
or nothing at all. One cut-off now, `Money.NOTHING`, half a thousand of today's dollars at the founding's level
($12.95 of 1900), in 66 tests on the Government, Finances, Trade, Bank and Fund pages and the window. The signed
ledger formats print "$0" only for a figure that rounds to no dollars (they printed it up to $499), and the Portfolio
folds a holding under a thousand of today's dollars at the founding's level ($26). The trade map's floor was already
in real terms (TP1). The audit's figures are kept by label beside its printed lines, so HoldersCheck, BondCheck and
ConstructionTrapCheck read them unrounded, at the model's cent. NewGameCheck's water-plant bond runs on the Random
path again as well as Historical. PriceLevelCheck 10 counts the lanes drawn, the holdings folded and every live line
shown, the same at the factor and at today's prices every month: 0 of 50,544 flags differ, and 11,050 lines the old
cut-off hid now show. The model is untouched.

### 0.9.79 — WP1, world prices chained, a study — 2026-11-09, ready, see docs/queue/WP1-notes.md
CU1's ★1 as Jerus took it: the January in which a made good costs its inputs in that nation plus a conversion,
designed, prototyped and measured (docs/studies/spec-world-prices.md; the prototype, tables and the refining
charge's record in docs/studies/world-prices/). Over thirteen worlds and 330 years rod stays on its cathode (1.00
of the literals' ratio; main 2.4-2.7), all 60 goods calibrate as today and the chain costs no time. An input must
be read at the cheapest maker's landed price; the price file's one-parent table mends copper only, the works' own
recipes hold every works near its literal; the roots anchored at the reference city keep copper on its path, where
main's falls to a third. Chained, seeds 0-3 have no copper industry and live on fabricated steel and cars, as well
off as main's to m1800 and at half its copper seeds' income a head at m2400. No yearly record of the refining
charge may ship as a data source; the charge is money, not a share. Main's solve can leave the numbers for good
(crude, two drawn worlds); CU2 carries the guard. Eight calls; CU2's brief is the note's last section. No model change.

### 0.9.78 — ST3, a town of ScaleCheck's own plan — 2026-11-09, ready, see docs/queue/ST3-notes.md
ScaleCheck section 6 no longer copies the playtest's town at a month re-picked thirteen times since 0.7.62. It plays a
town of its own plan (`ScaleCheck.ownTown()`), no advisor: the playtest's founding, the property tax at 4% (the one tax
open before 1916; at 1.5% the treasury stood at 100-400, and section 9's cash and the free ground missed), the advisor's
services each kept ahead on its own need, and Low-Rise Apartments when the landlords' family pressure passes 1. Every
line holds in 26 of the 33 months from 164 to 196 (5,800-8,100 people), at the factor and at factor 1;
`FREE_FIXTURE_MONTHS` is 175, the middle of 170-180. Section 9 holds the bank's branches in both copies as it holds the
sectors (`BusinessInvestment.holdBranches()`, harness-only; RE2's 975 of 1,000 closed in month 1), and ScaleCheck plays
LD2's wage. Main's two ScaleCheck reds are gone. Found: a building stack's quantity is an int, which a ten-billion city
housed in Houses reaches (SQ1 queued), and a town of 4,000 in 1910 buys whole cars, which parts a copy's savings. No
model change; the trace is main's.

### 0.9.77 — TR2, the ghost cursor and Follow in replay — 2026-11-09, ready, see docs/queue/TR2-notes.md
Replay can play the player's own input back: Follow (the bar's button, or L) runs the month on view in real time of
play at 0.5x to 4x, idle stretches skipped by default, and his clicks, drags, the wheel and his keys land in the copy as
the scene would deliver them (`ui/Reenactor`), so tabs switch, pages scroll, the map pans and hover cards show; months
turn when the log says, each loaded whole, and a join mid-month starts from its marker. The window is set to the logged
size first. The ghost cursor (H) is his pointer with a ripple at each press, shown while the copy is on his screen.
Nothing on a game menu (Save, Load, New city, Quit), under a dialog, on the rail's Menu or the clock, the clock's keys,
F11, or Esc and P where they open the menu is re-enacted (`ui/FollowRules`); the viewer's press, wheel, key or a move of
8 px ends Follow. TR1's review's four follow-ups are in (a failed log write stops, a save's recording id only of the
recorder's shape, a first write after a load clears the later months first and every task queued behind one that cannot
writes nothing, a month that autosaves filled once). ReplayCheck 7-10 (10 in the real window). Recording is off by
default and Follow lives in replay: no ensemble.

### 0.9.76 — LB5, the city in play is matched on its founding cash too — 2026-11-09, ready, see docs/queue/LB5-notes.md
LB4's review follow-ups. `SavedCities.Played` took a saved slot for the city in play on its name and world seed alone,
so a re-found on the same name and world (a second try) was marked "this city, as saved" beside the city it replaced;
it now compares the founding cash as well, read by `SaveHeader` from the `foundingCash` key every save already holds
(nothing is added to the save; a save without the key never matches). RankingsCheck 19 gains a re-found and a save with
no founding cash, neither marked. The review's second note, that a slot's stamp misses the header, is not a gap: the
header is the save file parsed, so its size and time are in the stamp already; RankingsCheck 21 proves each file alone,
and a save landing before its history, moves the stamp and the row follows. The window the note describes (the new
header over the old history until the history lands) is SaveWriter's order and stays, as LB5-B. The third, `placeSaved`
per redraw, was not taken (it is behind the cache check; nothing to measure). The default trace is main's: no ensemble.

### 0.9.75 — GW0, the staffing gate and growth, a study — 2026-11-09, ready, see docs/queue/GW0-notes.md
The wages study's question (3.4, C2): why the game's own city cannot go much under 10% out of work
(docs/studies/spec-staffing-gate.md; the kit and tables in docs/studies/staffing-gate/). A business orders a
building only when the workers spare today could fill 80% of its posts. So in seeds 0-3's first 40 years about 15
single-building orders a month fail on the spare alone (the steel and copper works, the pulp and paper mills, the
Machine Works, the Contact Centre), while the village waits with a fifth of its workers jobless. A gate that also
counts the workers migration would bring for the posts within a year (no new saved field) halves the young city's
out of work over 16 AUTO2 seeds (12.0% to 6.3%) and grows it (+58% at m240, +112% at m1,200). With WG2's aim the
grown city runs 8.3% (6.1% from m1,200) and is larger at every month; WG2's aim alone costs the young city 42% at
m240. A lower share, a 6- or 24-month draw and no share test were measured and not recommended. Four calls, each
with a recommendation; GW1's row is in the note. No model change; the trace is main's.

### 0.9.74 — CU1, Copper Refining's margin, a study — 2026-11-09, ready, see docs/queue/CU1-notes.md
A study, no model change. LS1 found Copper Refining buying its input at 52% of its sales and keeping 35%. The sector is
Rod Mills on imported cathode, exporting rod (276 by m2400 and 1,679 by m3996 in LS1's city; 363-446 by m2400 on seeds
1-3 of main, 251 on the Historical path; no smelter in any run), and its books are the world's rod standing 2.6 over
its literal ratio to cathode by 2100: each good is solved alone, the mean mill price is held to the path, and the city
buys from the cheapest maker (DR Congo's cathode) and sells to the best buyer. A real smelter, refinery or rod mill
buys 67-86% of its sales (USGS, the Economic Census): the literals are right and the played world leaves them. A
prototype that re-anchors a series' followers on its own good at the city's site, wire and cable as rod plus
fabrication, ends the mills on four seeds, keeps the people and halves GDP a head on the three that had them. The note
is docs/studies/spec-copper-margin.md, its probes and tables in docs/studies/copper-margin/. Queued: CU2 (the batch
that sets the margin), WP1 (a study), DS1 (a look). Seven calls, each with a recommendation. No trace moves.

### 0.9.73 — RI1, rail on islands — 2026-11-09, ready, see docs/queue/RI1-notes.md
Every linked piece of the city's ground now grows its own railway, as CL5 gave each its highways (Jerus ticked "Rail
on islands", 2026-10-31; CL5-C's call 1). A piece's rail hub is the railway crossing nearest its anchor, and an island
linked by a port has its berthed terminal for its anchor, so both its nets start at the port (ET5's "a linked island's
hub at its port"); home and a bridge-linked island keep the founding site's side. Track is dealt by built weight as
the highways are; a new yard goes first to an island railway with none, on its own line nearest its hub, and that
line grows to its edges as a station's does; sidings leave from an island's line. The first yard and the freight
station stay home, and no train is routed to an island yard (ET6-C's rail bridge row stands). Unlinked ground gets
none. IslandRailCheck (new, nine sections) on synthetic ground and the Rotterdam fixture; renders in docs/queue/RI1/.
Nothing in the model reads the map: the playtest's trace is byte-identical, no ensemble, no format change.

### 0.9.72 — R6, the near-future research catalogue, a study — 2026-11-09, ready, see docs/queue/R6-notes.md
The first half of R6 (Q2, 2026-10-18): what today's pilots and public roadmaps give the research catalogue after
2025 (docs/studies/research-near-future.md; the gatherers' fact sheets in docs/studies/research-near-future/). Eight
rows stand on a builder's date and a measured effect, all engineering or medicine: the driverless truck (May 2025),
sulphide heap leaching (Nov 2025), enhanced geothermal (Sep 2026) and the mRNA flu vaccine (Aug 2026) are already
history; the small modular reactor, the hundred-hour battery and the personalised cancer vaccine (2027) and
hydrogen-reduced iron (2028) are projections, each with its window. The evidence ends about 2030, not 2060; the
catalogue has no row for 1996-2024, where about 45 things belong; carbon capture at a cement works and the carbon
border tax pay only where carbon is priced, and the game prices none; every plant date traced had slipped by one to
four years. Eight calls, each with a recommendation. No model change and no row in research.json; the trace is main's.

### 0.9.71 — BR2, Steam's store art — 2026-11-09, ready, see docs/queue/BR2-notes.md
Steam's nine pictures are in `branding/steam/`, drawn by the new `tools/branding/make_steam.py` from our own art
(Jerus, 2026-10-31: "From our art (AI)"), at the sizes Steamworks' asset pages give (read today): the header, small,
main and vertical capsules (920 x 430, 462 x 174, 1232 x 706, 748 x 896), the library's capsule (600 x 900), header
(920 x 430), hero (3840 x 1240, no text, as Steam asks) and logo (1280 x 720, a transparent PNG), and the page
background (1438 x 810). The picture is the icon's "towers as a chart" drawn wide: lit towers under a rising chart line
with ringed dots, the title art in the sky above on a scrim, the name the only text; the name reads at the small
capsule's two generated sizes (184 x 69, 120 x 45). Seeded, so a rerun gives the same files. `BrandingCheck` section 5
holds the folder to Steamworks' list and the tool to the same names and sizes. No game code, so the trace cannot move:
no ensemble. The Steamworks verification, the upload and the store page stay Jerus's.

### 0.9.70 — WN4c, a peg whose anchor lost its price keeps the loaded rate — 2026-11-09, ready, see docs/queue/WN4c-notes.md
WN4b's review follow-up. A save whose peg is anchored to a money the save no longer has a US$ price for (the euro's
rate gone) falls back to the US$, as before, but its peg had kept the saved D$ per euro, which the US$ peg then held as
D$ per US$ (1.1000 held where the city stood at 1.0523); the fallback now holds the loaded rate, as the peg's own
month would have struck it (PegAnchorCheck 8, red before the fix). The review's two low notes were looked at and
neither is wrong: in a held month the hold's support is exactly the log of the held rate over the shadow, so it needs no
clamp, and the dial reads the gap against this month's anchor price, the held rate the reprice then measures against
(both pinned in PegAnchorCheck 10). Nothing in a played city reaches the fallback, so the default trace cannot move:
no ensemble.

### 0.9.69 — AL1, automatic building links the city's islands — 2026-11-09, ready, see docs/queue/AL1-notes.md
Automatic building now links ground the city owns across the water (Jerus, 2026-10-31: "autobuild will build bridges
and ports if sees that land is low and there is something unliked"). When a month's order lacks linked ground and an
island the city owns ground on is unlinked, the AutoBuilder orders, after every other order of the month: a Highway
Bridge where an Elevated Highway stands, else a Road Bridge, where the survey finds a crossing; else the cheapest sea
terminal on the island's shore, and one at home where no linked ground has one (a port already there is shared). One
rule (`BuildAdvice.linkFor()`) serves it and the test player; money, ground and refusals as its other orders. No Rail
Bridge (nothing runs a train over one). A survey that finds no crossing stands a year. The map's highway over water
links nothing: the model never reads the map. IslandLinkCheck (new) causes each case on the Rotterdam fixture;
LandmassCheck 12's "stays unlinked" is held to the cue. Overturns ET5's call 5 and ET6-C's "never orders a bridge".
One landmass reads nothing: the default playtest's trace is byte-identical, no ensemble, no format change.

### 0.9.68 — TS1, the toast stays out of the way — 2026-11-09, ready, see docs/queue/TS1-notes.md
While a toast shows, the page gives up the corner it stands in: the page's foot takes a bottom padding as tall as the
toasts and the stack's margin under them, so a page scrolled to its end has its last control clear of the toast (the
Build overview's "Turn automatic building off" went under the 33 px toast for about 50 px of scrolling; PT1, item 10,
Jerus ticked "Toast stays out of the way", 2026-10-31). The scroll keeps its pixel offset as a toast comes and goes (the
ScrollPane does it itself; a first version that moved it by hand put the page 15 px out, and ToastCheck caught it), and
the room goes back when the last toast does, when the stack is hidden on a game menu and when cinematic mode takes it
out of the window. The toast still fades in 8 s and goes when clicked. New `ui/ToastRoom` and `ToastCheck` (JavaFX,
the window's nodes on a scene of its own: the last control under the toast without the room and clear with it at one
toast, three and a wrapped one; the offset held; the room given back; a rebuild with a toast). Screens only, so the
default trace cannot move: no ensemble.

### 0.9.67 — MB1, big-city map bands — 2026-11-09, ready, see docs/queue/MB1-notes.md
In a city of more than 128 districts the map's chain is cut into bands, and they were cut of the map's order
(distance from the founding site), so a district bought nearer the site than some already on the map moved every
later band's members and root, and their boxes (MF1-B). The bands are now cut of the chain's own order: each
district ranks by its ground's first purchase (or its first site's), a new district ranks last and joins the last
band, and no band before it changes. A city of one band (Jerus's 93 districts) is drawn exactly as before.
MapCheck 2i causes it with bands of 2: the old rule moved 2,885 of 3,478 boxes in the other bands, the new 0 of
4,938. MapCheck 5's month at 5B and 10B, alone and alternated with main over five rounds, stays inside its 5 ms
(the bounded months' worst 2.9 and 3.2 against main's 2.7 and 3.0, the ranges overlapping), and section 18's
month at 5B reads as main's, alternated three ways, the chain 0.1 ms of it. Map only: no ensemble, no format change.

### 0.9.66 — BB1, the buyback card shows what the auction would book; offers capped at the call price — 2026-11-09, ready, see docs/queue/BB1-notes.md
Finances › The book's green or red stays at fair, and Close it now leads with what the reverse auction would book:
the gain or loss at the holders' asks against carrying value, large, the gain at fair for the same face under it,
and why they differ - the holders ask so much over fair, the one asking most named (CD6-C ★1, Jerus, 2026-10-31:
"show fair, but when click buyback it shows what the actual gain or loss would be"). In the render a line the
households hold reads +D$8.5k at fair and books -D$292k at the auction. The face's quick picks are a quarter, a
half and all on offer, the one picked underlined; the cheaper offers go first, so part of a line costs less for
each 100. On a line the city can call now no holder is offered more than the call price, 100 (CD4-C ★6):
BuybackCheck 9 for the cap, 10 for the auction's figure against fair's. Nothing in the month buys back, so the
default trace cannot move: no ensemble.

### 0.9.65 — UP9, x 80's chain: the lazy try backs off, the reserves kept — 2026-11-09, ready, see docs/queue/UP9-notes.md
At x 80 a grown month's carry nearly always moves, so the map's lazy try failed and its band was handed out again
with its inputs: 250 plan jobs a month, 124 of them doing nothing. A band whose lazy try failed now gathers its
inputs at once, and tries lazy again after a quiet month (UP5-B): 126 jobs, none wasted, and the far screen is
coloured once a month instead of twice (MapCheck 18, paired against main over four rounds: 29.7 to 18.1 ms now's,
34.0 to 23.3 today's; the chain's FX side 27.0 to 26.0). The interchanges' reserves are kept across months
(MP1-C): the map's guard moves only with the mines and shore works it reads, a digest of exactly those kept by
district and walked only over the districts with runs, so a month's change stays inside section 5's 5 ms (5B 1.7,
10B 2.8 ms); 185 of 401 asked a month are found again, and the kept reserves and digest are asserted equal to
fresh ones every month. `CHAIN_ROUNDS` stays 5. Map only: the default trace is byte-identical, so no ensemble.

### 0.9.64 — LB4, Rankings: the city in play beside its own slot, and a lighter read of the saved cities — 2026-11-09, ready, see docs/queue/LB4-notes.md
A saved slot holding the city in play (the same city name and world seed in its header) now reads "this city, as
saved · slot N" on the Rankings board and in its drawer, and is left out at Your age, where it only tied with
itself; the not-at-age line names it instead (LB3-D). The saved histories are read with Gson skipping every series
but the ~58 the board keeps, and those keep as `double[]` and `long[]` rather than boxed lists (LB3-R): ten
6,000-month cities hold 32 MB after the read, not 97. No model change; the trace is main's. RankingsCheck proves
both (19, 20, and 17's packed tally); UiProbe measures it with `-Dprobe.saved=N` in its own scratch folder.
(Jerus, 2026-10-31: "Take all (Recommended)".)

### 0.9.63 — RN1, a glut's rent under the carry; S1 restated — 2026-11-09, ready, see docs/queue/RN1-notes.md
A landlord that borrows dear no longer lifts the rent of an empty market to cover its debt (EN1-C ★2): a rent leg
with fewer than one household a door (`RealEstate.GLUT_PRESSURE`) takes its required return times the scarcity
multiple and no carry lift, its empty flats the landlord's loss; the other leg keeps the lift as it stood. A closed
home's mortgage no longer loads the homes left standing: the landlords keep the share of their debt whose homes are
gone (`strandedDebtShare`, saved), and the break-even counts only the rest, though the company still pays all its
interest. HousingCheck 3c holds Jerus's zero-profit floor where a market is tight or balanced; a city grown ten
years and held at 15% for ten proves the waiver fires (39 months studio, 49 family) and the share survives a save.
The ensemble's S1 now reads the currency's fall: each seed's excess inflation over its twin is within the
currency's extra fall against the dollar plus the anchor's tolerance (EN1-C ★1). Ensemble 24/26 against 0.9.57's
23/26: S1 and R3 now pass, A2 is red as before, A3 red by one month in one seed of sixteen (RN1-A).
At the gate FittingCheck c retires depots until a month's crews cannot fit the drive; HealthCheck's fee twins red by name (RN1-F).

### 0.9.62 — CR1, a Credits page from the title screen — 2026-11-09, ready, see docs/queue/CR1-notes.md
The title screen and the Esc menu have a Credits button under Settings, and the page it opens shows
the two data files' credits in full, the Earth's (`ATTRIBUTION-2.txt`) and the nations' (`world/ATTRIBUTION.txt`),
then the fonts' notice (IBM Plex Sans and Mono, Copyright © 2017 IBM Corp., SIL Open Font License 1.1) and the
licence's own text. The jar carries both files straight from `tools/` (`pom.xml`'s resources), so the page and the
copies beside the exe have one source each, and a notice a file gains is on the page with it. Both files' "ships
beside the exe" lines now name the page. `Credits` is the page's model; `CreditsCheck` proves every file
`Build EXE.bat` ships as a credit is on the page word for word, the fonts are all IBM Plex under that notice, and
a build missing a file says where it is. Checked by eye.

### 0.9.61 — MW1, a city saved with the world file and loaded without it — 2026-11-09, ready, see docs/queue/MW1-notes.md
A city saved on the US's price path and loaded without `world-1.bin` no longer walks its dollar back to the flat
trend of 1 (WN4-W): the walk's trend now starts at the level the path hands it, at the month it takes over, so the
dollar carries on from where it stood, inside the walk's own spread, instead of losing half the gap in about ten
years. `WorldEconomy` keeps the trend's base, its start month and whether the last month was on the path, three
new slots at the end of the world's saved array (no format bump: an older save reads 1, 0 and off, and walks as it
did). A city that never had the file walks as before, to the bit. `RealDollarCheck` section 8 proves the hand-over
on a bare world (a decade on, the level handed times a walk from 1) and on a scratch town saved on the file and
loaded on the literals; the pre-MW1 walk falls short of it by more than half what `TREND_PULL` closes in ten
years. The default trace is byte-identical, so no ensemble.

### 0.9.60 — LS1, the labour share by sector, a study — 2026-11-09, ready, see docs/queue/LS1-notes.md
Each sector's payroll over its value added, a year at a time, through the default playtest (seed 0 to m3996, seed 1
to m2400) and Earth's Rotterdam (to m2400), against BEA's compensation over value added by industry
(docs/studies/spec-labour-share.md; the probe, BEA's tables and the runs in docs/studies/labour-share/). Luxury
Retail's 2% (BEA's other retail 41.7%) is there from m240, and the mean wage keeps up with the price index in every
run, so it is not wages trailing prices; nor the markup (pieces bought at 41% of their price). It is a Boutique's
sales per post: 320 pieces a month of a $9,000 good sold near $22,000, for 7 posts. Seed 0's old city pays 10% of
its value added because Copper Refining's margin (its input at 52% of its sales) is 72% of it. Restaurants,
Construction and Freight sit at 0.3-0.5 of BEA's, each half under twice off. No model change; the trace is main's.

### 0.9.59 — WN4b, the D$ pegged to the euro or another of the eight — 2026-11-09, ready, see docs/queue/WN4b-notes.md
The peg (XR2) can now be kept in any of the eight moneys with a rate this month, not only the US$ (WN4's XR3 row).
The peg is kept in its anchor's money (`ForeignAccounts` slot 148, the anchor; no format bump, an older save reads
the US$), and the rate it holds this month is the peg over the anchor's US$ price, so under a euro peg the D$ moves
against the US$ as the euro does. The shadow's gap, the hazard, the hold's lift (XR5) and the break's overshoot are
all against that held rate; the shadow stays the D$'s own rule, so a peg to a money the city does not trade in
also pays that money's swing. Choosing the anchor under a peg in force re-pegs at the day's cross, as the krone
moved from the mark to the euro; a devaluation is in the anchor's money. The tied dial follows the anchor's
central bank rate (XR4's PolicyRates) plus the spread. Policy › The currency's THE PEG has the picker of the eight,
the peg in the anchor's money with today's D$ per US$ under it; Trade's peg lines name the anchor. A US$ peg is as
it was to the bit (`PegAnchorCheck`, 115 assertions); the default trace is byte-identical, so no ensemble.

### 0.9.58 — LC2, the Rankings' measures back from sources that allow sale — 2026-11-08, ready, see docs/queue/LC2-notes.md
Nine of the seventeen measures LC1 took out rank the world again, each licence read into `docs/studies/licences.md`
first: inflation as the World Bank's household consumption deflator (164 nations; LC3-L ★1), deaths under five from
WPP 2024 (196; 2024-25 its projection, mark 2), credit to firms and households from the BIS's total credit (43), and
for the OECD's 38 members only the current account, debt, budget balance, tax revenue and interest from the Economic
Outlook 119 (general government) and health spending from the health accounts. A constant-price break in a series is
no longer read as inflation (Bulgaria's -32% in 2025). The real rate stays the player's: the BIS's policy rate is not
a lending rate. Five measures are back in WorldMeasuresCheck's POSITIVE; RankingsCheck's section 16 names the real
rate for a measure still out. The month never reads the file, so no trace moved and no ensemble ran.

### 0.9.57 — CD9, the foreign debt's follow-ups — 2026-11-08, ready, see docs/queue/CD9-notes.md
A money under zero sells under zero. Each money's curve abroad floors at its own rate, not the city's 0.5%, so the
franc and the euro in their negative years sell at a yield under zero where the chip read -0.6% and the sale was struck
at 0.5%; the coupon floors at 0% (`DebtManager.MIN_FOREIGN_COUPON`) and the paper sells over par, as real zero-coupon
issues did (CD8-F). The fixed issue cost is converted into US$ as for the other seven (CD8-I). One revaluation: the old
D$-only figure, which missed the crosses, is retired for CD7's booked line, which the playtest, the Trade screen, the
debt card's chip and the Summary now read (CD8-R). EARNED's interest carries the month's coupons abroad, saved as
`cityForeignInterest`, so the walk from EARNED to the budget leaves nothing of them (CD7-E). No format bump. Found at
the gate: the fund's closed lots fold drew all 5,562 lots of an old fund, over a gigabyte, and lists the newest 200 now
(`FundScreen.CLOSED_FOLD_ROWS`); KeptCheck sells its 20-year bond first, for the sections that draw it. The ensemble:
23/26, as 0.9.54; ZERO_SLACK's median city 332,066 people against 349,699.

### 0.9.56 — WN3-R, the band's monetary study — 2026-11-08, ready, see docs/queue/WN3-R-notes.md
MonetaryCheck, PassThroughCheck and CurveCheck play on the world's band again, with no model change, because the
premise already holds there on 0.9.55. The held dial gives 7.22/5.92/5.25/4.96% at 3/10/20/40%, the month-late rows
within 0.052 points (main's recorded red on the literals is not met). R3 passes on the band: 2 seeds of 16 over +1
point, median -2.87. The R3 red in 0.9.54's baseline is the literals' run, since a worktree's ensemble names no world
file (EN2). In every seed where the 15% rate runs hotter than its twin, the cause is the landlords' carry lift as their
mortgages renew at the held rate. It binds in 99% of the months, so it is kept: it is a home's user cost and Jerus's floor of
0.7.11. The window's long draws trap no young city. FL1-E and HD2-P pass as measured. No save change; the trace is main's.

### 0.9.55 — HB1, a city's ports bundled into one harbour — 2026-11-08, ready, see docs/queue/HB1-notes.md
A harbour's terminals stand side by side: each new one takes the shore spot nearest one of the harbour's works
(`CityMap.harbourSpotBundled`), where MF1's search filled the harbour's 3 km disc tile by tile (Jerus's Bergen, 0.8.90: 27
works over 3.7 x 4.9 km). Every terminal is kept, each landmass keeps its own harbours, and works laid before never move
(MapCheck 9c: on a small coast 9 of 9 side by side against 8, the quay one piece against 3). The buildings under a new work
move off it through the district journal, as a yard's do, and the layout watch flags none. From `MapFrame.DETAIL_FROM`
(3.6 px a plot, where the scale bar first reads 500 m) boats are drawn true size, a harbour's quays as one joined wall, and
a docked ship lies alongside its quay where it fits, else stern-to, never across a box, a wall or another ship
(`BoatSchedule.berthed`; PortCheck 10, 10b); below it, as before. A berth's lane starts on its sea side (`SeaRoutes.startOf`).
The terminals' look waits on Jerus's pick of three renders in `docs/queue/HB1/`. Map only: the trace does not move, no ensemble.

### 0.9.54 — RE2, Real Estate's workers back in — 2026-11-08, ready, see docs/queue/RE2-notes.md
Jerus: "gotta add workers to real estate". A Studio Apartments and a Low-Rise Apartments each have one office and one
maintenance post, both DIPLOMA (the National Apartment Association's staffing rule), and a House has none, as HD1 built
them. The landlords build homes before anyone can staff them (they do not ask the staffing gate), and the rent floor carries
their payroll. HousingCheck section 6 is re-caused, with the landlords held through its build-up. ScaleCheck section 9's miss
is the 1,000-times copy's bank closing its branches, not the posts; ST3's brief now has it. The ensemble, run as 0.9.50's
baseline was (no data files), scores 23/26, main's count: HIGH R3 now fails and SHOCK T2 passes. Towns end at 0.59 to 1.35
of main's and none stalls. Seed 3 shows RE1's trap: the landlords at a loss, a 59-month down-payment hold, and the town at
20,000 for 160 months while main's doubles. RE3 is queued for it (RE1-T's way (a)). No save change.

### 0.9.53 — MT1, the map's words — 2026-11-08, ready, see docs/queue/MT1-notes.md
The map reads better. The chip on a landmass no port links is two lines on a dark rounded plate the width of its words
("Island 2 · 5.37 km²", then "not linked: needs a port here (none has one)"), where it was one 70-character line whose
only ground was a 3 px stroke over the island's own amber hatch (BK1-L). The six biggest landmasses are named by hand
where the data named them by their most populous place: "Afro-Eurasia" (not "Mumbai's"), "North and South America"
(not "New York's"), "Antarctica", "Australia", "Greenland" and "New Guinea", on the founding card, the bridge card,
the port card and the chip; the guard is the id and the data's place together, so another bake keeps the data's
words (ET1-C 2). The legend's and the hover's "Ice" is "Snow and ice", the study's words (ET1-C 3). `EarthData.CACHE_BYTES`
is 24 MB, 83 tiles of earth-2 where 10 MB kept 33: Rotterdam's far node at 1,024 plots a pixel falls from 127 to 69 ms
and at 512 from 31 to 8 ms, and MapCheck's "every stride within SCREEN_MS" is green on the full file (ET1-C 1). Map only:
the model, the saves and the trace do not move, no ensemble.

### 0.9.52 — LF1, the short's lending fee on the lenders' books and four edges of EM2's short book — 2026-11-08, ready, see docs/queue/LF1-notes.md
The world's lending fee for the shares it is short (EM2) reached its lenders with no record: the households' part went from the world
into their savings with no line, so the current account never saw it, and the fund's part touched its cash alone, so its income, its
"Company shares" gain and its ledger left it out. Now the households' is an audit pair like ForeignInterest's (`+ households
LendingFee` INCOME, `- households LendingFeeBanked` DOMESTIC), and the fund's has income counters (the month's and the life's, saved)
and a LENDING_FEE ledger row, in FundView's income and kinds and a line on the Fund page. EM2's four edges are fixed, each caused
by a fixture first (ShortSellingCheck 8): the fee and the lent book stop at what the lenders hold; emigrants are capped at the shares
plus the short; a short at a company with no shares in issue takes the shares it sold with it; a short at a company at minFair is still
called in. No short opens in a real run, so the trace is unmoved (not run through the ensemble); no format bump (new tail slots).

### 0.9.51 — MF2, the map's latent faults and Jerus's Bergen city — 2026-11-08, ready, see docs/queue/MF2-notes.md
The map alone; the default playtest's trace is byte-identical to main's. The city's one rail yard is dealt to the district
whose ground it stands on, not the first in the map's order (WN3-M(a): a depot arriving earlier moved boxes), and the yard's
own depot is the oldest one standing, so a depot that leaves takes only its own box: this was main's own playtest red at
m2396 (3 boxes moved), and the playtest now ends green. From his Bergen city: a bridge on a diagonal is drawn on one deck
along its line, not a staircase; an avenue no longer runs through a cloverleaf built after it, and the loops are drawn whole
over any street left there; a railway arm turns no corner sharper than 45 degrees (no V to a dead end). Each fault is caused
first by a new section (MapCheck 20, 23; PlanCheck 19; JunctionCheck 22, 23; MainLineCheck 16). A purchase among large works
and a store leaving move nothing on main (MapCheck 21, 22 kept as guards); XR4-M is left to DM2. The diagonal highway that
cuts the blocks is queued as FA1, its fixture a probe. No save change.

### 0.9.50 — BK2, each holder's own discount on a line of the city's paper — 2026-11-08, ready, see docs/queue/BK2-notes.md
A line of the city's paper kept one pool of unaccreted discount, every holder's share pro rata by face, so a reopening at a
new price re-blended it for every holder and moved the bank's unearned discount with no cash (BK1 and BD1 booked the move to
retained; up to -$1,641k in a month in AutoBuildCheck's cities). Now each holder - the bank, the households, the central bank,
the firms, the world - carries its own, set at the price it paid at the settle or the add-on, accreting straight-line, and face
that changes hands carries the seller's discount per face (`Debt.Holder`, `pass`, `takeAtSettle`). A premium first eats the
buyer's own discount. The re-strike is nothing at every reopening at a discount (HoldersCheck 12, 13, 15; CentralBankCheck 22,
BK1-C: the central bank's par rolled and added on into a line the households hold part of). Save format 51, and the floor with
it: a format-50 save is refused. The ensemble: 23 of 26 (SHOCK T2 the seeds' scatter, by a four-seed diagnostic); KeptCheck's
bench city took another path, KC1 queued.

### 0.9.49 — UP8, the 10B month: the Remark pause, and the walk once the copies are full — 2026-11-08, ready, see docs/queue/UP8-notes.md
The gates' doubled 10B month (RT1's three, XI2's 7.77 ms against main's 3.92) is G1's Remark, not the batches' code:
MapCheck's JVM holds 580-750 MB live from its earlier sections, marks about 25 times a run, and a Remark of 2-5 ms that
falls inside one of section 5's 13 timed months takes a month of 1-2 ms to 5-8. XI2's two builds rerun here came out
the other way round (main 5.25 ms, the merge 3.11). A `System.gc()` before each copy's months now measures the month
on its own garbage, and its line counts the collections inside it. A full city's month (the 10B copy after about 32
months of +0.01%) cost 12-32 ms in `roomiest()`'s scan of all 29,255 districts: THE ROOM TREE (`CityMap`, max trees
beside GT1's free plots) finds the next district with room, the cursors' next and the roomiest in about 15 steps, and
the full month is 0.4-0.9 ms (main 13-17), its placements main's month for month. MapCheck 5b grows the copy full and
times it, no budget of its own; 5 holds every log and the walks' room exact after every month.

### 0.9.48 — TP1, the map's lane floor through a currency reform — 2026-11-08, ready, see docs/queue/TP1-notes.md
The brief's first two faults (trade by partner not rescaled by a reform) were already mended by DZ1 (0.9.4); this closes the
third. The map draws a partner only over a floor, `TradeLanes.MIN_LANE` (300, the board's D$0.3M), which was absolute city
money: a reform dividing every trade by 100 left it and hid every lane and arrow, and inflation drifted it. The floor is now
`TradeLanes.minLane(priceIndex, unit)`: the board's figure at the founding's prices (times `PriceLevel.FACTOR`, as EP1 prices
every anchor), times the price index, over the currency's unit, struck into each partner snapshot and carried to the map by
the feed (`MapView` rebuilds lanes and arrows when it moves). A 1900 town's map therefore shows a lane from about D$7.8
thousand a month of trade instead of D$300 thousand. DenominationCheck's section 7 gains the floor's arithmetic and, on its two
cities either side of the reform and with prices moved, the nation card, the month's figures, the floor, the lanes and the
arrows. Display only: no save change, no pool moves, the trace unchanged.

### CX2 — a lighter start and a slower climb for the Opus sessions — 2026-11-07, ready, no tag (process), see docs/queue/CX2-notes.md
After CX1 the Opus sessions were most of the plan: 120 Opus transcripts in a week, 3.79B tokens. A batch session starts at 86.7k before its first read and re-sends a mean 249k a step over a median 161 steps (36.6M tokens); the orchestrator begun on 11-05 was still running two days on at 792k a step (323M tokens, 8.5% of the week). The start is mostly tool definitions (Artifact alone 12.5k), the system prompt and the listings; past step 150 lie 31% of a batch session's tokens, and 88% of its steps make one call. The new `.claude/settings.json` denies the tools no session in this folder has ever called (about 7k off every start), and has Opus compact near 300k instead of 1M, which keeps the session's id and lane where a hand-over cannot. `CLAUDE.md`'s "Sessions" rule says what must survive a compaction goes in the notes, independent reads go in one step and a wide search goes to an `Explore` agent on Sonnet. By the notes' model the Opus tokens fall about 32% and a batch session's mean context a third; what stays outside the repository (Artifact and the browser pane loaded whole, personal chats in this folder, unused skills) is put to Jerus. Unrun: CX2-M measures.

### 0.9.47 — GT2, a timing red main also misses re-runs nothing — 2026-11-07, ready, see docs/queue/GT2-notes.md
No player sees this one: the gate is shorter. Every gate since 11-05 had a timing red that main itself misses (SaveSlotCheck's
25 ms, main's medians 26-57 ms), and `ship.sh` timed each in three paired rounds of main's classes and the merge's, 20-80
minutes a gate (PD1's 78), to conclude it was not the batch's. Each gate now keeps the merged main's figure of every miss in
`docs/notes/gate.txt` (`# figure` lines: the merge's median over the rounds, else its hard figure); the next gate the same day
passes a miss whose recorded figure misses the budget too, with the merge's no more than 15% over it, with no round, and times
the rest as before. Replayed on 11-07's nine gates, four would have run no round and four would have run them without
SaveSlotCheck. `docs/orchestrator.md`, The gate 6, says so; `tools/ship-selftest.sh` has four cases for it, and its QUEUE.md
case, red since that file gained a second table on 11-02, compares with main before the merge. Process lines 105 in, 96 out.

### 0.9.46 — UP7b, the speed reading shows a stall the clock's own redraw keeps making — 2026-11-07, ready, see docs/queue/UP7b-notes.md
UP7's gate review, on the clock. UP7 counted every stalled frame at its clamped share, so a redraw costing more than a quarter of a second
(due every three times its cost) ran the city at about 83% of the rung while the header's reading stayed white. The frame after the
clock's own redraw now counts the redraw's measured cost as well (at most half a second), so that stall reaches the window and the reading
turns amber once the city is under nine tenths of the rung; a stall nobody made (a dragged or minimised window) is still clamped, and a
redraw begun while the clock stood still claims nothing. The post-layout listener that takes a redraw's cost reads the pace field when it
fires (`() -> pace.redrawEnded()`), no longer the pace the clock started with. ClockCheck 7 causes the recurring stall at 1x and 50x and
reads the city at 82% of the rung; it fails with the cost left out. No model change, no saved field, no ensemble.

### 0.9.45 — SS2, SaveSlotCheck 7d's hold on the swap's own count, not a clock — 2026-11-07, ready, see docs/queue/SS2-notes.md
No player sees this one: a check went red under load and no longer can. LB3's section 7d (a save's swap over a file another
program has open) held the file on a reader thread that let go after 100 ms of the wall clock, against the swap's ten tries
fifty milliseconds apart; under load the thread and the tries slipped apart, and the check went red at RT1's gate on whether
the swap "was refused and landed on a later try". The swap now calls a test seam, `GameFiles.onSwapRefused`, after each refused
try, and 7d lets go of the file from inside it on the second, so the release is a step of the swap itself and no time is
compared with a dial. The assertions are the same, with one added: the swap was refused exactly twice first. SaveSlotCheck ran
three times beside two other harness JVMs and 7d held every time; the one red in each, 7c's median due month, is main's
recorded timing red. Nothing in the model, a save or a screen changed, so the trace is PD1's and the ensemble was not run.

### 0.9.44 — XI2, Trade's warning and rule text true of the bounded intervention, a peg and a band — 2026-11-07, ready, see docs/queue/XI2-notes.md
XI1's review follow-ups, on texts only (the model's steps 5 and 7 are untouched, the trace is byte-identical, no ensemble). Trade's
THE RULE and the Interventions row's (i) stated the unbounded linear rule; they now say up to 10% of a year's output dealt between
two month ends and less for each dollar past that, and that a peg or a band holds the rate while dealing moves the rate behind the
hold. The warning on the exchange read the deal alone: two pieces of 9% each crossed the bound unwarned, and the second's figure was
its move alone (×1.2) when the model gives it on top of the first (×1.1). It now reads the month's dealing as the sum step 5 reads
(a sale on top of a big purchase counts net) and says what is dealt already. Under a peg it said "moves nothing": the rate is held
but the float's own rate behind it moves and the vault deals to hold it (XR5); under a band it said "would move the rate ×N" where
the band stops it at its edge. New pure getters on `ForeignAccounts` (`dealtYears`, `yearsOfOutputWith`, `dealEffectOnTop`,
`dealFactor`, `rateAfterDeal`, `regimeHoldsDeal`); `TradeScreen.pastBound()` has the words. InterventionCheck 6 proves the model
(peg, band, the sum); KeptCheck 74b the texts, each scenario drawn kept.

### 0.9.43 — PD1, the drivers' petrol paid once — 2026-11-07, ready, see docs/queue/PD1-notes.md
The households paid for their petrol twice. Retail books every litre as a sale to them, so it was in the shopping
their books are handed, and the same month's bill, the fuel duty in it, was also their fuel line, taken out of the
cells' cash with the clinic's fees and the fares. The second payment left their savings and reached nobody, so the
money audit, which closes over the businesses and the city, never saw it. OilCheck 20 proves it in a town that drives:
on the old code its shopping was over the grocers' sales less the petrol by exactly the petrol, and the shopping and
the fuel line over what the grocers and the treasury took by the same. The petrol is now taken out of the shopping,
as R0c did for the homes' lamp oil and coal, on the live month and the load path alike. Every city whose people drive
keeps that money now, so the trace moves: the ensemble passes 24 of 26, one more than the baseline (A3).

### 0.9.42 — R0g, the causes of death: R0b's review follow-ups — 2026-11-07, ready, see docs/queue/R0g-notes.md
A harness fixture that holds the causes of death off before loading a city now keeps the 1918 influenza's sick held
too: the load built a new `Health` and dropped that half of the hold (`Game.buildWorld()`). CausesOfDeathCheck proves a
reload in December 1918 plays January to March 1919 as the unbroken city does, to the bit, and that a held twin loaded
at September 1918 has no influenza sick or dead to March 1920. CentralBankCheck's very strict twin at -4.28% on 1900's
deaths was one city's path: over all twelve founding shapes with the causes on, its last year stays within a full miss
of the target (-1.47% to 4.57%). Two findings queued: the influenza's sick also die through the long-sick ring, about
11% more than its own dead (R0h), and a city stocked complete in bulk reloads with its cash drifting (SR1). The game's
month is unchanged; the default trace is main's to the byte.

### 0.9.41 — FD1, Freight keeps its last station while it has a station's freight — 2026-11-07, ready, see docs/queue/FD1-notes.md
MF1's ★2 (Jerus: "Into MF1"). Counted again first: the churn had moved, not gone. The default playtest sold its only
station 4 times in 4,000 months (MF1: 16), bought again after 27 and 79 months at $339m and $990m against plots of $0
and $20m; the ensemble's 16 AUTO2 seeds sold it 16 times, all bought again, 2 in the same month. Every sale was the
distress rule's, and all but one had the freight plan() orders a first station for. `Freight.mayRetire()` now also
keeps the last station while selling it would leave the stations short by that rung (`wouldOrderAgain()`, plan()'s
own through `firstStation()`): after, no such sale in the playtest or any seed. RailDepotCheck 9. Ensemble 23 of 26,
as 0.9.26. LongPlaytest red on the moved path: `a building on the map moved`, the layout watch's class, which DM2
mends; FD1 touches no map code; passed by name (FD1-D).

### 0.9.40 — R0e, research: the household's basket by year — 2026-11-07, ready, see docs/queue/R0e-notes.md
A city founded the 1900 way (off until R1d) keeps the household's basket of its year: `consumption.json`'s new `years`, knots
at the census years and today's from 1971, read by `Consumption.yearAt()`. Bread: 51% bought in 1900, the rest baked at home
from grain at the same calories (the shops' basket, `CityBasket.perHead()`). Light and heat: R0c's `HomeFuel` shares are the
year's, 96% of the homes on lamp oil and half on a coal stove in 1900, none by 1961 and 1971, and a home burns the Department
of Labour's 1900 family budget's gallon of coal oil and eighth of a ton of coal a week (19.70 L and 0.491 t a month, were
25 L and 0.7 t est.). Cars: the ownership ceiling takes the year's registrations per household, none in 1900, .22 in 1921,
.62 in 1951. The homes' held fuel sale crosses a save and is reset with the world. Sources: Canada Year Book 1918, the 1941
and 1951 censuses, Historical Statistics of Canada and of the US (Crown copyright expired, Open Licence, public domain).
BasketYearCheck. A default city's trace is main's to the byte.

### 0.9.39 — FX9, ground bought inside an open cell gets the cell's own streets — 2026-11-07, ready, see docs/queue/FX9-notes.md
Jerus, 2026-10-23, on FX6's ★1: "Extend the streets". Ground the city buys inside a cell already open now takes that
cell's own ring and streets, laid from what its opening chose (`DistrictPlan.Builder.cellsOnGrown()`) and joined to
the main network; nothing standing moves, and the new ground fills from the next month. MapCheck 2c's full district
places all 3,356 of its houses (3,188 before), its bought plots in open cells built on 533 of 667 against 233; the
playtest's m4000 city packs 462 fewer at the rim. The map's alone: the trace byte-identical, no ensemble. LongPlaytest
at 2,400 months is red by DM2's class (m1209, 20 boxes: a way FW11 kept clear, cured by a departure): FX9 moves where
those fall (over 4,000 months 99 move pairs against main's 102); ★1, pass it by name (recommended).

### 0.9.38 — R0d, research: the 1901 wage ladder and the arrivals' skill mix by year — 2026-11-07, ready, see docs/queue/R0d-notes.md
A city founded the 1900 way (off until R1d) pays 1901's wages: `WageLadder` puts each pay rung on its nearest 1901 comparator,
men's earnings at regular work (labourers $256.29, electricians $518.12, draughtsmen $723.72, civil engineers $1,316.31, bank
managers $1,784.37; the 1901 census's Bulletin I and the Canada Year Book 1907; the elite rung est.), a census dollar a founding
dollar: the unskilled wage .24 of today's, an engineer 5.1 labourers against 2.4. The labour market, the allocator, the pension's
base and the grant, the founding rents and the depot's founding quote take the city's ladder, laid at founding and on load,
nothing saved. Its arrivals come from the year's skill mix (`ArrivalMix`: 1913's arrivals by occupation, 1953's, today's model
in 2021): in 1913 three in four hold no diploma and come at the going rate, graduates bought as today on the year's ceilings.
WageLadderCheck, ArrivalMixCheck; FittingCheck's bakery window 36 to 60 months, PrizeCheck's lab villages on today's ladder.
A default city's trace is main's to the byte.

### 0.9.37 — AN2, AN1's leftovers: the D$ the goods are struck at on Trade › The currency, and the Earth playtest — 2026-11-06, ready, see docs/queue/AN2-notes.md
Jerus, 2026-10-23: "Queue both, small". THE RATE card on Trade › The currency shows, under the D$, the D$ the
city's traded goods are struck at (AN1's lag) and how far it sits from the rate, closing 1/36 of the gap a month
(`Game.struckFromRate()`, a kept scope of its own; PassThroughCheck 7: the words hold every month, to 2e-16 in
logs). Nothing in the model reads it: the playtest's trace is byte-identical, no ensemble. The Earth playtest at
Rotterdam, 4,000 months: the anchor holds (prices +3.9% a year, the world's pace; the D$ 22% under parity, never
at its guard; 973,877 people), but the city holds at 10-13 thousand people for 97 years (m618-m1778) before it
grows (★1, a diagnosis recommended).
</content>
</invoke>

### 0.9.36 — R3b, research: Policy › Research's Overview and Funding — 2026-11-06, ready, see docs/queue/R3b-notes.md
Policy › Research opens on an Overview (each field's researchers, the labs', the idle, what is in reach and what it
touches, by school; the month's bill and prizes; found here and from abroad) and a Funding page: a card a field, its
grant and prize staged through Policy's tray, the schools' room and the least prize that brings a lab marked on the
dials, rows now and after down to the finds here over ten years, a chance or a count from 400 draws of the hidden sizes
and never the city's own (ResearchPreview, research-design §6.2). ResearchPreviewCheck holds §5.4's two cities to the
study's figures within their Monte Carlo error; a prize plays the game's own chase (★1). The hub has its sixth card,
each research school its posts line, Spending a Research line and the prizes in Subsidies, every city payroll the
research posts. From the reviews: posts struck after the demolitions, the month's counts saved, a find's labs' share
owed as arrears when the books did not close. A default city's trace is R5's to the byte.

### 0.9.35 — XR5, the currency regimes' rest: the hold pays the pressure, the tied path, the overshoot both ways, a thin vault's warning — 2026-11-06, ready, see docs/queue/XR5-notes.md
Jerus's calls on XR2's ★4 and ★5 and FX8's two. Under a peg or a band the vault no longer meets the month's balance: it
pays what holding the rate takes, the interventions' rule run backwards (XI1's bounded inverse), and what it dealt
fades in the rate at INTERVENTION_HALF_LIFE (holdFelt, saved in slot 147), so a weak D$ drains the vault even in a
surplus month and a strong one fills it in a deficit month; a sale it cannot afford breaks a peg, or lets a band give
way for the month. Under a peg the curve's expected dial is the tied dial's (the US's rate plus the spread), not the
inflation rule's. A broken peg lands past the shadow on whichever side it was (the franc, 2015). Choosing a peg or a
band with a vault that would not hold two years against a 10% gap, or before the city has traded a month, shows an
amber warning; the choice goes ahead. Lean, the default, moves by nothing: the playtest's trace is byte-identical.
CurrencyRegimeCheck 14-18.

### CX1 — a lighter start and a slower climb for Sonnet slices — 2026-11-07, ready, no tag (process), see docs/queue/CX1-notes.md
Sonnet slices were about half of the plan's usage: 167 in a week, 4.46B tokens, a median 95 steps re-sending 187k of context each, and the start alone 62k before a first read, 65% of it 38 tool definitions of which a slice calls six, then the skill list, `CLAUDE.md` and the deferred-tool names. The new `.claude/agents/slice.md` (Sonnet 5.5, xhigh, six tools, no `CLAUDE.md` but its own 47 lines of standing rules, 120 steps) should start a slice near 9-19k. `docs/deepseek.md` and `docs/batch.md` say to start every slice as `slice`, brief it with the files, methods and harness, size it to about 80 steps and hand the rest to a fresh one, and send a run's output to a file; each rule has its WHY from the notes' tables. By the notes' model the definition alone saves 19% of the tokens re-sent and a cap of 120 steps 37%; the bar of under 95k a step needs the climb a third lower as well. The DeepSeek test's figures moved to `docs/notes/batch-history.md`. Not yet run on a real slice: CX1-M measures.

### 0.9.34 — UP7, the speed reading as the reached speed alone; the drawer's bar and the construction tab kept — 2026-11-06, ready, see docs/queue/UP7-notes.md
Jerus's call on UP2's ★1 ("Reached speed alone, amber"). When the city falls more than a tenth short of the rung,
the reading between the speed's arrows shows the speed reached alone, in amber ("39×", not "50× · 39×"), at one
fixed width (34 px, the widest reading "0.25×" fits it), so nothing beside it moves; at pace it is the rung as
before, the same pixels. A stalled frame is counted at its clamped quarter second, so a half-second stall no longer
reads short for two seconds; a speed that prints as the rung's own words is no shortfall ("2×", not "2× · 2×"), and
one just under 1 reads "1×", not "1.0×". The drawer's pinned bar and the construction tab are drawn kept, as the
rest of the chrome: no node or tooltip made new each month. ClockCheck 6, KeptCheck 94 and 98. No model change.

### 0.9.33 — R5, research: the screens — 2026-11-06, ready, see docs/queue/R5-notes.md
What a city founded the 1900 way has found is on screen (research-design §5.5, mockups 3-5). Policy has a sixth area,
Research, opening on Found: every discovery on one timeline a row a field (hollow from abroad on history's date, filled
found here with a line to the world's date and how far ahead), what the city found itself, the recipes in use and the
equipment fitted with each verdict, and four charts over time (three new history series, kept only by a 1900 city). A
sector's Investors page has ITS EQUIPMENT: a card a piece, each kind of building's fitted count and the verdict on the
next one; the Fit pill reads the city's month and finds. A building known after the founding says on its card where it
came from and shows NEW (a chip, a violet edge, its category's dot, a strip) for a year or until the month after it is
seen; a Research Lab's card says what a lab is for (R4 ★10). City History flags every discovery. A default city gains
one Policy chip and a quiet page, its trace R4's to the byte. Overview and Funding are R3b's.

### 0.9.32 — UP6, The autosave: a skip's end, the window's close, the player's Save off the clock — 2026-11-06, ready, see docs/queue/UP6-notes.md
A multi-month skip ends with an autosave of its own last month, unfloored, asked for and not waited for (about 5 ms on
the clock), so a skip inside the 30 s floor no longer leaves the save from before it on disk; none after a skip that
stopped part-way. Closing the window autosaves like Quit ("Autosave - on close", the real city during a replay), on disk
before the game exits. The player's own Save is written on the save writer from a snapshot: the page says "Saving..."
until the write lands, then the result as before; a second Save waits for the first, the Save menu waits as Load's does,
and the writer writes a numbered slot only when the player saves there. A history that could not be written is told:
"Saved, but its history could not be written: <reason>" on the Save page, an inbox notice for the autosave (and for an
autosave that fails whole), the .bak kept. SaveSlotCheck 7e holds each; 7b and 7c.5 read the skip's end. No model
change: no ensemble.

### 0.9.31 — KP2b, The kept screens' review follow-ups — 2026-11-06, ready, see docs/queue/KP2b-notes.md
The stranger's reviews at KP2-KP7's gates, mended: a kept page redrawn with nothing new now writes nothing on its nodes,
where every page wrote 15 to 100 styles, texts, paddings and widths a month (a plain style then the full one, a `new
Insets` each draw, a binding or a cursor made again), so CSS and layout no longer run for nothing (KeptCheck 92, about
160 pages of Sectors, the statements, Bank, Finances, the fund, Trade, Policy and Zoning, Rankings and Household money).
A slider greyed under the player's hand lets go (91); HOW STRICT's line says the held step's words when a month lands;
Rankings' hover band follows the pointer after a wheel scroll (93); the yield box after Enter has its fixture (KP5 had
mended it). The last door cell of a vitals strip no longer takes a dividing rule after the pointer has passed. The
whole kept chrome's month, measured quiet ABBA against 0.9.17: about 3 ms both ways (KP3's gate's 9.34 was its load).
No ensemble: the model is untouched.

### 0.9.30 — R4, research: prizes and the Research Lab — 2026-11-06, ready, see docs/queue/R4-notes.md
A city founded the 1900 way can now pay for results as well as for work (research-design §5.3). Four prize dials, one a
field, pay D$ for a discovery made here, and only then. A prize draws Research Labs, four new Business Services buildings
of 100 research posts of one field (ids 148-151): investors build one while the purse covers the cheapest open problem's
remaining work at the post's cost and a team could finish it before the world, on the owners' money alone, never a loan.
Labs work their target after the city's own even spread; at a find the purse is split by the work each did, the labs'
share paid by the treasury into their owners' till (`TreasuryLine.PRIZES`, a transfer as a subsidy is), the schools' a
pot that buys posts beyond the grant. A field with half a lab idle for six months sheds one. Nothing moves in a city
founded the default way or with every prize at 0: the default playtest's trace is R3's to the byte. The prize cards are R3b's.

### 0.9.29 — KP7, Screens kept: the rest (Household money, Rankings), and the rebuild path retired from the clock — 2026-11-06, ready, see docs/queue/KP7-notes.md
People's Household money and the Rankings tab are drawn over last month's nodes instead of rebuilt (study UP4's KP7,
the last KP batch): Household money's grid keyed by household shape, ledger and tier, the open cell's books by the
cell; Rankings' controls, measures, rows, card and drawer by what they show, its table's canvases painted again only
when a row moves. With them every rail screen is kept, so the clock never empties a page, holds its height or settles
its scroll: that path is left to the menu's own screens, which the clock never redraws (`UserInterface.rebuiltInPlace`
counts it; KeptCheck 88 holds 17 screens to none over three months each). KeptCheck 82-90 compare both pages with
pages built new through every view, cell, board, measure and a read of the saved cities landing; a month on Household
money fell from 16-18 ms to about 3, on Rankings from 9-11 to about 3. CLAUDE.md: a screen section draws through Kept.
No ensemble: model untouched.

### 0.9.28 — R3, research: posts and discoveries — 2026-11-06, ready, see docs/queue/R3-notes.md
A city founded the 1900 way now finds discoveries of its own (research-design §5.1-5.2). Four grant dials, one a
field, buy research posts at the post's cost (D$ 18.2k a month in engineering at today's wages, §1.8) within the
schools' room, 2.7 posts per university-band staff member; the posts are jobs in the labour market, and the treasury
pays their wages and the labs' costs as a line of its own (`TreasuryLine.RESEARCH`). The schools' staff research 40%
of their time for nothing. Each field's researchers spread evenly over its open problems; each problem's work piles up
until it reaches a size drawn from the city's seed (`Research`), and the inbox says so, here or from abroad on
history's date. A find is known in the city from that month (its recipes, equipment and buildings), and a law find
opens its Policy lever up to four years early. Nothing moves in a city founded the default way or with every grant at
0: the default playtest's trace is main's to the byte. Policy › Research, the screen, is R3b.

### 0.9.27 — KP6, Screens kept: Government, Trade, Policy and zoning — 2026-11-06, ready, see docs/queue/KP6-notes.md
The Government tab, Trade & the World with its partners page, and Policy with zoning's pages are drawn over last
month's nodes instead of rebuilt (study UP4's KP6): Government's Overview, books, lists with who pays each line, debt,
Revenue, Spending and Output; Trade's six pages, the river, the exchange, the partners' table, a nation's page and a
good's board; Policy's hub and every area's page, zoning's ground, each zone and the forest law - each page keyed by
what is open on it, each row that comes and goes by what it shows. Policy's dials keep the player's hand across a
month: each dial card is keyed by its lever, so a card that comes in front of a held dial takes nothing from it, and
the effects read the held thumb. Trade's count-up and bars grow only at 1x-10x, as on every kept screen. KeptCheck
69-81 compare each kept page with one built new through every page, fold, line, nation, regime and staged change; a
month on Government's Overview fell from 12-21 ms to 3-5, Policy's rate page from 16-27 to 4-7. No ensemble: model
untouched.

### 0.9.26 — XI1, the intervention bounded — 2026-11-06, ready, see docs/queue/XI1-notes.md
A purchase or sale of dollars now moves the D$ a bounded amount: 2% for each 1% of a year's output up to a tenth of a
year's output (`ForeignAccounts.INTERVENTION_LINEAR`), and logarithmically past it, so each further dollar moves the
rate less (`interventionMove()`; GD0 §4.5, Jerus 2026-11-02). Jerus's Rotterdam bought 4.5 years of its output in a
month and its D$ went ×11,600. The same purchase now moves it ×2.6, where the old rule gave ×8,100 (`InterventionCheck`,
on a bare currency and on a played town). Under the bound every figure is the old one to the bit. Past it, the central
bank's defence still takes back its share of a fall, and sells more dollars to do it. Trade's buy-or-sell card warns past
the bound: "This purchase is 4.5 years of the city's output". The default playtest is the same to the byte until month
2,119, where its war chest bought 11% of a year's output. The ensemble scores 23 of 26, as 0.9.23 did.

### 0.9.25 — KP5, Screens kept: Bank, Finances and the fund — 2026-11-05, ready, see docs/queue/KP5-notes.md
The Bank tab, the Finances tab and the city's fund are drawn over last month's nodes instead of rebuilt (study UP4's
KP5): the Bank's Overview and six pages in both views; Finances' hub and every area and page - the position, the book
with a line's page and Close it now, Borrow at home and abroad with the ask and the auction, Money, the bond market and
a bond's book, the foreign default and debt result pages; the fund's Portfolio, Search, Activity, Rules & cash and a
security with its ticket - each page keyed by what is open on it, each row that comes and goes by what it shows. The
curves, the desk's pictures, the buyback ladder, the auction and the column charts are told their figures and drawn
again only where one moved; the boxes keep the player's typing, caret and focus across a month; Bank's pops and gauge
and the fund's count run only at 1x-10x, as on People, History and Sectors. KeptCheck 55-68 compare each kept page with
one built new through every page, view, choice, fold and box; a month on the Bank's Overview fell from 16-19 ms to 5-8,
Borrow's from 17-24 to 8-10, the fund's Search from 106-173 to 58-71 (its long lists: FP1). No ensemble: model untouched.

### 0.9.24 — R2, Research: the catalogue and the world's dates — 2026-11-05, ready, see docs/queue/R2-notes.md
Research has its catalogue: `research.json`'s 89 discoveries (the first study's 40, the 1900 study's 48 and L5, the
Canada Pension Plan), each with its field, kind, history's month, what it needs first, whether it carries a licence fee
and the work it takes by the study's rule; the law rows carry the Policy levers' own dates (`ResearchCatalog`,
`ResearchCheck`). Every catalogue code in `buildings.json` now resolves to history's month (`knownAt()`): in a city
founded the 1900 way the tractor is known from June 1917 and the oxygen converter's recipe from November 1952, where a
code was never known, and the 29 buildings that did not exist in 1900 are dated by the discovery that opens each (the
Container Terminal by E5, the cracking units by PE11); the Oxygen Steel Shop stands from 1900. A city founded the
default way reads none of it: the playtest's trace is unchanged. The rest of the brief is queued: buildings ordered only
on their dates (R2b), licence fees (R2c), each entry's old way (R2d, R2e), medicine (R2f), the near-future list (R6).

### 0.9.23 — R1c, Research: recipes as data — 2026-11-05, ready, see docs/queue/R1c-notes.md
A building can know several ways to run (`buildings.json`'s `recipes`; `Recipe`): the top level is today's, the
default, and a recipe states only what it changes. In a city founded the 1900 way (off until R1d) each month the
fitted and the unfitted buildings of every stack run the best recipe each can at the city's prices (`Recipes`,
`SpreadPlanner.cityValue()`): the fitted the recipes that need the template's piece, the rest those needing none;
the template's figures are their mix, saved by template id, and a recipe piece pays on the two recipes' difference.
Research-1900 §3's rows with no form get their piece and their 1900 way: beehive coke, pick-and-powder coal,
hand-loaded pits, hand-drilled quarries and copper, shaft-kiln cement, groundwood and sulphite pulp (kraft from
1907), rope-and-tub unloading, Bessemer and open-hearth steel. A city founded the default way chooses nothing,
but its farms now buy their tractors' diesel and petrol (R0c ★5), 4% of their output: the trace moves, and the
ensemble scores 23/26 against 24/26, A3 short in two seeds' tails (docs/ensemble/R1c.md). RecipeCheck holds it.

### 0.9.22 — R1b, Research: the fit acted on — 2026-11-05, ready, see docs/queue/R1b-notes.md
Equipment is now bought and fitted (research-design 2.2 steps 5-6), in a city founded the 1900 way
(`Founding.withUnfitted()`, off by default until R1d, saved). Each month a sector's next building is weighed
against its best fitting that pays in `SpreadPlanner.best()` (`EquipmentFit.choose()`), one fitting on site a
sector; the goods are drawn at the city's market by the builders and the work priced a point, paid by the owner
and earned by the builders on the investment line; a job on site (`Fittings`, saved) is worked by their crews
after the repairs and before the sites, and the building counts fitted when its points are done. A depot's motor
trucks join the fleet. New buildings come without each piece that does not pay at their finish. The player's Fit
(the city pays) is a pill on a business's kept Investors page. R1's review: the 1900 forms said again after the sites
advance, so a reloaded twin keeps step, and cleared on New Game and a load. FittingCheck holds all of it; the
default playtest is main's to the byte.

### 0.9.21 — KP4, Screens kept: Sectors, the list and a business's five pages — 2026-11-05, ready, see docs/queue/KP4-notes.md
The Sectors tab is drawn over last month's nodes instead of rebuilt (study UP4's KP4): the list and every card, and a
business's frame and five pages in both views - Operations of every kind (the plant, the tonnes, the refinery, the
materials industries, the oil industry and its reserve, Freight by division, the shelf, what it charges), Income and
its waterfall, the balance sheet, cash and credit, the statements, the investors - each page keyed by the business,
the page and the view, each row that comes and goes by what it shows. The refinery's and the materials' pictures and
Freight's legs are told their figures, not rebuilt; the reserve's dials keep the player's hand across a month. The
count-up counts only at 1x-10x, as on People and History: faster, the month's figures are set at once, and a count
still running is stopped. KeptCheck 47-54 compare each kept page with one built new through every sector, page,
view, division, fold and column; the list's month fell from 22-28 ms to 7-9, a business's from 11-31 ms to 3-7
(KEPT_SECTORS_MS 18, KEPT_SECTOR_MS 15). No ensemble: the model is untouched.

### 0.9.20 — DT1, The same code, another city: what in a month reads the machine — 2026-11-05, ready, see docs/queue/DT1-notes.md
Nothing in a month reads the machine. BA1's "the same code gave another city twice under load" was two probe runs
started without `-Dcbs.world` in a worktree with no `data/`. With no world file the city has no world market and
trades on the literals: another city, and nothing said so. Rerun on BA1's commit with and without the file,
BA1's numbers come back to the digit (month 125 against 61, 1,067 people against 909). The month moved under no
JVM setting tried, for FloatLinkCheck's town and the ensemble's city at 600 months, bit for bit: every identity
hash one, `-Xint` and C1 alone, one or 32 processors, a common pool of one, soft references cleared at every
collection, the serial collector, and ten autosaves against one. New: DeterminismCheck plays a town and an Earth
city in two child JVMs set up as opposite machines and compares them to the bit. Its control, a child with no
world file, is another city from month 2. `WorldData.locate()` now says once a run, on stderr, when no world
file is found. Ensemble not run: the month is unchanged.

### 0.9.19 — RT1, A building counted in its sector's retirement measure — 2026-11-05, ready, see docs/queue/RT1-notes.md
Agriculture's and Food Processing's spare-capacity rule weighed what was spare in money (each good at its export
floor) against a building counted in tonnes or kilograms, so at the founding's price level no farm or food plant was
ever sold by it. Now a building is counted in the same money (`Agriculture.unitsOf()`, `FoodProcessing.unitsOf()`),
the rule as farms first had it: a founded town sells one of its two Mixed Farms in its first years when it loses
money with output ahead of demand. And a bond holder left within a rounding of the face moved holds none
(`Debt.moved()`): a recall struck an ulp short left the businesses 4.4e-16 of a city bond, read as paper worth 0.93
of face at one price level and 1 at the other. PriceLevelCheck 8 is green (the played horizon 103, a tie at 104:
BS1). AgricultureCheck 5, FoodProcessingCheck 7, HoldersCheck 14; FoundingYardCheck 4, MonetaryCheck and ScaleCheck
re-caused; CentralBankCheck 21 and MapCheck 2d passed by name. Ensemble: 24 of 26 criteria (0.9.16: 22).

### 0.9.18 — KP3, Screens kept: Build and the construction page — 2026-11-05, ready, see docs/queue/KP3-notes.md
Build and the construction page are drawn over last month's nodes instead of rebuilt (study UP4's KP3): Build's
Overview, every category and market page, the stopped pages (no land, deposit, coast, river, crossing or licence),
the funding and fell-short pages, each building's card and each part of it that comes and goes, a scope keyed by
what it shows; the construction page's Sites, Timeline and Demolish tabs the same, the timeline a picture told its
figures. The order bar is filled once a draw, not once a card. A kept control keeps the player's hand: automatic
building's dial held across a month, the cap chips' yield box and the construction page's find box keep their
focus, text and caret; a tile, door or card's (i) under a still pointer keeps its hover look. A move between Build's
pages is an arrival, as before. KeptCheck 36-46 compare each kept page with one built new through every page, ring,
order, pin and tab; Build's months fell from 15-30 ms to 4-6 ms, the construction page's from 8-17 ms to under 2
(KEPT_BUILD_MS 12, KEPT_CONSTRUCTION_MS 4). No ensemble: the model is untouched.

### 0.9.17 — KP2, Screens kept: Land, Services and Infrastructure; the controls' rule; KP1's hover kept — 2026-11-05, ready, see docs/queue/KP2-notes.md
Infrastructure, Services and the land office (with its funding and fell-short pages) are drawn over last month's
nodes instead of rebuilt (study UP4's KP2): every page, sub-page, card, offer and row a scope keyed by what it
shows; FlowCurve, ScaleRows, CauseBar, EffectScale and CohortBars pictures told their figures. A kept control keeps
the player's hand: the transit fare's slider is never set while held, so a month landing mid-drag leaves the thumb,
its reading and "what it would do" where the hand is; a field with the focus keeps it, its text and caret. A row,
door or card under a still pointer keeps its hover look across a month (KP1's gate review). A closed fold on
Services builds nothing. KeptCheck 21-35 compare each kept page with one built new through every page, division and
fold, hold the slider and the hover across months; the three pages' months fell from 9-20 ms to 2-7 ms
(KEPT_INFRASTRUCTURE_MS 9, KEPT_SERVICES_MS 13, KEPT_LAND_MS 5). No ensemble: nothing outside ui/ changed.

### 0.9.16 — BA1, every business may build ahead — 2026-11-05, ready, see docs/queue/BA1-notes.md
No business is held to one order on site, nor the landlords to twelve months of the builders' work (Jerus: "why
bounded? why not let contracts flow?"). A sector orders whenever an order clears its test at the price of a point it
would pay, each building priced on the queue the ones before it leave, the cost grown by the interest over the
order's whole wait and, while contracts are dear, once more by its own multiple ("stop trying to place orders until
contracts arent so expensive": a business can wait). The builders keep one depot on site, the refiners one crude unit.
The ensemble scores 22/26 against 0.9.12's 24/26. A2's spell is 14 months against 27, 40,000 people come at m878
against m1,038, and the final city is 572,286 against 323,765. A3 misses by a month in one seed, R3 in four. Known-class
lines pass by name at the gate: LongPlaytest's map finding (Jerus: "Ship it, pass both"), MapCheck's moved boxes (DM2),
PriceLevelCheck 8's drift (RT1, BS1) and DenominationCheck's twin, a price tie in the bond book (OB1).

### 0.9.15 — R1, equipment as data and on each building — 2026-11-05, ready, see docs/queue/R1-notes.md
The first part of research's recipes and equipment, built off. `buildings.json` gives a building the equipment it can be fitted with:
the electric motor drive on the 18 factories (it ends R0c's steam), the motor truck on the Truck Depot (the carts' horses) and the
tractor on three farms (the farms' horses; its date is the research catalogue's, so it is not known yet), each with what fitting it
buys, its work and its life. Each stack of buildings counts the ones still without each piece, and the count is saved; R0c's shares
are set from the counts each month, weighted by the buildings' power, land or truck room. The payback rule (a piece fitted only when
what it saves over its life repays its cost and clears the interest hurdle, as a new building's) gives each piece a verdict at the
city's prices, read on demand. Every building in a played city is fitted, so the default city's trace is unchanged. EquipmentCheck
holds it. Next: the fit bought and ranked with new buildings (R1b), recipes (R1c), and the 1900 city switched on with R0d's wages (R1d).

### 0.9.14 — R0c, the 1900 mechanics as forms — 2026-11-05, ready, see docs/queue/R0c-notes.md
The 1900 mechanics of research-1900 §4 are built as forms, each a share of a sector or of the homes that runs the 1900 way, and
all are off: 0 in every played city, so the default city's trace is unchanged, until R1 sets them from each building's recipe
(and R0e the homes'). A farm on horses feeds them 22% of its own crop and needs 1/(1-0.273) of the hands; Freight's Haulage on
horse and wagon carries its city leg by hired teams (10 t a team-month, two horses eating 0.29 t of crops each, one carter),
with no diesel and no trucks; a factory on steam draws nothing from the grid and burns 1.8 kg of coal a kWh instead; a lamp-lit
home buys 25 L of lamp oil a month and a stove-heated one 0.7 t of coal, from the grocers, a bill of its own. Forms1900Check
holds each form, with the money's audit closed every month. Found on the way: the drivers' petrol may be counted twice in the
households' spending (PD1, queued).

### 0.9.13 — R0b, causes of death in Health — 2026-11-05, ready, see docs/queue/R0b-notes.md
A city's dead now have causes (`CausesOfDeath`): typhoid, babies' summer diarrhoea, the childhood outbreaks, TB, mothers at
home births, pneumonia and the 1918 influenza, each at its 1900 rate and falling on Canada's own dates - typhoid with
chlorination by 1915, TB to 1948 and with streptomycin, mothers' deaths with sulfa and penicillin - to nothing by 1980; a city
short of water, food or general care dies of them sooner than history did. For teens, adults and the old they add to today's
rates; for babies and children, whose unserved rate childcare's swing already holds at 1900's, they name their share of that
excess and history takes it away (an unserved baby dies at 21 times today's rate by 1980, where it died at 40). A 1900 city
loses about 17 per 1,000 a year, as Canada did. The influenza kills 0.6% of the people from October 1918 and puts a quarter
off work in its waves, with an inbox notice. Services, Health lists what people die of beside 1900's rates; People's dead gain
the part. Twelve fixtures sized on today's deaths hold the causes off; the ensemble scores 24/26, the same two as 0.9.12's,
both nearer. MapCheck 2h (DM2's) and ShortSellingCheck 7 (main's orphan-share fault, OH1 queued) pass by name at the gate.

### 0.9.12 — R0, the Policy levers on history's dates — 2026-11-04, ready, see docs/queue/R0-notes.md
A city founded in January 1900 now has each Policy lever on the date Canada first had it (`PolicyDates`): the profit tax
1916, the income tax 1917, the minimum wage's floor 1918, the sales tax 1920, zoning 1924, old-age pensions 1927, student aid
1939, EI in August 1940, the health premium 1947, the pension's contribution 1966; the property tax, fees, fares, food
assistance and the rest are open from founding. Until its date a lever is shut and refuses a setting, and the Policy screen
draws it shut with when it opens; on its month the inbox gives Canada's first terms and the lever opens - the three income
taxes at the founding rate (15%), the promises at zero, the wage floor at the going unskilled wage. Each city's openings are
saved (R3's law finds will move them); a save from before R0 loads with every lever open. Harness fixtures whose premise is a
lever, or whose condition the untaxed 1900 city does not give, open them; the playtest runs on history's dates.
The ensemble scores 24/26 against 0.9.6's 22/26. Two lines its 1900 city is the first to reach in main's code pass by
name at the gate (Jerus: "if checks were not caused by its own code, then it should always pass"): SlopeCheck's "a
building on the map moved" (DM2's) and PriceLevelCheck 8's farm never retiring at 1900 prices (RT1, queued).

### 0.9.11 — CM1, the replay's camera loads its whole move first, then runs on a click — 2026-11-03, ready, see docs/queue/CM1-notes.md
In replay mode a glide (3), a fly out (O) and a fly in (I) now load first: the map says "Loading the move... N s" while
every view the move will show is painted, with no time cap and the map's pictures held, then "Ready - click to run", and a
click or a key runs it (Escape cancels), so a screen recording can start first. Measured on an Andorra recording
(`ui/ReplayMoveProbe`), black frames went from up to all of a move to none: a glide across 119 months, black in all 295
frames and 5,256 asks of the map's worker before, ran with no frame unpainted and nothing asked; loads took 5-15 s. Left
for CM2: the globe near the city still draws part of the planet from its coarse 7.4 km picture while it moves (blurry, not
black), and the half resolution on the move. ReplayCheck 5d runs a move in the real window, off screen, and asserts every
frame shows a view the load painted (a run between them asked the worker on a busy PC). The normal game is untouched.

### 0.9.10 — WN5b, WN5's review follow-ups: the map's hover priced off the screen's thread, and three wordings on the land and the rate — 2026-11-03, ready, see docs/queue/WN5b-notes.md
The expanded map's hover over a block that may be picked prices it on its own thread from a copy of the land office
(LandMarket.quoter(), under a millisecond to make), and its card says "Pricing the block…" until the price is in: since
WN5 a quote near a foreign coast splits the block by seller, measured at 45 ms to 5.3 s by level (LandNationsCheck 12).
A purchase's receipt names the island in a sentence of its own ("It lies on Island 2, which no port links."), and its
sellers' shares round by largest remainder as the card's do (three thirds read 34, 33 and 33 on both). Trade's real
effective rate names the partners it weighs ("Weighs Germany 50% · Japan 25% · United States 25%"), from the one getter
the rate is made of (RealDollarCheck 5; WN6's fallback for a money that never changed is taken by none of 196 nations on
today's file). WorldMarket.refill() marks its fills fresh only after the curves are built. A click that picks a block,
and the month's re-measure of the picks, still split on the screen's thread: WN5c, queued, measures them first.

### 0.9.9 — CB1, the central bank's strictness measured over twelve cities — 2026-11-03, ready, see docs/queue/CB1-notes.md
CentralBankCheck 21's "very strict holds prices lower than Standard" was one probe city's path, re-picked six times as
batches moved it; it is now read over twelve founding shapes (`STRICT_SHAPES`: 40 to 43 houses, 3 to 5 months, the
playtest's seeds 0 to 11, the probe city's among them), each played to month 600 and twinned 240 months at both
settings: very strict under Standard at the median and in `STRICT_SHARE` (three in four) of them, with a fixture that
reverses cities by hand (green with one, red from four). On 0.9.8 ten of twelve hold, the median 0.42 points a year
under; two shapes run the other way, moved overnight by LD2 to DM1 while the probe city held. The very loose twin, the
fourth game, the stop and trust keep the probe city. CentralBankCheck takes about 153 s, 70 to 80 s more.

### 0.9.8 — DM1, boxes moving after a reserve: the wall events found, the fix held for a journal — 2026-11-03, ready, see docs/queue/DM1-notes.md
No change a player sees: MapCheck's comment and DM2's brief. DM1 traced FC1's moved boxes (MapCheck 2h, 12 and 23 four
months on) to FW11's way kept clear for a street piece the buildings wall in, which is worked out again from each
month's arrivals, so it drifts (6, 5, 20, 22 plots) and first-fit cascades each change into moved boxes. A planner fix
that dated the way from the replay alone stopped the drift, but moved 40 boxes of a real city in SlopeCheck 9 (m608 to
m609, after a land purchase re-formed the street pieces), so it is not shipped (it stays in the branch history, commit
77e40c87). MapCheck keeps FC1 off through section 2h, its comment now naming the wall events (2d four months on and its
yard that goes, 2h's reserve month) and the drift. DM2, queued, dates the ways in a journal in the map's sidecar.

### 0.9.7 — FC1b, the foreign contractor's book and overtime after FC1 — 2026-11-03, ready, see docs/queue/FC1b-notes.md
In the builders' trap a cancelled order now comes off the foreign contractor's book by its points left (a depot of
the builders' served first, never on his book, excepted). Before, he kept building a cancelled order's points at his
price, and a cancel and restart put them on his book twice. A rushed site's overtime is now worked and paid on the
city's own crews' part of its share alone. Before, the city paid its households overtime for hours his crews worked,
and the builders earned points nobody worked. With no contractor the month is the same to the bit. ConstructionTrapCheck
9-11 cause each case: the cancel and restart, the rush beside him, and a city saved mid-trap whose next month matches
its twin's. The playtest's trace is byte-identical (no ensemble). Both fire only in a city in the trap.

### 0.9.6 — BD1, the bank's discount re-struck where an issue or a trade releases it — 2026-11-03, ready, see docs/queue/BD1-notes.md
The bank's equity is its parts again after it buys the city's paper. Its unearned discount on that paper is re-read
from the debt book at every refresh, and twice the book's figure moved with nothing to book it: a line reopened at a
premium let the proceeds over face eat the line's discount, the bank's settled share with it; and the desk handed the
bank the whole line's discount while the book counts the settled part's, which differ whenever a sale is unsettled.
The next refresh moved its equity with no cause (SectorStatementCheck on FC1's path: 7.06 in month 135, the parts off
in 226 of 479 bank-months). The bank now re-strikes it where it happens (Bank.restrikeCarriedDiscount()), a named
cause routed to retained earnings as BK1's is; not at the buyback or the call, where the settle's payment already
cancels a piece bought back before its settle (the gate's finding). HoldersCheck 13 proves the three cases in a city
and its twin; SectorStatementCheck plays FC1's builders' price again, 0 of 479 off. The trace moved in one row of the
bank's; the ensemble passes 22/26, as 0.9.2.

### 0.9.5 — LD2, the wanted posts' bounds after LD1 — 2026-11-03, ready, see docs/queue/LD2-notes.md
A business's bid for workers now lifts only its own band, and never past sqrt(2). LD1's refused posts were priced
against the workers they would have taken from the band below, which bid the diploma band up by 7% on average (48% at
most) in most months it asked nothing, and took bands that asked past LD1's own bound, to 1.9x. They are now priced
against the workers the posts that exist give, capped on the month's own posts, and a band no migrant can come for asks
nothing. The comments and WantedPostsCheck 9 now say the asks are priced the month they are made. A replay's history
cut no longer keeps a company's series from before it listed. Ensemble 24/26 against 22. Eight harnesses whose young
towns the new wage moves play without it until LD3. The hands-off bank's failures are not LD1's (5 of 12 seeds without
its bid, 3 with); the sawmills cause them, queued as BF1.

### 0.9.4 — DZ1, the trade by partner in the money of the day — 2026-11-02, ready, see docs/queue/DZ1-notes.md
A currency reform now carries the city's trade by partner. Its history rounds each finished year to a grid in money,
and the grid followed the price factor but not the reform's unit: after a reform by a hundred it was a hundred times
coarser, the reformed city's cells rounded apart, and the January terms of trade, which weigh the world's prices by
them, moved the D$ (DenominationCheck's twins parted in month 169 on the nations' file and were 5e-7 apart by month
221, under the old millionth; a worktree has no such file, so FC1 saw it only at the gate). The grid now reads the
Denomination's unit (exactly 1.0 until a reform, so no other city moves), and a reform divides what it never touched:
the month's and the year's trade by nation, every (good, nation) cell, the finished years and the save's copy of them.
DenominationCheck plays FC1's builders' price again and holds the year and the decade to 1e-9 (the twins now to
3e-15); its section 7 proves the record on bare objects and in two cities on the twelve-nation fixture reformed in July.

### 0.9.3 — GT1, faster gates: the playtest at 2,400 months, the full 4,000 nightly, main's two timing reds halved — 2026-11-02, ready, see docs/queue/GT1-notes.md
The gate plays the long playtest for 2,400 months (81 s against 149 at 4,000; the same city through m2400). The full
4,000 run once a night on main's tip: `tools/nightly.sh`, which the hourly check-in starts when `day.sh --due` says
`nightly due` (01:00-07:00), its verdict in `day.sh` and the next gate's `gate.txt`. Main's two timing reds halved
where a quiet run shows it: the month that autosaves 17.2 to 8.2 ms (the history copied on the writer's thread), the
map's month at 10 billion 5.8-8 to 2.3-3 ms (only the districts a month changed are read). ConservationCheck's food,
electricity and water laws ride on every month of the playtest, its own 156-month city gone. No two harnesses grow
the same city, so none is shared. README states no harness count; `AllChecks` writes each harness's time to
`target/checks/times.tsv`. Found: the PC's commit charge (96%) runs the gate's suite one harness at a time.

### GD0 — gold and the city's money, the study — 2026-11-02, ready, no tag (study), see docs/studies/spec-gold-money.md
Jerus asked for gold ("would massively help fx control") and the city's money chosen at founding, defaulting to the nation's,
sign and starting level with it. Measured on the regime harness's town pegged at founding: the vault runs short in month 49;
40x deeper, doubt breaks it in month 56, its vault 712 months of imports at month 48, as doubt never reads it; its deficit
(-US$753k over months 25-48) is deaf to the rate in all nine runs, so a dial defending the vault only buys capital (to month
71, at 9-12% and 13% fewer people). His Rotterdam (slot 3): a 35-year strong-side peg, and one purchase of 4.5 years' output
moving the D$ x11,600 in a month, the intervention unbounded. Gold's price is the statutes' and USGS's (the Pink Sheet's gold
is the LBMA's fix: only its 4.749% a month ships, as a dial). His four calls, all as recommended (the rate first; all four
gold batches, mines last; the city's own money styled after the nation's; the level in units per US$), queue XI1, GD1-GD4
and FM1-FM3. No model change.

### 0.9.2 — FC1, builders short: the price of a point rises, and foreign crews come when none are free — 2026-11-02, ready, see docs/queue/FC1-notes.md
The price of a point of building work now reads the builders' queue. Past nine months of work at the pace the repairs
leave the sites, every order's work carries a premium that rises smoothly to +80% with no points left for sites, each
order priced on the queue with the orders before it; the planners see it, and a depot earns it. Once the sites get
under 5% of the builders' month (Jerus's city, every crew repairing), a foreign contractor takes every new order at
twice the price, builds the builders' own depots first, is paid by them as an import of services, and stops taking
orders once the sites have points again. The build card, the Construction page's PRICE OF A POINT and NEEDS YOU's
BUILDERS row say so. ConstructionTrapCheck (new) causes the trap: the depot is built in a month, the city out the next.
Ensemble on LC3's world file 22/26 as main, three of its four reds nearer their line and S1 further; no seed met the
trap before or after. Suite green. Fifteen harnesses whose new towns the premium moved were mended; five play without
FC1 until DZ1, BD1 and DM1 (queued) mend what FC1's path reached in them.

### 0.9.1 — LC3, the nations' world without the IMF's figures — 2026-11-02, ready, see docs/queue/LC3-notes.md
world-1.bin is baked again with no figure a sold game may not ship, so the nations can reach players (0.9.0 went out
without them, IR1). Each nation's price path is now the World Bank's GDP deflator, and the US's is the BLS's CPI-U, the
dollar the game's own price level is. ILOSTAT's consumer prices were the first choice, but every one of them carries
"Repository: International Monetary Fund". A money's rate in a year the BIS has no month of it is PWT 11.0's, then the
Bank's GDP in local money over GDP in US$, which gives Somalia, Syria and Sudan their published rates. The goods' prices
layer divides by the CPI-U and moves under 0.2%. The new file has its fixture, sha, credits and licence rows; Build
EXE.bat fetches it and puts it beside the exe. The playtest's trace moves, so the ensemble ran: 22 of 26 against 23.
A latent map fault the new trajectory met is mended: houses on a resource field walled a street piece in (MapCheck 8;
MF2's EM1-M), and PlanCheck 18 is its fixture.

### 0.9.0 — WN6, nations: the screens — 2026-11-01, ready, see docs/queue/WN6-notes.md
Trade › Partners is new: who the city trades with, by nation, the month or the year (its money and D$ a unit, its
central bank's rate, tonnes, distance, land), and for a chosen good where the next unit goes - what it nets against how
much the city sells, the month's line and the world's, where each next buyer joins, the buyers taking now all netting
the same, the band's floor and ceiling named by the nation that sets each, and what moves it. A nation has a page of its
own (figures and ranks, our trade with it by good and year, its money and land, the city beside it in real 2015 US$),
opened from the table, the Overview's new partners strip or the map card. The reserves open on the vault in eight
moneys. D29: the rate card gives a real 2015 US$ in D$ and the real effective rate, now carried across a partner's
change of money (WN5-R); the GDP tooltip, the city's output in real 2015 US$. Nothing in the month reads any of it: the
playtest's eight trace files byte-identical to main's, no ensemble. Suite green (exit 0); PartnersCheck new.

### 0.8.97 — WN5, land bought from its nation — 2026-11-01, ready, see docs/queue/WN5-notes.md
Jerus: "Borders baked in; land bought from its nation", "land costs different prices purely by who you are buying it from".
On the real Earth each offer is sold by the nation its ground lies in (world-1.bin's owner layer; an area or no one sells as
the host; a foreign nation's sea only within 12 nautical miles of its land), priced at today's formula times that nation's
land factor, its land against Canada's (exactly 1): 25 published farmland prices (Eurostat, USDA, Statistics Canada, 2024)
and a fit on output a head and people a km2 for the rest (land-2024.json), taken back to 1900 on the file's output a head
and moving with it. An offer across a border is split, each part priced and paid to its own nation, from the vault's
holding of its money first; the receipt and the offer card name them ("Sold by United States 62% · Canada 38%"), and what
the city bought from whom is kept for WN6. A generated world is the host's at factor 1: the default playtest's eight trace
files byte-identical to main's, no ensemble. A Rotterdam city pays about 11 times Halifax's and ends a third smaller.
Suite green (exit 0, 167 harnesses; README's count set to 167 at the gate, beside WN7's); LandNationsCheck new: Historical meets the published ratios in 2024 to 2.7e-16.

### 0.8.96 — WN7, ships and trains to their partners — 2026-11-01, ready, see docs/queue/WN7-notes.md
The nations line's last batch: with it WN0-WN7 are whole (the world file, the nations and their paths, the map, the
market, the moneys, land from its nation, the screens, and this). Each boat and train now carries its partner, drawn
from the month's tonnes of its cargo to each nation (PartnerTrade keeps them by kind; CallPartners draws), and a boat
leaves its offing on the open exit nearest its partner's bearing: SeaRoutes gives every offing an exit per 5-degree
bearing, the open sea on it. Trains go only to the host and nations within 2,500 km by land, on the one world line.
Each lane forks at its offing toward the exits a twentieth of its kind's tonnes take (at most 8 a kind; 1-7 from the
13 ports measured), and a boat or a train under the pointer names itself and its partner ("Capesize · from Brazil").
Nothing in the model reads any of it: the playtest's eight trace files are main's to the byte, so no ensemble.
PartnerCallsCheck (new, 9 sections); a frame's boats at 10B 0.249 ms with partners, 0.227 without (budget 0.5).

### 0.8.95 — EP1, the game starts in 1900 — 2026-11-01, ready, see docs/queue/EP1-notes.md
Jerus, 2026-10-30: "1900 start date with todays tech", at "1900 price level". Month 1 is January 1900, and today's real
economy is priced at 1900's level: every nominal anchor is today's figure times the US CPI's 1900 over its 2025
(PriceLevel.FACTOR, 1/38.6) - the six wage rungs (the unskilled D$3,460 a month is D$89.56), the 68 goods, the building
costs, the opening treasury and vault, about forty dollar dials - and no ratio, rate or quantity moves: PriceLevelCheck's
twin runs four cities at the factor and at today's prices, equal within 1e-9, and seven anchors it caught are mended. The
world file still starts in 2000, so its reader stands in for the century before it: today's real world at each year's US
prices, the moneys and goods held, the eight banks on their rule; Historical replays the real years from 2000, and the real
century is EP1b's. The rankings' real dollar bridges 1900 to 2015 (x28.4). Saves before format 50 are refused. The audit's cent is
scaled too (MoneyAudit.CENT). The order search also asks the first slice that borrows (OS1: Game.largestSlice() said 0 where the
countdown found 10, month 1226, Retail's 94 Convenience Stores: a bond's cheaper rate passes a few slices the doubling stepped over).
Suite green on IC1 (0.8.94): ScaleCheck's section 6 copies the playtest's town at month 718, 1124 having sat in its bust (ST2,
folded in; a draw, of months 710-726 only 717, 718 and 722 hold: ST3 queued), PriceLevelCheck 8 to month 105 (a rounding tie at 106); ensemble 23/26 as 0.8.91.

### 0.8.94 — IC1, the builders' idle crews free for other work — 2026-11-01, ready, see docs/queue/IC1-notes.md
After a boom the builders go idle at their core crew and lay off most of their posts, and the staffing gate counted those
posts as spoken for (0.7.17: they "are hired back when work returns"), so its spare was the unemployed less the crews:
8-11 sectors stood at "the city could staff 33%", nothing was ordered and the crews stayed laid off (XS1: seed 11 held
1,300 months at 20,000 people). Now an idle builder's laid-off posts are spare for every planner's gate (Sector.staffing());
a working builder's, and other sectors' withheld posts, stay spoken for. Over the 16 AUTO2 seeds the town is 77% larger at
m300 and passes 40,000 at m976 against m1,033, the median end unchanged (335,718); seed 11 passes it at m770. A 12- or
24-month grace before the crews are spare was measured and not taken: the slow seeds are the tail, reshuffled. A founding
depot's village now opens its shop. WantedPostsCheck 11 causes the trap and shows it released; nine harnesses' fixtures
cause their conditions again on the moved paths. ScaleCheck's scaler now copies Freight's railway shares as shares (its
copy hauled K squared tonnes once the town had a line), and section 9 holds every sector in both copies, a building
being one size at any K (SK1); City History's kept page follows its frame's height, where it stood 4 px short (KH1).
Ensemble 22/26 (LD1 23/26: A3, one seed at its boundary).

### 0.8.93 — OV1, a well that opens the month two wear out keeps its own month — 2026-11-01, ready, see docs/queue/OV1-notes.md
Latent on main, met by LD1's path (WellCheck 4, the three red lines Jerus passed on "Ship, OV1 next"): `Oil.view()` nets the
wells standing against the stored vintages as one figure, so when a well opened in a month two wore out it dropped one of the
old vintages and never recorded the fresh well; the old well went on standing at its worn-out profile and was retired the month
after. `Game.retireWornOutWells()` now strikes the vintages before the month's retirements (a well opened so far is a vintage
of its month) and after each kind's (a well opening later is not netted against them). The line LD1's slice found, the strike
after alone, mends WellCheck 4 and not the other order; section 16 (new) causes that one, five wells with two a month short of
their life, and neither strike mends both alone. The default playtest's trace is main's but for its run time, so no ensemble.
Nothing new is saved; no format bump. WellCheck is green.

### 0.8.92 — TR1, replay a recorded city (the trailer's camera tools) — 2026-10-31, shipped, see docs/queue/TR1-notes.md
"Record this city" (the Menu, kept in the save) keeps every month - the save and the map, gzipped - in recordings\<id>\, written on
SaveWriter's thread; the month pays only the save's fill (3-5 ms on a 78,000-person city), about 0.2-0.5 MB a month on disk, and a
rewind rewrites from the month played on. The player's input is logged beside it for TR2's ghost. "Replay a recording" opens any
month on a throwaway copy in its own scratch folder, so nothing sticks and no save or slot is written: a time bar plays both ways
at 1-16 months a second (the map swapped while moving, the month loaded whole at rest, 0.2-0.8 s). Cinematic mode (C) hides the
chrome and the cursor, and a button sizes the window to 1920 x 1080. On the map: the wheel and W A S D ease, a drift, a glide
from view A to B through time (1, 2, 3), a fly out to the whole Earth and back (O, I), and faint GDP and population lines behind
the city (G). Recording is off by default and changes no month (ReplayCheck 6): no ensemble.

### 0.8.91 — LD1, a business short of workers bids the wage up — 2026-10-31, ready, see docs/queue/LD1-notes.md
Jerus's loop, from his own city (2026-10-31: "if the reason is not enough workers and the business can... then it raises its
wage?"): a building the staffing gate refuses posts no jobs, so its band's wage never saw it and the band's migrants had no
reason to come. Now a planner's staffing hold carries its test, and the posts of the bands it is short in are priced into
next month's wage as if offered (WantedPosts): only while the building would still carry the interest on its whole cost
at prime at the higher wage, never past the band's own posts again (the wage at most 1.41x from the bid), rebuilt each
month so it decays when the gate passes. A hold the builders' laid-off crews alone cause asks nothing (XS1's trap, IC1's).
Over the 16 AUTO2 seeds the Machine Works' longest young-city wait falls from 132 months to 40 at the median, cities pass
40,000 at m1,033 against m1,066 and end 3% lower; seed 11 passes it at m973 on a moved path. Saved (no format bump); the
People page's skill ladder names the posts priced in. WantedPostsCheck (new); eleven harnesses' fixtures cause their
conditions again on the moved paths; WellCheck 4 meets a fault of main's, queued as OV1. Ensemble 23/26 (0.8.88 22/26).

### ST1 — why ScaleCheck's town stalls since HD2, found — 2026-10-31, ready, no tag (study), see docs/queue/ST1-notes.md
The stall is the fixture's, not HD2's. Section 6's town never grew by its own plan: on 0.8.75 its growing months were a
public-works boom (cemeteries, police, buses, a health centre from m1,066, paid from a 3.0M treasury), and it fell from
8,104 at m1,200 to 5,254 by m2,500, dry from m1,165. On HD2 the town is ahead until m730, then 8% bigger, so it takes the
advisor's police at m731; their running costs (1.29M) and 1.03M less tax leave 390k for the m1,066 order and no boom. One
switch at a time, at m1,200: main 2,789; the coupon to the till 2,801, none 4,150, untaxed 3,233; no police 3,557; no
running costs 3,990; 0.8.75 8,104. No ensemble city is on that path (HD2's slowest: 15,178 at m900, the fixture 3,542).
Beneath it, the staffing gate holds the founding town (0-48% staffable, 29% unemployed, idle crews, flat wages): off from
m0 the town is 34,105 at m900, from m600 nothing changes - LD1's and IC1's ground. ST2 rescans section 6 after them.
No model change.

### 0.8.90 — CD8, the city borrows in any of the eight moneys — 2026-10-31, ready, see docs/queue/CD8-notes.md
The city sells bills and bonds abroad in any of the vault's eight moneys, not only US$ (Jerus, 2026-10-23): each on its
own money's curve - its central bank's policy rate (XR4), the city's one country premium and the term premium - sold to
the world as dollar paper is. A piece keeps its books in its own money and is read in D$ at the month's rate; its
coupons and face are paid at that rate, CD7's exchange line moves it by the D$'s move and its money's cross, the buyback
prices it on its money's curve, a piece falling due rolls into paper in its money, and proceeds held as reserves go into
the money borrowed (★). Borrow › Abroad picks the money, each one's fair yield beside it and the risk in words; the book
tags each piece with its money. A money with no rate this month is not offered. DebtMoneysCheck (new). No save key and
no format bump (the piece's money rides in its saved record). The default playtest's trace is byte-identical to main's,
so no ensemble; the suite exits 3, main's recorded reds only.

### XS1 — seed 11's stall under XR4 found at its cause — 2026-10-31, ready, no tag (study), see docs/queue/XS1-notes.md
No rate of XR4's holds AUTO2 seed 11 at 20,000. The staffing gate's own rule does: an idle builder's laid-off crews count
as spoken for (0.7.17). After a boom the builders stood idle with 3,187 crews laid off against 3,074 unemployed, so 8 to
11 sectors held at "the city could staff 33%" in 314 of 381 months, nothing was ordered and the builders stayed idle.
One switch at a time, end populations: main 68,654; XR4's unwind off 130,276, vault 351,006, US's rate 298,376, no
risk-off 363,853; the world quieted 23,327; the gate counting the crews as spare, armed inside the trap, 298,722.
0.8.87 met the same trap at m1,000 and left it by m1,074; every seed passes through it (122-482 months). IC1 is queued
to free an idle builder's crews (tested: no seed stalls, median 329,143 against 347,140). No model change.

### 0.8.89 — KP1, Screens kept: City History — 2026-10-31, ready, see docs/queue/KP1-notes.md
City History is drawn over last month's nodes instead of rebuilt (study UP4's KP1; Jerus, 2026-10-23: "Queue KP1-KP7"):
every part and row a scope keyed by what it shows, so a line picked or a hard time begun slides nothing onto its
neighbour's nodes. The big chart and the pins never leave the scene, so their window, zoom and crosshair hold as the
months land; the legend's chips and the range buttons are kept in the chart's own pool and keep their hover. The
range bar is a picture told its figures; a label is handed its graphic where it is made (People's and the chrome's
swatches no longer leave the scene each draw). A figure counts up only at 1x-10x ("Count up at 1x-10x only", ★4):
faster, a month sets it at once, on People and History. KeptCheck sections 14-20 compare the kept page with one built
new through 25 months and 29 choices; KEPT_HISTORY_MS 13. ScaleRows (two closed folds) stays rebuilt for KP2. No ensemble.

### 0.8.88 — XR4, exchange rates: interest abroad — 2026-10-31, ready, see docs/queue/XR4-notes.md
The eight central banks of the vault's moneys have policy rates (Jerus, 2026-10-21, ★9 and ★11): on Historical their
real monthly rates of 2000-2025, then a Taylor rule on each nation's inflation in quarter-point steps; on Random the
rule from February 2000. The US's is the world's price of money where the city has the world file: the real rate gap,
the hot money, the carry, the dollar curve, the peg's tie and the world's bids read it in place of the constant 2%
(the equity's required return keeps the constant). The vault earns each money's rate and keeps it; in a risk-off the
hot money and the carry unwind by their stocks. Policy names the US's rate, Trade shows the vault's interest and what
risk-offs sent home, a nation's card its policy rate. InterestAbroadCheck (new). The suite: main's reds and
LongPlaytest's two map findings at m4,000 (XR4-M); the trace moved, and the ensemble scores 22 of 26 against 24 (A3
and R3 newly red; AUTO2 seed 11 held near 20,000 people for 1,300 months, XR4-S).

### 0.8.87 — LB3, Rankings: your saved cities — 2026-10-31, ready, see docs/queue/LB3-notes.md
The other slots (1-10, the autosave left out) rank beside the city on the Rankings board, read and never written
(`SavedCities`): each its own world, pivoted by its own rate, parity and US prices in the units of its last save, so a
currency reform never moves a rank. Prices opens with them (D2): per year, each in its own year's dollars, or static.
Your cities at: Now or Your age (D3), one that never got there named with the month it stopped. The city's card draws
its rank over the years, one point a December, against Real world 2025 (D12); Compare beside YOUR CITIES opens it. The
history records the US price level (`usPrices`); a city's area is its dry ground, as the real figures are land area. A
save now waits up to half a second for a file another reader holds open (Windows refused the move, and the slot kept
its old history). Today's ten saves are from older builds and stay off the board. No ensemble.

### 0.8.86 — DW1, platforms in deep water, at deep water's cost — 2026-10-31, ready, see docs/queue/DW1-notes.md
An Offshore Platform now stands in sea deeper than 150 m (Jerus, 2026-10-31: "Allow deep, costlier"): past the fixed
jacket's limit it floats, an FPSO, down to 2,914 m, the Turritella FPSO's record at Shell's Stones field (BOEM). It is
the same building, and its price, its wells' and its upkeep follow the depth by the ratios of the EIA's NEMS offshore
cost equations (public domain): at 656 m 12.1, 2.2 and 2.0 times the jacket's, at 2,900 m 14.9, 3.8 and 21.8. The
premium is builders' work on the order, as a bridge's span is, in the quote and the investors' reckoning; the upkeep a
service bought from the world. From 450 m the wells lose 10.3% a year past their plateau, the IEA's deep-offshore rate,
against 8.5% (CC BY 4.0). The card, the quote and the Oil page say the depth and its cost, and refuse only past 2,914 m.
WellCheck 14 and 15 cause a deep field; EarthFoundingCheck's Valparaiso sea now takes one. The suite has only main's
known reds; the playtest owns no sea oil, so no ensemble. At today's prices only the player builds one (★1).

### 0.8.85 — LC1, data licences for a sold game — 2026-10-31, ready, see docs/queue/LC1-notes.md
Every data source the game ships, and every series EP0 found for EP1, read for commercial use on the day (Jerus,
2026-10-31: "only use sources for the rankings that allow that"); `docs/studies/licences.md` is the table, source by
source. The World Bank labels every WDI series CC BY 4.0, but its terms leave a third party's figure to that party, so
the 17 Rankings measures the IMF, UNODC, the WHO, the WFE, the UN IGME or UNESCO make (inflation, public finance,
banks, reserves, homicides, health spending, child deaths, tertiary enrolment) now rank the player's cities only; the
price level and the money against parity are the Bank's own market GDP over its PPP GDP, and the OECD's wages are
divided by the Bank's own rate. world-2025.json holds 7,049 figures (9,643). The exe's folder now carries the world's
credits beside the Earth's, each brought to what its licence asks; EP0's study names what EP1 uses in place of each
refused series. The suite's picked harnesses are green; the month never reads the file, so no ensemble.

### 0.8.84 — SG1, the student grant on a surplus share paid on cash — 2026-10-31, ready, see docs/queue/SG1-notes.md
The student grant on its surplus-share basis is now a share of last month's CASH surplus (Jerus, 2026-10-31, settling
CD7-G: "Cash only (Recommended)"), not of the budget's balance. The balance holds the exchange gain on the dollar debt
(CD7) and the gain on paper bought back below its book (CD3), which the budget books and no cash moves on; the grant
paid them out the next month as cash, and a loss that took the balance below nothing paid no grant on a cash surplus.
`Game.getTreasuryCashSurplus()` is the surplus plus the bridge's own not-cash row, read by the grant's bill and the
dial a picked basis starts at; the grant card names the cash part when it differs (★ it also adds back the discount
amortised, which the treasury never pays: the few tenths of a percent the grant moves with discount paper and no
gain). Nothing saved. DebtExchangeCheck's sections 11 and 12 pin the D$ 10% up and down on a schooled city and buy a
bond back below book; reverted, they fail 14 assertions. The default grant is FIXED, so no trace moves: no ensemble.

### 0.8.83 — CD7, the city's foreign debt revalued — 2026-10-31, ready, see docs/queue/CD7-notes.md
The city's dollar paper now books what the D$ does to it (Jerus, 2026-10-23: "both as you said, but queud right with
the WN batches"): at each month's reprice, every dollar piece's carrying value in US$ times the move from the rate it
was last valued at, WN4's rule for the vault, as an "Exchange gain (loss) on foreign debt" in the budget's result below
the operating lines. It moves no cash: the treasury bridge takes it out again, the EARNED steps name it, and the
rollover's netting and the fund's pay-in and floor leave it out (★). The book shows each dollar line's D$ move since
it was sold, green or red, in D$ and as a % of what it is carried at, with the total and the month's line; the
Government and Fund tabs show the line. Saved: a government slot, the history's debtExchange series and each sale's
rate. DebtExchangeCheck (new) pins the D$ 10% weaker, then back. The suite has only main's known reds; the trace moved,
and the ensemble scores 24 of 26, every figure as 0.8.81's.

### 0.8.82 — LB2, Rankings: the board — 2026-10-31, ready, see docs/queue/LB2-notes.md
A Rankings tab on the rail after History (Lucide's trophy, in money blue; Jerus, D5): the city ranked measure by measure
among the real world's 196 nations and 62 city regions (Real world 2025, LB1's file), or among the nations of its own
world at its month on the ten they carry (Your world, D15). It opens on GDP's full list in real US$ at this month's rate
(D9). Every money figure becomes US$ of 2015 once (a founding game dollar counts as a 2015 one, D1) and is only then
shown in the city's money, game US$ or real US$, so Money never reorders a board; Convert at this month's rate,
constant 2015 or PPP (D14). The page: four controls, a sentence that says what is on screen, the measures with pins, the
table with its marks (● ◐ ○), Around you, Your size, the city's card, and a place's drawer (the map's nation card opens
it). The city has 51 of the 70 measures, from its history (`CityMeasures`, with a life table); `Rankings` is the pure
model, held by `RankingsCheck`'s 130 checks. Prices waits for LB3. Nothing in the month reads it: no ensemble.

### 0.8.81 — WN4, the world's moneys, the vault in eight and the real US$ — 2026-10-31, ready, see docs/queue/WN4-notes.md
Every money of the world moves against the US$ each month on the exchange-rate study's rule (XR3 folded in): its PPP path,
the dollar cycle, risk-offs about once in eight years (the yen and the franc rise, the Australian dollar and the emerging
floats fall), terms of trade from the January solve, its own swing; pegs hold, soft ones break by the D$'s own rule, and
Historical replays the real monthly rates to 2025. The D$ feels the world: the cycle, a risk-off by its traits (a deep vault
and a surplus make it a haven), the prices of what the city sells. The vault keeps a balance in each of the eight moneys,
filled by a reserve mix (all US$ by default) and revalued as they move, with a money picker on Trade › The reserves. The
in-game US$ inflates on the US's path and the founding screen's dollar chips are gone (D29); the real 2015 US$ waits for
WN6's screens. SAVE_FORMAT and its floor 49: a save of format 48 or older is refused, as it would load wrongly (its dollar
would jump to the US's path in its first month). Ensemble 24 of 26 (main 23): R3 passes now; A2 and S1 red as on main.

### 0.8.80 — LB1, Rankings: the measures file — 2026-10-31, ready, see docs/queue/LB1-notes.md
The real world's latest figures for the Rankings' Real world 2025 board, baked into the resources: `world-2025.json`
holds 196 nations and 62 city regions on the study's 70 measures, each figure with its year, its mark (● published,
◐ a projection, ○ the game's estimate, with the rule that made it) and its source, and no 0 for a missing one; GDP in
current, constant 2015 and PPP dollars, the cities' shares of their nations, and the CPI-U 2015-2025 that turns any
year's dollar into a 2015 one. From the WDI (49 series, each CC BY 4.0), the OECD, the BIS, the UN's WUP 2025, the EIA
and the BLS, every licence read first; 55 measures have real figures and 15 rank only your cities (nothing a game may
ship publishes them; UNODC's prisoners and police wait on Jerus). `tools/world/measures.py` builds it beside WN0's
pipeline; `WorldMeasures` reads it and `WorldMeasuresCheck` holds it to its contract, 36 one-place breakages each
caught. Nothing reads it yet (LB2), so the trace is main's and no ensemble ran.

### EP0 — the study for EP1: the 1900 price level, Historical from 1900, the nations and the calendar — 2026-10-30, ready, no tag (study), see docs/studies/spec-1900-start.md
The factor is the US CPI's 1900 over 2025, 8.333 (est., Rees's index joined at 1913) over 321.943: 0.02588, or 1/38.6
(the BLS, the Minneapolis Fed). Canada's is 1/36.8 (Statistics Canada, its wholesale index joined at 1913), 5% apart.
No one place reaches every dollar: 68 goods, 6 wage rungs, 148 building costs, about 12 founding amounts and 75 dials,
beside ratios that must not move; one constant through four funnels and about 35 literals is recommended. People reach
1900 for 195 of the 196 nations, real output for 47 (Maddison), prices for 7 from an open source, the eight moneys
through the gold pars, four of their banks' rates, ten of the 16 commodity series as US prices; each gap has a rule.
55 of the 196 were sovereign on 1 January 1900: the rule recommended is today's places under their 1900 ruler, the
world file's territory rule with dates. The epoch breaks one reader (the world file's first year) and four saved
years, so old saves are refused. Thirteen calls for EP1, each with a recommendation; the series as ten CSVs in
docs/studies/1900-start/. Docs only.

### 0.8.79 — FN1, the Found-a-city name starts blank — 2026-10-30, ready, see docs/queue/FN1-notes.md
Jerus: "remove the default name of danzik, have it just blank, or if you search for a city, its that city name (unless
someone already typed something, then it doesnt change the city name)". The Found-a-city page's name field opens blank
with its prompt, "Name the city", showing, at the first open and at every reopening from the main menu, not on Danzik.
A place picked from the Earth search (a hit clicked, or Enter in the search) names the city with that place's name,
cut to 24 characters, while the player has not written a name; the next place searched replaces a name the search
filled, a name the player typed (or changed from the search's) stays, and a field the player clears is filled by the
next place again. Found with the field blank waits: it is the model's refusal, "Name the city.", under the greyed
button, as it was for any cleared field. The rule is `FoundingName`, outside the screen (NewGameCheck 16). Danzik stays
in the model: `Founding.DEFAULT_CITY_NAME`, old saves, the harnesses. A screen change: no save, no money, the trace is main's.

### 0.8.78 — EM2, a share quoted at the middle of its book, and short selling — 2026-10-30, ready (two of main's reds with moved figures named for the gate), see docs/queue/EM2-notes.md
A share's price is its quote: the middle of the best bid and ask, the last trade held inside the one side that stands, the
last trade with neither, fair value before the first; every reader of the price reads it, and a quote set by a book that
stands is current however old the trade. The world sells short where the quote stands 20% over value, an ask at that
band, lent by the households and the fund for .5% a year (more when hard to borrow), paying the dividend on what it is short,
held to Reg T's 150% and FINRA's 30% (a margin call or a recall buys in at the market), at most 20% of a company short. On
main's playtest a last trade stood over 10x the best bid in 638 company-months (Business Services: last 18.80 over a bid of
.0104 for 167 months, its asks resting at the stale print); now 85, and no quote stands over 10x value. The short's ask does
it: nobody bids that high, so no short opens in a real run. Saved as new keys. Ensemble 23 of 26, as FL1's (R2 in, R3 out).
HD2-S: no month on EM2's town, nor on the attentive player's; ScaleCheck stays red (the cash line's worst moved), as does
PassThroughCheck's price index (0.68% against main's 0.74%).

### RE1 — Real Estate's stall found at its cause — 2026-10-30, ready, no tag (study), see docs/queue/RE1-notes.md
On HD1's own tree, seed 4 reproduced exactly (44,157 at the end). The posts' payroll, 9% of the landlords' rent, took a
margin that the property-tax step had squeezed into a loss from m1,000. The loss emptied their till, and with no till they
could neither put 15% down nor pass the lender's cover without it. No home came after m1,057, and the staffing gate held
six to eight sectors, so the town sat at 25,000 for 900 months. Migrants were never priced out: the affordability pull stayed
at 1.00. One switch at a time, forked at m960: with the wages off the town reaches 98,855 at m1,800, and with the posts off
139,090. The floor, the latent demand, the gate and the down payment alone leave it stalled. On 0.8.77 the posts stall
no seed (16 AUTO2 seeds past 40,000 by m1,208), so RE2 puts them back as built and watches for the trap. The model is
main's: no ensemble.

### 0.8.77 — FL1, a works making a flow good stops running at a loss — 2026-10-30, ready (Jerus: "Ship, fix next (Recommended)"; FL1-R on "Fix first"), see docs/queue/FL1-notes.md
A works that makes a flow good - rod, wire and cable, pig iron, steel, pellets - no longer buys its inputs for exports
that sell under them. WN3's order rule held a works' inputs to what its month would make only for goods that keep, so
with the world file named Rotterdam's Rod Mills went on importing cathode at 120.1 to ship rod at 68.8 after a January
re-solve (GDP -997k), and Medellin's sank rod's world price to 3.33 against cathode at 443 (GDP -60.7M). Now a flow
good's home demand and its works' own need are made at any price; the spare is exported only while it nets over the
building's own inputs (an input the sector makes itself at what not using it saves), and on the world's slope only so
far as keeps next month's price 2% over that cost; a by-product comes out of its run. No negative-GDP month left in
Rotterdam, Medellin or the playtest's founding (7, 16 and 0 before). A reloaded bank now carries its desk's shares as
saved, not re-marked from the quote, which a share traded since the exchange's step had moved (28.21 of equity apart
after a load). Ensemble 23 of 26 against 0.8.76: R2 newly red, R3 passing.

### 0.8.76 — HD2, the coupon abroad as profit, kept abroad — 2026-10-30, ready (Jerus: "Kept abroad (Recommended)"; two reds on "Ship, fix after (Recommended)", 2026-10-30), see docs/queue/HD2-notes.md
The coupon a business earns on its dollars abroad is a line of its profit, as HD1 built it (finance income below the
operating line, taxed, in the dividend), and its cash now stays abroad: the dollars grow by it, the till pays the tax and
the dividend struck on it and calls dollars home only when it is short, and the balance of payments books it as
reinvested earnings, income in and the same out as investment. The cash flows carry it as a non-cash line; the share
register values the business without it, after its tax, so EM1's fair value counts the dollars once. MonetaryCheck's
rate dial keeps its sign (10.75/9.71/9.04/8.72% at 3/10/20/40%): EM1's market has already emptied HD1's hoard (a
hundredth of a year's GDP abroad), so even paid home it would. Ensemble 23 of 25 against WN3's 23 of 26: R3 passes,
the young cities a little smaller (AUTO2 median 280,956, WN3's 292,982). Shipped on "Ship, fix after (Recommended)", two reds pending:
ScaleCheck's town no longer grows into a city (HD2-S), PassThroughCheck's price-index line reads a housing event (HD2-P).

### 0.8.75 — WN3, the world market — 2026-10-29, ready (Jerus: "WN3 yes ship, ill look into it later"), see docs/queue/WN3-notes.md
The world outside the city stops being a price list: where `world-1.bin` is named, 196 nations trade each of 60 goods on
a smooth spatial equilibrium solved every January (19-31 ms), and each traded good's import ceiling and export floor
come from where the city stands, what it traded last month (a big seller depresses its own price) and the good's path,
calibrated so Halifax in 2025 sees the old literals. A new world's path defaults to Random (Jerus, 2026-10-29: "A new
world defaults to the Random path instead of Historical"), Historical a chip on both pages. A works now orders its
inputs for what its month will make (an idle refinery had bought 114-242k a month of anode for nothing, GDP negative in
6 of 16 ensemble seeds). A sale of linked paper is quoted on the debt the books show after it, its indexation counted.
The city's trade is kept by nation (PartnerTrade, the History by partner and good, saved; SAVE_FORMAT and its floor 48),
drawn on the map as lanes and on each nation's card. Ensemble 23 of 26: AUTO2 median 292,982 (EM1's 261,977), F1 clean,
every seed past 40,000; R3 red in 3 seeds (in two a higher rate lifts rent more than the stronger D$ cools imports),
shipped on his word with its study queued (WN3-R).

### 0.8.74 — EM1, an efficient market: one value for a share, every holder trading on it — 2026-10-29, ready, see docs/queue/EM1-notes.md
A share has one value: the company's money past a six-month cushion at face, plus its last year's net income at the world
rate plus 3% (a company in its first year on its prospects, as before); and one expected return, its income and what its
money earns over its price. Households, the world and the fund sell a tenth of a holding a month into a bid 5% over the
value, households also when its return is 5% under the deposit rate, the dollars abroad, the city's paper or another share
on offer, and buy the best return; the desk quotes on the new value. So a buyback, bidding 10% over the value, finds its
sellers and a company's cash reaches its owners (his 0.7.12 call kept: no special dividend). On the default playtest the
companies' tills fall from 9.17x GDP to 0.39x at m4,000 and their dollars abroad from 36.59x to 0.01x, every buyback bid
fills (540B a year was left resting), P/E sits about 22 across companies, and the town ends at 656,580 people against
599,734. The sector screen shows the value as money plus business, with its return; MarketCheck causes each case. The
ensemble: 23 of 25 as before, growth up (AUTO2 261,977 against 255,250), its inflation spells shorter.

### 0.8.73 — HD1, the hoard: business bonds in the history — 2026-10-29, ready, see docs/queue/HD1-notes.md
Business bonds go into the history: the face of every business bond outstanding, beside the business debt (loans and
mortgages only), so the bonds' fade in his runs (the last issued at m1,533) can be charted, on the History screen and in
the year book; SaveFileCheck 13b holds it across a save and a reform. The brief's other two items were built and taken
back, the orchestrator's call on the session's recommendation, as calls for Jerus. The coupon on the businesses' dollars
abroad, as profit paid home, halved the hoard abroad by m4,000 (35x GDP to 18x) but turned the rate dial upside down in
a young city (inflation 7.9/6.3/6.8/8.2% at 3/10/20/40% against main's 10.4/9.7/9.0/8.8%): paid home, it lifts the D$
at low rates more than the dial restrains (HD1-C; recommended: counted as profit, kept abroad). Real Estate's posts (2
DIPLOMA a Studio and Low-Rise, by the NAA's rule) stalled the ensemble's seed 4 near 25,000 people (44,157 at the end
against 249,634; RE1, its cause first). The model is main's and so is the trace: no ensemble.

### 0.8.72 — BK1, the bank's equity split and its interest margin — 2026-10-29, ready, see docs/queue/BK1-notes.md
Issue #5, Jerus's San Francisco city. The bank's equity no longer drifts from its two parts: a line of the city's
paper keeps one pool of discount shared by face, and reopened at another price while households, firms, the world or
the central bank hold part of it, the pool re-blended and the bank's unearned discount moved with no cause named
(found at m260 of 0.8.52's San Francisco playtest, +$0.856k; $212.5M in his city). The re-blend is now measured at the
settle and the central bank's add-on and routed to retained earnings, a row of the equity's movement; no profit, tax
or dividend moves (HoldersCheck 12, against a twin that books none). His save keeps its $212.5M and its red card (no
conversion) but no longer grows. The interest margin is on earning assets - the book and the reserves, which earn
the policy rate - month and year: San Francisco's 9,972% was reserves 700 times the loans. The trace is main's.

### 0.8.71 — UP5, the map's month, the rest — 2026-10-29, ready, see docs/queue/UP5-notes.md
The map's month at his size and at 5B, at its causes. A month in one district no longer re-plans every district after
it: a plan read by another keeps only its edges' hash, and a district whose carry and edges hold takes its old plan
(x 80: 11 plans against 134, the worker 1.9 s to 0.3, every picture current after the month). The close-up reads a
tile again only when its key moves (5B's L0 6.0 to 1.6 ms); a far node's runs key is its own, so a month that lays a
highway re-colours the nodes it crosses (6 of 40 at 5B, not all). FX7's two: a plan replays the runs on a kept ground
(96.9 to 6.5 ms on the plan with most records), and an interchange's reserve is dated, so one that appears moves only
the boxes under it. MAP_MONTH_MS 58 to 19 (5B month in turn: main 21.3, UP5 17.2). The 10B month's red line measured:
nothing grew since MP1, its worst month is the one after a big month (UP8 queued). The map's alone: the trace is
main's, no ensemble; the map's sidecar FORMAT 15.

### 0.8.70 — MF1, the map's faults in his For Claude city — 2026-10-29, ready, see docs/queue/MF1-notes.md
Jerus's eight map faults from 13 shots of his city (the save no longer loads; reproduced on copies of slots 7 and 8 and
the playtest's city). Buildings under or beside a highway, track or yard laid after them move off it and are rebuilt
nearby, the same buildings, nothing else moving (PlanCheck's save section 9: 7 of 14 districts red, now 14 of 14). Every
tile reads a crossing alike, so a roundabout is one disc; a cloverleaf is four leaves, not four rings; a street several
plots wide is one road. The plans' sidings curve and run trains, keep apart, and a T no longer breaks the line; one no
unit train fits is not drawn. The yard relaid 16 times was the model selling its only depot and buying it back (FD1,
queued): the map keeps such a yard idle 120 months. The overflow stands by the streets, not one to a tile on the far rim.
A coast's berths gather in one or two harbours on short common quays, the rest beach (slot 8: 106 piers, now two
harbours). The map's alone: the trace is main's, no ensemble; the map's sidecar FORMAT 14.

### 0.8.69 — WN2, the nations on the map: borders, dots, labels and the card — 2026-10-28, ready, see docs/queue/WN2-notes.md
On a city on the real Earth, the expanded map's head has two new chips, **Nations** and **Borders**, both on until the player turns them off, and the map remembers them. The nations' borders are drawn dashed white at the far views. Up close, a border is drawn only where one crosses the city's land or its offers. Each nation has a dot at its largest port or city, sized by its output, with its name, output and people written on its land wherever they fit. Hovering a dot shows its figures; clicking a dot or a nation's land opens its card: GDP, people and GDP a head, each ranked of 196, this year's growth and prices, and its money's rate. The legend now folds at its head. `NationsMap` keeps the borders at five levels of detail and culls them to the view, and the map stays as fast: GlobeCheck times a view's borders at under 1 ms. Trade routes, with their chip, come with WN3's trade by partner. Nothing in the month reads the nations, and the playtest's trace is unchanged.

### 0.8.68 — SL1, fewer ports and the sea lanes shared — 2026-10-28, ready, see docs/queue/SL1-notes.md
Jerus was right that a late city's sea terminals are its slowest part: measured on main, a month that laid one more terminal cost 1.6 s at 300 standing (the model's month is 15 ms) and the map took 183 s to draw, because every plot the shore read asked every work on it, and every terminal laid found every route again. Now each terminal is a real one of several berths, cited (Tanker 30 Mt a year, Bulk Terminal 50, Container 24.3, General Cargo 2; price, jobs and ground scaled with it), ordered by the kind's whole trade and as many as the tonnes pay back: the default playtest stands 21 terminals at the end where main stood 46 (8 General Cargo where it stood 37), at 599,734 people against 544,112. A terminal's route joins the lane within 10 km by water and goes on along it, so a coast's ships share one lane that branches only where no lane is in reach; routes are found once and kept, each leg is drawn once, and the shore is laid at the cost of the change: at 300 terminals the map draws in 0.6 s and a month's terminal takes 0.6 ms; at 10 billion every route is found in 0.2 s. The ensemble's two reds are the baseline's; growth is within the noise and a little up.

### 0.8.67 — WN1, the nations on the world's path: Historical or Random — 2026-10-28, ready, see docs/queue/WN1-notes.md
The founding screen has a new step, THE WORLD BEYOND YOUR CITY: the world's path, Historical or Random, and the path's own seed with its dice. The five inflation chips are now THE DOLLAR'S OWN INFLATION, which is what they always were. `Nations` gives each of the 196 nations its year (output, people, prices, its money's rate) and each good's real price, from the path, the seed and WN0's world file:
- Historical replays 2000-2025 from the file, then the game's own rule with small seeded shocks.
- Random draws its own path from 2000: growth that converges on the richest, world, region and own swings, a crisis now and then, inflation by income group, and moneys by parity or their peg.
The path and seed are saved with the city. Nothing in the economy reads the nations yet (the market is WN3), and the playtest's trace is unchanged.

### WN0 — the nations' world file: 196 nations, their borders, trade by pair and good, paths 2000-2100, sea distances, monthly rates — 2026-10-28, ready, no tag (data nothing reads yet), see docs/queue/WN0-notes.md
`tools/world/`, a pipeline in Python's standard library, bakes `world-1.bin` (8.7 MB, not in git: SHA-256 in `tools/world/world-1.sha256`, the release `world-1` as earth-2's, `get-earth.bat nopause world-1` fetches it). It holds the 193 UN members, Taiwan, Hong Kong and Macau, and 15 areas no nation of them holds. Its ten layers:
- the owner of every 15" cell, from Natural Earth's borders, and the border lines;
- each nation's node, label, money and region; people 2000-2100 (WPP 2024), and output, CPI and rate 2000-2025 (WDI; PWT and Maddison fill, marked);
- 158 moneys' monthly rates 2000-2025 (BIS, ★11);
- 2024's trade by pair and good (BACI HS22 through a concordance to the 60 traded goods), kept by Jerus's partner rule (93.6-99.9% of the value), with make, use and the preferences the base year's solve reproduces exactly;
- CERDI's freight closed under the triangle rule, and each good's real price path for WN1.
`WorldData` reads it; `WorldDataCheck` checks it on a twelve-nation fixture and the full files. The playtest's trace is unchanged.

### 0.8.66 — FR9, one truck, one whole trip — 2026-10-28, ready, see docs/queue/FR9-notes.md
A truck on the map is now one whole trip (Jerus, 2026-10-20: the trucks "disappear into the void... but still inside the city"). An import runs in from the world line along the highways, off at a ramp, along the streets (arterials first) and down an access road to its works' gate, then back out empty; an export the other way; a load bought at home (violet) runs from one works' gate to another's. The street leg is one search a drawn district from the highways' ramps over the plans already drawn (`CityMap.tripsDrawn()`): nothing is planned for it, and a district not drawn takes no trip. A trip runs at the trains' pace, 6 to 10 s a way by its length, and the legend's "one per N loads" is unchanged. A district's trips carry its works' truck tonnes, each sector's from `Haulage.movesOf()`, and those of the districts within two that have no trips of their own (a Truck Depot's sector moves no goods). A city whose highways do not yet leave it keeps FR5's access-road trucks. TruckRouteCheck 7-10 are new (148 assertions); MapCheck 9 times the trucks at 10 billion, 0.03 ms a frame against 0.5. Renders are in `docs/queue/FR9/`. The map's alone: the playtest's trace is byte-identical, no ensemble, no save change.

### 0.8.65 — FR8, the trucks' share dealt per industry — 2026-10-28, ready, see docs/queue/FR8-notes.md
When the trucks cannot carry the whole need, their room is now dealt per industry at each haul (Jerus, 2026-10-20: "pool per industry", on FR2's ★5): each sector first keeps the room it was dealt last month, the smallest first, and the growth over it - the newest demand, a works just opened - is served last, pro rata, from what room is left. A sector runs and is billed at its own share, so a giant works landing slows its own industry and no other; the city's share, the order, the price and the depots are as they were. Each sector's share and standing room are saved under Freight's `haul.*` extras (an older save deals its first month as the one share). HaulageCheck section 11 proves it, and LongPlaytest counts the months a sector other than the newest ran short: 67 in the default run, where the one share had every bulk sector short in 780. The ensemble passes with no new red, AUTO2's final population 246,893 against 258,838. ★ calls: the standing demand served smallest first, held at the room dealt at nameplate, a sector asking nothing dealt a whole 1, and HomeRailCheck's real run reading the room the haul saw; MapCheck's highway, district-picture and picked-block fixtures now cause their conditions on any path.

### 0.8.64 — FW11, no street piece walled in by buildings — 2026-10-28, ready, see docs/queue/FW11-notes.md
A street piece the plan's own buildings (and ground the city does not own) enclosed was left apart: `join()` walks free ground and never over a building, so it marked the piece parted though the ground does not part it (W1 at 0.7.99; since PT1-M4, MapCheck 8's recorded red: district (0, 0) of the played city, a 22-plot boulevard remnant in the iron blob, one house on it and four between it and the street). PlanCheck missed it because its districts have no carry and the drawn plan does. Now a piece with no free way looks for the way over the fewest buildings' plots (at most 16), and `make()` plans the district again, up to 3 times, with that way kept clear of buildings: the buildings on it find other lots in the district, or go on to the next as any building a district has no place for, and the join lays the street. The played city's district joins (24 plots kept clear, 227 of 231 houses placed, 4 more packed at the edge); the same case moved MapCheck 2c's and 2d's full founding-site districts (by 11 and 6 boxes) and the river fixture (4 pieces to 3), none failing. PlanCheck 17 is new (MapCheck 1's city as the map draws it; red with the way off); MapCheck 8 is green, one known red fewer. The map's alone: the playtest's eight trace files are byte-identical, the layout watch's counts the same, no ensemble; no save or sidecar change (FORMAT 13); no plan slower.

### 0.8.63 — CC1-M, the city map across a save — 2026-10-28, ready, see docs/queue/CC1-M-notes.md
The map's failure of 2026-10-12 (CC1's childcare playtest, m1,184) was a reset railway net keeping its hub, so the map read back from a save was not the same; FR6 mended it on 2026-10-19 (64ab8773) without knowing it was this row, and CC1's own tree rebuilt here fails without that line and passes with it. Looking at the month after a load (FW6-C's ★1) found the one map that still moved: on a coast where the railway's main line runs on past the sea, the first month after a load took the line back past its sea turn and laid it again shorter, for good (293 plots against 297), because what had stopped each arm (`CityRuns.Arm.stoppedBy`) was not saved. The sidecar keeps it now, FORMAT 13 (a byte an arm; an older sidecar reads as before). GatewayCheck 21 causes it and holds the map and its sidecar byte for byte across a save and 30 months on; ReloadCheck compares `mapStamp` again. The map's alone: no save-format change, the trace is main's, no ensemble.

### BM1 — the batch manual split by reader, and one in, one out — 2026-10-28, ready, no tag (docs), see docs/queue/BM1-notes.md
`docs/batch.md` was 499 lines and every batch session read all of it, though it needs about the 130 of "A batch session". It is now that checklist alone (10 steps, to a pushed branch with its ship file last), and the orchestrator's part (the day, the gate, the screen-check session, the PC, the Earth file, the other assistants, which model, the docs pass) is the new `docs/orchestrator.md`; `CLAUDE.md` names both and says who reads which.
Every rule TM3, GP1, RL1 and SP1 added is kept, each with a one-line WHY naming its incident; the lessons (a)-(f) and the longer stories are `docs/notes/batch-history.md`. A batch's report is now "ready, see the ship file" plus its ★ calls with recommendations.
One in, one out is a standing rule in `CLAUDE.md` (Jerus, 2026-10-27): a batch that changes the process removes about as many lines as it adds, and its notes give the count. BM1's own: a batch session reads 391 lines (`CLAUDE.md` and `docs/batch.md`) where it read 750, the orchestrator 657; 479 lines added, 511 removed.

### SC1 — ScaleCheck's "...and it builds" already green; its landlords in the log — 2026-10-27, ready, no tag (a check), see docs/queue/SC1-notes.md
The red the batch was queued for (Jerus, 2026-10-20, "Queue a check fix"), the ten-billion copy's "...and it builds: more homes at the end than at the start", was FR7's finding at the fixture month 600; XR1 (622) and PT1-M4 (807, every assertion holding from 792 to 822) rescanned the month since, and on main it is green for both copies, so no scan and no fixture change was needed.
What the batch added is the brief's third item: `ScaleCheck.Lender` counts the landlords' mortgage orders in the months read, the city's and each copy's - how many the lender passed, held for the down payment and declined on the rent - and prints them (6 of 6 passed at 807; the 10-billion copy ordered none), so a later model change that moves the lender's verdict shows in the log. Printed, not asserted; the fixture's household places are printed too.
No game change, no version bump, no trace.

### SP1 — the suite three at a time, each harness JVM under a memory cap; a paired timing red judged by its budget too — 2026-10-27, ready, no tag (tooling), see docs/queue/SP1-notes.md
`AllChecks` runs up to three harnesses at once (`PARALLEL`, `-Dcbs.parallel=N` for one run, at most half the cores), the longest first, its output in `HARNESSES` order as before; `--timing`, a hard run and the gate's paired rounds stay one at a time. Each harness JVM runs under `-Xmx2048m` (`HEAP_MB`, measured: none committed more than 1.5 GB) and starts at `-Xms64m` (`HEAP_START_MB`: the default 508 MB was committed at once, BooksCheck 616 MB of commit against 167 now), and so does the runner.
Memory, not cores, is the PC's limit (41-46 GB, 80-96% busy this evening), so no harness starts beside another while the commit charge is over 75% (`COMMIT_PCT`), and the suite says how many starts it held. `timing.tsv` is appended under a file lock.
Item 7, on Jerus's word: a paired timing red is not the batch's when main's median misses the budget too or the batch's is within it, each pass says why, and the paired rounds alternate which side goes first. Not taken: the timing harnesses once per gate (`gate.txt` is the suite's soft lines, a hard run's differ; SP1-D).
Out: `batch-check.sh`'s who-else-runs look, `ship.sh`'s redundant soft `JDK_JAVA_OPTIONS`. Scripts and rules 77 lines added, 63 removed; `ship-selftest.sh` 109 of 109. The N=3 against N=1 suite and `--pick` are not run (SP1-C): the PC never fell under the 85% rule long enough tonight, so the gate's suite is their first run.

### 0.8.62 — BR1, the name and the look: Civic Ledger, its icon and its title art — 2026-10-27, ready, see docs/queue/BR1-notes.md
The game is Civic Ledger, Jerus's pick of a shortlist checked against Steam, itch.io and the US trademark register (Ledger City turned out a live mark for game software). The start screen and the window's title say so; the repository, the exe and the save folder keep CityBuilderSim, so no player's cities are left behind.
It has an icon at last, "towers as a chart" (four towers rising like a bar chart, each lit in one of the palette's colours, the money line along their roofs), on the window, the taskbar and, through Build EXE.bat's new --icon, the exe; and title art, "the ledger's total" (the name over an account's closing double rule, its top line climbing like a chart), which the start screen draws itself and branding/ holds for the stores.
tools/branding/ makes all of it from the title screen's palette and font with Edge headless and the standard library; BrandingCheck holds the files to ui/Branding's lists and the store's title art to the start screen's proportions.
The itch.io page has a new cover, eight new screenshots from a San Francisco run, and Graphics ticked in its AI disclosure.

### 0.8.61 — MP1, The map fast again — 2026-10-27, ready, see docs/queue/MP1-notes.md
On a quiet PC main missed one map timing line, the month's map work at 5B (58 ms): 66.4, 56.9, 59.1 ms in three
hard rounds; every other line in MP1's table passed there, so what the gates saw on 2026-10-26 was mostly the PC's
load. Profiled, the 5B month was three wastes, all there since UP3 set the line (no later batch slowed it): the
interchanges' reserve guard walked all 14,661 districts' mined sites on every call (FR7), now once a change of the
map; the world line read each plot four times, now once; and the district index's keys all collided (a Long's hash
of dx << 32 | dy is dx ^ dy), now spread. The far node over Medellin parsed every tile's rivers and sorted their
widths on each call (E5); each tile's drawable runs are now kept, and that line's time is judged on a line of its
own (the gate's paired rounds can read it). Quiet, in turn with main: the 5B month 21.3 ms, Medellin's far node
54.5 -> 31.4, every line passing three rounds in a row. Same pixels and trace; at 50x a five-billion city's map now
follows the clock month by month, and at his city's size it never slowed the game.

### RL1 — a lane's next batch starts at its predecessor's ship file, not at its merge — 2026-10-27, ready, no tag (tooling), see docs/queue/RL1-notes.md
The batch behind a gated one waited for its Queued row to leave `QUEUE.md`, so every minute from ship file to merge (a median of about 60) was paid again. Now the successor is cut from the predecessor's tip (`git checkout -b batch/<id> origin/batch/PRED`) when its ship file lands, builds on it, merges `origin/main` when the predecessor lands, or its fix when it is sent back, and pushes its own ship file last.
`tools/carries.sh` is the one test of "built on an unmerged batch", asked by the five places that read a branch as cut from main: `pick.sh` diffs against the predecessor's tip, `ship.sh` stops a branch built on one main lacks, `day.sh` calls it waiting and `wait.sh --ship` leaves it out, `batch-check.sh` says under a NEW red that the predecessor's may not be recorded yet, and `wait.sh --row` also ends when the predecessor is ready again after a send-back.
Out: `day.sh`'s old-style ready test, `ship.sh`'s old way (a batch with no ship file ships `--no-tag` or stops), BP1's "calls" section of `docs/batch.md` (folded into its rules). `pick-selftest.sh` 13 of 13, `wait-selftest.sh` 24 of 24, `ship-selftest.sh` 106 of 106.
One in, one out: 261 lines of script and rules added, 182 removed (192 against 160 without the selftests).

### 0.8.60 — I13-L, the landlords' card asks the mortgage lender, and the Ore card covers every ore — 2026-10-27, ready, see docs/queue/I13-L-notes.md
Two notes I13 carried (Jerus, 2026-10-18). A landlord's home was not asked the INTEREST gate - the mortgage lender's test decides it - so its build card showed no last gate though the model has one.
`Game.lenderTest()` is now the card's door to that test, the call the order makes (`lenderReads()`, shared with `considerOnMortgage()`); `BuildCard` has a LENDER gate for a landlord's home, in the lender's words (what it lends, the payment against the rent, the cover against what it asks, or the down payment it lacks), and the Real Estate page's grid a "lender" column.
In a city with little landlord cash a House card now says why the lender would refuse it. The land office's Ore card was iron's alone: `OreView` gives a row for every ore the city owns a site of (iron always), and the card a block for coal, stone, copper and uranium with its deposits, tonnes, the sites its mines take,
"nothing is digging" where a deposit has no mine, and a click to the industry that digs it; iron's words are as they were.
`BuildCardCheck` 14 and `LandCheck` 30 new; the default playtest's trace is byte-identical (no ensemble).

### 0.8.59 — ZT1, one palette for zones — 2026-10-27, ready, see docs/queue/ZT1-notes.md
Jerus's call (2026-10-18, "rec all"): a zone is one colour on the map and on Policy > Zoning. Zoning coloured a zone by its place in the list, eight colours cycled, so a sector's colour changed when an earlier zone came off and was never the map's.
Now Zoning paints a zone in its sector's colour, the map's own (`LandMap.zoneColourHex`), and the old table is gone. Checked on Zoning's own ground (built grey, the land office's pink, the forest's three greens), two sector colours were lost against it:
Luxury Retail's pink was the land office's pink and Forestry's green the open forest's; both moved in `LandMap.ZONE_COLOURS`, so the map's tint moves with them. `ZONE_GROUND_APART` (20, CIE76) is the least any sector's colour may differ from each of the five.
`ZoningViewCheck` 10 holds it: every sector's colour on the screen is the map's, a later zone keeps its colour when an earlier one is removed, the map's legend and the screen agree, and none is within the dial of the ground.
No save or model change; the default playtest cannot move.

### 0.8.58 — MS3, The slanted ground — 2026-10-27, ready, see docs/queue/MS3-notes.md
Far from the city, the expanded map at the near scales drew every patch of cover as a thin diagonal streak and sawed
the shores (Goose Bay from a Singapore city). Measured first: the city's plane is an equal-area projection whose shape
distortion, 2 / (1 + cos c) at an angle c out, stretches its noise-drawn patches along the line to the city, 4.5 to 1
at Goose Bay; the node lookup and the turn to north were cleared. Past a distortion of 1.25 (5,908 km out) the near
view is now drawn from charts: north-up pieces of the globe about anchors every 10 degrees, cached as the plane's
nodes are, the Earth's cells read at each pixel's own point and the cover ranked through a noise on the sphere,
blended in from the plane's over 100 km so no line shows. They also draw the ground off the world's square, where the
far rule's speckle was. Far patches read 1.0 to 1 again (the plane's 2.4 at Goose Bay); the model and the trace are
unchanged. GlobeCheck 2d measures the streak, the fix and the seam.

### GP1 — the gate starts at once: no quiet minute, a ready branch picked up when its ship file lands — 2026-10-27, ready, no tag (tooling), see docs/queue/GP1-notes.md
From ship file to merge a gate took a median of about 60 minutes, of which `ship.sh` is 22-25: the rest was the hourly check-in, and TM2's quiet minute (up to 30 minutes for no other batch's JVM) when the other lane was running.
The quiet minute is out, with all that served only it (`quiet_minute` and its hook, `jvms.ps1 -Quiet`, the `CBS_QUIET_*` dials, `Batch check.bat`'s wait, `quiet-selftest.sh`, `CBS_TIMING_PAIRED`): `--timing` runs at once, and a red under load is judged against main's own run in the same minutes (TM3).
`sh tools/wait.sh --ship [--skip ID...]` is one background wait that ends when an unmerged `batch/` branch on origin has its `docs/queue/<id>-ship.md` (a branch ready already ends it at once; a merged or deleted one does not count), so the orchestrator's gate starts within minutes of the push; the hourly check-in stays as the fallback.
`docs/batch.md` (The day) says how it is armed and re-armed after each gate. `tools/wait-selftest.sh` tries it against a throwaway origin, 14 of 14; `ship-selftest.sh` 103 of 103.
One in, one out: 239 lines of script and rules added, 555 removed.

### TM3 — the gate's timing judged side by side, main against the batch — 2026-10-27, ready, no tag (tooling), see docs/queue/TM3-notes.md
A timing red at the gate was judged by one run of the merge's and one of main's minutes later, so a PC busy with Jerus's game stopped HY1, MS2 and CC1-S on map lines main itself misses.
Now every timing assertion writes its figure and budget to `target/checks/timing.tsv` (`Timing.verdict(ok, label)`), and when the hard run has a red, `ship.sh` runs the red harnesses
again with main's classes and the merge's in turn, three rounds, no quiet minute between them, and passes the red unless the batch's median is more than 15% over main's
(`tools/timing-pair.awk` holds the arithmetic and the dial); the Gate-timing line and `gate.txt`'s `#` lines carry both medians. `--red-ok` reaches that step, and (the review) passes only the lines `--red-line` names, in the suite step too: without a `--red-line` it is refused.
MapCheck's "the view adds nothing a tile", a comparison of two measured times that stayed hard in the soft suite, is a `Timing` assertion, and TimingCheck fails any other.
`ship.sh` runs from a copy of itself, so a batch that changes it cannot rewrite it under the shell, and `--pick` picks TimingCheck whenever a `*Check.java` is in the diff (`pick-selftest.sh`).
`ship-selftest.sh` 104 of 104 with stub figures; one end-to-end rehearsal on real JVMs.

### 0.8.57 — ET6, Bridges — 2026-10-26, ready, see docs/queue/ET6-notes.md
Short crossings: a highway or railway now bridges up to 1,020 m (34 plots; 14 before) of fresh water or shallow sea, so a
Halifax city crosses the Narrows where its two bridges stand; a street keeps 180 m, an arterial 420 m, and deep sea still
stops a run. Long bridges: a Highway, Rail or Road Bridge (ids 145-147) is ordered toward another landmass the city owns
ground on. The model surveys the shortest chain of fresh or shallow water to the city's buildable ground on a linked
landmass, all or nothing, up to 36 km, and refuses before land and money. The span is priced by length, kind and depth,
from ET4's deck rate up to the Confederation Bridge's (C$1.3 billion as built), and holds the builders for years. Once it
stands, it links the far landmass as a port does, is saved, and cannot be demolished; the map lays it as a highway or
railway of its own, drawn as deck with its landings kept clear. Borden-Carleton to Cape Jourimain surveys 13.3 km (the
real bridge 12.9). The default trace moved only in the map's layout watch, where generated lakes are now bridged.
CrossingCheck, BridgeCheck and BridgeMapCheck are new.

### 0.8.56 — CC1-S, care held essential, and why the auto-built villages stand still — 2026-10-26, ready, see docs/queue/CC1-S-notes.md
Jerus's call (2026-10-18): care stays essential, built and kept when it does not pay for itself. It already was
(AutoBuilder.essential(), since 0.7.104); AutoBuildCheck 8 now holds it for all three kinds of care on a deficit, and a
school to its payback. Four of eight auto-built seeds (0, 1, 4, 5) sit at about 2,000 people for some 310 months, not
for care (a fifth of the revenue): at month 32 the test player borrowed $28.8M abroad for two Bakeries at 18.45%,
comparing the rates before the sale (2.00% against 3.00%), not its quotes (18.45% against 3.03%). The coupon took two
fifths of the tax, the cash ran out and no ground was bought: "no land" from month 140 to 357. LongPlaytest's
borrowsAbroad() reads the quotes (ForeignDebtCheck 10), behind -Dplaytest.quotedBorrowing, off: on, five harnesses on
the played city go red and seed 4 still waits, on jobs. Jerus's theory that schools start the growth did not hold: no
seed builds one before 3,000 people, a school pulls only as an employer, and built early as essential the schools keep
all eight seeds villages for 900 months. Schools stay weighed for their payback. The default playtest is unchanged
but for one summary line: no ensemble.

### 0.8.55 — MS2, the near view drawn the same past the reach — 2026-10-26, ready, see docs/queue/MS2-notes.md
Zoomed in past 300 km from the city the map drew the far rule through the globe's camera: speckled ground, every small
lake a perfect circle, the globe's short legend. It now draws the plane's own ground there - its far nodes at the
scale's stride, down to a plot a pixel, through the camera - wherever the world's square holds the ground (all but less
than the fifth of the planet farthest from the city, where the far rule stays), with the plane's legend, hover and
block lines, and the deposits' tint the plane's tiles have. At Jerus's 2 km scale the ground drawn equals the plane's
plot for plot on both sides of the reach: no seam. GlobeCheck 2c new. The default playtest's trace is byte-identical
(no ensemble).

### 0.8.54 — HY1, the Hydro Station — 2026-10-26, ready, see docs/queue/HY1-notes.md
A Hydro Station (id 144): 10 MW at 45%, $30M at $3,000 a kW, five posts, on any ground, steep too. It needs a river
with a drop on the city's own ground, on a linked landmass. Earth-2 has no heights on land, so the drop is read from
the banks: along each GRWL river, both banks' rise over 300 m at each slope class's least grade, the head the lower
bank's (10 m at least); the flow from the river's width (w = 7.2 Q^0.5, capped at 550 m, Niagara's flow). One site a
3.84 km cell, the best point, the city's when it owns the dam's plot; a site holds as many stations as its mean power
allows. An order past them is refused NO_RIVER before land and money, and the card names the slots and the best site.
Real hydro towns read sites (Shawinigan 6, Niagara 3), Rotterdam and Winnipeg none; a generated world has none. At real
costs the advice still names wind farms (★4): hydro is the 1900 city's. Sites are derived, never saved. HydroCheck new.
The default playtest's trace is unchanged: no ensemble.

### 0.8.53 — BL1, buying land revamped: the player picks the exact ground — 2026-10-26, ready, see docs/queue/BL1-notes.md
On the expanded map the player now picks the exact ground: any whole blocks of the city's grid joined to its ground,
by a click or a drag (a preview shows what the box takes), priced by the office's own rule at today's price and bought
through the office's own Buy, the bond or note for a gap included. The office drafts the picked ground as offers that
are never listed, saved or seen by the city's own buying; an offer the purchase bites into leaves the shelf and its
place is listed again; an offer wholly picked is bought as itself at its listed price; the 24 offers stay as the
office's suggestions. No offer is drawn over the city's ground any more: the globe painted each offer's whole
rectangle, and now draws its free ground as the plane does, and every offer is edged along its own ground. The picks
now survive the funding page. LandCheck 29 and MapCheck 14e-14f new. The default playtest's trace is byte-identical.

### 0.8.52 — MS1, the expanded map: its head, a drag that selects, picks that last, the near view anywhere — 2026-10-26, ready, see docs/queue/MS1-notes.md
The expanded map lies under the window's header, so population, GDP, the cash, the rate, the currency, inflation and
the clock stay in view and live. A left drag from an offer's free ground boxes offers; from anywhere else it pans, a
right or middle drag always pans, and the cursor says which (★, the recommendation). The picks no longer drop on a
month: each is keyed to its ground, carried onto the offer now listed there, and dropped only when the city bought it or
nothing offers it, the head saying which. On Earth the wheel reaches the closest scale anywhere (past the reach the far
rule draws it), and the "wall" - the pan stopped 300 km from the city at the near view - is gone. GlobeCheck 2b and
MapCheck 14b-14d new. The default playtest's trace is byte-identical (no ensemble).

### 0.8.51 — ET5, landmasses and the island rule — 2026-10-26, ready, see docs/queue/ET5-notes.md
A city's ground is counted by landmass, from earth-2's layer (a dry plot on a no-land cell takes the nearest land
cell's, within 3.7 km). Ground on a landmass no port links is owned and priced as ever but is no room: the free ground,
zones, pickers and investors read the linked ground alone, no works stands on a field across the water, and only a sea
terminal may be built there, on the island's shore by the port card's chooser. Two standing terminals, one on a linked
landmass, link it; ET6's bridges fill the closure's slot. Where each terminal stands is saved (SAVE_FORMAT 47, an older
Earth save refused). The map hides unlinked ground from districts, plans, runs and CL5's pieces, and hatches it; the Land
tab's LANDMASSES table, the ISLAND tag, a notice and the words follow. LandmassCheck new. The default, Rotterdam and
Medellín traces are byte-identical (no ensemble): both Earth cities own nothing off home at month 4,005.

### TM2 — the ship gate's timing waits for a quiet minute — 2026-10-25, ready, no tag (tooling), see docs/queue/TM2-notes.md
`--timing` started its hard run at the first look that found no other
batch's JVM, and a runner that starts JVMs one after another leaves gaps a
look can fall in. Now `tools/jvms.ps1 -Quiet`, which both scripts call on the
PC (the same loop in sh elsewhere), waits for four empty looks in a row, 15 s
apart; a busy look starts the count over; at 30 minutes it runs hard all the
same and says so. The game is said, not waited for (`CBS_QUIET_GAME=1` waits).
`Batch check.bat` refuses an unknown `--option`; `agent.py` times a harness
soft beside other runs. `tools/quiet-selftest.sh` (new) proves it against
real JVMs with gaps, 17 of 17; a real gate beside a loop of JVMs waited it out.

### 0.8.50 — FW10, the full-screen chart's foot stays on the screen — 2026-10-25, ready, see docs/queue/FW10-notes.md
City History's chart in full screen, with many lines picked, ran past the
window's foot: `TimeChart.heightBesidePlot()` counted the toolbar as one row of
34 px, where a row is 27 and each row the legend wraps to adds about 29, so from
three rows the overview strip and the caption were cut (at 1280x720, 16 lines
ended 43 px below the window). The chart now measures what stands beside its
plot at the width it is drawn at, and `fitTo()` gives the plot what is left.
ChartFitCheck lays it out at four window sizes with 2 to 16 lines: red on
main's sizing (23 FAIL), green on the fix. Renders in `docs/queue/FW10/`. The
model is untouched; no ensemble.

### 0.8.49 — FW9, ScaleCheck's copy tracks its city — 2026-10-25, ready, see docs/queue/FW9-notes.md
ScaleCheck's copies lost their people: a 1,000-times copy of the playtest's
town lost 1.3% of them in its first month and 6.1% in six, and its treasury
went negative. The founding endowments were one founded city's: the 100
household places, the founding care and police, the grid and the wells. A city
now holds a saved count of them, 1 for every founded city, and `scale()` gives
its copy K; at 1 nothing moves, and the trace is byte-identical. The scaler now
scales the bond market, the exchange, the register of shares, the fund, the
bank's records and about fifty more keys. The households' shares and bonds stay
per household, and the registers still add up. ScaleCheck 9 holds the copy to K
times its town within 1.5% for six months (red on main's scaler, 5 FAIL).
OrderSearchCheck's twin trims at a 40% policy rate. No ensemble.

### 0.8.48 — FW8, WHAT IS BITING flags a zone short of what it wants — 2026-10-25, ready, see docs/queue/FW8-notes.md
The Policy hub's WHAT IS BITING had no zoning flag. Now a zone short of what
it wants raises one: the zones together want more than the free ground, so
each holds the same share of its want and nothing is free for anyone else.
"Agriculture's zone holds less than it wants" ("It holds 78.5 km² of the 90
km² it wants"), or "2 zones hold less than they want", with a door to the
zone's page or to Zoning's The ground. The figures and words are the model's
(`ZoningView.shortfall()`); the hub is not drawn kept. ZoningViewCheck 9
makes one zone and then two short and asserts the flag, on the hub's own list
too, and none for a zone with enough or for no zone. The map's zone tint was
I14's (0.8.0), so nothing is left undone. The month is untouched: no trace
moved, no ensemble.

### FW7 — a known red told from a NEW one — 2026-10-25, ready, no tag (tooling), see docs/queue/FW7-notes.md
`AllChecks -q` once showed a second red inside a harness that was already
red (HealthCheck's upkeep check) as only "HealthCheck FAILED". Now
`AllChecks -q` and `-f` read main's record of its reds (`docs/notes/gate.txt`,
which BP1 began and only `ship.sh` writes) and say `known red` or `NEW red: N
of M red lines` of each failed harness, and `-f` tags every red line `[known]`
or `[NEW]`. `batch-check.sh` hands AllChecks the record it judges against,
fails a run where the two judges count differently, and gains `--judge LOG`;
`ship.sh`'s gate line says `known red only` or `NEW red`. KnownRedsCheck (new)
causes both cases with a fixture harness and judges its logs through the
script. The model is untouched: no trace moved, no ensemble.

### 0.8.47 — ET4, highways and rail priced by slope — 2026-10-25, ready but MapCheck 8 (main's, FW11), see docs/queue/ET4-notes.md

A highway or a railway line (the Elevated Highway, the Rail Spur, the Freight Line) is now a **run**: its land comes from
every class of ground in the city's proportions, not the buildable pool alone, so a mountain city's highways use its steep
ground (`LandManager.Use.RUN`, `runsSqFt` saved, `runRoom()` keeping the buildings room). An order pays the **cuts,
viaducts and tunnels** its land needs at the city's mix (`RunWorks`: a highway's works $110 a m² on foothill, a $2,080
viaduct on steep, a $2,330 tunnel on very steep; a railway's 2.7 times), as builders' work owed on the site, in the
quote, Build's card and the Freight investor's cost. On the map a run on steep ground is a viaduct, on very steep a tunnel
(portals, a dashed line). New RunWorksCheck. A flat city reads a run as a building: the default trace and Rotterdam's
byte-identical (no ensemble); Medellín ends at 245,314 people (432,191), its Rail Spurs priced as runs (382,036 if not).

### 0.8.46 — FW6, a reloaded city plays its next month as the one that kept running — 2026-10-25, shipped, see docs/queue/FW6-notes.md
Measured first: every history series already matched to the bit 24 months
after a reload, but the save did not. Now saved and put back: each market's
month tally (the first investment pass after a load weighed every works on an
empty one), Quarrying's carry, the books' stock at close (the month after a
load counted no revaluation), both months' shares and the sudden stop's words.
Construction's materials drawn and the index's rent weight are read right
after a load. Two live-city figures went stale: the index booked an older
month's meals and luxuries when no counter sold, and the skip report added up
earlier skips. ReloadCheck (new) is red on main and green here. The trace is
byte-identical, so no ensemble was run.

### 0.8.45 — FW5, two reads that miss litres and one check that counts them twice — 2026-10-25, shipped, see docs/queue/FW5-notes.md
The month's draws are kept now. The railway's and its trucks' diesel, and
bitumen ordered before the strike, are drawn before the strike clears the
rows; `Markets.rowDrawsBeforeStrike()` puts them back on their sellers'
"sold at home" (the sellers' rows only, units only: the railway bills from
the buyers'). Every draw (the forecourts' petrol, the vans' diesel, the
railway's, cars, materials) now stays among the market's fills past the
clearing until `Markets.closeMonth()`, the last statement of the month. The
industry card's buyers sum to the refinery's sold at home. OilCheck 6's "L
shipped" no longer adds exportBound to exported. OilCheck 18 and 19 and
RefineryViewCheck 4 are red on main and green here. The playtest's trace is
byte-identical, so no ensemble was run.

### 0.8.44 — ET3, a price for each class of ground — 2026-10-25, ready but MapCheck 8 (main's, FW11), see docs/queue/ET3-notes.md

Each class of ground now has a price, by the **residual rule**: flat at the going price, foothill at the going price less its
pad's preparation (never under the base price of unwanted ground), steep and very steep at the base price, none dearer than flat.
The land office prices its offers by the ground they hold, a business pays for its plot class by class (buildings on flat first,
works on the steep first, a zone's share on each class), and the pickers rank offers by **buildable ground a dollar, preparation
counted**, so a cheap mountain loses to the valley floor. The books value a sector's land at each class's price, pro rata to the
city's split; the balance sheet's Land line has **note 11**, its land by class, and the equity's land row revalues by class
(`SectorMonth.landByRelief`, null in an older save). The land office and the offer card show the classes. New LandClassCheck. A
flat city is priced by the old expressions: the default trace and Rotterdam's byte-identical (no ensemble); Medellín ends at
432,191 people, hunger 0% (main 257,761, 50%), with 37.7 km² of idle steep bought alongside. Four calls under Pending as ET3-C.
### BP1 — the batch process, cheaper and quicker — 2026-10-25, ready, no tag (tooling and documents), see docs/queue/BP1-notes.md

A batch runs no baseline suite: `./batch-check.sh --pick` runs the harnesses that read what its diff changed (`tools/pick.sh`; a class most
harnesses read, Game.java and the like, left to the gate with LongPlaytest in its place), every run but `--timing` times soft, and the one full
suite is the gate's. A batch writes `{next}` and its records in `docs/queue/<id>-ship.md`; `ship.sh` sets the version (the last tag's patch + 1),
splices the changelog block and the queue rows, takes a conflict only in the generated docs from the branch, passes main's reds recorded in the new
`docs/notes/gate.txt` word for word (a new one only with `--red-ok` and Jerus's words), compares a timing red with main's own run that day, gates a
docs-only merge on `--fast`, pushes main and the tag at once, and its dry run now shows the branch's version; `tools/ship-selftest.sh` tests it with
no JVM. `tools/day.sh` is the orchestrator's morning and the hourly check-in's probe, `tools/wait.sh` a wait inside a turn. "How a batch is done"
moved from CLAUDE.md to `docs/batch.md`, with the fresh orchestrator each day, the screen-check session (slots 7-9), the orchestrator taking the
recommended ★ calls and the night's lessons. Built with ultracode workflows, 58 agents; no game file; five calls under Pending as BP1-C.

### 0.8.43 — ET2, buildable by slope — 2026-10-24, ready but MapCheck 8 (main's, FW11), see docs/queue/ET2-notes.md

Buildings now stand on **flat and foothill ground only**; steep and very steep are refused them, and mines, quarries and wells
take the steep first, then foothill, then flat (one land pool, the works' part and the foothill prepared saved beside it). A
building on foothill pays for its **pad's cut, fill and wall as builders' work**: about $110 a m² at founding prices (a 19%
grade, $20 a m³ of earth, $430 a m² of wall), priced in points on the House's price a point, in the quote, owed on the site
before its first building finishes and billed to Construction (a House pad 3.1 points beside its 10). On the map buildings and
streets keep off steep ground and ice, flat cells first; the founding snaps to buildable ground and refuses a spot with none,
naming the nearest. Earth cities saved before are refused (the Earth floor at format 46). New SlopeCheck; the default trace and
Rotterdam's byte-identical (no ensemble); Medellín ends at 257,761 people (main 278,258). Five calls under Pending as ET2-C.
### 0.8.42 — FW4, a young auto-built city measured, and PlanCheck's save section traced — 2026-10-24, ready but MapCheck 8 (main's, FW11), see docs/queue/FW4-notes.md

Automatic building in a young city is measured: the autobuild playtest over 40 seeds to month 1,000 ends 66,270 to 209,195
people, and none stalls (0.7.89's single seed at 2,626 was RD4's dropped tree; 0.7.101's P2 cured the cause, a refused order
holding its whole measure at a 60% limit). **AutoBuildCheck 7** now holds it: a young city at month 60, its limit pinned and
its cash $0.28M short, refuses a Small Childcare Centre, walks on to the 11 measures ranked after it, and with the limit
back at the default orders it a month later and grows (1,704 to 2,175 people). `PlanCheck <save>` section 9's red is FX7's
as-built rule, not the plan's: 233 boxes in 9 of 25 districts of the playtest's month-4,000 city touch a highway laid after
they stood (87 under it, 146 on its verge); every placement keeps the verge. Left red for his call, written into MF1 and
FW4-C. No model change: the traces cannot move (no ensemble).

### 0.8.41 — ET1, Earth 2 in the game, and drawn — 2026-10-24, ready but MapCheck 8 (main's, FW11), see docs/queue/ET1-notes.md

The real Earth is now **earth-2.bin** (the 15″ release, 281,761,695 bytes, its SHA-256 the one in both `earth-2.sha256`; the
study's 135,965,097 was the superseded 30″ bake), and earth-1's ten layers read from it byte for byte (52.6 MB compared). A
plot now has a **relief** beside its ground, flat, foothill, steep or very steep, drawn from the slope shares (Medellín
20.7/42.5/31.2/5.6% against the data's 19.7/43.9/31.1/5.3), and the sea of 30 m or less is **SHALLOW**, which every sea rule
reads as sea. The map paints slope's greys, forest shaded toward them, snow over all and the shallow blue, with legend, hover,
far views and the globe. Depth is GEBCO's, so E4's shelf guess is retired (off Rotterdam 22/31 m at 40/80 km, not 69/150). The
founding card shows the relief, the shallow water and the landmass, and each holding keeps its ground by relief under keys of
its own (format 45 unchanged; earth-1 cities are refused by identity). No rule uses relief yet (ET2). Both playtests' traces
are byte-identical to main's (no ensemble); three calls for Jerus under Pending as ET1-C.

### 0.8.40 — FW3, a river's far bank surfaced after the hub's side — 2026-10-24, ready, see docs/queue/FW3-notes.md

A district cut by a river no bridge crosses spread its road over the streets on both banks, by cell rank, so the
far bank's streets, which are not on the city's network, were paved while streets on the hub's side were left
tracks (fixN3 §7's "counts its whole grid", outlived by the tile deal it was found in). The plan now marks its
parted streets before the surface (`markParted()` reads the streets themselves) and surfaces the network first,
half width then full, the parted streets after in the same order, then the one-sided seams. A plan with none
parted, or all, is surfaced as before. PlanCheck section 16 lays a 16-plot river across a root district: road
short of the network goes on the network alone, and the far bank is dealt only what the network leaves (red on
main: 883 plots of 5,293 beyond the river). The map's alone; the trace unmoved.

### 0.8.39 — PT1-M4, the works department retired — 2026-10-24, ready but MapCheck 8 (FW11), see docs/queue/PT1-M4-notes.md

Construction was paid for 400 points a month nobody worked (PT1's month 183: a 72% margin with 0 workers; Jerus: *"not
meant ... perhaps a starting depot or something instead"*). The free points are gone: the builders' capacity is their yards'
and depots' nameplate, worked at the posts they keep on and their fill. Every city founds with a **Builders' Yard** (a new
template, id 143: the Construction Depot at two fifths, 20 posts, 160 points), because a depot's 37 laid-off posts, counted as
spoken for, left a hands-off village no hands for a shop in 240 months; and the builders' last yard or depot is never sold.
The default playtest moved: 8,601 / 44,440 / 765,819 people near m600 / m1060 / the end (main 3,934 / 16,288 / 625,815),
prices 3.2 / 9.8 / 712 (8.2 / 62 / 13,374), the village's homes by month 17 where main's stood by 5. The ensemble passes 23
of 25 against 0.8.29's 24 of 26, no new red (A2 and S1 better, H2 vacuous). Twenty-three harnesses re-caused and T1-C's
trap retired with the free points; MapCheck 8 is red on a street remnant walled in by houses, FW11's case (PT1-M4-C). Format 45.

### 0.8.38 — FW2, the bank's sheet and the books' sheet the same after a load — 2026-10-24, ready, see docs/queue/FW2-notes.md

After a load the bank's sheet re-read its deposits off the city as it stood after the month (F-S1-1), and every
sector's sheet showed its debt as one line, its split by kind and when it falls due not saved (F-S1-2's load half;
the live half was fixed in 0.7.102). The bank's deposit book, R1 and R2 for both months, and R7's running totals
are saved and put back, so each sheet reads after a load what it read before, to the cent, and the debt schedule
is counted the first month after. SectorStatementCheck section 6 now loads through `loadGameSave()` (it read the
save into an unbuilt game, which had no bank branch) and compares every line. No format bump; the trace unmoved.

### 0.8.37 — FW1, a refused load leaves the city in play alone — 2026-10-24, ready, see docs/queue/FW1-notes.md

`loadGameSave()` rebuilt the world before it read the save, so a save it then refused (below the format floor, from a
newer build, on a missing Earth, empty or damaged) replaced the city in play with a blank one though nothing loaded:
reachable from the pause menu by code only, the load list's button being off for such a slot. The refusals are now
asked first (`Game.refusalBeforeRebuild()`, the checks themselves one method, `refusal()`, which `loadGame()` asks too),
and a refused load returns before `buildWorld()`. A newer build's save is now refused in words naming the build that
wrote it and opens it (`GameVersion.fromNewerBuild()`), as an older one's are. SaveFileCheck's new section loads both
into a running city: same managers, month and cash, and its save key for key the same; red on main, green here. The
month is untouched; the default playtest's trace is byte-identical to main's, so no ensemble.

### 0.8.36 — CD6, the rest of the debt's screens — 2026-10-23, ready, see docs/queue/CD6-notes.md

The last of the debt study's screens (spec-city-debt §7, boards 1, 2 and 5; D31). Finances › The book is a desk: the book's
figures, every line on today's curve, face, carried and worth by kind, and a row a line with its coupon, issue yield, price,
yield, duration and holders, and what closing it now would book in green or red, in D$ and per cent, with Close it now beside
it (Jerus: *"have it so that it shows green or red, and a % value and dollar value ... make it juicy to buyback"*). A line's
page draws its price since the sale against what it is carried at, its next six months on the books, its sales and the honest
line; Your rate draws the curve today, a year and two years ago, the dial the market expects, the 10-year rate taken apart and
real rates. The coupon is labelled cash next month beside the budget's interest, the Government grid now adds up to the
budget's line, a linker's last-month uplift is no longer "coupon", and Close it now's figures come from the model (DeskCheck).
The month is untouched: the default playtest's trace is byte-identical, so the ensemble was not run.

### 0.8.35 — CD5, floating and linked paper — 2026-10-23, ready, see docs/queue/CD5-notes.md

The city can sell two more kinds of paper at its auction (spec-city-debt §2.4, §2.5, §5.3; D25, D31). A floating-rate
note at 2 or 5 years pays each month's policy rate plus a margin fixed at the sale, so it sells near 100 and the city
carries the dial's risk; its effective rate resets with the coupon. An inflation-linked bond at 10 or 30 years pays a
real coupon on a principal that follows the price index and repays the indexed face, never under the original (the
deflation floor); each indexation is booked as "Inflation uplift on linked bonds", an expense paid in cash only at
maturity. Both are priced, bought back and valued on the dial and the index the market expects, and roll into their own
kind. Borrow has Floating and Linked tiles with today's fair margin and real coupon; Finances and the Government tab
carry the uplift. The money closes (FloatLinkCheck); nothing sells them unasked, so the default playtest's trace is
byte-identical and the ensemble was not run.

### 0.8.34 — PT1-M3, the advice card says what automatic building holds back — 2026-10-23, ready, see docs/queue/PT1-M3-notes.md

WHAT WOULD HELP MOST offered a Middle School and a Police Station that automatic building held back, and only the inbox
said why (Jerus, 2026-10-12: "yes do rec"). A card whose building the last pass held back as not paying back now carries
that verdict under it, in amber, in the inbox's own words: "Automatic building holds it back; it would not pay back: the
6,720 residents it would cover over its 20 years pay the city $914.63 a month each and cost it $3,821 each, which leaves
nothing for the $382,036 a month it runs at." The line is the model's (AutoBuilder.heldBackWords()), kept for every
building the pass passed over and saved with its state; neither rule moves. AutoBuildCheck 6 causes the disagreement.
The default playtest's trace is byte-identical, so the ensemble was not run.

### 0.8.33 — CD4, closing early — 2026-10-23, ready, see docs/queue/CD4-notes.md

The city closes its paper early as a treasury does (spec-city-debt §6, §2.6): a buyback is a reverse auction in which each
holder offers its paper in slices at the price where its own rule stops wanting it, never under fair; the bank offers at
fair (D34), the central bank does not offer (D18), and the city takes the cheapest and pays each its own price (D19), any
part of a line. Bonds of 10 years and more may be sold callable (D22), the option priced on a Ho-Lee tree fitted to the
curve at the city's rate volatility, floored at 0.75 points (D23), and called whole at 100 from year 5 or 10; "worth
calling" past 3% of face (D24). Finances' Close it now shows the offers as a ladder, the ticket, the three comparisons,
the journal and the call card; Borrow has a callable switch. CD3's ★5: History keeps the gain on debt retired, so the
year's "Paid out" and monthOfSpending no longer net it into spending. The money closes (BuybackCheck, CallCheck); the
default playtest never buys back or calls, so its trace does not move and the ensemble was not run.

### 0.8.32 — PT1-M2, the wait on ground told again — 2026-10-23, ready, see docs/queue/PT1-M2-notes.md

Jerus's call on PT1's M2 ("a notice repeated"): the inbox's "Your businesses have nowhere to build" is told again each
year the wait lasts, a new notice, dated and toasted, naming each sector waiting and the ground it asked for ("Real
Estate: needs 743 m², 0 m² free"; it printed sector keys and no figures). A month with nobody asking settles it as
before, and a wait back inside the year reopens that year's notice rather than raising another. The rhythm is the
notice's own raised month, saved with the inbox: no new field, no format bump. "Go to the land office" quiets it a year,
not two. InboxCheck section 7 holds a city's ground at what is built for three years with automatic building on: told at
months 3, 15, 27 and 39 across a save and load, silent once the ground is bought. In the default playtest: 1,790 months
waiting, 178 notices; the trace byte-identical, so no ensemble.

---

### 0.8.31 — PT1, eleven fixes from a played city — 2026-10-23, ready, see docs/queue/PT1-notes.md

Ten of the eleven, the model's month untouched. A founded city's bank, standing before its first month opens it, reads
"opens with the first month" and is not in NEEDS YOU, and the Bank page's door to build one is gone till then; that door
lands on the bank's card in Build › Shops. A served share from five times what is asked prints as a multiple, "30×", not
"13333%". A chart of a series that never goes under zero never floors under it. A notice raised before a save does not
toast on load. The founding card's "Standard" and its chip are no longer cut; People's bridge says "room for 634 people";
the drawer's footnote closes NEEDS YOU. The log prints a dash for debt-to-GDP with no GDP, and "3.92%". The two money
signs are Jerus's convention, kept. The toast over a page's controls waits on Jerus (PT1-C). PlaytestFixCheck is new.

### 0.8.30 — CL5, highways that reach the whole city — 2026-10-23, ready, see docs/queue/CL5-notes.md

A highway net that stops no longer stops for good (CityRuns): when no arm can grow and no corridor line crosses the net, a
LINK searches the piece's dry ground from the net to the nearest open line (k districts from its hub), straightened into
straight and 45-degree legs it lays plot by plot; the line's two arms open where it arrives. Every piece of ground the
water parts that holds buildings (CityMap.MapPieces: 32-plot tiles, eight ways; a purchase only joins its new tiles)
grows its own net from its hub, its tile nearest the founding site; the model's plots are dealt by built ground, taken
back only when the model's fall, and a purchase that joins two pieces moves nothing. The sidecar is FORMAT 12. On the
default playtest's city at month 4,005: 301 of the model's 1,687 highway plots laid before, all 1,687 now, and the
district on the other island has a highway. IslandNetCheck (new) causes each case. The model's trace is main's but for
the map's own layout-watch counts (0 boxes moved), so no ensemble. Calls for Jerus: CL5-C (the railway on other pieces).
### 0.8.29 — CD3, the city's books — 2026-10-23, ready, see docs/queue/CD3-notes.md

The city's paper is carried at amortised cost by effective interest (spec-city-debt §5, D10, D16, D26): each line opens
at what its sale raised, solves the rate its payments are worth that at, books carrying x rate / 12 a month and closes to
nothing; a reopening blends the rate; dollar paper keeps its books in dollars, read at the month's D$ (not the goods'
struck rate). The budget's "Interest on the city's paper" is the coupons and the discount wearing off; the gain or loss on
debt retired is against carrying value; the treasury's bridge has a not-cash row, so it still foots. The screens show it:
the bridge's steps, the debt card's two parts, the balance at carrying value with the fair value as a note, carried and
effective on the book. The money closes: the new figures are no cash, and MoneyCheck holds the interest less the
amortisation equal to the cash coupons, holder by holder, every month. TreasuryCheck 9 (new, 113 assertions). The bank's
straight-line accretion is unchanged. SAVE_FORMAT 44 and its floor. Ensemble 24/26, 0.8.21's score and its two reds (A2,
S1). Calls for Jerus: CD3-C.

### 0.8.28 — UP2, the clock keeps its frame — 2026-10-23, ready, see docs/queue/UP2-notes.md

The window's clock is paced by what it costs (ClockPace, new): a redraw waits three times what the last cost, 120 ms at
least; a frame stops running months past 40 ms and drops the time it owed past one month instead of paying it back in a
burst; the speed reads "50× · 39×" when the city falls a tenth short of the rung. The header's tiles read only their last
ten years of history. The chrome is kept with ui/Kept (UP4's pattern, its §7): the header, the rail, the city panel, the
construction panel and the inbox's list set their figures on last month's nodes. At month 4,005, against main in the same
state of the PC: the chrome went from 11-40 ms of every redraw to 2-11, every screen's redraw is 4-34 ms cheaper (People
39 to 19), and at 50x People's frame p95 went from 42 ms to 26 (FRAME_P95_MS 34). KeptCheck 6-13 compare the kept chrome
with one built new, node by node and pixel by pixel, over 25 months; renders of the real window are the same pixels as
0.8.26's at months 1,000 and 4,000. ClockCheck (new) drives the pace on a clock of its own. UiProbe times the pulse's own
passes. The playtest's trace is 0.8.27's but for its run-time lines, so no ensemble. Calls for Jerus: UP2-C.

### Docs pass 2026-10-23 — over AN1, XR2, FX8, FX7, UP1, UP4 and UP3 — shipped, no tag

The daily docs pass by a fresh session over the seven batches since the 2026-10-22 pass (0ceac7b6..9f6ece08).
Comments, indexes and the record only. UP1's skip comments said a skip leaves its files "as they were before" UP1;
they now say what the floor does: the "before skipping" autosave starts it again, so a skip inside 30 s ends with that
one on disk (UP1-C star 4). GameVersion's history had no 0.8.23: FX8's entry is written. ForeignAccounts' header names
the regimes; Expectations.pegBroke() is priced by the same month's takeMonth(), not the next; GoodsMarket's and Markets'
rate is the D$ the goods are struck at (AN1); ui/Kept said 0.8.25 for UP4's 0.8.26; PeopleScreen's and Pieces' headers
say the People page is kept; ten constants got their sentence. docs/tree.md: 129 harnesses, Game's 45 banners, FX7's
dated runs, UP3's kept nodes, ui/Kept and KeptBench. ui/UserInterface.java was left for tomorrow's pass (UP2 is in it).
Suite on its tree 130 of 130 in 892 s, beside another batch's JVM (MapCheck 1's timing SOFT, not counted); Stale 0 firm.

### 0.8.27 — UP3, the map's month redraws only what moved — 2026-10-23, ready, see docs/queue/UP3-notes.md

Measured first on copies of Jerus's city grown a month at a time (x 1; x 80, 125 districts to his 115; 5B): a month moves 1-2
districts of 125, yet the minimap's stamp and the far view were redrawn whole. A far node now keeps its land, districts
and runs as layers (MapTiles.KeptNode), each redrawn only when its key moved, and composes the same pixels as the full
redraw: the stamp fell from 2.3-6.5 ms a month to 0.15-0.8, and is begun at most every 250 ms (STAMP_EVERY_MS), four a
second at 50x. The far view re-colours a node only when its nodeKey() moved: x 1's screen 12.0 to 2.8 ms, 5B's 29.6 to
18.2. A link's stamp is worked out once. MapCheck 18 (new) compares the kept pictures with a full redraw over 73 months,
9.25 million pixels, all equal. Left (UP3-C): the chain's early exit (at x 80 a month re-plans all 121 pictures, 23-28
ms of the FX thread and 1.5 s of the worker) and the L0 screen's band check (32 ms at 5B). The trace is 0.8.26's, so no ensemble.

### 0.8.26 — UP4, the People page kept — 2026-10-23, ready, see docs/studies/spec-screens-in-place.md

The study UP4 timed every rail screen's redraw at month 4,000 through the pulse's own passes: 29-68 ms, the chrome
12-27 of it, while 90-99% of a page's nodes show the same thing month to month. Its pattern, ui/Kept, runs a screen's
own drawing code over the nodes it made last month (by scope and order), its boxes setting their children in one call
where they differ, so nothing kept is styled, measured or synced again and the scroll never moves. The People page is
the pilot (keepMenu, drawPage, the Pieces helpers it reaches; Mirror, Strip, Pair, SegmentBar and Waterfall told their
figures): at month 4,101 its redraw went from 53.0 to 32.1 ms (the page's part 34.7 to 12.8; the rest is the chrome),
and at 50x the FX thread from 50% to 41% busy, frames p95 51 to 20 ms. Its renders are the same pixels before and after.
KeptCheck (new, with ui/KeptBench; no window, skipped where JavaFX cannot start) draws the page kept and new for 25
months and compares them node by node and picture by picture. The rest is KP1-KP7 after UP2, which takes the chrome
(Pending UP4-C). No model change: the playtest's trace is 0.8.25's but for its run-time lines, so no ensemble.

### 0.8.25 — UP1, the autosave off the clock — 2026-10-23, ready, see docs/queue/UP1-notes.md

The autosave held the window's thread 170 ms every 12 months at month 4,000 (31% of it at 50x), the history two
thirds of it. Now the save is filled on the FX thread and its snapshot written on one writer thread (SaveWriter)
while the months go on: the autosave costs the clock 4-5 ms at months 1,000 to 4,000 (it was 50-176 ms), and its
share of the FX thread at 50x is 0.0%. The save holds no live object (the setters copy: the inbox, the build log,
the bond market, the exchange, the construction control, the fund, the bank's preferred), the history is written
compact and streamed, and an autosave comes at most once in 30 s of real time (Jerus's call). A load, a numbered
save, a skip and Quit wait for the writer. ui/UiProbe is the window's probe, run by hand. SaveSlotCheck 7c new: the
background files equal the old way's exactly. No save-format change; the trace is byte-identical, so no ensemble.

### 0.8.24 — FX7, the runs dated — 2026-10-22, ready, see docs/queue/FX7-notes.md

LongPlaytest's one red since AN1, "an old works moved", was the map's: a district's plan replayed its whole history on
the city's runs as they stood today, so when the runs laid something across built ground (the founding district's Rail
Depot yard came and went a dozen times from m1,128, a highway arm from m2,131) or took it away, every arrival was
placed again and 100-260 of its ~300 boxes moved. Now the runs are dated as the land is: the map journals each plot
whose highway, track or yard kind changed, month by month, and keeps it in the sidecar (FORMAT 11); a plan replays its
history on the runs of each month, a box under a run laid later stays where it stands (both are drawn), and
ground a run leaves is room again. The playtest's watch: 14 of 14 old works stand, no finding. MapCheck 2d and PlanCheck
15 new. The trace is byte-identical, so no ensemble. Interchange reserves stay undated; Jerus's calls in the notes.

### 0.8.23 — FX8, XR2's loose ends off the default path — 2026-10-22, ready, see docs/queue/FX8-notes.md

Five things the orchestrator's review of XR2 found, none on the default path. The central bank keeps nothing, restated:
equity less the vault, plus what it paid in new money for the vault's dollars (the strong edge's default payer), is the
remittance due less the loss carried; the old statement was false by that term under a peg or a band, and never asserted
under one. Leaving a peg between two presses clears its doubt, so the hot money no longer leaves at the dead peg's hazard
for one more month. The hot money's month (arrived, departed, on doubt) is saved, so Policy's "of which ... left on doubt"
survives a load. Trade's "net bought into the vault" counts the central bank's edge purchases, as it counted its defence's
sales. HoldersCheck pins the capital-flows array at its 19 slots. CurrencyRegimeCheck 5, 9 and 11 restated and extended,
12 and 13 new, each red on 0.8.22's model. Under Lean all of it is off: the playtest's trace is unchanged but for its run
time, so no ensemble. Saved, no format bump.

### 0.8.22 — XR2, the currency's regimes — 2026-10-22, ready, see docs/queue/XR2-notes.md

Policy › Money › The currency chooses how the D$ is held (★3): Float; Lean against falls, XR1's float and the default;
a Band whose edges the vault holds, its centre crawling; or a Peg to the US$, held while the vault meets the month's whole
balance. Beside every regime runs the shadow rate, where the float would be. A peg breaks (★4) when the vault would fall
under a month of imports, or by doubt at a chance that rises past a 10% gap, landing at the shadow plus a quarter of the
gap; the hot money leaves at that chance, and credibility loses half its way to the floor. Under a peg the dial is tied to
the US's rate with a spread to defend (★5); the autopilot aims at inflation, the currency or a mix (★13); the strong
edge's dollars are paid by the central bank in new money or by the treasury (★6). Trade › The currency's seventh force is
the hold. Lean computes every figure it did: the playtest's trace is unchanged, so no ensemble. CurrencyRegimeCheck
(new): 1,000 seeded pegs break at their summed hazard, median life 7.5 years, median break 31% (the study's 7.4 and 31%).
Saved, no format bump. ★ for Jerus: does a band break; a float's currency aim; the dent's size (XR2-notes §4).

### 0.8.21 — AN1, the price level's anchor — 2026-10-22, ready, see docs/queue/AN1-notes.md

The default city no longer hyperinflates under XR1's float. The city's goods - the dock's imports and exports, the band
its own goods trade in, a building's materials - are struck at a D$ that follows the D$ slowly: a 36th of the gap a month
in logs (EconomyManager.PASS_THROUGH), half of a move in two years, the world's own level at once; the D$, its parity and
every conversion of money are XR1's. Measured first on the default playtest, 17 runs (AN1-notes §2): the lag anchors from
a 24th a month slower, not at a 12th, and not on the grocery shelf alone; a shelf that falls as readily as it rises does
not anchor and adds nothing beside it. The playtest: prices 8.2 / 62 / 13,374 times founding near m600 / m1060 / the end
(0.8.19 13.8 / 12,225 / 2.9e9; 0.8.18 4.7 / 15 / 1,036), 625,815 people (10,980; 573,349), the D$ never at its guard.
Saved (DataSave.struckRate), no format bump. PassThroughCheck (new); CurrencyCheck 4 restated to the lean as built
(XR1-C ★1, "Keep as built"); three fixtures re-caused. Ensemble 24/26 (0.8.19 18/25). ★ for Jerus: the dial's value, land at the D$
itself, the map's "an old works moved" in a city that grows again (AN1-notes §5).

### Docs pass 2026-10-22 — over FR4, EG1, CL2, CL3, CD1, FX6, CD2, FX5, TD1, XR1 and CL4 — shipped, no tag

The daily docs pass by a fresh session over the eleven batches since the 2026-10-19 pass (abfca4fb..01f9bf98).
Comments, indexes and the record only. FX5 was 0.8.15 in seven comments (its number before CD1, FX6 and CD2 merged
first) and CD2 0.8.15 in docs/tree.md: both are their shipped numbers. What CD2 retired outside the files it touched:
the term loan, the underwriting spread on the city's paper (Rollover, BondMarket, Game's issue costs, Founding,
DebtManager's curve); XR1's retired push in CentralBank's defence; FR4's strip and port dues door said as done.
docs/tree.md has entries for YieldCurve, FreightView, TradeBand, TrackCurves, StreetCurves, TempDirs and CapChips,
the reshaped map, Earth and plan files' batches, 126 harnesses; README counts 127 run and lists tools/ensemble/; the changelog's stray separator gone; the maps
regenerated. Suite on its tree 121 of 127: main's six reds, nothing else (CurrencyCheck 4, MonetaryCheck's
allowance, HealthCheck's hunger line, SectorBooksCheck's imports by good, CentralBankCheck's spiral, LongPlaytest).

### 0.8.20 — CL4, slanted avenues and curved streets — 2026-10-21, ready, see docs/queue/CL4-notes.md

Four avenues at 45 degrees run out from the lattice node nearest the founding site, laid by every district's plan as
arterials wherever they cross an open cell - as the cell opens, or as ground is bought later - and drawn as one smooth
band, with roundabouts where five roads meet; a lattice street meets one only 8 steps from the next junction. The
shore's streets are drawn as curves (FX5's TrackCurves), and past 15 km a third of the long-block homes cells are
crescents, their cross street a quarter circle. No building that stands moves: the playtest's layout watch moved 0 of
171,104 boxes. Two faults on main fixed in commits of their own: the near view threw at a depot with no track (FX5's,
0.8.18), and the interchanges' loops were never drawn at the near view in the game (FR7's, MapTiles.copy()). The map's
alone: the trace is 0.8.19's, no ensemble. ★ for Jerus: six calls (CL4-notes §2), above all ★2 and ★3.

### 0.8.19 — XR1, the D$ as a float that follows its parity — 2026-10-21, ready, see docs/queue/XR1-notes.md

**The default city now hyperinflates unless the player stops it** (Jerus: "ship it as is, im going to test it to see
if player led behaviour can prevent hyperinflation"). The D$ is a level now: parity's trend, on the basket with rent
held to a third, followed one for one; where the real rate (60% of a change at once, at most 35%), the year's balance
and the vault's cover hold it; and a seeded market of its own, about 8% a year. Buying dollars now cheapens the D$, at
2% per 1% of a year's GDP, and the central bank's defence leans against a month's new fall the same way. Trade › The
currency is the study's board 1. With the rate following prices and prices following the rate, the default playtest
ends at 2.9 billion times founding's prices with the D$ at its guard, 10,980 people (main: 1,036 times, 573,349);
Rotterdam 284,646 (main 761,080). Under the autopilot the ensemble's cities live (213,000 at the median) at 4.5% a
year: 18/25 against 0.8.17's 23/25. Save format 43; older saves are refused. ★ for Jerus: XR1-C, the anchor's leads.

### TD1, the checks' temp folders deleted when they finish — 2026-10-21, shipped, no tag

Every harness, `GameFiles.scratch` and `LongPlaytest` made its temp folders
with `Files.createTempDirectory` straight into %TEMP% and never removed one:
about 95 a suite run, 37 GB on the PC in a week, the disk nearly full. All 93
calls now go through the new `TempDirs.create(prefix)`, the same call into
`%TEMP%\citybuildersim-tmp\<pid>`, which a shutdown hook deletes when the JVM
exits; the next JVM's first call deletes any folder there whose process is gone
(a run killed hard). Deleting never follows a link or leaves that folder. The
model is untouched: no ensemble, no version. CLAUDE.md now forbids
`Files.createTempDirectory` in a harness, and has a session delete its
`%TEMP%\cbs-<id>*` folders once its batch ships (24 left behind held 5 GB).

### 0.8.18 — FX5, the map's rail and roads finished — 2026-10-21, ready, see docs/queue/FX5-notes.md

Rail curves at its corners and the trains follow them: a new `TrackCurves` rounds every route's turn (3 plots) and
the tiles draw the same arcs, with the yard ladders as S curves, so no car swings on the spot. Trains are their real
length (a unit train 80 wagons, 1.24 km), only onto a siding that holds them and no yard's standing wagons, one a
siding, easing in and out; yards are laid along their line as long as the longest train the ground allows (48 plots
for a unit train, 33, 31, 15), across a cell's ring street, and drawn whole across tiles. A station alone now lays its
main line (his Halifax depot had no rails). One junction a crossing, mostly signals (a roundabout only where five
roads meet); the diagonal highway joins the grid as one carriageway; the world lines' labels apart; "Track" is
"Unmade street". The map's alone: the trace is 0.8.17's, no ensemble; the map's sidecar FORMAT 10, no save change.
★ for Jerus: eleven calls (FX5-notes §2), above all ★3, ★5 and ★2.

### 0.8.17 — CD2, the lineup and the auction — 2026-10-21, ready, see docs/queue/CD2-notes.md

The city sells bills (1-12 months), bonds (2-50 years, the coupon the clearing yield rounded down to an eighth, in
lines that reopen) and the amortizing bond at auction (spec-city-debt §2, §4); the term loan and the 0.75% spread
go. The households bid first at the auction's yield out of their savings (D32), the firms by their own rule (D33),
the world as hot money, the bank its risk capital (★6); one clearing yield, capped at fair + a point or Fill it,
priced on the curve so no round trip makes money. The firms and the world hold what they buy. The rollover and
automatic building each sell at their own cap: a short rollover is paid from cash and the advances, a short build
sale keeps its ask open. Borrow is the auction's screen. The study's model, rerun with the firms first: the tight
city's tail 28 bp, not 503. Save format 42. Traces move (default 573,349 people against 619,699, Rotterdam 761,080
against 834,678; one domestic sale between them, at fair); ensemble 23/25 against 22/25, A2 green. AuctionCheck.

### 0.8.16 — FX6, a district that buys land inside itself keeps its buildings where they stand — 2026-10-21, ready, see docs/queue/FX6-notes.md

Land bought inside a district no longer deals its buildings out again. A district's plan read its owned ground as
of today, so a purchase replayed every arrival on the larger ground; on the playtest's city at month 3,998, 2,069
of district (-2,-2)'s 2,946 buildings moved. The plan's ground is now dated, each plot the month the city bought
it, from the land's own records (`Input.boughtAt`). The plan starts on the ground its first batch stands on and
adds the land bought before each arrival's month: what stands never moves, and new arrivals take the new ground.
LongPlaytest is green again (its layout watch: 0 moves in 48 month pairs). The map's alone: the trace is
byte-identical to 0.8.15's, so no ensemble; no save change. ★1 for Jerus: ground bought inside a cell already
open gets no new streets, so less of it is built on (FX6-C). Harness: MapCheck 2c, PlanCheck 12.

### 0.8.15 — CD1, the curve from the dial the market expects — 2026-10-21, shipped, see docs/queue/CD1-notes.md

The city's curve no longer sits on the dial in parallel (spec-city-debt §3, D9). The market expects the dial to drift
back to what the city's rule would set at the inflation it expects, over six months (DRIFT_MONTHS, D15); each month's
forward is that plus the credit spreads, the zero rate compounds them and carries the term premium less QE. A hiking
city's curve inverts, a dial held low by hand no longer buys cheap long money, and a calm city prices as before: the
study's four cities to the hundredth. Every payment of every piece is discounted at its own month's factor, so a
piece's yield is solved from its price; every issue is priced the same way (the serial's coupon at par on the curve,
the term loan's face on its factors), at home and abroad, and no round trip makes money. The short end is unchanged.
Your rate shows the thirty-year rate in its new parts and where the market expects the dial. No save-format bump.
The traces move (default 619,699 people against 677,355; Rotterdam 834,678 against 711,024); the ensemble scores
22/25, H1 retired and A2 shipped as noise at its threshold, by Jerus's word (2026-10-21). Harness: CurveCheck.

### 0.8.14 — CL3, buildings that stay where they were put — 2026-10-21, shipped, see docs/queue/CL3-notes.md

The map's alone; the playtest's trace is byte-identical. Each district keeps a log of its count changes month by
month, saved in the map's sidecar (FORMAT 9; an older one loads into today's plans, box for box), and its plan
places the buildings in the order they came: the first batch as before, then each month's departures (the newest
leave, their lots freed) and arrivals (a month's types dealt in turn), each at the first place it fits, a cell
opened for the use of what opens it. Farms, power and water works, yards, car plants and truck depots open cells
from the district's far side; homes keep off mines; a cell's squares and boulevard are decided as it opens. A
district is full at PLAN_FILL (0.68) of its plots, and what spills keeps its month. His 1.7M city over a year:
41 buildings moved against 5,080; the playtest's ring gone (industry 7.0 km from the founding site, homes 10.2,
where they stood at 9.8 and 7.5). The playtest's city, out of ground, now turns away its newest houses at the edge
rather than its works: 3,570 packed without a street against 450. PlanCheck 11, MapCheck's sidecar sections and
LongPlaytest's layout watch are new.

### 0.8.13 — CL2, streets not a grid inside the blocks — 2026-10-20, shipped, see docs/queue/CL2-notes.md

The map's alone. Each homes cell, long blocks or squared (a boulevard's interior too), takes one of three street
layouts by a hash of the world's seed and its place: the comb as before, dropped crossings (T junctions, bends,
merged blocks, now and then a small green hole), or brick (the cross streets at alternating lines), a third each
(Jerus, the CL1 study's star 1). A cell a highway, railway, yard or reserve crosses keeps the comb: varied pieces
joined along a 45-degree highway drew a staircase. A merge in a varied cell takes up the stubs it leaves or is not
made. On his 1.7M city: dead ends 155 and buildings placed 17,987, both as before; a squared cell's streets 27.5%
of its ground against 30.6%. At the city's scale it still reads as a grid (CL4 changes that). PlanCheck 10 is
new; the trace is byte-identical to 0.8.12's, so no ensemble (EN1).


### 0.8.12 — EG1, deposits where the geology says — 2026-10-20, shipped, see docs/queue/EG1-notes.md

On the real Earth the fields now lie where the geology puts them (spec-earth2-terrain §8.5), so Jerus's Nova Scotia
cities no longer sit in a ring of oil and iron. Oil is drawn by each province's known petroleum a km2, with a tenth
of its class's weight where none is known; 40 estimated hand rows fill the US provinces and the Scotian Shelf, which
earth-1's USGS figures leave at nought. Iron keeps the shields' weight, a tenth elsewhere, and twenty in 96 recorded
iron districts (the Pilbara to Wabana). The Sydney coalfield reads its basin. An Earth field is three times wider and
a third as many, and a cluster stays on its own province's ground. Within 150 km of Halifax: iron 21 fields (417
before), oil on land none (53). earth-1.bin is unchanged. A generated world is drawn to the bit as before: the default
trace is byte-identical; Rotterdam's moves from month 1,464, when its city buys an iron field (711,024 people at the
end against 588,872). Save format 41 refuses an Earth save only. Harness: EarthDepositsCheck.

### EN1 — the ensemble only when the trace moves, in the tree, with a stored baseline — 2026-10-20, shipped untagged, see docs/queue/EN1-notes.md

The 80-run ensemble (16 seeds x 5 monetary policies) now runs only for a batch whose playtest trace moves (Jerus: "yes, do
that"), once, against the newest stored score, and main is never rerun. Its runner, until now only in the workbench zip
and in sessions' scratchpads, is `tools/ensemble/`: the driver; `ensemble.sh`, which snapshots `target/classes` and runs
five at a time on the PC (one under the cloud's lock); and the scorer, which reads pandas from `~/.cache/cbs-ensemble/py`.
`docs/ensemble/0.8.9.md` holds the first stored score: FR6's final run, still main's model. The scorer had counted 26
of its 27 criteria (A3's verdict was numpy's bool). Two premises out of date are restated: A2 from m240, past the
founding's rent boom, and H2 against the twin, as H1 is. So 0.8.9 scores 25/27, and S1 and R3 wait on Jerus (EN1-C),
with R3's fix proposed as RN1. A harness, EnsembleCheck, keeps the driver compiling against the tree. No game change.

### 0.8.11 — FR4, the freight screens — 2026-10-20, shipped, see docs/queue/FR4-notes.md

The last freight batch draws what FR2-FR7 built. Build's "Roads & transit" is Infrastructure again and holds the
ports and the Strategic Reserve, out of Industry; "Rail" is Freight (the rungs, the Rail Depot, the Truck Depot);
a berth's card says when it pays back, from the advice's own verdict. Sectors › Freight opens on a division strip
(All in legs, Haulage, Rail, Ports) and its Income page lists the shippers by division; every works' Operations
page shows How its tonnes move (each good's legs by mode, the bill by division, what a siding would save; Iron &
Steel's pellet plant by truck and with a siding). Infrastructure's railway and freight pages are one Freight page,
with a Ports page beside it; Policy has the port dues dial with its preview; Trade draws its band in legs. The
manual's freight pages are brought to 0.8.11. New pure models FreightView and TradeBand with their harnesses; one
saved tally (each sector's moves, read by nothing in the model). The trace is byte-identical to 0.8.10's.

### Docs pass 2026-10-19 — over FX3, TM1, FR2, FR7, FR3, FR5, FR6 and FX4 — shipped, no tag

The daily docs pass by a fresh session over the eight batches since the 2026-10-18 pass (71cf051..4b27f49).
Comments and one log line's text only: the freight sector model's comments, Game's, the timing helper's and the
interface's; every harness header against its sections (NewGameCheck 15, RailDrawCheck 20-21, TruckRouteCheck's
run order); the map's comments for FR5-FR7 (the Rail Depot's fan, kerb corners and interchanges, trucks, the
legend's 52 entries); docs/tree.md's entries for FR2-FR7's files, 143 buildings, the Rail sector named; the maps
regenerated. Flagged for a code batch: `Freight.getKept()` may read low since FR6; the Rail build card still says
"Owned by the rail sector"; the plane legend's 52 entries against LEGEND_ROWS 17; MapCheck's trackSurplus() labels.
Suite 118 of 120 on its tree: ScaleCheck as on main, StaleCheck fixed in its last commit and green on the merge.

### 0.8.10 — FX4, a new city after a reformed one founds at unit 1 — 2026-10-19, shipped, see docs/queue/FX4-notes.md

Not a regression of the freight batches (0.8.4 does the same): the denomination was a final field that
`Game.buildWorld()`, New Game, the load path and the constructor share, never reset, so a city founded in a window
that had loaded a reformed city kept its unit and money constants, parity read 0.0000 from month 2 and the rate ran
from 1.00 to 0.04. `buildWorld()` now resets the denomination and re-seeds the fifteen money constants at unit 1
first (`seedMoneyConstants()`, the load path's list made one method). Diagnosed on scratch copies of his autosave
and slot 2, never written. NewGameCheck 15. Gate: 120 harnesses, 119 passed, ScaleCheck's "...and it builds" main's
red; the trace byte-identical.

### 0.8.9 — FR6, the railway carries the city's own bulk, and the port yard — 2026-10-19, shipped, see docs/queue/FR6-notes.md

Of every bulk tonne bought at home the siding's part (.75) is offered the railway after the boundary's trade, on
the room the track, sets, stations and sidings leave, billed "Rail freight" at the railway's quote; with a station
and a sea terminal standing, .45 of the berths' bulk rides the port yard quay to door. City tonnes burn a third of a
truck's diesel, join the revenue the quote is struck over and order no track. The trucks carry a third fewer city
legs in the default playtest, 71% fewer on the Earth; the Earth playtest's city ends 23.5% smaller (FR6-C). A reset
rail net clears its hub across a save. HomeRailCheck new. Gate: 120 run, 119 passed, ScaleCheck's line main's.

### 0.8.8 — FR5, trucks on the map — 2026-10-19, shipped, see docs/queue/FR5-notes.md

Haulage's loads drawn as trucks at the near view alone, while Settings' "Trucks on the map" is on (default on;
D21): `TruckSchedule` in TrainSchedule's shape, from Freight's saved tally of the month's truck tonnes by load
(import blue, export orange, empty grey, home violet), one truck per N loads past 1,000 a month; on the highways
from the world line and on FR7's access roads to each gate; `TruckShapes` the body and colour. The model gains one
tally nothing in it reads; the trace byte-identical. TruckCheck and TruckRouteCheck new. Suite: 119 run beside FR6,
117 passed - ScaleCheck's line, and StaleCheck's README harness count, put right.

### 0.8.7 — FR3, the landlord port and the Bulk Berth — 2026-10-19, shipped, see docs/queue/FR3-notes.md

The city builds and keeps the sea terminals; Freight's third division, Ports (`sectors/PortDivision.java`), works
them on its payroll, bills every shipper's sea tonnes "Port handling" at the kind's quote, and pays the city port
dues the same month (a revenue line, "Port dues"). The dues' default is the annuity on the kind's berths over 30
years at the city's own rate, times the new dial `TaxPolicy.portDues`. The Bulk Berth (id 142, 2.5 Mt a year,
D$60M), Handysize and Supramax calls; a berth is ordered when its dues would cover it. Found: every id now crosses a
save (an id past a gap, 142 before 141, was lost). LandlordPortCheck new. Suite: 117 run, 116 passed, ScaleCheck's
line main's.

### 0.8.6 — FR7, track that goes somewhere, and roads for two needs — 2026-10-19, shipped, see docs/queue/FR7-notes.md

From his Halifax city at 0.8.3: track to dead ends, gravel everywhere, highways nearly never. The Rail Depot (id
141, 50,000 t a month) is a railway's first order, a station before any spur or line; goods through a station only;
the overbuild while the wagon sets lagged was real and is gone. The highways carry the through trips and the freight
gates' trucks, the streets the rest: two measures, two NEEDS YOU rows; a gravel road's repairs rise past 200
vehicles a day. The map: gravel grey, track only on a train's way, interchanges' ground, access roads to every
yard, terminal and Truck Depot, kerb corners. RailDepotCheck new. Suite: 116 run, 115 passed; ScaleCheck's
ten-billion copy builds no home (FR7-C, his call).

### 0.8.5 — FR2, the Freight sector — 2026-10-18, shipped, see docs/queue/FR2-notes.md

Freight in Rail's slot of `Sectors.KEYS`, its railway the Rail division. Haulage, its trucks, bills the city leg of
every bulk tonne once, to its buyer or exporter, at a quote its own books set; the trucks (D$215k, from the Heavy
Truck Plant, id 140, or the world) sized to the plant at nameplate, kept in Truck Depots of 100 (id 139); a bulk
works short of them runs at .6 + .4 x the share they carry. Vans carry goods only. The playtests move from month 3
and pass every audit and reload. SAVE_FORMAT 40 and OLDEST_LOADABLE_FORMAT 40: older saves no longer load.
HaulageCheck new. Suite: 115 run, 113 passed - ScaleCheck's rents-pull lines and CopperRefiningCheck's Fabrication
Shop line (FR2-C, his review).

### TM1 — soft timing, two batches' checks at once — 2026-10-18, shipped untagged, see docs/queue/TM1-notes.md

`Timing` is the one helper every timing assertion goes through (21 in 8 harnesses): under `-Dcbs.timing=soft` a
figure over its budget says SOFT and is not counted, so two batches' suites run side by side on the PC. The check
scripts set it by themselves while another batch's JVM or the game runs (`tools/jvms.ps1`), and `--timing` waits
for the other batches and runs the timing harnesses alone and hard, as `ship.sh`'s gate now does. TimingCheck new.
No game change.

### 0.8.4 — FX3, the freight map's faults, again — 2026-10-18, shipped, see docs/queue/FX3-notes.md

From his eye check of 0.8.3. One yard layout read by both the drawing and the trains (`TileRaster.yardLayout()`):
the fan lies on the line's longest clear stretch, a line crossing the yard is drawn through its throat, and every
train comes in along the line onto a siding, no longer across the drawn ones. A 45-degree highway is one
carriageway with its centre line, not a stair of stacks; a road two plots wide is one road, so no signal or
roundabout on every plot. The map's alone; the trace byte-identical. RailDrawCheck 21, MainLineCheck 12,
JunctionCheck 10 and 11.

### 0.8.3 — FX2, the freight map's faults — 2026-10-18, shipped, see docs/queue/FX2-notes.md

From his eye check of 0.8.1 and 0.8.2 on his Halifax city. The line to the world starts where an arm's track ends
on dry ground at the city's edge and runs out over land: his gate arm waited at the harbour, so the line began on
open water and every train ran out to it and back, a V over the sea; corridor 2's north arm now carries it, and the
main line, station and trains' way run from that arm. A highway is drawn only once it crosses an arterial at a ramp
(the stub alone in a block is gone); a ramp mid-highway is no longer its end; the world line's label stays in view.
Slices by Sonnet 5.5 at xhigh, reviewed by Claude. No save change; the trace identical but its run-time line. Gate:
112 of 113, EarthTerrainCheck 8 and 9's timings, red at the baseline too with his game running.

### 0.8.2 — FR1, trains on the map, as the ships are — 2026-10-18, shipped, see docs/queue/FR1-notes.md

The railway tallies its railed tonnes by kind of cargo, landed and shipped (saved, never billed), and
`TrainSchedule`, in BoatSchedule's shape, turns them into trains: unit trains of 8,000 t, mixed of 1,500 t,
intermodal of 100 boxes both ways, past 30 a month each drawn train standing for several. Each runs from the world
line along the main line and corridors through a yard's ladder onto a siding, stands and runs back out, a
locomotive at each end; drawn from L1 in, each wagon's mark from 8 px a plot, in the ships' four colours. The
freight station is a container yard when the railway moved boxes. Found: in a steel city the mixed train is the
common one. No DeepSeek key on the PC: Claude wrote it, the last slice by Sonnet 5.5. Playtests byte-identical.
Gate: 113 of 113, earth-1.bin named.

### Docs pass 2026-10-18 — over GS1, RV1, DeepSeek and FR0 — shipped, no tag

The docs pass by a fresh session over 5a7a66b..b0c777c. Comments only: TileRaster's header and banners for yards
and junctions, BuildingVisual's TRANSPORT class, MapView's world line and legend rows, CityRuns' gateway and main
line, CityMap's sidecar FORMAT 8, Gateways' WHY; three harness headers; docs/tree.md's 112 harnesses, README's
tools/deepseek/; 0.8.1's record into docs/notes/pending.md. Flagged: tools.Stale does not see a record's
components; MapCheck 1, 8 and 14 print joined titles, so docs/harnesses.md shows no heading for them; TileRaster's
RAIL_DASH unread since 0.8.1. Gate: 113 of 113, earth-1.bin named.

### 0.8.1 — FR0, the map's network, the first freight batch — 2026-10-18, shipped, see docs/queue/FR0-notes.md

The land's gateway: the bearing with the longest run of land from the founding site (on the Earth, toward the
nearest larger place along land), none for an island founding; each net's spine laid toward it, its arm grown
first, and the world's highway and line drawn on past the city's ground, "to the world". The main line from the
rail gateway to the freight station, double with a Freight Line. Rail drawn as rail (ballast, sleepers, two rails;
level crossings; an arterial over the main line a bridge); yards as fans of eight sidings with a shed, ore or boxes
and wagons, in an eleventh class, TRANSPORT; junctions by rule (signals, roundabouts, diamonds, stacks). Slices by
DeepSeek V4 Pro through tools/deepseek, reviewed by Claude. Found: half of twelve generated worlds' default sites
have no gateway. Map sidecar FORMAT 8; no save change (39); playtests byte-identical. Gate: 113 of 113 on the PC.

### 0.8.0 — the merges after I14: the other assistants and the tools — 2026-10-13 to 2026-10-17, no version bump

MapCheck's bounds read on the wall clock where the thread's CPU clock is too coarse (Windows); AllChecks -f writes
and reads its logs in UTF-8; ship.sh takes its merge back when main moved on origin during the checks. ChatGPT and
Gemini given briefs of their own (openai-dontread.md, gemini-notes.md), their work on branches, never main:
ChatGPT's current-code handoffs for R0 (docs/studies/research-1900.md) and CD1-H (spec-city-debt.md 8.1); Gemini's
GS1, ten of Stale's soft findings, six corrected in review, and the Prose fixes rules it taught. RV1: tools.Names
(the names a branch's new text uses that the tree does not declare, run by ship.sh on their branches) and the
assistant-review subagent. DeepSeek as the batch's coder (Jerus, 2026-10-17): tools/deepseek/agent.py and
docs/deepseek.md, CLAUDE.md's step 3; tried on an FR0 slice (6fd8dda, reverted, then restored as FR0's slice G).

### 0.8.0 — I14, the release that finishes industry: the materials on the map — 2026-10-13, shipped, see docs/queue/I14-notes/fixI14-notes.md

The oil chain (0.7.76-0.7.98) and the five materials chains (0.7.110-0.7.143) are whole, and now drawn as
themselves: every type of iron, oil, coal, stone and copper stands on its resource's sites by its type of field, on
as many as it takes (a Large Open-Pit Mine on twenty hematite sites, counted once) - coal's, stone's and copper's
first types had been placed nowhere. Each kind has a look of its own (open pits in the ore's colour, a shaft,
quarries, a leach plant, the wash plant, camps, planted forest), each processing industry's works one campus in its
colours (the arc furnaces keep their places), and a zone's districts are tinted in its sector's colour. Found: a
footprint of a tile's 32 plots threw the district's plan; capped at a cell's 31. MapCheck 15 holds it. Sidecar
FORMAT 7; no save change; playtests byte-identical. Gate: BuildMenuCheck 139, Stale 0 firm, MapCheck and PlanCheck
green; EarthTerrainCheck 8's Earth screen bound red, as on main on the same machine.

### 0.7.143 — I12, the materials pictograms drawn — 2026-10-13, shipped, see docs/queue/I12-notes/fixI12-notes.md

The nine materials industries' Operations pages open on their month as a picture, the refinery's pictogram made
general (spec-materials 2.13): a mine's fields as vessels filled to what is left, or a works' feeds by where they
came from, imports hatched; the works in ranks, each with its run and in a word the gate one more would fail; the
tank of what left the works under the industry's roof; who took it; the power and the month's note - every ribbon
one scale, in tonnes, the forest's in cubic metres. New model class IndustryPicture (pure), painted by
ui/SectorScreen with the refinery's painter. IndustryViewCheck 12 holds it: ribbons to scale, every label's figure
the view's, nothing off the frame at 1,389 x 868. A words probe and nine headless renders are in
docs/queue/I12-notes/. No save change. Gate: suite 109 of 109, BuildMenuCheck 139, Stale 0 firm, playtests
byte-identical.
