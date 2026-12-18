# FirstHour.java - 366 lines · 15 methods · 48 constants · model

`ham/citybuildersim/FirstHour.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The first hour's words, in one place: the tour's cards and the advice box's next steps read the same strings, and
> the advice box's next step for a city is chosen here (TOUR1, 2026-12-11; the tour in eight cards, TOUR2, 2026-12-13).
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
> EIGHT CARDS, NOT EIGHTEEN STOPS (TOUR2). Jerus, 2026-12-13, shown the picture, "Yes do it": "tutorial refernces policy
> twice ... when mentioning auto construction say that recommend turning it on ... the tutorial is worded in a way that
> makes the player not want to read it, fix it, perhaps adding icons reducing repitition so much or being more creative".
> TOUR1's tour was eighteen stops of one long sentence each: build, automatic building, debt, policies, thirteen "This is
> where" stops down the rail (Policy a second time among them, and Build), and play. Now each card is an icon, a short
> title, a sentence or two and a row of chips: the rail is one card of its eleven other entries, automatic building's
> card carries the switch itself and recommends it (off by default still: AutoBuilder's own rule), and the last card's
> button starts the clock. His words on the picture are the words here, but where the game says otherwise (the policy
> rate is set on the Bank's dials since UX22, not in Policy; automatic building orders police too), the game's.
> 
> THE CARDS are a list: a card's stable id, the id of the control it points at (a JavaFX node id the interface sets;
> null for none, the card standing in the middle), the rail page it opens first, its title, its words, its chips, and
> the control it points at where its own is not on show. ui.Tour draws them, icons included (an icon is the interface's:
> a chip's key names it); FirstHourCheck walks every card on a founded city and is red where a control is missing.
> 
> HONEST ABOUT THE FIRST HALF HOUR (TOUR1 step 0, docs/queue/TOUR1-notes.md): the 80's default city booms to about
> 1917-20 and then stalls - people about 12% off their peak, real GDP a little down, one in nine out of work - near month
> 325, thirty minutes in. Nothing here says the city grows. The one claim of growth is automatic building's, and it is
> measured: 16 quick-start towns on 0.9.328, nobody playing, on against off - people ahead in 16 of 16 after a year and
> 11 of 16 after thirty, monthly GDP ahead in 15 of 16 at thirty, no borrowing at the median (docs/queue/TOUR2-notes.md).
> 
> Pure: no JavaFX, so the harness holds it without the toolkit. Nothing here is saved: which steps the player has seen
> is the window's, for the session.

**Uses:** [Alerts](Alerts.md) (16), [Game](Game.md) (11), [BuildAdvice](BuildAdvice.md) (9), [FirstGoal](FirstGoal.md) (2), [DecisionLog](DecisionLog.md) (2), [CityCalendar](CityCalendar.md) (1)

**Used by (14):** [AlertRow](AlertRow.md), [AlertsCheck](AlertsCheck.md), [BottomConsole](BottomConsole.md), [BuildScreen](BuildScreen.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [GoalCard](GoalCard.md), [LaunchNote](LaunchNote.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [Tour](Tour.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 49 | THE ADVICE BOX'S WORDS (each a next step: short, and true of the game) |
| 73 | THE OFFER, AND THE BUTTONS |
| 109 | THE CARDS |
| 144 | · 1. public services |
| 153 | · 2. private investment |
| 162 | · 3. automatic building |
| 177 | · 4. borrowing |
| 201 | · 5. policy |
| 210 | · 6. alerts |
| 235 | · 7. the rest of the rail |
| 260 | · 8. go |
| 302 | THE ADVICE BOX'S NEXT STEP |

## Enum constants

| line | constant | says |
|---:|---|---|
| 309 | `FirstHour.Step.PLAY` |  |
| 309 | `FirstHour.Step.WARNING` |  |
| 309 | `FirstHour.Step.BUILD` |  |
| 309 | `FirstHour.Step.DEBT` |  |
| 309 | `FirstHour.Step.POLICIES` |  |
| 309 | `FirstHour.Step.QUIET` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 52 | `FirstHour.PLAY` | `"Press Space to play."` | The clock's step: the city founded paused, nothing runs until play. |
| 55 | `FirstHour.BUILD` | `"Open Build to order projects or enable automatic building(recommended)."` | Where the city builds, and automatic building recommended (Jerus, TOUR2: "say that recommend turning it on"). |
| 58 | `FirstHour.TRY_BORROW` | `"If a project needs funding, check costs in Borrow."` | Where the city borrows: the console's Borrow, the Finances tab's Borrow page. |
| 64 | `FirstHour.POLICIES` | `"Open Policy to review Taxes, Wages, Credit and Transfers."` | Where the policies are: Policy's areas (PolicyScreen.AREAS: Taxes, Wages, Credit, Transfers, Research). |
| 71 | `FirstHour.QUIET` | `"No alerts are visible.Review charts in History."` | The row empty, the clock running: the step is the city's year, where History draws it. |
| 76 | `FirstHour.OFFERED` | `true` | Whether a city founded in a player's window is offered the tutorial: the one switch (LN1's way); a bench's window never is. |
| 79 | `FirstHour.OFFER_TITLE` | `"Your town is waiting, Mayor.", OFFER = "Would you like a tutorial?"` | The offer, when a city is founded: its title and its line (Jerus's picture, TOUR2). |
| 82 | `FirstHour.TAKE` | `"Start tutorial", SKIP = "Skip"` | The offer's two buttons: the tour, and none. |
| 85 | `FirstHour.NEXT` | `"Next", SKIP_TOUR = "Skip tutorial"` | A card's button on to the next, and the card's quiet way out (its × in the corner, and Esc). |
| 88 | `FirstHour.START` | `"Start the city", RUN = "Play"` | The last card's button, which starts the clock: on a city that has not run a month, and on one that has. |
| 91 | `FirstHour.TURN_ON` | `"Turn on", MYSELF = "Keep off"` | Automatic building's card's two buttons while it is off: on, through the switch's own path; and on, leaving it off. |
| 94 | `FirstHour.MENU` | `"Tutorial"` | The menu's row that opens the tour: on the start screen (a new town founded for it) and in a city (that city). |
| 100 | `FirstHour.MENU_FIRST` | `"Start with the tutorial"` | The start screen's first button for a new player, with no save file in the folder (TOUR2, Jerus 2026-12-13: "if it sees there are no saves, the tutorial button is really visible"), and the words under it: the cards' n... |
| 101 | `FirstHour.MENU_FIRST_UNDER` | `"New here? Your first city, in " + cardIds().size() + " short steps."` |  |
| 104 | `FirstHour.MENU_OWN_UNDER` | `"Found your own and choose its opening policies."` | New city's words under it on that screen: what comes, the opening policies; the tour is still offered once it is founded. |
| 107 | `FirstHour.MENU_NEW_UNDER` | `"a new town, with a guide"` | The Tutorial row's words under it with saves and no city open (a new town, founded for it); in a city it has none. |
| 124 | `FirstHour.BUILD_CARD` | `"build", INVESTORS_CARD = "investors", AUTO_CARD = "auto", BORROW_CARD = "bor...` | The cards' ids, in their order. |
| 140 | `FirstHour.BUILD_CONTROL` | `"tour-build-categories", AUTO_CONTROL = "tour-build-auto", DEBT_CONTROL = "to...` | The control ids the interface sets, beside the rail entries': Build's Overview categories and its automatic building card, the alert row, the rail itself, the goal card under Needs and the clock's play. |
| 146 | `FirstHour.BUILD_TITLE` | `"Public services"` |  |
| 147 | `FirstHour.BUILD_WORDS` | `"Choose a service to build.The city selects the site."` |  |
| 150 | `FirstHour.SERVICES` | `List.of(new Chip("power", BuildAdvice.UTILITIES), new Chip("roads", BuildAdvi...` | What the city builds: BuildAdvice's five city categories in menu order (FirstHourCheck holds them to the categories). |
| 155 | `FirstHour.INVESTORS_TITLE` | `"Private investment"` |  |
| 156 | `FirstHour.INVESTORS` | `"Investors build where they expect a profit.You can build these too."` |  |
| 159 | `FirstHour.MARKET` | `List.of(new Chip("homes", BuildAdvice.HOMES), new Chip("shops", BuildAdvice.S...` | What the investors build, four of Build's THE MARKET BUILDS THESE (categories the city does not build). |
| 164 | `FirstHour.AUTO_TITLE` | `"Automatic building"` |  |
| 167 | `FirstHour.AUTO_OFF` | `"Enable automatic building to expand utilities, infrastructure, healthcare, e...` | What automatic building orders (AutoBuilder: power, water, the roads and their lines, care, schools and safety), off and on. |
| 169 | `FirstHour.AUTO_ON` | `"Automatic building is on.The city expands utilities, infrastructure, healthc...` |  |
| 172 | `FirstHour.AUTO_SWITCH` | `"Automatic building", AUTO_WHERE = "Change this in Build.", RECOMMENDED = "RE...` | The switch's row on the card: its name, where it is in the game, and the recommendation. |
| 179 | `FirstHour.BORROW_TITLE` | `"Borrowing"` |  |
| 180 | `FirstHour.BORROW` | `"Finances> Borrow raises funds with automatic repayments plus interest.Your c...` |  |
| 183 | `FirstHour.LADDER` | `List.of("AAA", "AA", "A", "BBB", "BB", "B", "CCC")` | Game.ratingOf()'s letters, best first (FirstHourCheck holds every letter it gives to this list). |
| 186 | `FirstHour.ANCHORS` | `List.of("AAA", "BBB", "CCC")` | The letters the card always draws: the top, the last called investment grade, and the bottom. |
| 189 | `FirstHour.YOURS` | `"Your rating"` | The word under the city's own letter. |
| 203 | `FirstHour.RULES_TITLE` | `"Policy"` |  |
| 204 | `FirstHour.RULES` | `"Keep the defaults or adjust these policies."` |  |
| 207 | `FirstHour.RULE_CHIPS` | `List.of(new Chip("taxes", "Taxes"), new Chip("wage", "Wages"), new Chip("lend...` | Four of Policy's areas, in plain words: Taxes, Wages' floor, Credit, Transfers. |
| 212 | `FirstHour.WARNINGS_TITLE` | `"Alerts"` |  |
| 213 | `FirstHour.WARNINGS` | `"Act on red alerts and monitor yellow ones.Select an alert for details."` |  |
| 216 | `FirstHour.WARNINGS_SHOWN` | `3` | How many of the city's own warnings the card draws, the row's first (the row's order: red first). |
| 225 | `FirstHour.EXAMPLES` | `List.of(new Example(Alerts.Kind.FOOD, true, "24% hungry"), new Example(Alerts...` | The examples, drawn after FOR_EXAMPLE so nobody reads them as the city's, each in the tone the game would give it: hunger red from CityNeeds.HUNGER_RED (a fifth, so 24% and not the picture's 6%, which is amber, REV-TO... |
| 227 | `FirstHour.FOR_EXAMPLE` | `"For example"` |  |
| 237 | `FirstHour.RAIL_TITLE` | `"Reports"` |  |
| 238 | `FirstHour.RAIL_WORDS` | `"Open reports from the left menu."` |  |
| 244 | `FirstHour.OWN_CARDS` | `List.of("build", "policy")` | The rail entries with cards of their own, not on the rail's card again (Jerus: "references policy twice"). |
| 247 | `FirstHour.RAIL` | `List.of(new RailLine("land", "Land office", "land purchases"), new RailLine("...` | The rail in its order less OWN_CARDS, a line each. |
| 266 | `FirstHour.GOAL_WHERE` | `"Check your progress in Rankings or below Needs on the map."` | Where the goal card stands (GoalCard: under the needs bar, at the window's right). |
| 269 | `FirstHour.KEYS` | `List.of(new Chip("space", "Space", "play and pause"), new Chip("speed", "← →"...` | The clock's keys (UserInterface's key filter: Space runs and stops it, Left and Right step the speed ladder). |
| 353 | `FirstHour.POLICY_KINDS` | `Set.of(DecisionLog.TAX, DecisionLog.PROMISE)` | The decisions that stand for Policy seen: the taxes, and the promises with the wage floor and the standing subsidies (DecisionLog's kinds). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 322 | **type** `public final class FirstHour` | The first hour's words, in one place: the tour's cards and the advice box's next steps read the same strings, and the advice box's next step for a city is chosen here (TOUR1, 2026-12-11; the tour in eight cards, TOUR2... |
| 47 | 1 | `private FirstHour()` |  |

### THE ADVICE BOX'S WORDS (each a next step: short, and true of the game) (lines 49-72)

### THE OFFER, AND THE BUTTONS (lines 73-108)

### THE CARDS (lines 109-143)

| line | len | member | says |
|---:|---:|---|---|
| 112 | 3 | **type** `public record Chip(String key, String name, String words)` | One chip on a card: the key its icon is drawn by (the interface's), its name, and a few muted words after it (null: none). |
| 113 | 1 | `public Chip(String key, String name)` _(in FirstHour.Chip)_ |  |
| 121 | 1 | **type** `public record Card(String id, String control, String page, String title, String words, List<Chip> chips, St...` | One card: its stable id, the id of the control it points at (UserInterface sets it on the node; null: none, the card stands in the middle), the rail key of the page it opens first (null: the page stays), its title, it... |
| 128 | 3 | `public static List<String> cardIds()` | The cards' ids, in their order: what cards() lays, and how many steps the start screen promises a new player. |
| 133 | 1 | `public static String railControl(String key)` | The control id of a rail entry's button. |

### 1. public services (lines 144-152)

### 2. private investment (lines 153-161)

### 3. automatic building (lines 162-176)

| line | len | member | says |
|---:|---:|---|---|
| 175 | 1 | `public static String autoWords(boolean on)` | The card's words for the switch as it stands. |

### 4. borrowing (lines 177-200)

| line | len | member | says |
|---:|---:|---|---|
| 192 | 8 | `public static List<Chip> ratingChips(String own)` | The card's letters: the anchors, with the city's own (Game.getCreditRating()) in its place among them where it is not one; its chip's words say whose. |

### 5. policy (lines 201-209)

### 6. alerts (lines 210-234)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 1 | **type** `public record Example(Alerts.Kind kind, boolean red, String words)` | A warning drawn as an example where the city's row has none: its kind (its icon), red or amber, and its words. |
| 230 | 4 | `public static List<Alerts.Alert> warningsShown(Alerts.View row)` | The city's own warnings the card draws: the row's first WARNINGS_SHOWN (none: the examples are drawn). |

### 7. the rest of the rail (lines 235-259)

| line | len | member | says |
|---:|---:|---|---|
| 241 | 1 | **type** `public record RailLine(String key, String name, String words)` | One rail entry on the card: the rail key (UserInterface's Tab key), its name on the rail, and what is there. |

### 8. go (lines 260-301)

| line | len | member | says |
|---:|---:|---|---|
| 263 | 1 | `public static String goTitle(Game g)` | The last card's title, in the city's own year. |
| 272 | 4 | `public static String goWords(Game g)` | The last card's words: the city's goal (FG1: FirstGoal.tourLine(), live) and where its card is. |
| 278 | 1 | `public static String lastButton(Game g)` | The last card's button, which starts the clock: START on a city that has not run a month, RUN on one that has. |
| 281 | 1 | `static String goalLine(Game g)` | FG1's seam: the city's next goal in a line, for the last card (FirstGoal.tourLine()); null past the top. |
| 284 | 17 | `public static List<Card> cards(Game g)` | The tour, in its order: what you build, what investors build, automatic building, borrowing, the rules, the warnings, the rail, go. |

### THE ADVICE BOX'S NEXT STEP (lines 302-366)

| line | len | member | says |
|---:|---:|---|---|
| 309 | 1 | **type** `public enum Step` | What the advice box names where Build has nothing to suggest. |
| 312 | 1 | **type** `public record Next(Step step, Alerts.Alert alert, Alerts.Page page, String words)` | The step named: what it is, its alert and the page that mends it where it is a warning (else null), and its words. |
| 315 | 1 | `public static String warningWords(Game g, Alerts.Alert a, Alerts.Page page)` | A warning's words in the box: its title, and the page the game names for it ("Out of work · People: work"). |
| 334 | 17 | `public static Next next(Game g, Alerts.View row, boolean running, Set<Step> seen)` | The next step for a city, where Build has nothing to suggest - never none, so the box never says "nothing to suggest": <ol> <li>PLAY while the city has not run a month (founded paused at Game.FOUNDING_MONTH);</li> <li... |
| 356 | 10 | `static boolean done(Game g, Step step, Set<Step> seen)` | Whether a step of the sequence is done for this city: its page opened this session, or the model shows it done. |

