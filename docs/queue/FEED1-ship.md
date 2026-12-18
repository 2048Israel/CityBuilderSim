<!-- readiness: provisional -->
## changelog
### FEED1 — the horse feed a tractor farm still loses — 2026-12-18, ready, see docs/queue/FEED1-notes.md
Step 0 found that R6e-CAPTIVE no longer reproduces on main (0.9.359, `15c8d0293`): R1g (`47ae0d63f`, 0.9.206, 2026-11-24, two days after R6e queued it) already added `} else o.captive = 0;` to both `Sector.produceFlow` and `Sector.produceStock` with `Village1900Check.lastHorse`. Verified empirically on main with R6e's Mixed Farm fixture, a live `nextMonth()` SCH1 tractor refit (months 212–214), and `loadGameSave`: once `horseShare` reaches 0, `Output.captive` clears to 0 and fresh crops equal gross with zero lost feed. No code or model change was needed; trace untouched.
