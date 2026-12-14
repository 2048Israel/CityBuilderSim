# HA1-CLOCK — the month that autosaves

## The clock we have to meet

SPD1 keeps SaveWriter.CLOCK_MS at 25 ms. The earlier proposal for a
margin in HA1 is withdrawn. SaveSlotCheck.clockCost starts from a played
city and extends its history through HistorySave.appendMonth to the full
6,000 months. It advances the test clock past the floor and times the
whole step that owes an autosave. It waits for the writer outside that
interval and checks that it wrote exactly one autosave for the right
month, including both warm-ups. The five measured steps set the median.
The other months provide context. They run at different calendar dates.

[GB2](GB2-notes.md) recorded 17.2 ms on the quiet box. The later
[UX23 controls](UX23/timing-controls.txt) measured 34.408 ms on main and
34.1655 ms on the branch, with plain months at 20.1 and 20.5 ms. Those
measurements held the save code fixed between the two trees. They do
not establish which part of a due month grew. We started from 657ebdf45
on 2026-12-13. The unchanged fast build passed with zero firm Stale
findings and 262 soft ones.
