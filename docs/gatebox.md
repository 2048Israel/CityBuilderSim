# The gate box

`gatebox` is the quiet Ryzen box beside the laptop. The gate runs on it (GB1), and so
do the nightly (GB2), behind both builders' ensembles (GB3), and behind all of them
builders' checks (GB7). This note says what the box is, what its first night measured
(2026-11-19/20), and what that means for how many jobs to run on it at once. Jerus
asked for it on record (2026-11-20: "if other sessions ask its there").

## The machine

- **CPU:** Ryzen 7 9850X3D, 8 cores and 16 threads; cpuN and cpuN+8 are one core's
  two threads. It boosts to 5.65 GHz.
- **Memory and disk:** 32 GB DDR5-6000 (EXPO) and a 1 TB WD_Black SN7100 NVMe.
- **System:** Ubuntu Server 26.04.1, on Wi-Fi at `192.168.0.16`, also
  `gatebox.local`. The laptop's key logs in as `jerus`; sudo is Jerus's alone.
- **Tuning:** `cpu-perf.service` sets the governor and EPP to `performance` with
  boost on at each boot. `cpu-perf run N cmd` pins a command to the N fastest cores
  (0, 2, 5, 3, 1, 4, 7, 6).
- **The gate's own folders:** `~/cbs/main`, `~/cbs/runs`, `~/cbs/tools`, and
  Temurin in `~/cbs/jdk`. See `docs/queue/GB1-notes.md`.
- **The display (GB5):** none. Gates and nights draw the display harnesses on
  JavaFX's Monocle (pom.xml, headless, in software), which needs Pango's text layout:
  `sudo apt install libpangoft2-1.0-0`. Without it every display harness fails, and
  the run says so in one line. See `docs/queue/GB5-notes.md`.
- **A harness's JVM (GCL1):** on JDK 21 AllChecks adds `-XX:+UnlockDiagnosticVMOptions
  -XX:GCLockerRetryAllocationCount=100` (diagnostic, the unlock first). G1's default 2 called
  the heap full while Pisces held JNI critical regions on Monocle ("Retried waiting for
  GCLocker too often": three lost dry runs); JDK 22's G1 pins regions instead (JEP 423).
  See `docs/queue/GCL1-notes.md`.

## The soak: 7 hours, every test passed

| test (stress-ng `--verify`) | length | result |
|---|---|---|
| CPU and memory mixed | 2.5 h | 0 failures |
| memory, every pattern | 2.5 h | 0 failures |
| all 16 threads, heaviest load | 2 h | 0 failures |

- **Errors:** no machine-check, memory or NVMe errors, and no reboot.
- **Wi-Fi:** no drop all night, at -60 dBm and about 600 Mbit/s.
- **Heat:** the hottest was 83.8 °C, in brief spikes (about 65 °C typical). Full
  load held 75 °C steady for 2 h, and the 95 °C guard never came near.
- **Speed:** the same after the heat soak as before it.

## One job alone

A single-threaded Java bench (the box's `~/overnight`, serial GC, 256 MB heap)
gives these medians:

- **Cores:** cores 0 and 2 take 28.3 ms at 5.63 GHz. The slowest, 6 and 7, take
  29.0 ms at 5.52 GHz. That is about 3% from best to worst, so any core will do.
- **Repeat runs:** they vary by about 1%.
- **Neighbours:** what other load costs the bench on cpu0:

| running beside it | time | cost |
|---|---|---|
| nothing | 28.3 ms | |
| the other 7 cores busy | 29.3-30.7 ms | +5% |
| its own core's other thread (cpu8) busy | 36.6-37.4 ms | +30% |
| all 15 other threads busy | 38.4-38.9 ms | +37% |

## Many jobs at once: each one slower, all of them sooner

N copies of the bench started together, three rounds each:

| at once | each job | the whole lot | per job |
|---|---|---|---|
| 1 | 28.4 ms | 5.6 s | 5.6 s |
| 8, one per core | 29.9 ms (+5%) | 6.0 s | 0.75 s |
| 16, every thread | 40.5 ms (+43%) | 8.3 s | 0.52 s |

At 16, each job runs about 40% slower, yet the 16 finish in 8.3 s, where two rounds
of 8 take 12.0 s. That is about 30% sooner. The reason is that a core's two threads
share it: each runs at about 70% of the core's speed, but together they do about 1.4
cores' work (2 x 28.4 / 40.5). The cycles one thread leaves idle while it waits on
memory go to the other. So:

- **A job someone waits on**, such as a gate or a timing run: at most 8 at once, one
  per core, and never two on one core's threads. A run judged on time wants the box
  otherwise quiet, which is why the nightly holds the box whole.
- **A pile of independent jobs where only the last one's end matters**, such as an
  ensemble's runs or a suite's harnesses: fill all 16 threads, and the lot ends about
  30% sooner. Anywhere from 9 to 16 jobs, 16 at once still beats two rounds.
- **Pinning** hardly matters when many run, because Linux spreads them as well as
  `taskset` does. 8 unpinned took 6.0-6.1 s against 6.0 s pinned; 16 unpinned took
  8.2-8.5 s against 8.2-8.7 s pinned. For one job timed alone, pin it with
  `cpu-perf run 2`.

The bench is small, single-threaded and fits in cache. Harnesses with bigger heaps
and threads of their own share memory bandwidth and the 96 MB L3, so they may gain
less from the second thread. Real work measured so far:

- **The full suite:** 9 m 44 s on the box (GB1). The suite's CPU guard holds new
  harness starts while CPU is above 80%. On the laptop it took about 55 min (BO1-S's
  laptop gate, 54 m 28 s). BO1-S's gate on the box, with its 9 nightly picks, took
  12 m 25 s.
- **An ensemble's 80 runs**, 8 at once: 17.5 min against 116 min on the laptop
  (GB3, measured on its branch). At 16 at once, 16 ZERO_SLACK seeds took 310 s a run
  against 198 s at 8: 28% more runs an hour, but each run 57% longer, and a gate that
  comes waits for the runs started, so GB3 plays 8.
- **Not yet measured:** whether the suite does better at 16 than at 8 on the box.
  Today the 80% guard decides it.

## A builder's check (GB7)

`./batch-check.sh Name ...`, `--pick` and the bare suite run there while it is free;
the compile, the pick, the maps, Stale and the tree stay on the laptop, as do `--fast`,
`--timing` and `--judge`, and everything with `--here`. What a builder should know:

- **The tree goes as it stands**, committed or not, untracked files too and ignored
  ones not, as a commit on nobody's branch; nothing is pushed. The exit codes, the
  `[known]` and `[NEW]` tags and the logs in `target/checks/` are as here, and a line
  `box` says where it ran and, when not there, why.
- **The box's answer counts**, as the gate judges there. Display harnesses draw on
  Monocle, where the laptop may open a window, and a played path can differ from the
  laptop's in the last digit (another CPU's maths): a red on one machine alone is
  looked into on the box.
- **Free means nothing of the box's own there** (Jerus, 2026-11-29: "preserving for
  gates and ensembles aka when its free its available or if something going in next
  5-10 minutes then no"): no gate, dry run, night or ensemble runs, waits or is
  reserved. `bash tools/check-box.sh --reserve ID [MINUTES]` (10) reserves it for one
  that is due, batch ID's own checks excepted; `--release ID` ends that, and it ends by
  itself. With `now` after the minutes (a quiet slot for timing readings) it stops the
  checks that run, too. One that comes anyway stops the check within seconds and waits
  for nothing: a check holds no lock of theirs, and a main commit the box has not yet
  goes into the check's own clone, in 2 minutes or not at all. The check runs again,
  whole, on the laptop or on whichever frees first.
- **On the laptop, as a hand run does:** one harness JVM at a time, each asked for just
  before it starts (`check-box.sh --admit`): under 85% committed and no gate or dry run
  there (`docs/contract.md`, section 4), `gate.sh` seen from its first line. A harness
  that runs already when a gate starts there (the box is down) plays to its end beside
  it: the gate does not wait, and its AllChecks holds its further JVMs while commit, RAM
  or CPU is short, as beside anything else there (MG1). `--here` and a machine with no box asked of it
  run as before, three at a time under AllChecks' own guard.
- **Three run at once** (`SLOTS`), each a pool of three like a gate's. Nine middle
  harnesses (266 s of them in a gate) took 152 s alone, 199 s each for two checks at once, 256 for
  three, 346 for four and 407 for five: 152, 99, 85, 86 and 81 s a check, so past three
  each only waits longer. Five left 8 GB of memory free with 24.3 GB committed, of the
  box's 24.
- **A harness gets an hour there** (two on the laptop) instead of the gate's 1,740 s,
  so KeptCheck, LongPlaytest and CentralBankCheck are named like any other.
- **A run too short for the trip stays.** The trip is 15 s (the clone, a compile, the
  logs home) and the laptop takes three to four times the box's seconds, so under 5 of
  the box's (`SHORT`) the laptop is sooner: BuildingDataCheck took 3 s against 15,
  KnownRedsCheck 21-24 s against 19. What the box took last time is in
  `~/.cbs-check-times.tsv`; a harness it has not timed goes there.
- **A stopped caller or a dropped connection stops the run**, and its folder goes,
  scratch and all: `~/cbs/runs/check-ID.XXXXXX`, made new for it, with its process in
  `pid`; nothing is unpacked into, served from or removed at any other path. A box that does not answer: the laptop, said, and one mail to
  `jerus` an outage.

## Looking at the box (GB8)

`bash tools/check-box.sh --status` is the look: one read-only ssh, in at most eight lines what runs
there (gate, dry run, night, ensemble, each with its start and how long), the checks and their
slots, what is reserved, and whether a new check would start. It opens, reserves and removes nothing.
A job is counted as `heavy()` counts it, so the shell that is fetching before it becomes a serve shows as
"(opening)"; "since" is the serve's own start, so a gate or night that waits for the box's lock counts from then.
`gate.sh` and `gate-box.sh` take a batch's id first (`tools/gate-id.sh`: its branch on origin, or its
`docs/queue/ID-ship.md`) and refuse every other word before anything is opened here or there: a
word taken for an id opened a run on the box, which counts as a gate to every check and ensemble
(`--help`, `status`, `--status`, four times on 2026-11-30). `--help` on the three prints the usage.

## When it drops off

2026-12-10, from its journal (desk-chat): at 06:57:07, under an ensemble's
load, the CPU reset itself. The next boot says "Previous system reset reason
[0x00800800]: internal CPU shutdown event occurred". There was no shutdown in
the log and no saved machine-check; it was the first in 20 days of uptime, and
the box rebooted by itself 25 s later. The Wi-Fi card (Qualcomm ath12k, PCI
0b:00.0) did not come back: that boot found no card on the PCIe bus ("pci
0000:03:00.0: retraining failed"), so netplan-wpa-wlp11s0 failed on its
dependency at 90 s and was never retried. The box sat up but unreachable for
3 h 15 m, and R3b-R's 80 died at 14 of 80.

- **After a crash, unplug it at the wall for 30 s.** The power button is not
  enough: a restart by the button left the card off the bus again.
- The BIOS is said to power the box on when power returns (Jerus; not verified,
  which needs a screen).
- From the laptop it looks like this: ssh to port 22 times out, and ping says
  "Destination host unreachable" while the laptop's internet works. The
  orchestrator phone-mails Jerus once and keeps the lanes building. A gate or
  dry run that cannot wait falls back to the laptop (`tools/gate-box.sh`); set
  `CBS_GATE_HOST=` to run it here without the urgent "cannot be reached" mail.
  An ensemble does not fall back: it resumes on the box under the same label.
- **Count the recurrences.** A second "internal CPU shutdown" makes it a
  stability question (EXPO memory or the BIOS), for Jerus. Count: 1
  (2026-12-10 06:57, under an 80).

**The Wi-Fi watchdog** (since 2026-12-10 10:59; Jerus: "if 1h without wifi
then it reboots"): `/usr/local/sbin/wifi-watchdog`, run by
`wifi-watchdog.service`, enabled at boot. Its source and installer are in
`~/wifi-watchdog` on the box, and its log is `journalctl -t wifi-watchdog`.
It checks the router once a minute and, when the router stops answering:

- at 5 min, and again at 15, restarts the Wi-Fi. If the card is missing, as on
  12-10, it re-plugs it in software (removes PCIe port 0000:03:0b.0, then
  rescans);
- at 60 min, reboots, at most once an hour;
- after 3 reboots in a row with no network, waits 6 h between reboots.

What it means here: a router outage longer than an hour reboots the box and
kills whatever ran there (a night, an ensemble, a gate). A box that comes back
by itself after an hour has most likely been through it, and its log says
which step worked. A card that does not come back even after the reboot still
needs the 30 s unplug at the wall.

## Where the figures are

They are on the box in `~/overnight`, not in the repository: `run.log`, `temps.log`,
`bench.log`, `para.sh` and `para.log` (the many-at-once rounds), each phase's log,
`kernel-errors.log` and `wifi-events.log`.
