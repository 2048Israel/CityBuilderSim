# TOUR2 - the tutorial in eight cards

Jerus, 2026-12-13, desk chat, shown the picture, his answer "Yes do it". His
words: "tutorial refernces policy twice ... when mentioning auto construction
say that recommend turning it on ... the tutorial is worded in a way that
makes the player not want to read it, fix it, perhaps adding icons reducing
repitition so much or being more creative". A launch row among the 12, given
a lane at once (Claude).

Picture, outside the repository (a picture on main refuses the kept dry
runs): `C:\Users\Jerus\cbs\studies\2026-12-13\tutorial-new.png`. The words on
its cards are the words he approved. The picture was replaced at the same
path after his correction of one card ("Bank who gets loans idk its not
that, and also wheres finances?").

His rule for every screen drawn for him: "Basically let the batch builder go
off of yours but obviously do whats correct". The picture and its words are
the starting point, not law. Where the game says otherwise, check the source,
do what is correct, and list each change in the ship file. What he asked for
himself stays: 8 short cards with little repetition, automatic building
recommended, and Finances in the list.

## What changes

- 8 cards instead of 18 stops (`FirstHour.stops()`, `ui/Tour.java`): build,
  investors, automatic building, borrow, rules, warnings, the rest of the
  rail, go.
  - Each card has an icon, a short title, one or two short sentences, a row of icon chips, and dots for progress.
  - The 13 "This is where" rail stops become one card. Only Build and Policy are left off it, as repeats.
  - The rail card has 11 entries, in the rail's order:
    - Land office, "buy ground"
    - People, "who lives here"
    - Services, "care, schools, power"
    - Infrastructure, "roads, ports"
    - Sectors, "every business"
    - Government, "the budget"
    - Finances, "your cash and debt"
    - Bank, "rates and bonds"
    - Trade, "imports, exports"
    - History, "your charts"
    - Rankings, "who to beat"
  - The borrow card: "You borrow in Finances: money today, paid back with interest. The letters show how much lenders trust you."
- Automatic building's card carries the real switch, marked RECOMMENDED.
  - "Turn it on" turns it on (`AutoBuilder.setOn` with the decision log); "I'll build it myself" moves on.
  - Automatic building is off by default and stays so. If it is already on (the tour replayed), the card says so.
- The last button starts the clock. The goal line stays `FirstGoal`'s, live.
- The rating on the borrow card is the city's own. The warning chips are
  examples: draw them as examples, or use the city's where it has any.
- Each card still points at its control where there is one (the ring, the
  hole).
- The advice box shares FirstHour's words: keep its next steps true and in
  their own short words.

## The claim on the automatic building card

"Most towns grow faster with it on". Evidence: 16 quick-start towns on
0.9.328, nobody playing, on against off.
- People: ahead in 16 of 16 after 1 year, and 11 of 16 after 30.
- Monthly GDP: ahead in 15 of 16 at 30.
- No borrowing at the median.

`auto-on-off.tsv` and `AutoProbe.java` are beside the picture. If the batch
wants a different claim, it changes the words, not the test.

## What must hold

- Display only: no rule, figure, saved field or save format changes.
  Automatic building stays off by default.
- Screens draw through `Kept`. Model figures come through public getters.
- Off TXS1's files (ui/PolicyScreen, ui/Pieces' staged tray) and KAN1's
  (ui/Kept, ui/BottomConsole, KeptScrollReading, FrameBench). Merge
  origin/main when either ships.
- FirstHourCheck and the tour's benches are restated to the eight cards (the
  memory check-reality: the new behaviour is the requirement).
- UI-wide: a stranger's review at each "mends at". Before and after pictures
  of the tour's cards, taken on the same main.
