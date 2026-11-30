<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-KTO1-Cthfud8M -->
<!-- readiness: provisional -->
## changelog
### {next} — KTO1, a harness out of memory ends at once — 2026-11-30, ready, see docs/queue/KTO1-notes.md
On 2026-11-30 KeptTimingCheck's FX thread outlived its OutOfMemoryError and hung to AllChecks' 1,740 s limit, and so did three of
the six runs of its timing pair. Each harness JVM now has `-XX:+ExitOnOutOfMemoryError`; `AllChecks` reads the JVM's one line as
a red of its own, which a known red before it would have covered (KnownRedsCheck section 9). `tools/nightly-timing.sh` stops a
pair at its first incomplete side, says which, never judges it OK or SLOWER, and goes on; the night's own such run counts too.
With it, CRL1: the Credits page has "The icons", Lucide's licence in full (ISC, and Feather's part, MIT), in the jar and beside
the exe (`legal/lucide/LICENSE`), pinned, and a build without it stops (`CreditsCheck` section 12); 87 of the 89 Lucide outlines
in `ui/Icons` are its 1.84.0's. Three credits of the nations' data were mended; what else is owed is CRL2. docs/queue/CRL1-notes.md.
With it, SW1: "No building the city could staff would move it now" (OA1, two years at 40% water) was never the staff: the works
was on site, the outcome AHEAD given NOTHING's words. The inbox's line now says the works on site and the months to the first
opening, or the water spent, posts nobody fills, or no order due. Words only: ZERO_HOT 6, 9 and 15 byte for byte;
WaterStaffCheck (new). What keeps the water short: SW2, SW3. docs/queue/SW1-notes.md.
## queued
| CRL2 | The data credits left open: Statistics Canada's historical tables (11-516-X: the code says Open Licence, `docs/studies/licences.md` says "unclear: no"; settle it, then credit or replace them in `consumption.json`, `ArrivalMix`, `WageLadder`, `CausesOfDeath` and `Sickness`), the IMF's COFER shares in `ForeignAccounts` (ruled "no"), the ECB's rates in `WorldMoneys` and the Bank of Canada's card rate in `Bank` (credit and a notice), and an entry for the single modern figures | docs/queue/CRL1-notes.md 4 |
| SW2 | The water works first on the city's own crews while water is short (SW1's finding, the cause of the two years): the works takes 12 to 52 months because it gets 17-27% of the builders (0.9.205 ZERO_HOT seed 6: 1,450-2,540 of 8,500-9,290 points a month, 4,845 of 44,000 owed at m402; 0.9.199 seed 15: 103-236 of 595-1,124, 345 months quoted, the city's own roads taking the rest; 0.9.229 seed 6: 1,173-1,600 of about 5,000, three Lime Kilns about 3,300). The shape of DEATH CARE FIRST WHILE THE DEAD WAIT (T1-B, Jerus's pick), for water short today, on the city's own crews; weigh the wires, the power and the roads it would starve (strict first), say what each share is on the three seeds, and whether a share rather than a first is what holds | [SW1 notes 1 and 7](docs/queue/SW1-notes.md) |
| SW3 | HW1's first-works threshold read at the works' opening: a first Water Treatment Plant (60,000 units) is ordered at 18,000 units of demand while the founding wells give 8,000, so a town is at 44% served before it may order and the builders' months come after (0.9.229 ZERO_HOT seeds 9 and 15: 89 and 74 months short, no line, `warranted` false). Recommended: read the demand grown to the works' quoted opening, the threshold (30%) as it is; no change to FIRST_WORK_SHARE without Jerus | [SW1 notes 1 and 7](docs/queue/SW1-notes.md) |
