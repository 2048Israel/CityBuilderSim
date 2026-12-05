# UX23 - Policy, History, Rankings, the city, Alerts, Construction, the map card and the opening redone: notes

The rest of UX23 (docs/queue/UX23.md, all of it but section 7's chart, which shipped as UX23-C at 0.9.268), built
on batch/UX23 from origin/main 30f6d8a1c (0.9.274). Interface only, apart from the brief's PromisesFlow (a pure model
of what a screen draws) and read-only getters; no save change.

## Where it stands (kept current; a resumed session reads this first)

- Slice 1 (d5ca3802e): PromisesFlow + PromisesFlowCheck (44 OK on five fixtures), SalesTaxLedger.totalRefunded /
  totalPaidIn, DecisionLog.latest(n), Icons.ofTax, research.json's E-fertiliser line without "Q11".
- Slice 2 (83ccca95e): the hub (needs(), tiles(), the latest three decisions; HistoryScreen.openAtMonth), five areas, homeOf. Slice 3
  (9b3c9eff8): PolicyPagesCheck + ui.PolicyBench (doors, fit, hub). Slice 4 (a52584c0f, in progress): Frame.policyPanel(),
  Taxes one page, Who pays a sub-page; left: a Who pays row press lands on the hub, the hub overflows the panel by 73 px,
  section 4 not yet green, PolicyCheck not run, KeptBench still names the old tax pages.
- Slice 4b (990dabe2c): Taxes finished, the hub in the panel. Slice 5 (8a2ea35cf): Wages and Credit; the ladder an old door
  (wide) until UX20. Slice 6 (d79fa7ba5): Promises (by whom, The money as PromisesFlow's Sankey); PolicyPagesCheck 863
  assertions, the only reds Money › The policy rate's words over words (main's drawing, a page that leaves with UX22).
- Slice 7 + 7b (a80c0b435 cut off by the 11:54 restart, d559ba625): Research one page; PolicyPagesCheck section 8 (1,107
  assertions, the same 4 known reds). Slice 8 (b570aaf01): the opening one page, one preview of everything staged
  (CHECK 1 reproduced red on a 3-month city: the contribution card said the treasury pays $0, the pension card $176,
  together $104, cover 41%; headlines 0.00% and 0% against dials staged at 6.25% and 100%; the step read right on
  main's code, 0.28% not reproduced); OpeningPoliciesCheck 358 OK. Merged main at 0.9.275 (EDU3; Education.java and
  AllChecks.HARNESSES both sides kept). NewGameCheck no longer pokes the gone PolicyScreen.flagSeen.
- Slice 9 (46e5db508): History one page, the topics grouped down the side as presets (HistoryCheck section 9, 1,792 OK).
  Slice 10 (542d47c5b): Rankings a panel; Rankings.neighbours and Rankings.gap moved into the model (RankingsCheck
  section 23; RankingsCheck and FrameCheck green). Slice 11 (84c271d84): Construction one page, Pull down a sub-page,
  BuildingsStacks.payers(); new ConstructionPageCheck 152 OK, FrameCheck and ConstructionControlCheck green.
- Slice 12 (87daff5f1): Alerts, grouped, the order a choice, Letters and History tabs, the mail chip opening Letters;
  CHECK 4; AlertsCheck 411 OK (now a display harness), InboxCheck 90, FrameCheck 170, NeedsBarCheck green (its Food
  red was FrameBench.opensAs reading Frame.NARROW alone: it reads Frame.narrowPage() now). The dropped-down inbox
  list stays in the code (KeptBench's third panel and FollowBench use it; no click opens it) until the KeptCheck slice.
- Slice 13 (1556cff8f): the city: the marks, the ambers' chip, a mark's card in place, the strip's words and feet, the
  Building chip's queue; CHECK 5. AlertsCheck 511 OK, FrameCheck 174, NeedsBarCheck 189, ConstructionPageCheck 153.
  The merge's run (the laptop; UX22's dry run had the box) found two NEW reds: NewGameCheck 19 (three new view
  fields neither reset nor named) and DrawnEdgeCheck (the ambers' chip cut "childcare, people, ..."). Both mended: the
  fields named in NewGameCheck.WINDOWS, the chip's names whole (AlertRow.Names). With them went PolicyScreen's frame
  banner (now the hub, the areas and the old doors) and the orphaned page builders (BankRulesPane.build,
  HoldingsRulesPane.build: Credit's tracks and CentralDials draw those rules).
  The session restarted at about 18:30 with the slice's two hung AlertsCheck JVMs from 17:05 and 17:27 still up:
  ended by their own pids. Merged main at 0.9.277 (UXE1; 92a6d5e39: AllChecks' lists and CLAUDE.md's ui count, 108).
- Left for the end: KeptBench/KeptCheck still open the old tax, research and promise page names, and KeptCheck stops
  at History's gone filter box (11 NEW reds and an NPE, so its construction part is unverified); PagePictures still
  loops OpeningPolicies.PAGES (kept as {"The page"} with a no-op open);
- Next: the KeptCheck slice (KeptBench and KeptCheck to every redrawn page: History's picker and pins now the
  chart's, Policy's old page names, Construction, Alerts' inbox list to Letters; then the dead members go), UiSteadyCheck;
  the map card (after UX22 lands: it changes MapCards, MapLit, UserInterface, Pieces,
  KeptCheck, and brings PageDock and CentralDials; then Money's three pages leave for CentralDials, Who pays,
  Promises' pages and Construction's Pull down dock by PageDock).

## The calls (★ a design choice)

- What a payslip loses is `TaxPolicy.payslipShare(null)` (the wage tax and the three premiums, 0.7.36): already one
  getter, so none added; the mail chip's count is `Inbox.unreadLetters()` (UX3): already there.
- ★ PromisesFlow's Students promise is the schools' staff and buildings plus the students' grants (PolicyPreview.Promises
  counts the grants a students' cost): a second treasury band, so the head is what the six promises cost.
- ★ A source that raised more than its promise cost (tuition against a school cost of $0, a premium past the pensions)
  pays the promise's cost; the rest is `pastCost()`, the treasury's revenue, named and not drawn.
- research.json's E10 "requires" text keeps "(a new good, Q16)": no screen prints `requires` (ResearchCheck alone reads it).
- ★ Policy goes into the panel through `Frame.policyPanel()`, a predicate beside Finances' `borrowing()` in
  `narrowPage()`, not through `Frame.NARROW`: the old doors' pages (Money until UX22 lands, Zoning until UX21) stay
  wide and unchanged, as today, since they have no narrow form and are leaving.
- ★ Who pays is a sub-page of Taxes (Policy › Taxes › Who pays) built as one Node; it docks beside the panel once
  UX22's PageDock is on main.
- ★ The research row of "what needs a decision" is red when something is in reach and nobody works at it, amber
  (the quiet line) when nothing is: a young town would otherwise open on a red row it cannot answer.
- ★ The hub's needs rows keep no "NEW the month first seen" marker (mockup 1 draws none): `PolicyScreen.flagSeen` went
  with the flag cards, and NewGameCheck's reset fixture no longer pokes it (the field is gone, so nothing is left to reset).
- ★ Credit draws the bank rules (BankRules' nine dials, each on a track with the bank's ratio ticked and its own target
  grey) and HO4's seven borrowers' rules; the holdings rules stay the central bank's (CentralDials draws them), and LP1's
  retention row is LP1's to add when it ships (LP1-R).
- ★ The opening's Esc starts the city as it stands (Skip's place); the sector chips show twelve and "+ N more".
- PolicyPreview gains `promisesCostUnder(g, p)` and `promisesRaisedUnder(g, p)`, read-only: the opening's head is a sum
  under a whole staged policy, so it is the model's, not the screen's.
- Rankings' gap to the place above and the places either side were screen helpers: they are `Rankings.gap(above, me)`
  and `Rankings.neighbours(table)` now, and RankingsCheck holds them to the arithmetic they replace.
- CHECK 2 (whose is the Construction Materials Plant?): a sector's site handed wholly to the foreign crews has every
  contract in `getAbroadContracts()` and none at home, so the tag's fallback named it the City's while
  `isCitysOwn()` (false with no home contract) drew it purple and "their order". Probed: a Retail site handed wholly
  abroad printed contracts [], abroad [Retail], the old tag [City]. `BuildingsStacks.payers()` (home then abroad,
  each once, read-only) is what the tag, the group and the colour read; `isCitySite()` keeps what the player may
  reorder. ★ The city's own site with the foreign crews alone ends the city's group, tagged City, no arrows.
- ★ Construction's Pull down is a sub-page (Build › Construction › Pull down) with its button on the path line
  beside Wide until UX22's PageDock; a pick replaces the list with today's staging card, Discard brings the list
  back; the list is whole (no "all ›" cut). The old tab names land: Timeline on the list, Demolish on Pull down.
- ★ The queue gauge runs to max(knee + BuildersShort.HALF_MONTHS, 1.2 × the farthest of the knee, the foreign
  crews' threshold and the queue); "their order" is the group's head, not repeated on each row.
- CHECK 4 (a figure heading an alert that its sentence is not about): five kinds printed the figure their steps are in
  beside a line about another. `Alerts.Reading` gains a `headline` (what `figure()` prints; "" for the value in its
  unit), set from getters, never read by a month: HIGHWAYS the share of through traffic on highways
  (`getThroughServed()`), PENSIONS and BUDGET the money short a month, DOLLAR_DEBT the debt owed, MONEY_LEAVING
  stopped by a fall the fall its reason names (`CapitalFlows.stopFall()`, read back from the saved reason's own words,
  whose two halves are now one constant pair: no save change, and the reason's text is the same). AlertsCheck 14
  holds value, holds, bad and the steps unchanged.
- CHECK 5's mail chip already counted `Inbox.unreadLetters()`: its 2 was two settled letters not yet opened.
- ★ Alerts' groups are `Alerts.Group` (people, services, the ground, the money, the business, then the game's), one per
  kind by `Alerts.groupOf`, the mockup's heads, not the 31 pages; three `Alerts.Page` values join the enum's end for
  the heads' links (SERVICES, INFRASTRUCTURE, SECTORS; no page is saved by its ordinal). The History sentence sits
  under the time line, above the bar's card, as the mockup draws it.
- CHECK 5 (a), the strip's trust 29% beside the alert's 30%: one getter (`getCredibility()`) written two ways, the
  strip's `Money.trust` flooring it and the alert's share words rounding it. Both floor now (`Alerts.trustWords`, which
  `Money.trust` calls), so a trust of 49.6% never reads "50%" beside a line that says it is under half.
- CHECK 5 (b), a place label under the alert marks: `MapView`'s trade-arrow names and the nations' labels sat about
  56 px down, inside the row's band; they stand below `MapView.ROW_BAND_PX` now.
- ★ Every red alert is a mark with its figure, with no "+N". Where the row is short of room the ambers' chip drops its
  names first, then the reds go compact (the figure alone on the alert's colour, the title in the tooltip and the card):
  16 reds beside the panel at 1536 x 864 fit that way. The ambers' short names ("the highway", "idle", "owed") are
  `AlertRow.shortName`'s, the mockup's words.
- ★ A mark's card opens on a click and closes on a second click, Esc (through `Frame.escape`) or a click on the map;
  the hover card went (a tooltip with the title); a right click still puts a mark away, as before.
- ★ The Building chip says the queue ("· 14 mo") and Construction's QUEUE and its gauge's marker read the same
  `BuildingManager.monthsQueued()` (what the price of a point and the foreign crews' threshold are priced by;
  "stalled" where `foreignTradeOn()` is false). The page's old figure, everything owed on site over the output at every
  post, counted the foreign crews' book, so it read apart from the price's. The chip's months keep a least width
  ("· 99 mo") so the strip's right end does not move with a digit.
- ★ The strip's foot under a figure an open alert is about is 2 px always taken (clear where none is), so the strip's
  height never moves; the treasury's state word is the first alert about it, red before amber.
- NewGameCheck 19: `PolicyScreen.whoTax` (the tax Who pays shows) is named with the pages a tab was left on;
  `PolicyScreen.promisesView` (by whom or the money) and `AlertsScreen.order` (by page, by age, worst first) with what
  a view shows: each is the player's choice of view, kept for the session as its neighbours are, none a city's.
- ★ The ambers' chip gives way a whole name at a time, the rest "and N more" ("childcare, people and 2 more"), never
  a cut word (UXE1's DrawnEdgeCheck) and never "+N" (AlertsCheck: nothing on the row says one); short of room for
  even one name, the names go and the count stays. `AlertRow.Names` measures each try with the label's own font.
- `BankRulesPane.build` and `HoldingsRulesPane.build` (Policy › Credit's and Money's old pages of rules as cards)
  were left with no caller by slices 5 and 12: removed; each class keeps the one member still read (the Ladder knob,
  the financing line).
