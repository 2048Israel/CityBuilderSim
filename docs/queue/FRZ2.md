# FRZ2: the console can never stall the game; a click in the menu, proved on his real paths

The two items cut out of FRZ1 on Jerus's word (2026-12-11 23:01, "check
original 26 files ... require no suite"), when FRZ1 narrowed to the old
monthly report alone. The background is in docs/queue/FRZ1.md: 0.9.317
froze twice from NetBeans, with the JavaFX thread blocked in
System.out.println, through TeeStream's console half, Maven, and NetBeans'
Output window.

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

## What must hold

- A harness section for each, with labels that read as sentences.
- The model is untouched. No saved field. Versioned. A stranger's review
  for the threading.
- Any run of the game or the exe on scratch only: APPDATA and user.home on a
  temp folder, never slots 1-9, never Jerus's saves.
- Not this batch's: the manual.
