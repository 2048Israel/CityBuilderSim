# Civic Ledger

The game's name is Civic Ledger since batch BR1 (2026-10-27); the repository,
the exe and the save folder keep the old one, CityBuilderSim.

A macroeconomic city simulator in Java 21 and JavaFX. You lay out a city; the
economy underneath it is the game. An age pyramid decides the workforce, a
labour market prices it, twenty-five private sectors keep their own books and expand on
their own judgement, a commercial bank funds them and cannot lend below what its
own money costs it, a treasury borrows at a rate the market quotes it, and a
currency floats against a world that has its own prices and its own inflation.

Households eat thirteen separate foods, and what is in the basket is what their
income says it is: the share spent on food falls as they get richer and the
calories move off staples onto meat, fish and produce, which is Engel's law and
Bennett's rather than a dial anybody set. The shops buy those thirteen from the
city's own ovens and from the world, and the shelf is thirteen invoices.

Nothing in it is a headline number with a formula behind it. Every dollar that
leaves a pool arrives in another or crosses the border in a way the audit can
name, and a harness asserts that to the cent every month of a 333-year run.

**Status:** in development, headed for Steam. The build number is
`GameVersion.VERSION` and the save format `GameVersion.SAVE_FORMAT`; nothing
else in the tree states either, this file included.

**Information for prospective purchasers and users:** some rate calibrations use information obtained
from the [European Central Bank](https://www.ecb.europa.eu/) and the
[Bank of Canada](https://www.bankofcanada.ca/). The original information is available on those websites
free of charge. The game's simulated rates are its own calculations. The full sources, transformations
and notices are in the title screen's Credits page and [data attribution](tools/world/ATTRIBUTION.txt).

---

## Requirements

| | |
|---|---|
| JDK | 21 (jpackage, used by the Windows build, ships inside it) |
| JavaFX | 21 — pulled by Maven, no separate SDK install needed |
| Maven | 3.8+ (NetBeans bundles one) |
| Gson | 2.10.1 — pulled by Maven |

Developed in NetBeans on Windows. The game itself is plain Java and JavaFX and
has no Windows-only code; only `Build EXE.bat` is Windows-specific.

## Build and run

**In NetBeans:** right-click the project → **Clean and Build**, then run it.
That writes two jars into `target\`:

- `CityBuilderSim-1.0-SNAPSHOT.jar` — thin, needs the dependencies on the classpath
- `CityBuilderSim-1.0-SNAPSHOT-executable.jar` — shaded, everything bundled

`Play CityBuilderSim.bat` launches the shaded one. It calls `java` directly
rather than relying on a `.jar` file association, and it deliberately leaves a
console window open — the game prints its log there (the old month-by-month
report only with Settings' "Monthly reports" on, since FRZ1), and if
it fails to start the reason is in that window instead of vanishing with it.

**The real Earth** (0.7.121) is one file, `data\earth-1.bin`, about 53 MB, which
the game reads from the folder it runs in. It is not in git: it is the asset of
the GitHub release `earth-1`. `tools\earth\get-earth.bat` downloads it when it is
missing and checks it against `tools/earth/earth-1.sha256`. `Play
CityBuilderSim.bat` and `Build EXE.bat` call it first, and it can be
double-clicked. A run from NetBeans finds the file once it is there. Without the
file the game runs on the generated world.

**From the command line:**

```
mvn clean package
java -jar target/CityBuilderSim-1.0-SNAPSHOT-executable.jar
```

The entry point is `ham.citybuildersim.CityBuilderSim`, which is a plain class
that calls `launch()` rather than an `Application` subclass. That is not a style
choice: the JVM launcher checks whether the main class extends `Application` and
refuses to start it without `javafx.graphics` as a *module*. A launcher class
sidesteps the check, which is what lets the shaded jar run with JavaFX merely on
the classpath.

**Rebuild before judging a UI change.** The window title and the start screen
both read `GameVersion.title()`, so the fastest way to tell whether you are
looking at your own change is to check the version on screen against the source.
A build that predates the edit by two minutes looks exactly like a change that
did not work.

## The checks

`AllChecks` runs the lot, one JVM each — **every harness in
`AllChecks.HARNESSES` and the 2,400-month playtest** (the full 4,000 once a
night on main, `tools/nightly.sh`); where JavaFX is not on the classpath it
skips `BuildMenuCheck`, `KeptCheck`, `ChartFitCheck`, `ToastCheck` and `MoneyWordsCheck`. README states no
count of them (GT1: two batches that each added a harness both wrote it up by one).
`docs/harnesses.md` lists what each one asserts. In
NetBeans, right-click `AllChecks.java` → **Run File**. From a command line, with
the project's classpath assembled:

```
java -cp <classes>:<javafx jars>:<gson.jar> ham.citybuildersim.AllChecks
```

- `-q` suppresses each harness's own output and prints only the pass/fail line.
- `-f` prints only what failed: nothing for a harness that passed, and for one
  that failed its failing lines under their sections, each harness's whole
  output kept in `target/checks/NAME.log`. `batch-check.sh` runs it with the
  build, the maps and Stale, and with `--pick` only the harnesses that read
  what the branch changed (`tools/pick.sh` picks them from the diff against
  main; BP1, 2026-10-24); `Batch check.bat` is the same on Windows without
  `--pick`, the maps only with `--maps`.
- `--timing` runs only the harnesses that time something (`Timing.HARNESSES`):
  run nightly on main, alone and hard, by `tools/nightly.sh` on the gate box.
- `-Dcbs.timing=soft` skips sections whose only verdict is a clock (HA1).
  Mixed correctness sections keep their work and make timing soft: a timing figure over its budget says
  `SOFT`, with the figure and the budget, and is not counted; every other
  assertion is as it was. `AllChecks` hands it to each harness, and `-f` says
  how many went soft. The check scripts set it by themselves while another
  batch's JVM or the game is running, so two batches' suites run side by side
  (TM1, 2026-10-18); `TimingCheck` holds the mechanism.
- `-Dcbs.timing.tsv=FILE` makes every timing assertion append its figure,
  budget and unit to FILE (`batch-check.sh` names `target/checks/timing.tsv`),
  and the nightly confirms a slower figure against the preceding quiet night's
  commit with paired medians (`tools/timing-pair.awk`, GR1).
- Any other argument filters by substring: `AllChecks money` runs
  only harnesses whose names contain `money`.
- `--gate` runs the default gate tier plus any exactly named nightly harnesses;
  `--nightly` runs the 15 heavy harnesses listed once in `AllChecks.NIGHTLY`.
  `tools/pick.sh --nightly` names only direct picks, even beside an `ALL` fallback.
  The nightly runs the tier on main and reports merges since its last green run.
- Played-path premises use `Observation.reached`. A miss prints `OBSERVED`
  and names the dependent laws skipped. Reached laws retain their verdicts.
  `AllChecks --observations` selects these harnesses, combined with the tier
  by `--nightly --observations`. Nightly records each line's last hold and
  reports every miss with the intervening merges. A miss is informational.
- The exit status is the number of harnesses that failed, so a build script can
  read it.
- The display harnesses (`AllChecks.DISPLAY`: `KeptCheck` and eight more) start
  the JavaFX toolkit through `ui.FollowBench.startJavaFx` and lay pages out on
  scenes of their own. Where it cannot start, as in the cloud, each says so in one
  line and passes; on the gate box, which has no screen, they draw on Monocle and
  one that cannot start fails (GB5). Everything else on the screen is checked by
  opening the game.

**Run `AllChecks` on the tree as it landed - after a pull or a merge - not
before.** A batch has more than once landed in the Java and not in
`buildings.json`, and `BuildingDataCheck` exists to catch exactly that.

**The ensemble is not in the suite.** Sixteen seeds under five monetary
policies, 80 runs of up to 2,400 months, scored against the inflation
roadmap's criteria: `tools/ensemble/ensemble.sh <label>`, about twenty
minutes on the gate box, eight at a time, and nearly two hours on the laptop
(`tools/ensemble/README.md`). It runs only for a
batch whose playtest trace moves (EN1, 2026-10-20), once, on the batch's
final model, against the newest stored score in `docs/ensemble/`, and that
batch commits its own score there, under its id; `ship.sh` names it by the
version at the gate (BP1). `EnsembleCheck` keeps the driver
compiling against the tree and the stored score readable.

Three rules the harnesses are written to, and worth keeping:

1. **A fixture must cause the condition under test, not stand next to it.** The
   single most common way a check has quietly stopped testing anything.
2. **Assert against the model's own constants, never a literal.** A check pinned
   to `0.06` tests that nobody edited the harness.
3. **Count how often a new mechanic actually fires in a real run.** Out-migration
   once shipped fully tested and fired zero times in 4,002 months.

A fourth, learned the hard way: **never move a harness's premise to let a change
through.** If a check fails because the thing it asserts is no longer true, that
is the finding. Rewriting the assertion to match the new behaviour turns the
suite into a record of what the code does rather than what it should do.

## `buildings.json` — the balance file

Every building in the game is a row in `src/main/resources/buildings.json` —
139 of them: cash cost, construction points, materials,
maintenance, capacity, footprint in square feet, power and water draw, road load,
its job mix across the eleven job types, which sector owns it, and what it makes
and uses.

`BuildingCatalog` looks in two places, in this order:

1. `buildings.json` **in the working directory** — the copy you edit while tuning
2. `buildings.json` **inside the jar** — the shipped defaults

So a copy sitting next to the exe can be edited and the change is live on the
next launch: a balance pass with no rebuild, for you now and for modders later.
A broken edit costs the file, not the game.

**Ids are permanent.** Saves are keyed by them. Add a building by taking the
next id and bumping `nextId`; never renumber.

Money throughout the file is in thousands — a `cashCost` of `30` is $30,000.

## Where the game keeps its files

Not beside the exe, and not in the home folder: under the platform's application
data directory, because Steam Cloud syncs from a fixed set of known roots and a
bare home folder is not one of them.

| Platform | Location |
|---|---|
| Windows | `%APPDATA%\CityBuilderSim\` |
| macOS | `~/Library/Application Support/CityBuilderSim/` |
| Linux | `$XDG_DATA_HOME/CityBuilderSim/`, else `~/.local/share/CityBuilderSim/` |

Inside it: `saves/slot-01.json` … `slot-10.json` and `saves/autosave.json`, each
with a `-history.json` beside it carrying that slot's graphs and, once its city
map has been drawn, a `-map.bin` carrying the map (a stamp in the save says which
map file is its own; a missing or stale one only means the map is drawn again);
and `log.txt` with `log-previous.txt` behind it. Every `println` in the game already goes to the
log, because a logging system that needs a thousand edits does not get adopted —
and in a packaged build there is no console, so all of it used to go nowhere.

Saves are written to a temp file, the existing save is backed up, then the temp
file is atomically moved. The worst case is a stray temp file and a save one
autosave old.

**Until the game is published, old saves need not load** (Jerus, 2026-10-10).
Adding a field does not need a format bump — Gson leaves a missing key alone,
and a city saved before the field loads with it empty, which is correct for that
city. When an old save would be read *wrongly* rather than incompletely, bump
`GameVersion.SAVE_FORMAT` and raise `GameVersion.OLDEST_LOADABLE_FORMAT` to the
new format in the same change, so the old save is refused cleanly; no conversion
code is written for it. A save below that floor is refused the way one from a
newer build is: it is not loaded and its file is left exactly as it was, the slot
list marks it, and the load screen and the log say which build saved the city and
still opens it. Once the game is published, older saves must load again.

## Making the Windows build

`Build EXE.bat`, after a Clean and Build. It runs `jpackage` over the shaded jar
plus a trimmed Java runtime and writes `dist\CityBuilderSim\`, containing
`CityBuilderSim.exe`. That whole folder is the game — about 175 MB, carrying its
own Java runtime, so it runs on a machine with no Java installed at all, and the
real Earth in `data\` beside the exe. The build stops if it cannot get the Earth
(`tools\earth\get-earth.bat`). The script then zips the folder as
`dist\CityBuilderSim-<version>.zip`, which is the file to upload as a release,
before it starts the exe to try it.

The type is `app-image`, not an installer, deliberately: Steam does not want an
`.msi`, it wants the game's files and it does the installing. It also avoids
needing the WiX toolset.

The module list is not guesswork — `jdeps` was run against this exact jar.
`jdk.unsupported` matters more than it looks: Gson reaches for
`sun.misc.Unsafe`, and that module is not in the default `java.se` set.

To hand the folder to someone, zip it. Expect **SmartScreen** to block an
unsigned exe: *More info → Run anyway*.

## The source tree

```
src/main/java/ham/citybuildersim/     over 450 files
    CityBuilderSim.java               the launcher
    Game.java                         the month, and the seam every system meets at
    Motoring.java, LuxuryCounter.java, Offending.java, CityBasket.java
                                      four mechanics moved out of Game (2026-09-18); the month still calls them
    SimulationEngine.java             the order the month runs in
    ui/                               the window (UserInterface.java), one class per screen, the toolkit, the palette, the icons
    CityCalendar.java                 the date, and the days the clock runs through
    Sector.java                       the template every business extends
    Sectors.java                      the registry — the only list of them
    sectors/                          the twenty-five sector classes, the refinery's flow and spread planner,
                                      the materials chains' two bases (ProcessingSector, ExtractionSector), and
                                      Freight's Haulage and Ports divisions (Haulage, PortDivision)
    BondMarket.java, CorporateBond.java, OrderBook.java
                                      the businesses' bonds, and the order book they and the shares trade on
    tools/                            the index generators (see below); not part of the game
    *Check.java                       the harnesses
    AllChecks.java                    the runner
    LongPlaytest.java                 2,400 months at the gate, 4,000 nightly, audited every one
src/main/resources/buildings.json     the balance file
docs/                                 generated indexes of all of the above; the manual, the design
                                      studies (studies/), the queue's briefs (queue/) and the record's
                                      archive (notes/)
QUEUE.md                              the batches waiting to be done, in order
tools/earth/                          the pipeline that bakes the real Earth's data (Python, outside the game),
                                      and get-earth.bat, which fetches the baked file from the release earth-1
tools/deepseek/                       the DeepSeek coding agent a batch's Claude session hands a slice to
                                      (Python, outside the game); docs/deepseek.md says how
tools/ensemble/                       the 80-run ensemble: its driver, runner and scorer (EN1; not in the
                                      suite, see The checks), its stored scores in docs/ensemble/
data/earth-1.bin                      the real Earth's data itself, about 53 MB, beside the game and not in git;
                                      the game runs without it, and New city offers the generated world then
```

`docs/map/README.md` is the current, exact list: one row per file with its
size, what it is and how many files use it.

**Adding a sector** is one class extending `Sector`, one key constant, and one
line in `Sectors.KEYS`. A sector class is a declaration of about twenty lines —
what it makes, what it uses, what it stocks, and any hook it overrides.
`sectors/Mining.java` is the shortest mine and the shape to copy (on
`ExtractionSector`); `CementConcrete.java`, a works on `ProcessingSector`, is the
shortest of all, and `Materials.java` the shortest on `Sector` itself. Before the
template the sectors were five handlers in five shapes named by hand in about a
hundred places; the whole point of it is that the eighth costs an afternoon.
Fifteen have been added since, and each did.

**The order of `Sectors.KEYS` is load-bearing.** Equity's company index, the
households' share arrays and the audit's pool list all follow it, so a new
sector goes on the **end**, never in the middle, exactly like a `BuildingType`.

**The month is a sequence, not a set.** `SimulationEngine.simulateMonth()` and
`Game.nextMonth()` hold it, and most of the hard bugs in this project's history
have been a line that made it into one phase and not the other. The standing
rule that follows from it: **a flow cannot be reconstructed from the state a
month ended in**, which is why the save carries income statements, the VAT
ledger, inventory in units, wage history, loss streaks, plots consumed, last
month's household shapes and six months of prisoners.

**The interface is its own package, `ui/`, and the model never imports it.**
Everything JavaFX lives there; the launcher stays in the root package because
the jar's main class is named there. `UserInterface.java` is the window — the
header and its clock, the rail, the main menu, the panels, the dialogs — and
every tab is a class of its own beside it (`BankScreen`, `PolicyScreen`, ...,
and the Build tab's construction page, `ConstructionScreen`), with the figures and
pieces they share in `Money`, `Statement`, `Pieces` and `Levers`, and every
dial on the policy tab drawn by one class, `Ladder` (0.7.6). The split was
done on 2026-09-18; `splitting-the-interface.md` in the design notes says how.

**The month now arrives on a clock, not on a click.** `UserInterface` runs an
`AnimationTimer` at `SECONDS_PER_MONTH = 5.0` and a speed multiplier, paints the
day inside the month, and calls the same `nextMonth()` the button used to. Two
consequences for anything on screen: a panel is redrawn while the player is
still looking at it, so it draws through `ui/Kept` - the month set on the nodes
on show, never a fresh page, and the scroll left where it was (every rail
screen since KP7; the menu's own screens are still rebuilt and hold their
place); and the timer keeps running under whatever page is open —
only a pause, the menu's own screens and, since 0.7.22, an open dialog (Quit's,
or a confirmation's) stop it.

## Versioning

**The version is written in one place: `GameVersion.VERSION`.** The window
title, the start screen and every save read it through `GameVersion.title()`,
and `Build EXE.bat` pulls it out of the source with `findstr` so jpackage stamps
the exe with the same number and cannot disagree.

It used to be typed in both the Java and the batch file, with a comment asking
whoever changed one to remember the other. That is a hope rather than a
mechanism, and it went out of step the first time it mattered — 0.5.1 in the
source, 0.5.0 on the exe. If you change how the declaration is written, check
the parse: it matches the keywords through the equals sign, and expects a quoted
literal ending in a semicolon.

`GameVersion.SAVE_FORMAT` is a separate number and moves far more rarely — see
*Where the game keeps its files* above for when it has to.

## Documentation

The full model — every system, constant and measured figure, and the open
questions with what has actually been measured about each — is kept as a
separate living manual rather than in this file, so that a headline number
moving does not mean editing the README:

- **The manual:** https://claude.ai/artifact/BkBAN1RDiQTpCj79WPbpCp
  *(currently private to the author)* — and in this repository as
  [`docs/manual.md`](docs/manual.md), which GitHub renders, and
  `docs/manual.html`, the page itself, which opens from a clone. Both are
  generated from the published page at every publish by
  `tools.ManualToMarkdown`; do not edit them.
- Per-batch design notes and the running to-do list live alongside it, in
  the claude.ai project; the changelog is `docs/notes/changelog.md` since
  2026-10-20.
- **The queue** is in the repository: `QUEUE.md` at the root lists the batches
  waiting to be done, in order, a line and a link each (a brief with no other
  home is in `docs/queue/`). The design studies are in `docs/studies/`, and
  `docs/notes/` holds the part of the record that left the project.

**Inside the repository**, four documents are generated from the sources and
committed with them, so that anyone — and in practice any AI session, which
cannot read an 8,000-line file — can find a thing without opening the file it
is in:

| | |
|---|---|
| `docs/map/` | one page per source file: its banner sections and every method with its line number, and `README.md` there as the index |
| `docs/dials.md` | every `static final` constant with its value and the sentence above it |
| `docs/month-order.md` | the month as a numbered list of statements, with where each call goes |
| `docs/harnesses.md` | what every harness asserts, in its own labels |

`Regenerate maps.bat` rebuilds them after a Clean and Build (it runs
`ham.citybuildersim.tools.Maps`, a second's work); regenerate after a batch
and commit `docs/` with it. Three small tools go with them: `tools.Where` finds
a member or a banner section by name and prints it, `tools.SaveDump` looks
inside a save file without loading the game, and `tools.Stale` says which
comments and documents have stopped being true — a javadoc with no member under
it, prose naming a file that is not in the tree, a header that miscounts its
own banners (`Stale report.bat` prints the list; `StaleCheck` asserts the firm
half of it in the suite). A fourth, `tools.ManualToMarkdown`, turns the
published manual into the two files under `docs/` described above, and a
fifth, `tools.Names`, lists the names a branch's new text uses that the tree
does not declare (`ship.sh` runs it on ChatGPT's and Gemini's branches). `docs/contract.md` is what an AI
session reads first, Claude or Codex: the standing rules and how a batch is
built, checked and shipped; `CLAUDE.md` at the root is where everything is,
and `docs/orchestrator.md` the orchestrator's own day.

Beyond that, the code is the documentation. Class headers carry a `WHY` section
explaining what the thing replaced and what went wrong with the previous
version, because the reason a formula has its shape is the part that is
expensive to rediscover.
