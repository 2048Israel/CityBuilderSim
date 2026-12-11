# FeedbackScreen.java - 184 lines · 13 methods · 2 constants · interface

`ham/citybuildersim/ui/FeedbackScreen.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Send feedback's box (LN1): what the player writes, a contact if they want a reply, and Send, which posts
> it through Feedback.sendLater and says what came of it. A game menu like Settings: over the backdrop
> with no city open, in the middle column in one; reached from the launch note and from the main menu.
> 
> WHY THE WORDS ARE KEPT HERE. A send that fails keeps them, so they can be sent again or copied (the
> brief); and Esc opens the main menu from anywhere, typing or not, so the box keeps what was typed
> until it is sent rather than lose a paragraph to one key. Nothing is written to disk.

**Uses:** [Palette](Palette.md) (11), [LaunchNoteScreen](LaunchNoteScreen.md) (7), [LaunchNote](LaunchNote.md) (5), [Feedback](Feedback.md) (4), [UserInterface](UserInterface.md) (2)

**Used by (3):** [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteScreen](LaunchNoteScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 177 | · what LaunchNoteBench reads |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `FeedbackScreen.SCREEN` | `"showFeedbackMenu"` | This screen's name for clearMenu(), isGameMenu() and coldMenu(). |
| 32 | `FeedbackScreen.ROWS` | `9` | How many lines of the text box show before it scrolls. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `private final UserInterface ui` |  |
| 37 | `private String draft` | What the player has typed and what the last send said: kept across draws, cleared by a send that is stored. |
| 38 | `private boolean sending, saidSent` |  |
| 41 | `private TextArea area` | The nodes of the box on show, so an answer arriving later writes into them. |
| 42 | `private TextField contactField` |  |
| 43 | `private Label status, count` |  |
| 44 | `private Button send` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 26 | 159 | **type** `final class FeedbackScreen` | Send feedback's box (LN1): what the player writes, a contact if they want a reply, and Send, which posts it through Feedback.sendLater and says what came of it. |
| 46 | 3 | `FeedbackScreen(UserInterface ui)` |  |
| 51 | 57 | `void show()` | The box drawn: the heading, what goes, the words, the contact, Send and Back, and what the last send said. |
| 110 | 8 | `private void send()` | Send pressed: the words posted on Feedback's own thread, the box waiting, the answer put on this thread when it comes. |
| 120 | 12 | `private void answered(Feedback.Answer a)` | A send's answer: stored clears the box and thanks; anything else keeps the words and says why. |
| 134 | 9 | `private void refresh()` | The count, the status and Send's state, as the words and the last send leave them. |
| 145 | 12 | `static TextFormatter<String> limit(int max)` | A text box held to so many characters: a paste past it keeps what fits. |
| 159 | 7 | `static Button loudButton(String words)` | The one button a screen of these leads with: OK, Send. |
| 168 | 8 | `static Button quietButton(String words)` | ...and the others: Back, Send feedback. |

### what LaunchNoteBench reads (lines 177-184)

| line | len | member | says |
|---:|---:|---|---|
| 179 | 1 | `TextArea area()` |  |
| 180 | 1 | `TextField contactField()` |  |
| 181 | 1 | `Label status()` |  |
| 182 | 1 | `Button sendButton()` |  |
| 183 | 1 | `boolean sending()` |  |

