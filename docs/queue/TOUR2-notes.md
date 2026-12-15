# TOUR2 - the tutorial in eight cards (notes)

Brief: `docs/queue/TOUR2.md` and its QUEUE row; Jerus's picture
`C:\Users\Jerus\cbs\studies\2026-12-13\tutorial-new.png` (outside the
repository, never committed), replaced at that path after his correction of
the borrow card and the rail list. His rule for it: "Basically let the batch
builder go off of yours but obviously do whats correct". Display only: no
rule, figure, saved field or save format changed. Automatic building stays
off by default.

## What was built

The tour's 18 stops (build, auto, debt, policies, 13 rail entries, play)
are eight cards: build, investors, automatic building, borrow, rules,
warnings, the rest of the rail, go. Each card has an icon in a tinted
square, a short title, its words (one or two sentences), a body, dots for
progress and its buttons. The card stands beside its control, with the
control ringed and the rest shaded, as TOUR1's did.

- `FirstHour` keeps every word: the offer, the eight cards
  (`cards(Game)`, records `Card` and `Chip`), and the advice box's words.
  The old `Stop`, `stops()` and the stop words (`AUTO`, `DEBT`, `DONE`,
  `TOUR_PLAY`, `TOUR_SPEED`, `PLAY_MORE`) are gone.
- `ui/Tour` draws the cards. Bodies by card: chips (build, investors,
  rules), the real switch row (automatic building), the rating's letters
  (borrow), the warnings (the city's own or examples), the rail in two
  columns with the rail's own icons, and key caps (go).
- `FirstGoal.tourLine` is the go card's goal line: "First town to beat:
  Hobart, with 60,001 people." It is live, FirstGoal's.
- Ids for the controls the cards point at: the rail whole
  (`FirstHour.RAIL_CONTROL`, `UserInterface.railBox`), the alert row
  (`ALERTS_CONTROL`, `AlertRow`), the goal card (`GOAL_CONTROL`,
  `GoalCard`). `UserInterface.railIcon/railLabel` give the rail card the
  rail's own icons and names.

## Changes from the picture (★ design calls; each is in the ship file)

1. ★ The rules card says "Lending rules", not "Interest rate". The policy
   rate is set on Bank › The dials since UX22. Policy holds the bank rules
   (Policy › Credit). The advice box's POLICIES words dropped "the rate"
   for the same reason.
2. ★ Automatic building's words name police too: AutoBuilder builds all
   six of the city's categories, safety among them. The build card's six
   chips are held equal to BuildAdvice's city categories.
3. ★ The switch on the card is drawn as it stands: off for a new city (the
   picture drew it on). "Turn it on" turns it on through
   `AutoBuilder.setOn` with its decision. The switch itself also turns it,
   either way. A city with it on already reads "It is on: ...", with Next
   alone.
4. ★ Every card has a × in its corner (Skip tour; Esc too). The picture had
   no way out by mouse after the offer.
5. ★ The rating ladder shows AAA, BBB and CCC with the city's own letter
   among them, filled in its tone with "yours" under it
   (`Game.getCreditRating()`).
6. ★ The warnings card shows the city's own first three alerts, as the
   alert row words them, where the row has any. Otherwise it shows the
   picture's three examples after "For example".
7. ★ The go card's title is the city's own year ("It's 1900. Go"). Its
   button is "Start the city" at the founding month and "Run the city"
   later. Both start the clock at the speed it had.
8. The speed keys read "← →": the arrow keys step the speed. The picture
   drew ‹ ›.
9. ★ The investors card points at nothing and stands in the middle. The
   market's row of categories exists only in Build's wide overview, so a
   ring on it would be missing at most sizes.
10. ★ The go card points at the goal card ("Your score sits under Needs, on
    the right"). Where the goal card is off show, it points at the clock's
    play.
11. The rail card rings the whole rail. The borrow card points at the
    rail's Finances and opens Finances ("You borrow in Finances"), not at
    the console's Borrow.
12. ★ Enter is the card's main button (on the automatic building card it
    turns the switch on and moves on). Right is Next, which on that card
    moves on and leaves the switch off. A press inside the ring does the
    main button's action.
13. The warnings words are two sentences ("Red can't wait; yellow can, a
    little. Press one to see what fixes it."). The picture had three, and
    the brief says one or two.
14. The advice box's BUILD words now recommend automatic building: "Open
    Build: order what the town needs, or turn on automatic building
    (recommended)."
15. The switch's line reads "On Build, any time", not "Build › Overview,
    any time": Build shows no Overview. Its page heads the switch's section
    AUTOMATIC BUILDING.
16. ★ The warnings card's ring goes round the alert row's chips, not round
    the strip the row is laid across (`Tour.ringed`: a Region that takes
    the pointer on its children alone is ringed by its children).

## The evidence for "Most towns grow faster with it on"

`C:\Users\Jerus\cbs\studies\2026-12-13\auto-on-off.tsv`, 16 seeds, on
against off: more people at one year in 16 of 16, at thirty years in 11 of
16; more GDP at thirty years in 15 of 16; median debt 0 with it on.

## The checks

- `./batch-check.sh --fast`: compile OK, maps regenerated, Stale 0 firm.
  The one new soft finding was this batch's comment (a record component
  Stale cannot see) and is reworded.
- Named harnesses ran on the laptop, because the gate box held KAN1's dry
  run. NewGameCheck, NeedsBarCheck, LaunchNoteCheck and FirstGoalCheck
  passed. FirstHourCheck's first run had two reds, both the harness's own:
  - The check expected the page under the last card back after "Start the
    city". The tour rightly puts back the screen from before it began, the
    map.
  - A fixture founded its city outside the window, and the window does not
    open such a city: no Tutorial in the menu, no alert row.
  Both fixed; then green.
- FirstHourCheck restated (sections 4 to 6 and the header's items):
  - The cards' order and ids.
  - The build chips equal BuildAdvice's city categories.
  - The ladder is every letter `Game.ratingOf` gives, with the city's own
    marked.
  - The rail card is the rail's own keys and names less Build and Policy,
    in order, Finances among them.
  - The warnings card shows the city's first three, or the examples.
  - The go card's goal line is `FirstGoal.tourLine`, live.
  - The window walk at both sizes covers each card's page, control, ring,
    title, words, chips, dots and buttons, the investors card centred, and
    nothing changing beneath.
  - The warnings card on a city played in the window until its row has
    alerts: on the row, the ring round its chips.
  - The resize and the press in the ring.
  - A missing control and the go card's fallback.
  - The switch: Turn it on, Enter, I'll build it myself, Right, the switch
    both ways, already on, decisions and books.
  - The clock: skip leaves it as it was; the last button starts it, as
    Start the city at the founding and Run the city later.
  - Kept from TOUR1: every assertion on what the tour points at and what
    the advice box says, now asserted on the cards.
- NeedsBarCheck 10 asserts the last card's words (the goal, then where
  its card stands). FirstGoalCheck asserts the new `tourLine`.
- `./batch-check.sh --pick` ran on the laptop, because KAN1's gate took
  the box. It picked 15 harnesses: AlertsCheck, BondPremiumCheck,
  BuildMenuCheck, ClockCheck, FirstGoalCheck, FirstHourCheck, LandCheck,
  LaunchNoteCheck, MapCheck, MapHooksCheck, MoneyWordsCheck, NeedsBarCheck,
  NewGameCheck, TimingCheck and ZoningViewCheck. 17 ran, and all passed in
  3,011 s. MapCheck's 12 timing assertions were soft, as always on the
  laptop. Stale then found two orphaned javadocs left by this batch's own
  edits. Both are fixed, and `--fast` again shows 0 firm.
- After merging KAN1 and AP4 from main: `--fast` green (Stale 0 firm) and
  FirstHourCheck all OK again on the merged tree.
- The scope is `simulation`, so the gate runs the whole suite. FirstHour
  and FirstGoal sit in the model package, though nothing in the month
  reads them.

## The suite's budget

FirstHourCheck was run directly on the laptop, back to back, both trees on
the same main (2722db74b): main 291 s, this batch 274 s (17 s less), and
247 s after the last change. Section 5 used to walk 18 stops at
two sizes: 36 stands and 36 nothing-beneath presses. It now walks 8 cards:
16 and 16. That saving pays for the switch's five windows, the played
city's walk and the later city's last button. No harness was added.

After the start screen (delta 2), on main f53e0174f: the laptop gave
302 s on main and 314 s here (twice), within its load noise, so both trees
ran on the gate box, one after the other: main 196.0 s, this batch 187.3 s.
theMenu's three folders share one cold window; the in-city menu check at
1920 x 1080 went to pay for them (1536 x 864 and 1280 x 720 are the harder
fits, and section 1 checks the start screen's order at both sizes).

## Pictures

Outside the repository, both on main 89589fa9c (after KAN1 and AP4 were
merged in). Each was taken by FirstHourCheck with `-Dcbs.tour.pictures`,
the before from a spare worktree at origin/main; both runs were all OK.

- Before: `C:/Users/Jerus/cbs/scratch/tour2-pictures/before`: the offer and
  stop-01 to stop-18, at 1536 x 864 and 1920 x 1080.
- After: `C:/Users/Jerus/cbs/scratch/tour2-pictures/after`: the offer, card-1
  to card-8 at both sizes, and card-6-warnings-played (the city's own
  warning on the alert row). Retaken after the REV-TOUR2 mends, on the
  same main: the warnings card's example is "24% hungry" in red now, its
  third chip on a second row; the rest as before.
- The start screen (delta 2's addition), both on main f53e0174f (after AP14):
  start-screen-new and start-screen-saves at 1536 x 864, city-menu at
  1280 x 720, in both folders. The before by a probe on main's bench
  (main's FirstHourCheck has no such section): on an empty folder main
  draws a dead blue Continue, "nothing to continue yet", and no Tutorial;
  the after opens on "Start with the tutorial", New city under it. With an
  autosave, Tutorial sits under New city; in a city at 1280 x 720 the
  column with Tutorial, Record and Replay fits above the version.

## Left as it was

- `FirstHour.DEBT_CONTROL` stays: `ui/BottomConsole` gives it to the
  console's Borrow (KAN1's file). No card points at it now. Its comment
  there still says the tour points at it; KAN1's to change or a later
  batch's.
- The trace: display only, so the month and the ensemble's trace are
  unchanged; no ensemble run.

## For the manual

The tutorial is eight cards now: the offer ("Your town is waiting, Mayor.
Want the one-minute tour?"), then build, investors, automatic building,
borrow, rules, warnings, the rest of the rail, and go. Automatic building's
card has the real switch and recommends it. The last card's "Start the
city" (or "Run the city" later) starts the clock. The × or Esc ends it at
any card. The menu's Tutorial opens it again.

## Review 1 (REV-TOUR2 on 71831445e): FIX, 5 P1 + 7 P2

Each mend gets a fixture red on 71831445e (status after each: [ ] open, [x] mended). The reds: FirstHourCheck and
DemoCapCheck as now, run on a spare tree at 71831445e with only the harness files copied in, beside the branch, both on
the laptop (1-9); for 10-12, the faults the review names put into that tree's code (no shade hole, no goal id, the
warnings' figures dropped and every tone amber, the rating and the year fixed at AAA and 1900), 44 reds, every one named.
The branch: FirstHourCheck all OK, DemoCapCheck all ok.

1. [x] P1 The rail remembers Build > Education: replayed, cards 1 and 3 find no Overview control to ring. Mended:
   `UserInterface.openHome(key)` opens Build on its Overview for the tour, and its end puts back the category the player
   left (sectionsAgain). Red: "started over Build > Education: the build card opens Build on its Overview" and "...automatic
   building's card stands on its own control there" (category Education, ring null).
2. [x] P1 Automatic building wholly below the viewport: card 3 loses ring and hole. Mended: `find` takes a laid control
   (in the scene, shown, with a size), not a visible slice, so place() scrolls it in. Fixture: a city 36 months unbuilt,
   its advice list long, at 1536 x 460 (Build's panel view does not go under 400 px; a founded city leaves 20 px of the
   card in it): the control lies wholly below the view on card 2. Red: four "below the fold" lines (ring null, holed false).
3. [x] P1 A right-click on the ring or the switch turns automatic building on. Mended: the ring's press and the switch take
   the primary button only, as Build does. Red: "a right-click in the ring and on the card's switch is no press" (on true,
   decisions 1).
4. [x] P1 Enter held on Show me runs through the cards. Mended: a key acts once until it is let go (a held set, cleared at
   its release). Red: "Enter takes the offer, held down (3 presses...) as one press" (card 2) and "Enter at the automatic
   building card ... held down, one press" (card 5).
5. [x] P1 The example taught red for 6% hungry, amber in the game. Mended: the example is 24% hungry, red past
   CityNeeds.HUNGER_RED; the check reads each example's tone from CityNeeds.level/joblessLevel. Red: "the warnings card's
   examples are each in the tone the game gives its figure" (6% hungry drawn red, the game's level 1).
6. [x] P2 A window under 640 px clips the offer. The window has no least size (only maximised at the launch; no
   setMinWidth anywhere), so it is mended: under the offer's row the buttons go to a row of their own, and a card with no
   ring takes the window's room. Red: "600 x 760, narrower than the offer's row: the offer stands inside the window"
   (card at x -20, 640 wide).
7. [x] P2 Play cached while the map's key covers the goal. Mended: current() looks for the card's own control first on
   every pulse, the fallback only while it has none. Fixture: the key put out before the tour (at 1536 x 864 it covers the
   card's place, GoalCard.covered()), then the window made 1920 x 1080, where it no longer does. Red: "...and with the
   goal card back, the ring goes back to it from the clock's play" (same false).
8. [x] P2 Replayed from Finances > Borrow or Policy > Taxes, left after card 5, the page returns to its hub. Mended: the
   tour snapshots every page's selections at its start and puts them back at its end (UserInterface.sectionsAgain). Red:
   "...and left there, finances is back on Borrow" and "...policy is back on Taxes" (showFinanceMenu, showPolicyMenu).
9. [x] P2 At the demo cap, Run the city opens the closing screen and again.run() replaces it. Mended: the tour's end puts
   the screen back before it starts the clock, and redraws only while the clock runs, so the closing screen stands.
   DemoCapCheck 6: the tutorial walked to its end at the cap, the closing screen comes back, the clock stopped, no month;
   Read the city goes back to the screen the tour began on. Red: showGround in place of the closing screen.
10. [x] P2 The walk accepted Play with the goal id missing, and the ring's bounds alone. Mended in the check: at both
   sizes the last card must point at the goal card itself, and every ring must stand over the shade's hole (the shade does
   not hold the ring's centre and does hold the window's far corner). Red: "the last card points at the goal card itself"
   at both sizes (tour-clock-play), and every "over the shade's hole" line with the hole taken out.
11. [x] P2 The expected warnings used Tour.warningWords. Mended in the check: expected from each alert's reading (its
   figure and AlertRow.shortName), and the chips' drawn colours against Palette.BAD and WARN. Red: "[homes] against
   [6 homes]" and "[amber, amber, amber]" where [red, amber, amber] was wanted.
12. [x] P2 Only AAA and 1900 tested the wiring. Mended in the check: a city 14 months on, borrowing four times more each
   time until it is off AAA (AA), opened in the window: its borrow card marks AA over "yours", its last card says 1901 and
   Run the city runs it. Red: "[AAA, yours, ...]" and "It's 1900. Go".

## Delta 2 addition: the tutorial on the start screen (Jerus 12-13 16:2x, orchestrator 18:11)

His words: "can you make it so in the start screen is where the tutorial option appears, not in an
obscure corner on the menu, also have it so the game, if it sees there are no saves, the tutorial
button is really visible". Pictures: `C:\Users\Jerus\cbs\studies\2026-12-13\start-screen-new.png`
and `start-screen-saves.png` (desk-chat's, over LN1's); start from them, do what is correct, list
the changes. Status: [ ] open, [x] done.

1. [x] Tutorial is a row of the menu's left column, on the start screen and in a city alike; the top right
   holds Send feedback alone (UserInterface.showMainMenu). In a city it sits under New city, the word alone
   (Jerus 12-13: the game is too wordy; where a label will do, no long text), and starts the tour there as before.
2. [x] No save file in any slot, the autosave included, readable or not (UserInterface.anySaveFile): the first
   button is "Start with the tutorial" / "New here? Your first city, in 8 short steps." (the 8 from
   FirstHour.cardIds), filled, focused, 96 px tall as the picture draws it, with 22 px words (MENU_FACE_BIG);
   no Continue; New city second, "Found your own and choose its opening policies." (delta 3: the picture's
   "Skip the tutorial and found your own." promised what the offer after its founding takes back).
3. [x] An autosave to continue: Continue (filled, focused), New city, Tutorial ("a new town, with a guide"),
   Load a city, the rest. Saves but nothing to continue (no readable autosave; a save too old to load, say):
   no dead Continue; New city takes the filled place and the focus, Tutorial under it.
4. [x] Pressed with no city open: the founding page as New city opens it (the quick start); the city founded
   there opens with the tour on card 1, no offer, the opening policies at their defaults and no popup
   (UserInterface.foundCity, the tourAfterFounding flag, cleared whenever the menu is drawn again and put back
   by any city opening, anotherCity(), which foundCity reads it before: the pick's NewGameCheck was red on the
   new field until then). In a city: as before. New city keeps the popup and the offer.
5. [x] The launch note: "The start screen has a short tutorial, and Tutorial in the menu opens it again in any
   city." (LaunchNote, LaunchNoteCheck 2's line 5.)

Changes from the two pictures (each a call; list for Jerus):
- "Replay a recording" stays above Quit on the start screen where TR1 put it; the pictures leave it out.
- The pictures' focus ring round the first button is not drawn: the menu's buttons draw no focus ring
  anywhere, and the first button has the keyboard's focus as Continue had.
- In a city the Tutorial row is under New city, the word alone: the pictures draw only the start screen.
- Saves with nothing to continue: no picture; New city filled at the top, as the trap asks.
- New city's words: "Found your own and choose its opening policies.", not the picture's "Skip the tutorial
  and found your own.": a city founded through New city is still offered the tour, as asked (REV-TOUR2 delta 2, 3).
- Continue's line keeps the save's clock time ("Danzik · month 1 · saved 19:08", savedWhen), not the picture's
  relative age: it is the time Load a city's slots give the same saves, and the line is LN1's, not this batch's.
- The new player's button is 96 px tall, as pictured (it was 88 at delta 2; the column fits either way).
Fit: the city's column is a row longer. At 1280 x 720, with Record and Replay showing, it fits by
the gaps and faces closing as on any short window (FirstHourCheck: MENU_LEAST, Quit and the version
clear). Below that (LaunchNoteCheck's 1366 x 625) gaps and faces at their least still left Quit past
the window: a third stage drops the words under the buttons, the word alone (UserInterface.bareMenu),
and Quit fits. LaunchNoteCheck 9's "at 1536 x 864 the buttons keep their usual gaps" is restated: with
the extra row the gaps close as far as the column needs there, between MENU_GAP_LEAST and the mockups'
MENU_GAP, Quit clear (LaunchNoteBench.menuGapLeast).
Checks (FirstHourCheck theMenu, one cold window): an empty scratch folder (the new player), the same
folder with an autosave in it, then with only an unreadable file in slot 3 (a save too old to load).

## Review 2 (REV-TOUR2 delta 2 on ad5e0dee6): FIX, 1 P1 + 3 P2

Each fixture in FirstHourCheck, red on ad5e0dee6 (the mends held back, one run: 4 FAILED).
1. [x] P1: Enter held down to found through "Start with the tutorial" skipped card 1: only the opening
   policies' popup was told the key was down. The founding's Enter now marks it held on the tour too
   (Tour.heldEnter, from UserInterface's founding key), so it acts on no card until let go. Section 1
   founds the tutorial's city by Enter held (HELD_PRESSES), not a press of Found: red "card 1"; then a
   fresh Enter, after the release, is the card's button (red "card 2" before).
2. [x] P2: the card's switch took a double-click's second click, turning it back and logging a second
   decision. It takes one press a click now, as Pieces' kept button does (getClickCount() > 1 is no
   press). theSwitch double-clicks it (counts 1 and 2; FirstHourBench.tourSwitch(button, clicks)): red
   "on false, decisions 4 (were 0)".
3. [x] P2: New city said "Skip the tutorial", then its founding offered the tour. The offer stays, as asked;
   the words are "Found your own and choose its opening policies." theMenu: red on the old words.
4. [x] P2: the departures list gains Continue's save time and the button's height; the button is now the
   picture's 96 px (it fits; nothing argued for 88).

## Review 3 (REV-TOUR2 delta 3 on df984bf4d): FIX, 4 P1 + 1 P2, one fence

The five were one class, a press begun on one screen acting on the next, and the third round of it.
So it is closed once, at its source: `ui/InputFence.java`, a filter on the stage itself, which hears
every key and pointer press before the scene and any control does (UserInterface, "THE INPUT FENCE").
- It rises when the window changes: `clearMenu()` on a new screen (the start screen, the founding page,
  the opening policies, the menu are all screens through it), the tour's cards, its offer, its switch's
  redraw and its end, and the quit dialog opening and closing.
- While up it holds back a key's repeats, a key pressed while another is down, a press while a mouse
  button is down, a click whose press came before, and a second click (a count above one), with the
  release-made click and the drags that follow each.
- It falls at a fresh press with every key up and no button down, and that press acts.
- Releases always pass (the pan keys and the clock's held press track them); a button armed before the
  change, by a click or by Enter or Space on the focused button, is disarmed instead. Modifiers do not
  count. A window that loses the focus forgets what was down. It keeps no node of the screen before.
- The single guards are gone: Tour's held set and heldEnter, OpeningPolicies' enterHeld, heldEnter and
  released, the switch's click count. Pieces' kept button (TXS1's) and BottomConsole's tiles, which
  take one click of a double-click on the same screen, are not this class and stay.

The five, each a pair of section 8's table:
1. [x] P1 double-click "Start with the tutorial" at 1536 x 864, the second click on Insane: START/DOUBLE.
2. [x] P1 double-click Tutorial over Build's panel, the second press on card 1's ring: MENU/DOUBLE.
3. [x] P1 Enter held off the last card, replayed from Build with an order pending, built it: LAST/ENTER;
   Right held off it raised the speed: LAST/RIGHT.
4. [x] P1 Enter or Esc held on New city's opening policies answered the offer: POLICIES/ENTER, POLICIES/ESC.
5. [x] P2 double-click on the last ring's Play fallback started and paused the clock: LAST/DOUBLE.
Also: theMenu asserts the new player's button at least MENU_FACE_BIG (96 px) high, not only taller than New city.

FirstHourCheck section 8 is the table: 11 changes of screen on the tutorial's path by a held Enter, a held
Esc, a held Right and a double-click, 44 pairs. 28 are played on three windows walking the
path; the other 16 are named "no pair" with why (Enter on the start screen presses its button at
its release; Esc on the founding page is its way back; Right does nothing on the founding page, the
opening policies or the offer; the key is another change's own). A pair is the change made by the
input's first half (the key's own press, or the key pressed where it does nothing and held through a
click on the change's button, or the first click), then the key's repeats and release, or a second
click at the same point with a count of two, on what came; nothing a stray press could change
(FirstHourBench.mark(): the screen, the tour, the clock and speed, automatic building, decisions, the
preset, Build's orders, what is built) may change. Where the change is the key's own, its after-state is
asserted too (Enter takes the offer to card 1 on Build, Esc skips a card or the offer onto the map, Enter
at automatic building's card turns it on, Right leaves it off with no decision), so the old held-key
fixtures folded into it: section 4's keysOfTheOffer (two windows), and section 5's Enter and Right
windows at the switch and its double-click.

Red before the fence: `-Dcbs.fence.down=all` plays each pair again, its walk run to it, with the fence let
down before its second half (FirstHourBench.letFenceDown). 21 went red, each with its own
fault (three laptop runs on df984bf4d plus these edits: `all`, then the seven whose expectation the
first version read too late). The other 7 are INERT at 1536 x 864: a double-click whose second click
lands on the tour's or the offer's shade, the map, or a row of the opening policies, none of which takes
a click. They are played all the same, and every pair, inert or not, must be held back by the fence
itself (InputFence.heldBack() rises), so no control's own guard could pass it.
NewGameCheck 19 names the fence's five fields as the window's: a key or the button held down is the
player's hand on the window, and a new city raises the fence all the same.

Cost, on the gate box against main 534be608f (FirstHourCheck 192 s): with the table, 204 s.
Section by section (a timing run, not kept): section 8 is 30 s, its three windows 6, 10 and 14 s.
The switch's four windows became one, the tour replayed from the menu for each way of meeting the
card (201 s). FirstHourBench's ARRIVE_MS, the wait after a press before settle()'s three pulses,
went from 150 to 50 ms: 159 s on the box and 247 s on the laptop, both green.

Departures:
- The fence also rises on the quit dialog, which the brief did not list; it is a popup.
- A deliberate second click inside the double-click time, on the screen the first opened, is held back:
  that is a double-click by the system's count. The next click acts.

## Review 4 (REV-TOUR2 delta 4 on c29cbfabe): FIX, 4 P1 + 1 P2, the fence reads

The fourth round was the same class again, closed at the two roots the review named: the fence was
told of changes (and some sites never told it), and it kept its own account of what was down (and a
release it never heard left a button down for good). Now it asks and reads (`ui/InputFence.java`):
- One reading of what a key or a click means, `UserInterface.inputMeaning()`: the quit dialog, the
  tour (its card, words and control), the screen, the city open, the map's cards (land tools, nation
  and buy boxes, a held card), the chart's full screen, the frame (form, wide sheet, borrow ticket,
  console card, a mark's card) and the founding search's picks, in the order the window's key filter
  routes a key. The fence takes it at every key and pointer event but a move, and rises where it
  differs. The `raise()` calls are gone from clearMenu, the quit dialog and the tour; grep finds no
  raise site left, so none can be forgotten. The founding search counts its picks
  (`FoundingScreen.picked()`), as rollover typing makes "Enter is Found's now" change between a
  key's press and its repeat.
- A button is down only while the last mouse event says so (isPrimaryButtonDown() and the rest, read
  on every press, release, click, drag and move; a move with none clears them, as line 7068 does for
  the clock). The node a press lands on also hears its own release, once: JavaFX fixes the press's
  target after the press is dispatched, so a layer gone in its own press is sent its release apart
  from the window (Scene.MouseHandler). A key is down from its press to its own release or focus loss.
- Lower only at a fresh press with no key and no button down; a press of another button while one is
  down, a click count above one, a key pressed while something is down, are held back.

Departure from "filters on the Scene": the fence stays on the stage. The window's filters run before
the scene's, and a consume there stops every later dispatcher; a scene filter that consumes leaves the
scene's other filters running (CompositeEventHandler calls every handler on one node). The removed
layer's release is caught by the press target's one-shot filter instead.

The bench (FirstHourBench) now sends a gesture as JavaFX does: the press to the picked node, the release
to the same node (detached if the press took it out), the click to the deepest node the press's chain
and the release's pick share, at the Scene where the press node is gone. New: pressOnly, releaseAt,
moveTo, searchFor, the frame's popups and wide sheet.

The five, FirstHourCheck section 9 (one window) and section 8's LAST/DOUBLE:
1. [x] P1 the last ring's layer gone in its press, its click at the Scene, a double-click on Play
   paused the clock: LAST/DOUBLE, red before through the retargeted bench.
2. [x] P1 a missed release left a button down: after the last ring, rail keys 1 and 2 each open their
   page; a press never released, rail key 3, a move, then key 4 opens its page.
3. [x] P1 Enter held on the founding search's hit: the pick, then its repeats found nothing; a fresh
   Enter founds.
4. [x] P1 Esc held on the borrow ticket, the console's card (debt) and the wide Build sheet: each closes
   or folds, its repeats held back, the ground or Build's panel stands. A mark's card has no fixture
   (it needs a city with a mark); it is in the reading (`alerts.opened()`).
5. [x] P2 a secondary press with the primary down from before the card changed: held back, fence up.

Red before: section 9 and the new bench run on c29cbfabe's InputFence, UserInterface and Tour (its
raise sites), only read-only accessors added, compiled apart from the tree (/tmp, not target/classes):
9 red, LAST/DOUBLE and every fixture of 2-5, each for its own fault (Esc on the ticket and the card
opened the menu, the wide sheet's backed out to the ground). On this tree all green.
NewGameCheck 19 names the fence's fields as the window's: gesture, heard, heldBack, pressOpen,
staleGesture, up.
Checks on 22af66062 (merged with 0.9.335): the pick on the box, 26 harnesses green; section 8's
`-Dcbs.fence.down=all` still 21 red and 7 inert through `downAsIfFresh`; FirstHourCheck 152 s on the
quiet box (159 s at delta 3, 192 s on main).

## Review 5 (REV-TOUR2 delta 5 on ce3ffed01): FIX, 4 P1 + 4 P2, two rules at the stage

Five rounds each found a site missing from the list `inputMeaning()` read. As the review asked, the
fence no longer counts on that list (`ui/InputFence.java`). It keeps two rules that name no screen:
- Keys: Enter, Esc and Space (Space not in a text input) act on their first press only. A press of a
  key already down, with no release between, is its repeat, and is held back whatever the first press
  opened or closed. The typed character goes with it. The other keys keep their repeats (the arrows'
  rungs, typing) unless the reading changed since the first press, and from then on to the release.
- Clicks: a press with no other button down, and a scene click count of 1, begins a gesture. It
  records the target's chain (nodes, scene, window) and how the chain's nodes are drawn (each one's own
  style and words). A press with another button down, or with a count above 1, belongs to the gesture.
  It acts only if its target is in that chain, the chain is still in its scene and shown, drawn the
  same, and the reading unchanged. Otherwise it is held back, with its release, its click and its drags.
  A click the scene sends to a node outside the press's chain is held back too. A node shown after the
  press (the "+ 13 more" list, the map under a fold, a popup) never takes that gesture's click, and the
  letter's head, drawn open, does not take its second click either.

Where: the fence is the stage's event dispatcher, wrapped round JavaFX's own
(`stage.setEventDispatcher`). Every window the stage comes to own is wrapped as it opens. Window's
dispatcher hands a key to its popups first (the EventRedirector, ahead of the window's filters), so a
popup ate the first Esc before a window filter could hear it (finding 5). The wrapper hears it before
the redirector. The fence keeps no filter on any node: the release filter that stacked on the shade
(finding 7) is gone, and with it the account of what is down.

What remains of `inputMeaning()`: the dialog, the tour, the screen and whether a city is open. Only
two things read it: a held arrow, and a second click on a button that stays where it was, drawn the
same, while the window changes round it. The tutorial's Next is one node from card to card (CARD/
DOUBLE), a rail button stays put when its page opens, and Right steps the cards, then the clock's
speed off the menus (TAKE/RIGHT, DECLINE/RIGHT, LAST/RIGHT). Gone are the map's cards, the chart's
full screen, the frame's sheet and popups and the founding search's picks, with the readers that fed
them (`Frame.inputMeaning`, `MapCards.inputMeaning`, `MapView.cardsMeaning`). Each was an Enter or Esc
case the key rule now holds. `FoundingScreen.picked()` stays as section 9's reading.

Departure: no double-click by time. The scene's click count runs out on a pulse, so a second press
queued behind more than 500 ms of work on the screen thread is counted 1 and is a fresh press here.
A rule by time and place was drafted and dropped: ChartBench, FollowBench and Reenactor send
unsynthesized presses, which it would have joined into gestures. A slow first click remains a gap.

The bench (finding 8) now routes as Scene.MouseHandler does:
- It picks before a release.
- It keeps the first press's node while any button is down, for a second button's press and every
  release; a node taken out after the press hands them to what it hung from. A move with no button
  down lets go.
- It picks through bare panes as Node.pickNode does: a parent's children wherever its bounds hold the
  point, the parent itself only where it takes the point. The old pick needed every pane to contain the
  point, and fell through to the map under the console's knob.
- It types the search a key at a time: KEY_PRESSED, KEY_TYPED, KEY_RELEASED.

The eight, FirstHourCheck section 10 (on section 9's window, one fixture each):
1. [x] P1 "+ more" double-clicked on the opening policies: the first click opens the sectors, a
   sector's chip under the pointer; the second is held, nothing staged.
2. [x] P1 Esc held on Build > Education: it steps up to the overview once, Build stands in the panel.
3. [x] P1 Enter down while the land office prices a pick (in the pick's own pass); the price lands;
   the repeats buy and borrow nothing.
4. [x] P1 Enter down while Random spot measures (in one pass); the spot qualifies; the repeats found
   nothing.
5. [x] P2 a popover over Build (Pieces.openPopover), Esc held: it closes, Build stands.
6. [x] P2 double-clicks on the console's knob, the map key's head and a letter's head: each turns once.
   The second click is held, on the map under the fold or on the head drawn open.
7. [x] P2 presses on the tour's shade: no release filter on it, read from JavaFX's own
   EventHandlerManager.
8. [x] P2 the bench: Found the city clicked, its page gone with its release, the click goes with the
   button out of the window, not to the scene. A second button's press reaches the first press's chip,
   not the chip under it. The search typed is three KEY_TYPED and holds "Lon".

Red before, compiled apart in /tmp (not target/classes) and run on sections 9 and 10:
- ce3ffed01's InputFence, UserInterface, Frame, MapCards and MapView with this bench: 9 red, every
  fixture of 1-7 (all three folds of 6), each for its own fault. The Build category's Esc went to the
  ground, the popover's to the menu, the land bought 155,000 ft², Random spot founded, Automotive was
  staged, and 3 filters stacked on the shade.
- This fence with ce3ffed01's gesture, pressOnly and searchFor: 3 red, finding 8's three. This tree
  has 0 red.
`MapWaitBench.enterOffer` now lets Enter go: it pressed Enter twice with no release, and the second
press would be a held repeat. NewGameCheck 19 names the fence's window fields: heldBack, typedHeld.

The mutation, `-Dcbs.fence.down=all` (the fence's `forget()` before each pair's second input): section 8
red in 21 pairs, 7 inert (the seven DOUBLE pairs whose second click lands on the button the first left),
as at review 4.

A click still due lapses when the turn of its release is over. The scene sends a click in the same turn
as its release; FrameBench.click calls the click's handler by hand, so the click the fence waited for
never came, and the next bench's lone click (MoneyBench.press) was held as off the press's nodes:
AlertsCheck 17 red twice in the box pick on d5a63f90d, green after.
The lapse is a Platform.runLater on the FX thread, the pick's threading flag: it runs after the turn
that sent the release, and lapses the due clicks only if no release came since. NewGameCheck 19 needs no new name:
the fence's count of releases with its window fields.

Checks: the box pick on d5a63f90d plus the lapse, 24 harnesses: green but NewGameCheck 19 (the new
field, named since); NewGameCheck, AlertsCheck and FirstHourCheck by name after: all green, FirstHourCheck
166 s beside CUR1's two checks. Sections 9 and 10 alone on the laptop: 19 s and 10 s, 0 red.

## Review 6 (REV-TOUR2 delta 6 on 465426081): FIX, 2 P1 + 2 P2

1. [x] P1 the last ring's release left the window's press held, the clock's redraw with it. The window's dispatcher
   never hears that release, so the mail's way could not mend it. Scene.MouseHandler fires a release at the gesture's node.
   A node taken out in its own press is not retargeted: handleNodeRemoval retargets only once the press is delivered
   (pdrInProgress). So the release's chain runs from the detached node to its own root, with no scene and no window.
   UserInterface.holdPresses now gives the press's node a release filter of its own. The filter acts only when that node is
   out of the scene; the scene's filter takes every other release. It is taken off at the last release, a move or the focus
   lost. Fixture: section 9's last ring, the press not held after the click, before any move.
2. [x] P1 Random spot and the Enter press go in one FX turn (enterWhileMeasuring), so the measure cannot land between.
3. [x] P2 the bench retargets as handleNodeRemoval does: a press's node taken out after its press hands the gesture to
   what it hung from, the click's pressed half too. Found's page goes in its release, so the click goes to the scene. The
   fixture asks for one MOUSE_CLICKED, the scene's.
4. [x] P2 the land fixture waits for a quote Enter acts on, by MapView's own Enter path: priced, the offer read, a card
   made of it (FirstHourBench.quoteReady). It checks the city's debt as well as its land.

Red by one-site mutations (each file copied, javac apart in /tmp, sections 9 and 10 by a driver):
- holdPresses without the node's filter: 1 red, finding 1's ("press held true").
- the bench's click from the press's node as it was pressed: 1 red, finding 3's (only the press heard).
- the fence with Enter no activation key: 4 red, the land's among them (155,000 ft² bought; debt 0 before and after,
  as this offer is bought with cash).
Finding 2 is a race that one turn shuts; no mutation shows it on this machine. NewGameCheck 19 needs no new name:
it does not count UserInterface.pressedNode among what a new city must put back.

Checks: the box pick, 24 harnesses: green but NewGameCheck 19, which named pressedNode and should not have (named since
dropped). NewGameCheck and FirstHourCheck by name after, on the laptop (TXS1-B's gate took the box): green. Sections 9
and 10 alone: 0 red.

## Review 7 (REV-TOUR2 delta 7 on d31726f55): FIX, 1 P1 + 2 P2

1. [x] P1 the last ring clicked on a corner of its box: the press lands on the shade's rounded edge, the tour ends and its
   layer goes, and the layer's own filter consumes the release before it reaches the shade's. The mail asked for the shade
   to be mouse-transparent over the ring's box, so the layer takes those presses. I did not do that, and mended it in
   UserInterface instead, for two reasons. First, the layer holds the card, so a double-click's second press landing on
   the layer would be inside the gesture of a first click on the card, and the fence's rule for a click on a new node would
   stop holding it. Second, any other layer that consumes would strand the press the same way. So the press now gives its
   node and every node that node hangs from a release filter (holdPresses, watchPressed). The release's way runs down from
   the top of what was taken out, and every filter on one node hears an event even after one of them consumes it
   (CompositeEventHandler). The filters come off at the last release, a move or the focus lost. Fixtures, section 9: every
   one of nine points of the last ring's box (its middle, its stroke 1 px in, its corners 2 px in) lands in the tour's
   layer, on the layer or at the corners on the shade; and the tour replayed to its last card and clicked at a corner,
   with no press held before the pointer moves.
2. [x] P2 a release takes its button off at once; only the empty-set check waits for the runLater, so a fresh press before
   it keeps its own hold. Fixture, section 10: a press, its release and a second press in one FX turn, the second still
   counted down a turn later.
3. [x] P2 the bench trims the gesture's chain for good, as handleNodeRemoval does: each node of the chain the press found
   has its scene watched, and once the press is out a removal hands the gesture to the first of the chain still in the
   scene. Putting the node back does not give the gesture back. Fixture, section 10: a scratch spot over the window,
   pressed, taken out of its layer and put back, released: the release goes to the layer.

Red by one-site mutations (each file copied, javac apart in /tmp, sections 9 and 10 by a driver):
- the release filter on the press's node alone, as at delta 6: 1 red, the corner's ("tour-layer (Path), press held true").
- the button taken off in the runLater, as at delta 6: 1 red, the second press in one turn.
- the bench's trim switched off: 2 red, the put-back's (the release went back to the spot) and Found's (no click to the
  scene, as the delta 6 retarget now rides on the same trim).

Checks, merged with main at 0.9.336 (TXS1-B; only the generated indexes conflicted, main's taken and the maps
regenerated): the box pick, 27 harnesses, green; FirstHourCheck 186 s beside CUR1's and MKT1's four checks. Sections 9
and 10 alone on the laptop: 30 s and 10 s, 0 red (section 9 was 19 s; the corner's replay of the tour is the rest).

## Review 8 (REV-TOUR2 delta 8 on 4afc06e02): FIX, 1 P1 + 1 P2

The review confirmed the JavaFX claim of review 7 (every filter on a node runs after one consumes; MOUSE_RELEASED is
sent before MouseEvent.ANY), and that the detached release, the quick re-press and the bench's retarget hold.

1. [x] P1 only the ring's opening is the card's button. A press 1 px inside the box was on the 2.5 px line, and
   ringBox.contains took it: it ended the tour and started the clock, and on card 3 it could turn automatic building on.
   Tour.inOpening is the opening inside the line: the box inset by half of RING_WIDTH, its corners rounded as the line's
   inner edge is (RING_RADIUS less half of RING_WIDTH). A press on the line or in the box's corners lands in the tour's
   layer and does nothing. Section 9: the eight points of ringPoints off the middle (the sides 1 px in, the corners 2 px
   in) each clicked on the last card, which stays on show with the clock still and no press held; the middle still ends
   the tour. Review 7's replay (the tour run again to its last card, clicked at a corner, which had to end the tour) is
   gone: that press now does nothing. What it held, a consuming layer that goes in its own press, is a scratch fixture in
   section 10: a layer over the window whose filter consumes every pointer event and takes the layer out on the press,
   released with no button left counted down.
2. [x] P2 UserInterface.holdPresses lets go on WINDOW_HIDDEN too, so a window closed (Stage.close hides it) with a
   button down and the focus already gone keeps no chain of release filters. Section 10: a scratch spot pressed and left
   down, WINDOW_HIDDEN fired at the stage: one release filter on the spot before, none after, no press held.

Red by one-site mutations (each file copied, javac apart in /tmp, sections 9 and 10 by a driver):
- the opening read as the whole box again (ringBox.contains): 1 red, the eight points (all eight moved the tour).
- no WINDOW_HIDDEN handler: 1 red, the hidden window's ("1 filters while down, held 1, 1 filters after").
- the release filter on the press's node alone, as at delta 6: 1 red, the consuming layer's.

Checks: sections 9 and 10 alone on the laptop, 25 s and 11 s, 0 red (section 9 was 30 s with the replay). The box pick
on c700dbb66, 27 harnesses, green; FirstHourCheck 178 s (186 s at review 7).

## Review 9 (REV-TOUR2 delta 9 on d103ef7fd): FIX, 1 P1 + 1 P2 noted

1. [x] P1 the tour goes on at every window size. The game sets no least window. Played on the bench, a window narrower
   than the page lays the page wider and centred, so its sides run out of the window (at 800 x 600 the rail starts at
   x -257, and the last card's goal card at x 925). Three mends in Tour, one rule: the middle of the opening a player is
   meant to press is in the window and never under the card, and where it must be under the card the press still reaches it.
   - visibleBounds clips a control's box to the window. A ring goes round what shows; a control wholly out of the window
     is not on show, so its card stands in the middle with no ring and moves on by its own button.
   - docked: where nothing beside the ring has room, the card goes to a corner or a side, MARGIN in, at any of beside's
     widths. It takes the place that covers least of the ring and none of pressRoom (the middle PRESS_ROOM = 24 px square
     of the opening, or the opening where it is smaller).
   - Where no place leaves that middle free (400 x 300), the card's body lets a primary press in the opening through to
     the ring; the card's buttons and switch keep their own presses (onControl).
   Fixture: resizedWalk, on its own city, walks the tour from the menu at 800 x 600, 1024 x 640, 640 x 480 and 400 x 300.
   Every card is pressed in the middle of its ring's opening, or by its main button where the window shows no ring, and
   each moves on. In the first three, every opening's middle is in the window and lands in the tour's layer, off the card.
   At 400 x 300 the card lies over it (the fixture's own check), and the press still moves the tour on.
   At 800 x 600 and 1024 x 640 the old placement already stood beside every ring: the page's overflow leaves the room the
   mail found missing. But it rang the rail's buttons and the goal card out of the window, where no press can go. 640 x 480
   is the size where only docking finds a place.
2. [ ] P2, not this batch's (the mail's word): closing the window mid-tour never calls takeDown, so a scene kept after it
   keeps the tour's key filter, pulse listener and layer. The process ends at the close, so no player meets it.

Red by one-site mutations (Tour.java copied, javac apart in /tmp, resizedWalk by a driver):
- no docking (the middle fallback straight after beside): 1 red, 640 x 480's (cards 1 and 3 "on tour-card").
- the card's body takes every press again (inCard alone): 1 red, 400 x 300's ("stuck at [1 build]").
- no clip to the window: 3 red, 800 x 600's, 1024 x 640's and 640 x 480's (the borrow, rules and rail rings' middles out
  of the window, at x -214 and the like).

Checks: resizedWalk alone on the laptop, 0 red, the four windows about 5 s of it. FirstHourCheck and DemoCapCheck on the
laptop, green (282 s, 88 s). The box pick on 5636460b7, 27 harnesses, green; FirstHourCheck 225 s and DemoCapCheck
50 s beside CUR1's two checks (27 s at review 8: the box's load, not the walk).

## Review 10 (REV-TOUR2 delta 10 on dadd82b82, as the orchestrator revised it): the window's least size, the walk sized to the change

The revision replaced the mail's class check and sizes. The game opens maximized and full screen, and nobody plays at
640 x 480 or 400 x 300.

1. [x] The window's least size. UserInterface sets the stage's least to LEAST_WIDE x LEAST_HIGH, 960 x 540 logical (a 1080p
   screen at 200%), beside setMaximized; where the screen's visual bounds are smaller, those. Harnesses below it, moved up:
   - FirstHourCheck's SHORT is 1536 x LEAST_HIGH (was 460); its fixture, automatic building's control wholly below
     Build's view on card 2, holds there.
   - FirstHourCheck's NARROW (600 x 760, narrower than the offer's row) is gone; the offer is checked at the least window.
     The row fits there, so review 6's wrap is not reached; it stays for a screen smaller than the least.
   - UiSteadyCheck's ConsoleBench: its four 480-tall windows are LEAST_HIGH.
   No other harness sizes a stage below it (the benches and PagePictures use 1280 x 560 and up), and FrameBench's
   fittingBoundary already reads the stage's least. A replay recorded in a window smaller than the least plays at the
   least; none can be recorded so now.
2. [x] The walk, sized to the change: FirstHourCheck.smallWindows, in resizedWalk. First the window is asked for 800 x 450
   and must stay 960 x 540. Then the tour is walked in the least window, 1024 x 640, 1280 x 720 and an odd 1100 x 620, from
   its first card with automatic building off, then on, set afresh in each (FirstHourBench.tourFromStart). At each of the 64
   cards:
   - every control lies wholly in the window, and the scene's picking finds it under its own middle (FirstHourBench.step);
   - nothing on the card runs past the window or is cut short;
   - a ring's opening has its middle off the card, and a press there lands in the tour's layer;
   - a press by coordinates (pressOnce, through deepAt, which finds nothing outside the window; never fire()) in that
     middle, or on the main button where there is no ring, moves the tour on.
   800 x 600, 640 x 480, 400 x 300 and the sliver window are dropped.
3. The mail's findings:
   - [ ] 1, card 3's foot clipped at 640 x 480: not mended. At 960 x 540 and up the old foot fits: with the reflowing foot
     taken out, the walk stays green. It is taken out.
   - [x] 2: answered by item 2.
   - [ ] 3, noted, not mended: a control cut by the window's edge is ringed round what shows, so the ring and the middle
     of its opening can run up to RING_PAD past the window. At 1100 x 620 the last card's control has 20 px in the window,
     and its ring runs to x 1105; a press at its centre lands in the window and moves the tour on. At a 1 px sliver the
     press test takes RING_RADIUS where JavaFX draws the arc smaller (the mail's x=4, top+2). The card still has its
     button. The rail's buttons are slivers between about 1152 and 1160 wide on the laptop.
   The scroller for a card taller than the window (found at 400 x 300) is taken out too: at 960 x 540 every card fits.
   Tour.java is review 9's again.
   Review 9's docking, pass-through and clip to the window stay: their mutants were red then. The new walk never reaches
   them: with each one taken out it stays green at 960 x 540 and up. They hold the tour on a screen smaller than the least.

Red by one-site mutations (the file copied, javac apart in /tmp, a driver):
- no least width (UserInterface's setMinWidth line): the least window's check red ("800 x 540").
- a press in the opening does nothing (Tour's layer filter): the walk red at every size, at card 1 ("a press in the ring
  did not move the tour on"). This one ran smallWindows alone: the rest of resizedWalk stops earlier on it.
- review 10's three mends and review 9's three, each taken out: green at these sizes, which is why 1 and 3 are not mended.
  With review 10's sliver rule taken out, only the old assertion that a ring's middle lies wholly in the window went red, at
  1100 x 620 on the last card. That assertion went with finding 3.

A correction to review 9: "the four windows about 5 s of it" was wrong. Those timestamps came from buffered output.
Measured now with nanoTime: a resize costs about 2.5 s on the laptop, a start from the menu 0.7 s and a pressAt 0.19 s, so
review 9's walk was about 19 s.

Checks: smallWindows alone on the laptop, 0 red, 8.2 s (four windows, 64 cards; review 9's walk was about 19 s, the
mail's five windows and 80 cards 18 s). resizedWalk alone, 0 red. The box pick, 28 harnesses with UiSteadyCheck, green
in 288 s (DemoCapCheck 30 s); under Monocle the least window, the offer in it, SHORT and the walk are OK.

## Review 11 (REV-TOUR2 delta 11 on 1d6e94937): FIX, 1 P1 + 1 P2, both from the new least

1. [x] P1 the least follows the window's screen and scale: LeastWindow, new in ui, holds it.
   - least(Room): the scene WIDE x HIGH (960 x 540) with the frame round it, or the visual bounds of the window's screen
     where they are smaller; in logical px, and in physical px as JavaFX sends it.
   - roomOf(stage): the screen holding the most of the window (holding, pure; on none, the primary), the stage's output
     scale, and the frame (the stage less its scene).
   - It is set again when the stage moves or resizes, its scene resizes, its output scale changes, or the screens' list is
     set again (a display's settings). JavaFX sends a least to the native window only as its value changes, in the scale
     of that moment (WindowStage.setMinimumSize), so on a change of scale it is sent again even where it is the same in
     logical px.
   UserInterface calls LeastWindow.keep(stage); the two dials moved there from UserInterface.
2. [x] P2 the proof measures the scene. FirstHourBench.resize sizes the scene, the stage as much larger as its frame (none
   on a bench's undecorated stage). The bench no longer reads the primary screen: its fixture reads the room LeastWindow
   reads for the window.
3. [ ] Not this batch's (GLB1-B's on main's QUEUE.md since 12-14; WRD1-A's before): at 960 x 540 the founding tutorial's 1200 px Earth panel
   has no horizontal scroll, so a random spot can start off its right edge (FoundingScreen); quick start still works.

Checks, FirstHourCheck.leastWindow at the head of smallWindows:
- least over six screens (1366 x 768 at 100%; 1920 x 1080 at 100, 150 and 200%; 3840 x 2160 at 200 and 300%), a 48 px
  taskbar left out and a 16 x 39 frame round the scene: the scene 960 x 540 where the screen holds it, else the visual
  bounds, never past them in logical or physical px. A fixture holds that 1920 x 1080 at 200% is clamped (960 x 492).
- holding over two screens side by side: a window wholly on one, across both either way, and on neither.
- FirstHourBench.leastFollows: a stage of its own, LeastWindow over rooms the bench gives. It is shown, moved a pixel onto
  another screen, then rescaled to 2 and to 1 through JavaFX's WindowHelper.notifyScaleChanged, as a move between screens
  rescales it. The least follows each step, and at the last, the same in logical px, it is set again.
- the game's window: its screen holds the least (a fixture), and asked for a scene of 800 x 450 its scene is 960 x 540.

Red by one-site mutations (the file copied, javac apart, smallWindows by a driver), each on its own line: the scale
listeners gone (the two rescale lines), the re-send gone, the x listener gone (the move), the width's clamp gone and the
frame left out (the table each), the first screen touched taken for the one holding the most (holding), and UserInterface
without keep (the game's window). Not shown red: the screens' list listener (a display's settings cannot change on a
bench), and the frame in the bench's resize (its stage has none).

smallWindows is 8.1 s on the laptop with these, against 8.2 s without them.

## Review 12 (REV-TOUR2 delta 12 on f1ecdbbcf): FIX, 1 P1 + 2 P2, all in LeastWindow

1. [x] P1 the least no longer climbs as the window grows to it. The frame was read as the stage less its scene, in the
   stage's own width listener: the stage's width changes at once, the scene's after the native window, so each read took
   the growth for frame and asked for a frame more, up to the screen's edge.
   - frameOf(stage) reads the frame from where the scene lies in the window: its left edge twice across, its top and that
     edge down. On this laptop's Windows at 125% that is 14.4 x 37.6, the stage less its scene to the digit. The offset
     holds while the window is resized and is read once per decoration state: LeastWindow listens to the scene's x and y,
     no longer to its size.
   - apply is guarded against re-entry: a change its own setting makes (the window grown to its least) is read once after
     it, never inside it.
2. [x] P2 leastFollows sets the scale to 1 before its first row, so a stage made on a 200% screen sees the step to 200%,
   and its rooms carry a 16 x 39 frame over frameOf's. Its steps run one at a time, each after a pulse has resized the
   scene to the stage. Shrunk to its least on a 960 x 492 screen and moved back onto 1366 x 720, the window grows once, to
   976 x 579 (992 x 666 with the frame read as the stage less its scene). Shrunk again, it is rescaled to 2 onto
   1920 x 1032, so that step must read a new room, then to 1. Last, shrunk again and moved back with its room read
   mid-change on purpose: read twice, the least short of the screen's edge.
3. [x] P2 the clamp is rounded down. cap(visual, scale) takes the work area as the fewest physical px a length JavaFX
   rounded up or to the nearest can stand for, then the whole logical px inside them; least's physical px are what Stage
   sends (the logical px rounded up, then scaled and rounded up). The table adds a work area of 1366 x 820 px at 150%,
   given as 911 x 547 and as its fractions: 910 x 546 (1365 x 819 px) in both, where it was 911 x 547 (1367 x 821 px). An
   exact work area may lose a logical px: 1920 x 1080 at 200% is 959 x 491.

The table's rule now: the scene and its frame where the work area holds them, else within 2 logical px of that area,
never past it in logical px or in the physical px Stage sends.

Red by one-site mutations, each alone (the file copied, javac apart, smallWindows by a driver): frameOf as the stage less
its scene (the window grown once: 992 x 666), apply unguarded (the room read mid-change, the least raised to 1366, the
screen's edge), cap giving the visual length back (the two rounded rows, past the work area). Review 11's seven again on
this code, each red: the scale listeners gone (the rescale to 200%, which delta 12's order now proves, and the re-send),
the re-send gone, the x listener gone (the moves), the width's clamp gone and the frame left out (the table each),
holding's first screen touched, and UserInterface without keep. Not shown red: the screens' list listener, fair on a
fixed display.

smallWindows is 7.9 s on the laptop, against 8.1 s at review 11.

## Review 13 (REV-TOUR2 delta 13 on 63c50ba0b): FIX, 1 P1 + 1 P2

1. [x] P1 the least fits a screen whose scale the window has not taken yet. Windows JavaFX rescales a window dragged onto
   another screen only once more than 60% of it is there, so a large window dragged from a 4K screen at 200% onto a
   1366 x 768 one at 100% stays at 200% while holding() picks the smaller screen, and the least asked 1952 x 1158 px of a
   1366 x 720 px work area. The Room now carries the screen's own scale beside the window's (roomOf reads
   Screen.getOutputScaleX/Y), and cap takes the work area's physical px at the screen's scale, then the whole logical px at
   the window's that fit in them: 683 x 360 there, 1366 x 720 px. Where the scales agree nothing changes.
   - The table adds MIXED, that screen under a window at 200%. leastFollows adds two steps: back to 200% onto 3840 x 2160,
     then moved onto 1366 x 768 without the rescale.
   - Red by one site: cap taking the work area at the window's scale (the MIXED row and the step).
2. [ ] Not mended (the reviewer's P2): on GTK, frameOf's left inset doubled and reused for the bottom can undercount
   decorations that are not symmetric. The game ships as a Windows exe; Linux decorations are outside this batch.

## The whole-suite dry run (c47873d4e, /home/jerus/cbs/runs/cbs-gate-TOUR2-SxCL3iye): one NEW red, TOUR2's own

ReplayCheck: "Esc with a mark's card open is kept and reaches the game's key handler, which puts the card away" FAIL. The
cause is TOUR2's input fence, and it is real. Follow re-enacts a sitting's keys, and FollowRules judges a key's release as it
judges its press. An Esc that folds a page onto the map comes up on the map, where the rules drop an Esc, so the window never
heard it come up. The fence took the player's next Esc, the one that put a mark's card away, for the first still held, and
held it back: the copy left the card open where the player's game closed it. The fixture played presses alone, as the
recorder never logs them (it logs each key's release, InputRecorder); before the fence a missing release changed nothing.

- Mend, Reenactor.key: a key whose press was fired is let go, whatever the rules say of its release, as its mouse presses
  already are (a press fired is always let go, so no node stays armed). Nothing in the game acts on an Esc's release (the
  key-release handlers are the pan keys, the founding canvas's keys and a ladder's commit).
- The fixture plays each key's release after its press, as the recorder logs them, and one label more: an Esc whose press was
  re-enacted is let go where the rules drop an Esc, one whose press was dropped is dropped.
- Red by one site (Reenactor's let-go off, compiled apart): that label and the card's. On the box ReplayCheck is green; the pick
  (43 harnesses) has KeptCheck's known red alone (Services in the panel, Health).
