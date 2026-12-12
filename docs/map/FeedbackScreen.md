# FeedbackScreen.java - 198 lines · 14 methods · 2 constants · interface

`ham/citybuildersim/ui/FeedbackScreen.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Send feedback's box (LN1): what the player writes, a contact if they want a reply, and Send, which posts
> it through Feedback.sendLater and says what came of it. A game menu like Settings: over the backdrop
> with no city open, in the middle column in one; reached from the launch note and from the main menu.
> 
> WHY THE WORDS ARE KEPT HERE. A send that fails keeps them, so they can be sent again or copied (the
> brief); and Esc opens the main menu from anywhere, typing or not, so the box keeps what was typed
> until it is sent rather than lose a paragraph to one key. Nothing is written to disk: the input log
> of a recorded city keeps no key pressed while the box is on show (InputRecorder, REV-LN1).
> 
> WHILE IT SENDS the words and the contact cannot be changed, and a stored answer clears only what still
> holds what was sent (REV-LN1: words typed after Send were cleared with the sent ones).

**Uses:** [Palette](Palette.md) (11), [LaunchNoteScreen](LaunchNoteScreen.md) (7), [LaunchNote](LaunchNote.md) (5), [Feedback](Feedback.md) (4), [UserInterface](UserInterface.md) (2)

**Used by (5):** [DemoEndScreen](DemoEndScreen.md), [InputRecorder](InputRecorder.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteScreen](LaunchNoteScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 188 | · what LaunchNoteBench reads |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `FeedbackScreen.SCREEN` | `"showFeedbackMenu"` | This screen's name for clearMenu(), isGameMenu() and coldMenu(). |
| 36 | `FeedbackScreen.ROWS` | `9` | How many lines of the text box show before it scrolls. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final UserInterface ui` |  |
| 41 | `private String draft` | What the player has typed and what the last send said: kept across draws, cleared by a send that is stored. |
| 42 | `private boolean sending, saidSent` |  |
| 45 | `private TextArea area` | The nodes of the box on show, so an answer arriving later writes into them. |
| 46 | `private TextField contactField` |  |
| 47 | `private Label status, count` |  |
| 48 | `private Button send` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 30 | 169 | **type** `final class FeedbackScreen` | Send feedback's box (LN1): what the player writes, a contact if they want a reply, and Send, which posts it through Feedback.sendLater and says what came of it. |
| 50 | 3 | `FeedbackScreen(UserInterface ui)` |  |
| 55 | 57 | `void show()` | The box drawn: the heading, what goes, the words, the contact, Send and Back, and what the last send said. |
| 114 | 9 | `private void send()` | Send pressed: the words posted on Feedback's own thread, the box waiting, the answer put on this thread when it comes. |
| 125 | 16 | `private void answered(Feedback.Answer a, String text, String who)` | A send's answer: stored clears what still holds what was sent, and thanks; anything else keeps the words and says why. |
| 143 | 11 | `private void refresh()` | The count, the status and Send's state, as the words and the last send leave them. |
| 156 | 12 | `static TextFormatter<String> limit(int max)` | A text box held to so many characters: a paste past it keeps what fits. |
| 170 | 7 | `static Button loudButton(String words)` | The one button a screen of these leads with: OK, Send. |
| 179 | 8 | `static Button quietButton(String words)` | ...and the others: Back, Send feedback. |

### what LaunchNoteBench reads (lines 188-198)

| line | len | member | says |
|---:|---:|---|---|
| 190 | 1 | `TextArea area()` |  |
| 191 | 1 | `TextField contactField()` |  |
| 192 | 1 | `Label status()` |  |
| 193 | 1 | `Button sendButton()` |  |
| 194 | 1 | `boolean sending()` |  |
| 197 | 1 | `static boolean unlogged(String screen)` | Whether a key pressed now is kept out of a recorded city's input log: while the box is on show (InputRecorder). |

