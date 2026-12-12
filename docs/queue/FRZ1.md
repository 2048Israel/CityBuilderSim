# FRZ1: the game never waits on its console; the old monthly report leaves it; the sound on his real path

Jerus, 2026-12-11, after playing 0.9.317 from NetBeans (desk chat, 22:52):
"wtf the game is slower than ever, i click a few stuff and barely can play a
few months before its gets stuck"; on the monthly CITY FINANCIAL REPORT
pasted from the console, "why is that even therer?"; on the sound, "sounds
died after a few clicks", "no sounds in menu". Urgent, at the top of the
queue.

## What the desk chat measured (read-only, 22:28-22:52)

- Windows logged java.exe "Application Hang" at 22:28:16 and 22:36:13, and
  no other in 14 days.
- The second frozen game's log (log-previous.txt) ends in the middle of the
  monthly report, after "Debt Interest Payments", at 22:35:11: the next
  println never returned.
- Four of four thread dumps, taken while months ran, had the JavaFX thread
  inside System.out.println (FileOutputStream.writeBytes). Two were in
  TeeStream's console half (GameLog.java:333) and two in its file half
  (:334 -> Sink.write:245). The callers were printStartOfMonth,
  printCityStats, printEndOfTurn and advanceConstruction. The screen thread
  used about 0.1 of a core in that stretch.
- NetBeans' Maven (Exec Stream Pumper) was itself blocked writing to
  NetBeans in 2 of 6 dumps. The chain is game -> Maven -> NetBeans' Output
  window: when NetBeans stops reading, the pipe fills and the game's screen
  thread waits.
- Not RAM, and not the sound. The same AudioClip code, with 41 printed lines
  a "month" and a reader that keeps up, ran 671 months and 337 clicks with a
  worst frame gap of 24 ms. The log file alone costs 0.3 ms a month.
- The exe has no console, so players should not meet this freeze. It was not
  tested on the exe.

## What it must do

1. No monthly report on the console: printStartOfMonth's three rules,
   printCityStats, the interest-rate line, printEndOfTurn, the materials
   lines, "Automatic building", the finished-construction lines. It is the
   old text interface from before JavaFX. Keep in the log only what a bug
   report needs: the start header, failures, the Sound and Autosave lines,
   perhaps one short line a month. First find who reads those lines:
   docs/month-order.md, the harnesses that grep stdout, Send feedback.
2. The console half of TeeStream can never block the game. It gets its own
   daemon thread and a bounded queue that drops lines when nobody reads. The
   file half stays synchronous, so a crash keeps its tail. A harness: a
   console stream that never returns, and the game's thread still runs on.
3. The sound on his real paths, the NetBeans run and the exe. The desk chat
   could not make clicks die: 30 of 30 clicks reached Windows' output in full
   by loopback capture, and the freeze itself silences everything, so it may
   be the whole cause. "No sounds in menu" is still open: menuButton() makes
   Buttons, so the press filter should click. Prove a click in the main menu
   of the running game, and look at whether a 45 ms click is too short or
   too quiet for a sleeping audio device.

## What must hold

- A harness section for each of 1-3, with labels that read as sentences: the
  report is gone from the console and the log keeps what a bug report needs;
  a blocked console never stalls the game's thread; a menu press clicks.
- The model's numbers are untouched; say so with the playtest's trace. No
  saved field. Versioned.
- Scratch only for any run of the game or the exe: APPDATA and user.home on a
  temp folder, never slots 1-9, never Jerus's saves.
- Not this batch's: the manual.
