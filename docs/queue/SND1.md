# SND1 - the game's first sound

Jerus, 2026-12-11, from the desk chat: "i just realized the game has no
sounds"; "yes queue it, shouldnt be big right? just a single quick batch?".
One small batch, before the late-January launch build. It may run beside TOUR1
where their files do not overlap.

Today there is none: no audio code, and no `javafx-media` in `pom.xml`.

1. **The module.** Add `javafx-media`, and confirm `Build EXE.bat` / jpackage
   carries it and its natives: the exe must still start on scratch (memory
   exe-smoke-run; never on his saves). Record the exe's size before and after
   in the notes.
2. **One small sound class in `ui/`**, the only place that plays anything; the
   model never imports it.
   - Effects as `AudioClip`: a button click, a building placed, a bond issued,
     a warning or crisis sting, a milestone chime. Prefer sounds synthesized in
     code into WAV, so no licence question arises.
   - Music as `MediaPlayer`: 3 to 5 calm tracks on shuffle, at low volume by
     default.
   - Never on the FX thread's critical path; a failure to play is logged
     (`println`) and never thrown.
3. **Controls:** master, music and effects volume plus a mute, in the existing
   settings, remembered between sessions. Harnesses and any headless run are
   silent by default.
4. **Credits:** an in-game credits line for every asset that needs one (title,
   author, licence, source), and a `docs/notes` list of every audio file with
   its licence.
5. **Downloads need Jerus's yes.** Before any file is downloaded, send him ONE
   phone mail (`cbs-bus send jerus --kind question`) listing each file: name,
   source URL, licence, size. Proposed music: Scott Buckley (CC BY 4.0), his
   trailer fallback, per `C:\Users\Jerus\Documents\Civic Ledger\music-shortlist.md`;
   CC0 effects only if synthesis falls short. Build and gate everything else
   with the synthesized effects and no music, so his answer never holds the
   batch. The music lands when he says yes: in this batch if it comes in time,
   otherwise as a one-file follow-up.

## Checks

The harness asserts that every played id resolves to an asset; mute and
volumes persist; a missing or unplayable file degrades to silence with a log
line; no sound plays in a harness run; every asset has a licence entry.
Versioned. A review at "mends at" only if it touches threading beyond the
sound class. No 80. Not this batch's: city background sound (later, optional),
the trailer's music (Jerus's licence question), the manual.
