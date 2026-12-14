# FirstHour.java - 218 lines · 9 methods · 19 constants · model

`ham/citybuildersim/FirstHour.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The first hour's words, in one place: the tour's stops and the advice box's next steps read the same strings, and
> the advice box's next step for a city is chosen here (TOUR1, 2026-12-11).
> 
> WHY. A new player's first five minutes on 0.9.312 (Jerus's screenshots): month 1 paused on an empty plan, the advice
> box saying "nothing to suggest" - and at month 325, with four warnings up, saying the same. Jerus, 2026-12-10: "just a
> screen tutorial like when starting city player can click tuorial or not ... shows the player where to build a quick
> note about auto construction and how investors build, and then shows how to issue debt, and then shows policies ...
> and then just one by ine in the rail with clicking but not explaining inside just click on the rail and says, this is
> where this and this". Widened 12-11 ("Yes, send it"): the advice box always names a next step, from one source of
> wording with the tour, and never invents one - wrong advice is worse than an empty box. So every next step here is the
> game's own action: the clock's play, Build, Borrow, Policy, History, or the page the Alerts model names as mending a
> warning (Alerts.Page). The interface holds the door for each; this class only says which, and in what words.
> 
> THE TOUR'S STOPS are a list: a stop's stable id, the id of the control it points at (a JavaFX node id the interface
> sets), the rail page it opens first, and its words. Adding or dropping a rail entry is one line of RAIL. TourCheck
> (FirstHourCheck) walks every stop on a founded city and is red where a control is missing or not shown.
> 
> HONEST ABOUT THE FIRST HALF HOUR (TOUR1 step 0, docs/queue/TOUR1-notes.md): the 80's default city booms to about
> 1917-20 and then stalls - people about 12% off their peak, real GDP a little down, one in nine out of work - near month
> 325, thirty minutes in. Nothing here says the city grows. The Output, Population and Out of work warnings say it as the
> model measures it, and under a warning the box shows the page the game names for it.
> 
> Pure: no JavaFX, so the harness holds it without the toolkit. Nothing here is saved: which steps the player has seen
> is the window's, for the session.

**Uses:** [Alerts](Alerts.md) (10), [Game](Game.md) (7), [FirstGoal](FirstGoal.md) (2), [DecisionLog](DecisionLog.md) (2), [GameVersion](GameVersion.md) (1)

**Used by (12):** [BottomConsole](BottomConsole.md), [BuildScreen](BuildScreen.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [LaunchNote](LaunchNote.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [OpeningPolicies](OpeningPolicies.md), [Tour](Tour.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 37 | THE WORDS (one source: the tour's stops and the advice box's steps) |
| 88 | THE RAIL, ONE LINE AN ENTRY |
| 109 | THE TOUR'S STOPS |
| 154 | THE ADVICE BOX'S NEXT STEP |

## Enum constants

| line | constant | says |
|---:|---|---|
| 161 | `FirstHour.Step.PLAY` |  |
| 161 | `FirstHour.Step.WARNING` |  |
| 161 | `FirstHour.Step.BUILD` |  |
| 161 | `FirstHour.Step.DEBT` |  |
| 161 | `FirstHour.Step.POLICIES` |  |
| 161 | `FirstHour.Step.QUIET` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `FirstHour.PLAY` | `"Press play(Space) to run the months."` | The clock's step: the city founded paused, nothing runs until play. |
| 43 | `FirstHour.PLAY_MORE` | `"At 1× a month takes five seconds; the arrows beside it change the speed."` | ...and the tour's last stop says how fast, past the shared line. |
| 44 | `FirstHour.TOUR_SPEED` | `"Use the speed arrows to choose 5× for about one month a second."` |  |
| 45 | `FirstHour.TOUR_PLAY` | `"Click Done, then press Space to start the city." + TOUR_SPEED` |  |
| 48 | `FirstHour.BUILD` | `"Build is where the city orders its works: power, water, roads, care, schools...` | Where the city builds: the five categories the city builds (BuildAdvice.Category.cityBuilds()), and how an order finds its ground. |
| 52 | `FirstHour.AUTO` | `"Automatic building orders those works for you as the city grows." + "Investo...` | Automatic building, and the investors (Build's THE MARKET BUILDS THESE: the categories the city does not build). |
| 56 | `FirstHour.DEBT` | `"Borrow issues the city's bonds: cash now for what it builds, repaid with int...` | Where the city borrows: the console's Borrow, the Finances tab's Borrow page. |
| 57 | `FirstHour.TRY_BORROW` | `"If a project needs funding, open Borrow to see what it would cost."` |  |
| 60 | `FirstHour.POLICIES` | `"Policy holds every number the city sets: taxes, the wage floor, the rate and...` | Where the policies are, briefly: PolicyScreen's dials. |
| 68 | `FirstHour.QUIET` | `"No warning is up.History shows how the city's year went."` | The row empty, the clock running: the step is the city's year, where History draws it. |
| 71 | `FirstHour.OFFERED` | `true` | Whether a city founded in a player's window is offered the tutorial: the one switch (LN1's way); a bench's window never is. |
| 74 | `FirstHour.OFFER` | `"New to " + GameVersion.NAME + "? A short tutorial shows where things are."` | The offer, when a city is founded: its words. |
| 77 | `FirstHour.TAKE` | `"Tutorial", SKIP = "Skip"` | The offer's two buttons. |
| 80 | `FirstHour.NEXT` | `"Next", SKIP_TOUR = "Skip tour", DONE = "Done"` | A stop's two buttons, and the last stop's. |
| 83 | `FirstHour.MENU` | `"Tutorial"` | The menu's button that opens the tour again, in a city. |
| 86 | `FirstHour.DEFAULTS` | `"Use the defaults(change later in Policy> Promises)"` | The opening policies' one button on a first city: the city as founded, nothing staged, with where the promises are set later. |
| 94 | `FirstHour.RAIL` | `List.of(new RailLine("build", "This is where the city orders its works, and w...` | The rail in its order, a line each. |
| 124 | `FirstHour.BUILD_CONTROL` | `"tour-build-categories", AUTO_CONTROL = "tour-build-auto", DEBT_CONTROL = "to...` | The control ids the interface sets, beside the rail's: Build's Overview categories, its automatic building, the console's Borrow, the clock's play. |
| 205 | `FirstHour.POLICY_KINDS` | `Set.of(DecisionLog.TAX, DecisionLog.PROMISE)` | The decisions that stand for Policy seen: the taxes, and the promises with the wage floor and the standing subsidies (DecisionLog's kinds). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 186 | **type** `public final class FirstHour` | The first hour's words, in one place: the tour's stops and the advice box's next steps read the same strings, and the advice box's next step for a city is chosen here (TOUR1, 2026-12-11). |
| 35 | 1 | `private FirstHour()` |  |

### THE WORDS (one source: the tour's stops and the advice box's steps) (lines 37-87)

### THE RAIL, ONE LINE AN ENTRY (lines 88-108)

| line | len | member | says |
|---:|---:|---|---|
| 91 | 1 | **type** `public record RailLine(String key, String words)` | One rail entry's line: the rail key (UserInterface's Tab key, in the rail's order) and "This is where X and Y". |

### THE TOUR'S STOPS (lines 109-153)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 3 | **type** `public record Stop(String id, String control, String page, String words, String fallback)` | One stop: its stable id, the id of the control it points at (UserInterface sets it on the node), the rail key of the page it opens first (null: the page stays), its words, and the control it points at where its own is... |
| 117 | 1 | `public Stop(String id, String control, String page, String words)` _(in FirstHour.Stop)_ |  |
| 121 | 1 | `public static String railControl(String key)` | The control id of a rail entry's button. |
| 132 | 3 | `public static List<Stop> stops(Game g)` | The tour, in Jerus's order: where to build; automatic building and the investors; issuing debt; policies, briefly; the rail, one entry at a time; and play. |
| 137 | 13 | `public static List<Stop> stops(Game g, boolean startedRunning)` | The last stop says what Done does for the clock state the tour started in. |
| 152 | 1 | `static String goalLine(Game g)` | FG1's seam: the city's next goal in a line, for the tour's last stop (FirstGoal.tourLine()); null past the top. |

### THE ADVICE BOX'S NEXT STEP (lines 154-218)

| line | len | member | says |
|---:|---:|---|---|
| 161 | 1 | **type** `public enum Step` | What the advice box names where Build has nothing to suggest. |
| 164 | 1 | **type** `public record Next(Step step, Alerts.Alert alert, Alerts.Page page, String words)` | The step named: what it is, its alert and the page that mends it where it is a warning (else null), and its words. |
| 167 | 1 | `public static String warningWords(Alerts.Alert a, Alerts.Page page)` | A warning's words in the box: its title, and the page the game names for it ("Out of work · People: work"). |
| 186 | 17 | `public static Next next(Game g, Alerts.View row, boolean running, Set<Step> seen)` | The next step for a city, where Build has nothing to suggest - never none, so the box never says "nothing to suggest": <ol> <li>PLAY while the city has not run a month (founded paused at Game.FOUNDING_MONTH);</li> <li... |
| 208 | 10 | `static boolean done(Game g, Step step, Set<Step> seen)` | Whether a step of the sequence is done for this city: its page opened this session, or the model shows it done. |

