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
