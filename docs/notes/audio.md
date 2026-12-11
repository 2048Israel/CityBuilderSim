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

## The player's libraries

The media module (javafx-media 21) plays the sounds through GStreamer and
GLib, under the GNU Lesser General Public License. Their notices travel in
the jar under `credits/openjfx/` (`gstreamer.md`, `glib.md`, `libffi.md`,
`directshow.md`), from the pinned OpenJFX 21+31 source, and the Credits
page prints them under OpenJFX.
