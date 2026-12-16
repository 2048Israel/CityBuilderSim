<!-- readiness: provisional -->
## changelog
### {next} — SIGN1, a signed Windows build — 2026-12-16, ready, see docs/queue/SIGN1-notes.md
JavaFX's DLLs now ship inside the game's runtime: Build EXE.bat links JavaFX
from OpenJFX's pinned jmods, so nothing unpacks into .openjfx\cache at the
first start (main's build wrote 55 DLLs there), and the window shows about a
second sooner on the laptop. The image grows from 586.3 to 605.9 MB, the zip
from 510.7 to 516.8 MB. The build signs every unsigned exe and dll with Azure
Artifact Signing through signtool, its settings in a file outside the
repository; without that file it prints one skipped line and goes on. A check
after it lists every exe and dll without a signature and stops a build that
should have signed them: 12 of 127 today, the launcher and JavaFX's own DLLs.
