# LaunchNote.java - 77 lines · 6 methods · 5 constants · model

`ham/citybuildersim/LaunchNote.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The launch note: what a player is told each time the game starts, while it is a free demo (LN1), and
> where Send feedback posts what they write. No JavaFX; ui.LaunchNoteScreen draws the note and
> ui.FeedbackScreen the box, and neither writes a word of its own.
> 
> WHY THIS EXISTS. Jerus, 2026-12-10, from the desk chat: "now i need a note that pops up when you
> luanch the demo, or well the game, later ill remove it, basically saying that the demo is a full game
> for free up until march, additionally that during December to march saves may stop working in newer
> demo versions and bugs could be apparent, and that feedback would be greatly appreciated, and that
> there is no demo"; then "Aorry no tutorial and that saves will transfer you f they buy the game
> later"; then, of feedback, "comments inside get sent to me directly" and "Build it". Players had
> the game on itch.io and the Steam demo with nothing saying either, and no way to reach him from it.
> LN2, Jerus, 2026-12-11: the paid release (Early Access) is late January 2027, "and then cap the
> demo" at 1950 (CAP1 caps it); "LN1 still hasnt been uploaded to steam so we can still switch that",
> so no build carries March.
> 
> WHO SEES IT. Only the window JavaFX itself makes when a player starts the game
> (CityBuilderSim.main's Application.launch). Every harness, bench and PagePictures makes its window
> with its own city (new UserInterface(game)), and the note never shows there, so none of them waits
> on it; it is not a modal either, only the first screen, so nothing waits on it at all.

**Uses:** [GameVersion](GameVersion.md) (1), [FirstHour](FirstHour.md) (1)

**Used by (5):** [Feedback](Feedback.md), [FeedbackScreen](FeedbackScreen.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LaunchNoteScreen](LaunchNoteScreen.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 31 | `LaunchNote.SHOWN` | `true` | Whether a player's window opens on the launch note before the main menu; false removes it, and Send feedback stays. |
| 34 | `LaunchNote.FEEDBACK_ADDRESS` | `"https://beyond-compounding.com/api/feedback"` | Where Send feedback posts what the player wrote (Jerus's site, beyond-compounding.com; a 404 or 405 until it is live is "could not send"). |
| 37 | `LaunchNote.FEEDBACK_TIMEOUT_MS` | `10_000` | How long Send waits to reach the address, and then for its answer, before it says it could not send (ms). |
| 40 | `LaunchNote.FEEDBACK_TEXT_MAX` | `4_000` | The most a player's feedback may run to, in characters. |
| 43 | `LaunchNote.FEEDBACK_CONTACT_MAX` | `200` | The most the optional contact may run to, in characters. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 26 | 52 | **type** `public final class LaunchNote` | The launch note: what a player is told each time the game starts, while it is a free demo (LN1), and where Send feedback posts what they write. |
| 28 | 1 | `private LaunchNote()` |  |
| 46 | 3 | `public static String title()` | The note's heading. |
| 55 | 7 | `public static List<String> paragraphs()` | The note's paragraphs, in order: the whole game free until the paid release in late January 2027, after it the free demo stopping at 1950, and the saves carrying over; until then, old saves that may not load and bugs;... |
| 64 | 3 | `public static boolean shows(boolean on, boolean launched)` | Whether a window opens on the note: the switch on, and the window the player's own launch made. |
| 69 | 3 | `public static String whatGoes()` | What the feedback box says goes with the words, under its heading. |
| 74 | 3 | `public static String contactPrompt()` | The contact field's words. |

