<!-- readiness: provisional -->
## changelog
### {next} — FRZ2, the console off the game's thread, and the menu's clicks measured — 2026-12-12, ready, see docs/queue/FRZ2-notes.md
The console can no longer stop the game (FRZ1's freeze was a println on a full pipe). GameLog still writes its file on the caller's thread, and it hands the console's copy to a daemon thread of the console's own. That thread holds at most half a log's worth of lines: past that a line is dropped, said once in the file and once in the console. Jerus's "no sounds in menu" and "sounds died after a few clicks" were measured on his laptop from NetBeans and from the exe, both on scratch. Every press clicks in Windows' mix, about 265 ms late (JavaFX's AudioClip). His speakers' amplifiers sleep after a few seconds of quiet and take 1.3 s to wake, longer than any click lasts, so the click is unchanged; music will keep them awake. An audible window now loads every effect as it opens, so the first press no longer waits for the media natives (once 6.6 s on the busy laptop). SND1-M's two faults are mended ahead of its tracks. A full sound queue drops only effects, never the music's start, next track, volume or close. And a play's end moves the music on only while that play is still playing. RobustnessCheck and SoundCheck prove each.
## pending
## queued
## known-reds
## cost
rise: 0 yardsticks - how: the month is untouched. The diff's classes are GameLog (the console's copy of each line), ui/Sound, ui/SoundBench and three harnesses; no month code, no sector, no saved field.
content: 0 yardsticks - how: no new simulation.
suite: no harness added and nothing replaced. RobustnessCheck gains one section on fakes (5,500 lines printed to a file, two daemon threads) and SoundCheck six lines on three bare benches (a Sound and a fake speaker, no window), whose waits end when the sound thread drains: milliseconds. On the box, FRZ2's pick ran RobustnessCheck in 6.0 s and SoundCheck in 8.4 s (CPU-held at its start); SND1's full gate on main ran them in 7.7 s and 7.0 s; RobustnessCheck ran 2.8 to 8.2 s across the day's gates.
