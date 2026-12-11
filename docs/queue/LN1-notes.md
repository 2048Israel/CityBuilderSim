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
  `sendLater()` (the post on its own daemon thread `feedback-send`, cut at
  the dial, its answer handed on off the caller's thread once the post has
  ended, by whatever ended it: `ending()`), `send()` (package-private: POST,
  Content-Type application/json, X-Civic-Ledger 1, connect and read timeouts
  the dial, no redirect followed, no caches, the answer read in pieces so a
  cut stops it), `stored()` (a 200 whose JSON says `"ok": true`), `sendTo()`
  (package-private, the harness's loopback override), and `playersGame()`
  (package-private, called by `CityBuilderSim.main` alone: outside a
  player's game a post goes to this machine or nowhere).
- **`ui/LaunchNoteScreen`**: the note, a game menu on the title layer: the
  heading, the paragraphs, Send feedback and OK (Enter's). OK goes to the main
  menu.
- **`ui/FeedbackScreen`**: the box, a game menu like Settings (over the
  backdrop with no city, in the middle column in one): what goes, the text
  (4,000, a paste keeps what fits), a character count, the contact (200),
  Send and Back, and what the last send said. The words are kept in the
  screen until a send is stored, so Esc (which opens the menu even while
  typing) loses nothing. While it sends, the words and the contact cannot be
  changed, and a stored answer clears only what still holds what was sent.
- **`ui/InputRecorder`**: a recorded city's input log keeps no key pressed
  while the box is on show, nor its release (the replay's ghost would carry
  the player's words and e-mail address).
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
- **One post at a time, its own ending told** (REV-LN1's first point): the
  dial cuts a post that has not ended, and the box is told only once the post
  has ended, so it never says "could not send" while the words are still on
  their way, and with Send off while it waits there is never a second post
  beside the first. The cut closes the connection, which ends a wait for the
  answer's first line; an answer already coming is read in 4 KB pieces and
  the reading stops at the first piece after the cut. A close alone does not
  stop it: on JDK 21 the stream's lock lets the reader keep reading to the
  end (the first r2 run heard a site that trickled its answer past the dial,
  "Sent - thank you"). A site that stored the words and whose answer was lost
  can still get them twice from a retry; nothing on this side can tell.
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

By construction since REV-LN1: a post leaves the machine only in a player's
game, which `CityBuilderSim.main` alone marks (`Feedback.playersGame()`,
package-private, read from no property or file; no harness, bench or probe
runs that main). Anywhere else a post to any host but this machine's is
refused before a connection is opened, so a harness that forgot its server
and pressed Send reaches nothing. LaunchNoteCheck asserts the mark is no
other file's and that no source runs `CityBuilderSim.main` in-process, that
this run is unmarked, and that a send aimed off this machine, by hand and
through the box, is refused with no connection made. Both proofs aim at
`http://feedback.invalid/api/feedback` (RFC 2606, never resolves), not the
live address (REV-LN1 r2): the rule reads only the host, so it refuses that
as it refuses the live one, and a broken rule fails there on DNS.
Beside that, LaunchNoteCheck, the one harness that presses Send, points the
post at its own loopback servers (`Feedback.sendTo`, package-private), and
asserts every post of its run went to this machine and that the servers had
each one made to them (`Feedback.posted` against their receipts). My picture
driver pointed the post at a closed loopback port. The one request to the
site this batch made is the HEAD to the homepage above, by hand. Red by
mutation (the rule off, `if (false && ...)`), on the laptop: both proofs and
"every post this run made went to this machine" ([http://feedback.invalid/...]),
and the run's log shows the posts it tried: 127.0.0.1 and `feedback.invalid`
(UnknownHostException), nothing else.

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

## The review (REV-LN1, Claude): SHIP on 6827606b5, four P3s, mended

1. The dial ended the wait, not the post, and an Error left the box at
   "Sending..." for good: the cut and the answer told once the post has ended
   (above), and `handle()` into `ending()`, so an exception or an Error that
   escapes the post is "could not send".
2. Words written during "Sending..." were cleared with the sent ones: the
   words and the contact are not editable while it sends, and a stored answer
   clears only what still holds what was sent.
3. Section 7's label claimed every post went to the loopback server and read
   only the last one: `Feedback.posted` holds every destination, all asserted
   this machine's and counted against the servers' receipts; and the machine
   rule above.
4. "Nothing is written to disk" was untrue while a city is recorded: the input
   log keeps no key pressed in the box (section 10: the menu's keys before and
   after are logged, the box's letters are not, pressed or released).

LaunchNoteCheck after the mends: all OK, 133 assertions, on the laptop. Red
by mutation, in one run, each restored: (E) the answer told at the dial
whether or not the post had ended (`completeOnTimeout` before `handle`): 6,
"its post had ended when the box was told"; (F) no lock and a stored answer
clearing all: 4, "keys typed change nothing" (Sent words.fury) and "clears
only what still holds what was sent"; (G) the recorder keeping the box's keys:
10, "no key pressed in the box is". The first r2 run, before the reading in
pieces, was the cut's red: 6, the trickling site heard ("Sent - thank you").
After the mends, `./batch-check.sh` LaunchNoteCheck ReplayCheck MapHooksCheck
NewGameCheck TimingCheck (the box was dry-running R3b-R, so the laptop): suite
OK, 6 harnesses (KeptTimingCheck with TimingCheck); `--fast` exit 0.

REV-LN1 r2: SHIP once its finding 1 was mended. (1, P2) Both proofs of the
machine rule cleared the override and so aimed at the live address, passing
only because the rule refused: a regression would have sent every run's
words to the site. Now aimed at `feedback.invalid`, and the rule shown red by
mutation (above). (2, P3) The marker scan also catches `CityBuilderSim.main(`
and `CityBuilderSim::main`, an in-process launch by a harness. LaunchNoteCheck
on the box after: all OK, 134 assertions; `--fast` exit 0.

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

The ALL dry run on 33dfcfae1, box run /home/jerus/cbs/runs/cbs-gate-LN1-LwKzH4Pd
(12:57-13:32): the suite passed with known reds only, 0 unnamed lines (305
harnesses, 31.3 s a harness against main's 31.2). It stopped on cost alone:
the month 29.04 yardsticks against main's 25.41 (+14.3%, over the 5% margin)
while its milliseconds fell 9.9% (162.7 against 180.5) and the yardstick ran
21% faster (5.60 ms against 7.10). The path equals main's 0.9.313 gate to the
digit at month 2405 (4,404,729 people, 25 sectors, 7,299 home-market rows),
and no file the month runs is in the diff. The rise is the yardstick's spread
under the pool's load, not the month; the ship file's `## cost` says so in the
orchestrator's words. tools/cost.sh counts a `## cost` as measuring a rise only
when both `rise:` and `content:` are above 0 (line 41), and the kept run's
LongPlaytest.log holds the same 29.04, so a --reuse gate reads the same stop
unless it runs with CBS_COST_MARGIN above 14.3 or measures the month again.
