# FirstHour.java - 369 lines · 15 methods · 49 constants · model

`ham/citybuildersim/FirstHour.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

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

**Uses:** [Alerts](Alerts.md) (16), [Game](Game.md) (10), [FirstGoal](FirstGoal.md) (2), [DecisionLog](DecisionLog.md) (2), [CityCalendar](CityCalendar.md) (1)

**Used by (14):** [AlertRow](AlertRow.md), [BottomConsole](BottomConsole.md), [BuildScreen](BuildScreen.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [GoalCard](GoalCard.md), [LaunchNote](LaunchNote.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [OpeningPolicies](OpeningPolicies.md), [Tour](Tour.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 49 | THE ADVICE BOX'S WORDS (each a next step: short, and true of the game) |
| 73 | THE OFFER, AND THE BUTTONS |
| 112 | THE CARDS |
| 147 | · 1. you build the bones |
| 156 | · 2. investors build the rest |
| 165 | · 3. hand over the boring part: automatic building |
| 180 | · 4. short of cash? borrow |
| 204 | · 5. you set the rules |
| 213 | · 6. the town will complain |
| 238 | · 7. the rest of the rail |
| 263 | · 8. go |
| 305 | THE ADVICE BOX'S NEXT STEP |

## Enum constants

| line | constant | says |
|---:|---|---|
| 312 | `FirstHour.Step.PLAY` |  |
| 312 | `FirstHour.Step.WARNING` |  |
| 312 | `FirstHour.Step.BUILD` |  |
| 312 | `FirstHour.Step.DEBT` |  |
| 312 | `FirstHour.Step.POLICIES` |  |
| 312 | `FirstHour.Step.QUIET` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 52 | `FirstHour.PLAY` | `"Press play(Space) to run the months."` | The clock's step: the city founded paused, nothing runs until play. |
| 55 | `FirstHour.BUILD` | `"Open Build: order what the town needs, or turn on automatic building(recomme...` | Where the city builds, and automatic building recommended (Jerus, TOUR2: "say that recommend turning it on"). |
| 58 | `FirstHour.TRY_BORROW` | `"If a project needs funding, open Borrow to see what it would cost."` | Where the city borrows: the console's Borrow, the Finances tab's Borrow page. |
| 64 | `FirstHour.POLICIES` | `"Policy sets the taxes, the lowest wage, the lending rules and the promises.T...` | Where the policies are: Policy's areas (PolicyScreen.AREAS: Taxes, Wages, Credit, Promises, Research). |
| 71 | `FirstHour.QUIET` | `"No warning is up.History shows how the city's year went."` | The row empty, the clock running: the step is the city's year, where History draws it. |
| 76 | `FirstHour.OFFERED` | `true` | Whether a city founded in a player's window is offered the tutorial: the one switch (LN1's way); a bench's window never is. |
| 79 | `FirstHour.OFFER_TITLE` | `"Your town is waiting, Mayor.", OFFER = "Want the one-minute tour?"` | The offer, when a city is founded: its title and its line (Jerus's picture, TOUR2). |
| 82 | `FirstHour.TAKE` | `"Show me", SKIP = "I’ll find my way"` | The offer's two buttons: the tour, and none. |
| 85 | `FirstHour.NEXT` | `"Next", SKIP_TOUR = "Skip tour"` | A card's button on to the next, and the card's quiet way out (its × in the corner, and Esc). |
| 88 | `FirstHour.START` | `"Start the city", RUN = "Run the city"` | The last card's button, which starts the clock: on a city that has not run a month, and on one that has. |
| 91 | `FirstHour.TURN_ON` | `"Turn it on", MYSELF = "I’ll build it myself"` | Automatic building's card's two buttons while it is off: on, through the switch's own path; and on, leaving it off. |
| 94 | `FirstHour.MENU` | `"Tutorial"` | The menu's row that opens the tour: on the start screen (a new town founded for it) and in a city (that city). |
| 100 | `FirstHour.MENU_FIRST` | `"Start with the tutorial"` | The start screen's first button for a new player, with no save file in the folder (TOUR2, Jerus 2026-12-13: "if it sees there are no saves, the tutorial button is really visible"), and the words under it: the cards' n... |
| 101 | `FirstHour.MENU_FIRST_UNDER` | `"New here? Your first city, in " + cardIds().size() + " short steps."` |  |
| 104 | `FirstHour.MENU_OWN_UNDER` | `"Found your own and choose its opening policies."` | New city's words under it on that screen: what comes, the opening policies; the tour is still offered once it is founded. |
| 107 | `FirstHour.MENU_NEW_UNDER` | `"a new town, with a guide"` | The Tutorial row's words under it with saves and no city open (a new town, founded for it); in a city it has none. |
| 110 | `FirstHour.DEFAULTS` | `"Use the defaults(change later in Policy> Promises)"` | The opening policies' one button on a first city: the city as founded, nothing staged, with where the promises are set later. |
| 127 | `FirstHour.BUILD_CARD` | `"build", INVESTORS_CARD = "investors", AUTO_CARD = "auto", BORROW_CARD = "bor...` | The cards' ids, in their order. |
| 143 | `FirstHour.BUILD_CONTROL` | `"tour-build-categories", AUTO_CONTROL = "tour-build-auto", DEBT_CONTROL = "to...` | The control ids the interface sets, beside the rail entries': Build's Overview categories and its automatic building card, the alert row, the rail itself, the goal card under Needs and the clock's play. |
| 149 | `FirstHour.BUILD_TITLE` | `"You build the bones"` |  |
| 150 | `FirstHour.BUILD_WORDS` | `"Pick what the town needs.The city finds the ground for it."` |  |
| 153 | `FirstHour.BONES` | `List.of(new Chip("power", "Power"), new Chip("water", "Water"), new Chip("roa...` | What the city builds: BuildAdvice's five city categories, Utilities as its two (FirstHourCheck holds them to the categories). |
| 158 | `FirstHour.INVESTORS_TITLE` | `"Investors build the rest"` |  |
| 159 | `FirstHour.INVESTORS` | `"Homes, shops, farms and factories go up by themselves, wherever there is mon...` |  |
| 162 | `FirstHour.MARKET` | `List.of(new Chip("homes", "Homes"), new Chip("shops", "Shops"), new Chip("far...` | What the investors build, four of Build's THE MARKET BUILDS THESE (categories the city does not build). |
| 167 | `FirstHour.AUTO_TITLE` | `"Hand over the boring part"` |  |
| 170 | `FirstHour.AUTO_OFF` | `"Power, water, roads, care, schools and police get built for you, with the ci...` | What automatic building orders (AutoBuilder: power, water, the roads and their lines, care, schools and safety), off and on. |
| 172 | `FirstHour.AUTO_ON` | `"It is on: power, water, roads, care, schools and police get built for you, w...` |  |
| 175 | `FirstHour.AUTO_SWITCH` | `"Automatic building", AUTO_WHERE = "On Build, any time", RECOMMENDED = "RECOM...` | The switch's row on the card: its name, where it is in the game, and the recommendation. |
| 182 | `FirstHour.BORROW_TITLE` | `"Short of cash? Borrow"` |  |
| 183 | `FirstHour.BORROW` | `"You borrow in Finances: money today, paid back with interest.The letters sho...` |  |
| 186 | `FirstHour.LADDER` | `List.of("AAA", "AA", "A", "BBB", "BB", "B", "CCC")` | Game.ratingOf()'s letters, best first (FirstHourCheck holds every letter it gives to this list). |
| 189 | `FirstHour.ANCHORS` | `List.of("AAA", "BBB", "CCC")` | The letters the card always draws: the top, the last called investment grade, and the bottom. |
| 192 | `FirstHour.YOURS` | `"yours"` | The word under the city's own letter. |
| 206 | `FirstHour.RULES_TITLE` | `"You set the rules"` |  |
| 207 | `FirstHour.RULES` | `"They already work, so change one when you have a reason to."` |  |
| 210 | `FirstHour.RULE_CHIPS` | `List.of(new Chip("taxes", "Taxes"), new Chip("wage", "Lowest wage"), new Chip...` | Four of Policy's areas, in plain words: Taxes, Wages' floor, Credit, Promises. |
| 215 | `FirstHour.WARNINGS_TITLE` | `"The town will complain"` |  |
| 216 | `FirstHour.WARNINGS` | `"Red can’t wait; yellow can, a little.Press one to see what fixes it."` |  |
| 219 | `FirstHour.WARNINGS_SHOWN` | `3` | How many of the city's own warnings the card draws, the row's first (the row's order: red first). |
| 228 | `FirstHour.EXAMPLES` | `List.of(new Example(Alerts.Kind.FOOD, true, "24% hungry"), new Example(Alerts...` | The examples, drawn after FOR_EXAMPLE so nobody reads them as the city's, each in the tone the game would give it: hunger red from CityNeeds.HUNGER_RED (a fifth, so 24% and not the picture's 6%, which is amber, REV-TO... |
| 230 | `FirstHour.FOR_EXAMPLE` | `"For example"` |  |
| 240 | `FirstHour.RAIL_TITLE` | `"Want to know more? It’s on the left"` |  |
| 241 | `FirstHour.RAIL_WORDS` | `"Open these when you get curious.Nothing here needs you yet."` |  |
| 247 | `FirstHour.OWN_CARDS` | `List.of("build", "policy")` | The rail entries with cards of their own, not on the rail's card again (Jerus: "references policy twice"). |
| 250 | `FirstHour.RAIL` | `List.of(new RailLine("land", "Land office", "buy ground"), new RailLine("popu...` | The rail in its order less OWN_CARDS, a line each. |
| 269 | `FirstHour.GOAL_WHERE` | `"Your score sits under Needs, on the right."` | Where the goal card stands (GoalCard: under the needs bar, at the window's right). |
| 272 | `FirstHour.KEYS` | `List.of(new Chip("space", "Space", "play and pause"), new Chip("speed", "← →"...` | The clock's keys (UserInterface's key filter: Space runs and stops it, Left and Right step the speed ladder). |
| 356 | `FirstHour.POLICY_KINDS` | `Set.of(DecisionLog.TAX, DecisionLog.PROMISE)` | The decisions that stand for Policy seen: the taxes, and the promises with the wage floor and the standing subsidies (DecisionLog's kinds). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 325 | **type** `public final class FirstHour` | The first hour's words, in one place: the tour's cards and the advice box's next steps read the same strings, and the advice box's next step for a city is chosen here (TOUR1, 2026-12-11; the tour in eight cards, TOUR2... |
| 47 | 1 | `private FirstHour()` |  |

### THE ADVICE BOX'S WORDS (each a next step: short, and true of the game) (lines 49-72)

### THE OFFER, AND THE BUTTONS (lines 73-111)

### THE CARDS (lines 112-146)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 3 | **type** `public record Chip(String key, String name, String words)` | One chip on a card: the key its icon is drawn by (the interface's), its name, and a few muted words after it (null: none). |
| 116 | 1 | `public Chip(String key, String name)` _(in FirstHour.Chip)_ |  |
| 124 | 1 | **type** `public record Card(String id, String control, String page, String title, String words, List<Chip> chips, St...` | One card: its stable id, the id of the control it points at (UserInterface sets it on the node; null: none, the card stands in the middle), the rail key of the page it opens first (null: the page stays), its title, it... |
| 131 | 3 | `public static List<String> cardIds()` | The cards' ids, in their order: what cards() lays, and how many steps the start screen promises a new player. |
| 136 | 1 | `public static String railControl(String key)` | The control id of a rail entry's button. |

### 1. you build the bones (lines 147-155)

### 2. investors build the rest (lines 156-164)

### 3. hand over the boring part: automatic building (lines 165-179)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 1 | `public static String autoWords(boolean on)` | The card's words for the switch as it stands. |

### 4. short of cash? borrow (lines 180-203)

| line | len | member | says |
|---:|---:|---|---|
| 195 | 8 | `public static List<Chip> ratingChips(String own)` | The card's letters: the anchors, with the city's own (Game.getCreditRating()) in its place among them where it is not one; its chip's words say whose. |

### 5. you set the rules (lines 204-212)

### 6. the town will complain (lines 213-237)

| line | len | member | says |
|---:|---:|---|---|
| 222 | 1 | **type** `public record Example(Alerts.Kind kind, boolean red, String words)` | A warning drawn as an example where the city's row has none: its kind (its icon), red or amber, and its words. |
| 233 | 4 | `public static List<Alerts.Alert> warningsShown(Alerts.View row)` | The city's own warnings the card draws: the row's first WARNINGS_SHOWN (none: the examples are drawn). |

### 7. the rest of the rail (lines 238-262)

| line | len | member | says |
|---:|---:|---|---|
| 244 | 1 | **type** `public record RailLine(String key, String name, String words)` | One rail entry on the card: the rail key (UserInterface's Tab key), its name on the rail, and what is there. |

### 8. go (lines 263-304)

| line | len | member | says |
|---:|---:|---|---|
| 266 | 1 | `public static String goTitle(Game g)` | The last card's title, in the city's own year. |
| 275 | 4 | `public static String goWords(Game g)` | The last card's words: the city's goal (FG1: FirstGoal.tourLine(), live) and where its card is. |
| 281 | 1 | `public static String lastButton(Game g)` | The last card's button, which starts the clock: START on a city that has not run a month, RUN on one that has. |
| 284 | 1 | `static String goalLine(Game g)` | FG1's seam: the city's next goal in a line, for the last card (FirstGoal.tourLine()); null past the top. |
| 287 | 17 | `public static List<Card> cards(Game g)` | The tour, in its order: what you build, what investors build, automatic building, borrowing, the rules, the warnings, the rail, go. |

### THE ADVICE BOX'S NEXT STEP (lines 305-369)

| line | len | member | says |
|---:|---:|---|---|
| 312 | 1 | **type** `public enum Step` | What the advice box names where Build has nothing to suggest. |
| 315 | 1 | **type** `public record Next(Step step, Alerts.Alert alert, Alerts.Page page, String words)` | The step named: what it is, its alert and the page that mends it where it is a warning (else null), and its words. |
| 318 | 1 | `public static String warningWords(Alerts.Alert a, Alerts.Page page)` | A warning's words in the box: its title, and the page the game names for it ("Out of work · People: work"). |
| 337 | 17 | `public static Next next(Game g, Alerts.View row, boolean running, Set<Step> seen)` | The next step for a city, where Build has nothing to suggest - never none, so the box never says "nothing to suggest": <ol> <li>PLAY while the city has not run a month (founded paused at Game.FOUNDING_MONTH);</li> <li... |
| 359 | 10 | `static boolean done(Game g, Step step, Set<Step> seen)` | Whether a step of the sequence is done for this city: its page opened this session, or the model shows it done. |

