<!-- gate-run: C:/Users/Jerus/AppData/Local/Temp/cbs-gate-XC1-S-DCgSaayN -->
<!-- readiness: provisional -->
<!-- Publication: untagged (--no-tag). Non-.md additions: docs/studies/wealth/xc1.py and docs/studies/wealth/out/xc1.txt. No new Queued rows; the existing XC1 brief is docs/studies/spec-xc1.md#xc1s-implementation-brief. -->
## changelog
### XC1-S — the currency's balance pull, studied again — 2026-12-10, ready, see docs/queue/XC1-S-notes.md
XC1's study reruns twelve matched 2,400-month cities and a paired power-cost
control on a fixed source/data snapshot. The old pull has 8.68 times the
existing level's steady response; it recovers but severely stunts growth.
The study proposes unclamping the existing level, preserving its weight
and speed, with the PWP1/HDY1 power-calibration and MPL1 map admission
conditions kept explicit. Every monetary/quantity identity and reload
passes; prototype calibration/map reds remain visible. No game code changes.
