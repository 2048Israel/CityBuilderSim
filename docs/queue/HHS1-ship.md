<!-- readiness: provisional -->
## changelog
### {next} — HHS1, a household's books in a side screen — 2026-12-13, ready, see docs/queue/HHS1-notes.md
People > Household money: a click on a household opens its books in a wide card docked beside the panel, from
the panel to the Needs column. The list stays where it was scrolled, with the open cell outlined. Another
household swaps the books; the same one again or the × closes them. Families, the retired, those outside the
families and a tier's head all open there.

The card is four figures, then the month as a flow or a statement, then three columns: this month, what they
have and owe, and where it goes. The columns hold every line the books had. Lines at nothing are named in one
line, and a holding worth under a dollar here keeps its line and its face. At 1536 x 958 it is one frame; at
1536 x 864 the card scrolls.

The basket says its true sources, in Wide too:
- the full basket is the basket;
- "wanted" is the plan before money;
- "planned" is what they could pay for;
- the baskets got at the sale are a line;
- the shops' figure is a head's share of the city's, and says so.

A month that cost more than came in says so in the flow, without naming what paid for it. Display only.
## cost
model: untouched
Suite: PanelPagesCheck 12b (new, 5.7 s laptop) replaces section 12's panel passes over the books, now the dock's
(6.65 s: four cells, the tier's click, the outside kinds; Wide still reads them all), about 0.9 s less. 12c (new,
REV-HHS1) draws the fullest ledger at two windows on both halves: 3.8 s on the box.
KeptCheck: section 114 adds the household's books (one PanelBench frame, one month). UX20's panel case moved there
with every comparison it made (cell and tier, 4 months each half, fresh draws, switch, camera): 18.1 s on the box.
That is about what it cost on KeptBench.
## pending
## queued
## known-reds
## from the picture
Jerus's rule (12-13): the picture is the starting point; where the game says otherwise, the game's figures stand.
- "They owe" (cards plus student loan) is "Owed to lenders", debt(): no getter holds the sum; the loan has its line.
- The flow is the game's HouseholdFlow (the fees by part), not a five-node flow. Where the month cost more than came
  in, its band says "Cost more than came in" and its centre "What the month cost": no getter says what paid it.
- "Spent at the shops" is "At the shops, by head": the city's shop spending shared by head, not the household's.
- "What they owe" is "What they have and owe": savings, shares, money abroad and bonds stand there too.
- "Savings, net" is not drawn: put in less drawn out is no model figure. No worth total either: netWorth() is
  savings less debt() alone.
- "Card balance / behind" is two lines, "Card balance" and "Behind on payments": each share under its own name.
- "Interest rate" and "Interest this month" are one line, "Interest at R%", with its figure.
- A "Full basket" line is added (subsistence()); want() is "Wanted to spend", no longer "a full basket".
- "Baskets got" is added (groceriesGot() of groceriesNeed()), and the shares' basis is named once, "Of take-home".
- Lines at nothing are named in one line; the notes run across the card under the three columns.
- At 1536 x 864 the card scrolls: it fits only without lines or below the books' type floor. A ledger with every
  line at once scrolls at 958 too.
