# LN1 - the launch note and Send feedback: notes

Brief: `docs/queue/LN1.md` (Jerus, 2026-12-10, from the desk chat), with its
second part "Feedback that reaches Jerus" (12-10 18:28, "Build it"), one batch.
Builder: Claude (Opus), headless. The session's turn ended at 19:28 on 12-10
when the PC's Claude sign-in expired and resumed at 09:16 on 12-11; nothing
was lost (every step was committed).

## What was built

- **`LaunchNote`** (model, no JavaFX): the switch `SHOWN` (one static final
  with its sentence; false removes the note and leaves Send feedback), the
  note's heading and four paragraphs carrying the five points and the
  feedback line, `shows(on, launched)`, and beside the switch the feedback
  dials: `FEEDBACK_ADDRESS` (https://beyond-compounding.com/api/feedback),
  `FEEDBACK_TIMEOUT_MS` (10,000), `FEEDBACK_TEXT_MAX` (4,000),
  `FEEDBACK_CONTACT_MAX` (200), and the box's two lines of words.
- **`Feedback`** (model): `body()` (exactly text, contact, version, os),
  `sendLater()` (the post on its own daemon thread `feedback-send`, the
  answer handed on, never on the caller's thread, `completeOnTimeout` at the
  dial), `send()` (package-private: POST, Content-Type application/json,
  X-Civic-Ledger 1, connect and read timeouts the dial, no redirect followed,
  no caches), `stored()` (a 200 whose JSON says `"ok": true`), and
  `sendTo()` (package-private, the harness's loopback override).
- **`ui/LaunchNoteScreen`**: the note, a game menu on the title layer: the
  heading, the paragraphs, Send feedback and OK (Enter's). OK goes to the main
  menu.
- **`ui/FeedbackScreen`**: the box, a game menu like Settings (over the
  backdrop with no city, in the middle column in one): what goes, the text
  (4,000, a paste keeps what fits), a character count, the contact (200),
  Send and Back, and what the last send said. The words are kept in the
  screen until a send is stored, so Esc (which opens the menu even while
  typing) loses nothing.
- **`UserInterface`**: `launched` (true only in the no-arg constructor JavaFX
  uses at `CityBuilderSim.main`'s `Application.launch`), a package-private
  `UserInterface(Game, boolean)` for the bench, `opening(boolean noteOn)` at
  the end of `start()` in place of `showMainMenu()`, the two screens in
  `GAME_MENUS` and `coldMenu`, `menuPage()` package-private, and Send
  feedback at the main menu's top right.
- **Build EXE.bat / `tools/credits/source-archives.properties`**: the exe's
  jlink modules gain `jdk.crypto.ec` (PackagingCheck holds the two the same).
- **`LaunchNoteCheck`** (in `AllChecks.HARNESSES` and `DISPLAY`) with
  **`ui/LaunchNoteBench`**.

## The calls taken

- ★ **Who sees the note: the window JavaFX makes.** Every harness, bench,
  PagePictures and probe makes its window with its city
  (`new UserInterface(game)`), and only `Application.launch` uses the no-arg
  constructor, so the note can never hold one of them, by construction: no
  property, no flag a bench must remember. The replay and the trailer's
  captures run inside the game started by a player, so they see the note once
  at launch, like a player.
- ★ **A screen, not a modal.** The note is the window's first screen, a game
  menu like Credits; nothing waits on it (no `showAndWait`), Esc goes to the
  menu as from any game menu.
- ★ **The switch is given to `opening()`, not read in it**, so one build's
  harness opens a window both ways; `start()` passes `LaunchNote.SHOWN`.
- ★ **Send feedback at the main menu's top right, not in the column or by
  the version.** In a city the column is Continue, Save, Record, Replay and
  the five; at 1536 x 864 it already reaches the version line (main's, see
  MFT1 below), so a button beside the version stood on Quit (the harness's
  `over()` read it, -24 px, then "over the button Quit"). The top right is
  empty at every size, a city open or not. In a city the menu is the header's
  Menu (or Esc), so the button is "where a menu already is".
- ★ **HttpURLConnection, not java.net.http.** The exe's trimmed runtime
  (Build EXE.bat's MODULES) has no `java.net.http`; HttpURLConnection is in
  `java.base`.
- ★ **`jdk.crypto.ec` added to the exe's runtime.** Checked against reality
  before the change: a HEAD to https://beyond-compounding.com/ (the homepage,
  not the feedback address) under `--limit-modules` set to the exe's list
  failed with `SSLHandshakeException: handshake_failure`; with
  `jdk.crypto.ec` added it answered 200. On Java 21 the elliptic curves are
  that module's (they move into java.base only in 22). Without it every
  player's send would have failed in the exe and passed every harness.
- **What a send never does:** no cookie (the game sets no CookieHandler; the
  harness asserts no Cookie header arrives), no redirect followed (a 301 is
  "could not send" and nothing reaches where it points), nothing but the four
  fields and two headers (the default `User-Agent: Java/21...` that
  HttpURLConnection adds is the only other header). A failed send's Java words
  go to the log, the box says "no connection".
- **The answer's thread:** `thenAcceptAsync(then, SENDER)`, so even a send
  finished before the callback is attached answers off the caller's (the
  screen's) thread; the box puts it on the screen's thread with
  `Platform.runLater`.
- **The overall timeout** is the dial too (`completeOnTimeout`), so a slow DNS
  lookup cannot keep "Sending..." up past 10 s.
- The text was tightened from the brief's suggestion: "This demo is the whole
  game, free until March 2027, and your saves carry over to the full game if
  you buy it later. / There is no tutorial yet. / Between December and March,
  a new version may not load your old saves, and you may run into bugs. /
  Your feedback is greatly appreciated. Use Send feedback in the menu: it
  comes straight to me."
- The save folder and path are untouched: `GameFiles` is not in the diff, so
  point 2 (the demo and the full game share `%APPDATA%\CityBuilderSim`)
  stays true.

## How no harness, bench or PagePictures reaches the site

A post happens only when the box's Send is pressed. No bench or PagePictures
run opens the box or presses Send; LaunchNoteCheck, the one harness that
does, points the post at its own loopback `HttpServer` (`Feedback.sendTo`)
before any send, and asserts at its end that every post of its run reached
that server (`Feedback.lastTo` is 127.0.0.1, eleven posts received). The
override is package-private and read from no property or file, so a player
cannot redirect their words by accident (asserted by its modifiers). My own
picture driver pointed the post at a closed loopback port. The one request
to the site this batch made is the HEAD to the homepage above, by hand.

## The checks

- **LaunchNoteCheck**, on the laptop: all OK, 116 assertions. Its sections:
  1 the switch, 2 the note at a player's launch at both sizes (the five
  points by their words, fits, OK to the menu, the switch off, a bench's
  window never), 3 the box (what goes, the limits, Send off when blank, the
  words kept across Esc), 4 a send through the box to the faked site (the
  screen's thread free while it holds its answer 1.5 s, "Sending...", the
  thanks and the cleared box; a 429, a 500 and a refused connection keep the
  words and say so; POST, the path, the two headers, no cookie, exactly the
  four fields and their values; the post on `feedback-send`), 5 the other
  answers (404, 405, not stored, not JSON, a redirect not followed, blank not
  sent, the limits), 6 the dial (the connection's timeouts equal it; a site
  that says stored 2 s inside it is heard, one that says it 5 s past it is
  "no answer in 10 seconds"; both run beside the rest, so they add no wall
  time), 7 nothing reaches the site, 8 the exe's modules, 9 in a
  city (the menu's button over nothing, the box in the middle column, fits).
- **Red by mutation**, each run on the laptop and restored:
  (A) the post made on the caller's thread (`completedFuture(send(...))`):
  4's "the screen's thread is free", "Sending..." and "on Feedback's own
  thread" went red (the first only once the harness pressed Send without
  waiting on the screen's thread; before that it passed, and the press was
  changed); (B) Send feedback beside the version at the foot: 9 red, "over
  the button Quit"; (C) the overall wait a quarter of the dial: 6 red, "2 s
  inside the dial is heard" (could not send); (D) the overall wait and the
  read timeout twice the dial: 6 red, the connection's timeouts and "5 s past
  the dial is not heard" (Sent - thank you).
- `./batch-check.sh --fast`: green after CLAUDE.md's interface count (117 to
  120 files) and docs/tree.md's entries.
- Named: see "The named harnesses" below.

## The named harnesses

On the box (`./batch-check.sh` with names): LaunchNoteCheck, PackagingCheck,
CreditsCheck, ReplayCheck, OpeningPoliciesCheck, NewGameCheck, MapHooksCheck,
BuildMenuCheck, TimingCheck (KeptTimingCheck with it), StaleCheck. The first
run had two reds, both this batch's, mended:

- **TimingCheck**, "no *Check compares a figure against a *_MS or *_NS dial
  but through Timing": section 6 measured the silent site's answer against
  `FEEDBACK_TIMEOUT_MS` (no earlier than the dial less 50 ms, within 3 s
  after). Through `Timing` the gate would judge it soft, and a timeout that
  fires early is a fault no load explains, so the section was restated as
  behaviour with no clock figure: a site that says stored 2 s inside the
  dial is heard ("Sent"), one that says it 5 s past the dial is not (the
  timeout's words). It proves the wait lies between the dial less 2 s and the
  dial plus 5 s; the connection's own timeouts are asserted equal to the dial.
- **NewGameCheck 19**, "every figure, flag and word of the last city's is put
  back, or is named as the window's": the box's `draft`, `contact`, `said`,
  `saidSent` and `sending` outlive a city on purpose (the box is reached with
  a city open or none, and what the player is writing to the developer is
  theirs). Named in `NewGameCheck.WINDOWS` as the window's, with LN1's line.

The rerun of the three on the box: suite OK, 4 harnesses (KeptTimingCheck
with TimingCheck), LaunchNoteCheck all OK.

## Pictures

Natively on the laptop, scratch cities only (the bench's own window, never
Jerus's saves), in `Documents/Civic Ledger/trailer-pictures/LN1`:
before (main at 4c6020c6e on a spare worktree): `before-launch-1536x864`,
`before-launch-1920x1080`, `before-city-menu-1536x864`; after:
`after-launch-note-*` (both sizes), `after-menu-after-ok-*` (both sizes),
`after-box-empty-1536x864`, `after-box-failed-send-1536x864` (a closed
loopback port), `after-city-menu-1536x864`, `after-city-box-1536x864`.
What to look at: the note centred over the backdrop; Send feedback at the
menu's top right; the box's failure line in red with the words kept.

## Found in passing

- **MFT1 (queued):** on main, the main menu over a city at 1536 x 864 draws
  the version line over the Quit button (`before-city-menu-1536x864.png`): the
  column (Continue, Save, Record, Replay and the five) is taller than the
  window leaves above the version's 36 px foot. A player sees it.

## For the manual

The game opens on a note while it is a free demo: the whole game free until
March 2027, saves carrying over to the full game, no tutorial yet, old saves
that may not load and bugs between December and March, and feedback welcome.
Send feedback (the note, and the main menu's top right, in a city too) opens a
box that posts what the player types, an optional contact, the game's version
and the Windows version to the developer; nothing else is sent, and a failed
send keeps the words.

## Dry run

(filled in after the dry run)
