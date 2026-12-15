# WRD1-A - fewer words on the screens a new player sees first

Jerus, 2026-12-14, desk chat. He was asked whether the cut should come before
the launch for the screens a new player sees first, with the rest after. His
answer: "Yes before". A launch row. The rest of WRD1 (every other screen)
stays parked until after the launch (`docs/queue/parked-2026-12-11.md`, WRD1,
with the desk chat's count and his translation plan).

## What

Cut the text on these screens hard. Display only: no rule, figure or save
changes.

## Which screens

This is the desk chat's list. The builder may correct it by playing the quick
start, and says so in the ship file.
1. The launch note. (The start screen, the founding page and the opening
   policies left this list on 2026-12-14: GLB1 replaces all three, at the
   same low word count. See `docs/queue/GLB1.md`.)
2. The map's own panels: the advice box, the alerts and the goal card.
3. Build: the list and one building's card.
4. Finances, Bank and Policy as they look when first opened, with no fold
   opened.

## How

- Step 0: count the words each of these screens shows at 1280 x 720 in a
  quick-start city, and put the table in the notes. The ship file gives the
  same table after the cut.
- Use a label and a figure instead of a sentence. Say a thing once. Give an
  explanation only where a player needs it to decide.
- Never drop a figure, a warning or a cost the player needs. Don't just move
  long text into hovers.
- No sentence glued together from halves on these screens: whole short
  sentences, or a label and a value. This helps translation later.
- TOUR2's card words are rewritten by the plain-words rule (12-14, below), each claim checked against the game.
- Use the standard term a player who knows the subject expects (docs/contract.md, "Plain words"): treasury, revenue, credit rating, minimum wage. Never a homemade simple word or a metaphor.

## Pictures

Take before and after pictures of each screen on one main
(`before-after-pictures-same-main`). Keep them outside the repository: a
picture on main refuses the kept dry runs. Send them to desk-chat when the
first screen is done, so Jerus can see the style early. Nothing waits on his
answer.

## When

After TOUR2 and TXS1 ship, since they rewrite the same screens, and clear of
CUR1's UI files. Start by about 10 January at the latest: the launch build
freezes about 19 January.

## Checks

The harnesses that read these screens' words (FirstHourCheck,
LaunchNoteCheck, NewGameCheck, OpeningPoliciesCheck, PanelPagesCheck,
FinancesPanelCheck, PolicyPagesCheck, KeptCheck and others) are restated only
where a check pinned the old words. Never loosen one that checks a figure or
a warning. Gate on the pick. UI-wide review.

## The plain-words rule (Jerus, 2026-12-14, desk chat)

Added by the orchestrator from desk-chat's mails 20261214-215453-671 and 20261214-215631-418, verbatim below. The rule itself is in docs/contract.md section 1 ("Plain words") since 2026-12-14. WRD1-A takes it on every screen in its list, rewrites the tutorial's eight cards (FirstHour.java) by it, and mends faults a) and b). The rest of the game's words are sized for him separately.

Jerus, 2026-12-14 21:40, desk chat, with a screenshot of the new tutorial's first card (0.9.338, month 3) over Build:
"question, isnt clear professional terminology with a super tiny amount of personality rather than metaphors everywhere? cause thats what it feels like currently"
and then: "and not just the tutorial, like the text everywhere"

His own row (no place taken), a rule for every word a player reads. His screenshot: C:\Users\Jerus\Documents\Civic Ledger\plain-words-2026-12-14\tutorial-card-1-and-spare-margin.png

THE RULE (please put it in docs/contract.md's standing rules, so every batch from today writes this way):
1. Plain, standard terms a strategy or economics player already knows: treasury, budget, revenue, credit rating, interest, minimum wage, utilities, healthcare, demand, refund. No metaphors in labels, instructions or explanations: not "the bones", "the purse pays", "Nothing in hand", "the tick", "going short", "the town will complain", "hand over the boring part".
2. One thing has one name everywhere. Card 1's chips say Power, Water, Roads, Schools, Care, Police, while the Build list it points at says Utilities, Infrastructure, Healthcare, Education, Safety. Chips and labels use the name on the screen they point at.
3. Personality, a little: at most one light line on a screen or card, never in a label, a figure or an instruction. "Your town is waiting, Mayor." is the right size.
4. Whole sentences, or a label and a figure. No glued halves.
5. Every figure, warning and cost stays. A word change never moves a number.
6. It has to translate: plain terms have standard Spanish words, metaphors do not (Spanish is first after launch).

SCOPE, his "the text everywhere": I count about 5,700 sentence-like strings in 468 files (main, outside harnesses and benches).
- WRD1-A (the screens a new player sees first) takes the rule now. TOUR2's card words no longer "stay": they are rewritten by it (below).
- The rest of the game: please size it and tell me what fits before the 01-19 freeze and what goes after, so I can tell him. My suggestion: one tool that lists every player-facing string by screen (the translation plan will need the same list later), then passes screen by screen. Codex lanes suit it once the week resets on 12-21.

TWO FAULTS IN HIS SCREENSHOT, for WRD1-A or the next batch on Build:
a) The card 1 chip names above (rule 2).
b) Build > Automatic building > Spare margin reads "Every service it keeps is built ahead of 15% more than the city asks of it today, and off Needs you. A network keeps the quarter in hand Needs you asks of it as well." (ui/BuildScreen.java:2934, autoMarginWords). Garbled. The builder reads AutoBuilder for what the margin really does and says it in one plain sentence.

THE TUTORIAL, as the worked example (FirstHour.java). Titles and words are suggestions; check each claim against the game:
1. "You build the bones" / "Pick what the town needs. The city finds the ground for it."
   -> "Public services" / "You build utilities, roads, healthcare, schools and police. Choose one; the city picks the site." Chips = the Build list's five names.
2. "Investors build the rest" / "...go up by themselves, wherever there is money to be made."
   -> "Private investment" / "Investors build housing, shops, farms and factories where they expect a profit. You don't place them."
3. "Hand over the boring part"
   -> "Automatic building" / "The city builds services as demand grows, paid from the treasury. Most towns grow faster with it on." The switch and RECOMMENDED stay.
4. "Short of cash? Borrow" / "...The letters show how much lenders trust you."
   -> "Borrowing" / "Finances > Borrow raises cash now, repaid with interest. Your credit rating, AAA to CCC, sets the rate."
5. "You set the rules" / "They already work, so change one when you have a reason to."
   -> "Policy" / "Taxes, minimum wage, lending rules and pensions. The defaults work; change one when you have a reason."
6. "The town will complain" / "Red can't wait; yellow can, a little. Press one to see what fixes it."
   -> "Alerts" / "Red needs action now; yellow can wait. Select one to see the fix."
7. "Want to know more? It's on the left" / "Open these when you get curious. Nothing here needs you yet."
   -> "Reports" / "The left bar opens every report. None needs attention yet."
8. "It's 1900. Go" -> "It's 1900. Your move." With the offer's "Your town is waiting, Mayor.", that is the tutorial's whole personality.

"Lowest wage" vs "minimum wage": rule 1 says the standard term, but only if Policy > Wages changes its own label in the same batch (rule 2).


Jerus, 2026-12-14, desk chat, after the plain-words rule (my mail 20261214-215453-671). The rule's reason, in his words, for docs/contract.md beside the rule:
"like you im not saying it does that, but its like calling corporate bonds "promises of merchants" and interest rates "the price of tomorrow" normal people are confused, and people who really know are even more confused"
So the test for any word: would an economist or a city planner use it for this thing? If a player who knows the subject has to wonder whether it means the thing they know or something new, it is the wrong word.
