# GLB1-B — founding and the starting policies on the globe

Builder: Claude (Opus), branch batch/GLB1-B cut from origin/main dc6034b43
(0.9.351). Requirement: docs/queue/GLB1.md point 3 and its QUEUE row; the
design is Jerus's mock-up (menu-mockups-2026-12-14: 7-pc-flow.png,
8-policy-choices.png, prototype/globe-menu.html), never committed.

## The plan (decided before building)

★ One globe. The founding page is GLB1-A's MenuGlobe at full size in a
founding mode, not FoundingScreen's 560 x 270 Globe at a new size: the main
screen's globe instance carries into founding (New city and Tutorial hand it
over, so the camera does not jump; Load's "new city" makes a fresh one). The
founding mode adds what the old founding globe had: a click on land picks
the spot, the spot and the site's 5 km ring, the close tier (the city's own
far ground below the handoff, down to 150 m a pixel), W/A/S/D, and a dive
for Start. FoundingScreen.Globe goes.

★ The city is founded at Start, not at Next. Step 1 (place, name, starting
money, More options) and step 2 (three questions, the wage figure,
Fine-tune) hold choices only; Back between them founds and discards
nothing, and Back from step 1 leaves the live city as it was. Start: the
dive, then UserInterface.foundCity with the staged promises: newGame, the
staged dials put on the city through PolicyScreen.applyOpening (the old
popup's own path), openCity, the offer of the tour. All on None stages
nothing, which is today's "Start as it stands" path.

★ Step 2 previews against the founding policy (a fresh TaxPolicy opened at
founding, as Founding.foundingBuildersRate builds it) with the staged
values on a copy; a harness asserts the founded city's five dials and its
payslip share equal what step 2 showed. No model file changes.

★ More options and Fine-tune each open a second panel beside the first, so
nothing scrolls at 1280 x 720.

★ The questions are named as the Policy tab names them (Pensions, EI, Food
assistance), the lead points at Policy › Transfers, and each line under a
question reads its dials through the dials' own readings (Money.pct2,
PolicyScreen.pct0). His table, on OpeningPolicies.DIALS' keys, every value
a step of its dial and inside its limit (checked: contrib .0025 steps to
20%, pension .01 to 100%, eiPremium .0005 to 10%, eiBenefit .01 to 100%,
food .05 to 100%).

★ Esc on step 2 is Back (it was "Start as it stands" on the popup); Esc on
step 1 returns to the main screen. Enter is Next, then Start.

★ The tutorial (TOUR2): step 1 with the quick start's spot, its button
"Start the city", no step 2 (policies skipped), the tour on the city.

★ The first city's "Use the defaults" button (TOUR1) goes: step 2 opens on
None, so Start is the defaults.

★ desk-chat's line "The city pays whatever workers don't." is replaced by
"The treasury pays whatever the premiums do not cover." (PolicyPreview's
own account: the promises cost the treasury their benefits less what the
premiums raise); "workers don't" left it unclear what they do not do.

## On main first (dc6034b43, probe target/probe GlbFitProbe, FirstHourBench)

- 1280 x 720: the founding page (Random spot pressed, Found lit) scrolls
  160 px, Found the city below the window's edge; the opening policies
  popup scrolls 112 px. 1920 x 1080: neither scrolls, no faults. Picture
  target/GLB1-B-pictures/before/ (not committed). The brief's account holds.
- Found the city (game.newGame) took 1,155 ms at 1280 x 720 and 2,135 ms at
  1920 x 1080 on the laptop: the wait Start will carry.
- Routes into founding on main: the main screen's New city and Tutorial
  (Start with the tutorial for a new player); the Esc box's Main menu leads
  there. The Load page has no "new city" button on main: no third route.

## Slice S1: MenuGlobe's founding mode (Sonnet)

Site (picked, key), found(site), pickable, marks, centre, dive, latLonAt,
at, kmPx; PICK_KM_PX 0.3, LEAST_KM_PX 0.15. Outside founding mode the
main screen's paths are as they were (reviewed: site == null keeps drag,
zoom, the pixel budget, frame() and the pins).
- ★ Handoff to the close tier at max(GlobeFrame.halfPixelKm(camera),
  0.75 km a pixel) (NORTH_UP_KM_PX): GlobeFrame rolls toward its city's
  plane from 0.75 and goes to its PLANE tier below 0.48, so a wide view
  closer than 0.75 on a camera this wide would roll. 0.774 km at 1280 x
  720; 0.75 at 1920 x 1080 (halfPixelKm alone gives 0.42 there; the corner
  gap at the handoff is about 1.6 px instead of half a pixel).
- ★ The close tier at rest at most CLOSE_PIXELS 500,000 (4,000,000 took
  249-304 ms a frame at 0.3 km a pixel; now 59-65 ms; moving 32-57 ms).
- ★ The wide far rule (0.75 to 7.4 km a pixel) cost up to 1.1 s a full
  frame at rest at 3 km and 3.5 s at 7.3: moving frames there use the
  picture's texture (8.5 ms); at rest the rule draws FAR_PIXEL_KM / kmPx
  pixels, FAR_PIXEL_KM 500,000 (worst 321 ms at 2.4 km a pixel), and above
  about 2.5 km a pixel, where that budget would fall below the texture's
  own detail, the texture at full size (61 ms at 3 km).
- Smoke run in a real window: a pick returns the clicked pixel in both
  tiers, a close drag keeps the grabbed point to 0.2 px, W turns north,
  centre 544 ms, dive 750 ms.

## Slice S2a: step 2's model and panels (Sonnet)

OpeningPolicies is no longer a popup: it holds what step 2 stages
(staged, keyed by OpeningPolicies.DIALS) and draws its panels
(policies(), fineTune()). QUESTIONS is GLB1.md's table on the DIALS keys;
None is staged as nothing. UserInterface.foundCity(Founding, Map) founds,
then stages and applies the promises the way the popup's Start did
(dropProposal, stage, applyOpening); with no promises it is the popup's
"Start as it stands" without the popup.
- ★ Step 2 previews against a fresh founding policy (openingPolicy():
  new TaxPolicy, openAtFounding), since the city is not founded until
  Start. The slice's probe: a city founded with no promises has the five
  dials at 0, wage tax 0.15, payslip share 0.15, equal to the preview;
  founded on Lean, [0.04, 0.60, 0.016, 0.75, 0.25] and payslip 0.206,
  equal to the preview's.
- PolicyScreen.applyFoot no longer asks whether the popup is up; the
  popup's key branch, backdrop and game-menu entries are gone.
- PagePictures' two opening pages show the Policy tab's Pensions page with
  the same staged values until S2b gives them the founding steps.

## Slice S2b: the page, two steps beside the menu globe (Sonnet)

FoundingScreen rewritten: a panel at the window's left over GLB1-A's
MenuGlobe (its founding mode, S1); its own 560 x 270 Globe and groundPixels
are gone. Step 1: "New city" "1 of 2", Where (search, Random, a click on
land), the spot's lines, Name, Starting money (Insane, Lean, Standard,
Wealthy), More options (a second panel: the money's name, own amounts,
gold, Earth or Generated and the seed, equipment, the path), "‹ Back" and
"Next". Step 2: "Starting policies" "2 of 2", the three questions, Off
every wage, Fine-tune (a second panel), "‹ Back" and "Start the city".
- ★ The page's redraws keep the globe on the title layer (clearMenu's
  keepPage overload, package-private now) and rebuild only the panels:
  MenuGlobe stops a flight and re-reads its saves at every detach, so a
  whole redraw would have killed the dive. The probe: the globe left the
  scene 0 times across 12 redraws and both steps, once when the city
  opened.
- ★ New city and Tutorial hand the main screen's own globe to the page
  (foundingScreen.show(globe)), so the camera does not jump; show() with
  no globe (benches) makes a fresh one. Tutorial sets tourAfterFounding
  before the page reads it: step 1 only, its button "Start the city".
- ★ Esc closes an open second panel, then goes from step 2 to step 1, then
  is the main screen's; Enter is Next, then Start, one press each (the
  fence: the Enter that went on starts nothing while held). Nothing acts
  during the dive (a second Start, Enter, Esc or a redraw).
- A generated world: not pickable, no marks, Where one line, "A generated
  world, seed N." (seedWords says "the detail below the data", the Earth's
  wording). Founds with no spot and no dive.
- The why-not line says only what is not about the spot (the spot's own
  lines already say none, measuring or refused); problem() still gates
  Next and Start. A seed typed under More options measures the spot's
  card again after 300 ms. kindChip's side padding 18 to 14 and
  PATH_SEED_FIELD 130 to 120, so the path's row fits 360 px.
- Probe at 1280 x 720 and 1920 x 1080, 36 OK each: no fault and no scroll
  room on step 1, More options, step 2, Fine-tune, the generated step 1
  and the tutorial's; Back keeps the spot, name, money and promises;
  Lean founds [0.04, 0.60, 0.016, 0.75, 0.25] with Wealthy's 64,708.66.
- "Random" names two buttons while More options is open: the spot's (the
  mock-up's word) and the path's chip (WN3's). Left as it is: different
  panels, each its own sense.

## desk-chat and Jerus on the pictures (2026-12-17)

- 14:00 desk-chat: the flow reads well; "it is 0.00%" under Fine-tune's
  sliders read as a wrong value before there is a city, and the water
  line said what the water warning says. Both mended (3f77efa75).
- 14:44 Jerus: "Remember super few text, like small text below buttons
  is basically banned". Slice S4 (b966a1f42): the money cards are name and
  figure; the water warning alone when it shows; step 2's lead is "Change
  these later in Policy › Transfers."; no line under the questions (each
  choice's words are its button's tooltip) or in Off every wage (the box's
  tooltip); Fine-tune has no line under its sliders (Ladder.endsLine(false),
  every other Ladder as it was); More options' paragraphs went into their
  (i) and the controls' tooltips. Every figure kept. 16:51 desk-chat:
  "Seen: clean, exactly the rule." Pictures in target/GLB1-B-pictures/text/.

## Slice S3: the checks restated by reality (Sonnet)

- OpeningPoliciesCheck, on step 2 from the main screen as a player goes
  (New city, Random, Next, Start): 1 step 2 after step 1 (Next, Enter, the
  fence, nothing founded before Start, Back, Esc); 2 the controls (three
  questions, None at the start, no sector chip or Apply, Fine-tune's dials
  on their Levers' ends and steps through the sliders, no ends line); 3 each
  choice sets its dials against Jerus's table typed in the check, Start
  puts them on the city from the first month, Off every wage equals the
  city's payslip share, and the city is save for save to two months on the
  one whose player set the same on the PROMISES pages; 4 all None is
  newGame()'s city save for save; 5 nothing of the last city; 6 saved before
  the first press, it plays on to the bit; 7 fits and holds still at 1280 x
  720 and 1920 x 1080; 8 before the first month (the Policy tab's half);
  9 one preview of everything staged.
- FirstHourCheck: the labels (Random, Next, Start the city); the first
  city's step 2 opens on None and Start founds the defaults (FirstHour.
  DEFAULTS, "Use the defaults", removed with its button); the tutorial has
  no step 2; the fence pairs run step 1 to step 2 and step 2 through the
  dive to the offer; Esc on step 2 is Back, so it left the pairs.
- OpeningBench rewritten around the page; FirstHourBench gained
  foundingStep, pressLink, hasLink, seedTip; LaunchNoteBench.openCity no
  longer presses "Start as it stands" (foundCity opens the city itself).
- PagePictures' two opening pages show the Policy tab's Pensions page with
  the same staged values (S2a): the popup they pictured is gone.

## The proof: all None is main's "Start as it stands", byte for byte

A helper founded the same Founding on main (dc6034b43: ui.foundCity(f),
then "Start as it stands" on the popup) and on the branch (3f77efa75:
ui.foundCity(f), what Start calls on all None), saved each through
SaveFileCheck.handSave at founding (month 1), month 3 and month 13, and
compared: Founding.defaults(), defaults().withUnfitted(true).withGold(true),
and defaults().onEarth(45.5, -73.6). Every pair: 0 differences by
SaveFileCheck.jsonDiff, and the files byte-identical once sameCity's six
per-run keys (savedAt, slotName, mapStamp, savePairToken, cityId,
timelineId) are dropped; main against itself differs in those six alone.
OpeningPoliciesCheck 4 holds the same on the branch against newGame().

LongPlaytest's default trace is byte-identical by construction: no model
file changed (outside ui/ the batch touches two harnesses and FirstHour's
removed DEFAULTS words); the gate's LongPlaytest reads it again.

## For the manual

- Founding a city is two steps in a panel beside the globe. New city (or
  the tutorial) carries the main screen's globe into it.
- Step 1, "New city": Where (type a place in "Search a place" and pick a
  hit, press Random, or click land on the globe; drag, the wheel and W, A,
  S, D move it), the city's Name, and Starting money (Insane, Lean,
  Standard, Wealthy). More options opens a second panel: the money's name,
  your own amounts, Start on gold, the world (Earth, or Generated from a
  seed), the city's equipment (1900 or All fitted) and the world beyond the
  city (Historical or Random). Next goes on; ‹ Back returns to the main
  screen.
- Step 2, "Starting policies": Pensions, EI and Food assistance, each
  None, Lean or Generous (None to start). Lean: workers pay 4% for a pension
  of 60% of the founding unskilled wage, 1.6% for EI paying 75% of the wage
  lost, and the city pays 25% of an eligible household's baskets. Generous:
  1% for 95%, 0% for 90%, and 75%. Off every wage shows the share of every
  wage the wage tax and the premiums take. Fine-tune shows the five dials.
  Everything here can be changed later in Policy › Transfers; sector
  subsidies are set there only.
- Start the city dives into the spot and founds it. ‹ Back (or Esc) goes
  from step 2 to step 1 with everything kept; Esc closes Fine-tune or More
  options first. Enter is Next, then Start the city.
- The tutorial founds from step 1 ("Start the city"), with no starting
  policies, and starts the tour.
- The popup of starting policies after founding, its "Start as it stands"
  and the first city's "Use the defaults" are gone.

## The merge of 0.9.352 (SVS1) and its two reds

Merged origin/main c98b6f1b9 (SVS1) at f1b6304f1: two conflicts, both
SVS1's ask before another city meeting the globe's handover. New city and
Tutorial are now beforeAnotherCity(() -> foundingScreen.show(globe)), the
tutorial's flag set inside, before show reads it; FirstHourCheck's
toFounding keeps SVS1's asserted card and waits on Next. The pick then
found two reds the merge made, not the page: SVS1's card ("Save it to
Slot 1 / Replace it / Cancel") now stands before the founding page
whenever the city open is the autosave's only copy, and the restated
fixtures pressed New city from such a city. They now let the city go as a
player does (FirstHourCheck.letTheCityGo after each New city, OpeningBench.
replaceIfAsked), and toFounding still asserts the card.

Currency.nameProblem's "Name the currency, or untick the box to name it
after the city." named a box the founding page has not had since WN4 (a
link, "name it after the city"); it is the page's own why-not line, so it
reads "Name the currency, or name it after the city." now. Only the
founding page shows it; no month reads it.

## Checks

- --fast: compile OK, Stale 0 firm (after every slice and the merge).
- The pick (23 of 327 for 15 files, scope simulation: FirstHour.java) with
  FoundingSchoolsCheck, FoundingYardCheck, FirstHourCheck, NewGameCheck
  and OpeningPoliciesCheck by name, on the box (404 s): green but for the
  merge's two reds above; after the mend, FirstHourCheck, OpeningPolicies
  Check and NewGameCheck by name: suite OK (box, 229 s).
- KeptCheck (Ladder.endsLine), laptop: only main's two known reds
  (Household money; Sectors, The chain).
- Box seconds: FirstHourCheck 200.8 (183.0 at SVS1: the dives and the
  second step), OpeningPoliciesCheck 138.6 (about 132-150 on main),
  NewGameCheck 32.4.
- The byte-for-byte proof above; S2b's probe and S4's at 1280 x 720 and
  1920 x 1080 (no fault, no scroll room on every step and panel).

## Left for Jerus

Nothing decided for him here. The money cards' and questions' words are
in tooltips now; if a word should come back on the page it is his call.

## REV-GLB1-B round 1 (dd8881c5c, 20 findings, 15 P1)

The orchestrator's mail of 2026-12-17 18:11 (cbs\bus\GLB1-B\cur\
20261217-181131-726-orchestrator-975f.txt) has the findings verbatim and
how to mend them. Each mend is red before and green after on the merged
tree (0.9.352; main since then moved only QUEUE.md and CUR2's brief).
CUR2, the founding money, is the row after this one, not built here.

Decisions (★ mine, where the mail left a choice):

| # | mend | slice | red / green |
|---|---|---|---|
| 1 | the globe picks only on step 1, not on step 2 or in the dive; Back gives it back | RA | red → green (10) |
| 2 | ★ a pending Earth lookup is neither world: Next and Start off until it lands, its answer kept only for its own visit and query | RA | red → green (10) |
| 3 | ★ text in the search: its hits, or "No place found.", in place of the spot lines and Next off; any pick (a hit, Random, the globe) empties the search | RA | red → green (10) |
| 4 | ★ OpeningPolicies.settle() stages every Fine-tune ladder's shown value; Next, Back, Start and Enter settle first | RB | red → green (11) |
| 5 | the Where line's seed follows the field and Random; MenuGlobe repaints its close terrain when the site's seed changes | RA, RC | red → green (10, 12) |
| 6 | ★ the dive locks the whole panel and the globe; MenuGlobe takes no centre() in a dive; a dive that ends without landing unlocks the page | RA | red → green (10) |
| 7 | ★ a visit token, raised by show() and by leaving: every late answer (a lookup, Random, a seed, quick start, a measure, the landing) is dropped unless its token, the screen and the globe still match | RA | red → green (10) |
| 8 | ★ Random empties the spot until its answer, so no redraw or seed measure asks for the old site | RA | red → green (10) |
| 9 | ★ no founding while an exit's save or the quit question is up: Start off, and a landing that finds one founds nothing and unlocks | RA | red → green (10) |
| 10 | a click outside the drawn globe picks nothing; the projection is the current size's, or the click is dropped until the repaint | RC | red → green (12) |
| 11 | P does nothing on step 2 or in the dive; the P guard and the running-clock test come back | RB | red → green (11); clock restored |
| 12 | + and - buttons on the founding globe as before, and the keys | RC | red → green (12) |
| 13 | PagePictures' two opening pages draw step 2 (all None; Lean with Fine-tune) on a fixed generated world | RD | red → green (UiSteadyCheck 6) |
| 14 | own amounts fit their fields at both sizes; the fit check counts a field's text | RD | red → green (7) |
| 15 | ★ the EI choices' tooltips name the insured maximum and the twelve months from Unemployment's own figures; the cap check comes back | RD | red → green (2, tooltips) |
| 16 | ★ the page's redraw refreshes in place (no rebuild): the check holds node identity and focus, and a fresh draw equal to the kept one | RB | red → green (7, 11) |
| 17 | positive first-month pensions and pension per senior, exact dial equality, Generous' zero premium, back | RD | restored; red by mutation |
| 18 | fixed generated defaults and 1900 on gold back; the save comparison red on a dropped option | RD | restored; red by mutation |
| 19 | the 5% food edit by Enter back; a Fine-tune rate no preset has reaches the founded city | RD | restored; red by mutation |
| 20 | ★ FoundingScreen's own repeat fence goes: InputFence alone, while it is up; the bench waits out a dive; FirstHourCheck asserts the exact step | RB | red → green (11); exact step restored |

### Slice RA (Sonnet): 1, 2, 3, 5's Where line, 6, 7, 8, 9

OpeningPoliciesCheck section 10, through OpeningBench (seams:
FoundingScreen.holding, MenuGlobe.flying, the bench's hold, release and
globe click; nothing in play). Red on e8fe01093, green after (box, the
three founding checks by name, suite OK, 236 s):
- 1 "a click on the globe at step 2 changes nothing: the spot is the one
  Next went on with" (MenuGlobe.lock).
- 2 "while the Earth's data is being looked for, Next is off", "...and
  Enter does not go on with a name typed: step 1 stands", "the lookup
  lands on the Earth with step 1 where it was".
- 3 "a search with no match says "No place found." and leaves Next off",
  "Random empties the search", "a click on the globe empties the search
  and picks the spot".
- 5 "on a generated world the Where line follows the seed typed".
- 6 "a spot picked in the dive neither moves it nor cancels it", "the dive
  locks the whole panel: nothing on it can be used" (MenuGlobe.dive takes
  a lost callback; no centre() in a dive).
- 7 "a Random for a card that was left picks no spot for the next city",
  "...and names nothing" (the visit token; UserInterface.clearMenu calls
  FoundingScreen.leaving()).
- 8 "a redraw of the page while Random's answer is out leaves it its
  place" (Random's pending spot reads "Choosing a place…").
- 9 "a landing that finds the quit question up founds nothing"
  (UserInterface.exitAsked(): quitDialog, which the exit's saving card
  and its failure card hold too).

### Slice RB (Sonnet): 4, 11, 16, 20

OpeningPoliciesCheck section 11 and section 7's fits() extended; the
three founding checks by name, suite OK (laptop: the box held SCH1's dry).
Red on 418727da3, green after:
- 4 "Back with the thumb held keeps the rate its reading showed: the
  contribution is staged at 3.00%" (staged {}), "Enter with the thumb held
  founds the rate its reading showed: food assistance 45%" (0.0). Fine-
  tune stages the shown value through Ladder.onTrack, no redraw; Ladder
  itself unchanged (not settle(): one hook, every way on).
- 11 "P opens no menu over step 2: the page and its step stand"
  (showMainMenu), "P does nothing in the dive...", "...and the dive lands
  on its map: P did not abort it" (FoundingScreen.ignoresP()). Main's
  running-clock check restored for step 2 and the dive; green on HEAD as
  well (the founding page is a game menu), so a guard, not a red.
- 16 "an unchanged redraw moves, makes and loses no node" and "...the
  focus stays on the node that had it" (the focus went to the globe), on
  all four states at both sizes; "the page kept is the page built new"
  restored (green on HEAD: both sides rebuilt). draw() (ui.redraw) writes
  in place; rebuild() is the page's own changes; fillSpot keeps unchanged
  lines. OpeningPolicies has no Kept pool, so in place, not Kept.
- 20 "with the window's fence let down, the next Enter is the page's own
  and starts the city: the page keeps no fence of its own" (enterDown,
  fenceScene and the release filter gone; InputFence alone). The exact
  step in FirstHourCheck and FirstHourBench.mark()'s wait for a pending
  dive were green on HEAD too: tightened, not red.

### Slice RC (Sonnet): 5's ground, 10, 12

OpeningPoliciesCheck section 12, 14 FAIL on 9c81bc4a6 (kept in
target/checks/red-RC-12.txt), all OK after; the three founding checks by
name on the box, suite OK, 228 s (OpeningPoliciesCheck 203.5 s now,
138.6 before the round: sections 10-12).
- 5 "a seed typed on the Earth repaints the ground close to the spot..."
  and "a seed typed on a generated world repaints..." (MenuGlobe repaints
  when the key the page names changes; the seed field tells it).
- 10 "a click left of the globe's picture picks nothing..." and "a click
  made after the window grew, before the picture is drawn again, lands on
  the ground the picture on show has there..." ★ projected through the
  picture on show, stretched to the size, not dropped.
- 12 "the founding globe has a + and a - button", "Closer" and "Wider",
  two wheel notches each, stopping where the wheel does; the - and + keys
  (= and the numpad's) unless a field is typed in. Founding mode only: the
  main screen's globe has none.
On a generated world the globe stays the Earth's (the page's Site.key
names the Earth): a generated world has no place on it, so nothing here.

### Slice RD (Sonnet): 13, 14, 15, 17, 18, 19

- 13 red on cb349cc12 (UiSteadyCheck's new section 6, the page walk):
  "212-opening-the-page: it is the founding page's step 2 ("Starting
  policies", "2 of 2")", "213-opening-staged: Lean is lit on all three
  questions", "...Fine-tune is open, with its five dials" (they read
  showPolicyMenu). Both pages keep their place; step 2 on
  PagePictures.OPENING_SEED, no Earth lookup; the walk's city untouched
  and the next page lets the page go.
- 14 red: "nothing is cut short" on the own-amounts states at both sizes
  ("2.5883463842978416" 126 px in 94). The fit check counts a field's
  text (its prompt when empty); AMOUNT_FIELD 160; own amounts and own
  money are new states of section 7.
- 15 red: the EI Lean and Generous tooltips lacked the maximum and the
  months. OpeningPolicies.eiLimits(): "up to the insured maximum of 1.66
  times the unskilled wage a month, for up to 12 months", from
  Unemployment's constants; ★ the rule, not a figure: a 1900 city strikes
  its unskilled wage on 1901's. The cap check of the popup's EI card now
  stands on these tooltips; the Policy tab's (section 8) was kept.
- 17 restored in started(): == on the dials, first-month pensions paid
  > 0 and per senior, the contribution, Generous' getEiPremiums() == 0.
  Red by one-site mutations, each run apart (round 2): a copied
  EconomyManager with only getPensionsPaid() returning 0
  (target/rd/m1asrc, its run target/rd/mut1a.txt) turned only "Lean on
  all three: the first month paid its seniors the pension promised" and
  the same for Generous red ("paid 0.0", RD 2 FAILED); one with only
  totalEiPremiums = eiPremiums + 1e-6 (m1bsrc, mut1b.txt) turned only
  "Generous on all three: the second month, its first payroll, took the
  pension contribution and the EI premium: $11.47 and $0.00" red (RD 1
  FAILED). Round 1's m1src held both sites at once (mut1.txt).
- 18 none() and started() found through the page on Founding.defaults()
  and 1900 on gold (toStepTwo(b, Founding), typePathSeed); the comparison
  city is newGame of the harness's own Founding. Red by mutation: a
  FoundingScreen copy dropping withGold.
- 19 FirstHourCheck's enterOnStepTwo: food 5% by Fine-tune, Enter, the
  city's food assistance exactly 0.05 (FirstHourBench.dialStep);
  OpeningPoliciesCheck 9 starts on four non-preset rates, no reset. Red
  by mutation: start() dropping .05.
- The nine harnesses by name on the box: UiSteadyCheck red on its own new
  lines first (Game.getFounding() is a new record each call: compared by
  signature), then green alone (235.8 s). KeptCheck 891.1, PanelPages
  370.7, MoneyPages 366.7, OpeningPolicies 230.0, FinancesPanel 204.4,
  FirstHour 202.8, Frame 107.3, NewGame 26.2: green.

### Round 1's checks

The pick (42 of 327 for 59 files; FoundingScreen, MenuGlobe,
OpeningPolicies, PagePictures read by no harness, so named) with
FoundingSchoolsCheck, FoundingYardCheck, FirstHourCheck, NewGameCheck,
OpeningPoliciesCheck, UiSteadyCheck, PanelPagesCheck and MoneyPagesCheck
by name, on the box (1706 s): exit 3, the only red main's
DenominationCheck (gate.txt). --fast: compile OK, Stale 0 firm, tree 0.
known-reds.sh 0. Seconds: UiSteadyCheck 255.5, OpeningPoliciesCheck
236.0, FirstHourCheck 204.7, NewGameCheck 35.6.

## REV-GLB1-B round 2 (dc94a7b86): HOLD on round 1's 4 and 17

The reviewer passed the other eighteen and Few words; the orchestrator's
mail of 2026-12-17 23:11 (cur\20261217-231155-135-orchestrator-2195).

- 4. With a Fine-tune thumb held, RB staged the rate shown but step 2's
  lights and "Off every wage" stayed as last built: from None, the
  contribution held at 3% and Enter, the panel showed None and 15% and
  the city took 18%. OpeningPoliciesCheck 11, "the figure shown with a
  thumb held", red on dc94a7b86 (target/rd/r2-red-opc.log): "with the
  contribution's thumb held at 3.00%, no answer to Pensions is lit"
  (None), "...and "Off every wage" has moved with the thumb" (15.00%),
  "Enter with the thumb held: the city's payslip loses 18.00%, the figure
  the panel showed" (15.00% shown, 18.00% charged). Mend: OpeningPolicies
  keeps step 2's question buttons and its figure, and the held thumb's
  onTrack writes them in place (shown(): a light restyled, the figure's
  text set, no node made); the release still rebuilds as before.
- 17. Evidence only: the two mutations run apart, above under Slice RD.
- Green after the mend (59b154fef): FoundingSchoolsCheck,
  FoundingYardCheck, FirstHourCheck, NewGameCheck, OpeningPoliciesCheck
  and UiSteadyCheck by name, suite OK - 6 harnesses (on the laptop, the
  box held SCH1's dry: its seconds are load, not cost); the three new
  labels OK; Stale 0 firm.

### The reviewer's verdict on round 2, verbatim

(Its notes as kept at Temp\REV-GLB1-B-r2-verdict-notes.md.)

**HOLD on 4 and 17.** I checked the six commits after dd8881c5c against
the round 1 list, the recorded runs and the mutation sources. I ran no
build, JVM or harness.

- **4.** `OpeningPolicies.java:344` now stages the held thumb correctly.
  But `set` only writes the map. The lit answer (280–288) and Off every
  wage (315) still wait for release. From None, hold the contribution
  at 3% and press Enter. The panel still shows None and 15% while
  `FoundingScreen.java:680` takes a contribution that brings the deduction
  to 18% (`TaxPolicy.java:1441`). Refresh the figure and selection in place
  as the thumb moves. In `OpeningPoliciesCheck.java:957–971`, compare the
  visible deduction before release with the city started by Enter. The
  current test goes Back before checking the contribution and uses food
  assistance for Enter, so it cannot catch this difference.
- **17.** The assertions are back at `OpeningPoliciesCheck.java:422–445`
  and pass. The copy in `target/rd/m1src` changes two sites in
  `EconomyManager.java` together. Line 2114 adds 1e-6 to EI premiums and
  line 2439 returns zero pensions. `rd/mut1.txt` shows all three expected
  failures in that one run. Record the isolated failures with each change
  alone to support the one-site claim at lines 409–410 above.

The remaining round 1 fixes pass review. I checked the recorded failures
in `checks/ra-red3.txt`, `checks/run-RB-red.txt`, `checks/red-RC-12.txt`,
`rd/red-us.txt` and `rd/red-opc.txt` under the builder's target. The
retained RB run stops at the missing Fine-tune button after P. For the
later thumb and fence failures I relied on the RB ledger and old code.
The final OpeningPoliciesCheck, FirstHourCheck and UiSteadyCheck logs
are green. The only suite failure is the known DenominationCheck.
For 18 and 19 the copies each change one site. Dropping gold fails the
save comparison through month 3 and dropping 5% fails both Start and
Enter. The changed panels follow Few words. EI's limits are in tooltips,
and the field checks pass at both sizes.

Two observations outside the holds. The picture fixture leaves the city
name blank (`FoundingScreen.java:273–282,298–299`), so Start looks
disabled in those pictures. Changing the seed before quick start answers
can leave “Choosing a place…” on screen after the answer is discarded
(`FoundingScreen.java:773,953,1172`). A manual pick still works.

## REV-GLB1-B round 3 (38ab726d1): SHIP

The orchestrator's mail of 2026-12-18 00:48 (cur\20261218-004855-894-
orchestrator-b381), the reviewer's words:
- (4): with the contribution held at 3%, None now clears and both the
  panel and the city read 18%;
- (17): the separate mutations are verified, and the notes match both.

The round-2 verdict's two observations outside the holds are not mended
in this batch (the SHIP is on this tree, and round 3 checked only the
holds): the picture pages' founding fixture leaves the city name blank,
so Start looks disabled in those two pictures; and a seed changed before
the quick start answers can leave "Choosing a place…" on show after the
answer is dropped (a pick by hand still works). Told the orchestrator; no row queued here.
