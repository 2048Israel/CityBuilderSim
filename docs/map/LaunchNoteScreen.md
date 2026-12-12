# LaunchNoteScreen.java - 68 lines · 2 methods · 2 constants · interface

`ham/citybuildersim/ui/LaunchNoteScreen.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The launch note (LN1): the first screen of a player's window while LaunchNote.SHOWN, over the title's
> backdrop, with OK to the main menu and Send feedback to the box. Its words are LaunchNote's.
> 
> WHY A SCREEN AND NOT A DIALOG. A modal that waited at launch would hold every bench that starts the
> window; a game menu (UserInterface.GAME_MENUS) holds nothing: the window is up and drawn, the note is
> only what it shows first, and Esc goes to the menu as from any game menu. It is drawn only for the
> window JavaFX makes at a player's launch (UserInterface.opening()), never for a bench's.

**Uses:** [Palette](Palette.md) (4), [UserInterface](UserInterface.md) (2), [LaunchNote](LaunchNote.md) (2), [FeedbackScreen](FeedbackScreen.md) (2)

**Used by (5):** [DemoEndScreen](DemoEndScreen.md), [FeedbackScreen](FeedbackScreen.md), [FirstHourBench](FirstHourBench.md), [LaunchNoteBench](LaunchNoteBench.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 24 | `LaunchNoteScreen.SCREEN` | `"showLaunchNote"` | This screen's name for clearMenu(), isGameMenu() and coldMenu(). |
| 27 | `LaunchNoteScreen.WORDS` | `520` | How wide the note's words run, so a line reads in one look at 1536 wide and at 1920. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 29 | `private final UserInterface ui` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 48 | **type** `final class LaunchNoteScreen` | The launch note (LN1): the first screen of a player's window while LaunchNote.SHOWN, over the title's backdrop, with OK to the main menu and Send feedback to the box. |
| 31 | 3 | `LaunchNoteScreen(UserInterface ui)` |  |
| 36 | 32 | `void show()` | The note drawn: its heading, its paragraphs, then Send feedback and OK, OK the one Enter presses. |

