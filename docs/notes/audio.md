# The game's audio files and their licences

Every sound the game ships, one line each. The file is its path under
`src/main/resources/audio/`; its row in `audio/credits.tsv` says the same,
and the Credits page ("The sounds") reads that row. SoundCheck holds this
list, the tsv and the folder to one another: a file added in one place and
not the others is red.

Since SND1 (2026-12-11), the game's first sound.

| file | what it is | made by | licence | source |
|---|---|---|---|---|
| effects/click.wav | a click: a press on anything pressable | Civic Ledger, made in code | the game's own | `tools/SoundEffects.java` |
| effects/placed.wav | a building placed: an order, or a run of them | Civic Ledger, made in code | the game's own | `tools/SoundEffects.java` |
| effects/bond.wav | a bond issued: a bond or bill sold for cash | Civic Ledger, made in code | the game's own | `tools/SoundEffects.java` |
| effects/warning.wav | a warning: an alert newly red, or a letter the clock stops for | Civic Ledger, made in code | the game's own | `tools/SoundEffects.java` |
| effects/milestone.wav | a milestone: 1,000, 10,000, 100,000 or a million people | Civic Ledger, made in code | the game's own | `tools/SoundEffects.java` |

The effects are synthesized: sine partials under an envelope, and one
burst of noise from a fixed generator, with nothing sampled or downloaded.
`java -cp target/classes ham.citybuildersim.tools.SoundEffects` writes
them again, byte for byte.

## The music

None yet. Jerus, 2026-12-11, on the proposed tracks: "for soundtrack dont
use any by scott his songs are arent really compatible with soundtrack".
The player and its volume are in the game, ready and empty. Music arrives
as a follow-up once a source with clear, perpetual rights to use it in a
game is chosen. Each track then needs:

- its file under `audio/music/`;
- a row in `audio/credits.tsv` with `music` in the second column, its
  title, its composer, its licence and its source;
- a line here.

FRZ2 (2026-12-12) mended the two faults in `ui/Sound` that REV-SND1 found,
so the first track has nothing to wait for but its file:

- **Only effects are dropped.** The sound thread's queue is unbounded.
  An effect is dropped when `QUEUE_MOST` (16) effects already wait, so a
  press still never waits. The music's own tasks are never dropped: its
  start, the next track when one ends, a change of gain, and `close()`.
  Before, a burst of clicks could drop the next track, and the music
  stopped for good.
- **A play's end counts only while it is the play playing.** Each play the
  speaker is asked for is counted (`Sound.plays`). A play's end, or its
  failure, moves the music on only while that play is the last one asked
  for. An end told late, after a failure had already moved the music on,
  would have cut the next track short.

SoundCheck 4 and 7 prove both.

## On his laptop (FRZ2)

Jerus, 2026-12-11, on 0.9.317 from NetBeans: "sounds died after a few
clicks", "no sounds in menu". FRZ2 measured on his laptop, the ASUS, from
the game run on scratch:

- **Every menu press clicks.** A probe started the real game (classes, as
  NetBeans runs it) with `APPDATA` and `user.home` on a temp folder. It
  pressed the launch note's OK, Credits, Back, Settings and Back ten
  seconds apart, then eight presses 0.4 s apart, through the window's own
  event chain. A WASAPI loopback recorder heard 13 clicks for the 13
  presses, at -22.8 dBFS (the default volumes, a gain of 0.31).
- **Late, by JavaFX's AudioClip.** A click reached Windows' mix about
  265 ms after its press. The first after a start came at 565 ms: the
  media natives and the file were read at that press, and at 6.6 s on the
  laptop busy with builds. Since FRZ2 the window loads every effect as it
  opens (`Sound.prepare`, which opens no audio stream: the codec stayed
  asleep through a start), and the first click came at 469 ms.
- **The speakers sleep.** The Realtek codec powers down (D3) after 5 s of
  silence (its driver's `ConservationIdleTime`) and wakes 60 to 140 ms
  after a stream starts. The Cirrus Logic amplifiers behind it powered up
  only for a sound loud enough. A click at -12.8 dBFS woke them 1.3 s
  after it began, and they went back to sleep about 2.5 s later.
  Digital silence, a -60 dBFS tone and -90 dBFS noise left them asleep.
  In the game run they stayed asleep through all 13 clicks. These traces
  were taken with Windows muted at 0%, his setting that night, which FRZ2
  did not change. They show what powers up, not what is heard.
- **The exe plays too.** The image built from FRZ2's jar, started on
  scratch with `-Dcbs.sound=check`, logged "Sound: the speaker is ready".
  Windows' mix had its click 13 s after launch, at -22.9 dBFS. On its
  first run the exe unpacks the media natives (`gstreamer-lite.dll`,
  `glib-lite.dll`, `jfxmedia.dll`, `fxplugins.dll`, 1.8 MB) into
  `~\.openjfx\cache\21+31`, beside the graphics' own. On
  a player's fresh install the first sound waits for that, and
  `Sound.prepare` now does it as the window opens.

So a lone click after a few seconds of quiet may be lost before the
amplifiers are on. No click short enough to be a click outlasts a 1.3 s
wake, so the click is unchanged. Music playing at its volume would keep
them awake once the tracks are in.

## The player's libraries

The media module (javafx-media 21) plays the sounds through GStreamer and
GLib, under the GNU Lesser General Public License. Their notices travel in
the jar under `credits/openjfx/` (`gstreamer.md`, `glib.md`, `libffi.md`,
`directshow.md`), from the pinned OpenJFX 21+31 source, and the Credits
page prints them under OpenJFX.
