# FRZ2: the sound row: the console can never stall the game; a click in the menu, proved on his real paths; the music (SND1-M)

The two items cut out of FRZ1 on Jerus's word (2026-12-11 23:01, "check
original 26 files ... require no suite"), when FRZ1 narrowed to the old
monthly report alone. The background is in docs/queue/FRZ1.md: 0.9.317
froze twice from NetBeans, with the JavaFX thread blocked in
System.out.println, through TeeStream's console half, Maven, and NetBeans'
Output window.

Jerus, 2026-12-11, from the desk chat, cutting the queue to 12 rows until the
late-January 2027 launch (23:07: "... with more and more endless work heading
no where, with the game just getting slower and the suite exploding in size";
23:11: "Yes, cut it"): row 8, "the sound row: FRZ1's two leftovers (the
console half on its own thread, the menu's click) with SND1-M (its tracks are
his to pick; the rest does not wait for them)". SND1-M's row, as `QUEUE.md`'s
Pending had it, is at the foot of this brief.

## What it must do

1. The console half of TeeStream (GameLog) can never block the game. It gets
   its own daemon thread and a bounded queue that drops lines when nobody
   reads, and says once that it dropped. The file half stays synchronous, so
   a crash keeps its tail. A harness: a console stream whose write never
   returns, and the game's thread still runs on. Assert it as behaviour,
   with fakes, not as a time against a dial.
2. The sound on his real paths, the NetBeans run and the exe. His words:
   "sounds died after a few clicks", "no sounds in menu". The desk chat
   could not make clicks die (30 of 30 reached Windows' output by loopback
   capture), and the freeze itself silences everything, so FRZ1 may be the
   whole cause. "No sounds in menu" is still open: menuButton() makes
   Buttons, so the press filter should click. Prove a click on a main-menu
   press in the running window, and find out whether a 45 ms click is too
   short or too quiet for a sleeping audio device. Say what you find; change
   the click only if it is.
3. The music, SND1-M (its row below): first the two latent faults REV-SND1
   found in ui/Sound (the queue drops the music's control tasks too; a
   track's end lacks the failure's `playing == t` guard). The 3 to 5 calm
   tracks on shuffle are his to pick (12-11: not Scott Buckley's); the rest
   does not wait for them, and the tracks go in when he names them, each a
   file under audio/music/ and a row in audio/credits.tsv. docs/notes/audio.md.

## What must hold

- A harness section for each, with labels that read as sentences.
- The model is untouched. No saved field. Versioned. A stranger's review
  for the threading.
- Any run of the game or the exe on scratch only: APPDATA and user.home on a
  temp folder, never slots 1-9, never Jerus's saves.
- Not this batch's: the manual.

## SND1-M, as QUEUE.md's Pending had it

| item | what is left | why it waits | brief |
|---|---|---|---|
| SND1-M | The music: 3 to 5 calm tracks on shuffle, at the Music volume, each a file under audio/music/ and a row in audio/credits.tsv; the player, its volume and its credits are in since 0.9.317; first mend the two latent faults in ui/Sound REV-SND1 found (the queue drops the music's control tasks too; a track's end lacks the failure's `playing == t` guard), docs/notes/audio.md | Jerus, 12-11: not Scott Buckley's ("his songs are arent really compatible with soundtrack"); the source, with clear perpetual rights for a game, is his to choose | docs/notes/audio.md |
