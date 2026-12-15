# GLB1-A — A globe for the main screen

## Before building (main 4ac5de891, TOUR2)

In a scratch FirstHourBench at 1920 × 1080 with no slots the first row was
Start with the tutorial. I founded Ashbourne at 44.65 N 63.6 W and saved the
autosave, then Vila Clara at 41.15 N 8.61 W in scratch slot 10. Month 1,
0 people, format 68. The JSON had earthLat. SaveHeader had zero Earth fields.
Neither name was a pin. Continue loaded Ashbourne. Esc's last three rows
were Record this city: off, Replay a recording and Quit. There was no Resume
or Main menu. The clean --fast compiled, 0 firm Stale findings.

### Turning the globe

FoundingScreen.Globe.redraw uses GlobePicture.view, at this distance
GlobePicture.frame. I timed that CPU draw on the laptop with earth-2,
4 arcminute texture, GlobeFrame.mostKmPx(), 30° N, 2° longitude each frame,
20 warmups then 60 frames per size. These are ms/frame, median / p90, before
the FX upload. The four-worker run on the same machine approximates a smaller
CPU, not a measurement on a second machine.

| pixels | 20 workers | 4 workers |
| --- | --- | --- |
| 560 × 270 | 1.96 / 2.34 | 7.02 / 11.34 |
| 1920 × 1080 | 21.29 / 27.05 | 44.37 / 55.67 |
| 960 × 540 | 6.09 / 6.83 | 19.39 / 26.51 |
| 640 × 360 | 9.55 / 17.77 | 4.82 / 5.47 |
| 480 × 270 | 5.23 / 11.54 | 3.57 / 4.95 |

★ Draw fewer pixels while turning. Even before lighting and upload a full
frame at 1080p can take longer than 1/30 s. Keep the pins at display resolution.
