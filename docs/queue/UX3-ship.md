<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX3-NHwirbAE -->
<!-- readiness: provisional -->
## changelog
### {next} — UX3, the alert row — 2026-11-30, ready, see docs/queue/UX3-notes.md
Every condition the game warns of is one mark under the top strip, beside the panel (UX1, mockup 7; Jerus: "appear on the
top and you can click to open or right click to make disappear"). A new model, Alerts, holds 38 kinds, one mark each, read
from the getters the old warnings read: the kind's icon on red or amber, a count where it stands for several, bad first, the
newest first, eight and then "+N". Pointing tells what it is; a left click opens it in the 560 px panel (its figures, its
last two years against the steps it worsens by, what to do, "Dismiss until it worsens"), the first page in UX2's panel; a
right click puts it away, with an Undo. A dismissed alert is back when it worsens a step, turns bad, or still holds twelve
months on; it leaves by itself when its condition clears. The dismissed are saved, no format bump. The inbox keeps letters
and each alert's story. Gone: the Needs you chip, its drawer and pin, the toasts' [!] cards, the bank's card on its 16 pages,
Trade's four. A month makes no node of the row and moves no page; AlertsCheck (new) and FrameCheck 14 hold the rules.
