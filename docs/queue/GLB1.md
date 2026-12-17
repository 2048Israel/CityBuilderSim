# GLB1 - the main screen, founding and the starting policies on one globe

Jerus's own row (2026-12-14, desk chat; added by the orchestrator from
desk-chat's mails 20261214-171806-938, -172256-619 and -172627-714). It takes
no place among the 12 (QUEUE.md's rules: a row he adds needs no place).

## His words, in order

- "The menu/ main screen i think should be seperate and thebmain screen should
  be redesigned right? If yes id like a few mockups"
- Shown three: "Globe and night, basically globe and player while selecting
  the city that city will show the night view (not render just image that way
  there is no loading) and thebplayer can also choose the save from the map,
  even rotating the globe. ... if none then its just an empty globe. And when
  you click start a mew city instead of opening a new screen... the screen
  just disappears and it focuses on the globe with the start options."
- "Basically also reworking founding screen (along with the sarting policies
  screen)"
- Shown the working mock-up: "Currently loving it, that mockup is great,
  obviously a few polishing up and stuff and making it pc screen but ya that
  phone version you showed me is great"
- The starting policies: "Just go with lean is they pay pension 4% and they
  get 60% and generous is they pay 1% and get 95%. And ei is lean 1.6% get 75%
  and generous is pay 0% and get 90% and food lean is 25% generous is 75%. No
  need for testing. People can still fine tune, these are just probably good
  suggestions"
- The Esc box: "And the replay button make it just a film icon that appears
  when you press escape, which your press and then shows a red swuare only
  during menu screen if you get what i mean, thats one less button clutter, is
  that good?"

## The design

`C:\Users\Jerus\Documents\Civic Ledger\menu-mockups-2026-12-14`:
`prototype\globe-menu.html` is the working mock-up (a wide window gives the PC
layout, a narrow one the phone layout he praised); `source\proto.src.html` its
code; `7-pc-flow.png` the four PC steps on one sheet; `8-policy-choices.png`
the choices; `9-film-icon.png` the Esc box (it replaces `4-pause-menu.png`).
`source\Art.java` drew the mock-up's night pictures from a screenshot, for the
look only.

1. **Main screen.** One big button (Continue, or "Start with the tutorial"
   with no saves), the rest plain text; Credits, Recordings and Send feedback
   small at the foot. The globe turns by drag and zooms by wheel. No saves: an
   empty globe.
2. **A pin a city.** Picking one flies in and fades to its night picture, with
   Play and its older saves.
3. **New city.** The menu goes, the globe takes the middle, a panel beside it.
   Step 1: place (search, random, or a click on land), name, starting money;
   the rest under More options. Step 2: the starting policies, three questions
   of three choices each, what comes off every wage, the five dials under
   Fine-tune. Back works between the steps. Start dives into the city.
4. **Esc in a city.** A small box over the dimmed city: Resume, Save, Load,
   Settings, Tutorial, Main menu. Not the launch screen. The film icon sits in
   its corner: press it to start recording, and it becomes a red square with
   the recording's size beside it ("212 MB"); press the square to stop.
   Nothing about recording shows while the city is played. Hover words:
   "Record this city" and "Stop recording". "Replay a recording" leaves the
   menu's column: it is "Recordings" at the main screen's foot, shown only
   once there is one. What recording keeps, and the replay, do not change.

## The starting policies (his numbers, on OpeningPolicies.DIALS' own keys)

|          | contrib | pension | eiPremium | eiBenefit | foodAssistance |
|----------|---------|---------|-----------|-----------|----------------|
| None     | 0       | 0       | 0         | 0         | 0              |
| Lean     | 4%      | 60%     | 1.6%      | 75%       | 25%            |
| Generous | 1%      | 95%     | 0%        | 90%       | 75%            |

Every value is a step its dial already has: no rule or dial limit changes.
The names are None, Lean and Generous on all three questions. None is selected
at the start. Fine-tune keeps the five exact dials. No balance run and no 80
for these numbers ("No need for testing"). The screen's own checks still
apply: each choice sets its dials, and all on None founds exactly the city
that "Start as it stands" founds today. desk-chat's line under the wage
figure, "The city pays whatever workers don't" (Generous takes less off a
wage than Lean), is desk-chat's, not his.

## desk-chat's calls, told to him (change them if the code says otherwise)

- One pin for several saves of one city. Cities on a generated world have no
  pin and stay under Load a city.
- Sector subsidies leave this screen and stay on the Policy tab (he asked for
  them here once, FO2; told, no objection).
- Not built unless he asks: a "Wishlist on Steam" line on the demo's main
  screen (`1-globe-first-launch.png`). He saw it and said nothing.

## The orchestrator's calls

- **Two parts, A first and alone:** GLB1-A is the main screen on the globe,
  the pins, the night pictures and the Esc box. GLB1-B is founding and the
  starting policies on the globe. If B would miss the 19 January freeze, A
  ships with today's founding screens.
- **Quit to desktop in the Esc box** (Jerus, 2026-12-14, desk chat, told that
  quitting from a city would take two presses: "ya add a "quit to desktop or
  something""). It is the box's last row, under Main menu, and opens today's
  question (showQuitDialog: "Quit to the desktop?", the autosave's status,
  Cancel and Quit), unchanged. Main menu keeps the city exactly as Quit does
  today. The mock-up: `10-esc-menu-quit.png`.
- **Fit:** every step at the stage minimum, 1280x720 logical since WIN1
  (TOUR2 set 960x540; Jerus, desk chat 2026-12-16 19:05: "Yes, 1280×720"),
  and up. The founding panel at 960x540 had no horizontal scroll and Random
  spot could start off its right edge (REV-TOUR2 delta 11): B's screen
  replaces it and must fit. GLB1-A's builder found the same at 0.9.348: at
  960x540 the founding map ran past the right edge and the lower choices
  needed scrolling. B's proof includes founding at 1280x720 with nothing
  clipped and every choice reached without scrolling (desk chat, 2026-12-16).
- **Words:** as few as WRD1-A asks. WRD1-A leaves these three screens (the
  start screen, the founding page and the opening policies) to GLB1 and keeps
  the launch note.

## What desk-chat found in the code (main at 0.9.337)

- FoundingScreen already has the globe (drag, WASD, zoom, search, random
  spot) in a 560 x 270 box. This is mostly that globe at full size.
- DataSave holds earthLat and earthLon, and SaveHeader reads the save's own
  JSON by field name, so existing Earth saves should get pins with no save
  change. Not tested.
- The night picture is new: a file made at a save and kept beside it. Make it
  off the save's pause (HA1-CLOCK cut that to about 21 ms). A save without one
  must still open and look right.
- **Not measured, and the first thing to do:** the globe is drawn on the CPU.
  How many ms a frame at 1920 x 1080 on a weak PC while it turns? If too slow,
  draw it smaller while it moves.

## Overlaps and order

- **TOUR2** edits the same menu and founding files: GLB1-A starts when TOUR2
  ships. TOUR2's tutorial start (spot picked, policies skipped) keeps working.
- **SAVE1** rewrites SaveHeader and GameFiles: the night picture's writing
  goes after SAVE1 ships, or stays out of its files. Build the rest of A first
  if SAVE1 is still out.
- **WRD1-A**: see Words above.
- Pictures of each step from the real game go to desk-chat as soon as they
  exist: he wants to polish it.

## The batch

UI (Claude). A's night picture is written at a save, so A's review covers
saves. A save without a picture, an old save and a generated-world save each
open and show right. The pick is the harnesses that read the changed files,
FirstHourCheck (the tutorial's start) and the founding checks by name. A
display change to the start sets no ensemble, unless founding's city moves
(all on None must found today's city byte for byte).
