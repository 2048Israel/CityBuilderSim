# WGB1 - Policy > Wages: names on top of each other, and "workers lifted 0"

A bug from Jerus (2026-12-14, desk chat, with a screenshot: "also another
bug"). He did not say which part; the picture shows two, both real in main's
code. His own, before the launch, no place taken (desk-chat's mail
20261214-184625-603).

The picture: `C:\Users\Jerus\Documents\Civic Ledger\bug-wages-2026-12-14.png`
(month 38, 250 people, the panel at its normal width, floor $18 in force, $21
staged).

## 1. Names printed on top of each other

Under the wage line, "unskilled $20" and "going rate $22" share one spot and
neither can be read.

desk-chat's reading of the code: PolicyScreen.Line.rows() gives each name a
row by comparing it with the last name put on that row, which only works for
marks in left-to-right order. wageLine() adds them as adult alone, binds from,
unskilled, going rate, average, so "adult alone $22" takes row 0 first and
pushes the others down. The last of the LINE_ROWS = 3 rows is then used with
no test for room.

Placing the marks in order of position fixes this picture (binds row 0,
unskilled row 1, adult alone row 0, going rate row 2). It is not enough by
itself: four wages within a dollar or two, usual in a young city, can still
need a fourth row. The last row needs a real rule too: another row, or the
name left to the tooltip as apartNames() does. Credit's bank rules use the
same Line, so they get the same mend.

The check lays the line out and compares the names' boxes: no two overlap,
with the marks close together and added in every order, on Wages and on
Credit's bank rules.

## 2. "Workers lifted 0" is not what happens

The floor goes from $18 to $21 while unskilled work pays $20, and the page says
0 lifted, pay "-", payroll unchanged. Above it the same page says 83 people,
66% of the workforce, sit just above the floor and are reached first.

desk-chat's reading: PolicyPreview.floorMoveAt() compares where wages are
heading (targetWageAt at each floor). Here nobody is out of work, so the
unskilled wage is already heading past $21 and the two targets match. But
LabourMarket.advanceMonth() holds every wage at the floor each month
(Math.max(wage, cashMinimumWage())), so those paid $20 get $21 the next month.
The long-run answer is right; the near one is missing.

On the page: the people paid under the staged floor today and what they go to
next month; then, where the market was taking them there anyway, one short
line saying so. The payroll row gets the same thought. The figures come from
the model (PolicyPreview), never worked out in the screen.

Display and preview only: the wage rule itself is right, leave it. Not run by
desk-chat (read from the code and the picture). Reproduce first: a fixture
with no unemployment, the wage under the staged floor and its target over it.

## The batch

Display and preview only: no rule, save or month change, traces
byte-identical. Claude builds; a Claude reviewer (PolicyPreview is a money
preview). The pick: the harnesses that read PolicyScreen and PolicyPreview,
Credit's page among them. A before/after picture of Policy > Wages at
1536 x 864 to desk-chat.

## 3. Added 2026-12-14 by the orchestrator: "+2.43 pts for asking this much"

From Jerus's borrowing screenshots (desk chat, 2026-12-14: "also it conflicts
so much, the difference doesnt it"; files in `C:\Users\Jerus\Documents\Civic
Ledger\borrow-one-screen-2026-12-14`). The rest of that ask is BRW1's.

Build > Funding's 20-year bond says "Market rate: 6.11% -> 8.54% (+2.43 pts
for asking this much)". Finances > Borrow, in the same month with nothing
asked, gives 20 years a fair yield of 8.51%. So asking this much costs about
0.03 points; the other 2.40 is what 20 years costs anybody.

desk-chat's reading, not run: every quote's rateBefore is
debtManager.getRate() (Game's quote methods, about lines 13531 to 14025),
which its own comment calls the short end, "the T-bill rate", with no term
premium. DebtQuote.creditImpact() subtracts it from the auction's stop at the
bond's own term. The bill has the same fault, smaller (6 months, +0.45).

Wanted: the same paper at the same term with nothing asked, set against the
stop. The line also tells the player to ask for less when the term is the
cost, and its colour follows it. creditImpact() is drawn in one place, Pieces
(about line 1979), for the offer cards: check who else reads rateBefore.
Display only: the quote itself and the issue do not change.

## 4. Added 2026-12-14 by the orchestrator: + on all three taxes cuts one

Jerus (desk chat, 2026-12-14): "see the bug where if you modify one then move
all three?" Files: `C:\Users\Jerus\Documents\Civic Ledger\taxes-and-wealth-2026-12-14`
(taxes-1-start.png, taxes-2-sales-raised.png, taxes-3-after-plus-on-all.png).
The rest of that ask (the page) is TXS2's, waiting for his word.

All three at 15.00%. He raised sales to 15.75%, then pressed + on "Profit,
sales and wage together". All three went to 15.25%, so + cut the sales tax,
and the tray said only "Income taxes, together 15.00% -> 15.25%".
desk-chat's reading: the row steps from TaxPolicy.getIncomeTaxRate(), which
is the profit rate once they part, and stage(EVERY_TAX) drops the three own
keys.

Wanted: - and + on all three move each by one step and keep the gaps (15.25 /
16.00 / 15.25). If one is at its end, stop there, so no gap is lost. The tray
names what moved, for each. "One rate for all three" can stay as its own clear
choice in the opened card. The check presses + and - on the together row with
the three apart and at their ends, and reads the staged rates and the tray.
